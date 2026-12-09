package com.arfdevs.absolutecinema.domain.repository

import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.result.DomainResult

interface MovieRepository {
    suspend fun getPopularMovies(): DomainResult<List<MovieModel>>
}
