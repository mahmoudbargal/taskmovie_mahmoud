package com.mahmoud.task.data.remote

import com.mahmoud.task.core.model.MovieDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException

class KtorMovieRemoteDataSource(
    private val httpClient: HttpClient,
    private val baseUrls: List<String>,
) : MovieRemoteDataSource {

    override suspend fun getMovies(): List<MovieDto> {
        var lastFailure: Throwable? = null

        for (baseUrl in baseUrls.distinct()) {
            val moviesEndpoint = endpoint(baseUrl, "movies")
            try {
                println("MovieApi: GET $moviesEndpoint")
                val movies = httpClient.get(moviesEndpoint).body<List<MovieDto>>()
                println("MovieApi: SUCCESS $moviesEndpoint (${movies.size} movies)")
                return movies
            } catch (throwable: Throwable) {
                if (throwable is CancellationException) throw throwable
                println("MovieApi: FAILED $moviesEndpoint - ${throwable.message}")
                lastFailure = throwable
            }
        }

        throw IllegalStateException(
            "Could not connect to any movie API URL: ${baseUrls.joinToString()}",
            lastFailure,
        )
    }

    private fun endpoint(baseUrl: String, path: String): String =
        "${baseUrl.trimEnd('/')}/${path.trimStart('/')}"
}
