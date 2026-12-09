package com.arfdevs.absolutecinema.domain.result

sealed class DomainResult<out Result> {
    data class Success<Result>(val data: Result, val message: String = "") : DomainResult<Result>()
    data class TechnicalError(val code: Int) : DomainResult<Nothing>()
    data class EmptyState(
        val message: String?,
        val responseStatusCode: Int? = 0,
    ) : DomainResult<Nothing>()

    data class ErrorState<Result>(
        val message: String? = "",
        val responseStatusCode: Int? = 0,
    ) : DomainResult<Result>()

    data object NetworkError : DomainResult<Nothing>()
}
