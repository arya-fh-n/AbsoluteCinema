package com.arfdevs.absolutecinema.di

import com.arfdevs.absolutecinema.presentation.viewmodel.MovieViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    viewModel { MovieViewModel(get(), get()) }
}
