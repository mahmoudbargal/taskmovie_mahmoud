package com.mahmoud.task.data.repository

import com.mahmoud.task.data.remote.MovieRemoteDataSource
import com.mahmoud.task.domain.model.Movie
import com.mahmoud.task.domain.repository.MovieRepository

class MovieRepositoryImpl(
    private val remoteDataSource: MovieRemoteDataSource,
) : MovieRepository {

    override suspend fun getMovies(): List<Movie> =
        remoteDataSource.getMovies().map { it.toDomain() }
}
