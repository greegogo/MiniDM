package com.controller.minidm;

/**
 * @author : GeRui
 * date   : 2025/8/25 14:28
 * desc   :
 * version: 1.0
 */
import android.content.Context;
import android.os.PowerManager;

import android.util.Log;
import androidx.annotation.RequiresPermission;

public class SystemPowerUtils {
private  static  final String TAG="SystemPowerUtils";
  private PowerManager mPowerManager;

  public SystemPowerUtils(Context context) {
    this.mPowerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
  }

  /**
   * 重启设备
   * 需系统权限：android.permission.REBOOT
   */
  @RequiresPermission(android.Manifest.permission.REBOOT)
  public void reboot() {
    reboot(null);
  }

  /**
   * 重启设备（带原因）
   * @param reason 重启原因，可为null
   */
  @RequiresPermission(android.Manifest.permission.REBOOT)
  public void reboot(String reason) {
    if (mPowerManager != null) {
      // 方法1：使用PowerManager的reboot方法（推荐）
      mPowerManager.reboot(reason);
    } else {
      // 方法2：通过系统属性和广播（备用方案）

      SystemPropertiesUtils.set("sys.powerctl", "reboot," + (reason != null ? reason : ""));
    }
  }

  /**
   * 重启到Recovery模式
   */
  @RequiresPermission(android.Manifest.permission.REBOOT)
  public void rebootToRecovery() {
    if (mPowerManager != null) {
      mPowerManager.reboot("recovery");
    } else {
      SystemPropertiesUtils.set("sys.powerctl", "reboot,recovery");
    }
  }

  /**
   * 关机
   * 需系统权限：android.permission.SHUTDOWN
   */
  public void shutdown(Context context) {

    try {
      PowerManager powerManager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
      if (powerManager != null) {
        // 使用反射调用shutdown方法
        java.lang.reflect.Method method = powerManager.getClass().getMethod("shutdown",
            boolean.class, String.class, boolean.class);
        method.invoke(powerManager, false, null, false);
        Log.d(TAG, "Shutdown command sent via PowerManager");
      }
    } catch (Exception e) {
      Log.e(TAG, "PowerManager shutdown failed: " + e.getMessage());
      e.printStackTrace();
    }
  }

  /**
   * 关机（带原因）
   * @param reason 关机原因，可为null
   */
  public void shutdown(String reason) {
    try {
      Process process = Runtime.getRuntime().exec(new String[]{"su", "-c", "reboot -p"});
      // reboot -p 为关机命令
      process.waitFor();
    } catch (Exception e) {
      e.printStackTrace();
    }
  }

  /**
   * 强制重启（适用于特殊场景）
   */
  @RequiresPermission(android.Manifest.permission.REBOOT)
  public void forceReboot() {
    SystemPropertiesUtils.set("sys.powerctl", "force-reboot");
  }
}
