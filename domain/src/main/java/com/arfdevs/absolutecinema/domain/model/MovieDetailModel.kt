package com.arfdevs.absolutecinema.domain.model

data class MovieDetailModel(
    val id: Int = 0,
    val backdropUrl: String = "",
    val posterUrl: String = "",
    val title: String = "",
    val tagline: String = "",
    val metaText: String = "",
    val genres: List<String> = emptyList(),
    val overview: String = "",
    val reviews: List<ReviewModel> = emptyList(),
    val showSeeMore: Boolean = false,
    val trailerKey: String = "", // YouTube video ID
)
