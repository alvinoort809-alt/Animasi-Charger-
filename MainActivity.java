package com.techcharge.app;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = Web.create(this, new MainBridge(), false);
        setContentView(web);
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        if (getSharedPreferences("tc", 0).getBoolean("on", false)) {
            startForegroundService(new Intent(this, ChargeService.class));
        }
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript("back()", result -> {
            if (!"true".equals(result)) finish();
        });
    }

    private void toast(String text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    public class MainBridge extends Web.Bridge {
        MainBridge() { super(MainActivity.this); }

        @JavascriptInterface
        public void select(int id) {
            getSharedPreferences("tc", 0).edit().putInt("anim", id).apply();
        }

        @JavascriptInterface
        public void enable() {
            runOnUiThread(() -> {
                getSharedPreferences("tc", 0).edit().putBoolean("on", true).apply();
                startForegroundService(new Intent(MainActivity.this, ChargeService.class));
                NotificationManager n = getSystemService(NotificationManager.class);
                Uri me = Uri.parse("package:" + getPackageName());
                if (!n.areNotificationsEnabled()) {
                    toast("Nyalakan notifikasi TechCharge, lalu tekan Aktifkan lagi");
                    startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
                } else if (Build.VERSION.SDK_INT >= 34 && !n.canUseFullScreenIntent()) {
                    toast("Izinkan notifikasi layar penuh, lalu kembali");
                    startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, me));
                } else {
                    toast("Aktif. Kunci layar, lalu colokkan charger.");
                }
            });
        }

        @JavascriptInterface
        public void disable() {
            getSharedPreferences("tc", 0).edit().putBoolean("on", false).apply();
            stopService(new Intent(MainActivity.this, ChargeService.class));
        }

        @JavascriptInterface
        public void screensaver() {
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));
                } catch (Exception e) {
                    toast("HP ini tidak punya menu screensaver");
                }
            });
        }
    }
            }
