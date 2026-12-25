package com.zix.panel;
import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import rikka.shizuku.Shizuku;

public class Main extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
    l.setBackgroundColor(0xFF101A2E); l.setPadding(40, 100, 40, 40);
    TextView t = new TextView(this); t.setText("Game Library"); t.setTextSize(28); t.setTextColor(-1); l.addView(t);
    game(l, "Free Fire India", "com.dts.freefireth");
    game(l, "Free Fire MAX", "com.dts.freefiremax");
    setContentView(l);
  }
  void game(LinearLayout l, String name, String pkg) {
    Button b = new Button(this); b.setText(name + "\nTap to start"); l.addView(b, -1, 220);
    b.setOnClickListener(v -> {
      if (!Shizuku.pingBinder()) { say("Pehle Shizuku app mein Start dabao"); return; }
      if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) { Shizuku.requestPermission(1); return; }
      if (!Settings.canDrawOverlays(this)) {
        startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); return;
      }
      Intent g = getPackageManager().getLaunchIntentForPackage(pkg);
      if (g == null) { say("Game install nahi hai"); return; }
      startService(new Intent(this, Panel.class));
      startActivity(g);
    });
  }
  void say(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
