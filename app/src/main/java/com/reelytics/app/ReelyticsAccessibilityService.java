package com.reelytics.app;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.Locale;

public class ReelyticsAccessibilityService extends AccessibilityService {
  public static volatile boolean enabled = false;
  private long lastCountAt = 0;
  private String lastSignature = "";
  @Override protected void onServiceConnected(){ super.onServiceConnected(); enabled = true; }
  @Override public void onDestroy(){ enabled = false; super.onDestroy(); }
  @Override public void onAccessibilityEvent(AccessibilityEvent event) {
    if(event == null || event.getPackageName()==null) return;
    String pkg = event.getPackageName().toString();
    String platform = pkg.equals("com.instagram.android") ? "instagram" : pkg.equals("com.google.android.youtube") ? "youtube" : null;
    if(platform == null) return;
    StringBuilder text = new StringBuilder();
    AccessibilityNodeInfo root = getRootInActiveWindow();
    if(root != null) collect(root, text, 0);
    String body = text.toString().toLowerCase(Locale.ROOT);
    boolean shortVideo = platform.equals("instagram") ? body.contains("reel") : body.contains("shorts") || body.contains("short video");
    if(!shortVideo) return;
    String signature = platform + ":" + body.hashCode();
    long now = System.currentTimeMillis();
    if(signature.equals(lastSignature) || now-lastCountAt < 2500) return;
    lastSignature = signature; lastCountAt = now;
    getSharedPreferences("reelytics", MODE_PRIVATE).edit().putInt(platform, getSharedPreferences("reelytics",MODE_PRIVATE).getInt(platform,0)+1).apply();
  }
  private void collect(AccessibilityNodeInfo node, StringBuilder out, int depth) {
    if(node==null || depth>12 || out.length()>6000) return;
    CharSequence t=node.getText(), d=node.getContentDescription();
    if(t!=null) out.append(t).append(' '); if(d!=null) out.append(d).append(' ');
    for(int i=0;i<node.getChildCount();i++) collect(node.getChild(i),out,depth+1);
  }
  @Override public void onInterrupt() { }
}
