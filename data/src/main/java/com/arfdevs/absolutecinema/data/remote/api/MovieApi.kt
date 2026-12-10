package com.arfdevs.absolutecinema.data.remote.api

import com.arfdevs.absolutecinema.data.network.NetworkResultWrapper
import com.arfdevs.absolutecinema.data.remote.response.PopularMovieResponse
import com.arfdevs.absolutecinema.data.remote.response.PaginatedResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface MovieApi {
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("region") region: String = "ID"
    ): NetworkResultWrapper<PaginatedResponse<PopularMovieResponse>>
}
