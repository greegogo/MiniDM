package com.controller.minidm;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.controller.lib.DmSdk;
import com.controller.lib.OnCustomDirectiveListener;
import com.controller.lib.constants.Constants;
import com.controller.lib.constants.PlayType;
import com.controller.lib.entity.FileInfoEntity;
import com.controller.lib.liblog.Timber;
import com.controller.minidm.model.CustomizeMediaDataEntity;
import com.controller.minidm.model.MediaDataEntity;
import com.controller.minidm.view.CustomExoPlayerView;
import com.controller.minidm.view.CustomImageView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.NotNull;
import org.json.JSONArray;
import org.json.JSONException;

/**
 * @author : GeRui
 * date   : 2025/8/22 16:14
 * desc   :
 * version: 1.0
 */
public class MainActivity extends AppCompatActivity {
  private  static final String TAG="MainActivity";
  private  FrameLayout container;

  private List<CustomExoPlayerView> playVideoViews = new ArrayList<>();

  private List<CustomImageView> playImageViews = new ArrayList<>();

  private  DisplayMetrics metrics;

  private SystemPowerUtils systemPowerUtils;

  @Override
  protected void onCreate(@Nullable Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_player);
    container=findViewById(R.id.player_container);
    // 检查基础权限
    //PermissionManager.checkAndRequestPermissions(this);

