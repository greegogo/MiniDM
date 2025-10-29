package com.controller.lib.constants;

import android.os.Environment;

/**
 * @author : GeRui
 * date   : 2025/9/4 21:15
 * desc   :
 * version: 1.0
 */
public interface DownloaderPath {
  /**
   * 下载文件存放的目录
   */
  String DOWNLODER_PATH =
      Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getPath() + "/files/";
  /**
   * 下载文件存放的目录
   */
  String DOWNLODER_FILE_PATH = DOWNLODER_PATH + "files/";

  /**
   * 下载视频文件存放的目录
   */
  String DOWNLODER_MOVIES_FILE_PATH = DOWNLODER_PATH + "movies/";

  /**
   * apk文件存放的目录
   */
  String DOWNLODER_APK_FILE_PATH = DOWNLODER_PATH + "apk/";

  /**
   * apk文件存放的目录
   */
  String DOWNLODER_FIRMWARE_FILE_PATH = DOWNLODER_PATH + "firmware/";


  /**
   * 自定义系统广播
   * */
  String CUSTOM_SYSTEM_COMMAND = "com.action.CONTROLLER_COMMAND";
}
