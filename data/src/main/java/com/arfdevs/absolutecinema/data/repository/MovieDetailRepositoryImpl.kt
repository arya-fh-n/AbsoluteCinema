package com.arfdevs.absolutecinema.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.arfdevs.absolutecinema.data.dispatcher.CoroutinesDispatcherProvider
import com.arfdevs.absolutecinema.data.mapper.toDomain
import com.arfdevs.absolutecinema.data.network.NetworkResultWrapper
import com.arfdevs.absolutecinema.data.remote.api.MovieApi
import com.arfdevs.absolutecinema.data.utils.orZero
import com.arfdevs.absolutecinema.data.utils.processResponse
import com.arfdevs.absolutecinema.domain.base.GenericPagingSource
import com.arfdevs.absolutecinema.domain.model.MovieDetailModel
import com.arfdevs.absolutecinema.domain.model.PaginatedModel
import com.arfdevs.absolutecinema.domain.model.ReviewModel
import com.arfdevs.absolutecinema.domain.repository.MovieDetailRepository
import com.arfdevs.absolutecinema.domain.result.DomainResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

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

    override fun getReviews(
        movieId: Int
    ): Flow<PagingData<ReviewModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                initialLoadSize = 10,
                prefetchDistance = 4,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                GenericPagingSource { page ->
                    delay(500.milliseconds) // Padded coroutines to show loading state for append/prepend
                    when (val response = api.getReviews(page = page, movieId = movieId)) {
                        is NetworkResultWrapper.Error -> throw Exception(response.message)
                        is NetworkResultWrapper.Exception -> throw response.throwable
                        is NetworkResultWrapper.Success -> {
                            PaginatedModel(
                                results = response.data?.pagedList?.mapNotNull {
                                    it.toDomain()
                                } ?: emptyList(),
                                page = response.data?.page.orZero(),
                                totalPages = response.data?.totalPages.orZero(),
                                totalResults = response.data?.totalResults.orZero()
                            )
                        }
                    }
                }
            }
        ).flow
    }

}
