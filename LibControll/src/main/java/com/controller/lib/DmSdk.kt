package com.controller.lib

import android.content.Context
import android.content.Intent
import android.text.TextUtils
import com.controller.lib.constants.Constants
import com.controller.lib.download.OKDownloadHelper
import com.controller.lib.entity.FileInfoEntity
import com.controller.lib.liblog.ILogEnable
import com.controller.lib.liblog.LogConfig
import com.controller.lib.liblog.Timber
import com.controller.lib.net.Api
import com.controller.lib.net.ApiService
import com.controller.lib.net.RetrofitClient
import com.controller.lib.utils.SystemUtils

/**
 * SDK入口类
 */
interface OnCustomDirectiveListener {
    /**
     * 设备关机
     * */
    fun onCustomDirective(command: String)
    /**
     * 设备关机
     * */
    fun onShutDownDevice(command: String)
    /**
     * 设备重启
     * */
    fun onRestartDevice(command: String)

    /**
     * 固件下载完成
     */
    fun onFirmwareUpgrade(filePath: String,md5: String,firmwareVersion:String)

    /**
     * 固件下载完成
     */
    fun downloadBatchFiles(mediumEntityList: ArrayList<FileInfoEntity>)

}

object DmSdk {

    private var sn: String? = null
    private var macAddress: String? = null
    private var channle: String? = null
    private var firmwareVersion: String? = null
    private var isInitialized = false
    private lateinit var appContext: Context
    private var customDirectiveListener: OnCustomDirectiveListener? = null
    //是否建立Mqtt消息
     var isMetaData=true

    val openMqttServiceKey="com.controller.openMqttService"
    /**
     * 初始化SDK
     * @param context Application context
     * @param sn 设备序列号. 如果为null, SDK将尝试自动获取.
     * @param macAddress 设备MAC地址. 如果为null, SDK将尝试自动获取.
     */
    fun init(context: Context, macAddress: String? = null) {
        init(context, macAddress, null)
    }
    fun init(context: Context, macAddress: String? = null, channel: String?)  {
        init(context,macAddress,channel,"")
    }

    fun init(context: Context, macAddress: String? = null, channel: String?,firmwareVersion: String)  {
        if (isInitialized) {
            return
        }
        this.appContext = context.applicationContext
        this.sn = sn
        this.macAddress = macAddress
        this.channle = channel
        this.firmwareVersion= firmwareVersion

        this.isMetaData=SystemUtils.getMetaDataValue(context, openMqttServiceKey)

        LogConfig.getInstance().init(context, object : ILogEnable {
            override fun isLogEnable(): Boolean {
                return true
            }
        })
        Timber.e("init getChannel channle:%s,firmwareVersion:%s,isMetaData:%s",channle,firmwareVersion,isMetaData)
        isInitialized = true
        OKDownloadHelper.getInstance().initDownloader(context)
        RetrofitClient.init(Api.BASE_URL, true)
        //if (BuildConfig.DEBUG) {
        // 启动核心服务
        startCoreService()

    }

    private fun startCoreService() {
            val intent = Intent(appContext, BootRequestService::class.java)
            appContext.startService(intent)
    }


    internal fun getSn(): String? {
        if(TextUtils.isEmpty(sn)) {
            sn =  SystemUtils.getSerialNumber(getContext())
        }
        return sn
    }

    internal fun getMacAddress(): String? {
        if(TextUtils.isEmpty(macAddress)) {
            macAddress = ControllerHelper.instance.getMacAddress()
        }
        return macAddress
    }


    fun getContext(): Context = appContext

    fun getChannel(): String? = channle

    fun getFirmwareVersion(): String? = firmwareVersion

    fun setCustomDirectiveListener(listener: OnCustomDirectiveListener?) {
        customDirectiveListener = listener
    }

    internal fun notifyCustomDirective(command: String,commandType: String) {
        notifyCustomDirective(command,commandType,"")
    }
    internal fun notifyCustomDirective(command: String,commandType: String,md5:String) {
        notifyCustomDirective(command,commandType,md5,"")
    }

    internal fun notifyCustomDirective(command: String,commandType: String,md5:String,customDirective:String) {
        if(customDirectiveListener==null){
            Timber.e("notifyCustomDirective is null, please set it before calling notifyCustomDirective")
            return
        }
        Timber.d("notifyCustomDirective_%s,%s,%s",commandType,commandType,md5)
        when (commandType) {
            Constants.SET_SHUT_DOWN -> customDirectiveListener?.onShutDownDevice(command)
            Constants.SET_RESTART -> customDirectiveListener?.onRestartDevice(command)
            Constants.CUSTOM_DIRECTIVE -> customDirectiveListener?.onCustomDirective(command)
            Constants.FIRMWARE -> customDirectiveListener?.onFirmwareUpgrade(command,md5,customDirective)
            else -> Timber.w("notifyCustomDirective Unknown command type: $commandType")
        }
    }
    /**
     * 下载多个多媒体文件
     * */
    internal fun notifyCustomDirective(mediumEntityList: ArrayList<FileInfoEntity>) {
        if(customDirectiveListener==null){
            Timber.e("notifyCustomDirective is null, please set it before calling notifyCustomDirective")
            return
        }
        customDirectiveListener?.downloadBatchFiles(mediumEntityList)
    }
    /**
     * 远程服务是否连接
     * */
    fun isConnectCloudServices(): Boolean {
        val isServiceRunning =
            SystemUtils.isServiceRunning(getContext(), BootRequestService::class.java)
        Timber.d("isConnectCloudServices:%s",isServiceRunning)
        return isServiceRunning
    }

    /**
     * 连接远程服务
     * */
    fun resetStartCoreService(){
        if(!isConnectCloudServices()){
            startCoreService()
        }
    }
} 