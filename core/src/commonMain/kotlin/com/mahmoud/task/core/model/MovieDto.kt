package com.mahmoud.task.core.model

import kotlinx.serialization.Serializable

@Serializable
data class MovieDto(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val genre: String,
    val rating: Double,
    val runtimeMinutes: Int,
    val posterUrl: String,
    val overview: String,
)
