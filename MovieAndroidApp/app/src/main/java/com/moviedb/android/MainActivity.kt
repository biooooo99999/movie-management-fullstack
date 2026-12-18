package com.moviedb.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.moviedb.android.ui.screens.AddMovieScreen
import com.moviedb.android.ui.screens.AllMoviesScreen
import com.moviedb.android.ui.screens.DeleteMovieScreen
import com.moviedb.android.ui.screens.FindMovieScreen
import com.moviedb.android.ui.screens.UpdateMovieScreen
import com.moviedb.android.viewmodel.MovieViewModel

private data class NavTab(
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MovieManagerApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieManagerApp(viewModel: MovieViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        NavTab("Add", Icons.Default.AddCircle),
        NavTab("Find", Icons.Default.Search),
        NavTab("All", Icons.Default.List),
        NavTab("Update", Icons.Default.Edit),
        NavTab("Delete", Icons.Default.Delete)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MovieDB Manager") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = {
                            selectedTab = index
                            viewModel.clearError()
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                0 -> AddMovieScreen(uiState = uiState, viewModel = viewModel)
                1 -> FindMovieScreen(uiState = uiState, viewModel = viewModel)
                2 -> AllMoviesScreen(uiState = uiState, viewModel = viewModel)
                3 -> UpdateMovieScreen(uiState = uiState, viewModel = viewModel)
                4 -> DeleteMovieScreen(uiState = uiState, viewModel = viewModel)
            }
        }
    }
}
