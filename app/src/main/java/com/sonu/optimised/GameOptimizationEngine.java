package com.sonu.optimised;

import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.StatFs;
import android.os.Environment;
import java.util.Locale;

/**
 * Lightweight, read-only device readiness engine.
 * It reports Android-provided state and never claims to force CPU/GPU clocks,
 * alter another app, or increase game FPS.
 */
public final class GameOptimizationEngine {
    private GameOptimizationEngine() {}

    public static String runChecks(Context context, String profile) {
        StringBuilder out = new StringBuilder();
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memory);

        StatFs storage = new StatFs(Environment.getDataDirectory().getPath());
        long freeBytes = storage.getAvailableBytes();
        long totalBytes = storage.getTotalBytes();

        Intent battery = context.registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int temperatureTenths = battery == null ? -1
                : battery.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1);
        int batteryLevel = battery == null ? -1
                : battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int batteryScale = battery == null ? 100
                : battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);

        PowerManager power = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
        boolean powerSave = power != null && power.isPowerSaveMode();

        out.append("PROFILE: ").append(profile).append("\n");
        out.append("DEVICE: ").append(Build.MANUFACTURER).append(" ")
                .append(Build.MODEL).append(" • Android ").append(Build.VERSION.RELEASE).append("\n");
        out.append("MEMORY: ").append(memory.availMem / 1048576).append(" MB free / ")
                .append(memory.totalMem / 1048576).append(" MB total\n");
        out.append("STORAGE: ").append(freeBytes / 1073741824L).append(" GB free / ")
                .append(totalBytes / 1073741824L).append(" GB total\n");
        out.append("BATTERY: ").append(batteryLevel < 0 ? "N/A"
                : (batteryLevel * 100 / Math.max(1, batteryScale)) + "%").append("\n");
        out.append("BATTERY TEMP: ").append(temperatureTenths < 0 ? "N/A"
                : String.format(Locale.US, "%.1f°C", temperatureTenths / 10f)).append("\n");
        out.append("ANDROID POWER SAVE: ").append(powerSave ? "ON" : "OFF").append("\n");

        if (memory.lowMemory || memory.availMem < 300L * 1048576L) {
            out.append("\n[WARNING] Available memory is low. Close apps you are not using before gaming.\n");
        } else {
            out.append("\n[OK] Android is not reporting critical memory pressure.\n");
        }

        if (freeBytes < 2L * 1073741824L) {
            out.append("[WARNING] Less than 2 GB storage is free. Free space using Android settings.\n");
        } else {
            out.append("[OK] Storage has at least 2 GB free.\n");
        }

        if (temperatureTenths >= 450) {
            out.append("[STOP] Battery temperature is very high. Stop playing and let the phone cool naturally.\n");
        } else if (temperatureTenths >= 420) {
            out.append("[CAUTION] Phone is warm. Take a break and remove the case if safe to do so.\n");
        } else if (temperatureTenths >= 0) {
            out.append("[OK] Battery temperature is below the app's caution threshold.\n");
        }

        if (powerSave) {
            out.append("[INFO] Android Battery Saver is ON; it may limit background/performance activity. Check Android settings before gaming.\n");
        }

        if (Build.VERSION.SDK_INT >= 29 && power != null) {
            int thermal = power.getCurrentThermalStatus();
            String[] states = {"NONE", "LIGHT", "MODERATE", "SEVERE", "CRITICAL", "EMERGENCY", "SHUTDOWN"};
            int index = Math.max(0, Math.min(thermal, states.length - 1));
            out.append("ANDROID THERMAL STATUS: ").append(states[index]).append("\n");
            if (thermal >= PowerManager.THERMAL_STATUS_SEVERE) {
                out.append("[STOP] Android reports severe thermal stress. Stop gaming and cool the device.\n");
            } else if (thermal >= PowerManager.THERMAL_STATUS_MODERATE) {
                out.append("[CAUTION] Android reports thermal stress; performance may be reduced to protect the phone.\n");
            }
        } else {
            out.append("ANDROID THERMAL STATUS: Not supported on this Android version.\n");
        }

        out.append("\nThis engine reads real Android device status. It does not force GPU/CPU clocks, kill background apps, modify Free Fire files, or guarantee higher FPS.");
        return out.toString();
    }
}
