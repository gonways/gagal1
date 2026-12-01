package com.catatan.keuangan;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    static volatile MainActivity cur;
    private WebView wv;

    private static final String SYNC = "window.ntAccess&&ntAccess();window.nativeFlush&&nativeFlush();";

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        wv = new WebView(this);
        setContentView(wv);
        WebSettings s = wv.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        wv.addJavascriptInterface(new Bridge(), "Android");
        wv.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView v, String u) {
                js(SYNC);
            }
        });
        wv.loadUrl("file:///android_asset/index.html");
    }

    private void js(String code) {
        if (wv != null) wv.evaluateJavascript(code, null);
    }

    @Override
    protected void onResume() {
        super.onResume();
        cur = this;
        js(SYNC);
    }

    @Override
    protected void onDestroy() {
        if (cur == this) cur = null;
        if (wv != null) {
            wv.destroy();
            wv = null;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        moveTaskToBack(true);
    }

    /** Dipanggil NotifService saat ada notifikasi baru. */
    static void poke() {
        final MainActivity a = cur;
        if (a == null) return;
        a.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                a.js("window.nativeFlush&&nativeFlush();");
            }
        });
    }

    public class Bridge {
        @JavascriptInterface
        public String drain() {
            return Store.drain(MainActivity.this);
        }

        @JavascriptInterface
        public boolean hasAccess() {
            String f = Settings.Secure.getString(getContentResolver(), "enabled_notification_listeners");
            return f != null && f.contains(getPackageName());
        }

        @JavascriptInterface
        public void openAccess() {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    startActivity(new Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"));
                }
            });
        }
    }
}
