package com.rubymanager.admin;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class MainActivity extends Activity {
    private WebView wv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(Color.parseColor("#04050A"));
            getWindow().setNavigationBarColor(Color.parseColor("#04050A"));
        }
        wv = new WebView(this);
        wv.setBackgroundColor(Color.parseColor("#04050A"));
        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowUniversalAccessFromFileURLs(true);
        wv.addJavascriptInterface(new Bridge(), "NativeBridge");
        wv.setWebChromeClient(new WebChromeClient());
        setContentView(wv);
        wv.loadUrl("file:///android_asset/admin.html");
    }

    public class Bridge {
        @JavascriptInterface
        public String httpReq(String method, String urlStr, String body) {
            HttpURLConnection c = null;
            try {
                c = (HttpURLConnection) new URL(urlStr).openConnection();
                c.setRequestMethod(method);
                c.setConnectTimeout(7000);
                c.setReadTimeout(7000);
                c.setRequestProperty("User-Agent", "okhttp/4.12.0");
                if (body != null && body.length() > 0) {
                    c.setDoOutput(true);
                    c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                    OutputStream os = c.getOutputStream();
                    os.write(body.getBytes("UTF-8"));
                    os.close();
                }
                int st = c.getResponseCode();
                BufferedReader br = new BufferedReader(new InputStreamReader(
                        st >= 200 && st < 400 ? c.getInputStream() : c.getErrorStream()));
                StringBuilder sb = new StringBuilder();
                String ln;
                while ((ln = br.readLine()) != null) sb.append(ln);
                br.close();
                return sb.toString();
            } catch (Throwable t) {
                return "{\"error\":\"" + (t.getMessage() != null ? t.getMessage().replace("\"", "'") : "err") + "\"}";
            } finally {
                if (c != null) c.disconnect();
            }
        }

        @JavascriptInterface
        public void copyText(String txt) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("ruby_manager", txt));
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MainActivity.this, "Copied!", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (wv != null && wv.canGoBack()) wv.goBack();
        else super.onBackPressed();
    }
}
