package com.arfdevs.absolutecinema.data.remote.response

import com.google.gson.annotations.SerializedName
import kotlin.Int

data class PaginatedResponse<T>(
    @SerializedName("page") val page: Int?,
    @SerializedName("results") val pagedList: List<T?>? = null,
    @SerializedName("total_pages") val totalPages: Int?,
    @SerializedName("total_results") val totalResults: Int?
)
