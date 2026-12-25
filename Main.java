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
    game(l, "Free Fire India", "com.garena.game.ffi");
    game(l, "Free Fire MAX", "com.dts.freefiremax");
    setContentView(l);
  }
  void game(LinearLayout l, String name, String pkg) {
    Button b = new Button(this); b.setText(name + "\nTap to start"); l.addView(b, -1, 220);
    b.setOnClickListener(v -> sheet(name, pkg));
  }
  void sheet(String name, String pkg) {
    android.app.Dialog d = new android.app.Dialog(this);
    d.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
    LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); l.setPadding(40, 40, 40, 60);
    l.setBackgroundColor(0xFF152120);
    TextView t = new TextView(this); t.setText(name + "\nGame mode chuno"); t.setTextSize(20); t.setTextColor(-1); l.addView(t);
    RadioGroup g = new RadioGroup(this);
    String[] modes = {"Competitive (resolution kam + RAM clean)", "Balance (normal)"};
    for (int i = 0; i < 2; i++) { RadioButton r = new RadioButton(this); r.setId(i + 1); r.setText(modes[i]); r.setTextColor(-1); g.addView(r); }
    g.check(2); l.addView(g);
    TextView h = new TextView(this); h.setText("Start karne ke liye slide karo >>>"); h.setTextColor(0xFF2EF0A6); l.addView(h);
    SeekBar s = new SeekBar(this); l.addView(s, -1, 160);
    s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
      public void onProgressChanged(SeekBar x, int p, boolean u) {}
      public void onStartTrackingTouch(SeekBar x) {}
      public void onStopTrackingTouch(SeekBar x) {
        if (x.getProgress() < 90) { x.setProgress(0); return; }
        d.dismiss(); launch(pkg, g.getCheckedRadioButtonId());
      }
    });
    d.setContentView(l); d.show();
    d.getWindow().setLayout(-1, -2); d.getWindow().setGravity(android.view.Gravity.BOTTOM);
  }
  void launch(String pkg, int mode) {
    if (!Shizuku.pingBinder()) { say("Pehle Shizuku app mein Start dabao"); return; }
    if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) { Shizuku.requestPermission(1); return; }
    if (!Settings.canDrawOverlays(this)) {
      startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()))); return;
    }
    Intent game = getPackageManager().getLaunchIntentForPackage(pkg);
    if (game == null) { say("Game install nahi hai"); return; }
    startService(new Intent(this, Panel.class).putExtra("mode", mode));
    startActivity(game);
  }
  void say(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }
}
