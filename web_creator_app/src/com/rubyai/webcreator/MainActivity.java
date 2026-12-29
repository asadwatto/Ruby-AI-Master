package com.rubyai.webcreator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.http.SslError;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Ruby Web Creator (Zero-Base-APK Pure Web Account Creator + Pay Wallet & Asad Admin V1 Sync)
 * - ZERO native C++ SSL pinning! Runs 100% pure WebView against meta.ai -> accountscenter.meta.com -> pay.facebook.com
 * - Built-in Asad Admin V1 Key PreloadV4_6023 1-by-1 Ruby/Baba Mail Engine + Fresh-Only OTP
 * - Built-in Pay / Meta Pay Wallet Direct Opener & Optional Card Auto-Filler
 * - Captures & displays live endpoints/cookies so you can inspect every web request cleanly
 */
public class MainActivity extends Activity {

    private static final String PREF = "ruby_web_creator_v13";
    private static final String DEF_FB = "https://asad-admin-8dc04-default-rtdb.firebaseio.com";
    private static final String ONETIME_KEY = "b9db03078622";
    private static final Pattern OTP_RE = Pattern.compile("\\b(\\d{6})\\b");

    private static final String[] RUBY_DOMS = {
            "gemail.cfd", "gmail.cfd", "cemail.cfd", "amail.cfd", "pemail.cfd",
            "demail.cfd", "mylife.cfd", "shaja.cfd", "flashysl.sbs", "subsb.sbs"
    };
    private static final String[] EMERALD_DOMS = {
            "rommiui.com", "oemails.com", "yanemail.com", "gmail10p.com", "owinero.com", "oegmail.com"
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private WebView webView;
    private TextView statusTv;
    private TextView autoBtn;
    private TextView savedBtn;

    private String fbUrl = DEF_FB;
    private String asadKey = "";
    private int rubyMax = 200;
    private int babaMax = 400;
    private int rubyIdx = 1;
    private int babaIdx = 1;
    private String asadPrefix = "";
    private int asadStartNo = 1;

    private boolean autoOn = true;
    private String primaryEmail = "";
    private String secondEmail = "";
    private String activePass = "Asad1122";
    private int birthYear = 1990;
    private String birthLabel = "15 May 1990";

    private String otp1 = "";
    private String otp2 = "";
    private String baselineOtp1 = "";
    private String baselineOtp2 = "";
    private boolean jumpedAc = false;
    private boolean secondAdded = false;
    private boolean openPayBeforeReset = false;
    private boolean jumpedPay = false;
    private String cardNumber = "";
    private String cardExp = "";
    private String cardCvv = "";
    private String cardZip = "";

    private int savedCount = 0;
    private boolean pollBusy = false;
    private String emeraldBoxId = "";
    private final List<String> savedList = new ArrayList<String>();
    private final List<String> capturedUrls = new ArrayList<String>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(Color.parseColor("#05070E"));
            getWindow().setNavigationBarColor(Color.parseColor("#05070E"));
        }
        loadPrefs();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#05070E"));

