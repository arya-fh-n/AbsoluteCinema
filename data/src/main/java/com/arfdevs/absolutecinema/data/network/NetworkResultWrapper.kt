package com.arfdevs.absolutecinema.data.network

import com.google.gson.JsonObject

sealed class NetworkResultWrapper<out T> {
    data class Success<T>(
        val code: Int,
        val message: String,
        val data: T?,
        val headers: Map<String, List<String>>
    ) : NetworkResultWrapper<T>()

    data class Error<T>(
        val code: Int,
        val message: String,
        val data: JsonObject?,
        val headers: Map<String, List<String>>
    ) : NetworkResultWrapper<T>()

    data class Exception<T>(val throwable: Throwable) : NetworkResultWrapper<T>()
}
