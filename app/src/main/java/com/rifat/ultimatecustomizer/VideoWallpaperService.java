package com.rifat.ultimatecustomizer;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.media.MediaPlayer;
import android.net.Uri;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.io.IOException;

public class VideoWallpaperService extends WallpaperService {
    @Override public Engine onCreateEngine() { return new VideoEngine(); }
    private class VideoEngine extends Engine {
        private MediaPlayer player;
        private boolean visible;
        private final SharedPreferences prefs = getSharedPreferences("video_wallpaper", MODE_PRIVATE);
        @Override public void onSurfaceCreated(SurfaceHolder holder) { super.onSurfaceCreated(holder); startVideo(holder); }
        @Override public void onSurfaceDestroyed(SurfaceHolder holder) { stopVideo(); super.onSurfaceDestroyed(holder); }
        @Override public void onVisibilityChanged(boolean isVisible) { visible=isVisible; if(isVisible) startVideo(getSurfaceHolder()); else stopVideo(); }
        private void startVideo(SurfaceHolder holder) {
            stopVideo(); if(!visible && !isPreview()) return;
            String saved = getSharedPreferences("RifatPrefs",MODE_PRIVATE).getString("video_uri",null);
            // MainActivity stores the chosen URI in its private preferences; retrieve it using the same app preference file.
            saved = getSharedPreferences("com.rifat.ultimatecustomizer_preferences",MODE_PRIVATE).getString("video_uri",saved);
            if(saved==null) return;
            try {
                player=new MediaPlayer(); player.setDataSource(VideoWallpaperService.this,Uri.parse(saved)); player.setSurface(holder.getSurface()); player.setLooping(true); player.setVolume(0f,0f);
                player.setOnPreparedListener(mp->{ if(visible || isPreview()) mp.start(); }); player.setOnErrorListener((mp,what,extra)->{stopVideo();return true;}); player.prepareAsync();
            } catch(IOException | IllegalArgumentException e) { stopVideo(); }
        }
        private void stopVideo() { if(player!=null) { try { player.setOnPreparedListener(null); player.stop(); } catch(Exception ignored) {} try { player.reset(); player.release(); } catch(Exception ignored) {} player=null; } }
        @Override public void onDestroy() { stopVideo(); super.onDestroy(); }
    }
}
