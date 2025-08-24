package com.example.retrofittest2

import com.google.gson.annotations.SerializedName

data class ResponseModel(
    val id: String?,
    val name: String?,
    val data: ResponseData?,
    val createdAt: String?,
    val updatedAt: String?
)

data class ResponseData(
    val year: Int?,
    val price: Double?,
    @SerializedName("CPU model") val cpuModel: String?,
    @SerializedName("Hard disk size") val hardDiskSize: String?,
    val color: String?
)