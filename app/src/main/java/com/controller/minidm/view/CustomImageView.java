package com.controller.minidm.view;
import android.content.Context;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;
import com.bumptech.glide.request.RequestOptions;

/**
 * @author : GeRui
 * date   : 2025/8/22 16:37
 * desc   :
 * version: 1.0
 */
public class CustomImageView extends androidx.appcompat.widget.AppCompatImageView {
  private  static final String TAG="CustomImageView";
  public CustomImageView(Context context) {
    super(context);
    init();
  }

  public CustomImageView(Context context, AttributeSet attrs) {
    super(context, attrs);
    init();
  }

  public CustomImageView(Context context, AttributeSet attrs, int defStyleAttr) {
    super(context, attrs, defStyleAttr);
    init();
  }
  private  void  init(){
    setScaleType(ScaleType.FIT_CENTER);
  }

   public  void  playImageData(String imageUrl) {
     Log.i(TAG,"Image URL: "+ imageUrl);
      if (TextUtils.isEmpty(imageUrl)) {
        return;
      }
     loadWallpaperImage(imageUrl);
    }

  /**
   * 加载图片
   */
  private void loadWallpaperImage(String imageUrl) {
      if (!TextUtils.isEmpty(imageUrl)) {
        Glide.with(this)
            .applyDefaultRequestOptions(new RequestOptions()
                .fitCenter())
            .applyDefaultRequestOptions(RequestOptions.diskCacheStrategyOf(DiskCacheStrategy.ALL))
            .load(imageUrl)
            // 淡入淡出效果
            .transition(DrawableTransitionOptions.withCrossFade())
            .into(this);
      }
    }
}
