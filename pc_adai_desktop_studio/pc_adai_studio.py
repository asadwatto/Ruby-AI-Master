# -*- coding: utf-8 -*-
"""
AsadMods — AD AI Studio PC Desktop Executable (V8)
Runs the exact 8-Step Meta AI Account Creation -> Direct Contact Info -> Add 2nd Email -> Delete Old Email
flow inside a Pure-OLED Windows Desktop App (PyWebView2 / Edge Chromium) with built-in
Ruby Mail (19 domains), Baba Mail (@downloaderbaba.com), and Emerald 1TimeTech (16 domains) APIs,
plus Live Firebase Cloud Sync with AD_AI_Admin.
"""
import os
import re
import sys
import json
import time
import base64
import random
import socket
import threading
import urllib.parse
import webbrowser
import requests
from flask import Flask, request, jsonify, Response

requests.packages.urllib3.disable_warnings()

BASE_DIR = getattr(sys, "_MEIPASS", os.path.dirname(os.path.abspath(__file__)))
FB_BASE = "https://asad-admin-8dc04-default-rtdb.firebaseio.com"
MASTER_PASS = "Asad1234@"
ONETIME_KEY = "b9db03078622"

RUBY_DOMAINS = [
    "gemail.cfd", "gmail.cfd", "cemail.cfd", "amail.cfd", "pemail.cfd",
    "demail.cfd", "mylife.cfd", "shaja.cfd", "flashysl.sbs", "subsb.sbs",
    "hsinaamgi.sbs", "astda.space", "aibda.store", "ggmm.site", "sadas.cyou",
    "babja.cyou", "shaja.cyou", "aibin.buzz", "alowe.buzz"
]
EMERALD_DOMAINS = [
    "rommiui.com", "oemails.com", "yanemail.com", "gmail10p.com",
    "owinero.com", "oegmail.com", "suemail.com", "vonwo.com",
    "groenleer.com", "bwmyga.com", "ruutukf.com", "gmeenramy.com",
    "olipii.com", "ooynib.com", "tanpony.com", "ripelane.com"
]

SESS = requests.Session()
SESS.trust_env = False
OKHTTP_HDRS = {"User-Agent": "okhttp/4.12.0", "Connection": "Keep-Alive"}
WEB_HDRS = {
    "User-Agent": "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/125.0.0.0 Mobile Safari/537.36",
    "Accept": "application/json,text/plain,*/*",
}

OTP_RE = re.compile(r"\b(\d{6})\b")
EMERALD_BOXES = {}

app = Flask(__name__)

UI_PATH = os.path.join(BASE_DIR, "pc_studio_ui.html")
ADMIN_PATH = os.path.join(BASE_DIR, "AD_AI_Admin_Panel.html")
STUDIO_HTML = open(UI_PATH, "r", encoding="utf-8").read() if os.path.exists(UI_PATH) else "<h1>AD AI Studio</h1>"
ADMIN_HTML = open(ADMIN_PATH, "r", encoding="utf-8").read() if os.path.exists(ADMIN_PATH) else "<h1>Admin</h1>"


def _swap_1t(s: str) -> str:
    arr = list(s)
    for i in range(0, len(arr) - 1, 2):
        arr[i], arr[i + 1] = arr[i + 1], arr[i]
    return "".join(arr)


def encode_1timetech(obj_str: str) -> str:
    b1 = base64.b64encode(obj_str.encode("utf-8")).decode("utf-8")
    b2 = base64.b64encode((_swap_1t(b1) + ONETIME_KEY).encode("utf-8")).decode("utf-8")
    return _swap_1t(b2)


def decode_1timetech(obf: str) -> str:
    if not obf:
        return "{}"
    b2 = _swap_1t(obf.strip())
    b2 += "=" * ((4 - len(b2) % 4) % 4)
    mid = base64.b64decode(b2).decode("utf-8", errors="ignore")
    if mid.endswith(ONETIME_KEY):
        mid = mid[:-len(ONETIME_KEY)]
    b1 = _swap_1t(mid)
    b1 += "=" * ((4 - len(b1) % 4) % 4)
    return base64.b64decode(b1).decode("utf-8", errors="ignore")


