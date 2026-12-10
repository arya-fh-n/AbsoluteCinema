package com.arfdevs.absolutecinema.data.mapper

import com.arfdevs.absolutecinema.data.remote.response.MovieGenresResponse
import com.arfdevs.absolutecinema.data.remote.response.PopularMoviesResponse
import com.arfdevs.absolutecinema.data.utils.orZero
import com.arfdevs.absolutecinema.domain.model.GenreItemModel
import com.arfdevs.absolutecinema.domain.model.GenreModel
import com.arfdevs.absolutecinema.domain.model.MovieModel

fun PopularMoviesResponse?.toDomain(): MovieModel {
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

fun MovieGenresResponse?.toDomain(): GenreModel {
    return this?.run {
        GenreModel(
            genres?.map {
                GenreItemModel(
                    id = it?.id.orZero(),
                    name = it?.name.orEmpty()
                )
            } ?: emptyList()
        )
    } ?: GenreModel()
}
