package com.arfdevs.absolutecinema.data.repository

import androidx.paging.PagingData
import com.arfdevs.absolutecinema.data.dispatcher.CoroutinesDispatcherProvider
import com.arfdevs.absolutecinema.data.mapper.toDomain
import com.arfdevs.absolutecinema.data.remote.api.MovieApi
import com.arfdevs.absolutecinema.data.utils.processResponse
import com.arfdevs.absolutecinema.domain.model.MovieDetailModel
import com.arfdevs.absolutecinema.domain.repository.MovieDetailRepository
import com.arfdevs.absolutecinema.domain.result.DomainResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MovieDetailRepositoryImpl(
    private val api: MovieApi,
    private val dispatcher: CoroutinesDispatcherProvider
): MovieDetailRepository {

    override suspend fun getDetails(
        movieId: Int
    ): DomainResult<MovieDetailModel> = withContext(dispatcher.io) {
        val result = api.getMovieDetail(movieId)
        return@withContext processResponse(result) {
            DomainResult.Success(
                data = it.data.toDomain(),
                message = it.message
            )
        }
    }

    override fun getReviews(movieId: Int): Flow<PagingData<Unit>> {
        TODO("Not yet implemented")
    }

}
