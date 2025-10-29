package com.controller.lib.entity

/**
 *    @author : GeRui
 *    date   : 2025/9/1 19:19
 *    desc   :
 *    version: 1.0
 */
data class MqttMessageEntity(
  val appId: Int,
  val type: String,
  val value: ValueEntity
)

data class ValueEntity(
  val commandType: String,
  val commandValue: String,
  val commandID: String
)