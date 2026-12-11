package com.techcharge.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.IBinder;
import android.provider.Settings;

public class ChargeService extends Service {
    private final BroadcastReceiver plug = new BroadcastReceiver() {
        @Override
        public void onReceive(Context c, Intent i) {
            NotificationManager n = c.getSystemService(NotificationManager.class);
            if (Intent.ACTION_POWER_DISCONNECTED.equals(i.getAction())) {
                n.cancel(2);
                return;
            }
            Intent show = new Intent(c, ChargeActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            if (Settings.canDrawOverlays(c)) {
                c.startActivity(show);
                return;
            }
            // Tanpa izin overlay: pakai notifikasi layar penuh.
            PendingIntent open = PendingIntent.getActivity(c, 0, show,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            n.createNotificationChannel(new NotificationChannel(
                    "plug", "Charger dicolokkan", NotificationManager.IMPORTANCE_HIGH));
            n.notify(2, new Notification.Builder(c, "plug")
                    .setSmallIcon(R.drawable.ic_app)
                    .setContentTitle("Sedang dicas")
                    .setContentText("Ketuk untuk melihat animasi")
                    .setCategory(Notification.CATEGORY_ALARM)
                    .setContentIntent(open)
                    .setFullScreenIntent(open, true)
                    .setAutoCancel(true)
                    .build());
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("tc", "Animasi cas", NotificationManager.IMPORTANCE_MIN));
        startForeground(1, new Notification.Builder(this, "tc")
                .setSmallIcon(R.drawable.ic_app)
                .setContentTitle("TechCharge aktif")
                .setContentText("Menunggu charger dicolokkan")
                .build());
        IntentFilter filter = new IntentFilter(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        registerReceiver(plug, filter);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) { return START_STICKY; }

    @Override
    public IBinder onBind(Intent i) { return null; }

    @Override
    public void onDestroy() {
        unregisterReceiver(plug);
        super.onDestroy();
    }
          }
