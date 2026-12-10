package com.arfdevs.absolutecinema.domain.repository

import androidx.paging.PagingData
import com.arfdevs.absolutecinema.domain.model.MovieModel
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun getPopularMovies(): Flow<PagingData<MovieModel>>
}
