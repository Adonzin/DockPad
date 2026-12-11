package com.adonzin.dockpad;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityWindowInfo;
import android.widget.Toast;

import com.adonzin.dockpad.adb.AdbManager;
import com.adonzin.dockpad.adb.Starter;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import io.github.muntashirakon.adb.android.AdbMdns;

/**
 * Automatic setup (optional): with the person's permission, goes through Android's Settings for
 * them: Developer options, Wireless debugging, allowing the network, pairing (reading the code off
 * the screen), then starts DockPad. It does nothing unless setup was started from DockPad, never
 * leaves Settings and the network prompt, and switches itself off when done or stopped.
 *
 * Screens are found by their own words, read from Settings' and SystemUI's own resources, so it
 * works in the handheld's language; English is the fallback. Any step that can't be done hands
 * over to the guided setup at that step.
 */
public class AutoSetupService extends AccessibilityService {
    private static final String TAG = "DockPad";
    static final String PREF_RUNNING = "autoSetupUntil";
    private static final String SETTINGS = "com.android.settings", SYSTEMUI = "com.android.systemui";
    private static final Pattern CODE = Pattern.compile("^\\s*(\\d{6})\\s*$");

    enum Step { DEVELOPER_OPTIONS, WIRELESS_DEBUGGING, PAIR_SCREEN, CODE, PAIRING, STARTING, DONE }

    private static AutoSetupService live;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private Step step;
    private long stepUntil;
    private int buildTaps;
    private long lastAction;
    private boolean waitingForPin;
    private AdbMdns mdns;
    private volatile int pairPort = -1;
    private volatile InetAddress pairHost;
    private volatile boolean pairing;
    private String lastCode;

    // words on the screens, in the handheld's language when found
    private List<String> wBuildNumber, wWirelessDebugging, wUseWireless, wPairCode, wAllow, wAlwaysAllow;

