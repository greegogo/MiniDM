package com.controller.lib

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.text.TextUtils
import com.controller.lib.constants.Constants
import com.controller.lib.constants.DownloaderPath
import com.controller.lib.constants.PlayType
import com.controller.lib.download.OKDownloadHelper
import com.controller.lib.download.OKDownloadHelper.DownloadListCallback
import com.controller.lib.download.OKDownloadHelper.DownloadListener
import com.controller.lib.entity.DownloadResult
import com.controller.lib.entity.FileInfoEntity
import com.controller.lib.entity.MediaValueEntity
import com.controller.lib.liblog.Timber
import com.controller.lib.upgrade.InstallHelper
import com.controller.lib.utils.EncryptUtils
import com.controller.lib.utils.SystemUtils
import com.liulishuo.okdownload.DownloadTask
import java.io.File

/**
 *    @author : GeRui
 *    date   : 2025/6/6 16:04
 *    desc   : 管理控制属性的类
 *    version: 1.0
 */
class ControllerHelper private constructor(private val context: Context) {

  private var audioManager: AudioManager? = null

  init {
    audioManager = getAudioManager()
  }

  companion object {
    @Volatile
    private var internalInstance: ControllerHelper? = null

    val instance: ControllerHelper
      get() {
        if (internalInstance == null) {
          synchronized(ControllerHelper::class.java) {
            if (internalInstance == null) {
              internalInstance = ControllerHelper(DmSdk.getContext())
            }
          }
        }
        return internalInstance!!
      }
  }

  /**
   * 设置当前媒体音量.
   *
   * @param volume 音量
   */
  fun setStreamVolume(volume: Int) {
    Timber.d("setStreamVolume: $volume")
    audioManager!!.setStreamVolume(AudioManager.STREAM_MUSIC, volume, AudioManager.FLAG_PLAY_SOUND)
  }

  /**
   * 显示图片
   * */
  fun showPictures(wallpaperUrl: String, md5: String) {
    //是否直接加载图片，无需下载可注释掉下载逻辑
//    CoroutineScope(Dispatchers.Main).launch {
//      DmSdk.notifyDownLoadComplete(wallpaperUrl,Constants.SET_SYS_BACKGROUND)
//      val intent = Intent(context, WallpaperImageActivity::class.java)
//      intent.putExtra("image_url", wallpaperUrl)
//      intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
//      context.startActivity(intent)
//    }
    //DmSdk.notifyDownLoadComplete(wallpaperUrl,Constants.SET_SYS_BACKGROUND)
  }

  /**
   * 保存文件
   * */
  fun downLoaderFile(fileUri: String, fileMd5: String, customDirective: String) {
    val fileName = fileUri.substring(fileUri.lastIndexOf("/") + 1)
    Timber.d("saveFile: $fileUri, fileName: $fileName")
    OKDownloadHelper.getInstance()
      .startDownload(
        fileUri,
        DownloaderPath.DOWNLODER_FILE_PATH,
        fileName,
        fileMd5,
        object : DownloadListener {
          override fun onDownloadFinish(file: File?, task: DownloadTask?) {
            Timber.d("downLoaderFile: ${file?.absolutePath}")
            DmSdk.notifyCustomDirective(
              file?.path ?: "",
              Constants.SET_DOWNLOAD_FILE,
              fileMd5,
              customDirective
            )
          }

          override fun onErrorEvent(task: DownloadTask?, exception: java.lang.Exception?) {
            Timber.e("downLoaderFile error: ${exception?.message}")
          }
        },
        false
      )

  }

  /**
   * 发送系统控制命令
   * */
  fun sendSystemCommands(command: String) {
    Timber.d("sendSystemCommands: $command")
    val intent = Intent(DownloaderPath.CUSTOM_SYSTEM_COMMAND)
    intent.setFlags(Intent.FLAG_INCLUDE_STOPPED_PACKAGES)
    intent.addFlags(0x01000000)
    intent.putExtra("command", command)
    context.sendBroadcast(intent)
  }

  /**
   * 启动升级
   */
  fun upgradeApk(apkUrl: String, fileMd5: String, packageName: String) {
    val fileName = EncryptUtils.encryptMD5ToString(apkUrl) + ".apk"
    OKDownloadHelper.getInstance()
      .startDownload(
        apkUrl,
        DownloaderPath.DOWNLODER_APK_FILE_PATH,
        fileName,
        fileMd5,
        object : DownloadListener {
          override fun onDownloadFinish(file: File?, task: DownloadTask?) {
            Timber.d("upgradeApk: ${file?.path}")
            InstallHelper.installApk(context, file?.path ?: "", packageName)
          }

          override fun onErrorEvent(task: DownloadTask?, exception: java.lang.Exception?) {
          }
        },
        true
      )

  }

