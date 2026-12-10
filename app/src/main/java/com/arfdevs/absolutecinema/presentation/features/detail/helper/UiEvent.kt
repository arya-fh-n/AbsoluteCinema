package com.arfdevs.absolutecinema.presentation.features.detail.helper

sealed interface UiEvent {
    data class ShowSnackBar(val message: String) : UiEvent
    data class OpenYoutubeTrailer(val url: String): UiEvent
    data class ToReviews(val movieId: Int): UiEvent
}