package com.arfdevs.absolutecinema.domain.model

data class MovieModel(
    val id: Int = 0,
    val title: String = "",
    val overview: String = "",
    val posterPath: String = "",
    val backdropPath: String = "",
    val releaseDate: String = "",
    val voteAverage: Double = 0.0,
    val voteCount: Int = 0
)
