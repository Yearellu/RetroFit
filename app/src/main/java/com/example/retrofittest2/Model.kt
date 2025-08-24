package com.example.retrofittest2

import com.google.gson.annotations.SerializedName

data class Model(
    val name: String,
    val data: Data
)

data class Data(
    val year: String,
    val price: String,
    @SerializedName("CPU model") val cpu: String,
    @SerializedName("Hard disk size") val hdd: String,
    val color: String? = null   // optional so POST can omit it
)