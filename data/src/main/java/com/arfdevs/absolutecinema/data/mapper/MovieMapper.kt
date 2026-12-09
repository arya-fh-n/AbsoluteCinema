package com.arfdevs.absolutecinema.data.mapper

import com.arfdevs.absolutecinema.data.remote.response.MovieResponse
import com.arfdevs.absolutecinema.domain.model.MovieModel

fun MovieResponse.toDomain(): MovieModel {
    return MovieModel(
        id = id,
        title = title.orEmpty(),
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate.orEmpty(),
        voteAverage = voteAverage ?: 0.0,
        voteCount = voteCount ?: 0
    )
}
