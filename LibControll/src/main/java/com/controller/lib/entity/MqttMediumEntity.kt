package com.controller.lib.entity
import com.google.gson.annotations.SerializedName

/**
 *    @author : GeRui
 *    date   : 2025/9/1 19:02
 *    desc   : mqtt 多媒体消息实体类
 *    version: 1.0
 */
data class  MediumEntity(
  @SerializedName("fileUrl")
  val fileUrl: String,
  @SerializedName("MD5")
  val MD5: String,
  @SerializedName("customDirectiveContent")
  val customDirectiveContent: PlayMediaData,
  @SerializedName("fileType")
  val fileType: String,
  @SerializedName("fileName")
  val fileName: String,
  @SerializedName("fileId")
  val fileId:String
)

data class PlayMediaData(
  @SerializedName("coordinateX")
  var coordinateX: Int,
  @SerializedName("coordinateY")
  var coordinateY: Int,
  @SerializedName("height")
  var height: Int,
  @SerializedName("width")
  var width: Int
)