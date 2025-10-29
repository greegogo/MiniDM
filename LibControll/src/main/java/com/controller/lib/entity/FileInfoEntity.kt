package com.controller.lib.entity

/**
 * @author : GeRui
 * date   : 2025/6/17 17:17
 * desc   :媒体信息info实体类
 * version: 1.0
 */
class FileInfoEntity(var path: String, var type: String,var customDirectiveContent:String) {
  override fun toString(): String {
    return "FileInfoEntity{" +
        "path='" + path + '\'' +
        ", type='" + type + '\'' +
        ", customDirectiveContent='" + customDirectiveContent + '\'' +
        '}'
  }
}
