package com.moviedb.android.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.moviedb.android.ui.components.MovieDetailCard
import com.moviedb.android.ui.components.MovieTable
import com.moviedb.android.ui.components.ServerTimerBanner
import com.moviedb.android.ui.components.StatusBanner
import com.moviedb.android.viewmodel.MovieUiState
import com.moviedb.android.viewmodel.MovieViewModel

@Composable
fun AddMovieScreen(
    uiState: MovieUiState,
    viewModel: MovieViewModel
) {
    var movieIdText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ServerTimerBanner(
            serverIp = uiState.serverIp,
            serverPort = uiState.serverPort,
            contextPath = uiState.contextPath,
            timerText = uiState.formattedTimer,
            clockText = uiState.currentClock,
            onUpdateServer = viewModel::updateServerConfig
        )

        Text("Add a New Movie", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = movieIdText,
            onValueChange = { movieIdText = it },
            label = { Text("Movie ID (e.g., 110)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it },
            label = { Text("Year (e.g., 2020)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = director,
            onValueChange = { director = it },
            label = { Text("Director") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                val id = movieIdText.trim().toIntOrNull()
                val year = yearText.trim().toIntOrNull()
                if (id == null || year == null || title.isBlank() || director.isBlank()) {
                    validationError = "Please enter valid Movie ID, Title, Year, and Director."
                } else {
                    validationError = null
                    viewModel.addMovie(id, title, year, director)
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Movie")
        }

        if (uiState.isLoading) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        validationError?.let { StatusBanner(message = it, isError = true) }
        uiState.errorMessage?.let { StatusBanner(message = it, isError = true) }
        uiState.addMessage?.let { StatusBanner(message = it, isError = false) }
        uiState.lastAddedMovie?.let {
            MovieDetailCard(heading = "Created Movie Record", movie = it)
        }
    }
}

@Composable
fun FindMovieScreen(
    uiState: MovieUiState,
    viewModel: MovieViewModel
) {
    var movieIdText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ServerTimerBanner(
            serverIp = uiState.serverIp,
            serverPort = uiState.serverPort,
            contextPath = uiState.contextPath,
            timerText = uiState.formattedTimer,
            clockText = uiState.currentClock,
            onUpdateServer = viewModel::updateServerConfig
        )

        Text("Find Movie by ID", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = movieIdText,
            onValueChange = { movieIdText = it },
            label = { Text("Enter Movie ID") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val id = movieIdText.trim().toIntOrNull()
                if (id == null) {
                    validationError = "Please enter a valid numeric Movie ID."
                } else {
                    validationError = null
                    viewModel.findMovie(id)
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Find Movie")
        }

        if (uiState.isLoading) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        validationError?.let { StatusBanner(message = it, isError = true) }
        uiState.errorMessage?.let { StatusBanner(message = it, isError = true) }
        uiState.findStatusMessage?.let { StatusBanner(message = it, isError = false) }
        uiState.foundMovie?.let {
            MovieDetailCard(heading = "Movie Found", movie = it)
        }
    }
}

@Composable
fun AllMoviesScreen(
    uiState: MovieUiState,
    viewModel: MovieViewModel
) {
    LaunchedEffect(Unit) {
        viewModel.findAllMovies()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ServerTimerBanner(
            serverIp = uiState.serverIp,
            serverPort = uiState.serverPort,
            contextPath = uiState.contextPath,
            timerText = uiState.formattedTimer,
            clockText = uiState.currentClock,
            onUpdateServer = viewModel::updateServerConfig
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "All Movies (${uiState.allMovies.size})",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = { viewModel.findAllMovies() },
                enabled = !uiState.isLoading
            ) {
                Text("Refresh")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(modifier = Modifier.height(10.dp))
        }

        uiState.errorMessage?.let { StatusBanner(message = it, isError = true) }

        MovieTable(movies = uiState.allMovies)
    }
}

@Composable
fun UpdateMovieScreen(
    uiState: MovieUiState,
    viewModel: MovieViewModel
) {
    var movieIdText by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var yearText by remember { mutableStateOf("") }
    var director by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    // Pre-fill form when user clicks "Load"
    LaunchedEffect(uiState.loadedMovieForUpdate) {
        uiState.loadedMovieForUpdate?.let { movie ->
            movieIdText = movie.movieID.toString()
            title = movie.title
            yearText = movie.year.toString()
            director = movie.director
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ServerTimerBanner(
            serverIp = uiState.serverIp,
            serverPort = uiState.serverPort,
            contextPath = uiState.contextPath,
            timerText = uiState.formattedTimer,
            clockText = uiState.currentClock,
            onUpdateServer = viewModel::updateServerConfig
        )

        Text("Update Movie", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = movieIdText,
                onValueChange = { movieIdText = it },
                label = { Text("Movie ID") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(
                onClick = {
                    val id = movieIdText.trim().toIntOrNull()
                    if (id == null) {
                        validationError = "Enter a valid Movie ID to load."
                    } else {
                        validationError = null
                        viewModel.loadMovieForUpdate(id)
                    }
                },
                enabled = !uiState.isLoading
            ) {
                Text("Load")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title (leave blank to keep current)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = yearText,
            onValueChange = { yearText = it },
            label = { Text("Year (leave blank to keep current)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = director,
            onValueChange = { director = it },
            label = { Text("New Director") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = {
                val id = movieIdText.trim().toIntOrNull()
                if (id == null) {
                    validationError = "Please enter a valid numeric Movie ID."
                } else {
                    validationError = null
                    val parsedYear = yearText.trim().toIntOrNull() ?: 0
                    viewModel.updateMovie(id, title, parsedYear, director)
                }
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Update Movie")
        }

        if (uiState.isLoading) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        validationError?.let { StatusBanner(message = it, isError = true) }
        uiState.errorMessage?.let { StatusBanner(message = it, isError = true) }
        uiState.updateMessage?.let { StatusBanner(message = it, isError = false) }
        uiState.lastUpdatedMovie?.let {
            MovieDetailCard(heading = "Updated Movie Record", movie = it)
        }
    }
}

@Composable
fun DeleteMovieScreen(
    uiState: MovieUiState,
    viewModel: MovieViewModel
) {
    var movieIdText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        ServerTimerBanner(
            serverIp = uiState.serverIp,
            serverPort = uiState.serverPort,
            contextPath = uiState.contextPath,
            timerText = uiState.formattedTimer,
            clockText = uiState.currentClock,
            onUpdateServer = viewModel::updateServerConfig
        )

        Text("Delete Movie", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = movieIdText,
            onValueChange = { movieIdText = it },
            label = { Text("Movie ID to Delete") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val id = movieIdText.trim().toIntOrNull()
                if (id == null) {
                    validationError = "Please enter a valid numeric Movie ID."
                } else {
                    validationError = null
                    viewModel.deleteMovie(id)
                }
            },
            enabled = !uiState.isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC2626),
                contentColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete Movie")
        }

        if (uiState.isLoading) {
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
        }

        validationError?.let { StatusBanner(message = it, isError = true) }
        uiState.errorMessage?.let { StatusBanner(message = it, isError = true) }

        // Requirement 4E & 10: Show deletion confirmation message AND remaining movies in a table
        uiState.deleteResponse?.let { result ->
            StatusBanner(message = result.message, isError = false)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Remaining Movies (${result.remainingMovies.size})",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            MovieTable(movies = result.remainingMovies)
        }
    }
}
