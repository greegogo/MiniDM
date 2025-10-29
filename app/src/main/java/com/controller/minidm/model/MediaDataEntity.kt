package com.controller.minidm.model

import com.google.gson.annotations.SerializedName

/**
 *    @author : GeRui
 *    date   : 2025/8/22 17:07
 *    desc   :自定义多媒体消息
 *    version: 1.0
 */
data class MediaDataEntity(
  @SerializedName("coordinateX")
  var coordinateX: Int,
  @SerializedName("coordinateY")
  var coordinateY: Int,
  @SerializedName("height")
  var height: Int,
  @SerializedName("width")
  var width: Int
)

