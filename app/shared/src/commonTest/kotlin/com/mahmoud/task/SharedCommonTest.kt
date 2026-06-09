package com.mahmoud.task

import com.mahmoud.task.core.model.MovieDto
import com.mahmoud.task.data.repository.toDomain
import kotlin.test.Test
import kotlin.test.assertEquals

class SharedCommonTest {

    @Test
    fun movieDtoMapsToDomainMovie() {
        val dto = MovieDto(
            id = 7,
            title = "Test Movie",
            releaseYear = 2026,
            genre = "Drama",
            rating = 8.2,
            runtimeMinutes = 101,
            posterUrl = "https://example.com/poster.jpg",
            overview = "A focused mapping test.",
        )

        val movie = dto.toDomain()

        assertEquals(dto.id, movie.id)
        assertEquals(dto.title, movie.title)
        assertEquals(dto.releaseYear, movie.releaseYear)
        assertEquals(dto.genre, movie.genre)
        assertEquals(dto.rating, movie.rating)
        assertEquals(dto.runtimeMinutes, movie.runtimeMinutes)
        assertEquals(dto.posterUrl, movie.posterUrl)
        assertEquals(dto.overview, movie.overview)
    }
}
