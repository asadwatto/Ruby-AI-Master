#!/usr/bin/env python3
"""
Deep Bytecode (Smali) & Native ELF (.so) SSL Pinning Remover + Diagnostic Scanner
- Disassembles classes*.dex that contain CertificatePinner / X509TrustManager / checkServerTrusted / checkPins / Pinning
  using baksmali, neutralizes throwing check methods to `return-void` and boolean/list pinning checks, and reassembles with smali.
- Scans lib/arm64-v8a/*.so and neutralizes 44-byte SHA-256 SPKI pin hashes embedded in native Liger/Fizz/Proxygen configs.
- Writes SSL_DIAGNOSTIC_REPORT.txt summarizing every patched DEX class, method, and native library!
"""
import os
import re
import shutil
import subprocess


PIN_VOID_METHOD_RE = re.compile(
    r"^(\.method\s+[^\n]*\b("
    r"checkServerTrusted|checkPins|checkPinning|assertPin|verifyCertificatePin|validatePinning"
    r")\s*\([^\n]*\)V\s*\n)"
    r"(.*?)"
    r"(^\.end method)",
    re.MULTILINE | re.DOTALL,
)

OKHTTP_CHECK_RE = re.compile(
    r"^(\.method\s+[^\n]*\bcheck(?:\$okhttp)?\s*\(Ljava/lang/String;Ljava/util/(?:List|Collection);\)V\s*\n)"
    r"(.*?)"
    r"(^\.end method)",
    re.MULTILINE | re.DOTALL,
)

TRUSTED_REC_RE = re.compile(
    r"^(\.method\s+[^\n]*\bcheckTrustedRecursive\s*\([^\n]*\)Ljava/util/List;\s*\n)"
    r"(.*?)"
    r"(^\.end method)",
    re.MULTILINE | re.DOTALL,
)

HOSTNAME_VERIFY_RE = re.compile(
    r"^(\.method\s+[^\n]*\bverify\s*\(Ljava/lang/String;Ljavax/net/ssl/SSLSession;\)Z\s*\n)"
    r"(.*?)"
    r"(^\.end method)",
    re.MULTILINE | re.DOTALL,
)


def patch_smali_file(fpath, report_lines):
    txt = open(fpath, "r", encoding="utf-8", errors="ignore").read()
    orig = txt
    cls_m = re.search(r"^\.class\s+[^\n]*\s+(L[^;\s]+;)", txt, re.MULTILINE)
    cls_name = cls_m.group(1) if cls_m else os.path.basename(fpath)

    if cls_name.startswith("Lcom/ad/mod/") or cls_name.startswith("Lcom/rubymanager/"):
        return False

    is_pinner_cls = (
        "CertificatePinner" in txt
        or "X509TrustManager" in txt
        or "X509ExtendedTrustManager" in txt
        or "TrustManager" in cls_name
        or "Pinner" in cls_name
        or "Ssl" in cls_name
        or "SSL" in cls_name
        or "HostnameVerifier" in txt
    )
    if not is_pinner_cls:
        return False

    def repl_void(m):
        hdr = m.group(1)
        end = m.group(4) if (m.lastindex and m.lastindex >= 4) else m.group(3)
        if "abstract " in hdr or "native " in hdr:
            return m.group(0)
        report_lines.append(f"  [DEX-VOID-UNPIN] {cls_name} -> {hdr.strip()}")
        return f"{hdr}    .locals 0\n    return-void\n{end}"

    txt = PIN_VOID_METHOD_RE.sub(repl_void, txt)

    if "CertificatePinner" in txt or "sha256/" in txt or "Pinning" in txt:
        def repl_okhttp(m):
            hdr, _, end = m.group(1), m.group(2), m.group(3)
            if "abstract " in hdr or "native " in hdr:
                return m.group(0)
            report_lines.append(f"  [OKHTTP-PINNER-UNPIN] {cls_name} -> {hdr.strip()}")
            return f"{hdr}    .locals 0\n    return-void\n{end}"
        txt = OKHTTP_CHECK_RE.sub(repl_okhttp, txt)

    def repl_list(m):
        hdr, _, end = m.group(1), m.group(2), m.group(3)
        if "abstract " in hdr or "native " in hdr:
            return m.group(0)
        report_lines.append(f"  [TRUST-LIST-UNPIN] {cls_name} -> {hdr.strip()}")
        return (
            f"{hdr}    .locals 1\n"
            f"    new-instance v0, Ljava/util/ArrayList;\n"
            f"    invoke-direct {{v0}}, Ljava/util/ArrayList;-><init>()V\n"
            f"    return-object v0\n{end}"
        )
    txt = TRUSTED_REC_RE.sub(repl_list, txt)

    if "HostnameVerifier" in txt:
        def repl_hv(m):
            hdr, _, end = m.group(1), m.group(2), m.group(3)
            if "abstract " in hdr or "native " in hdr:
                return m.group(0)
            report_lines.append(f"  [HOSTNAME-UNPIN] {cls_name} -> {hdr.strip()}")
            return f"{hdr}    .locals 1\n    const/4 v0, 0x1\n    return v0\n{end}"
        txt = HOSTNAME_VERIFY_RE.sub(repl_hv, txt)

    if "sha256/" in txt:
        cnt_sha = txt.count("sha256/")
        txt = txt.replace("sha256/", "unpin0/")
        report_lines.append(f"  [SHA256-PIN-STR] {cls_name} -> neutralized {cnt_sha} sha256/ pin literal(s)")

    if txt != orig:
        open(fpath, "w", encoding="utf-8").write(txt)
        return True
    return False


