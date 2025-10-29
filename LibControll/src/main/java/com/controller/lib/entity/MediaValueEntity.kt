package com.controller.lib.entity

import com.google.gson.annotations.SerializedName

/**
 *    @author : GeRui
 *    date   : 2025/7/1 13:39
 *    desc   :mqtt command value entity
 *    version: 1.0
 */
data class MediaValueEntity(
  @SerializedName("fileUrl")
  var fileUrl: String,
  @SerializedName("MD5")
  var MD5: String,
  @SerializedName("customDirectiveContent")
  var customDirectiveContent: String,
  @SerializedName("fileType")
  var fileType: String,
  @SerializedName("fileName")
  var fileName: String,
  @SerializedName("fileId")
  var fileId: String
)





