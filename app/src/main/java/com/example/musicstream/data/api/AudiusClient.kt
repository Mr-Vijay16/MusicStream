package com.example.musicstream.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AudiusClient {

    private const val BASE_URL = "https://api.audius.co/v1/"

    val api: AudiusApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AudiusApi::class.java)
    }
}