package com.controller.lib.net


object Api {


 const val BASE_URL = "http://www.controlad.cn:9009"
 //const val BASE_URL = "https://minidm-server.dev.hitecloud.cn"

  const val BASE_SCOPE_URL = "/sd-api"
  /**
   * 获取mqtt信息接口
   * */
  const val GET_DEVICE_MQTT_MESSAGE = "$BASE_SCOPE_URL/device/info"

  /**
   * 用拿到的id访问update接口
   * */
  const val GET_DEVICE_UPDATE_MESSAGE = "$BASE_SCOPE_URL/device/update/"

  /**
   * 设备端命令是否下发成功上报
   * */
  const val GET_CALLBACK_COMMAND_MESSAGE = "$BASE_SCOPE_URL/command/callbackCommand"

  /**
   * 获取单个设备更新
   * */
  const val GET_DEVICE_UPDATE_VERSION_MESSAGE = "$BASE_SCOPE_URL/version/getDeviceUpdateVersion"

}