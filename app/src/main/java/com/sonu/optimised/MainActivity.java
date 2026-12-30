package com.sonu.optimised;

import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.Context;
import android.content.BroadcastReceiver;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.app.ActivityManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int bg = Color.rgb(10, 8, 18);
    private final int panel = Color.rgb(27, 20, 43);
    private final int purple = Color.rgb(174, 92, 255);
    private LinearLayout root;
    private TextView ramValue, batteryValue, storageValue, deviceValue, shizukuValue, profileValue;
    private String selectedProfile = "Balanced";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(bg);
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
        refreshStats();
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(0, 3, 0, 3);
        return t;
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(20, 28, 20, 28);
        root.setBackgroundColor(bg);
        scroll.addView(root);
        setContentView(scroll);

        TextView brand = text("SONU", 15, purple, true);
        brand.setLetterSpacing(0.28f);
        root.addView(brand);
        TextView title = text("OPTIMISED", 30, Color.WHITE, true);
        root.addView(title);
        root.addView(text("DEVICE PERFORMANCE CENTER", 10, Color.LTGRAY, true));
        gap(18);

        LinearLayout stats = new LinearLayout(this);
        stats.setOrientation(LinearLayout.VERTICAL);
        stats.setPadding(16, 14, 16, 14);
        stats.setBackground(shape(panel, 20));
        root.addView(stats, matchWrap());
        stats.addView(text("DEVICE STATUS", 12, purple, true));
        deviceValue = text("Loading device…", 14, Color.WHITE, true);
        stats.addView(deviceValue);
        ramValue = text("RAM: --", 13, Color.LTGRAY, false); stats.addView(ramValue);
        batteryValue = text("Battery: --", 13, Color.LTGRAY, false); stats.addView(batteryValue);
        storageValue = text("Storage: --", 13, Color.LTGRAY, false); stats.addView(storageValue);
        Button refresh = button("REFRESH DEVICE STATUS");
        stats.addView(refresh, matchWrap());
        refresh.setOnClickListener(v -> refreshStats());
        gap(16);

        section("GAME PERFORMANCE");
        profileValue = text("Active profile: Balanced", 14, Color.WHITE, true);
        root.addView(profileValue);
        LinearLayout profiles = new LinearLayout(this);
        profiles.setOrientation(LinearLayout.HORIZONTAL);
        root.addView(profiles, matchWrap());
        addProfile(profiles, "Power Save");
        addProfile(profiles, "Balanced");
        addProfile(profiles, "Performance");
        addAction("Game FPS Monitor", "Open Android's app settings; real in-game FPS needs device/game support.", v ->
            Toast.makeText(this, "FPS reading depends on Android and game support; no fake FPS value is shown.", Toast.LENGTH_LONG).show());
        addAction("Graphics & GPU Presets", "Choose conservative game-side graphics settings. This app does not force unsupported GPU commands.", v ->
            showInfo("Graphics preset", "Use the game's own graphics menu. Unsupported system overrides are not applied."));
        addAction("Refresh-rate guidance", "Check the display settings available on this phone.", v ->
            startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS)));
        gap(12);

        section("DEVICE TOOLS");
        addAction("RAM & Memory Monitor", "Shows Android memory information for this device.", v -> refreshStats());
        addAction("Storage & Cache", "Open Android storage settings. SONU does not delete other apps' data.", v ->
            startActivity(new Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS)));
        addAction("Temperature & Battery", "Battery temperature is shown when Android exposes it.", v -> refreshStats());
        addAction("Network Status", "Open network settings to review Wi-Fi and mobile data.", v ->
            startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS)));
        gap(12);

        section("SHIZUKU & OVERLAYS");
        shizukuValue = text(shizukuInstalled() ? "Shizuku app detected — service connection not yet configured." : "Shizuku app not detected.", 13, Color.LTGRAY, false);
        root.addView(shizukuValue);
        addAction("Shizuku Setup", "Install and start Shizuku, then grant access only to apps you trust.", v -> openShizuku());
        addAction("Overlay Permission", "Permission is required before a floating monitor can be shown.", v -> {
            if (Build.VERSION.SDK_INT >= 23) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });
        gap(12);

        section("SENSITIVITY & PROFILES");
        addAction("Touch Calibration Guide", "Sensitivity values are suggestions only; adjust them inside the game.", v ->
            showInfo("Touch calibration", "Change sensitivity gradually in the game training area. SONU does not inject touch events."));
        addAction("Weapon / Sensitivity Profiles", "Profile import and export will be added after format validation.", v ->
            showInfo("Profiles", "Profile manager is planned. No game files are modified in this starter build."));
        addAction("Backup & Restore", "No system settings are changed by this starter build.", v ->
            showInfo("Backup & restore", "Before any advanced tuning is enabled, settings backup and rollback will be implemented."));
        gap(18);
        TextView foot = text("SONU OPTIMISED • SAFE BUILD PREVIEW", 10, Color.GRAY, true);
        foot.setGravity(Gravity.CENTER);
        root.addView(foot);
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private void gap(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, h));
    }

    private void section(String name) {
        TextView t = text(name, 13, purple, true);
        t.setPadding(0, 8, 0, 10);
        root.addView(t);
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(11);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackground(shape(Color.rgb(104, 48, 163), 14));
        b.setPadding(10, 7, 10, 7);
        return b;
    }

    private void addProfile(LinearLayout row, String name) {
        Button b = button(name);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 48, 1);
        p.setMargins(3, 6, 3, 8);
        row.addView(b, p);
        b.setOnClickListener(v -> {
            selectedProfile = name;
            profileValue.setText("Selected profile: " + name + " (guide only)");
            Toast.makeText(this, name + " profile selected. No hidden system changes applied.", Toast.LENGTH_SHORT).show();
        });
    }

    private void addAction(String title, String description, View.OnClickListener click) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(15, 12, 15, 12);
        card.setBackground(shape(panel, 16));
        LinearLayout.LayoutParams cp = matchWrap();
        cp.setMargins(0, 0, 0, 9);
        root.addView(card, cp);
        card.addView(text(title, 15, Color.WHITE, true));
        TextView desc = text(description, 11, Color.LTGRAY, false);
        desc.setPadding(0, 4, 0, 8);
        card.addView(desc);
        Button b = button("OPEN");
        card.addView(b, matchWrap());
        b.setOnClickListener(click);
    }

    private void refreshStats() {
        if (deviceValue == null) return;
        deviceValue.setText(Build.MANUFACTURER + " " + Build.MODEL + " • Android " + Build.VERSION.RELEASE);
        ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        long total = mi.totalMem / (1024 * 1024);
        long avail = mi.availMem / (1024 * 1024);
        ramValue.setText(String.format(Locale.US, "RAM: %d MB available / %d MB total", avail, total));
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (battery != null) {
            int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
            int temp = battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
            String s = "Battery: " + (level >= 0 ? (level * 100 / Math.max(scale, 1)) + "%" : "not available");
            if (temp >= 0) s += String.format(Locale.US, " • %.1f°C", temp / 10f);
            batteryValue.setText(s);
        }
        StatFs fs = new StatFs(Environment.getDataDirectory().getPath());
        long free = fs.getAvailableBytes() / (1024 * 1024 * 1024);
        long all = fs.getTotalBytes() / (1024 * 1024 * 1024);
        storageValue.setText("Storage: " + free + " GB free / " + all + " GB total");
    }

    private boolean shizukuInstalled() {
        try { getPackageManager().getPackageInfo("moe.shizuku.privileged.api", 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }

    private void openShizuku() {
        Intent i = getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
        if (i != null) startActivity(i);
        else {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://shizuku.rikka.app/"))); }
            catch (Exception ignored) { Toast.makeText(this, "Open Shizuku website in your browser.", Toast.LENGTH_SHORT).show(); }
        }
    }

    private void showInfo(String title, String message) {
        new android.app.AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton("OK", null).show();
    }

    @Override protected void onResume() { super.onResume(); refreshStats(); }
}

// SONU OPTIMISED safe preview build: graphics and sensitivity guidance only.
