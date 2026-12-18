package com.adonzin.dockpad;

import android.bluetooth.BluetoothClass;
import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.adonzin.dockpad.adb.Starter;

/**
 * Turns DockPad on when a Bluetooth controller connects and DockPad is off (for example after a
 * restart that happened without Wi-Fi). Only when DockPad is set up and wasn't turned off on purpose.
 */
public class ControllerConnectReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        if (!BluetoothDevice.ACTION_ACL_CONNECTED.equals(intent.getAction())) return;
        Prefs prefs = new Prefs(c);
        if (!prefs.paired() || !prefs.bridgeWanted() || !prefs.startWhenControllerConnects()) return;
        try {
            BluetoothDevice d = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
            BluetoothClass k = d == null ? null : d.getBluetoothClass();
            // controllers are "peripherals" (keyboards and mice are too; harmless)
            if (k != null && k.getMajorDeviceClass() != BluetoothClass.Device.Major.PERIPHERAL) return;
        } catch (SecurityException ignored) {
            // no Bluetooth permission: can't tell the kind of device, start anyway
        }
        PendingResult pr = goAsync();
        new Thread(() -> {
            try {
                if (Starter.mayStartInBackground(c) && Starter.patientVersion(c) != BuildConfig.VERSION_CODE) {
                    StarterService.start(c);
                }
            } catch (Exception ignored) {
            } finally {
                pr.finish();
            }
        }, "DockPad-controller-start").start();
    }
}
