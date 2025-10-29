package com.controller.lib.entity

/**
 *    @author : GeRui
 *    date   : 2025/6/17 17:23
 *    desc   :
 *    version: 1.0
 */
class CommandCallbackEntity(var commandID: String, var id: Int) {
  override fun toString(): String {
    return "CommandCallbackEntity{" +
        "commandID='" + commandID + '\'' +
        ", id='" + id + '\'' +
        '}'
  }
}
