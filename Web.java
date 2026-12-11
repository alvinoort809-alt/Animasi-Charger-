package com.techcharge.app;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.BatteryManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;

/** Membuat WebView berisi animasi, dipakai oleh layar utama, layar cas, dan screensaver. */
class Web {
    @SuppressLint("SetJavaScriptEnabled")
    static WebView create(Context c, Object bridge, boolean player) {
        WebView w = new WebView(c);
        w.setBackgroundColor(Color.BLACK);
        w.getSettings().setJavaScriptEnabled(true);
        w.addJavascriptInterface(bridge, "Android");
        w.loadUrl("file:///android_asset/index.html" + (player ? "#play" : ""));
        return w;
    }

    static int selected(Context c) {
        return c.getSharedPreferences("tc", 0).getInt("anim", 0);
    }

    public static class Bridge {
        final Context c;
        Bridge(Context c) { this.c = c; }

        @JavascriptInterface
        public int selected() { return Web.selected(c); }

        @JavascriptInterface
        public String battery() {
            Intent i = c.getApplicationContext()
                    .registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (i == null) return "{}";
            int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100
                    / Math.max(1, i.getIntExtra(BatteryManager.EXTRA_SCALE, 100));
            boolean plugged = i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0;
            float temp = i.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f;
            float volt = i.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0) / 1000f;
            return "{\"level\":" + level + ",\"charging\":" + plugged
                    + ",\"temp\":" + temp + ",\"volt\":" + volt + "}";
        }
    }
                               }
