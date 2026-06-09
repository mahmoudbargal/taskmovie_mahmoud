package com.mahmoud.task

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil3.compose.AsyncImage
import com.mahmoud.task.domain.model.Movie
import com.mahmoud.task.presentation.movies.MoviesUiState
import com.mahmoud.task.presentation.movies.MoviesViewModel

private val MovieColorScheme = lightColorScheme(
    primary = Color(0xFF1E3A5F),
    onPrimary = Color.White,
    secondary = Color(0xFFB85C38),
    tertiary = Color(0xFF4F7A5A),
    background = Color(0xFFFAFAF7),
    onBackground = Color(0xFF171717),
    surface = Color.White,
    onSurface = Color(0xFF171717),
    surfaceVariant = Color(0xFFECE7DF),
    onSurfaceVariant = Color(0xFF5B5B5B),
    error = Color(0xFFB3261E),
    errorContainer = Color(0xFFFFEDEA),
    onErrorContainer = Color(0xFF5F1712),
)

private val MoviesViewModelFactory = viewModelFactory {
    initializer {
        MoviesViewModel()
    }
}

@Composable
fun App() {
    MaterialTheme(colorScheme = MovieColorScheme) {
        val viewModel: MoviesViewModel = viewModel(factory = MoviesViewModelFactory)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        MoviesScreen(
            uiState = uiState,
            onRetry = viewModel::loadMovies,
        )
    }
}

@Composable
private fun MoviesScreen(
    uiState: MoviesUiState,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeContentPadding(),
    ) {
        MoviesHeader(movieCount = uiState.movies.size)

        when {
            uiState.isLoading && uiState.movies.isEmpty() -> LoadingState()
            uiState.errorMessage != null && uiState.movies.isEmpty() -> ErrorState(
                message = uiState.errorMessage,
                onRetry = onRetry,
            )
            uiState.movies.isEmpty() -> EmptyState(onRetry = onRetry)
            else -> MovieList(
                uiState = uiState,
                onRetry = onRetry,
            )
        }
    }
}

@Composable
private fun MoviesHeader(movieCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "Movie Catalog",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = if (movieCount == 0) {
                "Fetching curated picks from the API"
            } else {
                "$movieCount movies from the API"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun MovieList(
    uiState: MoviesUiState,
    onRetry: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (uiState.errorMessage != null) {
            item {
                InlineError(
                    message = uiState.errorMessage,
                    onRetry = onRetry,
                )
            }
        }

        items(
            items = uiState.movies,
            key = { movie -> movie.id },
        ) { movie ->
            MovieCard(movie = movie)
        }
    }
}

@Composable
private fun MovieCard(movie: Movie) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            PosterImage(movie = movie)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${movie.releaseYear} | ${movie.genre} | ${movie.runtimeMinutes} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = movie.overview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
                RatingPill(rating = movie.rating)
            }
        }
    }
}

@Composable
private fun PosterImage(movie: Movie) {
    Box(
        modifier = Modifier
            .width(82.dp)
            .height(124.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(movie.posterColor()),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = movie.title.initials(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
        )
        AsyncImage(
            model = movie.posterUrl,
            contentDescription = "${movie.title} poster",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun RatingPill(rating: Double) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = "$rating/10",
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun LoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = "Loading movies",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        ErrorPanel(
            title = "Unable to load movies",
            message = message,
            onRetry = onRetry,
        )
    }
}

@Composable
private fun EmptyState(onRetry: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        ErrorPanel(
            title = "No movies found",
            message = "The API returned an empty list.",
            onRetry = onRetry,
        )
    }
}

@Composable
private fun InlineError(
    message: String,
    onRetry: () -> Unit,
) {
    ErrorPanel(
        title = "Refresh failed",
        message = message,
        onRetry = onRetry,
    )
}

@Composable
private fun ErrorPanel(
    title: String,
    message: String,
    onRetry: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.errorContainer,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
            Spacer(modifier = Modifier.height(2.dp))
            OutlinedButton(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}

private fun Movie.posterColor(): Color =
    when (id % 5) {
        0 -> Color(0xFF6B4E71)
        1 -> Color(0xFF1E3A5F)
        2 -> Color(0xFFB85C38)
        3 -> Color(0xFF4F7A5A)
        else -> Color(0xFF7A4E2D)
    }

private fun String.initials(): String =
    split(" ", "-", ":")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString(separator = "") { word -> word.first().uppercase() }

@Preview
@Composable
private fun MoviesScreenPreview() {
    MaterialTheme(colorScheme = MovieColorScheme) {
        MoviesScreen(
            uiState = MoviesUiState(
                isLoading = false,
                movies = listOf(
                    Movie(
                        id = 1,
                        title = "The Grand Budapest Hotel",
                        releaseYear = 2014,
                        genre = "Adventure Comedy",
                        rating = 8.1,
                        runtimeMinutes = 99,
                        posterUrl = "",
                        overview = "A concierge and his lobby boy become tangled in a theft, a family fortune, and a changing Europe.",
                    ),
                ),
            ),
            onRetry = {},
        )
    }
}