def generate_mail(provider: str) -> str:
    prefix = "ad" + "".join(random.choices("abcdefghjkmnpqrstuvwxyz", k=2)) + str(random.randint(100, 999))
    prov = (provider or "ruby").lower()
    if prov == "baba":
        return f"{prefix}@downloaderbaba.com"
    if prov == "emerald":
        dom = random.choice(EMERALD_DOMAINS)
        em = f"{prefix}@{dom}"
        try:
            pe = urllib.parse.quote(encode_1timetech("{}"))
            body = {"params": encode_1timetech(json.dumps({"email": em}))}
            r = SESS.post(f"https://mail-server.1timetech.com/api/email?params={pe}", json=body, headers=OKHTTP_HDRS, timeout=6, verify=False)
            dec = json.loads(decode_1timetech((r.json() or {}).get("data", "{}")))
            if dec.get("id"):
                EMERALD_BOXES[em] = dec["id"]
        except Exception:
            pass
        return em
    return f"{prefix}@{random.choice(RUBY_DOMAINS)}"


def poll_inbox_otp(email_addr: str) -> dict:
    em = (email_addr or "").strip()
    if "@" not in em:
        return {"ok": False, "otp": "", "removed_notice": False, "raw": ""}
    low = em.lower()
    raw_text = ""
    try:
        if low.endswith("@downloaderbaba.com"):
            q = urllib.parse.quote(em)
            for u in (f"https://downloaderbaba.com/worker/?email={q}", f"https://downloaderbaba.com/api/messages/{q}"):
                r = SESS.get(u, headers=WEB_HDRS, timeout=6, verify=False)
                if r.status_code == 200 and len(r.text.strip()) > 4:
                    raw_text = r.text
                    break
        elif any(low.endswith("@" + d) for d in EMERALD_DOMAINS):
            box_id = EMERALD_BOXES.get(em, "")
            if not box_id:
                pe = urllib.parse.quote(encode_1timetech("{}"))
                rb = SESS.post(
                    f"https://mail-server.1timetech.com/api/email?params={pe}",
                    json={"params": encode_1timetech(json.dumps({"email": em}))},
                    headers=OKHTTP_HDRS, timeout=6, verify=False
                )
                box_id = json.loads(decode_1timetech((rb.json() or {}).get("data", "{}"))).get("id", "")
                if box_id:
                    EMERALD_BOXES[em] = box_id
            if box_id:
                tok = urllib.parse.quote(encode_1timetech(json.dumps({"email": em})))
                rl = SESS.get(f"https://mail-server.1timetech.com/api/email/{box_id}/messages?params={tok}", headers=OKHTTP_HDRS, timeout=6, verify=False)
                raw_text = decode_1timetech((rl.json() or {}).get("data", "[]"))
        else:
            for node in ("http://62.169.24.220:3000", "http://82.180.144.220:3000"):
                r = SESS.get(f"{node}/get-messages/{em}", headers=OKHTTP_HDRS, timeout=6)
                if r.status_code == 200 and len(r.text.strip()) > 4:
                    raw_text = r.text
                    break
    except Exception as e:
        raw_text = str(e)

    m = OTP_RE.search(raw_text or "")
    otp = m.group(1) if m else ""
    low_raw = (raw_text or "").lower()
    removed = ("did you just remove your email" in low_raw) or ("email address updated on your meta account" in low_raw)
    return {"ok": True, "otp": otp, "removed_notice": removed, "raw": (raw_text or "")[:900]}


# Reference to live PyWebView Meta browser window for direct 8-step execution & cookie clearing
META_WIN_REF = {"win": None, "auto": True, "state": {}}

