package com.arfdevs.absolutecinema.presentation.helper.state

sealed interface PagingUiState {
    data object Idle : PagingUiState
    data object Loading : PagingUiState
    data object Success : PagingUiState
    data class Error(val message: String) : PagingUiState
    data object Empty : PagingUiState
}

