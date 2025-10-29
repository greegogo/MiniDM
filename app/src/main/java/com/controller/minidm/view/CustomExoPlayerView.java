package com.controller.minidm.view;

import android.content.Context;
import android.net.Uri;
import android.text.TextUtils;
import android.util.AttributeSet;
import androidx.annotation.NonNull;
import com.controller.lib.liblog.Timber;
import com.controller.lib.utils.FileUtils;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.ui.PlayerView;
import java.io.File;
import static com.google.android.exoplayer2.ui.AspectRatioFrameLayout.RESIZE_MODE_FILL;

/**
 * @author : GeRui
 * date   : 2025/8/22 16:21
 * desc   :
 * version: 1.0
 */
public class CustomExoPlayerView extends PlayerView {
  private  Context context;

  private ExoPlayer player;
  public CustomExoPlayerView(Context context) {
    super(context);
    init(context);
  }

  public CustomExoPlayerView(Context context, AttributeSet attrs) {
    super(context, attrs);
    init(context);
  }

  private void init(Context context) {
    this.context=context;
    setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING);
    setUseController(true);
    setShowShuffleButton(true);
    setResizeMode(RESIZE_MODE_FILL);
  }

  public void playVideoData(String videoUrl) {
    Timber.i("Image URL: %s", videoUrl);
    if (TextUtils.isEmpty(videoUrl)) {
      return;
    }
    initializePlayer();
    setVideoMediaItem(videoUrl);
    startPlayback();
  }

  private void initializePlayer() {
    player = new ExoPlayer.Builder(context).build();
    setPlayer(player);
    // 设置媒体项并播放
    player.addListener(new Player.Listener() {
      @Override
      public void onPlayerError(@NonNull PlaybackException error) {
        // 处理错误
        Timber.e("ExoPlayer Error: %s", error.getMessage());
      }
    });
  }


  /**
   * 替换视频，有新的视频URL时调用此方法。
   */
  private void setVideoMediaItem(String videoUrl) {
    if (TextUtils.isEmpty(videoUrl)) {
      Timber.e("Video URL is empty or null.");
      return;
    }
    MediaItem newMediaItem;
    if(FileUtils.Companion.isValidPathFormat(videoUrl)){
      newMediaItem = MediaItem.fromUri(Uri.fromFile(new File(videoUrl)));
      Timber.d("Creating MediaItem from file: %s", videoUrl);
    }else{
      newMediaItem = MediaItem.fromUri(videoUrl);
      Timber.d("Creating MediaItem from URL: %s", videoUrl);
    }

    // 替换视频（保留当前播放状态）
    player.setMediaItem(newMediaItem, false);
    player.prepare();
    // 或者使用平滑切换（需要提前准备多个视频）
    // player.seekToDefaultPosition(1); // 切换到下一个视频
    player.setPlayWhenReady(true);
    // 设置循环模式为全部循环（REPEAT_MODE_ALL）
    player.setRepeatMode(Player.REPEAT_MODE_ONE);
  }


  public void startPlayback() {
    if (player != null) {
      player.play();
    }
  }

  public void pausePlayback() {
    if (player != null) {
      player.pause();
    }
  }

  public void releasePlayer() {
    if (player != null) {
      player.release();
      player = null;
    }
  }
}