package com.arfdevs.absolutecinema.data.network

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.Request
import okio.Timeout
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

internal class NetworkResponseCall<T>(
    private val delegate: Call<T>
) : Call<NetworkResultWrapper<T?>> {

    override fun clone(): Call<NetworkResultWrapper<T?>> =
        NetworkResponseCall(delegate.clone())

    override fun execute(): Response<NetworkResultWrapper<T?>> =
        throw UnsupportedOperationException("Does not support execute command")

    override fun enqueue(callback: Callback<NetworkResultWrapper<T?>>) =
        delegate.enqueue(object : Callback<T> {
            override fun onResponse(
                call: Call<T>,
                response: Response<T>
            ) {
                val body = response.body()
                val headers = response.headers().toMultimap()

                if (!response.isSuccessful || body == null) {
                    val errorJson = parseJson(response)
                    val errorResponse = parseErrorResponse(errorJson)
                    val message = errorResponse.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "Unknown Error"
                    val code = errorResponse.statusCode?.takeIf { it != 0 }
                        ?: response.code()

                    processErrorResponse(message, code, headers, errorJson)
                    return
                }

                val result = NetworkResultWrapper.Success(
                    code = response.code(),
                    data = body,
                    message = "Success",
                    headers = headers
                )

                respond(callback, result)
            }

            private fun parseErrorResponse(jsonObject: JsonObject): ErrorResponse {
                return try {
                    Gson().fromJson(jsonObject, ErrorResponse::class.java) ?: ErrorResponse()
                } catch (e: Exception) {
                    ErrorResponse()
                }
            }

            private fun processErrorResponse(
                message: String,
                code: Int,
                headers: Map<String, List<String>>,
                data: JsonObject
            ) {
                respond(
                    callback,
                    NetworkResultWrapper.Error(
                        code = code,
                        message = message,
                        data = data.takeIf { !it.entrySet().isEmpty() },
                        headers = headers
                    )
                )
            }

            override fun onFailure(call: Call<T>, t: Throwable) {
                respond(
                    callback,
                    NetworkResultWrapper.Exception(t)
                )
            }
        })

    override fun isExecuted(): Boolean = delegate.isExecuted
    override fun cancel() = delegate.cancel()
    override fun isCanceled(): Boolean = delegate.isCanceled
    override fun request(): Request = delegate.request()
    override fun timeout(): Timeout = delegate.timeout()

    private fun String.containsExpiredSubstring() = listOf(
        this.contains("invalid", true),
        this.contains("expired", true)
    ).any { it }

    private fun respond(
        callback: Callback<NetworkResultWrapper<T?>>,
        result: NetworkResultWrapper<T?>
    ) {
        Log.d("SIG_DEBUG", "respond: $result")
        return callback.onResponse(this@NetworkResponseCall, Response.success(result))
    }

    internal fun parseJson(response: Response<T>): JsonObject {
        return try {
            val errorString = response.errorBody()?.string()
            if (!errorString.isNullOrBlank()) {
                JsonParser.parseString(errorString).asJsonObject
            } else {
                JsonObject()
            }
        } catch (e: Exception) {
            JsonObject()
        }
    }
}
