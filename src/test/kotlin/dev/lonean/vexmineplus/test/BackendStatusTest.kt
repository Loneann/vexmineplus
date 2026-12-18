package dev.lonean.vexmineplus.test

import dev.lonean.vexmineplus.client.status.ServiceStatus
import dev.lonean.vexmineplus.client.status.backendUp
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BackendStatusTest {
    private val unasked: () -> Boolean = { error("the internet is only asked about when the server doesn't answer") }

    @Test
    fun `a success answer means the server works`() {
        assertEquals(true, backendUp(200, unasked))
        assertEquals(true, backendUp(204, unasked))
    }

    @Test
    fun `an error from the proxy in front of the server means it is down`() {
        assertEquals(false, backendUp(502, unasked))
        assertEquals(false, backendUp(503, unasked))
        assertEquals(false, backendUp(404, unasked))
    }

    @Test
    fun `no answer while the internet works means the server is down`() {
        assertEquals(false, backendUp(null) { true })
    }

    @Test
    fun `no answer while offline says nothing about the server`() {
        assertNull(backendUp(null) { false })
    }

    @Test
    fun `the warning names Vexmine+ and not another service`() {
        assertFalse(ServiceStatus(backendUp = false).operational)
        assertTrue(ServiceStatus(backendUp = false).summary().startsWith("Vexmine+ "))
        assertFalse(ServiceStatus(backendUp = false).summary().contains("Poly"))
    }
}
