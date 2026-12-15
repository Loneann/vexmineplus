package dev.lonean.vexmineplus.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import dev.lonean.vexmineplus.client.privacy.isGatedHost

class PrivacyGateHostTest {
    private val production = "plus.lonean.dev"

    @Test
    fun `lonean endpoints are covered`() {
        assertTrue(isGatedHost("plus.lonean.dev", production))
        assertTrue(isGatedHost("lonean.dev", production))
        assertTrue(isGatedHost("PLUS.Lonean.DEV", production))
    }

    @Test
    fun `temporary polyfrost endpoints are covered`() {
        assertTrue(isGatedHost("data-v2.polyfrost.org", production))
        assertTrue(isGatedHost("status.polyfrost.org", production))
    }

    @Test
    fun `a custom backend is covered`() {
        assertTrue(isGatedHost("localhost", "localhost"))
    }

    @Test
    fun `third party services are not covered`() {
        assertFalse(isGatedHost("login.microsoftonline.com", production))
        assertFalse(isGatedHost("user.auth.xboxlive.com", production))
        assertFalse(isGatedHost("xsts.auth.xboxlive.com", production))
        assertFalse(isGatedHost("api.minecraftservices.com", production))
        assertFalse(isGatedHost("sessionserver.mojang.com", production))
        assertFalse(isGatedHost("cdn.modrinth.com", production))
        assertFalse(isGatedHost("notlonean.dev", production))
    }
}
