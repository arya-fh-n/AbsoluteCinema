package com.arfdevs.absolutecinema.data.utils

import android.util.Log
import com.arfdevs.absolutecinema.data.network.NetworkResultWrapper
import com.arfdevs.absolutecinema.domain.result.DomainResult
import com.google.gson.JsonSyntaxException
import javax.net.ssl.SSLPeerUnverifiedException

suspend fun <Input, Output> processResponse(
    result: NetworkResultWrapper<Input>,
    success: suspend (NetworkResultWrapper.Success<Input>) -> DomainResult.Success<Output>
): DomainResult<Output> {
    Log.d("SIG_DEBUG", "processResponse: $result")
    return when (result) {
        is NetworkResultWrapper.Success -> success(result)
        is NetworkResultWrapper.Error -> mapErrors(result)
        is NetworkResultWrapper.Exception -> mapExceptions(result)
    }
}

private fun <Input, Output> mapErrors(
    result: NetworkResultWrapper.Error<Input>
): DomainResult<Output> {
    val errorStateCodes = listOf(422, 404, 403, 409, 406, 401, 429)

    return if (errorStateCodes.contains(result.code)) DomainResult.ErrorState(
        result.message,
        result.code,
    ) else DomainResult.EmptyState(
        result.message,
        result.code
    )
}

private fun <Input, Output> mapExceptions(
    result: NetworkResultWrapper.Exception<Input>
): DomainResult<Output> {
    return when (result.throwable) {
        is SSLPeerUnverifiedException -> DomainResult.TechnicalError(900)
        is JsonSyntaxException -> DomainResult.TechnicalError(901)
        else -> DomainResult.NetworkError
    }
}
