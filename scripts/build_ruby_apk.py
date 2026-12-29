#!/usr/bin/env python3
"""
Ruby AI V13 Master APK Builder:
1. Deep Bytecode (Smali) SSL Pinning Removal across ALL classes*.dex (CertificatePinner, X509TrustManager, checkTrustedRecursive, HostnameVerifier)
2. Native ELF (.so) 44-byte SHA-256 Pin Hash Neutralizer + Diagnostic Report (SSL_DIAGNOSTIC_REPORT.txt)
3. Separate Non-Conflicting Package Names (com.rubyai.pro, com.rubyai.clv1, com.rubyai.clv2) so Ruby AI NEVER overwrites My-Ai (com.adaiapps.stelv1/v2/gemini or com.facebook.stella)!
"""
import io
import os
import re
import sys
import shutil
import zipfile
import subprocess
from PIL import Image, ImageDraw, ImageFont

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from build_adai_apk import (
    patch_binary_manifest,
    discover_all_icon_replacements,
    build_valid_vector_axml,
    build_unpinned_cleartext_nsc_axml,
    run_cmd,
    log_step,
)
from deep_ssl_unpinner import unpin_dex_bytes, inspect_and_patch_native_so


def render_ruby_icon_bytes(size_px, fmt="PNG", foreground_only=False, accent_rgb=(255, 23, 68), ring2_rgb=(0, 229, 255), top_txt="RB", sub_label="RUBY"):
    img = Image.new("RGBA", (size_px, size_px), (0, 0, 0, 0) if foreground_only else (8, 6, 18, 255))
    draw = ImageDraw.Draw(img)

    if not foreground_only:
        pad = max(2, int(size_px * 0.055))
        rad = int(size_px * 0.24)
        draw.rounded_rectangle([pad, pad, size_px - pad, size_px - pad], radius=rad, fill=(10, 8, 22, 255), outline=accent_rgb + (255,), width=max(2, size_px // 20))
        in_pad = int(size_px * 0.13)
        draw.rounded_rectangle([in_pad, in_pad, size_px - in_pad, size_px - in_pad], radius=max(4, int(size_px * 0.18)), fill=(16, 12, 32, 255), outline=ring2_rgb + (220,), width=max(1, size_px // 42))
        scale, y_top, y_bot = 1.0, 0.20, 0.60
    else:
        ring_pad = int(size_px * 0.20)
        rad = int(size_px * 0.15)
        draw.rounded_rectangle([ring_pad, ring_pad, size_px - ring_pad, size_px - ring_pad], radius=rad, fill=(12, 10, 26, 255), outline=accent_rgb + (255,), width=max(3, size_px // 30))
        in_pad = int(size_px * 0.245)
        draw.rounded_rectangle([in_pad, in_pad, size_px - in_pad, size_px - in_pad], radius=max(4, int(size_px * 0.12)), fill=(18, 14, 36, 255), outline=ring2_rgb + (220,), width=max(2, size_px // 56))
        scale, y_top, y_bot = 0.64, 0.29, 0.56

    font_big, font_sub = None, None
    for ttf in ("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", "/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf"):
        if os.path.exists(ttf):
            font_big = ImageFont.truetype(ttf, max(10, int(size_px * 0.31 * scale)))
            font_sub = ImageFont.truetype(ttf, max(8, int(size_px * 0.13 * scale)))
            break
    if font_big is None:
        font_big = font_sub = ImageFont.load_default()

    b1 = draw.textbbox((0, 0), top_txt, font=font_big)
    draw.text(((size_px - (b1[2] - b1[0])) / 2, size_px * y_top), top_txt, fill=(255, 255, 255, 255), font=font_big)

    b2 = draw.textbbox((0, 0), sub_label, font=font_sub)
    draw.text(((size_px - (b2[2] - b2[0])) / 2, size_px * y_bot), sub_label, fill=accent_rgb + (255,), font=font_sub)

    buf = io.BytesIO()
    img.save(buf, format=fmt)
    return buf.getvalue()


def prepare_deep_unpinned_base_cache(orig_apk, baksmali_jar, smali_jar, report_path):
    """
    Runs deep Smali DEX unpinning + Native .so pin neutralization ONCE on the base APK,
    caching the unpinned DEX & SO blobs so all Ruby variants build fast!
    """
    report = ["=== RUBY AI V13 DEEP SSL UNPINNING & NATIVE DIAGNOSTIC REPORT ==="]
    unpinned_dex_cache = {}
    unpinned_so_cache = {}

    with zipfile.ZipFile(orig_apk, "r") as zin:
        for fn in sorted(zin.namelist()):
            m_dx = re.match(r"^classes(\d*)\.dex$", fn)
            if m_dx:
                raw_d = zin.read(fn)
                if b"com/ad/mod/" in raw_d:
                    report.append(f"[STRIP-OLD-MOD-DEX] {fn}")
                    continue
                unpinned_dex_cache[fn] = unpin_dex_bytes(raw_d, fn, baksmali_jar, smali_jar, report)
            elif fn.startswith("lib/") and fn.endswith(".so"):
                raw_so = zin.read(fn)
                patched_so = inspect_and_patch_native_so(raw_so, fn, report)
                if patched_so != raw_so:
                    unpinned_so_cache[fn] = patched_so

    os.makedirs(os.path.dirname(report_path), exist_ok=True)
    open(report_path, "w", encoding="utf-8").write("\n".join(report) + "\n")
    print("\n".join(report[:60]), flush=True)
    return unpinned_dex_cache, unpinned_so_cache


def build_ruby_variant(
    orig_apk, mod_dex, out_apk, app_name, new_pkg, clone_pkg, bt_dir, ks_path,
    unpinned_dex_cache, unpinned_so_cache, accent_rgb, ring2_rgb, sub_label
):
    work = "/tmp/ruby_build_work"
    shutil.rmtree(work, ignore_errors=True)
    os.makedirs(work, exist_ok=True)

    aapt2_bin = os.path.join(bt_dir, "aapt2")
    zipalign_bin = os.path.join(bt_dir, "zipalign")
    apksigner_bin = os.path.join(bt_dir, "apksigner")

    with zipfile.ZipFile(orig_apk, "r") as zin:
        orig_manifest = zin.read("AndroidManifest.xml")

    patched_manifest, app_icon_ids = patch_binary_manifest(orig_manifest, app_name, new_pkg, clone_pkg)
    full_raster, fg_raster, bg_xml, mono_xml = discover_all_icon_replacements(aapt2_bin, orig_apk, app_icon_ids)

    valid_bg_axml = build_valid_vector_axml(0xFF080612, "M0,0h108v108h-108z")
    valid_mono_axml = build_valid_vector_axml(0xFFFFFFFF, "M30,30h48v48h-48z")
    unpinned_nsc_axml = build_unpinned_cleartext_nsc_axml()

    unsigned_apk = os.path.join(work, "unsigned.apk")
    sig_re = re.compile(r"^META-INF/.*\.(SF|RSA|DSA|EC|MF)$", re.IGNORECASE)

    with zipfile.ZipFile(orig_apk, "r") as zin:
        kept_dex_entries = []
        nsc_targets = set()
        old_mod_dexes = set()

        for n in zin.namelist():
            m_dx = re.match(r"^classes(\d*)\.dex$", n)
            if m_dx:
                if n not in unpinned_dex_cache:
                    old_mod_dexes.add(n)
                else:
                    idx_d = 1 if m_dx.group(1) == "" else int(m_dx.group(1))
                    kept_dex_entries.append((idx_d, n))
            elif n.startswith("res/") and n.endswith(".xml"):
                raw_x = zin.read(n)
                if b"network-security-config" in raw_x or b"n\x00e\x00t\x00w\x00o\x00r\x00k\x00-\x00s\x00e\x00c\x00u\x00r\x00i\x00t\x00y" in raw_x:
                    nsc_targets.add(n)

        kept_dex_entries.sort(key=lambda x: x[0])
        dex_rename_map = {orig: ("classes.dex" if idx == 1 else f"classes{idx}.dex") for idx, (_, orig) in enumerate(kept_dex_entries, 1)}
        next_dex_name = f"classes{len(kept_dex_entries) + 1}.dex"

        with zipfile.ZipFile(unsigned_apk, "w") as zout:
            for info in zin.infolist():
                fn = info.filename
                if sig_re.match(fn) or fn == "META-INF/MANIFEST.MF" or fn == "check_contents" or fn.endswith("/check_contents") or fn in old_mod_dexes:
                    continue
                out_fn = dex_rename_map.get(fn, fn)
                ni = zipfile.ZipInfo(filename=out_fn, date_time=info.date_time)
                ni.external_attr = info.external_attr

                if fn == "AndroidManifest.xml":
                    ni.compress_type = info.compress_type
                    zout.writestr(ni, patched_manifest)
                elif fn in unpinned_dex_cache:
                    ni.compress_type = zipfile.ZIP_STORED
                    zout.writestr(ni, unpinned_dex_cache[fn])
                elif fn in unpinned_so_cache:
                    ni.compress_type = info.compress_type
                    zout.writestr(ni, unpinned_so_cache[fn])
                elif fn in nsc_targets:
                    ni.compress_type = info.compress_type
                    zout.writestr(ni, unpinned_nsc_axml)
                elif fn in bg_xml:
                    ni.compress_type = zipfile.ZIP_DEFLATED
                    zout.writestr(ni, valid_bg_axml)
                elif fn in mono_xml:
                    ni.compress_type = zipfile.ZIP_DEFLATED
                    zout.writestr(ni, valid_mono_axml)
                elif fn in (full_raster | fg_raster):
                    raw_orig = zin.read(fn)
                    try:
                        sz = max(48, Image.open(io.BytesIO(raw_orig)).size[0])
                    except Exception:
                        sz = 648 if (fn in fg_raster) else 192
                    fmt = "WEBP" if fn.lower().endswith(".webp") else "PNG"
                    rep = render_ruby_icon_bytes(sz, fmt=fmt, foreground_only=(fn in fg_raster), accent_rgb=accent_rgb, ring2_rgb=ring2_rgb, sub_label=sub_label)
                    ni.compress_type = zipfile.ZIP_STORED
                    zout.writestr(ni, rep)
                else:
                    ni.compress_type = zipfile.ZIP_STORED if fn == "resources.arsc" else info.compress_type
                    zout.writestr(ni, zin.read(fn))

            mod_info = zipfile.ZipInfo(filename=next_dex_name)
            mod_info.compress_type = zipfile.ZIP_STORED
            with open(mod_dex, "rb") as mf:
                zout.writestr(mod_info, mf.read())

    aligned_apk = os.path.join(work, "aligned.apk")
    if subprocess.run([zipalign_bin, "-P", "16", "-f", "4", unsigned_apk, aligned_apk]).returncode != 0:
        run_cmd([zipalign_bin, "-f", "-p", "4", unsigned_apk, aligned_apk])

    ks_pass = os.environ.get("RUBY_KS_PASS", "asad1122")
    key_alias = os.environ.get("RUBY_KEY_ALIAS", "asadwattokey")
    run_cmd([
        apksigner_bin, "sign",
        "--v1-signing-enabled", "true", "--v2-signing-enabled", "true", "--v3-signing-enabled", "true",
        "--ks", ks_path, "--ks-key-alias", key_alias,
        "--ks-pass", f"pass:{ks_pass}", "--key-pass", f"pass:{ks_pass}",
        "--out", out_apk, aligned_apk,
    ])
    verify_info = run_cmd([aapt2_bin, "dump", "badging", out_apk], capture=True)
    print("VERIFIED BADGING:\n" + "\n".join(verify_info.splitlines()[:3]), flush=True)


def main():
    orig_apk, dex_v1, dex_v2, out_dir, bt_dir, ks_path = sys.argv[1:7]
    os.makedirs(out_dir, exist_ok=True)
    dex_pro = os.environ.get("RUBY_PRO_DEX", dex_v2)
    baksmali_jar = os.environ.get("BAKSMALI_JAR", "/tmp/baksmali.jar")
    smali_jar = os.environ.get("SMALI_JAR", "/tmp/smali.jar")

    log_step(0, 4, 35, "Running Deep Smali Bytecode + Native .so SSL Unpinning across Base APK")
    dex_cache, so_cache = prepare_deep_unpinned_base_cache(
        orig_apk, baksmali_jar, smali_jar, os.path.join(out_dir, "SSL_DIAGNOSTIC_REPORT.txt")
    )

    # 1) Separate Package (com.rubyai.pro) -> Installs SIDE-BY-SIDE with AD AI Pro (com.facebook.stella) without replacing it!
    log_step(1, 4, 25, "Building Ruby_AI_Pro_Separate_Signed.apk (pkg: com.rubyai.pro — Never Replaces AD AI Pro!)")
    build_ruby_variant(
        orig_apk, dex_pro, os.path.join(out_dir, "Ruby_AI_Pro_Separate_Signed.apk"),
        app_name="Ruby AI Pro", new_pkg="com.rubyai.pro", clone_pkg=True,
        bt_dir=bt_dir, ks_path=ks_path, unpinned_dex_cache=dex_cache, unpinned_so_cache=so_cache,
        accent_rgb=(255, 23, 68), ring2_rgb=(0, 229, 255), sub_label="RUBY PRO"
    )

    # 2) Separate Clone 1 (com.rubyai.clv1) -> Never replaces My-Ai AD AI V1 (com.adaiapps.stelv1)!
    log_step(2, 4, 25, "Building Ruby_AI_Clone1_Signed.apk (pkg: com.rubyai.clv1 — Never Replaces My-Ai Clones!)")
    build_ruby_variant(
        orig_apk, dex_v1, os.path.join(out_dir, "Ruby_AI_Clone1_Signed.apk"),
        app_name="Ruby AI C1", new_pkg="com.rubyai.clv1", clone_pkg=True,
        bt_dir=bt_dir, ks_path=ks_path, unpinned_dex_cache=dex_cache, unpinned_so_cache=so_cache,
        accent_rgb=(0, 229, 255), ring2_rgb=(255, 23, 68), sub_label="RUBY C1"
    )

    # 3) Separate Clone 2 (com.rubyai.clv2) -> Never replaces My-Ai AD AI V2 (com.adaiapps.stelv2)!
    log_step(3, 4, 25, "Building Ruby_AI_Clone2_Signed.apk (pkg: com.rubyai.clv2 — Never Replaces My-Ai Clones!)")
    build_ruby_variant(
        orig_apk, dex_v2, os.path.join(out_dir, "Ruby_AI_Clone2_Signed.apk"),
        app_name="Ruby AI C2", new_pkg="com.rubyai.clv2", clone_pkg=True,
        bt_dir=bt_dir, ks_path=ks_path, unpinned_dex_cache=dex_cache, unpinned_so_cache=so_cache,
        accent_rgb=(0, 255, 163), ring2_rgb=(255, 23, 68), sub_label="RUBY C2"
    )

    # 4) Optional Direct Original Package (com.facebook.stella) in case user wants non-cloned original package
    log_step(4, 4, 25, "Building Ruby_AI_OrigPkg_Optional_Signed.apk (pkg: com.facebook.stella)")
    build_ruby_variant(
        orig_apk, dex_pro, os.path.join(out_dir, "Ruby_AI_OrigPkg_Optional_Signed.apk"),
        app_name="Ruby AI Orig", new_pkg="com.facebook.stella", clone_pkg=False,
        bt_dir=bt_dir, ks_path=ks_path, unpinned_dex_cache=dex_cache, unpinned_so_cache=so_cache,
        accent_rgb=(255, 196, 0), ring2_rgb=(255, 23, 68), sub_label="ORIG PKG"
    )


if __name__ == "__main__":
    main()
