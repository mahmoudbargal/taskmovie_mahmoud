package com.mahmoud.task.presentation.movies

import com.mahmoud.task.domain.model.Movie

data class MoviesUiState(
    val isLoading: Boolean = true,
    val movies: List<Movie> = emptyList(),
    val errorMessage: String? = null,
)
