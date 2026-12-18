package com.reelytics.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
  private TextView status, insta, youtube;
  private void refresh() {
    insta.setText("Instagram Reels detected: " + getSharedPreferences("reelytics",0).getInt("instagram",0));
    youtube.setText("YouTube Shorts detected: " + getSharedPreferences("reelytics",0).getInt("youtube",0));
    status.setText("Tracking service: " + (ReelyticsAccessibilityService.enabled ? "ON" : "OFF"));
  }
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout root = new LinearLayout(this); root.setOrientation(1); root.setPadding(36,48,36,32); root.setBackgroundColor(0xFF101522);
    TextView title = new TextView(this); title.setText("Reelytics"); title.setTextColor(0xFFFFFFFF); title.setTextSize(30); title.setGravity(Gravity.CENTER); root.addView(title);
    TextView sub = new TextView(this); sub.setText("Your short-video awareness dashboard"); sub.setTextColor(0xFFB9C4D5); sub.setGravity(Gravity.CENTER); root.addView(sub);
    status = new TextView(this); status.setTextColor(0xFF64DDB2); status.setTextSize(18); status.setPadding(0,40,0,20); root.addView(status);
    insta = new TextView(this); insta.setTextColor(-1); insta.setTextSize(20); insta.setPadding(0,18,0,18); root.addView(insta);
    youtube = new TextView(this); youtube.setTextColor(-1); youtube.setTextSize(20); youtube.setPadding(0,18,0,18); root.addView(youtube);
    Button enable = new Button(this); enable.setText("Enable tracking"); enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); root.addView(enable);
    Button refresh = new Button(this); refresh.setText("Refresh counts"); refresh.setOnClickListener(v -> refresh()); root.addView(refresh);
    TextView note = new TextView(this); note.setText("Counts are estimates based on accessibility events. Firebase sign-in and cloud sync are not enabled in this build."); note.setTextColor(0xFFB9C4D5); note.setPadding(0,32,0,0); root.addView(note);
    setContentView(root); refresh();
  }
  @Override protected void onResume(){super.onResume(); if(insta!=null) refresh();}
}
