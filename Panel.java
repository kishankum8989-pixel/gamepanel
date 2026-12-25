package com.zix.panel;
import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.media.AudioManager;
import android.os.*;
import android.util.DisplayMetrics;
import android.view.*;
import android.widget.*;
import java.lang.reflect.Method;
import rikka.shizuku.Shizuku;

public class Panel extends Service {
  WindowManager wm; LinearLayout box; GridLayout items; TextView cross; boolean touches, coords;

  @Override public IBinder onBind(Intent i) { return null; }

  @Override public void onCreate() {
    wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
    items = new GridLayout(this); items.setColumnCount(3);
    items.setBackgroundColor(0xDD101A2E); items.setVisibility(View.GONE);
    add(box, "PANEL", () -> items.setVisibility(items.getVisibility() == View.GONE ? View.VISIBLE : View.GONE));
    box.addView(items);
    add(items, "RAM %", () -> {
      ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
      ((ActivityManager) getSystemService(ACTIVITY_SERVICE)).getMemoryInfo(m);
      say("RAM used: " + (100 - m.availMem * 100 / m.totalMem) + "%");
    });
    add(items, "RAM clean", () -> sh("am kill-all"));
    add(items, "Show touches", () -> { touches = !touches; sh("settings put system show_touches " + (touches ? 1 : 0)); });
    add(items, "Coordinates", () -> { coords = !coords; sh("settings put system pointer_location " + (coords ? 1 : 0)); });
    add(items, "Resolution 85%", () -> {
      DisplayMetrics d = new DisplayMetrics(); wm.getDefaultDisplay().getRealMetrics(d);
      int w = Math.min(d.widthPixels, d.heightPixels), h = Math.max(d.widthPixels, d.heightPixels);
      sh("wm size reset; wm size " + (w * 85 / 100) + "x" + (h * 85 / 100));
    });
    add(items, "Resolution reset", () -> sh("wm size reset"));
    add(items, "Volume +", () -> volume(AudioManager.ADJUST_RAISE));
    add(items, "Volume -", () -> volume(AudioManager.ADJUST_LOWER));
    add(items, "Brightness kam", () -> sh("settings put system screen_brightness 60"));
    add(items, "Brightness zyada", () -> sh("settings put system screen_brightness 200"));
    add(items, "Crosshair", this::crosshair);
    add(items, "Band karo", this::stopSelf);
    ScrollView s = new ScrollView(this); s.addView(box);
    WindowManager.LayoutParams p = params(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE);
    p.gravity = Gravity.LEFT | Gravity.TOP;
    wm.addView(s, p); root = s;
  }
  View root;

  @Override public int onStartCommand(Intent i, int flags, int id) {
    int mode = i == null ? 2 : i.getIntExtra("mode", 2);
    if (mode == 1) sh("am kill-all; " + lowRes()); else sh("wm size reset");
    return START_NOT_STICKY;
  }
  String lowRes() {
    DisplayMetrics d = new DisplayMetrics(); wm.getDefaultDisplay().getRealMetrics(d);
    int w = Math.min(d.widthPixels, d.heightPixels), h = Math.max(d.widthPixels, d.heightPixels);
    return "wm size reset; wm size " + (w * 85 / 100) + "x" + (h * 85 / 100);
  }

  WindowManager.LayoutParams params(int flags) {
    return new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, flags, PixelFormat.TRANSLUCENT);
  }
  void add(ViewGroup l, String text, Runnable r) {
    Button b = new Button(this); b.setText(text); b.setOnClickListener(v -> r.run()); l.addView(b);
  }
  void volume(int dir) {
    ((AudioManager) getSystemService(AUDIO_SERVICE)).adjustStreamVolume(AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI);
  }
  void crosshair() {
    if (cross != null) { wm.removeView(cross); cross = null; return; }
    cross = new TextView(this); cross.setText("+"); cross.setTextSize(24); cross.setTextColor(Color.YELLOW);
    WindowManager.LayoutParams p = params(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
    p.alpha = 0.8f;
    wm.addView(cross, p);
  }
  void sh(String cmd) {
    if (!Shizuku.pingBinder()) { say("Shizuku band hai, Start karo"); return; }
    try {
      Method m = Shizuku.class.getDeclaredMethod("newProcess", String[].class, String[].class, String.class);
      m.setAccessible(true);
      java.lang.Process pr = (java.lang.Process) m.invoke(null, new String[]{"sh", "-c", cmd}, null, null);
      say(pr.waitFor() == 0 ? "Ho gaya" : "Phone ne allow nahi kiya");
    } catch (Exception e) { say("Error: " + e.getMessage()); }
  }
  void say(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }

  @Override public void onDestroy() {
    if (cross != null) wm.removeView(cross);
    if (root != null) wm.removeView(root);
  }
}
