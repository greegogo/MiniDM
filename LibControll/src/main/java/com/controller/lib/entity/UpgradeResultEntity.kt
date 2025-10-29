package com.controller.lib.entity


import com.google.gson.annotations.SerializedName

data class UpgradeResultEntity(
    @SerializedName("apkCode")
    var apkCode: String,
    @SerializedName("apkName")
    var apkName: String,
    @SerializedName("apkVersion")
    var apkVersion: String,
    @SerializedName("createdAt")
    var createdAt: String,
    @SerializedName("description")
    var description: String,
    @SerializedName("fileUrl")
    var fileUrl: String,
    @SerializedName("id")
    var id: Int,
    @SerializedName("isAll")
    var isAll: Int,
    @SerializedName("md5")
    var md5: String,
    @SerializedName("name")
    var name: String,
    @SerializedName("pkgType")
    var pkgType: Int,
    @SerializedName("size")
    var size: Int,
    @SerializedName("states")
    var states: Int,
    @SerializedName("typeId")
    var typeId: Any?,
    @SerializedName("updatedAt")
    var updatedAt: String,
    @SerializedName("userId")
    var userId: Int,
    @SerializedName("vdId")
    var vdId: Int,
    @SerializedName("version")
    var version: String
)