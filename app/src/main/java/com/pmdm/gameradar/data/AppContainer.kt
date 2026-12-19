package com.pmdm.gameradar.data

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object AppContainer {
    private val json = Json { ignoreUnknownKeys = true }

    val api: ApiService = Retrofit.Builder()
        .baseUrl("https://www.freetogame.com/api/")
        .addConverterFactory(
            json.asConverterFactory("application/json".toMediaType())
        )
        .build()
        .create(ApiService::class.java)

    val repository: JuegosRepository by lazy { JuegosRepository(api) }
}
