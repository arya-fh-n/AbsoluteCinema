package com.arfdevs.absolutecinema.presentation.helper

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.arfdevs.absolutecinema.domain.result.DomainResult
import com.arfdevs.absolutecinema.presentation.helper.state.UiState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

inline fun <T> Flow<T>.launchAndCollectIn(
    owner: LifecycleOwner,
    state: Lifecycle.State = Lifecycle.State.STARTED,
    crossinline action: suspend CoroutineScope.(T) -> Unit
) = owner.lifecycleScope.launch {
    owner.repeatOnLifecycle(state) {
        this@launchAndCollectIn.collect { action(it) }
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

fun <T> UiState<T>.isError(withEmpty: Boolean = true): Boolean =
    this is UiState.CommonError || this is UiState.ErrorConnection ||
        (this is UiState.Empty && withEmpty)
