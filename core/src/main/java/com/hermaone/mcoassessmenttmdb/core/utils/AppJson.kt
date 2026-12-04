package com.hermaone.mcoassessmenttmdb.core.utils

import kotlinx.serialization.json.Json

/**
 * Single app-wide [Json] configuration. Injected through Koin (see `coreModule`);
 * reference it directly only where injection isn't possible (top-level functions, unit tests).
 */
val AppJson: Json = Json {
    ignoreUnknownKeys = true
    isLenient = true
    explicitNulls = false
    encodeDefaults = false
    coerceInputValues = true
}
