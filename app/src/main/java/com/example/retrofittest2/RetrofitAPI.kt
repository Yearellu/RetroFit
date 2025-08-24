package com.example.retrofittest2

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface RetrofitAPI {

    @POST("objects")
    fun addObject(@Body item: Model): Call<ResponseModel>

    @PUT("objects/{id}")
    fun updateObject(
        @Path("id") id: String,
        @Body item: Model
    ): Call<ResponseModel>


    @DELETE("objects/{id}")
    fun  deleteObject(@Path("id")id: String): Call<DeleteResponce>
}