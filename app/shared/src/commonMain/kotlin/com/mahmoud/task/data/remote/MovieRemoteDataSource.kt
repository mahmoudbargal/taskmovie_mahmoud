package com.mahmoud.task.data.remote

import com.mahmoud.task.core.model.MovieDto

interface MovieRemoteDataSource {
    suspend fun getMovies(): List<MovieDto>
}
