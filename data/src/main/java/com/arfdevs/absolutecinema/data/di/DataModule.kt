package com.arfdevs.absolutecinema.data.di

import com.arfdevs.absolutecinema.data.BuildConfig
import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.arfdevs.absolutecinema.data.dispatcher.CoroutinesDispatcherProvider
import com.arfdevs.absolutecinema.data.network.AuthInterceptor
import com.arfdevs.absolutecinema.data.network.NetworkResponseAdapterFactory
import com.arfdevs.absolutecinema.data.remote.api.ApiClient
import com.arfdevs.absolutecinema.data.remote.api.MovieApi
import com.arfdevs.absolutecinema.data.repository.MovieDetailRepositoryImpl
import com.arfdevs.absolutecinema.data.repository.MovieRepositoryImpl
import com.arfdevs.absolutecinema.domain.repository.MovieDetailRepository
import com.arfdevs.absolutecinema.domain.repository.MovieRepository
import com.chuckerteam.chucker.api.ChuckerCollector
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single { CoroutinesDispatcherProvider() }

    single {
        ChuckerInterceptor.Builder(androidContext())
            .collector(ChuckerCollector(androidContext(), showNotification = true))
            .maxContentLength(250_000L)
            .alwaysReadResponseBody(true)
            .build()
    }

    single { AuthInterceptor(BuildConfig.API_KEY) }

    single { NetworkResponseAdapterFactory() }

    single {
        ApiClient(
            chuckerInterceptor = get(),
            authInterceptor = get(),
            networkAdapterFactory = get()
        )
    }

    single<MovieApi> {
        get<ApiClient>().createService()
    }

    single<MovieRepository> {
        MovieRepositoryImpl(api = get(), dispatcher = get())
    }

    single<MovieDetailRepository> {
        MovieDetailRepositoryImpl(api = get(), dispatcher = get())
    }
}
