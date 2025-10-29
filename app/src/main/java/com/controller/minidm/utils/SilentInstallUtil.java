package com.controller.minidm.utils;


import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStreamReader;
/**
 * @author : GeRui
 * date   : 2025/8/25 11:45
 * desc   :
 * version: 1.0
 */
public class SilentInstallUtil {

  private static final String TAG = "SilentInstallUtil";

  /**
   * 尝试静默安装，如果失败则回退到普通安装
   */
  public static void installApk(Context context, String apkPath) {
    if (silentInstall(context, apkPath)) {
      Log.d(TAG, "静默安装成功");
    } else {
      Log.w(TAG, "静默安装失败，使用普通安装");
      normalInstall(context, apkPath);
    }
  }

  /**
   * 静默安装 - 主要适用于root设备
   */
  public static boolean silentInstall(Context context, String apkPath) {
    return executeRootCommand("pm install -r " + apkPath);
  }

  /**
   * 使用root权限执行命令
   */
  private static boolean executeRootCommand(String command) {
    Process process = null;
    DataOutputStream os = null;
    BufferedReader reader = null;

    try {
      process = Runtime.getRuntime().exec("su");
      os = new DataOutputStream(process.getOutputStream());
      reader = new BufferedReader(new InputStreamReader(process.getInputStream()));

      os.writeBytes(command + "\n");
      os.writeBytes("exit\n");
      os.flush();

      int result = process.waitFor();
      Log.d(TAG, "Root command result: " + result);
      return result == 0;

    } catch (Exception e) {
      Log.e(TAG, "Root command execution failed: " + e.getMessage());
      return false;
    } finally {
      try {
        if (os != null) os.close();
        if (reader != null) reader.close();
        if (process != null) process.destroy();
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
  }

  /**
   * 普通安装（需要用户交互）
   */
  public static void normalInstall(Context context, String apkPath) {
    try {
      File file = new File(apkPath);
      if (!file.exists()) {
        Log.e(TAG, "APK file not found: " + apkPath);
        Toast.makeText(context, "APK文件不存在", Toast.LENGTH_SHORT).show();
        return;
      }

      Intent intent = new Intent(Intent.ACTION_VIEW);
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
        // Android 7.0及以上需要使用FileProvider
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        Uri apkUri = FileProvider.getUriForFile(context,
            context.getPackageName() + ".fileprovider", file);
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive");
      } else {
        // Android 7.0以下直接使用file:// URI
        intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive");
      }

      context.startActivity(intent);
      Log.d(TAG, "Starting normal installation");

    } catch (Exception e) {
      Log.e(TAG, "Normal install failed: " + e.getMessage());
      e.printStackTrace();
      Toast.makeText(context, "安装失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
    }
  }

  /**
   * 检查设备是否已root
   */
  public static boolean isDeviceRooted() {
    // 检查su文件是否存在
    String[] paths = {"/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su"};
    for (String path : paths) {
      if (new File(path).exists()) {
        return true;
      }
    }

    // 检查build tags
    String buildTags = android.os.Build.TAGS;
    if (buildTags != null && buildTags.contains("test-keys")) {
      return true;
    }

    return false;
  }

  /**
   * 检查root权限是否可用
   */
  public static boolean isRootPermissionAvailable() {
    return executeRootCommand("echo test");
  }
}