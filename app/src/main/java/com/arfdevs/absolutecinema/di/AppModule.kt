package com.arfdevs.absolutecinema.di

import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { CinemaDashboardViewModel(get(), get()) }
}
