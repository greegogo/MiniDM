package com.controller.lib

import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.text.TextUtils
import android.util.Log
import com.controller.lib.entity.Ap
import com.controller.lib.entity.CommandCallbackEntity
import com.controller.lib.entity.CommandValueEntity
import com.controller.lib.constants.Constants
import com.controller.lib.entity.MediaValueEntity
import com.controller.lib.entity.MqttMessageEntity
import com.controller.lib.entity.UpdateDeviceEntity
import com.controller.lib.entity.UpgradeResultEntity
import com.controller.lib.entity.ValueEntity
import com.controller.lib.liblog.Timber
import com.controller.lib.net.ApiService
import com.controller.lib.net.RetrofitClient
import com.controller.lib.utils.SystemUtils
import com.google.gson.Gson
import com.hivemq.client.mqtt.MqttClient
import com.hivemq.client.mqtt.mqtt3.Mqtt3AsyncClient
import com.hivemq.client.mqtt.mqtt3.exceptions.Mqtt3ConnAckException
import com.hivemq.client.mqtt.mqtt3.message.connect.connack.Mqtt3ConnAckReturnCode
import com.hivemq.client.mqtt.mqtt3.message.publish.Mqtt3Publish
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.text.Charsets

internal class BootRequestService : Service() {
  private val serviceScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private val apiService = RetrofitClient.createService<ApiService>()
  private var mqttClient: Mqtt3AsyncClient? = null
  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
// 发起请求
    serviceScope.launch {
      queryDeviceMqttMessage(true)
    }
    return START_NOT_STICKY
  }

  override fun onBind(intent: Intent?): IBinder? = null

  override fun onDestroy() {
    super.onDestroy()
    Timber.d("onDestroy")
    if(mqttClient!=null){
      mqttClient?.disconnect()
    }
    serviceScope.cancel()
  }

  private fun connectMqtt(ap: Ap,id:Int) {
    // Disconnect and release the old client instance if it exists
    mqttClient?.disconnect()
    mqttClient = MqttClient.builder()
      .identifier(ap.topic)
      .serverHost(ap.address)
      .serverPort(1883)
      .useMqttVersion3()
      .addConnectedListener {
        Log.i("BootRequestService", "MQTT (re)connected.")
      }
      .addDisconnectedListener { context ->
        Log.w("BootRequestService", "MQTT disconnected. Cause: ${context.cause.message}", context.cause)
        val cause = context.cause
        if (cause is Mqtt3ConnAckException && cause.mqttMessage.returnCode == Mqtt3ConnAckReturnCode.BAD_USER_NAME_OR_PASSWORD) {
          Log.e("BootRequestService", "MQTT Auth failed. Stopping client and re-fetching credentials.")
          serviceScope.launch {
            // Important: capture the client that triggered this event
            val clientToDisconnect = mqttClient
            // Nullify the reference in the service so we don't try to use it elsewhere
            mqttClient = null
            // Disconnect the actual client instance
            clientToDisconnect?.disconnect()

            // Wait a bit before retrying to avoid a tight loop
            delay(10_000)
            queryDeviceMqttMessage(false)
          }
        }
      }
      .automaticReconnect()
      .initialDelay(30, TimeUnit.SECONDS)
      .maxDelay(80 * 60, TimeUnit.SECONDS)
      .applyAutomaticReconnect()
      .buildAsync()

    mqttClient!!.connectWith()
      .simpleAuth()
      .username(ap.accessKey)
      .password(ap.secretKey.toByteArray(Charsets.UTF_8))
      .applySimpleAuth()
      .send()
      .whenComplete { _, throwable ->
        if (throwable != null) {
          Log.e("BootRequestService", "MQTT连接失败", throwable)
        } else {
          Log.d("BootRequestService", "MQTT连接成功")
          mqttClient!!.subscribeWith()
            .topicFilter(ap.topic)
            .qos(com.hivemq.client.mqtt.datatypes.MqttQos.AT_LEAST_ONCE)
            .callback { publish: Mqtt3Publish ->
              val msg = publish.payload
                .map { buffer ->
                  val bytes = ByteArray(buffer.remaining())
                  buffer.get(bytes)
                  String(bytes)
                }
                .orElse("")
              Log.d("BootRequestService", "收到MQTT消息: $msg")
              try {
                val json = JSONObject(msg)
                val valueJson = json.getJSONObject("value")
                val entity = MqttMessageEntity(
                  appId = json.getInt("appId"),
                  type = json.getString("type"),
                  value = ValueEntity(
                    commandType = valueJson.getString("commandType"),
                    commandValue = valueJson.getString("commandValue"),
                    commandID = valueJson.getString("commandID")
                  )
                )
                Log.d("BootRequestService", "已转为对象: $entity")
                  dispatchMqttMessage(entity,id)
              } catch (e: Exception) {
                Log.e("BootRequestService", "消息解析失败", e)
              }
            }
            .send()
            .whenComplete { _, subThrowable ->
              if (subThrowable != null) {
                Log.e("BootRequestService", "订阅主题失败", subThrowable)
              } else {
                Log.d("BootRequestService", "已订阅主题: $ap.topic")
              }
            }
        }
      }
  }

  private fun dispatchMqttMessage(entity: MqttMessageEntity,id:Int) {

    val valueEntity = entity.value
    when (valueEntity.commandType) {
      Constants.SET_VOLUME -> {
        //调节音量值
        //entity.value.commandValue
        ControllerHelper.instance.setStreamVolume(Integer.parseInt(valueEntity.commandValue))
      }

      Constants.CUSTOM_DIRECTIVE -> {
        serviceScope.launch(Dispatchers.Main){
          // 优先回调宿主监听
          DmSdk.notifyCustomDirective(valueEntity.commandValue, Constants.CUSTOM_DIRECTIVE)
          // 兼容原有逻辑，继续发广播
          ControllerHelper.instance.sendSystemCommands(valueEntity.commandValue)
        }
      }

      Constants.SET_UPGRADE_APP -> {
        val commandValueEntity = getCommandValueEntity(valueEntity.commandValue)
        ControllerHelper.instance.upgradeApk(commandValueEntity.fileUrl,commandValueEntity.md5,DmSdk.getContext().packageName)
      }

      Constants.SET_SHUT_DOWN -> {
        serviceScope.launch(Dispatchers.Main){
          //关机
          DmSdk.notifyCustomDirective("", Constants.SET_SHUT_DOWN)
        }
      }

      Constants.SET_RESTART -> {
        serviceScope.launch(Dispatchers.Main){
          //重启
          DmSdk.notifyCustomDirective("", Constants.SET_RESTART)
        }

      }

      Constants.BATCH_FILE->{
        //下发多个文件
        try{
          serviceScope.launch(Dispatchers.Main){
          val batchFileList = getBatchFileList(valueEntity.commandValue)
          ControllerHelper.instance.downloadBatchFiles(batchFileList)
          }
        }catch (e:Exception){
          e.printStackTrace()
        }
      }
      else -> {
        Timber.w("未知的指令类型: ${valueEntity.commandType}")
      }
    }
    reportCallbackCommand(valueEntity.commandID,id)
  }

  /**
   * 上报mqtt的执行结果
   * */
  fun reportCallbackCommand(commandID: String,appId:Int) {
    try {
      Timber.d("BootRequestService: 上报执行结果, commandID: $commandID, appId: $appId")
      val response = apiService.commandCallback(CommandCallbackEntity(commandID, appId)).execute()
      if (response.isSuccessful) {
        val result = response.body()
        Timber.d("BootRequestService: 上报执行结果: %s,%s", result?.code == 0, result)
      } else {
        Timber.e("BootRequestService: 上报执行结果失败: ${response.errorBody()?.string()}")
      }
    } catch (e: Exception) {
      // 处理网络异常
      Timber.e("BootRequestService: 上报执行结果异常: ${e.printStackTrace()}")
    }
  }

  /**
   * 查询设备mqtt连接信息
   * */
  fun queryDeviceMqttMessage(isReport:Boolean) {
    serviceScope.launch {
      var retryDelay = 5000L // 初始延迟5秒
      val maxRetryTime = 10 * 60 * 1000L // 最大重试时间10分钟
      var totalTime = 0L
      
      while (true) {
        try {
          val macAddress = DmSdk.getMacAddress()
          Timber.d("BootRequestService: 查询设备mqtt连接信息 MAC: \$macAddress")
          val response = apiService.getDeviceMqttMessage(macAddress.toString()).execute()
          if (response.isSuccessful) {
            val apResult = response.body()?.result
            if(DmSdk.isMetaData){
              val ap = apResult?.ap
              if (ap != null) {
                connectMqtt(ap,apResult?.device?.id ?: 0)
              }
            }
            if(isReport){
              updateDeviceType(apResult?.device?.id.toString())
            }
            break // 请求成功，跳出循环
          } else {
            Timber.e("BootRequestService: 获取mqtt连接信息失败: \${response.errorBody()?.string()}")
          }
        } catch (e: Exception) {
          // 处理网络异常
          Timber.e("BootRequestService: 获取mqtt连接信息异常: \${e.printStackTrace()}")
        }
        
        delay(retryDelay)
        totalTime += retryDelay
        Timber.d("BootRequestService: 重试获取mqtt连接信息, 当前延迟: $retryDelay, 总耗时: $totalTime")
        retryDelay = if (retryDelay < maxRetryTime) {
          minOf(retryDelay * 2, maxRetryTime)
        } else {
          maxRetryTime
        }
      }
    }
  }

  /**
   * 更新设备类型
   * */
  private fun updateDeviceType(deviceId: String) {
    try {
      val macAddress = DmSdk.getMacAddress()
      val version = SystemUtils.getVersionCode(DmSdk.getContext())
      val equipmentType = SystemUtils.getDeviceModel()
      val equipmentVersion = SystemUtils.getDisplayId()
//      val deviceSerialNo = DmSdk.getSn()
      Timber.d("BootRequestService: 更新设备类型,设备ID: $deviceId, mac: $macAddress, version: $version, equipmentType: $equipmentType, equipmentVersion: $equipmentVersion")
      val response =
        apiService.updateDeviceMessage(
          deviceId,
          UpdateDeviceEntity("panel", macAddress.toString() , version.toString(),equipmentType, equipmentVersion,
            DmSdk.getChannel().toString(),DmSdk.getFirmwareVersion().toString()
          )
        ).execute()
      if (response.isSuccessful) {
        val result = response.body()
        Timber.d("BootRequestService: 更新设备类型成功: $result")
        checkAppUpgrade()
        checkFirmwareUpgrade()
      } else {
        Timber.e("BootRequestService: 更新设备类信息失败: ${response.errorBody()?.string()}")
      }
    } catch (e: Exception) {
      // 处理网络异常
      Timber.e("BootRequestService: 更新设备类信息异常: ${e.printStackTrace()}")
    }
  }

  /**
   * 检查app是否需要升级
   * */
  private fun checkAppUpgrade() {
    Timber.d("BootRequestService: 检查应用升级")
    val response = apiService.checkDeviceUpdateVersion(DmSdk.getMacAddress().toString(), "1").execute()
    if (response.isSuccessful) {
      val result = response.body()?.result
      Timber.d("checkAppUpgrade: 检查升级结果: $result")
      if(result!=null){
        applicationUpgrade(result)
      }
    }
  }

  /**
   * 检查固件是否需要升级
   * */
  private fun checkFirmwareUpgrade() {
    Timber.d("BootRequestService: 检查固件升级")
    val response = apiService.checkDeviceUpdateVersion(DmSdk.getMacAddress().toString(), "2").execute()
    if (response.isSuccessful) {
      val result = response.body()?.result
      Timber.d("checkFirmwareUpgrade: 检查升级结果: $result")
      val fileUrl = result?.fileUrl
      if (!TextUtils.isEmpty(fileUrl)) {
        if (result != null) {
          ControllerHelper.instance.downloadFirmware(result.fileUrl, result.md5,result.version)
        }
      }
    }
  }

  private fun getCommandValueEntity(commandValue:String):CommandValueEntity{
    val json = JSONObject(commandValue)
    val entity = CommandValueEntity(
      fileUrl = json.getString("fileUrl"),
      md5 = json.getString("MD5"),
      customDirectiveContent = ""
    )
    Timber.d("BootRequestService: 解析CommandValueEntity: $entity")
    return entity
  }
  /**
   * 得到多媒体对象(图片、视频)
   * */
 private fun  getBatchFileList(commandValue:String):Array<MediaValueEntity>{
   val json = JSONArray(commandValue)
   Timber.d("BootRequestService: 解析BatchFileList: $json")
    val mediaValueList: Array<MediaValueEntity> = Gson().fromJson(commandValue, Array<MediaValueEntity>::class.java)
    return mediaValueList
  }

  /**
   * 判断是否更新apk
   * */
  private  fun  applicationUpgrade(result: UpgradeResultEntity){
    if(SystemUtils.isAppInstalled(DmSdk.getContext(),result.apkName)){
      Timber.d("installApk installed: ${result.apkName}")
      val installedAppList = SystemUtils.getAllInstalledAppsWithVersion(DmSdk.getContext())
      if(installedAppList.isEmpty()){
        Timber.d("checkAppUpgrade: 没有安装任何应用")
        return
      }
      for(upgradeApp in installedAppList){
        if(TextUtils.equals(upgradeApp.packageName,result.apkName)){
          if(upgradeApp.versionCode<result.apkCode.toInt()){
            installApk(result)
          }
          Timber.d("The API is already the latest")
          break
        }
      }
    }else{
      Timber.d("installApk not installed: ${result.apkName}")
      installApk(result)
    }
  }
  /**
   * 安装apk
   * */
  fun installApk(result: UpgradeResultEntity){
    if(result==null)return
    if (!TextUtils.isEmpty(result.fileUrl) && result.fileUrl.contains(".apk")) {
      ControllerHelper.instance.upgradeApk(result.fileUrl, result.md5,result.apkName)
    }
  }
}