package com.controller.lib.entity

/**
 * @author : GeRui
 * date   : 2025/6/17 17:17
 * desc   :
 * version: 1.0
 */
class UpdateDeviceEntity(var type: String, var mac: String,var version:String,var equipmentType: String,
                         var equipmentVersion: String, var channel: String,var firmwareVersion:String) {
  override fun toString(): String {
    return "UpdateMessageEntity{" +
        "type='" + type + '\'' +
        ", mac='" + mac + '\'' +
        ", version='" + version + '\'' +
        ", equipmentType='" + equipmentType + '\'' +
        ", equipmentVersion='" + equipmentVersion + '\'' +
        ", channel='" + channel + '\'' +
        ", firmwareVersion='" + firmwareVersion + '\'' +
        '}'
  }
}
