package com.rifat.ultimatecustomizer;

import android.app.Activity;
import android.app.WallpaperManager;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_VIDEO = 41;
    private Uri selectedVideo;
    private LinearLayout root, previewTiles;
    private int tileColor = Color.rgb(110, 45, 170);
    private String tileShape = "Rounded";
    private final String[] tileNames = {"Wi-Fi", "Mobile data", "Bluetooth", "Flashlight", "Airplane", "Auto rotate"};

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        selectedVideo = getPreferences(0).getString("video_uri", null) == null ? null : Uri.parse(getPreferences(0).getString("video_uri", ""));
        buildUi();
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color); t.setGravity(Gravity.CENTER_VERTICAL); return t;
    }
    private Button button(String label, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false); b.setTextColor(Color.WHITE); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(103,48,153)));
        b.setOnClickListener(v -> action.run()); return b;
    }
    private void section(String title, String subtitle) {
        TextView h = text(title, 21, Color.WHITE); h.setTypeface(null, Typeface.BOLD); root.addView(h, params( -1, -2, 0, 0, 0, 4));
        TextView s = text(subtitle, 13, 0xFFBEB1CC); root.addView(s, params(-1,-2,0,0,0,12));
    }
    private LinearLayout.LayoutParams params(int w,int h,int l,int t,int r,int b) { LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); p.setMargins(dp(l),dp(t),dp(r),dp(b)); return p; }
    private void buildUi() {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setPadding(dp(20),dp(22),dp(20),dp(28)); root.setBackgroundColor(0xFF10091B);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this); scroll.setFillViewport(true); scroll.addView(root); setContentView(scroll);
        TextView brand = text("RIFAT  /  ULTIMATE CUSTOMIZER", 13, 0xFFC78BFF); brand.setTypeface(null,Typeface.BOLD); root.addView(brand,params(-1,-2,0,0,0,14));
        TextView title = text("Make your phone yours.",27,Color.WHITE); title.setTypeface(null,Typeface.BOLD); root.addView(title,params(-1,-2,0,0,0,5));
        root.addView(text("VIDEO WALLPAPER  •  CONTROL CENTER",12,0xFFBEB1CC),params(-1,-2,0,0,0,22));
        section("01  Video live wallpaper", "Choose a video from your phone and loop it as your real Android wallpaper.");
        root.addView(button("＋  Select video from Gallery", () -> pickVideo()),params(-1,52,0,0,0,8));
        root.addView(text(selectedVideo == null ? "No video selected yet" : "Selected video: " + selectedVideo.getLastPathSegment(),13,0xFFBFE9CB),params(-1,-2,0,4,0,8));
        root.addView(button("Preview / Set live wallpaper", () -> openWallpaperPicker()),params(-1,52,0,0,0,24));
        section("02  Custom control center", "Customize this app's control-center tiles independently. This preview does not replace Android's system panel.");
        previewTiles = new LinearLayout(this); previewTiles.setOrientation(LinearLayout.VERTICAL); root.addView(previewTiles,params(-1,-2,0,0,0,12)); renderTiles();
        root.addView(button("Change tile color", () -> chooseColor()),params(-1,48,0,0,0,8));
        root.addView(button("Change tile shape", () -> chooseShape()),params(-1,48,0,0,0,8));
        root.addView(button("Reset tile design", () -> { tileColor=Color.rgb(110,45,170); tileShape="Rounded"; renderTiles(); Toast.makeText(this,"Design reset",Toast.LENGTH_SHORT).show();}),params(-1,48,0,0,0,18));
        TextView note = text("Note: Android restricts apps from changing every tile in the phone's original Quick Settings panel. This first build provides an in-app customizable panel preview; direct system toggles require supported system APIs or user-granted access.",12,0xFF9F91AD); root.addView(note,params(-1,-2,0,8,0,0));
    }
    private void pickVideo() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT); i.setType("video/*"); i.addCategory(Intent.CATEGORY_OPENABLE); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION); startActivityForResult(i,PICK_VIDEO);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data) {
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==PICK_VIDEO && resultCode==RESULT_OK && data!=null && data.getData()!=null) {
            selectedVideo=data.getData(); int flags=data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
            try { getContentResolver().takePersistableUriPermission(selectedVideo,flags); } catch(Exception ignored) {}
            getPreferences(0).edit().putString("video_uri",selectedVideo.toString()).apply(); buildUi();
            Toast.makeText(this,"Video selected. Preview and apply it next.",Toast.LENGTH_LONG).show();
        }
    }
    private void openWallpaperPicker() {
        if(selectedVideo==null) { Toast.makeText(this,"Please select a video first",Toast.LENGTH_SHORT).show(); return; }
        Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
        intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new android.content.ComponentName(this,VideoWallpaperService.class));
        try { startActivity(intent); } catch(Exception e) { startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)); }
    }
    private void renderTiles() {
        previewTiles.removeAllViews();
        for(int start=0;start<tileNames.length;start+=2) {
            LinearLayout row = new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            for(int j=start;j<Math.min(start+2,tileNames.length);j++) {
                TextView tile=text("◈\n"+tileNames[j],14,Color.WHITE); tile.setGravity(Gravity.CENTER); tile.setTypeface(null,Typeface.BOLD);
                android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable(); bg.setColor(tileColor); bg.setCornerRadius(dp(tileShape.equals("Circle")?60:tileShape.equals("Square")?4:22)); tile.setBackground(bg);
                LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(88),1); p.setMargins(dp(4),dp(4),dp(4),dp(4)); row.addView(tile,p);
            }
            previewTiles.addView(row,params(-1,-2,0,0,0,0));
        }
    }
    private void chooseColor() {
        String[] names={"Purple","Blue","Red","Green","Gold","Pink","Black"}; int[] colors={0xFF6E2DAA,0xFF1769AA,0xFFB83245,0xFF247A55,0xFF9B7628,0xFFB64283,0xFF28232F};
        new AlertDialog.Builder(this).setTitle("Tile color").setItems(names,(d,w)->{tileColor=colors[w];renderTiles();}).show();
    }
    private void chooseShape() {
        String[] shapes={"Rounded","Circle","Square"}; new AlertDialog.Builder(this).setTitle("Tile shape").setItems(shapes,(d,w)->{tileShape=shapes[w];renderTiles();}).show();
    }
}
