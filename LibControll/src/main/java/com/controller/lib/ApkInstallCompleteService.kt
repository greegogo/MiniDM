package com.controller.lib

import android.app.Service
import android.content.Intent
import android.os.IBinder
import com.controller.lib.liblog.Timber

/**
 *    @author : GeRui
 *    date   : 2025/7/3 10:08
 *    desc   :
 *    version: 1.0
 */
class ApkInstallCompleteService : Service() {

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    Timber.d("ApkInstallCompleteService started")
    stopSelf()
    return START_NOT_STICKY
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    super.onDestroy()

  }
}