  fun downloadFirmware(firmwareUrl: String, fileMd5: String, firmwareVersion: String) {
    val fileName = firmwareUrl.substring(firmwareUrl.lastIndexOf("/") + 1)
    OKDownloadHelper.getInstance().startDownload(
      firmwareUrl,
      DownloaderPath.DOWNLODER_FIRMWARE_FILE_PATH,
      fileName,
      fileMd5,
      object : DownloadListener {
        override fun onDownloadFinish(file: File?, task: DownloadTask?) {
          Timber.d("downLoaderFile: ${file?.path}")
          DmSdk.notifyCustomDirective(
            file?.path ?: "",
            Constants.FIRMWARE,
            fileMd5,
            firmwareVersion
          )
        }

        override fun onErrorEvent(task: DownloadTask?, exception: java.lang.Exception?) {
        }
      },
      true
    )
  }

  /**
   * 播放视频
   * */
  fun downloadVideoFiles(videoPath: String, fileMd5: String, customDirective: String) {
    val fileName = videoPath.substring(videoPath.lastIndexOf("/") + 1)
    Timber.d("saveFile: $videoPath, fileName: $fileName")
    OKDownloadHelper.getInstance().startDownload(
      videoPath,
      DownloaderPath.DOWNLODER_MOVIES_FILE_PATH,
      fileName,
      fileMd5,
      object : DownloadListener {
        override fun onDownloadFinish(file: File?, task: DownloadTask?) {
          Timber.d("downLoaderFile: ${file?.absolutePath}")
          file?.path?.let {
            DmSdk.notifyCustomDirective(
              it,
              Constants.SET_DISTRIBUTE_VIDEOS,
              fileMd5,
              customDirective
            )
          }
        }

        override fun onErrorEvent(task: DownloadTask?, exception: java.lang.Exception?) {
        }
      },
      true
    )
  }

  /**
   * 下载多个多媒体文件
   * */
  fun downloadBatchFiles(mediumEntityList: Array<MediaValueEntity>) {
    if (mediumEntityList.isEmpty()) {
      Timber.d("downloadBatchFiles: 多媒体列表为空")
      return
    }
    val fileList = mediumEntityList.filter {
      !it.fileType.contains(
        Constants.SET_DOWNLOAD_PICTURE,
        ignoreCase = true
      )
    }
    val pictureList = mediumEntityList.filter {
      it.fileType.contains(
        Constants.SET_DOWNLOAD_PICTURE,
        ignoreCase = true
      )
    }
    Timber.d("downloadBatchFiles: mediumEntityList size ${mediumEntityList.size}, file size ${fileList.size}")
    OKDownloadHelper.getInstance()
      .downloadFiles(fileList.toCollection(ArrayList()), object : DownloadListCallback {
        override fun onDownloadCompleted(results: MutableList<DownloadResult>) {
          val successCount = results.count { it is DownloadResult.Success }
          val failCount = results.size - successCount
          Timber.d("Batch download completed: $successCount success, $failCount failed")
          val arrayList = ArrayList<FileInfoEntity>()
          results.forEach { result ->
            when (result) {
              is DownloadResult.Success -> {
                Timber.d("成功：${result.url} -> 保存至 ${result.url}")
                var type:String=PlayType.VIDEO.type
                if(TextUtils.equals(result.fileType,Constants.SET_DOWNLOAD_FILE)){
                  type=PlayType.FILE.type
                }
                arrayList.add(FileInfoEntity(result.url, type, result.customDirectiveContent))
              }
              is DownloadResult.Failure -> {
                Timber.e("失败：${result.url} -> 错误: ${result.message}")
              }
            }
          }
          if (pictureList != null && pictureList.isNotEmpty()) {
            pictureList.forEach { result ->
              arrayList.add(
                FileInfoEntity(
                  result.fileUrl,
                  PlayType.IMAGE.type,
                  result.customDirectiveContent
                )
              )
            }
          }
          if(arrayList.isNotEmpty()){
            DmSdk.notifyCustomDirective(arrayList)
          }
        }
      })
  }

  /**
   * 构造AudioManager
   */
  fun getAudioManager(): AudioManager {
    return context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
  }

  /**
   * 媒体音是否静音.
   *
   * @return 静音状态
   */
  fun isStreamMute(): Boolean {
    return audioManager!!.isStreamMute(AudioManager.STREAM_MUSIC)
  }

  private fun setStreamVolumeMute(mute: Boolean) {
    audioManager!!.setStreamMute(AudioManager.STREAM_MUSIC, mute)
  }

  /**
   * 获取当前媒体音量.
   */
  fun getStreamVolume(): Int {
    return audioManager!!.getStreamVolume(AudioManager.STREAM_MUSIC)
  }

  /**
   * 获取有线MAC地址.
   * 优先从SDK初始化传入的值获取，如果没有则自动读取并缓存
   */
  @Synchronized
  fun getMacAddress(): String {
    var cachedWiredMac = SystemUtils.getEthMac()
    if (cachedWiredMac.isNullOrEmpty()) {
      cachedWiredMac = SystemUtils.getWlanMac()
    }
    Timber.d("获取设备Wired Mac: $cachedWiredMac")
    if (cachedWiredMac.isNullOrEmpty()) {
      cachedWiredMac = "00:00:00:00:00:00" // 默认值
    }
    return cachedWiredMac.toString()
  }

//  fun dataConvertJson(customDirective:String): String {
//    val fileDataList: Array<FileDataResultEntity> = Gson().fromJson(customDirective, Array<FileDataResultEntity>::class.java)
//
//  }
}

