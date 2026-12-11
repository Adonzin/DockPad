package com.adonzin.dockpad;

import android.app.Notification;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.IBinder;

import com.adonzin.dockpad.adb.Starter;

/** Starts DockPad in the background after a restart (built-in mode). */
public class StarterService extends Service {
    private static final int ID = 3;

    static void start(Context c) {
        c.startForegroundService(new Intent(c, StarterService.class));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Notifications.foreground(this, ID, Notifications.builder(this, "Starting DockPad",
                "Connecting to Wireless debugging…").setOngoing(true).build());
        new Thread(this::run, "DockPad-autostart").start();
        return START_NOT_STICKY;
    }

    private boolean wifiConnected() {
        ConnectivityManager cm = getSystemService(ConnectivityManager.class);
        for (Network n : cm.getAllNetworks()) {
            NetworkCapabilities nc = cm.getNetworkCapabilities(n);
            if (nc != null && nc.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return true;
        }
        return false;
    }

    private void run() {
        Prefs prefs = new Prefs(this);
        for (int i = 0; i < 60 && !wifiConnected(); i++) sleep(1000); // wait for Wi-Fi
        Starter.Result r = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            r = Starter.start(this, prefs.turnOffWirelessDebugging());
            if (r.ok || r.needsPairing) break;
            sleep(3000);
        }
        if (r != null && r.ok) {
            try {
                prefs.applyTo(Starter.bridge(this), true);
            } catch (Exception ignored) {
            }
            stopForeground(STOP_FOREGROUND_REMOVE);
        } else {
            String msg = r == null ? "Unknown problem." : r.message;
            String title = "DockPad didn't start";
            boolean noWifi = !wifiConnected() || (r != null && r.problem == Starter.Problem.NO_WIFI);
            if (noWifi) {
                // one tap: Android's Wi-Fi panel; DockPad starts by itself once Wi-Fi connects
                title = Starter.wifiSwitchedOn(this) ? "Join Wi-Fi for a moment to start DockPad"
                        : "Turn on Wi-Fi for a moment to start DockPad";
                msg = "DockPad starts through Wireless debugging, which needs Wi-Fi for a few seconds"
                        + (Starter.ethernetConnected(this) ? " (Ethernet stays in use)" : "")
                        + ". Any network works, even a phone hotspot without internet. It starts by itself as soon as "
                        + "Wi-Fi connects.";
                if (!Starter.wifiConnected(this)) Watchdog.whenWifiConnects(this);
            } else {
                msg += " Tap to open DockPad's connection screen.";
            }
            stopForeground(STOP_FOREGROUND_DETACH);
            android.app.PendingIntent fix = android.app.PendingIntent.getActivity(this, 3, MainActivity.connectIntent(this),
                    android.app.PendingIntent.FLAG_IMMUTABLE | android.app.PendingIntent.FLAG_UPDATE_CURRENT);
            Notification.Builder nb = Notifications.builder(this, title, msg)
                    .setContentIntent(fix).setAutoCancel(true);
            if (noWifi) {
                android.app.PendingIntent wifi = android.app.PendingIntent.getActivity(this, 5,
                        new android.content.Intent(android.provider.Settings.Panel.ACTION_WIFI)
                                .addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK),
                        android.app.PendingIntent.FLAG_IMMUTABLE | android.app.PendingIntent.FLAG_UPDATE_CURRENT);
                nb.setContentIntent(wifi);
                nb.addAction(new Notification.Action.Builder(
                        android.graphics.drawable.Icon.createWithResource(this, R.drawable.ic_notification),
                        Starter.wifiSwitchedOn(this) ? "Choose Wi-Fi" : "Turn on Wi-Fi", wifi).build());
            }
            if (r != null && (r.problem == Starter.Problem.WIRELESS_DEBUGGING_OFF
                    || r.problem == Starter.Problem.NETWORK_NOT_ALLOWED)) {
                nb.addAction(PairingService.openWirelessDebuggingAction(this));
            }
            Notifications.show(this, ID, nb.build());
        }
        stopSelf();
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
