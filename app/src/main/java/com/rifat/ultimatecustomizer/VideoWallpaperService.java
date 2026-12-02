package com.rifat.ultimatecustomizer;
import android.service.wallpaper.WallpaperService;import android.view.SurfaceHolder;import android.media.MediaPlayer;import android.net.Uri;
public class VideoWallpaperService extends WallpaperService{
 public Engine onCreateEngine(){return new VideoEngine();}
 private class VideoEngine extends Engine{private MediaPlayer player;private boolean visible;
  public void onSurfaceCreated(SurfaceHolder h){super.onSurfaceCreated(h);start(h);}public void onSurfaceDestroyed(SurfaceHolder h){stop();super.onSurfaceDestroyed(h);}
  public void onVisibilityChanged(boolean v){visible=v;if(v)start(getSurfaceHolder());else stop();}
  private void start(SurfaceHolder h){stop();String u=getSharedPreferences("video_wallpaper",MODE_PRIVATE).getString("video_uri",null);if(u==null||h==null||(!visible&&!isPreview()))return;try{player=new MediaPlayer();player.setDataSource(VideoWallpaperService.this,Uri.parse(u));player.setSurface(h.getSurface());player.setLooping(true);player.setVolume(0,0);player.setOnPreparedListener(mp->{if(player==mp&&(visible||isPreview()))mp.start();});player.setOnErrorListener((mp,a,b)->{stop();return true;});player.prepareAsync();}catch(Exception e){stop();}}
  private void stop(){if(player!=null){MediaPlayer p=player;player=null;try{p.setOnPreparedListener(null);p.setOnErrorListener(null);p.stop();}catch(Exception ignored){}try{p.reset();p.release();}catch(Exception ignored){}}}
  public void onDestroy(){stop();super.onDestroy();}
 }
}
