package com.arfdevs.absolutecinema.data.repository

import com.arfdevs.absolutecinema.data.dispatcher.CoroutinesDispatcherProvider
import com.arfdevs.absolutecinema.data.mapper.toDomain
import com.arfdevs.absolutecinema.data.remote.api.MovieApi
import com.arfdevs.absolutecinema.data.utils.processResponse
import com.arfdevs.absolutecinema.domain.model.MovieModel
import com.arfdevs.absolutecinema.domain.repository.MovieRepository
import com.arfdevs.absolutecinema.domain.result.DomainResult
import kotlinx.coroutines.withContext

class MovieRepositoryImpl(
    private val api: MovieApi,
    private val dispatcher: CoroutinesDispatcherProvider
) : MovieRepository {

    override suspend fun getPopularMovies(): DomainResult<List<MovieModel>> =
        withContext(dispatcher.io) {
            val result = api.getPopularMovies()
            return@withContext processResponse(result) { success ->
                val movieResponses = success.data?.results.orEmpty()
                val domainModels = movieResponses.map { it.toDomain() }
                DomainResult.Success(domainModels, success.message)
            }
        }
}
