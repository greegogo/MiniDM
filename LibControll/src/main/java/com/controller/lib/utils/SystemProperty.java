package com.controller.lib.utils;

import android.annotation.SuppressLint;
import android.util.Log;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 系统属性-工具类.
 *
 * @author Peak.Qi.
 */
@SuppressLint("PrivateApi") public class SystemProperty {
  private final static String CLASSNAME = "android.os.SystemProperties";
  private static Class<?> sSystemProperties;
  private static Method sGet;
  private static Method sSet;

  private static String TAG = "SystemProperty";

  static {
    try {
      sSystemProperties = Class.forName(CLASSNAME);
      sGet = sSystemProperties.getDeclaredMethod("get", String.class, String.class);
      sSet = sSystemProperties.getDeclaredMethod("set", String.class, String.class);
    } catch (Exception e) {
      e.printStackTrace();
      Log.e(TAG, e.getMessage());
    }
  }

  /**
   * 获取系统属性.
   *
   * @param name 属性名称.
   */
  public static String getProperty(String name) {
    return getProperty(name, null);
  }

  /**
   * 获取系统属性.
   *
   * @param name 属性名称.
   * @param def 属性值.
   */
  public static String getProperty(String name, String def) {
    try {
      Log.i(TAG, String.format("getProperty_%s,%s", name, def));
      return (String) sGet.invoke(sSystemProperties, name, def);
    } catch (IllegalAccessException | InvocationTargetException e) {
      e.printStackTrace();
    }
    return "";
  }

  /**
   * 设置系统属性.
   */
  public static void setProperty(String name, String value) {
    try {
      Log.i(TAG,String.format("setProperty_%s,%s", name, value));
      sSet.invoke(sSystemProperties, name, value);
    } catch (IllegalAccessException | InvocationTargetException e) {
      e.printStackTrace();
    }
  }

  /**
   * 触发系统属性变化通知.
   */
  public static void reportSysPropChanged() {
    try {
      Method addChangeCallback = sSystemProperties.getDeclaredMethod("reportSyspropChanged");
      addChangeCallback.invoke(sSystemProperties);
      Log.i(TAG,"reportSysPropChanged");
    } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
      e.printStackTrace();
    }
  }

  /**
   * 添加属性监听.
   *
   * @param callback 监听回调.
   * ps:如果需要监听回调，调用属性后需调用SystemPropPoker.getInstance().poke();
   */
  public static void addChangeCallback(Runnable callback) {
    try {
      Method addChangeCallback = sSystemProperties.getDeclaredMethod("addChangeCallback", Runnable.class);
      addChangeCallback.invoke(sSystemProperties, callback);
      Log.i(TAG,String.format("addChangeCallback_%s", callback));
    } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
      e.printStackTrace();
    }
  }
}
