package com.arfdevs.absolutecinema.presentation.helper.state

import com.arfdevs.absolutecinema.domain.result.DomainResult

sealed class UiState<out R> {

    data class Success<out R>(val data: R, val message: String = "") : UiState<R>()

    data class Error(
        override val message: String = "",
        override val errorCode: Int = 0,
    ) : UiState<Nothing>(), CommonError

    object Loading : UiState<Nothing>()

    object Empty : UiState<Nothing>()
    data class ErrorEmpty(
        override val message: String = "",
        override val errorCode: Int = 0
    ) : UiState<Nothing>(), CommonError

    object ErrorConnection : UiState<Nothing>()
    object Idle : UiState<Nothing>()

    sealed interface CommonError {
        val message: String
        val errorCode: Int
    }
}

