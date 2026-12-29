package com.ad.mod;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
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
import android.text.InputType;
import android.util.Base64;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebStorage;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.HttpURLConnection;
import java.net.NetworkInterface;
import java.net.URL;
import java.net.URLEncoder;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

/**
 * AD AI V12 Unified Engine (My-Ai Repo Complete Fix Edition)
 * - All 4 APKs (AD AI Pro, V1, V2, Gemini) Guaranteed HUD Boot + Top-Z Elevation (Never hidden behind sheets)
 * - Notification Blocker Highlighted & Stripped at Manifest + Runtime UI
 * - Instant Force-Reset Highlighted Button + One-Shot Delete Guard (Zero background repeat clicks!)
 * - Single-Pass Birthday Guard (Never opens DatePicker a 2nd time)
 * - Instant Direct Jump to Contact Info Right After Login
 * - Native Asad Admin V1 Integration (asad_cloud/clients/<KEY> PreloadV4_6023 1-by-1 Ruby/Baba Counts, Prefix, Pass, VPN Guard & Logs)
 */
public class AdUltraEngine implements Application.ActivityLifecycleCallbacks {

    private static final String PREF_NAME = "ruby_suite_v13";
    private static final String HUD_TAG = "ADAI_HUD_V12";
    private static final String DIRECT_AC_TAG = "ADAI_DIRECT_AC_V12";
    private static final String LOCK_TAG = "ADAI_LOCK_V12";

    private static final String DEFAULT_FB_BASE = "https://asad-admin-8dc04-default-rtdb.firebaseio.com";
    private static final String VARIANT_TAG = "RUBY-CLONE-1";
    private static final String ACCENT_HEX = "#00E5FF";
    private static final String MASTER_UNLOCK_PASS = "Asad1234@";
    private static final String ONETIME_KEY = "b9db03078622";

    private static final String[] FORBIDDEN_CLICK_TARGETS = {
            "continue with google", "sign in with google", "login with google", "google account",
            "meta security checkup", "security checkup", "change password", "two-factor",
            "passkey", "where you're logged in", "saved login", "login alerts",
            "emails from meta", "cross-profile experiences", "your information and permissions",
            "meta pay", "subscriptions", "manage account", "ad preferences",
            "add mobile number", "add phone"
    };

    private static final String[] RUBY_DOMAINS = {
            "gemail.cfd", "gmail.cfd", "cemail.cfd", "amail.cfd", "pemail.cfd",
            "demail.cfd", "mylife.cfd", "shaja.cfd", "flashysl.sbs", "subsb.sbs",
            "hsinaamgi.sbs", "astda.space", "aibda.store", "ggmm.site", "sadas.cyou",
            "babja.cyou", "shaja.cyou", "aibin.buzz", "alowe.buzz"
    };
    private static final String[] EMERALD_DOMAINS = {
            "rommiui.com", "oemails.com", "yanemail.com", "gmail10p.com",
            "owinero.com", "oegmail.com", "suemail.com", "vonwo.com",
            "groenleer.com", "bwmyga.com", "ruutukf.com", "gmeenramy.com",
            "olipii.com", "ooynib.com", "tanpony.com", "ripelane.com"
    };

    private static final Pattern EMAIL_REGEX =
            Pattern.compile("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}");
    private static final Pattern OTP_REGEX = Pattern.compile("\\b(\\d{6})\\b");

    private static AdUltraEngine instance;
    private final Application app;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Activity currentActivity;

    private String fbBaseUrl = DEFAULT_FB_BASE;
    private boolean ultraAuto = true;
    private boolean apiAutoMail = true;
    private String apiMailProvider = "asad_key"; // asad_key | ruby | baba | emerald | clip
    private boolean autoBlockNotifications = true;
    private boolean directJumpAcOnLogin = true;
    private boolean compactLiftOn = true;
    private boolean hudMinimized = false;
    private boolean mailDrawerOpen = true;
    private int hudPosX = -1;
    private int hudPosY = -1;

    // Asad Admin V1 Key & Preloaded 1-by-1 State
    private String asadAdminKey = "";
    private String asadClientMode = "preloaded_1by1";
    private int rubyAssignedCnt = 200;
    private int babaAssignedCnt = 400;
    private int emeraldAssignedCnt = 0;
    private int rubyCurSeq = 1;
    private int babaCurSeq = 1;
    private String asadPrefix = "";
    private int asadStartNo = 1;
    private boolean asadAllowVpn = true;
    private final List<String> asadAllowedDomains = new ArrayList<String>();
    private final List<String> asadCustomMails = new ArrayList<String>();
    private final List<String> localSavedLog = new ArrayList<String>();

    private boolean randomPassMode = false;
    private String customPass = "Asad1122";
    private String activePass = "Asad1122";
    private int stepDelayMs = 650;
    private int completedCount = 0;

    private boolean deviceBlocked = false;
    private boolean requireKeyGate = false;
    private boolean localMasterUnlocked = false;
    private String blockMessage = "Locked by Asad Admin V1.";
    private int secretTapCount = 0;
    private long lastSecretTapTs = 0L;

    // Session & Anti-Loop Guards
    private String primaryEmail = "";
    private String secondEmail = "";
    private String lastPastedEmail = "";
    private String lastPastedOtp = "";
    private String freshFetchedOtp = "";
    private String freshOtpOwnerEmail = "";
    private String baselineOldOtp = "";

    private boolean dobSetOnceThisSession = false;
    private boolean signedInConfirmed = false;
    private boolean directAcLaunchedThisSession = false;
    private boolean secondEmailAdded = false;
    private boolean deleteRowClickedOnce = false;
    private boolean deleteConfirmClickedOnce = false;
    private long lastDeleteTapTs = 0L;
    private boolean deletePasswordSubmitted = false;
    private long deletePassSubmitTs = 0L;

    private boolean apiFetchBusy = false;
    private long lastApiPollTs = 0L;
    private String emeraldBoxId = "";

    private int activeYear = 1991;
    private int activeMonth = 2;
    private int activeDay = 18;
    private String activeDobLabel = "18 March 1991";

    private final long bootGraceUntilTs;
    private long lastActionTs = 0L;
    private String lastScreenSignature = "";
    private long screenStableSinceTs = 0L;
    private long lastSyncTs = 0L;
    private String latestClipText = "";
    private boolean resetInProgress = false;

    private TextView autoPillRef;
    private TextView apiPillRef;
    private TextView notifPillRef;
    private TextView savedPillRef;
    private TextView keyPillRef;
    private TextView mailLineTvRef;
    private TextView seqLineTvRef;

    private AdUltraEngine(Application application) {
        this.app = application;
        this.bootGraceUntilTs = System.currentTimeMillis() + 1200L;
        SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.fbBaseUrl = sp.getString("fb_base_url", DEFAULT_FB_BASE);
        if (this.fbBaseUrl == null || !this.fbBaseUrl.startsWith("https://")) this.fbBaseUrl = DEFAULT_FB_BASE;

        this.ultraAuto = sp.getBoolean("ultra_auto", true);
        this.apiAutoMail = sp.getBoolean("api_auto_mail", true);
        this.apiMailProvider = sp.getString("api_mail_prov", "ruby");
        this.autoBlockNotifications = sp.getBoolean("auto_block_notif", true);
        this.directJumpAcOnLogin = sp.getBoolean("direct_jump_ac", true);
        this.compactLiftOn = sp.getBoolean("compact_lift", true);
        this.hudMinimized = sp.getBoolean("hud_min", false);
        this.mailDrawerOpen = sp.getBoolean("mail_drawer_open", true);
        this.hudPosX = sp.getInt("hud_x", -1);
        this.hudPosY = sp.getInt("hud_y", -1);

        this.asadAdminKey = sp.getString("asad_admin_key", "");
        if (this.asadAdminKey.length() >= 3 && "ruby".equals(this.apiMailProvider)) {
            this.apiMailProvider = "asad_key";
        }
        this.rubyAssignedCnt = sp.getInt("ruby_assigned_cnt", 200);
        this.babaAssignedCnt = sp.getInt("baba_assigned_cnt", 400);
        this.rubyCurSeq = Math.max(1, sp.getInt("ruby_cur_seq", 1));
        this.babaCurSeq = Math.max(1, sp.getInt("baba_cur_seq", 1));
        this.asadPrefix = sp.getString("asad_prefix", "");
        this.asadStartNo = Math.max(1, sp.getInt("asad_start_no", 1));

        this.randomPassMode = sp.getBoolean("rand_pass_mode", false);
        this.customPass = sp.getString("custom_pass", "Asad1122");
        this.stepDelayMs = Math.max(200, sp.getInt("step_delay_ms", 650));
        this.completedCount = sp.getInt("completed_count", 0);
        this.localMasterUnlocked = sp.getBoolean("master_unlocked", false);
        this.requireKeyGate = sp.getBoolean("require_key_gate", false);
        this.primaryEmail = sp.getString("primary_email", "");
        this.secondEmail = sp.getString("second_email", "");
        this.secondEmailAdded = sp.getBoolean("second_added", false);

        String savedBlob = sp.getString("local_saved_blob", "");
        if (savedBlob.length() > 3) {
            String[] lines = savedBlob.split("\n");
            for (int i = 0; i < lines.length; i++) {
                if (lines[i].trim().length() > 4) localSavedLog.add(lines[i].trim());
            }
        }

        enableSslTrustForApis();
        rollSessionIdentity();
        registerInstantClipboardWatcher();
        syncRemoteConfigAndAsadAdminAsync();
    }

    public static void init(Context context) {
        try {
            if (context == null) return;
            if (instance != null) {
                Activity top = (context instanceof Activity) ? (Activity) context : findTopActivityReflect();
                if (top != null) {
                    instance.currentActivity = top;
                    instance.ensureCleanHud(top);
                }
                return;
            }
            Context appCtx = null;
            try { appCtx = context.getApplicationContext(); } catch (Throwable ignored) {}
            if (appCtx == null && context instanceof Application) appCtx = context;
            if (!(appCtx instanceof Application)) {
                try {
                    Class<?> at = Class.forName("android.app.ActivityThread");
                    Object curApp = at.getMethod("currentApplication").invoke(null);
                    if (curApp instanceof Application) appCtx = (Context) curApp;
                } catch (Throwable ignored) {}
            }
            if (appCtx instanceof Application) {
                Application application = (Application) appCtx;
                instance = new AdUltraEngine(application);
                application.registerActivityLifecycleCallbacks(instance);
                instance.currentActivity = (context instanceof Activity) ? (Activity) context : findTopActivityReflect();
                if (instance.currentActivity != null) instance.ensureCleanHud(instance.currentActivity);
                instance.startMainLoop();
            }
        } catch (Throwable ignored) {}
    }

