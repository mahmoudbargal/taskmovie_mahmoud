package com.mahmoud.task.domain.model

data class Movie(
    val id: Int,
    val title: String,
    val releaseYear: Int,
    val genre: String,
    val rating: Double,
    val runtimeMinutes: Int,
    val posterUrl: String,
    val overview: String,
)
