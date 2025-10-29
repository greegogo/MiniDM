package com.controller.minidm;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;
import java.util.List;

/**
 * @author : GeRui
 * date   : 2025/8/12 18:36
 * desc   :
 * version: 1.0
 */

public class PermissionManager {
  // 权限请求码
  public static final int PERMISSION_REQUEST_CODE = 100;
  public static final int MANAGE_STORAGE_REQUEST_CODE = 200;

  // 基础危险权限（适用于所有版本）
  //private static final String[] BASE_PERMISSIONS = {
  //    android.Manifest.permission.READ_PHONE_STATE,
  //    android.Manifest.permission.REQUEST_INSTALL_PACKAGES
  //};

  // Android 13以下的存储权限
  private static final String[] STORAGE_PERMISSIONS_PRE_TIRAMISU = {
      android.Manifest.permission.READ_EXTERNAL_STORAGE,
      android.Manifest.permission.WRITE_EXTERNAL_STORAGE
  };

  // Android 13及以上的媒体权限
  private static final String[] MEDIA_PERMISSIONS_TIRAMISU = {
      android.Manifest.permission.READ_MEDIA_IMAGES,
      android.Manifest.permission.READ_MEDIA_VIDEO,
      android.Manifest.permission.READ_MEDIA_AUDIO
  };



  /**
   * 检查并请求所有必要的权限
   * @param activity 上下文Activity
   * @return 所有权限是否已授予
   */
  public static boolean checkAndRequestPermissions(Activity activity) {
    List<String> permissionsToRequest = new ArrayList<>();

    // 添加基础权限
    //for (String permission : BASE_PERMISSIONS) {
    //  if (ContextCompat.checkSelfPermission(activity, permission)
    //      != PackageManager.PERMISSION_GRANTED) {
    //    permissionsToRequest.add(permission);
    //  }
    //}

    // 根据Android版本添加存储/媒体权限
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) { // Android 13+
      for (String permission : MEDIA_PERMISSIONS_TIRAMISU) {
        if (ContextCompat.checkSelfPermission(activity, permission)
            != PackageManager.PERMISSION_GRANTED) {
          permissionsToRequest.add(permission);
        }
      }
    } else { // Android 12及以下
      for (String permission : STORAGE_PERMISSIONS_PRE_TIRAMISU) {
        if (ContextCompat.checkSelfPermission(activity, permission)
            != PackageManager.PERMISSION_GRANTED) {
          permissionsToRequest.add(permission);
        }
      }
    }

    // 请求权限
    if (!permissionsToRequest.isEmpty()) {
      ActivityCompat.requestPermissions(
          activity,
          permissionsToRequest.toArray(new String[0]),
          PERMISSION_REQUEST_CODE
      );
      return false;
    }
    return true;
  }

  /**
   * 检查MANAGE_EXTERNAL_STORAGE特殊权限
   * @param activity 上下文Activity
   * @return 是否拥有权限
   */
  public static boolean hasManageExternalStoragePermission(Activity activity) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      return Environment.isExternalStorageManager();
    }
    return true; // 低于Android 11不需要此权限
  }

  /**
   * 请求MANAGE_EXTERNAL_STORAGE特殊权限
   * @param activity 上下文Activity
   */
  public static void requestManageExternalStoragePermission(Activity activity) {
    try{
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !hasManageExternalStoragePermission(activity)) {
        Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
        intent.setData(Uri.parse("package:" + activity.getPackageName()));
        activity.startActivityForResult(intent, MANAGE_STORAGE_REQUEST_CODE);
      }
    }catch (Exception e){
      e.printStackTrace();
    }

  }

  /**
   * 检查权限是否全部授予
   * @param grantResults 权限请求结果数组
   * @return 是否全部授予
   */
  public static boolean isAllPermissionsGranted(int[] grantResults) {
    for (int result : grantResults) {
      if (result != PackageManager.PERMISSION_GRANTED) {
        return false;
      }
    }
    return true;
  }

  /**
   * 检查是否应该显示权限解释
   * @param activity 上下文Activity
   * @param permission 需要检查的权限
   * @return 是否需要显示解释
   */
  public static boolean shouldShowPermissionRationale(Activity activity, String permission) {
    return ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
  }

  /**
   * 跳转到应用设置页面
   * @param activity 上下文Activity
   */
  public static void goToAppSettings(Activity activity) {
    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
    Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
    intent.setData(uri);
    activity.startActivity(intent);
  }


  // 检查并请求应用列表权限
  private void checkAndRequestAppListPermission(Activity activity) {
    // Android 11及以上需要处理QUERY_ALL_PACKAGES权限
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
      Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
      Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
      intent.setData(uri);
      activity.startActivity(intent);
  }
  }

}

