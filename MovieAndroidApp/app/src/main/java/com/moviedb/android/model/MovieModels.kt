package com.moviedb.android.model

data class Movie(
    val movieID: Int = 0,
    val title: String = "",
    val year: Int = 0,
    val director: String = ""
)

data class ApiResponse(
    val message: String = "",
    val movie: Movie? = null
)

data class DeleteResponse(
    val message: String = "",
    val remainingMovies: List<Movie> = emptyList()
)