    // 检查并请求特殊存储权限（如果需要）
    //if (!PermissionManager.hasManageExternalStoragePermission(this)) {
    //  PermissionManager.requestManageExternalStoragePermission(this);
    //}else{
    //
    //}
    systemPowerUtils=new SystemPowerUtils(this);
    initData();
  }

  @Override protected void onStart() {
    super.onStart();

  }

  @Override protected void onResume() {
    super.onResume();

  }

  @Override protected void onPause() {
    super.onPause();
    pausePlayerVideo();
  }

  @Override protected void onStop() {
    super.onStop();
    releasePlayerVideo();
  }

  @Override protected void onDestroy() {
    super.onDestroy();
  }

  @Override
  public void onRequestPermissionsResult(int requestCode,
      @NonNull String[] permissions,
      @NonNull int[] grantResults) {
    super.onRequestPermissionsResult(requestCode, permissions, grantResults);

    if (requestCode == PermissionManager.PERMISSION_REQUEST_CODE) {
      if (PermissionManager.isAllPermissionsGranted(grantResults)) {
        Toast.makeText(this, "所有权限已授予", Toast.LENGTH_SHORT).show();
        // 执行需要权限的操作
        performActionsRequiringPermissions();
      } else {
        Toast.makeText(this, "部分权限被拒绝，可能影响功能使用", Toast.LENGTH_SHORT).show();
        // 检查是否需要显示权限解释
        for (String permission : permissions) {
          if (!PermissionManager.shouldShowPermissionRationale(this, permission)) {
            // 用户选择了"不再询问"，引导至设置页面
            PermissionManager.goToAppSettings(this);
            break;
          }
        }
      }
    }
  }

  @Override
  protected void onActivityResult(int requestCode, int resultCode, Intent data) {
    super.onActivityResult(requestCode, resultCode, data);
    if (requestCode == PermissionManager.MANAGE_STORAGE_REQUEST_CODE) {
      if (PermissionManager.hasManageExternalStoragePermission(this)) {
        Toast.makeText(this, "已获得完整存储访问权限", Toast.LENGTH_SHORT).show();
      } else {
        Toast.makeText(this, "完整存储访问权限被拒绝", Toast.LENGTH_SHORT).show();
      }
    }
  }

  private void performActionsRequiringPermissions() {
    initData();
  }



  private void addVideoPlayer(String url, int x, int y, int width, int height) {
    Log.d(TAG, "addVideoPlayer url:"  +url+",x:"+x+",y"+y+",width:"+width+",height:"+height);
    CustomExoPlayerView playerView = new CustomExoPlayerView(this);
    playerView.playVideoData(url);
    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
    params.leftMargin = x;
    params.topMargin = y;
    container.addView(playerView, params);
    // 存储引用以便管理
    playVideoViews.add(playerView);
  }

  private void addImagePlayer(String url, int x, int y, int width, int height) {
    Log.d(TAG, "addImagePlayer url:"  +url+",x:"+x+",y"+y+",width:"+width+",height:"+height);
    CustomImageView customImageView = new CustomImageView(this);
    customImageView.playImageData(url);
    FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(width, height);
    params.leftMargin = x;
    params.topMargin = y;
    container.addView(customImageView, params);
    // 存储引用以便管理
    playImageViews.add(customImageView);
  }


  private void initData(){
    Timber.d("performActionsRequiringPermissions: init sdk");

    // 执行需要权限的操作
    DmSdk.INSTANCE.setCustomDirectiveListener(new OnCustomDirectiveListener(){
      @Override
      public void downloadBatchFiles(@NonNull ArrayList<FileInfoEntity> fileInfoEntityList) {
        Timber.d("downloadBatchFiles: size:"+fileInfoEntityList.size());
        List<FileInfoEntity> mediumList = fileInfoEntityList.stream()
            .filter(mediaInfo ->!TextUtils.equals(mediaInfo.getType(),Constants.SET_DOWNLOAD_FILE) )
            .collect(Collectors.toList());
         if(mediumList.isEmpty()){
           return;
         }
        removeAllMediaPlayer();
        for(FileInfoEntity infoEntity:fileInfoEntityList){
          Timber.d("downloadBatchFiles: url:"+infoEntity.getPath()+",type:"+infoEntity.getType()+",customDirectiveContent:"+infoEntity.getCustomDirectiveContent());
          playerMediaFiles(infoEntity.getPath(),infoEntity.getCustomDirectiveContent(),infoEntity.getType());
        }
      }

      @Override public void onFirmwareUpgrade(@NonNull String filePath, @NonNull String md5,
          @NonNull String firmwareVersion) {
        Log.d(TAG, "onFirmwareUpgrade: " + filePath+",firmwareVersion:"+firmwareVersion+",md5:"+md5);
        Toast.makeText(MainActivity.this, "固件包下载完成 版本："+firmwareVersion+",路径："+filePath, Toast.LENGTH_LONG).show();
      }
      @Override public void onRestartDevice(@NonNull String command) {
        Log.d(TAG, "onRestartDevice: "+ command);
        Toast.makeText(MainActivity.this, "重启", Toast.LENGTH_LONG).show();
        systemPowerUtils.reboot();
      }

      @Override public void onShutDownDevice(@NonNull String command) {
        Log.d(TAG, "onShutDownDevice: "+ command);
        //Toast.makeText(MainActivity.this, "关机", Toast.LENGTH_LONG).show();
        systemPowerUtils.shutdown(MainActivity.this);
      }

      @Override public void onCustomDirective(@NonNull String command) {
        Log.d(TAG, "onCustomDirective: "+ command);
          analysisCustomizeData(command);
      }
    });

    metrics = new DisplayMetrics();
    getWindowManager().getDefaultDisplay().getMetrics(metrics);
  }

  /**
   * 解析自定义消息
   * */
  private  void analysisCustomizeData(String customizeJson){
    try {
      JSONArray jsonArr= (new JSONArray(customizeJson));
      Timber.d("BootRequestService: 解析BatchFileList JSONArray: %s",jsonArr);
      // 定义要解析的类型（MediaValueEntity数组）
      Type type = new TypeToken<CustomizeMediaDataEntity[]>() {}.getType();
      // 解析JSON为MediaValueEntity数组
      CustomizeMediaDataEntity[] mediaValueList = new Gson().fromJson(customizeJson, type);
      if(mediaValueList!=null&&mediaValueList.length>0){
        for(CustomizeMediaDataEntity data:mediaValueList){
          Timber.d("BootRequestService: 解析BatchFileList MediaValueEntity: %s",new Gson().toJson(mediaValueList));
          if(TextUtils.equals(data.getType(),PlayType.VIDEO.getType())){
            addVideoPlayer(data.getUrl(),data.getCoordinateX(),data.getCoordinateY(),data.getWidth(),data.getHeight());
          }else if(TextUtils.equals(data.getType(),PlayType.IMAGE.getType())){
            addImagePlayer(data.getUrl(),data.getCoordinateX(),data.getCoordinateY(),data.getWidth(),data.getHeight());
          }
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
      //异常时，直接当字符串处理
      Log.d(TAG, "Received custom directive: " + customizeJson);
      Toast.makeText(MainActivity.this, "自定义命令值:"+customizeJson, Toast.LENGTH_LONG).show();
    }

  }
  /**
   * 播放媒体（图片及视频）
   * */
  private  void  playerMediaFiles(String url,String customizeJson,String type){
    MediaDataEntity mediaDataEntity=null;
    if(TextUtils.isEmpty(url)){
      return;
    }
    try {
      mediaDataEntity = new Gson().fromJson(customizeJson, MediaDataEntity.class);
    }catch (Exception e){
      e.printStackTrace();
    }
    if(mediaDataEntity==null){
      mediaDataEntity=new MediaDataEntity(0,0,metrics.heightPixels,metrics.widthPixels);
    }
    Log.d(TAG, "playerMediaFiles: "+new Gson().toJson(mediaDataEntity));
    if(TextUtils.equals(type,PlayType.VIDEO.getType())){
      addVideoPlayer(url,mediaDataEntity.getCoordinateX(),mediaDataEntity.getCoordinateY(),mediaDataEntity.getWidth(),mediaDataEntity.getHeight());
    }else if(TextUtils.equals(type,PlayType.IMAGE.getType())){
      addImagePlayer(url,mediaDataEntity.getCoordinateX(),mediaDataEntity.getCoordinateY(),mediaDataEntity.getWidth(),mediaDataEntity.getHeight());
    }
  }


  private  void pausePlayerVideo(){
    if(playVideoViews!=null&&playVideoViews.size()>0){
      for(CustomExoPlayerView playerView:playVideoViews){
        if(playerView!=null){
          playerView.pausePlayback();
        }
      }
    }
  }
  private  void releasePlayerVideo(){
    if(playVideoViews!=null&&playVideoViews.size()>0){
      for(CustomExoPlayerView playerView:playVideoViews){
        if(playerView!=null){
          playerView.releasePlayer();
        }
      }
    }
  }

  private  void  removeAllMediaPlayer(){
    if(playVideoViews!=null&& !playVideoViews.isEmpty()){
      for(CustomExoPlayerView playerView:playVideoViews){
        if (playerView != null) {
          container.removeView(playerView);
          playerView.pausePlayback();
          playerView.releasePlayer();
        }
      }
      playVideoViews.clear();
    }
    if(playImageViews!=null&& !playImageViews.isEmpty()){
      for(CustomImageView playerView:playImageViews){
        if (playerView != null) {
          container.removeView(playerView);
        }
      }
      playImageViews.clear();
    }
  }
}