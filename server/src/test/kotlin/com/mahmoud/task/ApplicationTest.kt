package com.mahmoud.task

import com.mahmoud.task.core.model.MovieDto
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.server.testing.*
import kotlinx.serialization.json.Json
import kotlin.test.*

class ApplicationTest {

    @Test
    fun rootExplainsTheMovieEndpoint() = testApplication {
        application {
            module()
        }

        val response = client.get("/")

        assertEquals(HttpStatusCode.OK, response.status)
        assertTrue(response.bodyAsText().contains("GET /movies"))
    }

    @Test
    fun moviesEndpointReturnsTheFixedCatalog() = testApplication {
        application {
            module()
        }

        val response = client.get("/movies")
        val movies = Json.decodeFromString<List<MovieDto>>(response.bodyAsText())

        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals(5, movies.size)
        assertEquals("The Grand Budapest Hotel", movies.first().title)
        assertTrue(movies.all { it.posterUrl.startsWith("https://") })
    }
}
