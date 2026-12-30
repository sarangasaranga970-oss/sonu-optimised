package com.sonu.optimised;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StatFs;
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
    private static final int BG=Color.rgb(5,8,7), PANEL=Color.rgb(17,25,21),
        GREEN=Color.rgb(0,255,112), MUTED=Color.rgb(174,190,180);
    private LinearLayout root;
    private TextView device, ram, battery, storage, profile, health;
    private int lastTempWarning=0;
    private String selected="BALANCED";

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().getDecorView().setSystemUiVisibility(0);
        selected=getPreferences(0).getString("profile","BALANCED");
        home();
    }

    private GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius);
        d.setStroke(1,Color.rgb(35,65,47)); return d;
    }
    private TextView txt(String s,int size,int color,boolean bold) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        t.setPadding(0,4,0,4); return t;
    }
    private LinearLayout column() {
        LinearLayout l=new LinearLayout(this); l.setOrientation(1); return l;
    }
    private LinearLayout.LayoutParams full() {
        return new LinearLayout.LayoutParams(-1,-2);
    }
    private void init(String subtitle) {
        ScrollView sc=new ScrollView(this); sc.setFillViewport(true);
        root=column(); root.setPadding(18,24,18,28); root.setBackgroundColor(BG);
        sc.addView(root); setContentView(sc);
        TextView brand=txt("SONU  /  OPTIMISED",17,GREEN,true); brand.setLetterSpacing(.12f); root.addView(brand);
        root.addView(txt(subtitle,11,MUTED,true));
        View gap=new View(this); root.addView(gap,new LinearLayout.LayoutParams(1,14));
    }
    private void heading(String s) {
        TextView t=txt(s,13,GREEN,true); t.setPadding(2,14,0,9); root.addView(t);
    }
    private void card(String title,String desc,String action,Runnable run) {
        LinearLayout c=column(); c.setPadding(15,13,15,13); c.setBackground(shape(PANEL,17));
        LinearLayout.LayoutParams p=full(); p.setMargins(0,0,0,10); root.addView(c,p);
        c.addView(txt(title,15,Color.WHITE,true));
        TextView d=txt(desc,11,MUTED,false); d.setPadding(0,5,0,10); c.addView(d);
        Button b=btn(action); c.addView(b,full()); b.setOnClickListener(v->run.run());
    }
    private Button btn(String s) {
        Button b=new Button(this); b.setText(s); b.setTextSize(11); b.setTextColor(Color.BLACK);
        b.setAllCaps(false); b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setBackground(shape(GREEN,13)); b.setPadding(8,4,8,4); return b;
    }
    private void note(String title,String message) {
        new AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("OK",null).show();
    }
    private void home() {
        init("GAMING PERFORMANCE • DEVICE CONTROL");
        LinearLayout hero=column(); hero.setPadding(17,18,17,18); hero.setBackground(shape(Color.rgb(10,35,21),20));
        root.addView(hero,full());
        hero.addView(txt("YOUR DEVICE. YOUR CONTROL.",10,GREEN,true));
        hero.addView(txt("GAME BOOST CENTER",23,Color.WHITE,true));
        hero.addView(txt("Safe tools and game-side optimisation profiles",11,MUTED,false));
        Button refresh=btn("REFRESH DEVICE STATUS"); hero.addView(refresh,full()); refresh.setOnClickListener(v->refreshStats());
        heading("LIVE DEVICE STATUS");
        LinearLayout stats=column(); stats.setPadding(15,12,15,12); stats.setBackground(shape(PANEL,17)); root.addView(stats,full());
        device=txt("Device: loading…",13,Color.WHITE,true); stats.addView(device);
        ram=txt("RAM: --",12,MUTED,false); stats.addView(ram);
        battery=txt("Battery: --",12,MUTED,false); stats.addView(battery);
        storage=txt("Storage: --",12,MUTED,false); stats.addView(storage);
        health=txt("Device health: checking…",12,MUTED,false); stats.addView(health);
        heading("SONU PAGES");
        card("GAME SMOOTH","Dedicated game optimisation tools, readiness check and game profiles.","OPEN GAME SMOOTH",()->gameSmooth());
        heading("GAME OPTIMISATION");
        profile=txt("ACTIVE PROFILE: "+selected,13,Color.WHITE,true); root.addView(profile);
        card("Free Fire NORMAL","Graphics setup guidance and launch shortcut.","OPEN NORMAL FF",()->launchGame("com.dts.freefireth"));
        card("Free Fire MAX","Separate setup guidance for the MAX edition.","OPEN FREE FIRE MAX",()->launchGame("com.dts.freefiremax"));
        card("Graphics & FPS Presets","Smooth / Standard / High visual setup guidance. Actual FPS depends on phone and game support.","CHOOSE GRAPHICS PRESET",()->graphics());
        card("Performance Profiles","Choose a usage profile. This selection does not secretly change Android system settings.","CHANGE PROFILE",()->profiles());
        heading("TOOLS & MONITORING");
        card("RAM & Device Monitor","View available RAM, battery temperature, storage and device details.","REFRESH MONITOR",()->{refreshStats();note("Device monitor","The values above are read from Android. In-game FPS requires supported system/game access.");});
        card("Refresh Rate","Open Android display settings to select a refresh rate supported by your phone.","DISPLAY SETTINGS",()->openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        card("Storage & Cache","Open Android storage controls. SONU will not delete another app's data.","OPEN STORAGE",()->openSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS));
        card("Network & Latency","Open network controls. No fake ping value or unsupported DNS change is applied.","NETWORK SETTINGS",()->openSettings(Settings.ACTION_WIRELESS_SETTINGS));
        heading("SHIZUKU & FLOATING TOOLS");
        card("Shizuku Connection","Check whether Shizuku is installed. Advanced actions need a supported service and your approval.","SHIZUKU SETUP",()->openShizuku());
        card("FPS / RAM Overlay Permission","Grant overlay permission if you want supported floating tools in a later compatible build.","OVERLAY ACCESS",()->overlay());
        heading("SENSITIVITY & PERSONAL PROFILES");
        card("Sensitivity Profiles","Keep manual sensitivity notes for your own in-game testing. No touch injection or auto-aim.","OPEN PROFILES",()->sensitivity());
        card("Backup & Restore","No advanced system tuning is enabled until safe backup and rollback are implemented.","BACKUP INFORMATION",()->note("Backup & restore","This preview does not modify system settings or game files. Backup/rollback support is not active yet."));
        heading("SONU NAVIGATION");
        Button about=btn("ABOUT SONU OPTIMISED"); root.addView(about,full());
        about.setOnClickListener(v->note("SONU OPTIMISED","Black + Neon Green edition. Built for Android device monitoring and safe Free Fire optimisation guidance."));
        refreshStats();
    }

    private void gameSmooth() {
        init("GAME SMOOTH • OPTIMISATION CENTER");
        LinearLayout hero=column(); hero.setPadding(17,18,17,18);
        hero.setBackground(shape(Color.rgb(10,35,21),20)); root.addView(hero,full());
        hero.addView(txt("SONU GAME SMOOTH",22,Color.WHITE,true));
        hero.addView(txt("Prepare your phone before playing. Checks are real; no fake boost is applied.",11,MUTED,false));
        profile=txt("ACTIVE PROFILE: "+selected,13,Color.WHITE,true); root.addView(profile);
        card("GAME READY CHECK","Check available RAM, battery temperature and free storage before launching a game.","RUN DEVICE CHECK",()->gameReadyCheck());
        card("POTATO GRAPHICS PRESET","Choose game-specific low / balanced / high graphics guidance. Apply the selected settings inside Free Fire.","GRAPHICS SETTINGS",()->graphics());
        card("GAME PERFORMANCE PROFILE","Save Power Save, Balanced or Performance as your preferred SONU profile.","SELECT PROFILE",()->profiles());
        card("FREE FIRE NORMAL","Launch the standard Free Fire app if installed.","PLAY NORMAL",()->launchGame("com.dts.freefireth"));
        card("FREE FIRE MAX","Launch Free Fire MAX if installed.","PLAY MAX",()->launchGame("com.dts.freefiremax"));
        card("SENSITIVITY PROFILES","Save and review your own General, Red Dot, scope and Woodpecker sensitivity notes.","SENSITIVITY",()->sensitivity());
        card("DISPLAY / REFRESH RATE","Open Android display settings to select a refresh rate supported by your device.","DISPLAY SETTINGS",()->openSettings(Settings.ACTION_DISPLAY_SETTINGS));
        card("COOLING & THERMAL SAFETY","Check battery temperature and get advice if the phone is too hot.","CHECK TEMPERATURE",()->gameReadyCheck());
        Button back=btn("BACK TO HOME"); root.addView(back,full()); back.setOnClickListener(v->home());
    }
    private void gameReadyCheck() {
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int tp=b==null?-1:b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
        float temp=tp<0?-1:tp/10f;
        StatFs fs=new StatFs(Environment.getDataDirectory().getPath());
        long free=fs.getAvailableBytes()/1073741824L;
        StringBuilder report=new StringBuilder();
        report.append("Profile: ").append(selected).append("\n");
        report.append("Free RAM: ").append(mi.availMem/1048576).append(" MB / ").append(mi.totalMem/1048576).append(" MB\n");
        report.append("Free storage: ").append(free).append(" GB\n");
        report.append("Battery temperature: ").append(temp<0?"Not available":String.format(Locale.US,"%.1f°C",temp)).append("\n\n");
        if(mi.lowMemory || mi.availMem<250L*1048576L) report.append("WARNING: Memory is low. Close unused apps before gaming.\n");
        else report.append("RAM status: Android does not report critical memory pressure.\n");
        if(temp>=45f) report.append("STOP: Phone is too hot. Stop gaming and let it cool naturally.\n");
        else if(temp>=42f) report.append("CAUTION: Phone is warm. Consider a break.\n");
        else if(temp>=0) report.append("Temperature status: within the app's caution range.\n");
        if(free<2) report.append("Storage is low. Free some space using Android settings.\n");
        else report.append("Storage status: at least 2 GB free.\n");
        report.append("\nThis check does not change system settings or guarantee higher FPS.");
        note("GAME READY CHECK",report.toString());
    }
