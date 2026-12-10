package com.arfdevs.absolutecinema

import android.app.Application
import com.arfdevs.absolutecinema.data.di.dataModule
import com.arfdevs.absolutecinema.di.appModule
import com.arfdevs.absolutecinema.domain.di.domainModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class AbsoluteCinemaApp : Application() {
    override fun onCreate() {
        startKoin {
            androidContext(this@AbsoluteCinemaApp)
            modules(
                listOf(
                    domainModule,
                    dataModule,
                    appModule,
                )
            )
        }

        super.onCreate()

        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
