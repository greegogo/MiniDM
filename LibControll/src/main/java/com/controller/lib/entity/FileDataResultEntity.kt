package com.controller.lib.entity


import com.google.gson.annotations.SerializedName
/**
 * 服务端下载文件实体类
 */
data class FileDataResultEntity(
    @SerializedName("coordinateX")
    var coordinateX: String,
    @SerializedName("coordinateY")
    var coordinateY: String,
    @SerializedName("height")
    var height: String,
    @SerializedName("type")
    var type: String,
    @SerializedName("url")
    var url: String,
    @SerializedName("width")
    var width: String
)