\n    private void refreshStats() {
        if(device==null)return;
        device.setText(Build.MANUFACTURER+" "+Build.MODEL+"  •  Android "+Build.VERSION.RELEASE);
        ActivityManager am=(ActivityManager)getSystemService(ACTIVITY_SERVICE);
        ActivityManager.MemoryInfo mi=new ActivityManager.MemoryInfo(); am.getMemoryInfo(mi);
        ram.setText(String.format(Locale.US,"RAM: %d MB free / %d MB total",mi.availMem/1048576,mi.totalMem/1048576));
        Intent b=registerReceiver(null,new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if(b!=null){
            int lv=b.getIntExtra(BatteryManager.EXTRA_LEVEL,-1),sc=b.getIntExtra(BatteryManager.EXTRA_SCALE,100);
            int tp=b.getIntExtra(BatteryManager.EXTRA_TEMPERATURE,-1);
            String s="Battery: "+(lv<0?"N/A":(lv*100/Math.max(sc,1))+"%");
            if(tp>=0)s+=String.format(Locale.US,"  •  %.1f°C",tp/10f); battery.setText(s);
            if(tp>=0){ float temp=tp/10f; if(temp>=45f){health.setText("THERMAL WARNING: "+String.format(Locale.US,"%.1f°C",temp)+" • Stop gaming and cool the phone.");health.setTextColor(Color.rgb(255,105,85));if(lastTempWarning<45){lastTempWarning=45;note("Phone is overheating","Battery temperature is "+String.format(Locale.US,"%.1f°C",temp)+". Stop gaming and let the phone cool naturally. Do not put it in a fridge.");}} else if(temp>=42f){health.setText("Temperature high: "+String.format(Locale.US,"%.1f°C",temp)+" • Consider a break.");health.setTextColor(Color.rgb(255,190,75));if(lastTempWarning<42){lastTempWarning=42;note("Temperature guard","Battery temperature is "+String.format(Locale.US,"%.1f°C",temp)+". A short break can help reduce heat-related throttling.");}} else {lastTempWarning=0;health.setText("Device health: temperature normal • "+String.format(Locale.US,"%.1f°C",temp));health.setTextColor(MUTED);}}
        }
        StatFs fs=new StatFs(Environment.getDataDirectory().getPath());
        storage.setText("Storage: "+(fs.getAvailableBytes()/1073741824)+" GB free / "+(fs.getTotalBytes()/1073741824)+" GB total");
        if(mi.lowMemory){health.setText("LOW MEMORY: Android reports memory pressure. Close unused apps before gaming.");health.setTextColor(Color.rgb(255,190,75));}
    }
    private void profiles() {
        String[] names={"POWER SAVE","BALANCED","PERFORMANCE"};
        new AlertDialog.Builder(this).setTitle("Select performance profile").setSingleChoiceItems(names,java.util.Arrays.asList(names).indexOf(selected), (d,w)->{
            selected=names[w]; getPreferences(0).edit().putString("profile",selected).apply();
            profile.setText("ACTIVE PROFILE: "+selected); d.dismiss();
            Toast.makeText(this,selected+" saved",Toast.LENGTH_SHORT).show();
        }).setNegativeButton("CANCEL",null).show();
    }
    private void graphics() {
        String[] editions={"Free Fire NORMAL","Free Fire MAX"};
        new AlertDialog.Builder(this).setTitle("Choose game edition").setItems(editions,(d,edition)->{
            String key=edition==0?"graphics_normal":"graphics_max";
            String[] names={"SMOOTH / LOW","STANDARD / BALANCED","HIGH QUALITY"};
            String saved=getPreferences(0).getString(key,"SMOOTH / LOW");
            new AlertDialog.Builder(this).setTitle(edition+" • Saved preset: "+saved).setSingleChoiceItems(names,java.util.Arrays.asList(names).indexOf(saved),(dialog,w)->{
                getPreferences(0).edit().putString(key,names[w]).apply(); dialog.dismiss();
                String advice=w==0?"Use Smooth graphics and a stable FPS option; reduce extra effects where available.":w==1?"Use Standard graphics and reduce effects if frame drops occur.":"Use High graphics only when the phone stays cool and frame pacing remains stable.";
                note("Preset saved for "+edition,names[w]+" saved separately. "+advice+" Apply it inside the game's own settings. SONU cannot force another app's GPU settings.");
            }).setNegativeButton("CANCEL",null).show();
        }).show();
    }
    private void sensitivity() {
        String[] guns={"GENERAL / RED DOT","2X / 4X SCOPE","SNIPER / WOODPECKER","CUSTOM NOTES"};
        String[] keys={"sens_general","sens_2x4x","sens_sniper","sens_custom"};
        new AlertDialog.Builder(this).setTitle("Choose sensitivity profile").setItems(guns,(d,w)->{
            android.widget.EditText input=new android.widget.EditText(this);
            input.setMinLines(3); input.setGravity(Gravity.TOP); input.setHint("Enter your own sensitivity values / notes");
            input.setText(getPreferences(0).getString(keys[w],""));
            new AlertDialog.Builder(this).setTitle(guns[w]).setView(input)
                .setPositiveButton("SAVE",(dialog,which)->{getPreferences(0).edit().putString(keys[w],input.getText().toString()).apply();Toast.makeText(this,"Sensitivity profile saved",Toast.LENGTH_SHORT).show();})
                .setNeutralButton("VIEW ONLY",(dialog,which)->note(guns[w],input.getText().toString().isEmpty()?"No saved values yet.":input.getText().toString()))
                .setNegativeButton("CANCEL",null).show();
        }).show();
    }
    private void launchGame(String pkg) {
        PackageManager pm=getPackageManager(); Intent i=pm.getLaunchIntentForPackage(pkg);
        if(i!=null)startActivity(i); else note("Game not found","This Free Fire edition is not installed on this device.");
    }
    private void openSettings(String action) {
        try{startActivity(new Intent(action));}catch(Exception e){note("Not supported","This settings page is unavailable on this Android version.");}
    }
    private boolean shizukuInstalled() {
        try{getPackageManager().getPackageInfo("moe.shizuku.privileged.api",0);return true;}
        catch(Exception e){return false;}
    }
    private void openShizuku() {
        if(shizukuInstalled()){
            Intent i=getPackageManager().getLaunchIntentForPackage("moe.shizuku.privileged.api");
            if(i!=null){startActivity(i);return;}
        }
        try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://shizuku.rikka.app/")));}
        catch(Exception e){note("Shizuku","Install Shizuku from its official website, then start its service and review permissions.");}
    }
    private void overlay() {
        if(Build.VERSION.SDK_INT>=23){
            try{startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName())));}
            catch(Exception e){note("Overlay","Overlay settings are not available on this device.");}
        } else note("Overlay","This Android version does not require the Android 6+ overlay permission screen.");
    }
}
