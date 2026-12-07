package com.rifat.ultimatecustomizer;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int PICK_VIDEO = 41;
    private static final String PREFS = "video_wallpaper";
    private static final String[] TILE_NAMES = {
            "Wi-Fi", "Mobile data", "Bluetooth", "Flashlight", "Airplane mode", "Auto rotate"
    };
    private static final int[] PALETTE = {
            0xFF7650D8, 0xFF2878D0, 0xFFE05268, 0xFF239B78,
            0xFFD69B32, 0xFFE05B9A, 0xFF202A3A, 0xFF667085,
            0xFF16A6B5, 0xFF8B5CF6
    };
    private static final String[] COLOR_NAMES = {
            "Royal purple", "Ocean blue", "Coral red", "Emerald",
            "Gold", "Rose pink", "Midnight", "Slate",
            "Aqua", "Violet"
    };
    private Uri selectedVideo;
    private LinearLayout page;
    private LinearLayout tileGrid;
    private TextView selectedVideoLabel;
    private final int[] tileColors = new int[TILE_NAMES.length];
    private final int[] tileShapes = new int[TILE_NAMES.length];
    private final int[] tileTextures = new int[TILE_NAMES.length];

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        String saved = prefs().getString("video_uri", null);
        if (saved != null) selectedVideo = Uri.parse(saved);
        loadTileSettings();
        buildScreen();
    }

    private void loadTileSettings() {
        for (int i = 0; i < TILE_NAMES.length; i++) {
            tileColors[i] = prefs().getInt("tile_color_" + i, PALETTE[0]);
            tileShapes[i] = prefs().getInt("tile_shape_" + i, 0);
            tileTextures[i] = prefs().getInt("tile_texture_" + i, 0);
        }
    }

    private LinearLayout.LayoutParams params(int width, int height, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                width < 0 ? width : dp(width), height < 0 ? height : dp(height));
        p.bottomMargin = dp(bottom);
        return p;
    }

    private TextView text(String value, float size, int color) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        v.setIncludeFontPadding(true);
        return v;
    }

    private GradientDrawable panel(int color, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView actionButton(String caption, Runnable action, boolean primary) {
        TextView b = text(caption, 15, Color.WHITE);
        b.setGravity(Gravity.CENTER);
        b.setTypeface(null, 1);
        b.setPadding(dp(14), dp(12), dp(14), dp(12));
        b.setBackground(panel(primary ? 0xFF7546D2 : 0xFF252033, 15));
        b.setOnClickListener(v -> action.run());
        b.setClickable(true);
        b.setFocusable(true);
        return b;
    }

    private void section(String title, String description) {
        TextView h = text(title, 21, Color.WHITE);
        h.setTypeface(null, 1);
        page.addView(h, params(-1, -2, 6));
        TextView sub = text(description, 13, 0xFFB9B4C7);
        sub.setLineSpacing(dp(2), 1f);
        page.addView(sub, params(-1, -2, 15));
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(0xFF100B19);
        scroll.setVerticalScrollBarEnabled(false);

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(22), dp(22), dp(42));
        scroll.addView(page, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(scroll);

        TextView brand = text("RIFAT  /  ULTIMATE CUSTOMIZER", 13, 0xFFD1A8FF);
        brand.setTypeface(null, 1);
        page.addView(brand, params(-1, -2, 22));

        TextView title = text("Make your phone yours.", 29, Color.WHITE);
        title.setTypeface(null, 1);
        page.addView(title, params(-1, -2, 5));
        page.addView(text("VIDEO WALLPAPER  •  CONTROL CENTER", 12, 0xFFB9B4C7),
                params(-1, -2, 28));

        section("01  Video live wallpaper",
                "Choose a video from your phone and loop it as your Android live wallpaper.");
        page.addView(actionButton("＋   Select video from Gallery", this::pickVideo, true),
                params(-1, 54, 10));

        selectedVideoLabel = text(videoLabel(), 13, 0xFFBFE9CB);
        page.addView(selectedVideoLabel, params(-1, -2, 12));
        page.addView(actionButton("Preview / Set live wallpaper", this::setWallpaper, true),
                params(-1, 54, 30));

        section("02  Custom control center",
                "Tap any tile to customize that tile only. Choose its own color, shape and real visual texture.");
        tileGrid = new LinearLayout(this);
        tileGrid.setOrientation(LinearLayout.VERTICAL);
        page.addView(tileGrid, params(-1, -2, 12));
        renderTiles();

        TextView hint = text("DESIGN TOOLS", 11, 0xFFAA9ABF);
        hint.setTypeface(null, 1);
        page.addView(hint, params(-1, -2, 9));
        page.addView(actionButton("Choose a complete style preset", this::presets, false),
                params(-1, 50, 9));
        page.addView(actionButton("Reset all tile designs", this::resetDesign, false),
                params(-1, 50, 14));

        TextView note = text(
                "Note: this is a customizable in-app Control Center preview. Android does not allow ordinary apps to replace or freely control every manufacturer's system Quick Settings switch.",
                11, 0xFF8F879E);
        note.setLineSpacing(dp(2), 1f);
        page.addView(note, params(-1, -2, 8));
    }

    private String videoLabel() {
        return selectedVideo == null ? "No video selected yet" :
                "Selected video: " + (selectedVideo.getLastPathSegment() == null
                        ? "Video ready" : selectedVideo.getLastPathSegment());
    }

    private void pickVideo() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("video/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_VIDEO);
    }

    @Override
    protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request == PICK_VIDEO && result == RESULT_OK && data != null && data.getData() != null) {
            selectedVideo = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(selectedVideo,
                        data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) { }
            prefs().edit().putString("video_uri", selectedVideo.toString()).apply();
            if (selectedVideoLabel != null) selectedVideoLabel.setText(videoLabel());
            Toast.makeText(this, "Video selected. You can now preview the live wallpaper.", Toast.LENGTH_LONG).show();
        }
    }

    private void setWallpaper() {
        if (selectedVideo == null) {
            Toast.makeText(this, "Please select a video first.", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    new ComponentName(this, VideoWallpaperService.class));
            startActivity(intent);
        } catch (Exception error) {
            try {
                startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));
            } catch (Exception ignored) {
                Toast.makeText(this, "This device cannot open live wallpaper settings.", Toast.LENGTH_LONG).show();
            }
        }
    }

    private void renderTiles() {
        tileGrid.removeAllViews();
        for (int i = 0; i < TILE_NAMES.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, TILE_NAMES.length); j++) {
                final int index = j;
                LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(0, dp(112), 1f);
                tileParams.setMargins(dp(4), dp(4), dp(4), dp(7));
                TextView tile = text(iconFor(j) + "\n" + TILE_NAMES[j] + "\n" + textureName(tileTextures[j]),
                        13, Color.WHITE);
                tile.setGravity(Gravity.CENTER);
                tile.setTypeface(null, 1);
                tile.setLineSpacing(dp(3), 1f);
                tile.setPadding(dp(8), dp(8), dp(8), dp(8));
                tile.setBackground(new TileTextureDrawable(tileColors[j], tileShapes[j], tileTextures[j]));
                tile.setOnClickListener(v -> editTile(index));
                tile.setClickable(true);
                tile.setFocusable(true);
                row.addView(tile, tileParams);
            }
            tileGrid.addView(row, params(-1, -2, 0));
        }
    }

    private String iconFor(int index) {
        String[] icons = {"◉", "⇅", "ᛒ", "ϟ", "✈", "⟳"};
        return icons[index];
    }

    private String textureName(int index) {
        String[] names = {"Glass", "Metal", "Neon", "Carbon", "Soft gradient", "Matte"};
        return names[index];
    }

    private void editTile(int index) {
        String[] options = {"Change color", "Change shape", "Change texture", "Reset this tile"};
        new AlertDialog.Builder(this)
                .setTitle("Customize " + TILE_NAMES[index])
                .setItems(options, (dialog, choice) -> {
                    if (choice == 0) chooseColor(index);
                    else if (choice == 1) chooseShape(index);
                    else if (choice == 2) chooseTexture(index);
                    else {
                        tileColors[index] = PALETTE[0];
                        tileShapes[index] = 0;
                        tileTextures[index] = 0;
                        saveTile(index);
                        renderTiles();
                    }
                }).show();
    }

    private void chooseColor(int index) {
        new AlertDialog.Builder(this).setTitle("Color for " + TILE_NAMES[index])
                .setItems(COLOR_NAMES, (d, which) -> {
                    tileColors[index] = PALETTE[which];
                    saveTile(index);
                    renderTiles();
                }).show();
    }

    private void chooseShape(int index) {
        String[] shapes = {"Rounded rectangle", "Circle", "Square", "Pill"};
        new AlertDialog.Builder(this).setTitle("Shape for " + TILE_NAMES[index])
                .setItems(shapes, (d, which) -> {
                    tileShapes[index] = which;
                    saveTile(index);
                    renderTiles();
                }).show();
    }

    private void chooseTexture(int index) {
        String[] textures = {"Glass", "Brushed metal", "Neon glow", "Carbon weave", "Soft gradient", "Matte"};
        new AlertDialog.Builder(this).setTitle("Texture for " + TILE_NAMES[index])
                .setItems(textures, (d, which) -> {
                    tileTextures[index] = which;
                    saveTile(index);
                    renderTiles();
                }).show();
    }

    private void saveTile(int index) {
        prefs().edit()
                .putInt("tile_color_" + index, tileColors[index])
                .putInt("tile_shape_" + index, tileShapes[index])
                .putInt("tile_texture_" + index, tileTextures[index])
                .apply();
    }

    private void presets() {
        String[] names = {"Aurora glass", "Cyber neon", "Titanium metal", "Minimal matte"};
        new AlertDialog.Builder(this).setTitle("Choose a design preset")
                .setItems(names, (d, which) -> {
                    for (int i = 0; i < TILE_NAMES.length; i++) {
                        tileColors[i] = which == 0 ? new int[]{0xFF287F91, 0xFF4255A5, 0xFF397C79, 0xFF316C83, 0xFF5A579D, 0xFF317C89}[i]
                                : which == 1 ? new int[]{0xFF6327B5, 0xFF176BAA, 0xFFB52D76, 0xFF147B79, 0xFF7840B5, 0xFF23649B}[i]
                                : which == 2 ? new int[]{0xFF566170, 0xFF707B88, 0xFF48515D, 0xFF7B8490, 0xFF4B5563, 0xFF657080}[i]
                                : new int[]{0xFF30313A, 0xFF373943, 0xFF2B3038, 0xFF3B3D46, 0xFF30343C, 0xFF383A43}[i];
                        tileShapes[i] = which == 1 ? 0 : 2;
                        tileTextures[i] = which;
                        saveTile(i);
                    }
                    renderTiles();
                }).show();
    }

    private void resetDesign() {
        new AlertDialog.Builder(this).setTitle("Reset all tile designs?")
                .setMessage("All six tiles will return to the default purple glass style.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Reset", (d, w) -> {
                    for (int i = 0; i < TILE_NAMES.length; i++) {
                        tileColors[i] = PALETTE[0];
                        tileShapes[i] = 0;
                        tileTextures[i] = 0;
                        saveTile(i);
                    }
                    renderTiles();
                }).show();
    }

    private static class TileTextureDrawable extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int baseColor;
        private final int shape;
        private final int texture;

        TileTextureDrawable(int color, int shape, int texture) {
            baseColor = color;
            this.shape = shape;
            this.texture = texture;
        }

        @Override
        public void draw(Canvas canvas) {
            android.graphics.Rect b = getBounds();
            RectF r = new RectF(b);
            float radius = shape == 1 ? Math.min(r.width(), r.height()) / 2f
                    : shape == 2 ? dpStatic(8) : shape == 3 ? r.height() / 2f : dpStatic(24);
            int light = blend(baseColor, Color.WHITE, 0.30f);
            int dark = blend(baseColor, Color.BLACK, 0.22f);

            if (texture == 4 || texture == 0 || texture == 1) {
                paint.setShader(new LinearGradient(r.left, r.top, r.right, r.bottom,
                        new int[]{light, baseColor, dark}, null, Shader.TileMode.CLAMP));
            } else {
                paint.setShader(null);
                paint.setColor(baseColor);
            }
            canvas.drawRoundRect(r, radius, radius, paint);
            paint.setShader(null);

            if (texture == 0) { // Glass: translucent highlight and fine border
                paint.setColor(0x26FFFFFF);
                canvas.drawRoundRect(new RectF(r.left + 2, r.top + 2, r.right - 2,
                        r.top + r.height() * 0.43f), radius, radius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dpStatic(1));
                paint.setColor(0x66FFFFFF);
                canvas.drawRoundRect(r, radius, radius, paint);
                paint.setStyle(Paint.Style.FILL);
            } else if (texture == 1) { // Brushed metal
                paint.setStrokeWidth(dpStatic(1));
                paint.setColor(0x22FFFFFF);
                for (float y = r.top + 8; y < r.bottom; y += 7) canvas.drawLine(r.left + 8, y, r.right - 8, y, paint);
                paint.setColor(0x33000000);
                canvas.drawRoundRect(r, radius, radius, strokePaint(paint, dpStatic(1)));
            } else if (texture == 2) { // Neon
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dpStatic(2));
                paint.setColor(0xCCFFFFFF);
                canvas.drawRoundRect(new RectF(r.left + 3, r.top + 3, r.right - 3, r.bottom - 3),
                        Math.max(4, radius - 3), Math.max(4, radius - 3), paint);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0x22FFFFFF);
                canvas.drawRoundRect(r, radius, radius, paint);
            } else if (texture == 3) { // Carbon weave
                paint.setColor(0x1EFFFFFF);
                paint.setStrokeWidth(dpStatic(2));
                for (float x = r.left + 7; x < r.right; x += 12) {
                    canvas.drawLine(x, r.top + 4, x, r.bottom - 4, paint);
                }
                for (float y = r.top + 7; y < r.bottom; y += 12) {
                    canvas.drawLine(r.left + 4, y, r.right - 4, y, paint);
                }
                paint.setColor(0x18000000);
                canvas.drawRoundRect(r, radius, radius, paint);
            } else if (texture == 5) { // Matte
                paint.setColor(0x10000000);
                canvas.drawRoundRect(r, radius, radius, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(dpStatic(1));
                paint.setColor(0x30FFFFFF);
                canvas.drawRoundRect(r, radius, radius, paint);
                paint.setStyle(Paint.Style.FILL);
            }
        }

        private Paint strokePaint(Paint p, float width) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(width);
            return p;
        }

        private static int dpStatic(float value) { return (int) (value * 1.0f + 0.5f); }

        private static int blend(int a, int b, float ratio) {
            float inverse = 1f - ratio;
            return Color.rgb(
                    Math.round(Color.red(a) * inverse + Color.red(b) * ratio),
                    Math.round(Color.green(a) * inverse + Color.green(b) * ratio),
                    Math.round(Color.blue(a) * inverse + Color.blue(b) * ratio));
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(android.graphics.ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return android.graphics.PixelFormat.TRANSLUCENT; }
    }
}
