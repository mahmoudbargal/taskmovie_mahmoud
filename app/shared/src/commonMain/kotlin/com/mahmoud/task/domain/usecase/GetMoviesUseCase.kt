package com.mahmoud.task.domain.usecase

import com.mahmoud.task.domain.model.Movie
import com.mahmoud.task.domain.repository.MovieRepository

class GetMoviesUseCase(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(): List<Movie> = repository.getMovies()
}