AUTO_META_JS = r"""
(function(cfg){
  if(!cfg || !cfg.auto) return "paused";
  var b = (document.body && document.body.innerText) ? document.body.innerText.toLowerCase() : "";
  if(!b) return "loading";

  function setNativeVal(el, val){
    if(!el) return;
    el.focus();
    var d = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value');
    if(d && d.set) d.set.call(el, val); else el.value = val;
    el.dispatchEvent(new Event('input', {bubbles:true}));
    el.dispatchEvent(new Event('change', {bubbles:true}));
  }
  function clickBtn(txt, exact){
    var nodes = document.querySelectorAll('button, a, div[role=button], span');
    for(var i=nodes.length-1; i>=0; i--){
      var t = (nodes[i].innerText || '').trim().toLowerCase();
      if(!t) continue;
      if(exact ? (t === txt) : (t.indexOf(txt) !== -1)){
        nodes[i].click();
        return true;
      }
    }
    return false;
  }

  // Hide Add mobile number & clutter
  var els = document.querySelectorAll('a,button,div[role=button],span');
  for(var h=0; h<els.length; h++){
    var ht = (els[h].innerText || '').trim().toLowerCase();
    if(ht === 'add mobile number' || ht === 'add phone number') els[h].style.display = 'none';
  }

  if(b.indexOf('email deleted') !== -1 || b.indexOf('deleted email') !== -1){
    return "EMAIL_DELETED";
  }

  // Welcome screen -> Log in or create an account
  if((b.indexOf('ask meta ai') !== -1 || b.indexOf('get started') !== -1) && b.indexOf('log in') !== -1 && document.querySelectorAll('input').length <= 1){
    if(clickBtn('log in', false)) return "clicked_login";
  }

  // Step 1: 1st Email
  if(b.indexOf('mobile number or email') !== -1 || b.indexOf('continue with email') !== -1){
    clickBtn('continue with email', false);
    var em1 = document.querySelector('input[type=email], input[type=text]');
    if(em1 && !em1.value && cfg.primary_email){
      setNativeVal(em1, cfg.primary_email);
      setTimeout(function(){ clickBtn('next', true) || clickBtn('continue', true); }, 180);
      return "filled_email1";
    }
    if(em1 && em1.value.indexOf('@') !== -1){
      clickBtn('next', true) || clickBtn('continue', true);
      return "next_email1";
    }
  }

  if(b.indexOf('create new account') !== -1 && document.querySelectorAll('input').length === 0){
    if(clickBtn('create new account', false)) return "create_new";
  }

  // Step 2: Birthday + Password
  if(b.indexOf('password') !== -1 && (b.indexOf('birthday') !== -1 || b.indexOf('get started on meta ai') !== -1)){
    var pw = document.querySelector('input[type=password]');
    if(pw && !pw.value && cfg.password){
      setNativeVal(pw, cfg.password);
    }
    var selects = document.querySelectorAll('select');
    if(selects.length >= 3){
      for(var s=0; s<selects.length; s++){
        if(selects[s].options.length > 35){ selects[s].value = String(cfg.year || 1988); selects[s].dispatchEvent(new Event('change',{bubbles:true})); }
      }
    }
    if(pw && pw.value.length >= 4){
      clickBtn('continue', true) || clickBtn('next', true);
      return "submitted_dob_pass";
    }
  }

  // Step 3: Username details -> Confirm directly
  if(b.indexOf('edit your meta ai details') !== -1 || b.indexOf('name (optional)') !== -1){
    if(clickBtn('confirm', true) || clickBtn('continue', true)) return "confirmed_username";
  }

  // Step 4 & Step 6: 6-digit OTP
  if(b.indexOf('confirm your account') !== -1 || b.indexOf('confirmation code') !== -1 || b.indexOf('6-digit code') !== -1){
    var isFirst = b.indexOf('confirm your account') !== -1;
    var code = isFirst ? cfg.otp1 : cfg.otp2;
    if(code && code.length === 6){
      var boxes = document.querySelectorAll('input:not([type=hidden]):not([type=checkbox])');
      if(boxes.length >= 6){
        for(var k=0; k<6; k++) setNativeVal(boxes[k], code.charAt(k));
      } else if(boxes.length >= 1 && !boxes[0].value){
        setNativeVal(boxes[0], code);
      }
      setTimeout(function(){ clickBtn('continue', true) || clickBtn('next', true); }, 180);
      return isFirst ? "filled_otp1" : "filled_otp2";
    }
    return isFirst ? "WAIT_OTP1" : "WAIT_OTP2";
  }

  // Signed in -> Jump DIRECTLY to Accounts Center Contact Points!
  if(!cfg.jumped_ac && (b.indexOf('continue with meta ai') !== -1 || (b.indexOf('ask meta ai') !== -1 && b.indexOf('log in') === -1))){
    window.location.href = 'https://accountscenter.meta.com/personal_info/contact_points/';
    return "JUMPED_DIRECT_AC";
  }

  // Step 7B: Security password re-entry
  if(b.indexOf('for your security') !== -1 || b.indexOf('re-enter your password') !== -1){
    var spw = document.querySelector('input[type=password]');
    if(spw && !spw.value && cfg.password) setNativeVal(spw, cfg.password);
    clickBtn('continue', true);
    return "security_pass_continue";
  }

  // Step 5: Add 2nd Email inside Accounts Center
  if(b.indexOf('add email') !== -1 && (b.indexOf('enter email') !== -1 || document.querySelectorAll('input').length > 0)){
    var em2 = document.querySelector('input[type=email], input[type=text]');
    if(em2 && !em2.value && cfg.second_email){
      setNativeVal(em2, cfg.second_email);
    }
    var cbs = document.querySelectorAll('input[type=checkbox], [role=checkbox]');
    for(var c=0; c<cbs.length; c++){
      if(cbs[c].checked === false || cbs[c].getAttribute('aria-checked') === 'false') cbs[c].click();
    }
    if(em2 && em2.value.indexOf('@') !== -1){
      clickBtn('next', true);
      return "submitted_email2";
    }
  }

  // Step 7A: Delete email dialog
  if(b.indexOf('delete email') !== -1){
    if(clickBtn('delete', true) || clickBtn('delete email', false)) return "clicked_delete_email";
  }

  // Contact info hub
  if(b.indexOf('contact info') !== -1){
    if(cfg.primary_email && cfg.second_email && b.indexOf(cfg.second_email.toLowerCase()) !== -1){
      if(clickBtn(cfg.primary_email.toLowerCase(), false)) return "selected_old_email_to_delete";
    }
    if(clickBtn('add email', true) || clickBtn('add new contact info', false)) return "opening_add_email";
  }

  return "scanning";
})
"""


