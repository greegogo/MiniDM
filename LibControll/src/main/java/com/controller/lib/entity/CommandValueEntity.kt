package com.controller.lib.entity

import com.google.gson.annotations.SerializedName

/**
 *    @author : GeRui
 *    date   : 2025/7/1 13:39
 *    desc   :mqtt command value entity
 *    version: 1.0
 */
data class CommandValueEntity(
  val fileUrl: String,
  val md5: String,
  val customDirectiveContent:String
)



