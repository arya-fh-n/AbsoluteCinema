package com.arfdevs.absolutecinema.di

import com.arfdevs.absolutecinema.presentation.features.dashboard.viewmodel.CinemaDashboardViewModel
import com.arfdevs.absolutecinema.presentation.features.detail.viewmodel.CinemaDetailViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.androidx.viewmodel.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::CinemaDashboardViewModel)
    viewModel { (movieId: Int) ->
        CinemaDetailViewModel(
            movieId = movieId,
            repository = get()
        )
    }
}
