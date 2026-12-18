package com.moviedb.android.network

import com.moviedb.android.model.ApiResponse
import com.moviedb.android.model.DeleteResponse
import com.moviedb.android.model.Movie
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface MovieApiService {

    @POST("movies")
    suspend fun addMovie(@Body movie: Movie): Response<ApiResponse>

    @GET("movies/{id}")
    suspend fun findMovie(@Path("id") id: Int): Response<Movie>

    @GET("movies")
    suspend fun findAllMovies(): Response<List<Movie>>

    @PUT("movies/{id}")
    suspend fun updateMovie(@Path("id") id: Int, @Body movie: Movie): Response<ApiResponse>

    @DELETE("movies/{id}")
    suspend fun deleteMovie(@Path("id") id: Int): Response<DeleteResponse>
}
