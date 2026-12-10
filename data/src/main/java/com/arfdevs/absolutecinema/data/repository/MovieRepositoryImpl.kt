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
import com.arfdevs.absolutecinema.domain.model.GenreModel
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.model.PaginatedModel
import com.arfdevs.absolutecinema.domain.repository.MovieRepository
import com.arfdevs.absolutecinema.domain.result.DomainResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

class MovieRepositoryImpl(
    private val api: MovieApi,
    private val dispatcher: CoroutinesDispatcherProvider
) : MovieRepository {

    override fun getPopularMovies(): Flow<PagingData<MovieModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                GenericPagingSource { page ->
                    delay(250.milliseconds) // Padded coroutines to show loading state for append/prepend
                    when (val response = api.getPopularMovies(page = page)) {
                        is NetworkResultWrapper.Error -> throw Exception(response.message)
                        is NetworkResultWrapper.Exception -> throw response.throwable
                        is NetworkResultWrapper.Success -> {
                            PaginatedModel(
                                results = response.data?.pagedList?.map {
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

    override suspend fun getGenres(): DomainResult<GenreModel> = withContext(dispatcher.io) {
        val result = api.getMovieGenres()
        return@withContext processResponse(result) {
            DomainResult.Success(
                data = it.data.toDomain(),
                message = it.message
            )
        }
    }

    override fun getMoviesByGenre(
        withGenres: Int
    ): Flow<PagingData<MovieModel>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                prefetchDistance = 5,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                GenericPagingSource { page ->
                    delay(350.milliseconds) // Padded coroutines to show loading state for append/prepend
                    when (val response = api.getMoviesByGenre(page = page, withGenres = withGenres.toString())) {
                        is NetworkResultWrapper.Error -> throw Exception(response.message)
                        is NetworkResultWrapper.Exception -> throw response.throwable
                        is NetworkResultWrapper.Success -> {
                            PaginatedModel(
                                results = response.data?.pagedList?.map {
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
