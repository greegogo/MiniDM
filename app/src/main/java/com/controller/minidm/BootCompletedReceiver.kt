package com.controller.minidm
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.controller.lib.liblog.Timber
/**
 *    @author : GeRui
 *    date   : 2025/10/27 15:21
 *    desc   :
 *    version: 1.0
 */

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent?) {
    if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
      Timber.d("Boot completed received, starting BootRequestService")
            val serviceIntent = Intent(context, MainActivity::class.java)
            serviceIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(serviceIntent)
    }
  }
}