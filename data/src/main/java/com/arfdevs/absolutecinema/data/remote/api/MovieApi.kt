package com.arfdevs.absolutecinema.data.remote.api

import com.arfdevs.absolutecinema.data.network.NetworkResultWrapper
import com.arfdevs.absolutecinema.data.remote.response.MovieDetailResponse
import com.arfdevs.absolutecinema.data.remote.response.MovieGenresResponse
import com.arfdevs.absolutecinema.data.remote.response.MovieResponse
import com.arfdevs.absolutecinema.data.remote.response.PaginatedResponse
import com.arfdevs.absolutecinema.data.remote.response.ReviewResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApi {
    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("page") page: Int = 1,
        @Query("region") region: String = "ID"
    ): NetworkResultWrapper<PaginatedResponse<MovieResponse>>

    @GET("genre/movie/list")
    suspend fun getMovieGenres(
        @Query("language") language: String = "en"
    ): NetworkResultWrapper<MovieGenresResponse>

    @GET("discover/movie")
    suspend fun getMoviesByGenre(
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("include_video") includeVideo: Boolean = false,
        @Query("language") language: String = "en-US",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_release_type") withReleaseType: String = "2|3",
        @Query("page") page: Int = 1,
        @Query("with_genres") withGenres: String,
    ): NetworkResultWrapper<PaginatedResponse<MovieResponse>>

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int,
        @Query("append_to_response") appendToResponse: String = "reviews,videos",
        @Query("language") language: String = "en-US"
    ): NetworkResultWrapper<MovieDetailResponse>

    @GET("movie/{movie_id}/reviews")
    suspend fun getReviews(
        @Path("movie_id") movieId: Int,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1,
    ): NetworkResultWrapper<PaginatedResponse<ReviewResponse>>


}
