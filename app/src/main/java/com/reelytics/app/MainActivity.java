package com.reelytics.app;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
  private TextView status, insta, youtube;
  private Button trackingButton;

  private boolean isAccessibilityEnabled() {
    String enabledServices = Settings.Secure.getString(
        getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
    if (TextUtils.isEmpty(enabledServices)) return false;
    ComponentName service = new ComponentName(this, ReelyticsAccessibilityService.class);
    TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
    splitter.setString(enabledServices);
    while (splitter.hasNext()) {
      ComponentName enabled = ComponentName.unflattenFromString(splitter.next());
      if (service.equals(enabled)) return true;
    }
    return false;
  }

  private void refreshDashboard() {
    boolean permissionOn = isAccessibilityEnabled();
    insta.setText("Instagram Reels detected: " +
        getSharedPreferences("reelytics", 0).getInt("instagram", 0));
    youtube.setText("YouTube Shorts detected: " +
        getSharedPreferences("reelytics", 0).getInt("youtube", 0));
    status.setText("Accessibility permission: " + (permissionOn ? "ON" : "OFF"));
    trackingButton.setText(permissionOn ? "Tracking enabled — open Instagram or YouTube"
                                        : "Enable accessibility tracking");
  }

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    LinearLayout root = new LinearLayout(this);
    root.setOrientation(1);
    root.setPadding(36, 48, 36, 32);
    root.setBackgroundColor(0xFF101522);

    TextView title = new TextView(this);
    title.setText("Reelytics");
    title.setTextColor(0xFFFFFFFF);
    title.setTextSize(30);
    title.setGravity(Gravity.CENTER);
    root.addView(title);

    TextView sub = new TextView(this);
    sub.setText("Your short-video awareness dashboard");
    sub.setTextColor(0xFFB9C4D5);
    sub.setGravity(Gravity.CENTER);
    root.addView(sub);

    status = new TextView(this);
    status.setTextColor(0xFF64DDB2);
    status.setTextSize(18);
    status.setPadding(0, 40, 0, 20);
    root.addView(status);

    insta = new TextView(this);
    insta.setTextColor(-1);
    insta.setTextSize(20);
    insta.setPadding(0, 18, 0, 18);
    root.addView(insta);

    youtube = new TextView(this);
    youtube.setTextColor(-1);
    youtube.setTextSize(20);
    youtube.setPadding(0, 18, 0, 18);
    root.addView(youtube);

    trackingButton = new Button(this);
    trackingButton.setOnClickListener(v -> {
      if (!isAccessibilityEnabled()) {
        startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
      } else {
        refreshDashboard();
        Toast.makeText(this, "Permission is ON. Open Instagram Reels or YouTube Shorts to test tracking.", Toast.LENGTH_LONG).show();
      }
    });
    root.addView(trackingButton);

    Button refresh = new Button(this);
    refresh.setText("Refresh counts");
    refresh.setOnClickListener(v -> refreshDashboard());
    root.addView(refresh);

    TextView note = new TextView(this);
    note.setText("Tracking is an estimate based on Android accessibility events. It may not detect every video. Firebase sign-in and cloud sync are not enabled in this build.");
    note.setTextColor(0xFFB9C4D5);
    note.setPadding(0, 32, 0, 0);
    root.addView(note);

    setContentView(root);
    refreshDashboard();
  }

  @Override protected void onResume() {
    super.onResume();
    if (status != null) refreshDashboard();
  }
}
