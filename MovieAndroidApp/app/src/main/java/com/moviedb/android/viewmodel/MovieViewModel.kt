package com.moviedb.android.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.moviedb.android.model.ApiResponse
import com.moviedb.android.model.DeleteResponse
import com.moviedb.android.model.Movie
import com.moviedb.android.network.ApiClient
import com.moviedb.android.network.MovieApiService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class MovieUiState(
    // Shared header state (shown on every page)
    val serverIp: String = ApiClient.DEFAULT_SERVER_IP,
    val serverPort: String = ApiClient.DEFAULT_PORT,
    val contextPath: String = ApiClient.DEFAULT_CONTEXT_PATH,
    val elapsedSeconds: Long = 0L,
    val currentClock: String = "",

    // Loading & error
    val isLoading: Boolean = false,
    val errorMessage: String? = null,

    // Page 1: Add Movie
    val addMessage: String? = null,
    val lastAddedMovie: Movie? = null,

    // Page 2: Find Movie
    val foundMovie: Movie? = null,
    val findStatusMessage: String? = null,

    // Page 3: All Movies
    val allMovies: List<Movie> = emptyList(),

    // Page 4: Update Movie
    val loadedMovieForUpdate: Movie? = null,
    val updateMessage: String? = null,
    val lastUpdatedMovie: Movie? = null,

    // Page 5: Delete Movie
    val deleteResponse: DeleteResponse? = null
) {
    val fullServerUrl: String
        get() = ApiClient.buildBaseUrl(serverIp, serverPort, contextPath)

    val formattedTimer: String
        get() {
            val hours = elapsedSeconds / 3600
            val minutes = (elapsedSeconds % 3600) / 60
            val seconds = elapsedSeconds % 60
            return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
        }
}

class MovieViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MovieUiState())
    val uiState: StateFlow<MovieUiState> = _uiState.asStateFlow()

    private val gson = Gson()
    private val clockFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        startLiveTimer()
    }

    private fun startLiveTimer() {
        viewModelScope.launch {
            while (true) {
                val now = clockFormat.format(Date())
                _uiState.update { state ->
                    state.copy(
                        elapsedSeconds = state.elapsedSeconds + 1,
                        currentClock = now
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun api(): MovieApiService {
        val state = _uiState.value
        return ApiClient.createService(state.serverIp, state.serverPort, state.contextPath)
    }

    fun updateServerConfig(ip: String, port: String, contextPath: String) {
        _uiState.update {
            it.copy(
                serverIp = ip.trim().ifEmpty { ApiClient.DEFAULT_SERVER_IP },
                serverPort = port.trim().ifEmpty { ApiClient.DEFAULT_PORT },
                contextPath = contextPath.trim(),
                errorMessage = null
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun addMovie(movieID: Int, title: String, year: Int, director: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, addMessage = null)
            }
            try {
                val movie = Movie(movieID, title.trim(), year, director.trim())
                val response = api().addMovie(movie)
                if (response.isSuccessful) {
                    val body = response.body()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            addMessage = body?.message ?: "Movie added successfully.",
                            lastAddedMovie = body?.movie ?: movie
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = extractError(response))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Connection failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun findMovie(movieID: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, foundMovie = null, findStatusMessage = null)
            }
            try {
                val response = api().findMovie(movieID)
                if (response.isSuccessful) {
                    val movie = response.body()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            foundMovie = movie,
                            findStatusMessage = if (movie != null) "Movie found (ID: $movieID)." else "No movie returned."
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = extractError(response))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Connection failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun findAllMovies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = api().findAllMovies()
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            allMovies = response.body() ?: emptyList()
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = extractError(response))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Connection failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun loadMovieForUpdate(movieID: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, loadedMovieForUpdate = null)
            }
            try {
                val response = api().findMovie(movieID)
                if (response.isSuccessful) {
                    _uiState.update {
                        it.copy(isLoading = false, loadedMovieForUpdate = response.body())
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = extractError(response))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Connection failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun updateMovie(movieID: Int, title: String, year: Int, director: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, updateMessage = null, lastUpdatedMovie = null)
            }
            try {
                val movie = Movie(movieID, title.trim(), year, director.trim())
                val response = api().updateMovie(movieID, movie)
                if (response.isSuccessful) {
                    val body = response.body()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            updateMessage = body?.message ?: "Movie updated successfully.",
                            lastUpdatedMovie = body?.movie ?: movie
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = extractError(response))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Connection failed: ${e.localizedMessage}")
                }
            }
        }
    }

    fun deleteMovie(movieID: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null, deleteResponse = null)
            }
            try {
                val response = api().deleteMovie(movieID)
                if (response.isSuccessful) {
                    val body = response.body()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            deleteResponse = body,
                            allMovies = body?.remainingMovies ?: it.allMovies
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = extractError(response))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Connection failed: ${e.localizedMessage}")
                }
            }
        }
    }

    private fun extractError(response: Response<*>): String {
        val raw = response.errorBody()?.string()
        if (!raw.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(raw, ApiResponse::class.java)
                if (!parsed?.message.isNullOrBlank()) {
                    return parsed.message
                }
            } catch (_: Exception) {
                // Fall back to HTTP status
            }
        }
        return "HTTP ${response.code()}: ${response.message()}"
    }
}