        // Top Control Header
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.VERTICAL);
        top.setBackgroundColor(Color.parseColor("#0B1020"));
        int p = dp(8);
        top.setPadding(p, p, p, p);

        LinearLayout r1 = new LinearLayout(this);
        r1.setOrientation(LinearLayout.HORIZONTAL);
        r1.setGravity(Gravity.CENTER_VERTICAL);

        autoBtn = chip(autoOn ? "\u26A1 Auto ON" : "Paused", autoOn ? "#1B5E20" : "#37474F", "#00E676");
        autoBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                autoOn = !autoOn;
                savePrefs();
                refreshUi();
            }
        });
        r1.addView(autoBtn);

        TextView newRoundBtn = chip("\uD83D\uDD04 New Round", "#C62828", "#FFEB3B");
        gap(newRoundBtn);
        newRoundBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { startFreshAccountRound(false); }
        });
        r1.addView(newRoundBtn);

        TextView acBtn = chip("\u2709 Contact Info", "#0D47A1", "#00E5FF");
        gap(acBtn);
        acBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                jumpedAc = true;
                webView.loadUrl("https://accountscenter.meta.com/personal_info/contact_points/");
            }
        });
        r1.addView(acBtn);

        TextView payBtn = chip("\uD83D\uDCB3 Pay Wallet", "#4A148C", "#FFD54F");
        gap(payBtn);
        payBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openPayWalletMenu(); }
        });
        r1.addView(payBtn);

        TextView keyBtn = chip("\uD83D\uDD11 Key/Cfg", "#004D40", "#64FFDA");
        gap(keyBtn);
        keyBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openKeyAndConfigDialog(); }
        });
        r1.addView(keyBtn);

        savedBtn = chip("\uD83D\uDCBE " + savedCount, "#00838F", "#00E5FF");
        gap(savedBtn);
        savedBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openSavedAndApiDialog(); }
        });
        r1.addView(savedBtn);

        top.addView(r1);

        statusTv = new TextView(this);
        statusTv.setTextColor(Color.parseColor("#80D8FF"));
        statusTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f);
        statusTv.setTypeface(Typeface.DEFAULT_BOLD);
        statusTv.setPadding(dp(2), dp(5), dp(2), 0);
        statusTv.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                String m = secondEmail.length() > 0 ? secondEmail : primaryEmail;
                if (m.length() > 0) copyStr(m);
            }
        });
        top.addView(statusTv);
        root.addView(top);

        // Pure Unpinned WebView
        webView = new WebView(this);
        webView.setBackgroundColor(Color.parseColor("#05070E"));
        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        if (Build.VERSION.SDK_INT >= 21) cm.setAcceptThirdPartyCookies(webView, true);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setUserAgentString("Mozilla/5.0 (Linux; Android 14; Pixel 8 Pro) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36");

        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedSslError(WebView view, SslErrorHandler hSsl, SslError err) {
                // Zero SSL pinning inside Web Creator: works seamlessly with Reqable / HttpCanary / Proxy!
                hSsl.proceed();
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest req) {
                try {
                    if (Build.VERSION.SDK_INT >= 21 && req != null && req.getUrl() != null) {
                        String u = req.getUrl().toString();
                        if (u.contains("graphql") || u.contains("contact_points") || u.contains("pay") || u.contains("billing") || u.contains("auth")) {
                            synchronized (capturedUrls) {
                                String line = req.getMethod() + " " + (u.length() > 120 ? u.substring(0, 120) : u);
                                if (capturedUrls.isEmpty() || !capturedUrls.get(0).equals(line)) {
                                    capturedUrls.add(0, line);
                                    if (capturedUrls.size() > 60) capturedUrls.remove(capturedUrls.size() - 1);
                                }
                            }
                        }
                    }
                } catch (Throwable ignored) {}
                return super.shouldInterceptRequest(view, req);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (url != null && url.contains("ruby_email_deleted_done")) {
                    if (openPayBeforeReset && !jumpedPay) {
                        jumpedPay = true;
                        Toast.makeText(MainActivity.this, "Email Updated! Opening Meta Pay Wallet...", Toast.LENGTH_SHORT).show();
                        view.loadUrl("https://accountscenter.meta.com/meta_pay_wallet/");
                    } else {
                        startFreshAccountRound(true);
                    }
                }
            }
        });

        root.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);

        syncAsadAdminKeyAsync();
        prepareNewEmailsAsync();
        webView.loadUrl("https://www.meta.ai/");
        startAutomationLoop();
    }

    private void openPayWalletMenu() {
        String[] items = {
                "1. Open Meta Pay Wallet (accountscenter.meta.com/meta_pay_wallet)",
                "2. Open Add Payment Method / Card (pay.facebook.com)",
                "3. Open Ads Billing & Payment Settings",
                "4. Configure Card Auto-Fill & Auto-Open Pay After Email Swap (" + (openPayBeforeReset ? "ON" : "OFF") + ")"
        };
        new AlertDialog.Builder(this)
                .setTitle("Ruby Pay Wallet & Card Manager")
                .setItems(items, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        if (which == 0) webView.loadUrl("https://accountscenter.meta.com/meta_pay_wallet/");
                        else if (which == 1) webView.loadUrl("https://pay.facebook.com/");
                        else if (which == 2) webView.loadUrl("https://business.facebook.com/billing_hub/payment_settings");
                        else openCardAutoFillDialog();
                    }
                })
                .show();
    }

    private void openCardAutoFillDialog() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        ll.setPadding(p, p, p, p);

        final EditText numEt = new EditText(this);
        numEt.setText(cardNumber);
        numEt.setHint("Card Number (Optional for Pay Wallet Auto-Fill)");
        ll.addView(numEt);

        final EditText expEt = new EditText(this);
        expEt.setText(cardExp);
        expEt.setHint("MM/YY (e.g. 08/29)");
        ll.addView(expEt);

        final EditText cvvEt = new EditText(this);
        cvvEt.setText(cardCvv);
        cvvEt.setHint("CVV (3 or 4 digits)");
        ll.addView(cvvEt);

        final EditText zipEt = new EditText(this);
        zipEt.setText(cardZip);
        zipEt.setHint("Billing ZIP / Postal Code (Optional)");
        ll.addView(zipEt);

        new AlertDialog.Builder(this)
                .setTitle("Pay Wallet Card Auto-Fill (" + (openPayBeforeReset ? "Auto-Open Pay: ON" : "Auto-Open Pay: OFF") + ")")
                .setView(ll)
                .setPositiveButton("Save Card Config", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        cardNumber = numEt.getText().toString().trim();
                        cardExp = expEt.getText().toString().trim();
                        cardCvv = cvvEt.getText().toString().trim();
                        cardZip = zipEt.getText().toString().trim();
                        savePrefs();
                        Toast.makeText(MainActivity.this, "Pay Wallet Config Saved!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNeutralButton(openPayBeforeReset ? "Turn Auto-Pay OFF" : "Turn Auto-Pay ON", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        openPayBeforeReset = !openPayBeforeReset;
                        savePrefs();
                        Toast.makeText(MainActivity.this, "Open Pay Wallet Before Reset: " + (openPayBeforeReset ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void openKeyAndConfigDialog() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        int p = dp(14);
        ll.setPadding(p, p, p, p);

        final EditText kEt = new EditText(this);
        kEt.setText(asadKey);
        kEt.setHint("Asad Admin V1 Key (e.g. Asad-XXXX)");
        ll.addView(kEt);

        final EditText pwEt = new EditText(this);
        pwEt.setText(activePass);
        pwEt.setHint("Account Password (e.g. Asad1122)");
        ll.addView(pwEt);

        final EditText fbEt = new EditText(this);
        fbEt.setText(fbUrl);
        fbEt.setHint("Firebase DB URL");
        ll.addView(fbEt);

        final EditText rSeqEt = new EditText(this);
        rSeqEt.setText(String.valueOf(rubyIdx));
        rSeqEt.setHint("Ruby Start # (Current)");
        ll.addView(rSeqEt);

        final EditText bSeqEt = new EditText(this);
        bSeqEt.setText(String.valueOf(babaIdx));
        bSeqEt.setHint("Baba Start # (Current)");
        ll.addView(bSeqEt);

        new AlertDialog.Builder(this)
                .setTitle("Ruby Web Creator • Asad Admin V1 Sync")
                .setView(ll)
                .setPositiveButton("Save & Sync", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        asadKey = kEt.getText().toString().trim();
                        String npw = pwEt.getText().toString().trim();
                        if (npw.length() >= 4) activePass = npw;
                        String nfb = fbEt.getText().toString().trim().replaceAll("/+$", "");
                        if (nfb.startsWith("https://")) fbUrl = nfb;
                        try { rubyIdx = Math.max(1, Integer.parseInt(rSeqEt.getText().toString().trim())); } catch (Throwable ignored) {}
                        try { babaIdx = Math.max(1, Integer.parseInt(bSeqEt.getText().toString().trim())); } catch (Throwable ignored) {}
                        savePrefs();
                        syncAsadAdminKeyAsync();
                        prepareNewEmailsAsync();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void openSavedAndApiDialog() {
        ScrollView sv = new ScrollView(this);
        TextView tv = new TextView(this);
        int p = dp(14);
        tv.setPadding(p, p, p, p);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.2f);

        StringBuilder sb = new StringBuilder();
        sb.append("=== SAVED ACCOUNTS (").append(savedCount).append(") ===\n");
        for (int i = 0; i < savedList.size(); i++) {
            sb.append("#").append(i + 1).append(" ").append(savedList.get(i)).append("\n");
        }
        sb.append("\n=== LIVE CAPTURED WEB ENDPOINTS (NO SSL PINNING) ===\n");
        String ck = CookieManager.getInstance().getCookie("https://accountscenter.meta.com");
        sb.append("Session Cookies: ").append(ck != null ? ck : "(Login first)").append("\n\n");
        synchronized (capturedUrls) {
            for (int i = 0; i < capturedUrls.size(); i++) {
                sb.append("• ").append(capturedUrls.get(i)).append("\n");
            }
        }
        tv.setText(sb.toString());
        sv.addView(tv);

        new AlertDialog.Builder(this)
                .setTitle("Saved Accounts & Captured Web APIs")
                .setView(sv)
                .setPositiveButton("Copy Accounts", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        StringBuilder cp = new StringBuilder();
                        for (int i = 0; i < savedList.size(); i++) cp.append(savedList.get(i)).append("\n");
                        copyStr(cp.toString());
                    }
                })
                .setNeutralButton("Copy Cookies/APIs", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        copyStr(tv.getText().toString());
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void startFreshAccountRound(boolean completedPrev) {
        if (completedPrev) {
            savedCount++;
            String finalEm = secondEmail.length() > 0 ? secondEmail : primaryEmail;
            String rec = finalEm + " | " + activePass + " | " + birthLabel;
            savedList.add(0, rec);
            pushCompletedToCloudAsync(finalEm, activePass, birthLabel, primaryEmail);
        }
        otp1 = "";
        otp2 = "";
        jumpedAc = false;
        secondAdded = false;
        jumpedPay = false;
        Random r = new Random();
        birthYear = 1975 + r.nextInt(22);
        birthLabel = (1 + r.nextInt(28)) + " May " + birthYear;
        savePrefs();
        refreshUi();

        try {
            CookieManager cm = CookieManager.getInstance();
            cm.removeAllCookies(null);
            cm.flush();
            WebStorage.getInstance().deleteAllData();
        } catch (Throwable ignored) {}

        prepareNewEmailsAsync();
        webView.loadUrl("https://www.meta.ai/");
    }

    private void prepareNewEmailsAsync() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                String m1, m2;
                if (asadKey != null && asadKey.trim().length() >= 3) {
                    if (rubyIdx > Math.max(1, rubyMax)) rubyIdx = 1;
                    if (babaIdx > Math.max(1, babaMax)) babaIdx = 1;
                    m1 = genPreloadV4Mail("ruby", rubyIdx++);
                    m2 = genPreloadV4Mail("baba", babaIdx++);
                } else {
                    Random r = new Random();
                    String p1 = "rb" + (char) ('a' + r.nextInt(26)) + (1000 + r.nextInt(8999));
                    String p2 = "ba" + (char) ('a' + r.nextInt(26)) + (1000 + r.nextInt(8999));
                    m1 = p1 + "@" + RUBY_DOMS[r.nextInt(RUBY_DOMS.length)];
                    m2 = p2 + "@downloaderbaba.com";
                }
                baselineOtp1 = extractOtp(fetchInboxRaw(m1));
                baselineOtp2 = extractOtp(fetchInboxRaw(m2));
                primaryEmail = m1;
                secondEmail = m2;
                otp1 = "";
                otp2 = "";
                savePrefs();
                handler.post(new Runnable() {
                    @Override public void run() { refreshUi(); }
                });
            }
        }).start();
    }

    private String genPreloadV4Mail(String prov, int idx1) {
        int seqNum = Math.max(1, asadStartNo) + idx1 - 1;
        String dom = "baba".equalsIgnoreCase(prov) ? "downloaderbaba.com" : "gemail.cfd";
        String cleanPre = asadPrefix != null ? asadPrefix.trim().toLowerCase(Locale.US).replaceAll("[^a-z0-9._-]", "") : "";
        if (cleanPre.length() > 0) return cleanPre + seqNum + "@" + dom;
        try {
            String alphabet = "abcdefghjkmnpqrstuvwxyz23456789";
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec("PreloadV4_6023".getBytes("UTF-8"), "HmacSHA256"));
            byte[] dig = mac.doFinal((asadKey.trim().toUpperCase(Locale.US) + "_" + prov + "_" + seqNum).getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(6);
            for (int j = 0; j < 6; j++) sb.append(alphabet.charAt((dig[j] & 0xFF) % alphabet.length()));
            return sb.toString() + seqNum + "@" + dom;
        } catch (Throwable t) {
            return "ruby" + seqNum + "@" + dom;
        }
    }

    private void pollOtpsBackground() {
        if (pollBusy) return;
        pollBusy = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    if (primaryEmail.length() > 4 && otp1.isEmpty() && !jumpedAc) {
                        String c1 = extractOtp(fetchInboxRaw(primaryEmail));
                        if (c1.length() == 6 && !c1.equals(baselineOtp1)) otp1 = c1;
                    }
                    if (secondEmail.length() > 4 && otp2.isEmpty() && jumpedAc) {
                        String c2 = extractOtp(fetchInboxRaw(secondEmail));
                        if (c2.length() == 6 && !c2.equals(baselineOtp2) && !c2.equals(otp1)) otp2 = c2;
                    }
                    handler.post(new Runnable() {
                        @Override public void run() { refreshUi(); }
                    });
                } finally {
                    pollBusy = false;
                }
            }
        }).start();
    }

    private void startAutomationLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (autoOn && webView != null) {
                        pollOtpsBackground();
                        runWebStepJs();
                    }
                } catch (Throwable ignored) {}
                handler.postDelayed(this, 1100L);
            }
        }, 1200L);
    }

    private void runWebStepJs() {
        String sEm1 = escJs(primaryEmail);
        String sEm2 = escJs(secondEmail);
        String sPw = escJs(activePass);
        String sO1 = escJs(otp1);
        String sO2 = escJs(otp2);
        String sCard = escJs(cardNumber);
        String sExp = escJs(cardExp);
        String sCvv = escJs(cardCvv);
        String sZip = escJs(cardZip);

        String js = "(function(){"
                + "var b=(document.body&&document.body.innerText)?document.body.innerText.toLowerCase():'';"
                + "if(!b)return;"
                + "function setV(el,v){if(!el||!v)return;el.focus();var d=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value');if(d&&d.set)d.set.call(el,v);else el.value=v;el.dispatchEvent(new Event('input',{bubbles:true}));el.dispatchEvent(new Event('change',{bubbles:true}));}"
                + "function clk(t,ex){var ns=document.querySelectorAll('button,a,div[role=button],span');for(var i=ns.length-1;i>=0;i--){var s=(ns[i].innerText||'').trim().toLowerCase();if(!s)continue;if(s.indexOf('google')!==-1||s==='add mobile number')continue;if(ex?(s===t):(s.indexOf(t)!==-1)){ns[i].click();return true;}}return false;}"
                + "if(b.indexOf('email deleted')!==-1||b.indexOf('deleted email')!==-1||b.indexOf('deleted your email')!==-1){window.location.href='about:blank#ruby_email_deleted_done';return;}"
                // Optional Pay Wallet Card Auto-Fill when on Meta Pay / Add Card page
                + "if('" + sCard + "'.length>=12&&(b.indexOf('card number')!==-1||b.indexOf('debit or credit')!==-1)){"
                + "  var insP=document.querySelectorAll('input:not([type=hidden])');"
                + "  for(var p=0;p<insP.length;p++){var ph=((insP[p].placeholder||'')+(insP[p].name||'')+(insP[p].getAttribute('aria-label')||'')).toLowerCase();"
                + "    if(!insP[p].value){if(ph.indexOf('card')!==-1||p===0)setV(insP[p],'" + sCard + "');else if(ph.indexOf('mm')!==-1||ph.indexOf('exp')!==-1)setV(insP[p],'" + sExp + "');else if(ph.indexOf('cvv')!==-1||ph.indexOf('security')!==-1)setV(insP[p],'" + sCvv + "');else if(ph.indexOf('zip')!==-1||ph.indexOf('postal')!==-1)setV(insP[p],'" + sZip + "');}"
                + "  }"
                + "  return;"
                + "}"
                // Welcome -> Log in
                + "if((b.indexOf('ask meta ai')!==-1||b.indexOf('get started')!==-1)&&b.indexOf('log in')!==-1&&document.querySelectorAll('input').length<=1){if(clk('log in',false))return;}"
                // Step 1: 1st Email
                + "if(b.indexOf('mobile number or email')!==-1||b.indexOf('continue with email')!==-1){"
                + "  clk('continue with email',false);"
                + "  var e1=document.querySelector('input[type=email],input[type=text]');"
                + "  if(e1&&!e1.value&&'" + sEm1 + "'.length>4){setV(e1,'" + sEm1 + "');return;}"
                + "  if(e1&&e1.value.indexOf('@')!==-1&&!window.__rbE1Next){window.__rbE1Next=1;clk('next',true)||clk('continue',true);return;}"
                + "}"
                + "if(b.indexOf('create new account')!==-1&&document.querySelectorAll('input').length===0){if(clk('create new account',false))return;}"
                // Step 2: DOB + Password
                + "if(b.indexOf('password')!==-1&&(b.indexOf('birthday')!==-1||b.indexOf('get started on meta ai')!==-1)){"
                + "  var pw=document.querySelector('input[type=password]');if(pw&&!pw.value)setV(pw,'" + sPw + "');"
                + "  var sels=document.querySelectorAll('select');for(var s=0;s<sels.length;s++){if(sels[s].options.length>35&&sels[s].value!=='" + birthYear + "'){sels[s].value='" + birthYear + "';sels[s].dispatchEvent(new Event('change',{bubbles:true}));}}"
                + "  if(pw&&pw.value.length>=4&&!window.__rbDobSent){window.__rbDobSent=1;clk('continue',true)||clk('next',true);return;}"
                + "}"
                // Step 3: Confirm details
                + "if(b.indexOf('edit your meta ai details')!==-1||b.indexOf('name (optional)')!==-1){if(!window.__rbDet){window.__rbDet=1;clk('confirm',true)||clk('continue',true);}return;}"
                // Step 4 & Step 6: OTP
                + "if(b.indexOf('confirm your account')!==-1||b.indexOf('confirmation code')!==-1||b.indexOf('6-digit')!==-1){"
                + "  var is1=b.indexOf('confirm your account')!==-1;"
                + "  var cd=is1?'" + sO1 + "':'" + sO2 + "';"
                + "  if(cd.length===6&&!window['__rbOtp'+cd]){"
                + "    var bx=document.querySelectorAll('input:not([type=hidden]):not([type=checkbox])');"
                + "    if(bx.length>=6){for(var k=0;k<6;k++)setV(bx[k],cd.charAt(k));}else if(bx.length>=1)setV(bx[0],cd);"
                + "    window['__rbOtp'+cd]=1;setTimeout(function(){clk('continue',true)||clk('next',true);},250);"
                + "  }"
                + "  return;"
                + "}"
                // Post login -> Jump directly to Accounts Center Contact Info
                + "if(location.hostname.indexOf('meta.ai')!==-1&&(b.indexOf('continue with meta ai')!==-1||(b.indexOf('ask meta ai')!==-1&&b.indexOf('log in')===-1))){"
                + "  window.location.href='https://accountscenter.meta.com/personal_info/contact_points/';return;"
                + "}"
                // Security password re-entry
                + "if(b.indexOf('for your security')!==-1||b.indexOf('re-enter your password')!==-1){"
                + "  if(window.__rbSecPw)return;var spw=document.querySelector('input[type=password]');"
                + "  if(spw&&!spw.value)setV(spw,'" + sPw + "');window.__rbSecPw=1;clk('continue',true);return;"
                + "}"
                // Add 2nd Email
                + "if(b.indexOf('add email')!==-1&&(b.indexOf('enter email')!==-1||document.querySelectorAll('input').length>0)){"
                + "  var e2=document.querySelector('input[type=email],input[type=text]');"
                + "  if(e2&&!e2.value&&'" + sEm2 + "'.length>4)setV(e2,'" + sEm2 + "');"
                + "  var cbs=document.querySelectorAll('input[type=checkbox],[role=checkbox]');"
                + "  for(var x=0;x<cbs.length;x++){if(cbs[x].checked===false||cbs[x].getAttribute('aria-checked')==='false')cbs[x].click();}"
                + "  if(e2&&e2.value.indexOf('@')!==-1&&!window.__rbE2Next){window.__rbE2Next=1;clk('next',true);}"
                + "  return;"
                + "}"
                // One-shot Delete old email
                + "if(b.indexOf('delete email')!==-1){"
                + "  var pop=(b.indexOf('cancel')!==-1||b.indexOf('no longer be able')!==-1);"
                + "  if(pop&&!window.__rbDel2){window.__rbDel2=1;clk('delete',true);}else if(!pop&&!window.__rbDel1){window.__rbDel1=1;clk('delete email',true);}"
                + "  return;"
                + "}"
                // Contact info hub
                + "if(b.indexOf('contact info')!==-1){"
                + "  if('" + sEm1.toLowerCase(Locale.US) + "'.length>4&&'" + sEm2.toLowerCase(Locale.US) + "'.length>4&&b.indexOf('" + sEm2.toLowerCase(Locale.US) + "')!==-1){"
                + "    if(!window.__rbTapOld){window.__rbTapOld=1;clk('" + sEm1.toLowerCase(Locale.US) + "',false);}return;"
                + "  }"
                + "  clk('add email',true)||clk('add new contact info',false);"
                + "}"
                + "})();";
        if (webView.getUrl() != null && webView.getUrl().contains("accountscenter.meta.com")) {
            jumpedAc = true;
        }
        webView.evaluateJavascript(js, null);
    }

    private void syncAsadAdminKeyAsync() {
        if (asadKey == null || asadKey.trim().length() < 3) return;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String up = asadKey.trim().toUpperCase(Locale.US);
                    String raw = httpReq("GET", fbUrl + "/asad_cloud/clients/" + URLEncoder.encode(up, "UTF-8") + ".json", null);
                    if (raw != null && raw.length() > 5 && !"null".equals(raw)) {
                        Matcher mr = Pattern.compile("\"ruby\"\\s*:\\s*(\\d+)").matcher(raw);
                        if (mr.find()) rubyMax = Integer.parseInt(mr.group(1));
                        Matcher mb = Pattern.compile("\"baba\"\\s*:\\s*(\\d+)").matcher(raw);
                        if (mb.find()) babaMax = Integer.parseInt(mb.group(1));
                        Matcher mpw = Pattern.compile("\"default_password\"\\s*:\\s*\"([^\"]+)\"").matcher(raw);
                        if (mpw.find()) activePass = mpw.group(1);
                        Matcher mpre = Pattern.compile("\"preload_prefix\"\\s*:\\s*\"([^\"]*)\"").matcher(raw);
                        if (mpre.find()) asadPrefix = mpre.group(1);
                        savePrefs();
                        handler.post(new Runnable() {
                            @Override public void run() { refreshUi(); }
                        });
                    }
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    private void pushCompletedToCloudAsync(final String em, final String pw, final String dob, final String oldM) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long nowMs = System.currentTimeMillis();
                    String hwid = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
                    String p1 = "{\"email\":\"" + escJs(em) + "\",\"password\":\"" + escJs(pw) + "\",\"dob\":\"" + escJs(dob) + "\",\"old_deleted_email\":\"" + escJs(oldM) + "\",\"variant\":\"RUBY-WEB-CREATOR\",\"ts\":" + nowMs + "}";
                    httpReq("PUT", fbUrl + "/adai_v8/accounts/" + nowMs + ".json", p1);

                    String kNode = (asadKey != null && asadKey.trim().length() >= 3) ? asadKey.trim().toUpperCase(Locale.US) : "PERSONAL";
                    String emId = em.toLowerCase(Locale.US).replaceAll("[^a-z0-9_-]", "_");
                    String tsFmt = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a", Locale.US).format(new Date(nowMs));
                    String p2 = "{\"email\":\"" + escJs(em) + "\",\"password\":\"" + escJs(pw) + "\",\"provider\":\"baba\",\"step\":3,\"verified\":true,\"star\":\"gold\",\"use_count\":1,\"manual_done\":true,\"app\":\"Ruby Web Creator\",\"hwid\":\"" + escJs(hwid) + "\",\"updated_at\":\"" + escJs(tsFmt) + "\",\"ts_epoch\":" + (nowMs / 1000L) + "}";
                    httpReq("PUT", fbUrl + "/asad_cloud/account_logs/" + URLEncoder.encode(kNode, "UTF-8") + "/" + emId + ".json", p2);
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    private String fetchInboxRaw(String em) {
        try {
            String low = em.toLowerCase(Locale.US);
            if (low.endsWith("@downloaderbaba.com")) {
                String q = URLEncoder.encode(em, "UTF-8");
                String r = httpReq("GET", "https://downloaderbaba.com/worker/?email=" + q, null);
                if (r.length() < 8) r = httpReq("GET", "https://downloaderbaba.com/api/messages/" + q, null);
                return r;
            }
            String r = httpReq("GET", "http://62.169.24.220:3000/get-messages/" + em, null);
            if (r.length() < 8) r = httpReq("GET", "http://82.180.144.220:3000/get-messages/" + em, null);
            return r;
        } catch (Throwable t) { return ""; }
    }

    private String extractOtp(String raw) {
        if (raw == null) return "";
        Matcher m = OTP_RE.matcher(raw);
        return m.find() ? m.group(1) : "";
    }

    private String httpReq(String method, String urlStr, String body) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(urlStr).openConnection();
            c.setRequestMethod(method);
            c.setConnectTimeout(5500);
            c.setReadTimeout(5500);
            c.setRequestProperty("User-Agent", "okhttp/4.12.0");
            if (body != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                OutputStream os = c.getOutputStream();
                os.write(body.getBytes("UTF-8"));
                os.close();
            }
            int code = c.getResponseCode();
            BufferedReader br = new BufferedReader(new InputStreamReader(code >= 200 && code < 400 ? c.getInputStream() : c.getErrorStream()));
            StringBuilder sb = new StringBuilder();
            String ln;
            while ((ln = br.readLine()) != null) sb.append(ln);
            br.close();
            return sb.toString();
        } catch (Throwable t) { return ""; } finally { if (c != null) c.disconnect(); }
    }

    private void refreshUi() {
        if (autoBtn != null) {
            autoBtn.setText(autoOn ? "\u26A1 Auto ON" : "Paused");
            styleChip(autoBtn, autoOn ? "#1B5E20" : "#37474F", "#00E676");
        }
        if (savedBtn != null) savedBtn.setText("\uD83D\uDCBE " + savedCount);
        if (statusTv != null) {
            statusTv.setText("1st: " + primaryEmail + (otp1.length() == 6 ? " [" + otp1 + "]" : "")
                    + "  \u2192  2nd: " + secondEmail + (otp2.length() == 6 ? " [" + otp2 + "]" : "")
                    + "  | PW: " + activePass);
        }
    }

    private void loadPrefs() {
        SharedPreferences sp = getSharedPreferences(PREF, MODE_PRIVATE);
        fbUrl = sp.getString("fb_url", DEF_FB);
        asadKey = sp.getString("asad_key", "");
        activePass = sp.getString("pass", "Asad1122");
        rubyIdx = sp.getInt("ruby_idx", 1);
        babaIdx = sp.getInt("baba_idx", 1);
        rubyMax = sp.getInt("ruby_max", 200);
        babaMax = sp.getInt("baba_max", 400);
        asadPrefix = sp.getString("asad_pre", "");
        savedCount = sp.getInt("saved_cnt", 0);
        openPayBeforeReset = sp.getBoolean("open_pay", false);
        cardNumber = sp.getString("c_num", "");
        cardExp = sp.getString("c_exp", "");
        cardCvv = sp.getString("c_cvv", "");
        cardZip = sp.getString("c_zip", "");
    }

    private void savePrefs() {
        getSharedPreferences(PREF, MODE_PRIVATE).edit()
                .putString("fb_url", fbUrl)
                .putString("asad_key", asadKey)
                .putString("pass", activePass)
                .putInt("ruby_idx", rubyIdx)
                .putInt("baba_idx", babaIdx)
                .putInt("ruby_max", rubyMax)
                .putInt("baba_max", babaMax)
                .putString("asad_pre", asadPrefix)
                .putInt("saved_cnt", savedCount)
                .putBoolean("open_pay", openPayBeforeReset)
                .putString("c_num", cardNumber)
                .putString("c_exp", cardExp)
                .putString("c_cvv", cardCvv)
                .putString("c_zip", cardZip)
                .apply();
    }

    private void copyStr(String s) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ruby_web", s));
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private String escJs(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("'", "\\'").replace("\"", "\\\"");
    }

    private TextView chip(String t, String bg, String bdr) {
        TextView tv = new TextView(this);
        tv.setText(t);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.2f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(7), dp(4), dp(7), dp(4));
        styleChip(tv, bg, bdr);
        return tv;
    }

    private void styleChip(TextView tv, String bg, String bdr) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bg));
        gd.setCornerRadius(dp(10));
        gd.setStroke(dp(1), Color.parseColor(bdr));
        tv.setBackground(gd);
    }

    private void gap(View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(4);
        v.setLayoutParams(lp);
    }

    private int dp(float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) webView.goBack();
        else super.onBackPressed();
    }
}
