package com.hermaone.mcoassessmenttmdb.core.network.utils

/**
 * Reverses the build-time XOR obfuscation applied to secrets in core/build.gradle.kts.
 *
 * This only keeps the token from showing up as a plain string in the APK; it is not encryption.
 */
internal object TokenDecoder {
    fun decode(data: ByteArray, key: ByteArray): String {
        if (data.isEmpty() || key.isEmpty()) return ""
        val decoded = ByteArray(data.size) { i -> (data[i].toInt() xor key[i % key.size].toInt()).toByte() }
        return String(decoded, Charsets.UTF_8)
    }
}
