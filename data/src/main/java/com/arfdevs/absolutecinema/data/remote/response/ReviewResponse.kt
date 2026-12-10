package com.arfdevs.absolutecinema.data.remote.response

import com.google.gson.annotations.SerializedName

data class ReviewResponse(
    @SerializedName("id") val id: String? = null,
    @SerializedName("author") val author: String? = null,
    @SerializedName("author_details") val authorDetails: AuthorDetails? = null,
    @SerializedName("content") val content: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("url") val url: String? = null,
) {
    data class AuthorDetails(
        @SerializedName("name") val name: String? = null,
        @SerializedName("username") val username: String? = null,
        @SerializedName("avatar_path") val avatarPath: String? = null,
        @SerializedName("rating") val rating: Double? = null,
    )
}
