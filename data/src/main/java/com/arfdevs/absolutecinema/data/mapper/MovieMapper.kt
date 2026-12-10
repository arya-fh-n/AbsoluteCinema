package com.arfdevs.absolutecinema.data.mapper

import com.arfdevs.absolutecinema.data.remote.response.PopularMovieResponse
import com.arfdevs.absolutecinema.data.utils.orZero
import com.arfdevs.absolutecinema.domain.model.MovieModel

fun PopularMovieResponse?.toDomain(): MovieModel {
    return this?.run {
        MovieModel(
            id = id.orZero(),
            title = title.orEmpty(),
            overview = overview.orEmpty(),
            posterPath = posterPath.orEmpty(),
            backdropPath = backdropPath.orEmpty(),
            releaseDate = releaseDate.orEmpty(),
            voteAverage = voteAverage.orZero(),
            voteCount = voteCount.orZero()
        )
    } ?: MovieModel()
}
