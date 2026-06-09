package com.mahmoud.task.movies

import com.mahmoud.task.core.model.MovieDto

object MovieCatalog {
    val movies: List<MovieDto> = listOf(
        MovieDto(
            id = 1,
            title = "The Grand Budapest Hotel",
            releaseYear = 2014,
            genre = "Adventure Comedy",
            rating = 8.1,
            runtimeMinutes = 99,
            posterUrl = "https://image.tmdb.org/t/p/w500/eWdyYQreja6JGCzqHWXpWHDrrPo.jpg",
            overview = "A concierge and his lobby boy become tangled in a theft, a family fortune, and a changing Europe.",
        ),
        MovieDto(
            id = 2,
            title = "Arrival",
            releaseYear = 2016,
            genre = "Science Fiction",
            rating = 7.9,
            runtimeMinutes = 116,
            posterUrl = "https://image.tmdb.org/t/p/w500/x2FJsf1ElAgr63Y3PNPtJrcmpoe.jpg",
            overview = "A linguist is asked to communicate with visitors whose arrival changes humanity's idea of time.",
        ),
        MovieDto(
            id = 3,
            title = "Spider-Man: Into the Spider-Verse",
            releaseYear = 2018,
            genre = "Animation",
            rating = 8.4,
            runtimeMinutes = 117,
            posterUrl = "https://image.tmdb.org/t/p/w500/iiZZdoQBEYBv6id8su7ImL0oCbD.jpg",
            overview = "Miles Morales learns what it means to wear the mask across a collision of parallel worlds.",
        ),
        MovieDto(
            id = 4,
            title = "Whiplash",
            releaseYear = 2014,
            genre = "Drama",
            rating = 8.5,
            runtimeMinutes = 107,
            posterUrl = "https://image.tmdb.org/t/p/w500/6uSPcdGNA2A6vJmCagXkvnutegs.jpg",
            overview = "A young drummer chases greatness under a music instructor whose methods push him to the edge.",
        ),
        MovieDto(
            id = 5,
            title = "Mad Max: Fury Road",
            releaseYear = 2015,
            genre = "Action",
            rating = 8.1,
            runtimeMinutes = 120,
            posterUrl = "https://image.tmdb.org/t/p/w500/hA2ple9q4qnwxp3hKVNhroipsir.jpg",
            overview = "Furiosa and Max race across a wasteland in a brutal fight for freedom and survival.",
        ),
    )
}