def unpin_dex_bytes(dex_bytes, dex_name, baksmali_jar, smali_jar, report_lines):
    markers = (
        b"checkServerTrusted",
        b"CertificatePinner",
        b"X509TrustManager",
        b"checkTrustedRecursive",
        b"sha256/",
        b"checkPins",
    )
    if not any(mk in dex_bytes for mk in markers):
        return dex_bytes

    if not (os.path.exists(baksmali_jar) and os.path.exists(smali_jar)):
        report_lines.append(f"[WARN] baksmali/smali jars not found; skipped bytecode patch for {dex_name}")
        return dex_bytes

    tmp_dir = f"/tmp/unpin_{dex_name.replace('.', '_')}"
    shutil.rmtree(tmp_dir, ignore_errors=True)
    os.makedirs(tmp_dir, exist_ok=True)
    in_dex = os.path.join(tmp_dir, "in.dex")
    out_dex = os.path.join(tmp_dir, "out.dex")
    smali_dir = os.path.join(tmp_dir, "smali")

    open(in_dex, "wb").write(dex_bytes)
    r1 = subprocess.run(["java", "-Xmx3g", "-jar", baksmali_jar, "d", in_dex, "-o", smali_dir], capture_output=True, text=True)
    if r1.returncode != 0:
        report_lines.append(f"[WARN] baksmali failed on {dex_name}: {r1.stderr[:200]}")
        shutil.rmtree(tmp_dir, ignore_errors=True)
        return dex_bytes

    patched_count = 0
    for root, _, files in os.walk(smali_dir):
        for fn in files:
            if fn.endswith(".smali"):
                if patch_smali_file(os.path.join(root, fn), report_lines):
                    patched_count += 1

    if patched_count == 0:
        shutil.rmtree(tmp_dir, ignore_errors=True)
        return dex_bytes

    r2 = subprocess.run(["java", "-Xmx3g", "-jar", smali_jar, "a", smali_dir, "-o", out_dex], capture_output=True, text=True)
    if r2.returncode != 0 or not os.path.exists(out_dex):
        report_lines.append(f"[WARN] smali assemble failed on {dex_name}: {r2.stderr[:200]}")
        shutil.rmtree(tmp_dir, ignore_errors=True)
        return dex_bytes

    new_bytes = open(out_dex, "rb").read()
    report_lines.append(f"[DEX-PATCHED-OK] {dex_name}: patched {patched_count} class(es) ({len(dex_bytes)} -> {len(new_bytes)} bytes)")
    shutil.rmtree(tmp_dir, ignore_errors=True)
    return new_bytes


KNOWN_44B_PINS = [
    b"58qRu/uxh4gFezqAcERupSkRYBlBAvfcw7mEjGPLnNU=",
    b"C5+lpZ7tcVwmwQIMcRtPbsQtWLABXhQzejna0wHFr8M=",
    b"ICGRfpgmOUXIWcQ/HXPLQTkFPEFPoDyjvH7ohhQpjzs=",
    b"K87oWBWM9UZfyddvDfoxL+8lpNyoUB2ptGtn0fv6G2Q=",
    b"Wd8xe/qfTwq3ylFNd3IpaqLHZbh2ZNCLluVzmeNkcpw=",
    b"WoiWRyIOVNa9ihaBciRSC7XHjliYS9VwUGOIud4PB18=",
    b"aCdH+LpiG4fN07wpXtXKvOciocDANj0daLOJKNJ4fx4=",
    b"ape1HIIZ6T5d7GS61YBs3rD4NVvkfnVwELcCRW4Bqv0=",
    b"cGuxAXyFXFkWm61cF4HPWX8S0srS9j0aSqN0k4AP+4A=",
    b"diGVwiVYbubAI3RW4hB9xU8e/CH2GnkuvVFZE8zmgzI=",
    b"grX4Ta9HpZx6tSHkmCrvpApTQGo67CYDnvprLg5yRME=",
    b"i7WTqTvh0OioIruIfFR4kMPnBqrS2rdiVPl/s2uC/CY=",
    b"oC+voZLIy4HLE0FVT5wFtxzKKokLDRKY1oNkfJYe+98=",
    b"q4PO2G2cbkZhZ82+JgmRUyGMoAeozA+BSXVXQWB8XWQ=",
    b"r/mIkG3eEpVdm+u/ko/cwxzOMo1bk4TyHIlByibiA5E=",
    b"rn+WLLnmp9v3uDP7GPqbcaiRdd+UnCMrap73yz3yu/w=",
    b"uUwZgwDOxcBXrQcntwu+kYFpkiVkOaezL0WYEZ3anJc=",
    b"x4QzPSC810K5/cMjb05Qm4k3Bw5zBn4lTdO/nEW/Td4=",
]


def inspect_and_patch_native_so(so_bytes, so_name, report_lines):
    out = bytearray(so_bytes)
    hits = 0
    for pin in KNOWN_44B_PINS:
        if pin in out:
            rep = b"A" * (len(pin) - 1) + b"="
            out = out.replace(pin, rep)
            hits += 1
    ssl_markers = [
        m.decode()
        for m in (b"SSL_CTX_set_custom_verify", b"X509_verify_cert", b"fizz", b"proxygen", b"CertificatePinner", b"libsigx")
        if m in so_bytes
    ]
    if hits > 0 or ssl_markers:
        report_lines.append(f"[NATIVE-SO] {so_name} ({len(so_bytes):,} B) -> pin_hashes_neutralized={hits}, markers={ssl_markers}")
    return bytes(out)