    /** Is the service switched on in Accessibility settings? */
    static boolean isEnabled(Context c) {
        String on = Settings.Secure.getString(c.getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return on != null && on.contains(c.getPackageName() + "/" + AutoSetupService.class.getName());
    }

    /** Starts automatic setup now (the service is on). */
    static boolean begin(Context c) {
        c.getSharedPreferences("dockpad", MODE_PRIVATE).edit()
                .putLong(PREF_RUNNING, System.currentTimeMillis() + 4 * 60_000).apply();
        AutoSetupService s = live;
        if (s == null) return false; // starts when the service connects
        s.ui.post(s::start);
        return true;
    }

    private boolean wanted() {
        return getSharedPreferences("dockpad", MODE_PRIVATE).getLong(PREF_RUNNING, 0) > System.currentTimeMillis();
    }

    @Override
    protected void onServiceConnected() {
        live = this;
        loadWords();
        if (wanted()) ui.postDelayed(this::start, 500);
    }

    @Override
    public void onDestroy() {
        if (live == this) live = null;
        stopMdns();
        ui.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    @Override
    public void onInterrupt() {
    }

    // ------------------------------------------------------------------ the steps

    private void start() {
        if (step != null) return;
        say("DockPad is setting itself up. Don't touch the screen for a moment.");
        go(Starter.developerOptionsOn(this) ? Step.WIRELESS_DEBUGGING : Step.DEVELOPER_OPTIONS);
        ui.post(tick);
    }

    private void go(Step s) {
        step = s;
        stepUntil = System.currentTimeMillis() + (s == Step.PAIRING || s == Step.STARTING ? 40_000 : 20_000);
        lastAction = 0;
        Log.i(TAG, "auto setup: " + s);
        switch (s) {
            case DEVELOPER_OPTIONS:
                buildTaps = 0;
                open(new Intent(Settings.ACTION_DEVICE_INFO_SETTINGS));
                break;
            case WIRELESS_DEBUGGING:
                if (!Starter.wifiConnected(this)) {
                    stop(false, "DockPad needs Wi-Fi to set up. Connect to Wi-Fi, then try again.");
                    return;
                }
                say("Turning on Wireless debugging…");
                open(PairingService.wirelessDebuggingIntent(this));
                startMdns();
                break;
            case PAIR_SCREEN:
                say("Opening pairing…");
                break;
            case CODE:
                break;
            case PAIRING:
                say("Pairing…");
                break;
            case STARTING:
                say("Paired. Starting DockPad…");
                new Thread(() -> {
                    Prefs prefs = new Prefs(this);
                    prefs.paired(true);
                    prefs.bridgeWanted(true);
                    Starter.Result r = Starter.start(this, prefs.turnOffWirelessDebugging());
                    if (r.ok) {
                        try {
                            prefs.applyTo(Starter.bridge(this), true);
                        } catch (Exception ignored) {
                        }
                    }
                    ui.post(() -> {
                        if (r.ok) stop(true, null);
                        else stop(false, r.message);
                    });
                }, "DockPad-auto-start").start();
                break;
            default:
                break;
        }
    }

    /** Re-checks the screen a few times a second: events alone can be missed. */
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (step == null || step == Step.DONE) return;
            if (!wanted()) {
                stop(false, null);
                return;
            }
            act();
            if (step != null && step != Step.DONE && System.currentTimeMillis() > stepUntil && !waitingForPin) {
                stop(false, null);
                return;
            }
            ui.postDelayed(this, 350);
        }
    };

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (step == null || step == Step.DONE) return;
        if (e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            CharSequence cls = e.getClassName();
            boolean pin = cls != null && (cls.toString().contains("ConfirmLock") || cls.toString().contains("ConfirmDeviceCredential")
                    || cls.toString().contains("ConfirmCredential"));
            if (pin && !waitingForPin) say("Enter your PIN, pattern or password. Setup carries on after.");
            if (pin) {
                waitingForPin = true;
                stepUntil = System.currentTimeMillis() + 90_000;
            } else if (waitingForPin) {
                waitingForPin = false;
                stepUntil = System.currentTimeMillis() + 20_000;
            }
        }
    }

    private void act() {
        long now = System.currentTimeMillis();
        if (now - lastAction < 250) return;
        switch (step) {
            case DEVELOPER_OPTIONS: {
                if (Starter.developerOptionsOn(this)) {
                    go(Step.WIRELESS_DEBUGGING);
                    return;
                }
                if (waitingForPin) return;
                AccessibilityNodeInfo n = find(SETTINGS, wBuildNumber);
                if (n == null) {
                    scroll(SETTINGS);
                    return;
                }
                if (buildTaps < 12) {
                    click(n);
                    buildTaps++;
                    lastAction = now - 150; // taps come quickly
                }
                break;
            }
            case WIRELESS_DEBUGGING: {
                // "Allow wireless debugging on this network?" (SystemUI)
                if (answerNetworkPrompt()) return;
                if (Starter.wirelessDebuggingOn(this)) {
                    go(Step.PAIR_SCREEN);
                    return;
                }
                // on the Wireless debugging page: its main switch
                AccessibilityNodeInfo main = find(SETTINGS, wUseWireless);
                if (main != null) {
                    AccessibilityNodeInfo sw = switchNear(main);
                    if (sw != null && !sw.isChecked()) click(sw);
                    else click(main);
                    lastAction = now + 700;
                    return;
                }
                // in Developer options: open the Wireless debugging page
                AccessibilityNodeInfo row = find(SETTINGS, wWirelessDebugging);
                if (row != null) {
                    if (find(SETTINGS, wPairCode) == null) click(row);
                    lastAction = now + 700;
                } else {
                    scroll(SETTINGS);
                }
                break;
            }
            case PAIR_SCREEN: {
                if (answerNetworkPrompt()) return;
                if (readCode() != null) {
                    go(Step.CODE);
                    return;
                }
                AccessibilityNodeInfo pair = find(SETTINGS, wPairCode);
                if (pair != null) {
                    click(pair);
                    lastAction = now + 800;
                    return;
                }
                AccessibilityNodeInfo row = find(SETTINGS, wWirelessDebugging);
                if (row != null) {
                    click(row); // still in Developer options
                    lastAction = now + 800;
                } else {
                    scroll(SETTINGS);
                }
                break;
            }
            case CODE: {
                String code = readCode();
                if (code == null) {
                    go(Step.PAIR_SCREEN); // the dialog closed
                    return;
                }
                if (pairPort > 0 && !pairing) {
                    lastCode = code;
                    go(Step.PAIRING);
                    pair(code);
                }
                break;
            }
            default:
                break;
        }
    }

    private void pair(String code) {
        pairing = true;
        int port = pairPort;
        String host = pairHost == null ? "127.0.0.1" : pairHost.getHostAddress();
        new Thread(() -> {
            boolean ok;
            try {
                ok = AdbManager.get(this).pair(host, port, code);
            } catch (Exception e) {
                Log.w(TAG, "auto setup pairing: " + e);
                ok = false;
            }
            boolean paired = ok;
            ui.post(() -> {
                pairing = false;
                if (step != Step.PAIRING) return;
                if (paired) {
                    stopMdns();
                    go(Step.STARTING);
                } else {
                    go(Step.PAIR_SCREEN); // try again with a fresh code
                }
            });
        }, "DockPad-auto-pair").start();
    }

    /** Ticks "Always allow on this network" and taps Allow. True if the prompt was there. */
    private boolean answerNetworkPrompt() {
        AccessibilityNodeInfo always = find(SYSTEMUI, wAlwaysAllow);
        AccessibilityNodeInfo allow = findExact(SYSTEMUI, wAllow);
        if (always == null && allow == null) return false;
        if (always != null && always.isCheckable() && !always.isChecked()) {
            click(always);
        } else if (always != null && !always.isCheckable()) {
            AccessibilityNodeInfo box = switchNear(always);
            if (box != null && !box.isChecked()) click(box);
        }
        if (allow != null) click(allow);
        lastAction = System.currentTimeMillis() + 600;
        return true;
    }

    private String readCode() {
        for (AccessibilityNodeInfo root : roots(SETTINGS)) {
            String c = findCode(root, 0);
            if (c != null) return c;
        }
        return null;
    }

    private String findCode(AccessibilityNodeInfo n, int depth) {
        if (n == null || depth > 30) return null;
        CharSequence t = n.getText();
        if (t != null) {
            java.util.regex.Matcher m = CODE.matcher(t);
            if (m.matches()) return m.group(1);
        }
        for (int i = 0; i < n.getChildCount(); i++) {
            String c = findCode(n.getChild(i), depth + 1);
            if (c != null) return c;
        }
        return null;
    }

    private void stop(boolean ok, String why) {
        Step at = step;
        step = Step.DONE;
        stopMdns();
        getSharedPreferences("dockpad", MODE_PRIVATE).edit().remove(PREF_RUNNING).apply();
        Intent back = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        if (ok) {
            say("DockPad is set up and on.");
            back.putExtra(MainActivity.EXTRA_AUTO_SETUP, "done");
        } else {
            back.putExtra(MainActivity.EXTRA_AUTO_SETUP, at == null ? "stopped" : at.name());
            if (why != null) back.putExtra(MainActivity.EXTRA_AUTO_SETUP_WHY, why);
        }
        try {
            startActivity(back);
        } catch (Exception ignored) {
        }
        step = null;
        // its job is done: switch the permission off again
        ui.postDelayed(this::disableSelf, 1500);
    }

    // ------------------------------------------------------------------ pairing port

    private void startMdns() {
        if (mdns != null) return;
        try {
            mdns = new AdbMdns(this, AdbMdns.SERVICE_TYPE_TLS_PAIRING, (h, p) -> {
                pairHost = h;
                pairPort = p;
            });
            mdns.start();
        } catch (Exception e) {
            mdns = null;
        }
    }

    private void stopMdns() {
        if (mdns != null) {
            try {
                mdns.stop();
            } catch (Exception ignored) {
            }
            mdns = null;
        }
    }

    // ------------------------------------------------------------------ the screen

    private List<AccessibilityNodeInfo> roots(String pkg) {
        List<AccessibilityNodeInfo> out = new ArrayList<>();
        try {
            for (AccessibilityWindowInfo w : getWindows()) {
                AccessibilityNodeInfo r = w.getRoot();
                if (r != null && r.getPackageName() != null && pkg.contentEquals(r.getPackageName())) out.add(r);
            }
        } catch (Exception ignored) {
        }
        AccessibilityNodeInfo active = getRootInActiveWindow();
        if (out.isEmpty() && active != null && active.getPackageName() != null
                && pkg.contentEquals(active.getPackageName())) out.add(active);
        return out;
    }

    /** A visible node whose text contains one of the words. */
    private AccessibilityNodeInfo find(String pkg, List<String> words) {
        for (AccessibilityNodeInfo root : roots(pkg)) {
            for (String w : words) {
                for (AccessibilityNodeInfo n : root.findAccessibilityNodeInfosByText(w)) {
                    if (n.isVisibleToUser()) return n;
                }
            }
        }
        return null;
    }

    /** A visible node whose whole text is one of the words (for short ones like "Allow"). */
    private AccessibilityNodeInfo findExact(String pkg, List<String> words) {
        for (AccessibilityNodeInfo root : roots(pkg)) {
            for (String w : words) {
                for (AccessibilityNodeInfo n : root.findAccessibilityNodeInfosByText(w)) {
                    CharSequence t = n.getText();
                    if (n.isVisibleToUser() && t != null && t.toString().trim().equalsIgnoreCase(w)) return n;
                }
            }
        }
        return null;
    }

    /** The switch or checkbox in the same row as a label. */
    private AccessibilityNodeInfo switchNear(AccessibilityNodeInfo label) {
        AccessibilityNodeInfo p = label;
        for (int up = 0; up < 4 && p != null; up++) {
            AccessibilityNodeInfo s = checkable(p, 0);
            if (s != null) return s;
            p = p.getParent();
        }
        return null;
    }

    private AccessibilityNodeInfo checkable(AccessibilityNodeInfo n, int depth) {
        if (n == null || depth > 4) return null;
        if (n.isCheckable()) return n;
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo c = checkable(n.getChild(i), depth + 1);
            if (c != null) return c;
        }
        return null;
    }

    private void click(AccessibilityNodeInfo n) {
        AccessibilityNodeInfo p = n;
        while (p != null && !p.isClickable()) p = p.getParent();
        (p != null ? p : n).performAction(AccessibilityNodeInfo.ACTION_CLICK);
        if (lastAction < System.currentTimeMillis()) lastAction = System.currentTimeMillis();
    }

    private void scroll(String pkg) {
        for (AccessibilityNodeInfo root : roots(pkg)) {
            AccessibilityNodeInfo s = scrollable(root, 0);
            if (s != null) {
                s.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD);
                lastAction = System.currentTimeMillis() + 300;
                return;
            }
        }
    }

    private AccessibilityNodeInfo scrollable(AccessibilityNodeInfo n, int depth) {
        if (n == null || depth > 25) return null;
        if (n.isScrollable()) return n;
        for (int i = 0; i < n.getChildCount(); i++) {
            AccessibilityNodeInfo c = scrollable(n.getChild(i), depth + 1);
            if (c != null) return c;
        }
        return null;
    }

    private void open(Intent i) {
        try {
            startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            stop(false, "Couldn't open Android's settings.");
        }
    }

    private void say(String s) {
        ui.post(() -> Toast.makeText(this, s, Toast.LENGTH_SHORT).show());
    }

    // ------------------------------------------------------------------ words

    /** The screens' words in the handheld's language (from Settings and SystemUI), then English. */
    private void loadWords() {
        wBuildNumber = words(SETTINGS, new String[]{"build_number"}, "Build number");
        wWirelessDebugging = words(SETTINGS, new String[]{"enable_adb_wireless", "wireless_debugging_title"}, "Wireless debugging");
        wUseWireless = words(SETTINGS, new String[]{"wireless_debugging_main_switch_title", "use_wireless_debugging"},
                "Use wireless debugging");
        wPairCode = words(SETTINGS, new String[]{"adb_pair_method_code_title"}, "Pair device with pairing code");
        wAllow = words(SYSTEMUI, new String[]{"wifi_debugging_allow", "usb_debugging_allow"}, "Allow");
        wAlwaysAllow = words(SYSTEMUI, new String[]{"wifi_debugging_always"}, "Always allow on this network");
    }

    private List<String> words(String pkg, String[] names, String english) {
        List<String> out = new ArrayList<>();
        try {
            Resources r = createPackageContext(pkg, 0).getResources();
            for (String n : names) {
                int id = r.getIdentifier(n, "string", pkg);
                if (id != 0) {
                    String s = r.getString(id).trim();
                    if (!s.isEmpty() && !out.contains(s)) out.add(s);
                }
            }
        } catch (Exception ignored) {
        }
        if (!out.contains(english)) out.add(english);
        return out;
    }
}
