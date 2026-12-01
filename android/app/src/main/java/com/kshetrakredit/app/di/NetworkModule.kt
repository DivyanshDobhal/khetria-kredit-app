package com.kshetrakredit.app.di

import com.google.gson.Gson
import com.kshetrakredit.app.data.local.AndroidKeystoreSessionManager
import com.kshetrakredit.app.data.local.SessionManager
import com.kshetrakredit.app.data.remote.ApiClient
import com.kshetrakredit.app.data.remote.AuthInterceptor
import com.kshetrakredit.app.data.remote.KshetraApiService
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SessionBindingModule {
    @Binds
    @Singleton
    abstract fun bindSessionManager(impl: AndroidKeystoreSessionManager): SessionManager
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideOkHttpClient(authInterceptor: AuthInterceptor): OkHttpClient {
        return ApiClient.createOkHttpClient(authInterceptor)
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return ApiClient.createRetrofit(
            baseUrl = ApiClient.defaultBaseUrl,
            okHttpClient = okHttpClient,
            gson = gson
        )
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): KshetraApiService {
        return retrofit.create(KshetraApiService::class.java)
    }
}