    private void enableSslTrustForApis() {
        try {
            TrustManager[] trustAll = new TrustManager[]{
                    new X509TrustManager() {
                        @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
                        @Override public void checkClientTrusted(X509Certificate[] c, String a) {}
                        @Override public void checkServerTrusted(X509Certificate[] c, String a) {}
                    }
            };
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAll, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
                @Override public boolean verify(String h, SSLSession s) { return true; }
            });
        } catch (Throwable ignored) {}
    }

    private String getDeviceHwid() {
        try {
            String aid = Settings.Secure.getString(app.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (aid == null || aid.length() == 0) aid = "unknown";
            return (Build.MODEL + "_" + aid).replaceAll("[^a-zA-Z0-9_\\-]", "_").toUpperCase(Locale.US);
        } catch (Throwable t) {
            return "ANDROID_DEVICE";
        }
    }

    private boolean isVpnActiveOnDevice() {
        try {
            Enumeration<NetworkInterface> nis = NetworkInterface.getNetworkInterfaces();
            if (nis != null) {
                while (nis.hasMoreElements()) {
                    NetworkInterface ni = nis.nextElement();
                    if (ni != null && ni.isUp()) {
                        String n = ni.getName().toLowerCase(Locale.US);
                        if (n.startsWith("tun") || n.startsWith("ppp") || n.startsWith("pptp")) return true;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    private boolean isGateLocked() {
        if (localMasterUnlocked) return false;
        if (deviceBlocked) return true;
        if (!requireKeyGate) return false;
        return asadAdminKey == null || asadAdminKey.trim().length() < 3;
    }

    private void rollSessionIdentity() {
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        Random r = new Random();
        this.activeYear = 1973 + r.nextInt(25);
        this.activeMonth = r.nextInt(12);
        this.activeDay = 1 + r.nextInt(28);
        this.activeDobLabel = this.activeDay + " " + months[this.activeMonth] + " " + this.activeYear;

        if (randomPassMode) {
            String chars = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
            StringBuilder sb = new StringBuilder("Ad@");
            for (int i = 0; i < 6; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
            this.activePass = sb.toString();
        } else {
            this.activePass = (customPass != null && customPass.length() >= 4) ? customPass : "Asad1122";
        }
    }

    // ==================== DIRECT ASAD ADMIN V1 CLOUD SYNC (asad_cloud/clients/<KEY>) ====================
    private void syncRemoteConfigAndAsadAdminAsync() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String hwid = getDeviceHwid();
                    // 1) Auto-fetch pending referral key from Asad Admin V1 if no key is active yet
                    if (asadAdminKey == null || asadAdminKey.trim().isEmpty()) {
                        String refRaw = httpReq("GET", fbBaseUrl + "/asad_cloud/pending_referrals/latest.json", null);
                        if (refRaw != null && refRaw.startsWith("{")) {
                            String rk = extractJsonStr(refRaw, "key");
                            long expEp = extractJsonLong(refRaw, "expires_epoch", 0L);
                            long nowS = System.currentTimeMillis() / 1000L;
                            if (rk.length() >= 3 && (expEp <= 0L || expEp > nowS)) {
                                asadAdminKey = rk.trim();
                                apiMailProvider = "asad_key";
                                apiAutoMail = true;
                                savePrefs();
                            }
                        }
                    }

                    // 2) Sync Asad Admin V1 Key Plan (Ruby Cnt, Baba Cnt, Password, Prefix, Start #, Domains, VPN Guard)
                    if (asadAdminKey != null && asadAdminKey.trim().length() >= 3) {
                        String upperK = asadAdminKey.trim().toUpperCase(Locale.US);
                        String cRaw = httpReq("GET", fbBaseUrl + "/asad_cloud/clients/" + URLEncoder.encode(upperK, "UTF-8") + ".json", null);
                        if (cRaw == null || cRaw.length() < 5 || "null".equals(cRaw)) {
                            // Try keys/<rawKey> fallback node in Asad Admin V1
                            cRaw = httpReq("GET", fbBaseUrl + "/keys/" + URLEncoder.encode(asadAdminKey.trim(), "UTF-8") + ".json", null);
                        }
                        if (cRaw != null && cRaw.length() > 5 && !"null".equals(cRaw)) {
                            boolean blk = cRaw.contains("\"blocked\":true") || cRaw.contains("BLOCKED_BY_ADMIN");
                            asadAllowVpn = !cRaw.contains("\"allow_vpn\":false");
                            if (blk && !localMasterUnlocked) {
                                deviceBlocked = true;
                                blockMessage = "Key Blocked in Asad Admin V1 (" + upperK + ")";
                            } else if (!asadAllowVpn && isVpnActiveOnDevice() && !localMasterUnlocked) {
                                deviceBlocked = true;
                                blockMessage = "VPN Blocked by Asad Admin V1! Turn off VPN.";
                            } else {
                                deviceBlocked = false;
                            }

                            String cm = extractJsonStr(cRaw, "client_mode");
                            if (cm.length() > 2) asadClientMode = cm;

                            String dpw = extractJsonStr(cRaw, "default_password");
                            if (dpw.length() >= 4) {
                                customPass = dpw;
                                if (!randomPassMode) activePass = dpw;
                            }
                            String pre = extractJsonStr(cRaw, "preload_prefix");
                            asadPrefix = pre != null ? pre : "";
                            asadStartNo = (int) Math.max(1L, extractJsonLong(cRaw, "preload_start_no", 1L));

                            Matcher mRuby = Pattern.compile("\"ruby\"\\s*:\\s*(\\d+)").matcher(cRaw);
                            if (mRuby.find()) rubyAssignedCnt = Math.max(0, Integer.parseInt(mRuby.group(1)));
                            Matcher mBaba = Pattern.compile("\"baba\"\\s*:\\s*(\\d+)").matcher(cRaw);
                            if (mBaba.find()) babaAssignedCnt = Math.max(0, Integer.parseInt(mBaba.group(1)));
                            Matcher mEmer = Pattern.compile("\"emerald\"\\s*:\\s*(\\d+)").matcher(cRaw);
                            if (mEmer.find()) emeraldAssignedCnt = Math.max(0, Integer.parseInt(mEmer.group(1)));

                            int domIdx = cRaw.indexOf("\"allowed_domains\"");
                            if (domIdx != -1) {
                                int domEnd = cRaw.indexOf("]", domIdx);
                                if (domEnd > domIdx) {
                                    String sub = cRaw.substring(domIdx, domEnd);
                                    Matcher dm = Pattern.compile("\"([a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,})\"").matcher(sub);
                                    synchronized (asadAllowedDomains) {
                                        asadAllowedDomains.clear();
                                        while (dm.find()) asadAllowedDomains.add(dm.group(1).toLowerCase(Locale.US));
                                    }
                                }
                            }

                            int cmIdx = cRaw.indexOf("\"custom_mails\"");
                            if (cmIdx != -1) {
                                int cmEnd = cRaw.indexOf("]", cmIdx);
                                if (cmEnd > cmIdx) {
                                    List<String> cms = extractAllEmailsFromText(cRaw.substring(cmIdx, cmEnd));
                                    synchronized (asadCustomMails) {
                                        asadCustomMails.clear();
                                        asadCustomMails.addAll(cms);
                                    }
                                }
                            }
                            savePrefs();
                        }
                    }

                    // 3) Heartbeat to both Asad Admin V1 devices & adai_v8/devices
                    String hb = "{\"hwid\":\"" + escJson(hwid) + "\","
                            + "\"model\":\"" + escJson(Build.MANUFACTURER + " " + Build.MODEL) + "\","
                            + "\"variant\":\"" + escJson(VARIANT_TAG) + "\","
                            + "\"completed\":" + completedCount + ","
                            + "\"key\":\"" + escJson(asadAdminKey) + "\","
                            + "\"blocked\":" + (deviceBlocked ? "true" : "false") + ","
                            + "\"last_seen\":" + System.currentTimeMillis() + "}";
                    httpReq("PUT", fbBaseUrl + "/adai_v8/devices/" + hwid + ".json", hb);

                    String cfg = httpReq("GET", fbBaseUrl + "/adai_v8/config.json", null);
                    if (cfg != null && cfg.length() > 4 && !"null".equals(cfg)) {
                        if (asadAdminKey.isEmpty()) {
                            String rPass = extractJsonStr(cfg, "custom_pass");
                            if (rPass.length() >= 4) { customPass = rPass; if (!randomPassMode) activePass = rPass; }
                        }
                        if (cfg.contains("\"require_key_gate\":true")) requireKeyGate = true;
                        else if (cfg.contains("\"require_key_gate\":false")) requireKeyGate = false;
                        savePrefs();
                    }

                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            if (currentActivity != null && !currentActivity.isFinishing()) {
                                ensureCleanHud(currentActivity);
                                refreshHudLabels();
                            }
                        }
                    });
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    // Exact PreloadV4_6023 deterministic preloaded mail generator matching Asad Admin V1 & Mail Studio V1!
    private String generateAsadAdminDeterministicMail(String prov, int seqIndex1Based) {
        synchronized (asadCustomMails) {
            if (!asadCustomMails.isEmpty()) {
                int idx = Math.max(0, (seqIndex1Based - 1) % asadCustomMails.size());
                return asadCustomMails.get(idx);
            }
        }
        List<String> doms = new ArrayList<String>();
        synchronized (asadAllowedDomains) {
            for (int i = 0; i < asadAllowedDomains.size(); i++) {
                String d = asadAllowedDomains.get(i);
                if ("baba".equalsIgnoreCase(prov) && d.contains("downloaderbaba")) doms.add(d);
                else if ("emerald".equalsIgnoreCase(prov) && isEmeraldDomain("@" + d)) doms.add(d);
                else if ("ruby".equalsIgnoreCase(prov) && !d.contains("downloaderbaba") && !isEmeraldDomain("@" + d)) doms.add(d);
            }
        }
        if (doms.isEmpty()) {
            if ("baba".equalsIgnoreCase(prov)) doms.add("downloaderbaba.com");
            else if ("emerald".equalsIgnoreCase(prov)) doms.add("rommiui.com");
            else doms.add("gemail.cfd");
        }

        int seqNum = Math.max(1, asadStartNo) + Math.max(1, seqIndex1Based) - 1;
        String dom = doms.get((Math.max(1, seqIndex1Based) - 1) % doms.size());
        String cleanPre = asadPrefix != null ? asadPrefix.trim().toLowerCase(Locale.US).replaceAll("[^a-z0-9._-]", "") : "";
        if (cleanPre.length() > 0) {
            return cleanPre + seqNum + "@" + dom;
        }
        try {
            String alphabet = "abcdefghjkmnpqrstuvwxyz23456789";
            String upKey = (asadAdminKey != null && asadAdminKey.trim().length() > 0)
                    ? asadAdminKey.trim().toUpperCase(Locale.US) : "ASAD";
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec("PreloadV4_6023".getBytes("UTF-8"), "HmacSHA256"));
            byte[] dig = mac.doFinal((upKey + "_" + prov.toLowerCase(Locale.US) + "_" + seqNum).getBytes("UTF-8"));
            StringBuilder cs = new StringBuilder(6);
            for (int j = 0; j < 6; j++) cs.append(alphabet.charAt((dig[j] & 0xFF) % alphabet.length()));
            return cs.toString() + seqNum + "@" + dom;
        } catch (Throwable t) {
            return "asad" + seqNum + "@" + dom;
        }
    }

    private void recordCompletedAccountEverywhere(final String finalEmail, final String pass, final String dob, final String deletedOldMail) {
        String entry = finalEmail + " | " + pass + " | " + dob + " (Old: " + (deletedOldMail.length() > 0 ? deletedOldMail : "-") + ")";
        localSavedLog.add(0, entry);
        if (localSavedLog.size() > 200) localSavedLog.remove(localSavedLog.size() - 1);
        savePrefs();
        refreshHudLabels();

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    long nowMs = System.currentTimeMillis();
                    String safeId = String.valueOf(nowMs);
                    String hwid = getDeviceHwid();

                    // 1) Push to adai_v8/accounts (AD AI Admin & PC Studio)
                    String payload = "{\"email\":\"" + escJson(finalEmail) + "\","
                            + "\"password\":\"" + escJson(pass) + "\","
                            + "\"dob\":\"" + escJson(dob) + "\","
                            + "\"old_deleted_email\":\"" + escJson(deletedOldMail) + "\","
                            + "\"variant\":\"" + escJson(VARIANT_TAG) + "\","
                            + "\"key\":\"" + escJson(asadAdminKey) + "\","
                            + "\"hwid\":\"" + escJson(hwid) + "\","
                            + "\"ts\":" + safeId + "}";
                    httpReq("PUT", fbBaseUrl + "/adai_v8/accounts/" + safeId + ".json", payload);

                    // 2) Push directly to Asad Admin V1 (asad_cloud/account_logs/<KEY>/<emailId> & client stats)!
                    String keyNode = (asadAdminKey != null && asadAdminKey.trim().length() >= 3)
                            ? asadAdminKey.trim().toUpperCase(Locale.US) : "PERSONAL";
                    String emailId = finalEmail.toLowerCase(Locale.US).replaceAll("[^a-z0-9_-]", "_");
                    String tsFmt = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss a", Locale.US).format(new Date(nowMs));
                    String prov = finalEmail.toLowerCase(Locale.US).endsWith("@downloaderbaba.com") ? "baba"
                            : (isEmeraldDomain(finalEmail.toLowerCase(Locale.US)) ? "emerald" : "ruby");

                    String asadLog = "{\"email\":\"" + escJson(finalEmail) + "\","
                            + "\"password\":\"" + escJson(pass) + "\","
                            + "\"provider\":\"" + prov + "\","
                            + "\"otp\":\"" + escJson(lastPastedOtp) + "\","
                            + "\"step\":3,"
                            + "\"verified\":true,"
                            + "\"star\":\"gold\","
                            + "\"use_count\":1,"
                            + "\"manual_done\":true,"
                            + "\"app\":\"AD AI (" + escJson(VARIANT_TAG) + ")\","
                            + "\"dob\":\"" + escJson(dob) + "\","
                            + "\"old_deleted\":\"" + escJson(deletedOldMail) + "\","
                            + "\"hwid\":\"" + escJson(hwid) + "\","
                            + "\"updated_at\":\"" + escJson(tsFmt) + "\","
                            + "\"ts_epoch\":" + (nowMs / 1000L) + "}";
                    httpReq("PUT", fbBaseUrl + "/asad_cloud/account_logs/" + URLEncoder.encode(keyNode, "UTF-8") + "/" + emailId + ".json", asadLog);

                    if (!"PERSONAL".equals(keyNode)) {
                        String cPatch = "{\"last_seen\":\"" + escJson(tsFmt) + "\","
                                + "\"last_email\":\"" + escJson(finalEmail) + "\","
                                + "\"last_password\":\"" + escJson(pass) + "\","
                                + "\"last_otp\":\"" + escJson(lastPastedOtp) + "\","
                                + "\"active_app\":\"AD AI " + escJson(VARIANT_TAG) + "\"}";
                        httpReq("PATCH", fbBaseUrl + "/asad_cloud/clients/" + URLEncoder.encode(keyNode, "UTF-8") + ".json", cPatch);
                    }
                } catch (Throwable ignored) {}
            }
        }).start();
    }

    // ==================== BUILT-IN UNIFIED MAIL & FRESH-ONLY OTP ENGINE ====================
    private void resetOtpMemoryForEmail(String newTargetEmail) {
        freshFetchedOtp = "";
        freshOtpOwnerEmail = newTargetEmail != null ? newTargetEmail.trim().toLowerCase(Locale.US) : "";
        baselineOldOtp = "";
        latestClipText = "";
    }

    private void triggerApiGenerateEmailAsync(final boolean isSecondEmail) {
        if (apiFetchBusy) return;
        apiFetchBusy = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String genMail = "";
                    boolean useAsadKeyPlan = "asad_key".equalsIgnoreCase(apiMailProvider)
                            || (asadAdminKey != null && asadAdminKey.trim().length() >= 3 && !"clip".equalsIgnoreCase(apiMailProvider));

                    if (useAsadKeyPlan) {
                        // 1st Signup Mail -> Ruby Preloaded #rubyCurSeq; 2nd Permanent Mail -> Baba Preloaded #babaCurSeq (if Baba count > 0, else Ruby)
                        if (!isSecondEmail && rubyAssignedCnt > 0) {
                            if (rubyCurSeq > rubyAssignedCnt) rubyCurSeq = 1;
                            genMail = generateAsadAdminDeterministicMail("ruby", rubyCurSeq);
                            rubyCurSeq++;
                        } else if (isSecondEmail && babaAssignedCnt > 0) {
                            if (babaCurSeq > babaAssignedCnt) babaCurSeq = 1;
                            genMail = generateAsadAdminDeterministicMail("baba", babaCurSeq);
                            babaCurSeq++;
                        } else if (rubyAssignedCnt > 0) {
                            if (rubyCurSeq > rubyAssignedCnt) rubyCurSeq = 1;
                            genMail = generateAsadAdminDeterministicMail("ruby", rubyCurSeq);
                            rubyCurSeq++;
                        } else if (babaAssignedCnt > 0) {
                            if (babaCurSeq > babaAssignedCnt) babaCurSeq = 1;
                            genMail = generateAsadAdminDeterministicMail("baba", babaCurSeq);
                            babaCurSeq++;
                        }
                        savePrefs();
                    }

                    if (genMail.length() == 0) {
                        Random r = new Random();
                        String prefix = "ad" + (char) ('a' + r.nextInt(26)) + (char) ('a' + r.nextInt(26)) + (100 + r.nextInt(899));
                        String useProv = isSecondEmail ? "baba" : ("asad_key".equalsIgnoreCase(apiMailProvider) ? "ruby" : apiMailProvider);
                        if ("baba".equalsIgnoreCase(useProv)) {
                            genMail = prefix + "@downloaderbaba.com";
                        } else if ("emerald".equalsIgnoreCase(useProv)) {
                            genMail = prefix + "@" + EMERALD_DOMAINS[r.nextInt(EMERALD_DOMAINS.length)];
                            String pEmpty = URLEncoder.encode(encode1TimeTech("{}"), "UTF-8");
                            String body = "{\"params\":\"" + encode1TimeTech("{\"email\":\"" + genMail + "\"}") + "\"}";
                            String resp = httpReq("POST", "https://mail-server.1timetech.com/api/email?params=" + pEmpty, body);
                            String dataEnc = extractJsonStr(resp, "data");
                            if (dataEnc.length() > 0) emeraldBoxId = extractJsonStr(decode1TimeTech(dataEnc), "id");
                        } else {
                            genMail = prefix + "@" + RUBY_DOMAINS[r.nextInt(RUBY_DOMAINS.length)];
                        }
                    }

                    // Snapshot any pre-existing OTP in this mailbox so old codes NEVER paste!
                    String preRaw = fetchInboxRawSync(genMail);
                    final String preOtp = extractFirst(preRaw, OTP_REGEX);

                    if (!isSecondEmail || !genMail.equalsIgnoreCase(primaryEmail)) {
                        final String fm = genMail;
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                resetOtpMemoryForEmail(fm);
                                baselineOldOtp = preOtp;
                                if (!isSecondEmail) primaryEmail = fm;
                                else secondEmail = fm;
                                savePrefs();
                                copyToClipboardInternal(fm);
                                refreshHudLabels();
                            }
                        });
                    }
                } catch (Throwable ignored) {
                } finally {
                    apiFetchBusy = false;
                }
            }
        }).start();
    }

    private String fetchInboxRawSync(String targetEmail) {
        try {
            String low = targetEmail.toLowerCase(Locale.US);
            if (low.endsWith("@downloaderbaba.com")) {
                String q = URLEncoder.encode(targetEmail, "UTF-8");
                String r = httpReq("GET", "https://downloaderbaba.com/worker/?email=" + q, null);
                if (r.length() < 10) r = httpReq("GET", "https://downloaderbaba.com/api/messages/" + q, null);
                return r;
            } else if (isEmeraldDomain(low)) {
                String tok = URLEncoder.encode(encode1TimeTech("{\"email\":\"" + targetEmail + "\"}"), "UTF-8");
                if (emeraldBoxId.length() == 0) {
                    String pEmpty = URLEncoder.encode(encode1TimeTech("{}"), "UTF-8");
                    String body = "{\"params\":\"" + encode1TimeTech("{\"email\":\"" + targetEmail + "\"}") + "\"}";
                    String rBox = httpReq("POST", "https://mail-server.1timetech.com/api/email?params=" + pEmpty, body);
                    emeraldBoxId = extractJsonStr(decode1TimeTech(extractJsonStr(rBox, "data")), "id");
                }
                if (emeraldBoxId.length() > 0) {
                    String rList = httpReq("GET", "https://mail-server.1timetech.com/api/email/" + emeraldBoxId + "/messages?params=" + tok, null);
                    return decode1TimeTech(extractJsonStr(rList, "data"));
                }
                return "";
            } else {
                String r = httpReq("GET", "http://62.169.24.220:3000/get-messages/" + targetEmail, null);
                if (r.length() < 8) r = httpReq("GET", "http://82.180.144.220:3000/get-messages/" + targetEmail, null);
                return r;
            }
        } catch (Throwable t) {
            return "";
        }
    }

    private void triggerApiPollOtpAsync(final String targetEmail) {
        long now = System.currentTimeMillis();
        if (apiFetchBusy || targetEmail == null || targetEmail.length() < 5 || (now - lastApiPollTs < 2200L)) return;
        lastApiPollTs = now;
        apiFetchBusy = true;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    String rawResp = fetchInboxRawSync(targetEmail);
                    final String otp = extractFirst(rawResp, OTP_REGEX);
                    if (otp.length() == 6 && !otp.equals(lastPastedOtp) && !otp.equals(baselineOldOtp)) {
                        handler.post(new Runnable() {
                            @Override
                            public void run() {
                                freshFetchedOtp = otp;
                                freshOtpOwnerEmail = targetEmail.trim().toLowerCase(Locale.US);
                                refreshHudLabels();
                                Toast.makeText(app, "OTP Ready: " + otp, Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (Throwable ignored) {
                } finally {
                    apiFetchBusy = false;
                }
            }
        }).start();
    }

    private boolean isEmeraldDomain(String emailLower) {
        for (int i = 0; i < EMERALD_DOMAINS.length; i++) {
            if (emailLower.endsWith("@" + EMERALD_DOMAINS[i])) return true;
        }
        return false;
    }

    private static String swap1T(String s) {
        char[] arr = s.toCharArray();
        for (int i = 0; i < arr.length - 1; i += 2) {
            char t = arr[i];
            arr[i] = arr[i + 1];
            arr[i + 1] = t;
        }
        return new String(arr);
    }

    private static String encode1TimeTech(String plain) {
        try {
            String b1 = Base64.encodeToString(plain.getBytes("UTF-8"), Base64.NO_WRAP);
            String b2 = Base64.encodeToString((swap1T(b1) + ONETIME_KEY).getBytes("UTF-8"), Base64.NO_WRAP);
            return swap1T(b2);
        } catch (Throwable t) { return ""; }
    }

    private static String decode1TimeTech(String obf) {
        try {
            if (obf == null || obf.length() == 0) return "";
            String b2 = swap1T(obf.trim());
            while (b2.length() % 4 != 0) b2 += "=";
            String mid = new String(Base64.decode(b2, Base64.DEFAULT), "UTF-8");
            if (mid.endsWith(ONETIME_KEY)) mid = mid.substring(0, mid.length() - ONETIME_KEY.length());
            String b1 = swap1T(mid);
            while (b1.length() % 4 != 0) b1 += "=";
            return new String(Base64.decode(b1, Base64.DEFAULT), "UTF-8");
        } catch (Throwable t) { return ""; }
    }

    private void copyToClipboardInternal(String val) {
        try {
            latestClipText = val;
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("adai_v12", val));
        } catch (Throwable ignored) {}
    }

    private void registerInstantClipboardWatcher() {
        try {
            final ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            readClipOnce(cm);
            cm.addPrimaryClipChangedListener(new ClipboardManager.OnPrimaryClipChangedListener() {
                @Override
                public void onPrimaryClipChanged() {
                    readClipOnce(cm);
                    String em = extractFirst(latestClipText, EMAIL_REGEX);
                    if (em.length() > 4 && !em.equalsIgnoreCase(lastPastedEmail)) {
                        freshFetchedOtp = "";
                        freshOtpOwnerEmail = em.toLowerCase(Locale.US);
                    }
                    refreshHudLabels();
                }
            });
        } catch (Throwable ignored) {}
    }

    private void readClipOnce(ClipboardManager cm) {
        try {
            if (cm != null && cm.hasPrimaryClip()) {
                ClipData cd = cm.getPrimaryClip();
                if (cd != null && cd.getItemCount() > 0 && cd.getItemAt(0).getText() != null) {
                    latestClipText = cd.getItemAt(0).getText().toString().trim();
                }
            }
        } catch (Throwable ignored) {}
    }

    private void startMainLoop() {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    long now = System.currentTimeMillis();
                    if (now - lastSyncTs > 15000L) {
                        lastSyncTs = now;
                        syncRemoteConfigAndAsadAdminAsync();
                    }
                    if (currentActivity == null || currentActivity.isFinishing()) {
                        currentActivity = findTopActivityReflect();
                    }
                    if (currentActivity != null && !currentActivity.isFinishing()) {
                        ensureCleanHud(currentActivity);
                        if (!resetInProgress && !isGateLocked() && now >= bootGraceUntilTs) {
                            runNativeFlowEngine(currentActivity);
                        }
                    }
                } catch (Throwable ignored) {}
                handler.postDelayed(this, 300L);
            }
        }, 500L);
    }

    // ==================== TOP-Z FLOATING UNIFIED BOX (NEVER DISAPPEARS BEHIND DIALOGS/SHEETS!) ====================
    private void ensureCleanHud(final Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup actRoot = (ViewGroup) decor;

            View content = activity.findViewById(android.R.id.content);
            if (content != null) {
                content.setScaleX(1.0f);
                content.setScaleY(1.0f);
                content.setTranslationX(0f);
                content.setTranslationY(0f);
            }

            View lockView = actRoot.findViewWithTag(LOCK_TAG);
            if (isGateLocked()) {
                if (lockView == null) {
                    LinearLayout lock = buildLicenseAndCloudLockScreen(activity);
                    lock.setTag(LOCK_TAG);
                    if (Build.VERSION.SDK_INT >= 21) {
                        lock.setElevation(dp(activity, 200));
                        lock.setTranslationZ(dp(activity, 200));
                    }
                    actRoot.addView(lock, new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
                } else {
                    lockView.bringToFront();
                }
                return;
            } else if (lockView != null) {
                actRoot.removeView(lockView);
            }

            // Attach HUD to topmost visible FrameLayout window root so even BottomSheets/Dialogs never hide the panel!
            ViewGroup targetRoot = findTopmostAttachableRoot(activity, actRoot);
            View existingInAct = actRoot.findViewWithTag(HUD_TAG);
            if (targetRoot != actRoot && existingInAct != null) {
                actRoot.removeView(existingInAct);
            }

            View existingHud = targetRoot.findViewWithTag(HUD_TAG);
            if (existingHud != null) {
                if (Build.VERSION.SDK_INT >= 21) {
                    existingHud.setElevation(dp(activity, 150));
                    existingHud.setTranslationZ(dp(activity, 150));
                }
                existingHud.bringToFront();
                return;
            }
            buildUnifiedHudBox(activity, targetRoot);
        } catch (Throwable ignored) {}
    }

    private ViewGroup findTopmostAttachableRoot(Activity activity, ViewGroup fallbackDecor) {
        try {
            List<View> roots = getAllWindowRoots(activity);
            int minW = (int) (activity.getResources().getDisplayMetrics().widthPixels * 0.75f);
            for (int i = roots.size() - 1; i >= 0; i--) {
                View r = roots.get(i);
                if (r instanceof FrameLayout && r.isShown() && r.isAttachedToWindow() && r.getWidth() >= minW) {
                    String cn = r.getClass().getName().toLowerCase(Locale.US);
                    if (!cn.contains("toast") && !cn.contains("popup")) {
                        return (ViewGroup) r;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return fallbackDecor;
    }

    private void buildUnifiedHudBox(final Activity activity, final ViewGroup root) {
        final LinearLayout box = new LinearLayout(activity);
        box.setTag(HUD_TAG);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(activity, 6), dp(activity, 5), dp(activity, 6), dp(activity, 5));
        if (Build.VERSION.SDK_INT >= 21) {
            box.setElevation(dp(activity, 150));
            box.setTranslationZ(dp(activity, 150));
        }

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#F2070B16"));
        bg.setCornerRadius(dp(activity, 15));
        bg.setStroke(dp(activity, 1.4f), Color.parseColor(ACCENT_HEX));
        box.setBackground(bg);

        int statusH = getStatusBarHeight(activity);
        final FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        flp.gravity = Gravity.TOP | Gravity.START;
        int screenW = activity.getResources().getDisplayMetrics().widthPixels;
        flp.leftMargin = (hudPosX >= 0) ? Math.min(hudPosX, screenW - dp(activity, 95)) : dp(activity, 8);
        flp.topMargin = (hudPosY >= 0) ? hudPosY : ((statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 4));

        View.OnTouchListener dragListener = new View.OnTouchListener() {
            float dX, dY, downRawX, downRawY;
            boolean moved;
            @Override
            public boolean onTouch(View v, MotionEvent ev) {
                switch (ev.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        downRawX = ev.getRawX();
                        downRawY = ev.getRawY();
                        dX = flp.leftMargin - downRawX;
                        dY = flp.topMargin - downRawY;
                        moved = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(ev.getRawX() - downRawX) > 8 || Math.abs(ev.getRawY() - downRawY) > 8) moved = true;
                        int maxW = activity.getResources().getDisplayMetrics().widthPixels - box.getWidth();
                        int maxH = activity.getResources().getDisplayMetrics().heightPixels - box.getHeight() - dp(activity, 18);
                        flp.leftMargin = Math.max(0, Math.min(maxW, (int) (ev.getRawX() + dX)));
                        flp.topMargin = Math.max(dp(activity, 22), Math.min(maxH, (int) (ev.getRawY() + dY)));
                        box.setLayoutParams(flp);
                        return true;
                    case MotionEvent.ACTION_UP:
                        hudPosX = flp.leftMargin;
                        hudPosY = flp.topMargin;
                        savePrefs();
                        if (!moved && hudMinimized) {
                            hudMinimized = false;
                            savePrefs();
                            root.removeView(box);
                            buildUnifiedHudBox(activity, root);
                        }
                        return true;
                }
                return false;
            }
        };

        if (hudMinimized) {
            TextView miniDot = createChip(activity, "\u26A1 AD (" + completedCount + ")", "#10182B", ACCENT_HEX);
            miniDot.setOnTouchListener(dragListener);
            box.addView(miniDot);
            root.addView(box, flp);
            return;
        }

        // ROW 1: Highlighted Core Controls (Drag | AC | Key | Auto | HIGHLIGHTED RESET | HIGHLIGHTED NO-NOTIF | Gear | Min)
        LinearLayout r1 = new LinearLayout(activity);
        r1.setOrientation(LinearLayout.HORIZONTAL);
        r1.setGravity(Gravity.CENTER_VERTICAL);

        TextView grip = createChip(activity, "\u283F", "#151F38", ACCENT_HEX);
        grip.setOnTouchListener(dragListener);
        r1.addView(grip);

        TextView acBtn = createChip(activity, "\u2709 AC", "#0D3B66", "#00E5FF");
        addGap(activity, acBtn);
        acBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openDirectAccountsCenterContactOverlay(activity, true); }
        });
        r1.addView(acBtn);

        TextView payBtn = createChip(activity, "\uD83D\uDCB3 Pay", "#4A148C", "#FFD54F");
        addGap(activity, payBtn);
        payBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openMetaPayWalletOverlay(activity); }
        });
        r1.addView(payBtn);

        TextView keyBtn = createChip(
                activity,
                (asadAdminKey != null && asadAdminKey.length() >= 3) ? "\uD83D\uDD11 Key\u2713" : "\uD83D\uDD11 Key",
                (asadAdminKey != null && asadAdminKey.length() >= 3) ? "#4A148C" : "#263238",
                "#FFD54F"
        );
        this.keyPillRef = keyBtn;
        addGap(activity, keyBtn);
        keyBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openAsadAdminKeyDialog(activity); }
        });
        r1.addView(keyBtn);

        TextView autoBtn = createChip(
                activity,
                ultraAuto ? "\u26A1 Auto" : "Paused",
                ultraAuto ? "#1B5E20" : "#3C4043",
                ultraAuto ? "#00E676" : "#9AA0A6"
        );
        this.autoPillRef = autoBtn;
        addGap(activity, autoBtn);
        autoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ultraAuto = !ultraAuto;
                savePrefs();
                refreshHudLabels();
            }
        });
        r1.addView(autoBtn);

        // HIGHLIGHTED INSTANT FORCE-RESET BUTTON
        TextView resetBtn = createChip(activity, "\uD83D\uDD04 Reset", "#D50000", "#FFEB3B");
        addGap(activity, resetBtn);
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Force-override any stuck reset lock and clear immediately!
                resetInProgress = false;
                fastAuthOnlyClearData(activity, false);
            }
        });
        r1.addView(resetBtn);

        // HIGHLIGHTED NOTIFICATION BLOCKER TOGGLE
        TextView notifBtn = createChip(
                activity,
                autoBlockNotifications ? "\uD83D\uDD15 Notif" : "\uD83D\uDD14",
                autoBlockNotifications ? "#E65100" : "#263238",
                "#FFD180"
        );
        this.notifPillRef = notifBtn;
        addGap(activity, notifBtn);
        notifBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                autoBlockNotifications = !autoBlockNotifications;
                savePrefs();
                refreshHudLabels();
                Toast.makeText(app, autoBlockNotifications ? "Notification Blocker: ON (Auto-Skip)" : "Notification Blocker: OFF", Toast.LENGTH_SHORT).show();
            }
        });
        r1.addView(notifBtn);

        TextView gearBtn = createChip(activity, "\u2699", "#004D40", "#64FFDA");
        addGap(activity, gearBtn);
        gearBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { openElementCustomizerDialog(activity); }
        });
        r1.addView(gearBtn);

        TextView drawerBtn = createChip(activity, mailDrawerOpen ? "\u25B4" : "\u25BE", "#151F38", "#64B5F6");
        addGap(activity, drawerBtn);
        drawerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mailDrawerOpen = !mailDrawerOpen;
                savePrefs();
                root.removeView(box);
                buildUnifiedHudBox(activity, root);
            }
        });
        r1.addView(drawerBtn);

        TextView minBtn = createChip(activity, "\u2014", "#151F38", "#90CAF9");
        addGap(activity, minBtn);
        minBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                hudMinimized = true;
                savePrefs();
                root.removeView(box);
                buildUnifiedHudBox(activity, root);
            }
        });
        r1.addView(minBtn);
        box.addView(r1);

        // ROW 2: Built-In Unified Asad Admin V1 Mail Box + Highlighted Saved Accounts Button
        if (mailDrawerOpen) {
            LinearLayout drawer = new LinearLayout(activity);
            drawer.setOrientation(LinearLayout.VERTICAL);
            drawer.setPadding(dp(activity, 3), dp(activity, 5), dp(activity, 3), dp(activity, 2));

            TextView mailTv = new TextView(activity);
            mailTv.setTextColor(Color.parseColor("#00E5FF"));
            mailTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.3f);
            mailTv.setTypeface(Typeface.DEFAULT_BOLD);
            this.mailLineTvRef = mailTv;
            mailTv.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    String activeM = secondEmail.length() > 0 ? secondEmail : primaryEmail;
                    if (activeM.length() > 0) {
                        copyToClipboardInternal(activeM);
                        Toast.makeText(app, "Copied: " + activeM, Toast.LENGTH_SHORT).show();
                    }
                }
            });
            drawer.addView(mailTv);

            LinearLayout r2 = new LinearLayout(activity);
            r2.setOrientation(LinearLayout.HORIZONTAL);
            r2.setGravity(Gravity.CENTER_VERTICAL);
            r2.setPadding(0, dp(activity, 4), 0, 0);

            TextView seqTv = new TextView(activity);
            seqTv.setTextColor(Color.parseColor("#A5D6A7"));
            seqTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.8f);
            this.seqLineTvRef = seqTv;
            r2.addView(seqTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView modeBtn = createChip(activity, getProviderBadgeText(), apiAutoMail ? "#4A148C" : "#2D333B", "#EA80FC");
            this.apiPillRef = modeBtn;
            modeBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if ("asad_key".equalsIgnoreCase(apiMailProvider)) { apiMailProvider = "ruby"; apiAutoMail = true; }
                    else if ("ruby".equalsIgnoreCase(apiMailProvider)) { apiMailProvider = "baba"; apiAutoMail = true; }
                    else if ("baba".equalsIgnoreCase(apiMailProvider)) { apiMailProvider = "emerald"; apiAutoMail = true; }
                    else if ("emerald".equalsIgnoreCase(apiMailProvider)) { apiMailProvider = "clip"; apiAutoMail = false; }
                    else { apiMailProvider = "asad_key"; apiAutoMail = true; }
                    savePrefs();
                    refreshHudLabels();
                }
            });
            r2.addView(modeBtn);

            TextView nextBothBtn = createChip(activity, "Next Mail", "#00695C", "#64FFDA");
            addGap(activity, nextBothBtn);
            nextBothBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    boolean wantSecond = signedInConfirmed || primaryEmail.length() > 4;
                    triggerApiGenerateEmailAsync(wantSecond);
                }
            });
            r2.addView(nextBothBtn);

            TextView editJumpBtn = createChip(activity, "Edit #", "#1A237E", "#8C9EFF");
            addGap(activity, editJumpBtn);
            editJumpBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openJumpSeqDialog(activity); }
            });
            r2.addView(editJumpBtn);

            // HIGHLIGHTED SAVED ACCOUNTS VIEWER PILL
            TextView savedBtn = createChip(activity, "\uD83D\uDCBE Saved:" + completedCount, "#00838F", "#00E5FF");
            this.savedPillRef = savedBtn;
            addGap(activity, savedBtn);
            savedBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { openSavedAccountsViewerDialog(activity); }
            });
            r2.addView(savedBtn);

            drawer.addView(r2);
            box.addView(drawer);
        }

        root.addView(box, flp);
        refreshHudLabels();
    }

    private String getProviderBadgeText() {
        if (!apiAutoMail || "clip".equalsIgnoreCase(apiMailProvider)) return "Clip";
        if ("asad_key".equalsIgnoreCase(apiMailProvider)) return "Admin1B";
        return "API:" + apiMailProvider.substring(0, 1).toUpperCase(Locale.US);
    }

    // ==================== ASAD ADMIN V1 KEY DIALOG & SAVED ACCOUNTS VIEWER ====================
    private void openAsadAdminKeyDialog(final Activity activity) {
        try {
            LinearLayout ll = new LinearLayout(activity);
            ll.setOrientation(LinearLayout.VERTICAL);
            int p = dp(activity, 14);
            ll.setPadding(p, p, p, p);

            final EditText keyEt = new EditText(activity);
            keyEt.setText(asadAdminKey);
            keyEt.setHint("Paste Asad Admin V1 Key (e.g. Asad-T4HAB2)");
            ll.addView(keyEt);

            final EditText fbEt = new EditText(activity);
            fbEt.setText(fbBaseUrl);
            fbEt.setHint("Firebase URL (Default: asad-admin-8dc04)");
            ll.addView(fbEt);

            TextView info = new TextView(activity);
            info.setText("HWID: " + getDeviceHwid()
                    + "\nRuby Assigned: " + rubyCurSeq + "/" + rubyAssignedCnt
                    + " | Baba Assigned: " + babaCurSeq + "/" + babaAssignedCnt
                    + "\nPassword: " + activePass + " | Prefix: " + (asadPrefix.isEmpty() ? "(Auto HMAC)" : asadPrefix));
            info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            info.setPadding(0, dp(activity, 8), 0, 0);
            ll.addView(info);

            new AlertDialog.Builder(activity)
                    .setTitle("Asad Admin V1 Key & Preloaded Sync")
                    .setView(ll)
                    .setPositiveButton("Connect & Sync Key", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            String nk = getTextTrim(keyEt);
                            String nfb = getTextTrim(fbEt).replaceAll("/+$", "");
                            if (nfb.startsWith("https://")) fbBaseUrl = nfb;
                            asadAdminKey = nk;
                            if (nk.length() >= 3) {
                                apiMailProvider = "asad_key";
                                apiAutoMail = true;
                            }
                            savePrefs();
                            syncRemoteConfigAndAsadAdminAsync();
                            refreshHudLabels();
                            Toast.makeText(app, "Syncing Asad Admin V1 Key: " + nk, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton("Copy HWID", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            copyToClipboardInternal(getDeviceHwid());
                            Toast.makeText(app, "HWID Copied!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Throwable ignored) {}
    }

    private void openJumpSeqDialog(final Activity activity) {
        try {
            LinearLayout ll = new LinearLayout(activity);
            ll.setOrientation(LinearLayout.VERTICAL);
            int p = dp(activity, 14);
            ll.setPadding(p, p, p, p);

            final EditText rEt = new EditText(activity);
            rEt.setInputType(InputType.TYPE_CLASS_NUMBER);
            rEt.setText(String.valueOf(rubyCurSeq));
            rEt.setHint("Jump Ruby # (1 - " + Math.max(1, rubyAssignedCnt) + ")");
            ll.addView(rEt);

            final EditText bEt = new EditText(activity);
            bEt.setInputType(InputType.TYPE_CLASS_NUMBER);
            bEt.setText(String.valueOf(babaCurSeq));
            bEt.setHint("Jump Baba # (1 - " + Math.max(1, babaAssignedCnt) + ")");
            ll.addView(bEt);

            new AlertDialog.Builder(activity)
                    .setTitle("Jump to Preloaded Mail # (Ruby / Baba)")
                    .setView(ll)
                    .setPositiveButton("Jump Now", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            try { rubyCurSeq = Math.max(1, Integer.parseInt(getTextTrim(rEt))); } catch (Throwable ignored) {}
                            try { babaCurSeq = Math.max(1, Integer.parseInt(getTextTrim(bEt))); } catch (Throwable ignored) {}
                            savePrefs();
                            refreshHudLabels();
                            Toast.makeText(app, "Jumped -> Ruby #" + rubyCurSeq + " | Baba #" + babaCurSeq, Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } catch (Throwable ignored) {}
    }

    private void openSavedAccountsViewerDialog(final Activity activity) {
        try {
            ScrollView sv = new ScrollView(activity);
            TextView tv = new TextView(activity);
            int p = dp(activity, 14);
            tv.setPadding(p, p, p, p);
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            StringBuilder sb = new StringBuilder();
            if (localSavedLog.isEmpty()) {
                sb.append("No accounts saved on this device yet.\nCompleted accounts automatically save here AND sync live to Asad Admin V1!");
            } else {
                for (int i = 0; i < localSavedLog.size(); i++) {
                    sb.append("#").append(i + 1).append(" ").append(localSavedLog.get(i)).append("\n\n");
                }
            }
            tv.setText(sb.toString());
            sv.addView(tv);

            new AlertDialog.Builder(activity)
                    .setTitle("Saved Accounts (" + completedCount + ") • Synced to Asad Admin V1")
                    .setView(sv)
                    .setPositiveButton("Copy All", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            StringBuilder cp = new StringBuilder();
                            for (int i = 0; i < localSavedLog.size(); i++) cp.append(localSavedLog.get(i)).append("\n");
                            copyToClipboardInternal(cp.toString());
                            Toast.makeText(app, "Copied All Saved Accounts!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Close", null)
                    .show();
        } catch (Throwable ignored) {}
    }

    private void openElementCustomizerDialog(final Activity activity) {
        try {
            LinearLayout ll = new LinearLayout(activity);
            ll.setOrientation(LinearLayout.VERTICAL);
            int p = dp(activity, 14);
            ll.setPadding(p, p, p, p);

            final EditText passEt = new EditText(activity);
            passEt.setText(customPass);
            passEt.setHint("Default Account Password");
            ll.addView(passEt);

            final EditText speedEt = new EditText(activity);
            speedEt.setText(String.valueOf(stepDelayMs));
            speedEt.setInputType(InputType.TYPE_CLASS_NUMBER);
            speedEt.setHint("Step Speed ms (Fast: 320 - Safe: 600)");
            ll.addView(speedEt);

            TextView flagsInfo = new TextView(activity);
            flagsInfo.setText("\n• Notification Blocker: " + (autoBlockNotifications ? "ON (Highlighted)" : "OFF")
                    + "\n• Instant Jump to Contact Info on Login: " + (directJumpAcOnLogin ? "ON" : "OFF")
                    + "\n• Hide Google & Extra Rows: " + (compactLiftOn ? "ON" : "OFF"));
            flagsInfo.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11.5f);
            ll.addView(flagsInfo);

            new AlertDialog.Builder(activity)
                    .setTitle("AD AI V12 Settings (" + VARIANT_TAG + ")")
                    .setView(ll)
                    .setPositiveButton("Save", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            String pv = getTextTrim(passEt);
                            if (pv.length() >= 4) { customPass = pv; randomPassMode = false; activePass = customPass; }
                            try {
                                stepDelayMs = Math.max(200, Math.min(2500, Integer.parseInt(getTextTrim(speedEt))));
                            } catch (Throwable ignored) {}
                            savePrefs();
                            refreshHudLabels();
                            Toast.makeText(app, "Saved! Speed=" + stepDelayMs + "ms", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNeutralButton(directJumpAcOnLogin ? "Direct AC Jump: ON" : "Direct AC Jump: OFF", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            directJumpAcOnLogin = !directJumpAcOnLogin;
                            savePrefs();
                            Toast.makeText(app, "Direct Contact Info Jump: " + (directJumpAcOnLogin ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton(compactLiftOn ? "Clean UI: ON" : "Clean UI: OFF", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface d, int w) {
                            compactLiftOn = !compactLiftOn;
                            savePrefs();
                        }
                    })
                    .show();
        } catch (Throwable ignored) {}
    }


    private void openMetaPayWalletOverlay(final Activity activity) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            View existing = root.findViewWithTag("RUBY_PAY_OVERLAY");
            if (existing != null) root.removeView(existing);

            final LinearLayout panel = new LinearLayout(activity);
            panel.setTag("RUBY_PAY_OVERLAY");
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackgroundColor(Color.parseColor("#070A14"));

            int statusH = getStatusBarHeight(activity);
            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setBackgroundColor(Color.parseColor("#141C30"));
            topBar.setPadding(dp(activity, 10), (statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 54), dp(activity, 10), dp(activity, 8));

            TextView ttl = new TextView(activity);
            ttl.setText("Pay Wallet & Payment Methods");
            ttl.setTextColor(Color.parseColor("#FFD54F"));
            ttl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            ttl.setTypeface(Typeface.DEFAULT_BOLD);
            topBar.addView(ttl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final WebView wv = new WebView(activity);

            TextView fbPayBtn = createChip(activity, "pay.fb", "#4A148C", "#EA80FC");
            fbPayBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { wv.loadUrl("https://pay.facebook.com/"); }
            });
            topBar.addView(fbPayBtn);

            TextView closeBtn = createChip(activity, "\u2715 Close", "#263238", "#90A4AE");
            addGap(activity, closeBtn);
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { root.removeView(panel); }
            });
            topBar.addView(closeBtn);
            panel.addView(topBar);

            wv.setBackgroundColor(Color.parseColor("#070A14"));
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            if (Build.VERSION.SDK_INT >= 21) cm.setAcceptThirdPartyCookies(wv, true);
            wv.getSettings().setJavaScriptEnabled(true);
            wv.getSettings().setDomStorageEnabled(true);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onReceivedSslError(WebView view, SslErrorHandler hSsl, SslError err) {
                    hSsl.proceed();
                }
            });
            wv.loadUrl("https://accountscenter.meta.com/meta_pay_wallet/");

            panel.addView(wv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(panel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            ensureCleanHud(activity);
        } catch (Throwable ignored) {}
    }

    // ==================== DIRECT CONTACT INFO WEBVIEW OVERLAY ====================
    private void openDirectAccountsCenterContactOverlay(final Activity activity, boolean forceOpen) {
        try {
            if (activity == null || activity.getWindow() == null) return;
            View decor = activity.getWindow().getDecorView();
            if (!(decor instanceof ViewGroup)) return;
            final ViewGroup root = (ViewGroup) decor;

            View existing = root.findViewWithTag(DIRECT_AC_TAG);
            if (existing != null) {
                if (!forceOpen) return;
                root.removeView(existing);
            }

            final LinearLayout panel = new LinearLayout(activity);
            panel.setTag(DIRECT_AC_TAG);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackgroundColor(Color.parseColor("#080C16"));

            int statusH = getStatusBarHeight(activity);
            LinearLayout topBar = new LinearLayout(activity);
            topBar.setOrientation(LinearLayout.HORIZONTAL);
            topBar.setGravity(Gravity.CENTER_VERTICAL);
            topBar.setBackgroundColor(Color.parseColor("#111927"));
            // Extra top padding so the floating HUD sits comfortably above the WebView content
            topBar.setPadding(dp(activity, 12), (statusH > 0 ? statusH : dp(activity, 28)) + dp(activity, 54), dp(activity, 12), dp(activity, 8));

            TextView ttl = new TextView(activity);
            ttl.setText("Contact info • Instant Add 2nd & Delete Old Email");
            ttl.setTextColor(Color.parseColor(ACCENT_HEX));
            ttl.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.0f);
            ttl.setTypeface(Typeface.DEFAULT_BOLD);
            topBar.addView(ttl, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView closeBtn = createChip(activity, "\u2715 Native UI", "#263238", "#90A4AE");
            closeBtn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { root.removeView(panel); }
            });
            topBar.addView(closeBtn);
            panel.addView(topBar);

            final WebView wv = new WebView(activity);
            wv.setBackgroundColor(Color.parseColor("#080C16"));
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            if (Build.VERSION.SDK_INT >= 21) cm.setAcceptThirdPartyCookies(wv, true);

            wv.getSettings().setJavaScriptEnabled(true);
            wv.getSettings().setDomStorageEnabled(true);
            wv.setWebViewClient(new WebViewClient() {
                @Override
                public void onReceivedSslError(WebView view, SslErrorHandler hSsl, SslError err) {
                    hSsl.proceed();
                }

                @Override
                public void onPageFinished(WebView view, String url) {
                    super.onPageFinished(view, url);
                    driveSingleWebView(view, activity);
                }
            });
            wv.loadUrl("https://accountscenter.meta.com/personal_info/contact_points/");

            panel.addView(wv, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            root.addView(panel, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            ensureCleanHud(activity);
        } catch (Throwable ignored) {}
    }

    // ==================== V12 NATIVE FLOW ENGINE (ALL VIDEO BUGS RESOLVED) ====================
    private void runNativeFlowEngine(final Activity activity) {
        List<View> roots = getAllWindowRoots(activity);
        List<View> allViews = new ArrayList<View>();
        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), allViews);

        String dump = dumpAllScreenText(roots, allViews).toLowerCase(Locale.US).trim();

        if (compactLiftOn) {
            hideClutterElementsCleanly(allViews);
        }

        driveAllWebViews(allViews, activity);

        long now = System.currentTimeMillis();
        if (now - lastActionTs < Math.max(200L, stepDelayMs)) return;

        if (dump.length() < 5) return;
        String sig = (dump.length() > 180 ? dump.substring(0, 180) : dump) + "#" + dump.length();
        if (!sig.equals(lastScreenSignature)) {
            lastScreenSignature = sig;
            screenStableSinceTs = now;
            return;
        }
        if (now - screenStableSinceTs < 380L) return;

        // 1. HIGHLIGHTED NOTIFICATION BLOCKER: Dismiss OS or in-app notification popups immediately!
        if (autoBlockNotifications) {
            if (dump.contains("allow") && dump.contains("notifications") && (dump.contains("don't allow") || dump.contains("deny"))) {
                if (triggerNativeClick(roots, allViews, "don't allow", true)
                        || triggerNativeClick(roots, allViews, "deny", true)
                        || triggerNativeClick(roots, allViews, "allow", true)) {
                    lastActionTs = now;
                    return;
                }
            }
            if (dump.contains("turn on notifications") || dump.contains("get notified about your vibes")) {
                if (!triggerNativeClick(roots, allViews, "not now", true)
                        && !triggerNativeClick(roots, allViews, "skip", true)
                        && !triggerNativeClick(roots, allViews, "close", true)) {
                    try { activity.onBackPressed(); } catch (Throwable ignored) {}
                }
                lastActionTs = now;
                return;
            }
        }

        // 2. SINGLE-PASS DATE PICKER HANDLER: Sets 1973..1997 once and locks dobSetOnceThisSession = true!
        if (handleDateDialogNatively(roots, allViews)) {
            dobSetOnceThisSession = true;
            lastActionTs = now;
            return;
        }

        // 3. CONFIRMED OLD EMAIL DELETION -> Save to Asad Admin V1 & Instant Clean Session Reset!
        if (secondEmailAdded && (dump.contains("email deleted") || dump.contains("deleted email")
                || dump.contains("email removed") || dump.contains("you've deleted your email"))) {
            lastActionTs = now;
            scheduleConfirmedResetAfterDelete(activity, 900L);
            return;
        }
        if (secondEmailAdded && deletePasswordSubmitted && (now - deletePassSubmitTs > 2200L) && dump.contains("contact info")) {
            List<String> curMails = extractAllEmailsFromText(dump);
            if (curMails.size() == 1 && secondEmail.length() > 0 && curMails.get(0).equalsIgnoreCase(secondEmail)) {
                lastActionTs = now;
                scheduleConfirmedResetAfterDelete(activity, 800L);
                return;
            }
        }

        if (!ultraAuto) return;

        // STEP 0: WELCOME
        if ((dump.contains("get started with meta ai") || dump.contains("set up a device"))
                && !dump.contains("mobile number or email")) {
            if (triggerNativeClick(roots, allViews, "log in or create an account", true)
                    || triggerNativeClick(roots, allViews, "log in or create an account", false)
                    || triggerNativeClick(roots, allViews, "continue with email", false)
                    || triggerNativeClick(roots, allViews, "log in", true)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 1: FIRST EMAIL
        if (dump.contains("mobile number or email") && !dump.contains("confirm your account")) {
            EditText emailEt = findEditText(allViews, false);
            if (emailEt != null) {
                String curVal = getTextTrim(emailEt);
                String candidateMail = primaryEmail.length() > 4 ? primaryEmail : extractFirst(latestClipText, EMAIL_REGEX);
                if (curVal.length() == 0 && apiAutoMail && (candidateMail.length() == 0 || candidateMail.equalsIgnoreCase(lastPastedEmail))) {
                    triggerApiGenerateEmailAsync(false);
                    return;
                }
                if (curVal.length() == 0 && candidateMail.length() > 4 && !candidateMail.equalsIgnoreCase(lastPastedEmail)) {
                    resetOtpMemoryForEmail(candidateMail);
                    fillTextNatively(activity, emailEt, candidateMail);
                    lastPastedEmail = candidateMail;
                    primaryEmail = candidateMail;
                    savePrefs();
                    refreshHudLabels();
                    lastActionTs = now;
                    scheduleNativeClick("next", 320L);
                    return;
                } else if (extractFirst(curVal, EMAIL_REGEX).length() > 0) {
                    if (primaryEmail.length() == 0) {
                        primaryEmail = extractFirst(curVal, EMAIL_REGEX);
                        savePrefs();
                    }
                    if (triggerNativeClick(roots, allViews, "next", true) || fireImeAction(emailEt)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("create new account") && !dump.contains("mobile number or email")) {
            if (triggerNativeClick(roots, allViews, "create new account", true)
                    || triggerNativeClick(roots, allViews, "create new account", false)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 2: BIRTHDAY (NEVER OPENS 2ND TIME!) + PASSWORD
        if (dump.contains("get started on meta ai") || (dump.contains("birthday") && dump.contains("password"))) {
            boolean badDob = !dobSetOnceThisSession && (dump.contains("0 years old") || dump.contains("1 year old")
                    || dump.contains("2026") || dump.contains("2025") || dump.contains("2000"));
            if (!badDob) {
                dobSetOnceThisSession = true;
            }

            EditText passEt = findEditText(allViews, true);
            if (passEt == null) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) passEt = ets.get(ets.size() - 1);
            }
            if (passEt != null && getTextTrim(passEt).length() == 0) {
                fillTextNatively(activity, passEt, activePass);
            }

            if (badDob) {
                if (triggerNativeClick(roots, allViews, "0 years old", false)
                        || triggerNativeClick(roots, allViews, "2026", false)
                        || triggerNativeClick(roots, allViews, "birthday", false)) {
                    lastActionTs = now;
                    return;
                }
            } else if (passEt != null && getTextTrim(passEt).length() >= 4) {
                if (triggerNativeClick(roots, allViews, "continue", true) || fireImeAction(passEt)) {
                    lastActionTs = now;
                    return;
                }
            }
        }

        // STEP 3: USERNAME / DETAILS
        if ((dump.contains("edit your meta ai details") || dump.contains("name (optional)"))
                && !dump.contains("confirm your account") && !dump.contains("6-digit code")) {
            if (dump.contains("already taken") || dump.contains("not available") || dump.contains("try another")) {
                List<EditText> ets = findAllVisibleEditTexts(allViews);
                if (!ets.isEmpty()) {
                    Random r = new Random();
                    String cleanUser = "ad" + (char) ('a' + r.nextInt(26)) + (char) ('a' + r.nextInt(26)) + (1000 + r.nextInt(8999));
                    fillTextNatively(activity, ets.get(0), cleanUser);
                    lastActionTs = now;
                    scheduleNativeClick("confirm", 320L);
                    return;
                }
            }
            if (triggerNativeClick(roots, allViews, "confirm", true)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 4 & STEP 6: STRICT FRESH-ONLY 6-DIGIT OTP
        if (dump.contains("confirm your account") || dump.contains("6-digit code")
                || dump.contains("enter your confirmation code")
                || dump.contains("we sent an email with your confirmation code")) {
            boolean isFirstSignupOtp = dump.contains("confirm your account") && secondEmail.length() == 0;
            String expectedMail = isFirstSignupOtp ? primaryEmail : (secondEmail.length() > 0 ? secondEmail : primaryEmail);

            if (apiAutoMail && expectedMail.length() > 4) {
                triggerApiPollOtpAsync(expectedMail);
            }

            String validOtp = "";
            if (apiAutoMail) {
                if (freshFetchedOtp.length() == 6
                        && expectedMail.trim().equalsIgnoreCase(freshOtpOwnerEmail)
                        && !freshFetchedOtp.equals(lastPastedOtp)) {
                    validOtp = freshFetchedOtp;
                }
            } else {
                String co = extractFirst(latestClipText, OTP_REGEX);
                if (co.length() == 6 && !co.equals(lastPastedOtp)) validOtp = co;
            }

            if (validOtp.length() == 6) {
                if (fillOtpFieldsNatively(activity, allViews, validOtp)) {
                    lastPastedOtp = validOtp;
                    freshFetchedOtp = "";
                    latestClipText = "";
                    if (!isFirstSignupOtp && secondEmail.length() > 0) {
                        secondEmailAdded = true;
                        savePrefs();
                    } else {
                        signedInConfirmed = true;
                    }
                    refreshHudLabels();
                    lastActionTs = now;
                    scheduleNativeClick(isFirstSignupOtp ? "continue" : "next", 360L);
                    return;
                }
            }
            return;
        }

        // STEP 5: IMMEDIATELY OPEN CONTACT INFO RIGHT AFTER SIGN-IN!
        if (dump.contains("signing in")) {
            signedInConfirmed = true;
            return;
        }

        boolean landedPostLogin = !secondEmailAdded
                && (dump.contains("continue with meta ai") || dump.contains("ask meta ai")
                || dump.contains("where should we start") || dump.contains("hey! i'm meta ai")
                || dump.contains("message meta ai"));

        if (landedPostLogin && directJumpAcOnLogin && !directAcLaunchedThisSession) {
            signedInConfirmed = true;
            directAcLaunchedThisSession = true;
            // Pre-generate 2nd email immediately so Contact Info fills it without waiting!
            if (apiAutoMail && secondEmail.length() == 0) {
                triggerApiGenerateEmailAsync(true);
            }
            lastActionTs = now;
            openDirectAccountsCenterContactOverlay(activity, true);
            return;
        }

        if (!secondEmailAdded && dump.contains("continue with meta ai")) {
            signedInConfirmed = true;
            if (triggerNativeClick(roots, allViews, "continue", true)) {
                lastActionTs = now;
                return;
            }
        }

        // Native Menu Route Fallback (if user closed Direct AC overlay manually)
        boolean isHomeChatScreen = (dump.contains("ask meta ai") || dump.contains("where should we start")
                || dump.contains("hey! i'm meta ai") || dump.contains("message meta ai"))
                && !dump.contains("meta account") && !dump.contains("login and security") && !dump.contains("contact info");
        if (!secondEmailAdded && isHomeChatScreen) {
            if (triggerNativeClick(roots, allViews, "settings", true)
                    || triggerNativeClick(roots, allViews, "profile", true)
                    || triggerNativeClick(roots, allViews, "your profile", false)
                    || triggerNativeClick(roots, allViews, "account settings", false)
                    || triggerNativeClick(roots, allViews, "menu", true)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded
                && (dump.contains("meta account") || dump.contains("accounts centre") || dump.contains("accounts center"))
                && !dump.contains("login and security")
                && !dump.contains("contact info")) {
            if (triggerNativeClick(roots, allViews, "meta account", true)
                    || triggerNativeClick(roots, allViews, "meta account", false)
                    || triggerNativeClick(roots, allViews, "accounts centre", true)
                    || triggerNativeClick(roots, allViews, "accounts center", true)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded
                && dump.contains("login and security")
                && !dump.contains("contact info")
                && !dump.contains("change password")
                && !dump.contains("two-factor authentication")) {
            if (triggerNativeClick(roots, allViews, "login and security", true)
                    || triggerNativeClick(roots, allViews, "login and security", false)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded
                && dump.contains("contact info")
                && (dump.contains("change password") || dump.contains("two-factor")
                || dump.contains("security checkup") || dump.contains("where you're logged in")
                || dump.contains("passkey"))
                && !dump.contains("add new contact info")) {
            if (triggerNativeClick(roots, allViews, "contact info", true)
                    || triggerNativeClick(roots, allViews, "contact info", false)) {
                lastActionTs = now;
                return;
            }
        }

        if (!secondEmailAdded
                && (dump.contains("add email") || dump.contains("add email address"))
                && (dump.contains("add mobile number") || dump.contains("which would you like to add"))
                && !dump.contains("enter email")) {
            if (triggerNativeClick(roots, allViews, "add email", true)
                    || triggerNativeClick(roots, allViews, "add email address", true)
                    || triggerNativeClick(roots, allViews, "add email", false)) {
                lastActionTs = now;
                return;
            }
        }

        // 5E: NATIVE ADD 2ND EMAIL
        if (dump.contains("add email")
                && (dump.contains("enter email") || dump.contains("access any profiles")
                || dump.contains("email address") || findEditText(allViews, false) != null)
                && !dump.contains("add mobile number")) {
            EditText addEt = findEditText(allViews, false);
            if (addEt != null) {
                String cur = getTextTrim(addEt);
                String candidate2 = (secondEmail.length() > 4 && !secondEmail.equalsIgnoreCase(primaryEmail))
                        ? secondEmail : extractFirst(latestClipText, EMAIL_REGEX);
                if (cur.length() == 0 && apiAutoMail && (candidate2.length() == 0 || candidate2.equalsIgnoreCase(primaryEmail))) {
                    triggerApiGenerateEmailAsync(true);
                    return;
                }
                if (cur.length() == 0 && candidate2.length() > 4
                        && !candidate2.equalsIgnoreCase(primaryEmail)
                        && !candidate2.equalsIgnoreCase(lastPastedEmail)) {
                    resetOtpMemoryForEmail(candidate2);
                    fillTextNatively(activity, addEt, candidate2);
                    lastPastedEmail = candidate2;
                    secondEmail = candidate2;
                    savePrefs();
                    refreshHudLabels();
                    lastActionTs = now;
                    return;
                } else if (extractFirst(cur, EMAIL_REGEX).length() > 0) {
                    if (secondEmail.length() == 0) {
                        secondEmail = extractFirst(cur, EMAIL_REGEX);
                        savePrefs();
                    }
                    selectUncheckedProfileCheckboxNatively(roots);
                    if (triggerNativeClick(roots, allViews, "next", true) || fireImeAction(addEt)) {
                        lastActionTs = now;
                        return;
                    }
                }
            }
        }

        if (dump.contains("added your email") || dump.contains("email added") || dump.contains("you've added your email")) {
            secondEmailAdded = true;
            savePrefs();
            if (triggerNativeClick(roots, allViews, "done", true) || triggerNativeClick(roots, allViews, "close", true)) {
                lastActionTs = now;
                return;
            }
        }

        // STEP 7B: SECURITY PASSWORD RE-ENTRY
        if (dump.contains("for your security") || dump.contains("re-enter your password")) {
            EditText secPass = findEditText(allViews, true);
            if (secPass == null) secPass = findEditText(allViews, false);
            if (secPass != null && !deletePasswordSubmitted) {
                if (getTextTrim(secPass).length() == 0) {
                    fillTextNatively(activity, secPass, activePass);
                }
                deletePasswordSubmitted = true;
                deletePassSubmitTs = now;
                lastActionTs = now;
                scheduleNativeClick("continue", 320L);
                return;
            }
        }

        // STEP 7A: ONE-SHOT DELETE OLD EMAIL (ZERO BACKGROUND CLICK LOOP!)
        if (secondEmailAdded && dump.contains("delete email") && (now - lastDeleteTapTs > 1800L)) {
            boolean isConfirmPopup = dump.contains("cancel") || dump.contains("no longer be able") || dump.contains("delete email?");
            if (isConfirmPopup && !deleteConfirmClickedOnce) {
                if (triggerNativeClick(roots, allViews, "delete", true)) {
                    deleteConfirmClickedOnce = true;
                    lastDeleteTapTs = now;
                    lastActionTs = now;
                    return;
                }
            } else if (!isConfirmPopup && !deleteRowClickedOnce) {
                if (triggerNativeClick(roots, allViews, "delete email", true)
                        || triggerNativeClick(roots, allViews, "delete email", false)) {
                    deleteRowClickedOnce = true;
                    lastDeleteTapTs = now;
                    lastActionTs = now;
                    return;
                }
            }
        }

        // CONTACT INFO HUB: Tap old email ONLY once when 2+ emails are confirmed!
        if (dump.contains("contact info")
                && !dump.contains("change password")
                && !dump.contains("two-factor")
                && !dump.contains("manage visibility")
                && !dump.contains("add mobile number")) {
            List<String> visibleEmails = extractAllEmailsFromText(dump);
            if (visibleEmails.size() >= 2 && !deleteRowClickedOnce) {
                secondEmailAdded = true;
                savePrefs();
                String targetOld = primaryEmail;
                if (targetOld.length() == 0 || targetOld.equalsIgnoreCase(secondEmail)) {
                    for (int i = 0; i < visibleEmails.size(); i++) {
                        if (!visibleEmails.get(i).equalsIgnoreCase(secondEmail)) {
                            targetOld = visibleEmails.get(i);
                            break;
                        }
                    }
                }
                if (targetOld.length() > 0 && (now - lastDeleteTapTs > 1800L)
                        && triggerNativeClick(roots, allViews, targetOld.toLowerCase(Locale.US), false)) {
                    lastDeleteTapTs = now;
                    lastActionTs = now;
                    return;
                }
            } else if (!secondEmailAdded && visibleEmails.size() < 2) {
                if (visibleEmails.size() == 1 && primaryEmail.length() == 0) {
                    primaryEmail = visibleEmails.get(0);
                    savePrefs();
                }
                if (triggerNativeClick(roots, allViews, "add new contact info", true)
                        || triggerNativeClick(roots, allViews, "add new contact info", false)
                        || triggerNativeClick(roots, allViews, "add new contact", false)
                        || triggerNativeClick(roots, allViews, "add email", true)) {
                    lastActionTs = now;
                    return;
                }
            }
        }
    }

    private void selectUncheckedProfileCheckboxNatively(List<View> roots) {
        for (int i = 0; i < roots.size(); i++) {
            View rv = roots.get(i);
            if (rv == null || !rv.isAttachedToWindow()) continue;
            try {
                AccessibilityNodeInfo node = rv.createAccessibilityNodeInfo();
                if (node != null) checkAccBoxRecursive(node, 0);
            } catch (Throwable ignored) {}
        }
    }

    private void checkAccBoxRecursive(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 24) return;
        if (node.isCheckable() && !node.isChecked() && node.isVisibleToUser()) {
            AccessibilityNodeInfo cur = node;
            for (int u = 0; u < 4 && cur != null; u++) {
                if (cur.isClickable()) {
                    cur.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                    return;
                }
                cur = cur.getParent();
            }
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            checkAccBoxRecursive(node.getChild(i), depth + 1);
        }
    }

    // ==================== ONE-SHOT WEBVIEW CONTACT INFO AUTOMATION (NO DELETE SPAM!) ====================
    private void driveAllWebViews(List<View> views, Activity activity) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof WebView && v.isShown()) {
                driveSingleWebView((WebView) v, activity);
            }
        }
    }

    private void driveSingleWebView(WebView wv, Activity activity) {
        try {
            if (wv.getUrl() != null && wv.getUrl().contains("ad_email_deleted")) {
                scheduleConfirmedResetAfterDelete(activity, 850L);
                return;
            }
            if (!ultraAuto) return;

            if (apiAutoMail) {
                if (!secondEmailAdded && secondEmail.length() == 0) {
                    triggerApiGenerateEmailAsync(true);
                } else if (secondEmail.length() > 0 && !secondEmailAdded) {
                    triggerApiPollOtpAsync(secondEmail);
                }
            }

            String useOtp = "";
            if (apiAutoMail) {
                if (freshFetchedOtp.length() == 6
                        && secondEmail.trim().equalsIgnoreCase(freshOtpOwnerEmail)
                        && !freshFetchedOtp.equals(lastPastedOtp)) {
                    useOtp = freshFetchedOtp;
                }
            } else {
                String co = extractFirst(latestClipText, OTP_REGEX);
                if (co.length() == 6 && !co.equals(lastPastedOtp)) useOtp = co;
            }

            String safePass = activePass.replace("\\", "\\\\").replace("'", "\\'");
            String safeOld = primaryEmail.toLowerCase(Locale.US).replace("'", "\\'");
            String safeNew = (!secondEmail.equalsIgnoreCase(primaryEmail)) ? secondEmail.replace("'", "\\'") : "";

            // Notice window.__adDelStep guard inside JS so WebView NEVER spam-clicks Delete repeatedly!
            String js = "(function(){"
                    + "var now=Date.now();if(window.__adLastTick&&(now-window.__adLastTick<950))return;window.__adLastTick=now;"
                    + "var b=(document.body&&document.body.innerText)?document.body.innerText.toLowerCase():'';"
                    + "if(!b)return;"
                    + "var all=document.querySelectorAll('a,button,div[role=button],span');"
                    + "for(var h=0;h<all.length;h++){var ht=(all[h].innerText||'').trim().toLowerCase();"
                    + "  if(ht==='add mobile number'||ht==='add phone number'||ht.indexOf('continue with google')!==-1){all[h].style.display='none';}"
                    + "}"
                    + "if(b.indexOf('email deleted')!==-1||b.indexOf('deleted email')!==-1||b.indexOf('deleted your email')!==-1){window.location.href='about:blank#ad_email_deleted';return;}"
                    + "if(b.indexOf('for your security')!==-1||b.indexOf('re-enter your password')!==-1){"
                    + "  if(window.__adPwSent)return;"
                    + "  var pw=document.querySelector('input[type=password]');"
                    + "  if(pw&&!pw.value){"
                    + "    var s=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;"
                    + "    s.call(pw,'" + safePass + "');pw.dispatchEvent(new Event('input',{bubbles:true}));"
                    + "  }"
                    + "  for(var i=0;i<all.length;i++){if((all[i].innerText||'').trim().toLowerCase()==='continue'){window.__adPwSent=1;all[i].click();return;}}"
                    + "}"
                    + "if((b.indexOf('confirmation code')!==-1||b.indexOf('6-digit')!==-1)&&'" + useOtp + "'.length===6){"
                    + "  var ins=document.querySelectorAll('input:not([type=hidden]):not([type=checkbox])');"
                    + "  if(ins.length>=1&&!ins[0].value){"
                    + "    var s1=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;"
                    + "    s1.call(ins[0],'" + useOtp + "');ins[0].dispatchEvent(new Event('input',{bubbles:true}));"
                    + "  }"
                    + "  for(var j=0;j<all.length;j++){var tj=(all[j].innerText||'').trim().toLowerCase();if(tj==='next'||tj==='continue'){all[j].click();return;}}"
                    + "}"
                    + "if(b.indexOf('add email')!==-1&&(b.indexOf('enter email')!==-1||document.querySelectorAll('input').length>0)){"
                    + "  var emIn=document.querySelector('input[type=email],input[type=text]');"
                    + "  if(emIn&&!emIn.value&&'" + safeNew + "'.length>4){"
                    + "    var s2=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;"
                    + "    s2.call(emIn,'" + safeNew + "');emIn.dispatchEvent(new Event('input',{bubbles:true}));"
                    + "  }"
                    + "  if(emIn&&emIn.value.indexOf('@')!==-1&&!window.__adEm2Sent){"
                    + "    var cbs=document.querySelectorAll('input[type=checkbox],[role=checkbox]');"
                    + "    for(var x=0;x<cbs.length;x++){if(cbs[x].getAttribute('aria-checked')==='false'||cbs[x].checked===false)cbs[x].click();}"
                    + "    for(var n=0;n<all.length;n++){if((all[n].innerText||'').trim().toLowerCase()==='next'){window.__adEm2Sent=1;all[n].click();return;}}"
                    + "  }"
                    + "}"
                    + "if(b.indexOf('delete email')!==-1){"
                    + "  var isPopup=(b.indexOf('cancel')!==-1||b.indexOf('no longer be able')!==-1);"
                    + "  if(isPopup&&!window.__adDelConfirmOnce){"
                    + "    for(var d=all.length-1;d>=0;d--){if((all[d].innerText||'').trim().toLowerCase()==='delete'){window.__adDelConfirmOnce=1;all[d].click();return;}}"
                    + "  } else if(!isPopup&&!window.__adDelRowOnce){"
                    + "    for(var d2=all.length-1;d2>=0;d2--){if((all[d2].innerText||'').trim().toLowerCase()==='delete email'){window.__adDelRowOnce=1;all[d2].click();return;}}"
                    + "  }"
                    + "  return;"
                    + "}"
                    + "if(b.indexOf('contact info')!==-1){"
                    + "  if('" + safeOld + "'.length>4&&'" + safeNew.toLowerCase(Locale.US) + "'.length>4&&b.indexOf('" + safeNew.toLowerCase(Locale.US) + "')!==-1){"
                    + "    if(!window.__adOldTapped){for(var o=0;o<all.length;o++){if((all[o].innerText||'').toLowerCase().indexOf('" + safeOld + "')!==-1){window.__adOldTapped=1;all[o].click();return;}}}"
                    + "    return;"
                    + "  }"
                    + "  for(var a=0;a<all.length;a++){var ta=(all[a].innerText||'').trim().toLowerCase();if(ta==='add email'||ta==='add email address'){all[a].click();return;}}"
                    + "  for(var a2=0;a2<all.length;a2++){var ta2=(all[a2].innerText||'').trim().toLowerCase();if(ta2==='add new contact info'||ta2==='add new contact'){all[a2].click();return;}}"
                    + "}"
                    + "})();";
            if (useOtp.length() == 6) {
                lastPastedOtp = useOtp;
                freshFetchedOtp = "";
                secondEmailAdded = true;
                savePrefs();
                refreshHudLabels();
            }
            wv.evaluateJavascript(js, null);
        } catch (Throwable ignored) {}
    }

    private void hideClutterElementsCleanly(List<View> views) {
        String[] hideItems = {
                "continue with google", "sign in with google", "log in with google",
                "why do i need to provide my birthday", "we'll use this info to help personalise",
                "look for an email from notification@", "by tapping confirm, you agree",
                "add mobile number", "view profile", "your likeness", "saved locations", "shop online",
                "virtual try-on", "meta ai free", "app appearance", "accent colour", "accent color",
                "help & support", "data & privacy", "app info", "legal & safety", "family centre",
                "family center", "account status", "subscriptions", "cross-profile experiences",
                "meta pay", "meta security checkup", "two-factor authentication", "passkey",
                "where you're logged in", "emails from meta"
        };

        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof TextView && !(v instanceof EditText) && v.isShown()) {
                CharSequence cs = ((TextView) v).getText();
                if (cs == null) continue;
                String low = cs.toString().trim().toLowerCase(Locale.US);
                if (low.length() == 0) continue;
                if (low.contains("meta account") || low.contains("accounts centre") || low.contains("accounts center")
                        || low.contains("login and security") || low.contains("contact info")
                        || low.contains("add email") || low.contains("add new contact")
                        || low.contains("delete") || low.equals("next")
                        || low.equals("continue") || low.equals("confirm")) {
                    continue;
                }
                for (int j = 0; j < hideItems.length; j++) {
                    if (low.contains(hideItems[j])) {
                        v.setVisibility(View.GONE);
                        break;
                    }
                }
            }
        }
    }

    private boolean isForbiddenLabel(String textLower) {
        if (textLower == null || textLower.length() == 0) return false;
        for (int i = 0; i < FORBIDDEN_CLICK_TARGETS.length; i++) {
            if (textLower.contains(FORBIDDEN_CLICK_TARGETS[i])) return true;
        }
        return false;
    }

    private boolean triggerNativeClick(List<View> roots, List<View> views, String targetLower, boolean exact) {
        if (isForbiddenLabel(targetLower)) return false;

        for (int i = views.size() - 1; i >= 0; i--) {
            View v = views.get(i);
            if (!v.isShown() || v instanceof EditText) continue;
            String txt = "";
            if (v instanceof TextView && ((TextView) v).getText() != null) {
                txt = ((TextView) v).getText().toString().trim().toLowerCase(Locale.US);
            } else if (v.getContentDescription() != null) {
                txt = v.getContentDescription().toString().trim().toLowerCase(Locale.US);
            }
            if (txt.length() == 0 || isForbiddenLabel(txt)) continue;
            if (exact ? txt.equals(targetLower) : txt.contains(targetLower)) {
                if (performClickUpward(v)) return true;
            }
        }

        for (int i = roots.size() - 1; i >= 0; i--) {
            View rv = roots.get(i);
            if (rv == null || !rv.isAttachedToWindow() || rv.getWidth() <= 0) continue;
            try {
                AccessibilityNodeInfo node = rv.createAccessibilityNodeInfo();
                if (node != null && performAccNodeClickOnly(node, targetLower, exact, 0)) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    private boolean performAccNodeClickOnly(AccessibilityNodeInfo node, String targetLower, boolean exact, int depth) {
        if (node == null || depth > 28) return false;
        for (int i = node.getChildCount() - 1; i >= 0; i--) {
            if (performAccNodeClickOnly(node.getChild(i), targetLower, exact, depth + 1)) return true;
        }
        String ts = node.getText() != null ? node.getText().toString().trim().toLowerCase(Locale.US) : "";
        String ds = node.getContentDescription() != null ? node.getContentDescription().toString().trim().toLowerCase(Locale.US) : "";
        if (isForbiddenLabel(ts) || isForbiddenLabel(ds)) return false;

        boolean matched = exact
                ? (ts.equals(targetLower) || ds.equals(targetLower))
                : ((ts.length() > 0 && ts.contains(targetLower)) || (ds.length() > 0 && ds.contains(targetLower)));
        if (matched && node.isVisibleToUser()) {
            AccessibilityNodeInfo cur = node;
            for (int up = 0; up < 6 && cur != null; up++) {
                String pTxt = cur.getText() != null ? cur.getText().toString().toLowerCase(Locale.US) : "";
                String pDesc = cur.getContentDescription() != null ? cur.getContentDescription().toString().toLowerCase(Locale.US) : "";
                if (isForbiddenLabel(pTxt) || isForbiddenLabel(pDesc)) return false;
                if (cur.isClickable() && cur.isEnabled()) {
                    if (cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true;
                }
                cur = cur.getParent();
            }
            return node.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        }
        return false;
    }

    private void scheduleNativeClick(final String targetLower, long delayMs) {
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    if (currentActivity != null && !currentActivity.isFinishing() && !resetInProgress) {
                        List<View> roots = getAllWindowRoots(currentActivity);
                        List<View> views = new ArrayList<View>();
                        for (int i = 0; i < roots.size(); i++) collectViews(roots.get(i), views);
                        triggerNativeClick(roots, views, targetLower, true);
                    }
                } catch (Throwable ignored) {}
            }
        }, delayMs);
    }

    private boolean handleDateDialogNatively(List<View> roots, List<View> views) {
        boolean foundPicker = false;
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof DatePicker && v.isShown()) {
                foundPicker = true;
                DatePicker dp = (DatePicker) v;
                if (dp.getYear() > 1999 || dp.getYear() < 1971) {
                    dp.updateDate(activeYear, activeMonth, activeDay);
                }
            } else if (v instanceof NumberPicker && v.isShown()) {
                NumberPicker np = (NumberPicker) v;
                if (np.getMaxValue() >= 2020) {
                    foundPicker = true;
                    if (np.getValue() > 1999 || np.getValue() < 1971) {
                        try {
                            Method m = NumberPicker.class.getDeclaredMethod("setValueInternal", int.class, boolean.class);
                            m.setAccessible(true);
                            m.invoke(np, activeYear, true);
                        } catch (Throwable t) { np.setValue(activeYear); }
                    }
                }
            }
        }
        return foundPicker && (triggerNativeClick(roots, views, "set", true)
                || triggerNativeClick(roots, views, "ok", true)
                || triggerNativeClick(roots, views, "done", true));
    }

    // ==================== INSTANT FORCE-RESET & AUTO-SAVE (NO STUCK FLAGS, NO APP CRASH) ====================
    private void scheduleConfirmedResetAfterDelete(final Activity activity, long waitMs) {
        if (resetInProgress) return;
        resetInProgress = true;
        Toast.makeText(app, "\u2705 Saved to Asad Admin V1! Resetting for Next...", Toast.LENGTH_SHORT).show();
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                resetInProgress = false;
                fastAuthOnlyClearData(activity, true);
            }
        }, waitMs);
    }

    public void fastAuthOnlyClearData(Activity activity, boolean accountCompleted) {
        if (resetInProgress) return;
        resetInProgress = true;
        try {
            if (accountCompleted) {
                completedCount++;
                String finalMail = secondEmail.length() > 0 ? secondEmail : primaryEmail;
                if (finalMail.length() > 0) {
                    recordCompletedAccountEverywhere(finalMail, activePass, activeDobLabel, primaryEmail);
                }
            }
            primaryEmail = "";
            secondEmail = "";
            lastPastedEmail = "";
            lastPastedOtp = "";
            freshFetchedOtp = "";
            freshOtpOwnerEmail = "";
            baselineOldOtp = "";

            dobSetOnceThisSession = false;
            signedInConfirmed = false;
            directAcLaunchedThisSession = false;
            secondEmailAdded = false;
            deleteRowClickedOnce = false;
            deleteConfirmClickedOnce = false;
            lastDeleteTapTs = 0L;
            deletePasswordSubmitted = false;
            emeraldBoxId = "";
            latestClipText = "";

            rollSessionIdentity();
            savePrefs();
            refreshHudLabels();
            syncRemoteConfigAndAsadAdminAsync();

            try {
                CookieManager cm = CookieManager.getInstance();
                cm.removeAllCookies(null);
                cm.flush();
                WebStorage.getInstance().deleteAllData();
            } catch (Throwable ignored) {}

            File dataDir = new File(app.getApplicationInfo().dataDir);
            File[] dirs = dataDir.listFiles();
            if (dirs != null) {
                for (int i = 0; i < dirs.length; i++) {
                    File d = dirs[i];
                    String name = d.getName();
                    if ("lib".equals(name) || "cache".equals(name) || name.contains("code_cache")
                            || name.contains("shader") || name.contains("oat") || name.contains("bloks")) {
                        continue;
                    }
                    if ("shared_prefs".equals(name)) {
                        wipeAuthPrefsOnly(d);
                    } else if ("databases".equals(name) || "app_webview".equals(name) || name.contains("light_prefs")) {
                        wipeDirectoryKeepingFile(d, null);
                    }
                }
            }

            if (activity != null && activity.getWindow() != null) {
                View decor = activity.getWindow().getDecorView();
                if (decor instanceof ViewGroup) {
                    View ac = ((ViewGroup) decor).findViewWithTag(DIRECT_AC_TAG);
                    if (ac != null) ((ViewGroup) decor).removeView(ac);
                }
            }

            Intent launch = app.getPackageManager().getLaunchIntentForPackage(app.getPackageName());
            if (launch != null) {
                if (activity != null && !activity.isFinishing()) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    activity.startActivity(launch);
                    activity.overridePendingTransition(0, 0);
                } else {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    app.startActivity(launch);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            handler.postDelayed(new Runnable() {
                @Override public void run() { resetInProgress = false; }
            }, 500L);
        }
    }

    private void wipeAuthPrefsOnly(File spDir) {
        File[] files = spDir.listFiles();
        if (files == null) return;
        for (int i = 0; i < files.length; i++) {
            File f = files[i];
            String fn = f.getName();
            if ((PREF_NAME + ".xml").equals(fn)) continue;
            String low = fn.toLowerCase(Locale.US);
            if (low.contains("mobileconfig") || low.contains("gk_") || low.contains("qe_")) continue;
            try {
                String prefBase = fn.endsWith(".xml") ? fn.substring(0, fn.length() - 4) : fn;
                app.getSharedPreferences(prefBase, Context.MODE_PRIVATE).edit().clear().commit();
            } catch (Throwable ignored) {}
            f.delete();
        }
    }

    private void wipeDirectoryKeepingFile(File dir, String keepFileName) {
        if (dir == null || !dir.exists()) return;
        File[] files = dir.listFiles();
        if (files != null) {
            for (int i = 0; i < files.length; i++) {
                File f = files[i];
                if (keepFileName != null && keepFileName.equals(f.getName())) continue;
                if (f.isDirectory()) wipeDirectoryKeepingFile(f, null);
                f.delete();
            }
        }
    }

    private void fillTextNatively(Activity activity, EditText et, String value) {
        et.requestFocus();
        et.setText(value);
        et.setSelection(value.length());
        hideKeyboard(activity, et);
    }

    private boolean fireImeAction(EditText et) {
        try {
            et.onEditorAction(EditorInfo.IME_ACTION_NEXT);
            et.onEditorAction(EditorInfo.IME_ACTION_DONE);
            et.onEditorAction(EditorInfo.IME_ACTION_GO);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private void hideKeyboard(Activity activity, View focusView) {
        try {
            InputMethodManager imm = (InputMethodManager) app.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                View v = focusView != null ? focusView : (activity != null ? activity.getCurrentFocus() : null);
                if (v != null && v.getWindowToken() != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
            }
        } catch (Throwable ignored) {}
    }

    private boolean fillOtpFieldsNatively(Activity activity, List<View> views, String otp) {
        List<EditText> boxes = findAllVisibleEditTexts(views);
        if (boxes.size() >= 6) {
            for (int i = 0; i < 6; i++) {
                EditText b = boxes.get(i);
                b.requestFocus();
                b.setText(String.valueOf(otp.charAt(i)));
                b.setSelection(1);
            }
            hideKeyboard(activity, boxes.get(5));
            fireImeAction(boxes.get(5));
            return true;
        } else if (boxes.size() == 1) {
            fillTextNatively(activity, boxes.get(0), otp);
            fireImeAction(boxes.get(0));
            return true;
        }
        return false;
    }

    // ==================== LICENSE GATE & 5-TAP MASTER UNLOCK ====================
    private LinearLayout buildLicenseAndCloudLockScreen(final Activity activity) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(Color.parseColor("#04060D"));
        box.setClickable(true);
        int p = dp(activity, 26);
        box.setPadding(p, p, p, p);

        TextView badge = new TextView(activity);
        badge.setText(deviceBlocked ? "\uD83D\uDD12 ASAD ADMIN V1 LOCKED" : "\uD83D\uDD11 ASAD ADMIN V1 KEY REQUIRED");
        badge.setTextColor(Color.parseColor(ACCENT_HEX));
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        badge.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                long now = System.currentTimeMillis();
                if (now - lastSecretTapTs > 2500L) secretTapCount = 0;
                lastSecretTapTs = now;
                secretTapCount++;
                if (secretTapCount >= 5) {
                    secretTapCount = 0;
                    promptMasterUnlock(activity);
                }
            }
        });
        box.addView(badge);

        TextView sub = new TextView(activity);
        sub.setText((deviceBlocked ? blockMessage : "Enter your Asad Admin V1 Key (e.g. Asad-XXXX) to activate.") + "\nHWID: " + getDeviceHwid());
        sub.setTextColor(Color.parseColor("#9FB0CC"));
        sub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(activity, 10), 0, dp(activity, 14));
        box.addView(sub);

        final EditText keyEt = new EditText(activity);
        keyEt.setHint("Enter Asad Admin V1 Key (Asad-XXXX)");
        keyEt.setTextColor(Color.WHITE);
        keyEt.setHintTextColor(Color.GRAY);
        keyEt.setSingleLine(true);
        int ip = dp(activity, 12);
        keyEt.setPadding(ip, ip, ip, ip);
        GradientDrawable kbg = new GradientDrawable();
        kbg.setColor(Color.parseColor("#0F172A"));
        kbg.setCornerRadius(dp(activity, 12));
        kbg.setStroke(dp(activity, 1), Color.parseColor(ACCENT_HEX));
        keyEt.setBackground(kbg);
        box.addView(keyEt);

        TextView actBtn = createChip(activity, "Activate with Asad Admin V1", "#00838F", ACCENT_HEX);
        actBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        actBtn.setPadding(dp(activity, 20), dp(activity, 11), dp(activity, 20), dp(activity, 11));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp(activity, 14);
        actBtn.setLayoutParams(blp);
        actBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String k = getTextTrim(keyEt);
                if (MASTER_UNLOCK_PASS.equals(k) || "Asad-MASTER".equalsIgnoreCase(k)) {
                    localMasterUnlocked = true;
                    deviceBlocked = false;
                    savePrefs();
                    ensureCleanHud(activity);
                    return;
                }
                if (k.length() >= 3) {
                    asadAdminKey = k;
                    apiMailProvider = "asad_key";
                    apiAutoMail = true;
                    deviceBlocked = false;
                    savePrefs();
                    syncRemoteConfigAndAsadAdminAsync();
                    ensureCleanHud(activity);
                }
            }
        });
        box.addView(actBtn);
        return box;
    }

    private void promptMasterUnlock(final Activity activity) {
        final EditText et = new EditText(activity);
        et.setHint("Owner Master Password");
        new AlertDialog.Builder(activity)
                .setTitle("Asad Admin 5-Tap Master Unlock")
                .setView(et)
                .setPositiveButton("Unlock", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int w) {
                        if (MASTER_UNLOCK_PASS.equals(getTextTrim(et))) {
                            localMasterUnlocked = true;
                            deviceBlocked = false;
                            savePrefs();
                            ensureCleanHud(activity);
                            Toast.makeText(app, "Owner Master Mode Activated!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(app, "Wrong Password", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addGap(Context ctx, View v) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(ctx, 3.5f);
        v.setLayoutParams(lp);
    }

    private void refreshHudLabels() {
        if (autoPillRef != null) {
            autoPillRef.setText(ultraAuto ? "\u26A1 Auto" : "Paused");
            applyChipStyle(autoPillRef, ultraAuto ? "#1B5E20" : "#3C4043", ultraAuto ? "#00E676" : "#9AA0A6");
        }
        if (notifPillRef != null) {
            notifPillRef.setText(autoBlockNotifications ? "\uD83D\uDD15 Notif" : "\uD83D\uDD14");
            applyChipStyle(notifPillRef, autoBlockNotifications ? "#E65100" : "#263238", "#FFD180");
        }
        if (keyPillRef != null) {
            boolean hasK = asadAdminKey != null && asadAdminKey.trim().length() >= 3;
            keyPillRef.setText(hasK ? "\uD83D\uDD11 Key\u2713" : "\uD83D\uDD11 Key");
            applyChipStyle(keyPillRef, hasK ? "#4A148C" : "#263238", "#FFD54F");
        }
        if (apiPillRef != null) {
            apiPillRef.setText(getProviderBadgeText());
            applyChipStyle(apiPillRef, apiAutoMail ? "#4A148C" : "#2D333B", "#EA80FC");
        }
        if (savedPillRef != null) {
            savedPillRef.setText("\uD83D\uDCBE Saved:" + completedCount);
        }
        if (mailLineTvRef != null) {
            String curM = secondEmail.length() > 0 ? ("2nd: " + secondEmail)
                    : (primaryEmail.length() > 0 ? ("1st: " + primaryEmail) : "Mail: Auto Ready");
            String otpPart = freshFetchedOtp.length() == 6 ? (" | OTP:" + freshFetchedOtp) : "";
            mailLineTvRef.setText(curM + " | PW:" + activePass + otpPart);
        }
        if (seqLineTvRef != null) {
            if (asadAdminKey != null && asadAdminKey.trim().length() >= 3) {
                seqLineTvRef.setText("Ruby #" + rubyCurSeq + "/" + rubyAssignedCnt + " • Baba #" + babaCurSeq + "/" + babaAssignedCnt);
            } else {
                seqLineTvRef.setText("Tap \uD83D\uDD11 Key to bind Asad Admin V1 Plan");
            }
        }
    }

    private String httpReq(String method, String urlStr, String jsonBody) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestMethod(method);
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);
            conn.setRequestProperty("User-Agent", "okhttp/4.12.0");
            if (jsonBody != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                OutputStream os = conn.getOutputStream();
                os.write(jsonBody.getBytes("UTF-8"));
                os.close();
            }
            int code = conn.getResponseCode();
            BufferedReader br = new BufferedReader(new InputStreamReader(code >= 200 && code < 400 ? conn.getInputStream() : conn.getErrorStream()));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) sb.append(line);
            br.close();
            return sb.toString();
        } catch (Throwable t) { return ""; } finally { if (conn != null) conn.disconnect(); }
    }

    private void savePrefs() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(80, localSavedLog.size()); i++) {
            sb.append(localSavedLog.get(i)).append("\n");
        }
        app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE).edit()
                .putString("fb_base_url", fbBaseUrl)
                .putBoolean("ultra_auto", ultraAuto)
                .putBoolean("api_auto_mail", apiAutoMail)
                .putString("api_mail_prov", apiMailProvider)
                .putBoolean("auto_block_notif", autoBlockNotifications)
                .putBoolean("direct_jump_ac", directJumpAcOnLogin)
                .putBoolean("compact_lift", compactLiftOn)
                .putBoolean("hud_min", hudMinimized)
                .putBoolean("mail_drawer_open", mailDrawerOpen)
                .putInt("hud_x", hudPosX)
                .putInt("hud_y", hudPosY)
                .putString("asad_admin_key", asadAdminKey)
                .putInt("ruby_assigned_cnt", rubyAssignedCnt)
                .putInt("baba_assigned_cnt", babaAssignedCnt)
                .putInt("ruby_cur_seq", rubyCurSeq)
                .putInt("baba_cur_seq", babaCurSeq)
                .putString("asad_prefix", asadPrefix)
                .putInt("asad_start_no", asadStartNo)
                .putBoolean("rand_pass_mode", randomPassMode)
                .putString("custom_pass", customPass)
                .putInt("step_delay_ms", stepDelayMs)
                .putInt("completed_count", completedCount)
                .putBoolean("master_unlocked", localMasterUnlocked)
                .putBoolean("require_key_gate", requireKeyGate)
                .putString("primary_email", primaryEmail)
                .putString("second_email", secondEmail)
                .putBoolean("second_added", secondEmailAdded)
                .putString("local_saved_blob", sb.toString())
                .apply();
    }

    private List<View> getAllWindowRoots(Activity fallbackActivity) {
        List<View> roots = new ArrayList<View>();
        try {
            Class<?> wmgClass = Class.forName("android.view.WindowManagerGlobal");
            Object wmg = wmgClass.getMethod("getInstance").invoke(null);
            Field mViewsField = wmgClass.getDeclaredField("mViews");
            mViewsField.setAccessible(true);
            Object raw = mViewsField.get(wmg);
            if (raw instanceof List) for (Object item : (List<?>) raw) if (item instanceof View) roots.add((View) item);
        } catch (Throwable ignored) {}
        if (roots.isEmpty() && fallbackActivity != null && fallbackActivity.getWindow() != null) roots.add(fallbackActivity.getWindow().getDecorView());
        return roots;
    }

    private List<EditText> findAllVisibleEditTexts(List<View> views) {
        List<EditText> list = new ArrayList<EditText>();
        for (int i = 0; i < views.size(); i++) if (views.get(i) instanceof EditText && views.get(i).isShown()) list.add((EditText) views.get(i));
        return list;
    }

    private EditText findEditText(List<View> views, boolean passwordOnly) {
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (v instanceof EditText && v.isShown()) {
                EditText et = (EditText) v;
                int it = et.getInputType();
                boolean isPass = (it & InputType.TYPE_TEXT_VARIATION_PASSWORD) != 0
                        || (it & InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD) != 0
                        || (it & InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) != 0
                        || (et.getHint() != null && et.getHint().toString().toLowerCase(Locale.US).contains("password"));
                if (!passwordOnly || isPass) return et;
            }
        }
        return null;
    }

    private String getTextTrim(EditText et) { return (et != null && et.getText() != null) ? et.getText().toString().trim() : ""; }

    private String dumpAllScreenText(List<View> roots, List<View> views) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < views.size(); i++) {
            View v = views.get(i);
            if (!v.isShown()) continue;
            if (v instanceof TextView) { CharSequence cs = ((TextView) v).getText(); if (cs != null && cs.length() > 0) sb.append(cs).append(' '); }
            CharSequence cd = v.getContentDescription();
            if (cd != null && cd.length() > 0) sb.append(cd).append(' ');
        }
        for (int i = 0; i < roots.size(); i++) {
            View rv = roots.get(i);
            if (rv == null || !rv.isAttachedToWindow() || rv.getWidth() <= 0) continue;
            try {
                AccessibilityNodeInfo node = rv.createAccessibilityNodeInfo();
                if (node != null) appendAccText(node, sb, 0);
            } catch (Throwable ignored) {}
        }
        return sb.toString();
    }

    private void appendAccText(AccessibilityNodeInfo node, StringBuilder sb, int depth) {
        if (node == null || depth > 28) return;
        if (node.getText() != null && node.getText().length() > 0) sb.append(node.getText()).append(' ');
        if (node.getContentDescription() != null && node.getContentDescription().length() > 0) sb.append(node.getContentDescription()).append(' ');
        for (int i = 0; i < node.getChildCount(); i++) appendAccText(node.getChild(i), sb, depth + 1);
    }

    private boolean performClickUpward(View v) {
        View cur = v;
        while (cur != null) {
            if (cur.isClickable()) return cur.performClick();
            if (!(cur.getParent() instanceof View)) break;
            cur = (View) cur.getParent();
        }
        return v.performClick();
    }

    private String extractFirst(String text, Pattern pattern) {
        if (text == null || text.length() == 0) return "";
        Matcher m = pattern.matcher(text);
        return m.find() ? m.group() : "";
    }

    private List<String> extractAllEmailsFromText(String text) {
        List<String> out = new ArrayList<String>();
        if (text == null) return out;
        Matcher m = EMAIL_REGEX.matcher(text);
        while (m.find()) {
            String em = m.group();
            if (em.toLowerCase(Locale.US).contains("notification@")) continue;
            boolean ex = false;
            for (int i = 0; i < out.size(); i++) if (out.get(i).equalsIgnoreCase(em)) { ex = true; break; }
            if (!ex) out.add(em);
        }
        return out;
    }

    private String extractJsonStr(String json, String key) {
        if (json == null) return "";
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "";
    }

    private long extractJsonLong(String json, String key, long defVal) {
        try {
            Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(\\d+)").matcher(json);
            return m.find() ? Long.parseLong(m.group(1)) : defVal;
        } catch (Throwable t) { return defVal; }
    }

    private String escJson(String s) { return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\""); }

    private void collectViews(View v, List<View> out) {
        if (v == null) return;
        Object tag = v.getTag();
        if (HUD_TAG.equals(tag) || LOCK_TAG.equals(tag)) return;
        out.add(v);
        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) collectViews(vg.getChildAt(i), out);
        }
    }

    private int getStatusBarHeight(Context ctx) {
        int resId = ctx.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return resId > 0 ? ctx.getResources().getDimensionPixelSize(resId) : dp(ctx, 28);
    }

    private TextView createChip(Context ctx, String text, String bgHex, String strokeHex) {
        TextView tv = new TextView(ctx);
        tv.setText(text);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.8f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setPadding(dp(ctx, 6.5f), dp(ctx, 3.5f), dp(ctx, 6.5f), dp(ctx, 3.5f));
        applyChipStyle(tv, bgHex, strokeHex);
        return tv;
    }

    private void applyChipStyle(TextView tv, String bgHex, String strokeHex) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(bgHex));
        gd.setCornerRadius(dp(tv.getContext(), 11));
        gd.setStroke(dp(tv.getContext(), 1), Color.parseColor(strokeHex));
        tv.setBackground(gd);
    }

    private static Activity findTopActivityReflect() {
        try {
            Class<?> atClass = Class.forName("android.app.ActivityThread");
            Object at = atClass.getMethod("currentActivityThread").invoke(null);
            Field actField = atClass.getDeclaredField("mActivities");
            actField.setAccessible(true);
            Object mapObj = actField.get(at);
            if (mapObj instanceof Map) {
                for (Object rec : ((Map<?, ?>) mapObj).values()) {
                    Class<?> recCls = rec.getClass();
                    Field pausedF = recCls.getDeclaredField("paused");
                    pausedF.setAccessible(true);
                    if (!pausedF.getBoolean(rec)) {
                        Field actF = recCls.getDeclaredField("activity");
                        actF.setAccessible(true);
                        return (Activity) actF.get(rec);
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private int dp(Context ctx, float value) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics());
    }

    @Override public void onActivityCreated(Activity a, Bundle b) { currentActivity = a; }
    @Override public void onActivityStarted(Activity a) { currentActivity = a; ensureCleanHud(a); }
    @Override public void onActivityResumed(Activity a) { currentActivity = a; ensureCleanHud(a); }
    @Override public void onActivityPaused(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) { if (currentActivity == a) currentActivity = null; }
}
