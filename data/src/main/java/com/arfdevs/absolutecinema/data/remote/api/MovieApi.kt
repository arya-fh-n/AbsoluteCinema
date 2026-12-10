package com.arfdevs.absolutecinema.data.remote.api

import com.arfdevs.absolutecinema.data.network.NetworkResultWrapper
import com.arfdevs.absolutecinema.data.remote.response.MovieDetailResponse
import com.arfdevs.absolutecinema.data.remote.response.MovieGenresResponse
import com.arfdevs.absolutecinema.data.remote.response.PopularMoviesResponse
import com.arfdevs.absolutecinema.data.remote.response.PaginatedResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApi {
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("region") region: String = "ID"
    ): NetworkResultWrapper<PaginatedResponse<PopularMoviesResponse>>

    @GET("genre/movie/list")
    suspend fun getMovieGenres(
        @Query("language") language: String = "en"
    ): NetworkResultWrapper<MovieGenresResponse>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") appendToResponse: String = "reviews,videos",
        @Query("language") language: String = "en-US"
    ): NetworkResultWrapper<MovieDetailResponse>


}
