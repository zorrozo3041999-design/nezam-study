package com.zorro.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.List;

public class MainActivity extends Activity {
  private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
  private GradientDrawable bg(int color, int radius) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius)); return d; }
  private TextView text(String s,int size,int color) { TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); return t; }
  @Override public void onCreate(Bundle b) { super.onCreate(b); getWindow().setStatusBarColor(Color.rgb(9,10,13)); getWindow().setNavigationBarColor(Color.rgb(9,10,13)); getWindow().getDecorView().setSystemUiVisibility(0); render(); }
  private void render() {
    LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(22),dp(28),dp(22),dp(16)); root.setBackgroundColor(Color.rgb(9,10,13));
    TextView brand=text("ZORRO",34,Color.WHITE); brand.setTypeface(Typeface.create("sans-serif-black",Typeface.BOLD)); root.addView(brand);
    TextView sub=text("YOUR SPACE. YOUR RULES.",10,Color.rgb(151,157,169)); sub.setLetterSpacing(.22f); LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2); sp.bottomMargin=dp(26); root.addView(sub,sp);
    TextView clock=text(java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(new java.util.Date()),48,Color.WHITE); clock.setTypeface(Typeface.create("sans-serif-light",0)); root.addView(clock);
    TextView date=text(new java.text.SimpleDateFormat("EEEE, d MMMM",java.util.Locale.getDefault()).format(new java.util.Date()),14,Color.rgb(166,172,184)); LinearLayout.LayoutParams dt=new LinearLayout.LayoutParams(-1,-2); dt.bottomMargin=dp(22); root.addView(date,dt);
    TextView label=text("APPLICATIONS  ·  TAP TO OPEN",11,Color.rgb(151,157,169)); label.setLetterSpacing(.12f); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2); lp.bottomMargin=dp(12); root.addView(label,lp);
    ScrollView scroll=new ScrollView(this); LinearLayout apps=new LinearLayout(this); apps.setOrientation(LinearLayout.VERTICAL); scroll.addView(apps); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
    Intent query=new Intent(Intent.ACTION_MAIN,null); query.addCategory(Intent.CATEGORY_LAUNCHER); PackageManager pm=getPackageManager(); List<ResolveInfo> list=pm.queryIntentActivities(query,0);
    java.util.Collections.sort(list,(a,c)->String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(pm).toString(),c.loadLabel(pm).toString()));
    for(ResolveInfo ri:list) { String pkg=ri.activityInfo.packageName; if(pkg.equals(getPackageName())) continue; LinearLayout row=new LinearLayout(this); row.setGravity(Gravity.CENTER_VERTICAL); row.setPadding(dp(14),dp(10),dp(14),dp(10)); row.setBackground(bg(Color.rgb(23,25,31),16)); LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2); rp.bottomMargin=dp(8); apps.addView(row,rp); android.widget.ImageView icon=new android.widget.ImageView(this); icon.setImageDrawable(ri.loadIcon(pm)); row.addView(icon,new LinearLayout.LayoutParams(dp(38),dp(38))); TextView name=text(ri.loadLabel(pm).toString(),16,Color.WHITE); LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,-2,1); np.leftMargin=dp(14); row.addView(name,np); row.setOnClickListener(v->{ Intent launch=pm.getLaunchIntentForPackage(pkg); if(launch!=null) startActivity(launch); }); }
    if(list.isEmpty()) { TextView empty=text("No launchable apps found",14,Color.LTGRAY); apps.addView(empty); }
    TextView footer=text("ZORRO  /  ANDROID LAUNCHER",10,Color.rgb(105,112,125)); footer.setGravity(Gravity.CENTER); LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2); fp.topMargin=dp(14); root.addView(footer,fp); setContentView(root);
  }
}
