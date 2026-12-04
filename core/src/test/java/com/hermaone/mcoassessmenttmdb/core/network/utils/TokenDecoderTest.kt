package com.hermaone.mcoassessmenttmdb.core.network.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class TokenDecoderTest {

    @Test
    fun `decodes data XOR-ed with a key shorter than the data`() {
        val secret = "eyJhbGciOiJIUzI1NiJ9.sample-token"
        val key = byteArrayOf(0x13, -0x2A, 0x7F, 0x01)
        val data = secret.toByteArray().mapIndexed { i, b -> (b.toInt() xor key[i % key.size].toInt()).toByte() }
            .toByteArray()

        assertEquals(secret, TokenDecoder.decode(data, key))
    }

    @Test
    fun `returns empty string when no token was configured`() {
        assertEquals("", TokenDecoder.decode(ByteArray(0), ByteArray(0)))
    }
}
