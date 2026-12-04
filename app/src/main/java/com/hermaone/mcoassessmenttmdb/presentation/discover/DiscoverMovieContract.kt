package com.hermaone.mcoassessmenttmdb.presentation.discover

import com.hermaone.mcoassessmenttmdb.domain.movie.model.Movie

/** What the user did. Sent by the UI through `onIntent`. */
sealed interface DiscoverMovieIntent {
    data class SelectGenre(val genreId: Int?, val genreName: String) : DiscoverMovieIntent
    data object Refresh : DiscoverMovieIntent
    data class ClickMovie(val movie: Movie) : DiscoverMovieIntent
}

/** What happened. The only input of `reduce`. */
sealed interface DiscoverMovieEvent {
    data class GenreChanged(val genreId: Int?, val genreName: String) : DiscoverMovieEvent
    data object RefreshRequested : DiscoverMovieEvent
}

/** What the UI renders. The movie list itself is a separate paged flow on the ViewModel. */
data class DiscoverMovieState(
    val genreId: Int? = null,
    val genreName: String = "",
    val refreshSignal: Int = 0,
)

/** One-off actions the UI consumes once. */
sealed interface DiscoverMovieEffect {
    data class NavigateToDetail(val movieId: Int) : DiscoverMovieEffect
}
