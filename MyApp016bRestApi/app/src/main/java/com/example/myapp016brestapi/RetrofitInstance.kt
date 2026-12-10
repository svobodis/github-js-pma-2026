package com.example.myapp016brestapi

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // Základní adresa serveru – VŽDY musí končit lomítkem "/"
    private const val BASE_URL = "https://v2.jokeapi.dev/"

    val api: JokeApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JokeApiService::class.java)
    }
}