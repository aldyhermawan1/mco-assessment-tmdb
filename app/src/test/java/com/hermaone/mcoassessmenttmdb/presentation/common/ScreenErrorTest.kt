package com.hermaone.mcoassessmenttmdb.presentation.common

import com.hermaone.mcoassessmenttmdb.core.exceptions.ApiException
import com.hermaone.mcoassessmenttmdb.core.exceptions.ConnectionLostException
import com.hermaone.mcoassessmenttmdb.core.exceptions.HostResolutionException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class ScreenErrorTest {

    @Test
    fun `a rejected token is unauthorized`() {
        assertEquals(ScreenError.UNAUTHORIZED, ApiException(httpStatusCode = 401).toScreenError())
    }

    @Test
    fun `no network and unknown host are offline`() {
        assertEquals(ScreenError.OFFLINE, ConnectionLostException(null).toScreenError())
        assertEquals(ScreenError.OFFLINE, HostResolutionException(null).toScreenError())
    }

    @Test
    fun `anything else is generic`() {
        assertEquals(ScreenError.GENERIC, ApiException(httpStatusCode = 500).toScreenError())
        assertEquals(ScreenError.GENERIC, IOException().toScreenError())
    }
}
