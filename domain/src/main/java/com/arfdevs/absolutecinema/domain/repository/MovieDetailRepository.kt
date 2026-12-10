package com.arfdevs.absolutecinema.domain.repository

import androidx.paging.PagingData
import com.arfdevs.absolutecinema.domain.model.MovieDetailModel
import com.arfdevs.absolutecinema.domain.model.ReviewModel
import com.arfdevs.absolutecinema.domain.result.DomainResult
import kotlinx.coroutines.flow.Flow

interface MovieDetailRepository {
    suspend fun getDetails(movieId: Int): DomainResult<MovieDetailModel>
    fun getReviews(movieId: Int): Flow<PagingData<ReviewModel>>
}
