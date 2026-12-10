package com.arfdevs.absolutecinema.data.remote.response

import com.google.gson.annotations.SerializedName

data class MovieDetailResponse(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("overview") val overview: String? = null,
    @SerializedName("backdrop_path") val backdropPath: String? = null,
    @SerializedName("poster_path") val posterPath: String? = null,
    @SerializedName("release_date") val releaseDate: String? = null,
    @SerializedName("runtime") val runtime: Int? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("vote_average") val voteAverage: Double? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    @SerializedName("genres") val genres: List<GenreItem?>? = null,
    @SerializedName("reviews") val reviews: ReviewsResponse? = null,
    @SerializedName("videos") val videos: VideosResponse? = null,
) {
    data class GenreItem(
        @SerializedName("id") val id: Int? = null,
        @SerializedName("name") val name: String? = null,
    )

    data class ReviewsResponse(
        @SerializedName("page") val page: Int? = null,
        @SerializedName("results") val results: List<ReviewResponse?>? = null,
        @SerializedName("total_pages") val totalPages: Int? = null,
        @SerializedName("total_results") val totalResults: Int? = null,
    )

    data class ReviewResponse(
        @SerializedName("id") val id: String? = null,
        @SerializedName("author") val author: String? = null,
        @SerializedName("author_details") val authorDetails: AuthorDetails? = null,
        @SerializedName("content") val content: String? = null,
        @SerializedName("created_at") val createdAt: String? = null,
        @SerializedName("url") val url: String? = null,
    )

    data class AuthorDetails(
        @SerializedName("name") val name: String? = null,
        @SerializedName("username") val username: String? = null,
        @SerializedName("avatar_path") val avatarPath: String? = null,
        @SerializedName("rating") val rating: Double? = null,
    )

    data class VideosResponse(
        @SerializedName("results") val results: List<VideoResponse?>? = null,
    )

    data class VideoResponse(
        @SerializedName("id") val id: String? = null,
        @SerializedName("key") val key: String? = null,
        @SerializedName("name") val name: String? = null,
        @SerializedName("site") val site: String? = null,
        @SerializedName("type") val type: String? = null,
        @SerializedName("official") val official: Boolean? = null,
        @SerializedName("published_at") val publishedAt: String? = null,
    )

}

