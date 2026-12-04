package com.hermaone.mcoassessmenttmdb.core.network.utils

import com.hermaone.mcoassessmenttmdb.core.BuildConfig

/** Builds full image URLs from the relative paths TMDB returns, e.g. `/kqjL17yufvn9OVLyXYpvtyrFfak.jpg`. */
object TmdbImage {

    enum class Size(val value: String) {
        W185("w185"),
        W342("w342"),
        W500("w500"),
        W780("w780"),
        ORIGINAL("original"),
    }

    fun url(path: String?, size: Size = Size.W500): String? =
        path?.takeIf { it.isNotBlank() }?.let { "${BuildConfig.IMAGE_BASE_URL}${size.value}$it" }
}
