package com.mahmoud.task.presentation.movies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mahmoud.task.di.MovieFeatureFactory
import com.mahmoud.task.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MoviesViewModel(
    private val getMoviesUseCase: GetMoviesUseCase = MovieFeatureFactory.createGetMoviesUseCase(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoviesUiState())
    val uiState: StateFlow<MoviesUiState> = _uiState.asStateFlow()

    init {
        loadMovies()
    }

    fun loadMovies() {
        viewModelScope.launch {
            _uiState.update { currentState ->
                currentState.copy(isLoading = true, errorMessage = null)
            }

            try {
                val movies = getMoviesUseCase()
                _uiState.update {
                    it.copy(isLoading = false, movies = movies, errorMessage = null)
                }
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.toUserMessage(),
                    )
                }
            }
        }
    }

    private fun Throwable.toUserMessage(): String {
        val detail = message?.takeIf { it.isNotBlank() }
        return detail?.let { "Could not load movies. $it" }
            ?: "Could not load movies. Make sure the Ktor server is running."
    }
}
