package com.example.mpazpro6.api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val BASE_URL =
        "http://10.0.2.2:8080/"

    @Volatile
    private var token: String? = null

    fun guardarToken(nuevoToken: String) {
        token = nuevoToken
    }

    fun eliminarToken() {
        token = null
    }

    private val cliente = OkHttpClient.Builder()

        .connectTimeout(15, TimeUnit.SECONDS)

        .readTimeout(20, TimeUnit.SECONDS)

        .writeTimeout(20, TimeUnit.SECONDS)

        .addInterceptor { chain ->

            val solicitudOriginal = chain.request()

            val builder = solicitudOriginal.newBuilder()

            val tokenActual = token

            val esAutenticacion =
                solicitudOriginal.url().encodedPath()
                    .startsWith("/api/auth/")

            if (!tokenActual.isNullOrBlank() &&
                !esAutenticacion
            ) {
                builder.addHeader(
                    "Authorization",
                    "Bearer $tokenActual"
                )
            }

            chain.proceed(builder.build())
        }

        .build()

    val api: MpazApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()
            .create(MpazApi::class.java)
    }
}