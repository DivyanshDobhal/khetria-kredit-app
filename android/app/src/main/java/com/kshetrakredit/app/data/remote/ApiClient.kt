package com.kshetrakredit.app.data.remote

import com.google.gson.Gson
import com.kshetrakredit.app.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    val defaultBaseUrl: String
        get() = BuildConfig.BASE_URL

    fun createOkHttpClient(
        authInterceptor: Interceptor
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    fun createRetrofit(
        baseUrl: String = defaultBaseUrl,
        okHttpClient: OkHttpClient,
        gson: Gson = Gson()
    ): Retrofit {
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun createService(
        baseUrl: String = defaultBaseUrl,
        okHttpClient: OkHttpClient,
        gson: Gson = Gson()
    ): KshetraApiService {
        return createRetrofit(baseUrl, okHttpClient, gson)
            .create(KshetraApiService::class.java)
    }
}
