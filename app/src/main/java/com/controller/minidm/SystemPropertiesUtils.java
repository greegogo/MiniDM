package com.controller.minidm;


import android.util.Log;
import java.lang.reflect.Method;

/**
 * 反射调用SystemProperties工具类
 * 用于访问Android系统隐藏API：android.os.SystemProperties
 */
public class SystemPropertiesUtils {
  private static final String TAG = "SystemPropertiesUtils";
  private static Class<?> sSystemPropertiesClass;

  static {
    try {
      // 加载SystemProperties类
      sSystemPropertiesClass = Class.forName("android.os.SystemProperties");
    } catch (ClassNotFoundException e) {
      Log.e(TAG, "SystemProperties class not found", e);
    }
  }

  /**
   * 获取系统属性值
   * @param key 属性键名
   * @param defaultValue 默认值
   * @return 属性值，若获取失败返回默认值
   */
  public static String get(String key, String defaultValue) {
    if (sSystemPropertiesClass == null) {
      return defaultValue;
    }

    try {
      // 调用 SystemProperties.get(String key, String def) 方法
      Method getMethod = sSystemPropertiesClass.getMethod("get", String.class, String.class);
      return (String) getMethod.invoke(null, key, defaultValue);
    } catch (Exception e) {
      Log.e(TAG, "Failed to get property: " + key, e);
      return defaultValue;
    }
  }

  /**
   * 设置系统属性值（需系统权限）
   * @param key 属性键名
   * @param value 属性值
   * @return 是否设置成功
   */
  public static boolean set(String key, String value) {
    if (sSystemPropertiesClass == null) {
      return false;
    }

    try {
      // 调用 SystemProperties.set(String key, String value) 方法
      Method setMethod = sSystemPropertiesClass.getMethod("set", String.class, String.class);
      setMethod.invoke(null, key, value);
      return true;
    } catch (Exception e) {
      Log.e(TAG, "Failed to set property: " + key, e);
      return false;
    }
  }
}
