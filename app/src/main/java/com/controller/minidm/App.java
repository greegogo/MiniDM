package com.controller.minidm;

import androidx.multidex.MultiDexApplication;
import com.controller.lib.DmSdk;
import com.controller.lib.download.OKDownloadHelper;

/**
 * @author : GeRui
 * date   : 2025/6/6 16:14
 * desc   :
 * version: 1.0
 */
public class App extends MultiDexApplication {
  public  static  boolean isInit=false;
  @Override
  public void onCreate() {
    super.onCreate();
    //初始化
    // 初始化SDK,第一次动态申请权限时，请在申请权限后使用,申请权限后建议放到Application初始化
    //DmSdk.INSTANCE.init(this,  "04:05:DD:60:DD:82","HHTChannel");
    DmSdk.INSTANCE.init(this,  "","HHTChannel");
  }

}
