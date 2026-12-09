package com.arfdevs.absolutecinema.presentation.state

import com.arfdevs.absolutecinema.domain.result.DomainResult

sealed class UiState<out R> {

    data class Success<out R>(val data: R, val message: String = "") : UiState<R>()

    data class Error(
        override val message: String = "",
        override val errorCode: Int = 0,
    ) : UiState<Nothing>(), CommonError

    object Loading : UiState<Nothing>()
    data class Progress(
        val percent: Int
    ) : UiState<Nothing>()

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

fun <T> DomainResult<T>.handleResult(): UiState<T> {
    return when (this) {
        is DomainResult.EmptyState -> UiState.ErrorEmpty(
            message = message.orEmpty(),
            errorCode = responseStatusCode ?: 0
        )
        is DomainResult.ErrorState -> UiState.Error(
            message = message.orEmpty(),
            errorCode = responseStatusCode ?: 0
        )
        DomainResult.NetworkError -> UiState.ErrorConnection
        is DomainResult.TechnicalError -> UiState.Empty
        is DomainResult.Success -> UiState.Success(data, message)
    }
}
