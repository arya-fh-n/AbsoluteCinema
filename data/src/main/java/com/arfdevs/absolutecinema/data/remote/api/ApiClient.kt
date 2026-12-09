package com.arfdevs.absolutecinema.data.remote.api

import com.arfdevs.absolutecinema.data.BuildConfig
import com.arfdevs.absolutecinema.data.network.AuthInterceptor
import com.arfdevs.absolutecinema.data.network.NetworkResponseAdapterFactory
import com.chuckerteam.chucker.api.ChuckerInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(
    private val chuckerInterceptor: ChuckerInterceptor,
    authInterceptor: AuthInterceptor,
    networkAdapterFactory: NetworkResponseAdapterFactory
) {

    private val baseUrl = BuildConfig.BASE_URL

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(chuckerInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addCallAdapterFactory(networkAdapterFactory)
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()

    internal inline fun <reified T> createService(): T = retrofit.create(T::class.java)
}