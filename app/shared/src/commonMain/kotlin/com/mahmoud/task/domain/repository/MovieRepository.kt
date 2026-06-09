package com.mahmoud.task.domain.repository

import com.mahmoud.task.domain.model.Movie

interface MovieRepository {
    suspend fun getMovies(): List<Movie>
}
