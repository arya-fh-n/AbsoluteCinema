package com.arfdevs.absolutecinema.presentation.features.dashboard.helper

sealed interface UiEvent {
    data class ShowToast(val message: String) : UiEvent
    data class ShowSnackBar(val message: String) : UiEvent
    sealed interface Navigation : UiEvent {
        data class ToDetail(val movieId: Int) : Navigation
        data object ToGenreSelect: Navigation
        data object ToCinemaByGenre: Navigation
    }
}
