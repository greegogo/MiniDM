package com.controller.lib.entity

/**
 * @author : GeRui
 * date   : 2025/6/17 17:17
 * desc   :
 * version: 1.0
 */
class DeviceInfoEntity(var sn: String, var mac: String) {
  override fun toString(): String {
    return "DeviceInfoEntity{" +
        "sn='" + sn + '\'' +
        ", mac='" + mac + '\'' +
        '}'
  }
}
