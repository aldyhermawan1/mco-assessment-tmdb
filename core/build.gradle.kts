import java.security.MessageDigest
import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// The TMDB v4 "API Read Access Token" lives in local.properties (never committed):
// TMDB_ACCESS_TOKEN=eyJhbGciOi...
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}

fun xorObfuscate(secret: String): Pair<ByteArray, ByteArray> {
    if (secret.isEmpty()) return ByteArray(0) to ByteArray(0)
    val key = MessageDigest.getInstance("SHA-256")
        .digest("mco-tmdb:$secret".toByteArray(Charsets.UTF_8))
    val data = secret.toByteArray(Charsets.UTF_8)
    val encoded = ByteArray(data.size) { i -> (data[i].toInt() xor key[i % key.size].toInt()).toByte() }
    return encoded to key
}

fun ByteArray.toJavaArrayLiteral(): String = joinToString(prefix = "{", postfix = "}", separator = ",")

val (tmdbTokenData, tmdbTokenKey) = xorObfuscate(localProperties.getProperty("TMDB_ACCESS_TOKEN").orEmpty())

android {
    namespace = "com.hermaone.mcoassessmenttmdb.core"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        minSdk = 24
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "BASE_URL", "\"https://api.themoviedb.org/3/\"")
        buildConfigField("String", "IMAGE_BASE_URL", "\"https://image.tmdb.org/t/p/\"")
        buildConfigField("byte[]", "TMDB_TOKEN_DATA", tmdbTokenData.toJavaArrayLiteral())
        buildConfigField("byte[]", "TMDB_TOKEN_KEY", tmdbTokenKey.toJavaArrayLiteral())
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)

    // Exposed: these types appear in core's public API (BaseMviViewModel, ScreenState renderers,
    // pagination helpers, Retrofit/OkHttp for feature API clients)
    api(libs.androidx.lifecycle.viewmodel.ktx)
    api(libs.kotlinx.coroutines.android)
    api(libs.kotlinx.serialization.json)
    api(libs.bundles.paging)
    api(platform(libs.okhttp3.bom))
    api(libs.bundles.okhttp)
    api(libs.bundles.retrofit)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)

    implementation(platform(libs.koin.bom))
    implementation(libs.koin.android)

    debugImplementation(libs.chucker)
    releaseImplementation(libs.chucker.noop)

    implementation(libs.timber)

    testImplementation(libs.bundles.unit.testing)
}
