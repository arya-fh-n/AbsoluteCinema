package com.arfdevs.absolutecinema.data.network

import com.google.gson.annotations.SerializedName

data class ErrorResponse(
    @SerializedName("success") val success: Boolean? = false,
    @SerializedName("status_code") val statusCode: Int? = 0,
    @SerializedName("status_message") val errorMessage: String? = ""
)
