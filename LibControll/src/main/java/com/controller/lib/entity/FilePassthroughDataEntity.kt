package com.controller.lib.entity
/**
 * 透传的文件实体类
 */
data class FilePassthroughDataEntity(
    var filePath: String,
    var fileMd5: String,
    var type: String,
    var coordinateX: String,
    var coordinateY: String,
    var height: String,
    var width: String
)