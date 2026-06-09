package com.mahmoud.task.data.repository

import com.mahmoud.task.core.model.MovieDto
import com.mahmoud.task.domain.model.Movie

fun MovieDto.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        releaseYear = releaseYear,
        genre = genre,
        rating = rating,
        runtimeMinutes = runtimeMinutes,
        posterUrl = posterUrl,
        overview = overview,
    )