@app.route("/")
def index():
    return Response(STUDIO_HTML, mimetype="text/html")


@app.route("/admin")
def admin_route():
    return Response(ADMIN_HTML, mimetype="text/html")


@app.route("/api/gen_pair", methods=["POST"])
def api_gen_pair():
    b = request.get_json(force=True, silent=True) or {}
    p1 = b.get("first_provider", "ruby")
    p2 = b.get("second_provider", "baba")
    m1 = generate_mail(p1)
    m2 = generate_mail(p2)
    while m2.lower() == m1.lower():
        m2 = generate_mail(p2)
    yr = random.randint(1971, 1999)
    dob = f"{random.randint(1,28)} {random.choice(['Jan','Feb','Mar','Apr','May','Jun','Jul','Aug','Sep','Oct','Nov','Dec'])} {yr}"
    pw = b.get("password") or "asad1122"
    if b.get("random_pass"):
        pw = "Ad@" + "".join(random.choices("ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789", k=6))
    META_WIN_REF["state"] = {
        "auto": True,
        "primary_email": m1,
        "second_email": m2,
        "password": pw,
        "year": yr,
        "dob": dob,
        "otp1": "",
        "otp2": "",
        "jumped_ac": False,
    }
    return jsonify({"ok": True, "state": META_WIN_REF["state"]})


