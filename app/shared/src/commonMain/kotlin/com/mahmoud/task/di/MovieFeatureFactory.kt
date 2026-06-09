package com.mahmoud.task.di

import com.mahmoud.task.data.remote.KtorMovieRemoteDataSource
import com.mahmoud.task.data.remote.createMovieHttpClient
import com.mahmoud.task.data.repository.MovieRepositoryImpl
import com.mahmoud.task.domain.repository.MovieRepository
import com.mahmoud.task.domain.usecase.GetMoviesUseCase
import com.mahmoud.task.platform.moviesApiBaseUrls

object MovieFeatureFactory {
    private val repository: MovieRepository by lazy {
        MovieRepositoryImpl(
            remoteDataSource = KtorMovieRemoteDataSource(
                httpClient = createMovieHttpClient(),
                baseUrls = moviesApiBaseUrls,
            ),
        )
    }

    fun createGetMoviesUseCase(): GetMoviesUseCase =
        GetMoviesUseCase(repository)
}
