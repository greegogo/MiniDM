package com.controller.lib.upgrade

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller.Session
import android.content.pm.PackageInstaller.SessionParams
import android.net.Uri
import android.os.Build
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.os.Environment
import android.text.TextUtils
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.controller.lib.ApkInstallCompleteService
import com.controller.lib.BootRequestService
import com.controller.lib.DmSdk
import com.controller.lib.liblog.Timber
import com.controller.lib.utils.FileUtils.Companion.isFileExists
import com.controller.lib.utils.SystemSignatureChecker
import java.io.File
import java.io.FileInputStream
import java.io.IOException

/**
 * @author Administrator
 */
 object InstallHelper {
  private const val DOWNLOAD_DIR = "apps"

  val downloadDir: File
    /**
     * 下载应用存储路径
     */
    get() = File(
      Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
      DOWNLOAD_DIR
    )

  /**
   * 替换空格
   */
  fun replaceTrim(text: String): String? {
    if (!TextUtils.isEmpty(text)) {
      return text.trim { it <= ' ' }
    }
    return text
  }
   /**
    * 安装apk
    * */
  fun installApk(context: Context,filePath: String,packageName:String) {
    val systemSignedApp = SystemSignatureChecker.isSystemSignedApp(context)
    Timber.d("installApk_%s",systemSignedApp)
    if(systemSignedApp){
      installApkPackage(context,filePath,packageName)
    }else{
      normalInstall(context,filePath)
    }
  }

  /**
   * 安装apk
   */
  fun installApkPackage(context: Context, filePath: String?,packageName:String) {
    Timber.d("installApkPackage filePath: %s", filePath)
    if (!isFileExists(filePath)) {
      Timber.d("installApkPackage file not exists: %s", filePath)
      return
    }
    var session: Session? = null
    try {
      val packageInstaller = context.packageManager.packageInstaller
      val params =
        SessionParams(SessionParams.MODE_FULL_INSTALL)
      val sessionId = packageInstaller.createSession(params)
      Timber.i("installApk_%s", sessionId)
      session = packageInstaller.openSession(sessionId)
      addApkToInstallSession(filePath, session)
      val intent = Intent(context, ApkInstallReceive::class.java)
      intent.putExtra("installPackage", packageName)
      intent.setAction(ApkInstallReceive.PACKAGE_INSTALLED_ACTION)
      intent.setPackage(context.packageName)
      intent.setData(Uri.parse(filePath))
      val pendingIntent = PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_MUTABLE)
      session.commit(pendingIntent.intentSender)
    } catch (e: IOException) {
      Timber.i("installApk IOException")
      e.printStackTrace()
    } catch (e: RuntimeException) {
      Timber.i("installApk RuntimeException")
      session?.abandon()
      e.printStackTrace()
    }
    Timber.i("install Apk finish")
  }

  fun addApkToInstallSession(filePath: String?, session: Session) {
    try {
      val packageInSession = session.openWrite("package", 0, -1)
      val input = FileInputStream(filePath)
      if (input != null) {
        Timber.i("input.available:_%s ", input.available())
        val buffer = ByteArray(16384)
        var n: Int
        while ((input.read(buffer).also { n = it }) >= 0) {
          packageInSession.write(buffer, 0, n)
        }
      } else {
        Timber.i("addApkToInstallSession failed")
      }
      packageInSession.close() //need to close this stream
      input.close() //need to close this stream
    } catch (e: Exception) {
      Timber.e("addApkToInstallSession failed2 _%s", e)
    }
  }

  /**
   * 重启应用
   *
   * @param delayTime 重启等待时间
   */
  fun restartApp(context: Context, delayTime: Long) {
    try {
//      val intent = context.packageManager
//        .getLaunchIntentForPackage(context.packageName)
//      val restartIntent =
//        PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_MUTABLE)
//      val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
//      mgr[AlarmManager.RTC, System.currentTimeMillis() + delayTime] = restartIntent
//      System.exit(0)
//      //android.os.Process.killProcess(android.os.Process.myPid());
      if(DmSdk.isMetaData){
        val bootRequestService = Intent(context, BootRequestService::class.java)
        context.stopService(bootRequestService)
        val alarmManager=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent:Intent=Intent(context, ApkInstallCompleteService::class.java)
        intent.action = "android.intent.action.BootRequestService"
        val pendingIntent =
          PendingIntent.getService(context, 0, intent, PendingIntent.FLAG_MUTABLE)
        val triggerTime =  System.currentTimeMillis() + delayTime
        alarmManager[AlarmManager.RTC_WAKEUP, triggerTime] = pendingIntent
      }else{
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val restartIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_MUTABLE)
        val mgr = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        mgr[AlarmManager.RTC, System.currentTimeMillis() + delayTime] = restartIntent
      }
      android.os.Process.killProcess(android.os.Process.myPid())
    } catch (e: Exception) {
      throw RuntimeException(e)
    }
  }

  /**
   * 普通安装（需要用户交互）
   */
  fun normalInstall(context: Context, apkPath: String) {
    Timber.d("Normal install APK: $apkPath")
    try {
      val file = File(apkPath)
      if (!file.exists()) {
        Timber.e( "APK file not found: $apkPath")
        Toast.makeText(context, "APK文件不存在", Toast.LENGTH_SHORT).show()
        return
      }

      val intent = Intent(Intent.ACTION_VIEW)
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

      if (VERSION.SDK_INT >= VERSION_CODES.N) {
        // Android 7.0及以上需要使用FileProvider
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val apkUri = FileProvider.getUriForFile(
          context,
          context.packageName + ".fileprovider", file
        )
        intent.setDataAndType(apkUri, "application/vnd.android.package-archive")
      } else {
        // Android 7.0以下直接使用file:// URI
        intent.setDataAndType(Uri.fromFile(file), "application/vnd.android.package-archive")
      }
      context.startActivity(intent)
      Timber.d("Starting normal installation")
    } catch (e: java.lang.Exception) {
      Timber.d("Normal install failed: " + e.message)
      e.printStackTrace()
      Toast.makeText(context, "安装失败: " + e.message, Toast.LENGTH_SHORT).show()
    }
  }

  /**
   * 检查设备是否已root
   */
  fun isDeviceRooted(): Boolean {
    // 检查su文件是否存在
    val paths = arrayOf("/system/bin/su", "/system/xbin/su", "/sbin/su", "/su/bin/su")
    for (path in paths) {
      if (File(path).exists()) {
        return true
      }
    }
    // 检查build tags
    val buildTags = Build.TAGS
    if (buildTags != null && buildTags.contains("test-keys")) {
      return true
    }
    return false
  }
}
