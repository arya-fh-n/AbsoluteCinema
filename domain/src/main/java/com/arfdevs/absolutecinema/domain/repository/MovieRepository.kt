package com.arfdevs.absolutecinema.domain.repository

import androidx.paging.PagingData
import com.arfdevs.absolutecinema.data.remote.request.MovieByGenreRequest
import com.arfdevs.absolutecinema.domain.model.GenreModel
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.result.DomainResult
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun getPopularMovies(): Flow<PagingData<MovieModel>>
    suspend fun getGenres(): DomainResult<GenreModel>
    suspend fun getMoviesByGenre(
        request: MovieByGenreRequest
    ): Flow<PagingData<MovieModel>>
}