@app.route("/api/poll_otps", methods=["POST"])
def api_poll_otps():
    st = META_WIN_REF.get("state") or {}
    b = request.get_json(force=True, silent=True) or {}
    m1 = b.get("primary_email") or st.get("primary_email", "")
    m2 = b.get("second_email") or st.get("second_email", "")
    r1 = poll_inbox_otp(m1) if m1 else {"otp": ""}
    r2 = poll_inbox_otp(m2) if m2 else {"otp": "", "removed_notice": False}
    if r1.get("otp"):
        st["otp1"] = r1["otp"]
    if r2.get("otp") and r2["otp"] != st.get("otp1"):
        st["otp2"] = r2["otp"]
    return jsonify({"ok": True, "otp1": st.get("otp1", ""), "otp2": st.get("otp2", ""), "removed_notice": r2.get("removed_notice", False)})


@app.route("/api/launch_meta_window", methods=["POST"])
def api_launch_meta_window():
    b = request.get_json(force=True, silent=True) or {}
    target = b.get("url") or "https://www.meta.ai/"
    w = META_WIN_REF.get("win")
    if w is not None:
        try:
            if b.get("clear_cookies"):
                w.clear_cookies()
            w.load_url(target)
            return jsonify({"ok": True, "mode": "pywebview_reused"})
        except Exception:
            META_WIN_REF["win"] = None
    try:
        import webview
        nw = webview.create_window("Ruby AI Live Meta Runner", target, width=470, height=860, background_color="#000000")
        META_WIN_REF["win"] = nw
        return jsonify({"ok": True, "mode": "pywebview_opened"})
    except Exception:
        webbrowser.open(target)
        return jsonify({"ok": True, "mode": "external_browser"})


@app.route("/api/step_tick", methods=["POST"])
def api_step_tick():
    b = request.get_json(force=True, silent=True) or {}
    st = META_WIN_REF.setdefault("state", {})
    st.update({k: v for k, v in b.items() if v is not None})
    w = META_WIN_REF.get("win")
    status = "no_meta_window"
    if w is not None:
        try:
            res = w.evaluate_js(f"{AUTO_META_JS}({json.dumps(st)})")
            status = str(res or "ok")
            if status == "JUMPED_DIRECT_AC":
                st["jumped_ac"] = True
            elif status == "EMAIL_DELETED":
                save_completed_to_firebase(st)
                w.clear_cookies()
                w.load_url("https://www.meta.ai/")
        except Exception as e:
            status = f"note:{e}"
    return jsonify({"ok": True, "status": status, "state": st})


@app.route("/api/save_account", methods=["POST"])
def api_save_account():
    b = request.get_json(force=True, silent=True) or {}
    ok = save_completed_to_firebase(b)
    return jsonify({"ok": ok})


def save_completed_to_firebase(st: dict) -> bool:
    try:
        ts = str(int(time.time() * 1000))
        payload = {
            "email": st.get("second_email") or st.get("primary_email") or "",
            "password": st.get("password") or "asad1122",
            "dob": st.get("dob") or "15 May 1989",
            "old_deleted_email": st.get("primary_email") or "",
            "variant": "PC-STUDIO-EXE",
            "hwid": socket.gethostname(),
            "ts": int(ts),
        }
        if not payload["email"]:
            return False
        r = SESS.put(f"{FB_BASE}/adai_v8/accounts/{ts}.json", json=payload, timeout=6)
        return 200 <= r.status_code < 300
    except Exception:
        return False


def free_port(p=5098):
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        if s.connect_ex(("127.0.0.1", p)) != 0:
            return p
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind(("127.0.0.1", 0))
        return s.getsockname()[1]


if __name__ == "__main__":
    pt = free_port(5098)
    url = f"http://127.0.0.1:{pt}"
    threading.Thread(
        target=lambda: app.run(host="127.0.0.1", port=pt, debug=False, use_reloader=False, threaded=True),
        daemon=True,
    ).start()
    try:
        import webview
        webview.create_window("Ruby Manager • Ruby AI Studio PC", url, width=980, height=780, background_color="#000000")
        webview.start(private_mode=False)
    except Exception:
        webbrowser.open(url)
        threading.Event().wait()
