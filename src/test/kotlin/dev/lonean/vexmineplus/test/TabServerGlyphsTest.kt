package dev.lonean.vexmineplus.test

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import dev.lonean.vexmineplus.client.VexminePlusBadge

//? if >= 26.4 {
import org.junit.jupiter.api.Assertions.assertTimeoutPreemptively
import java.time.Duration
//?}

//? if > 1.8.9 {
import net.minecraft.network.chat.Component
//?}

class TabServerGlyphsTest {
    @Test
    fun `ordinary ranks and symbols are not a server layout`() {
        assertFalse(usesGlyphs("[MVP++] Player [N\u272ATION]"))
    }

    @Test
    fun `private use icons are a server layout`() {
        assertTrue(usesGlyphs("\uE100 Player"))
        assertTrue(usesGlyphs("\uDB80\uDC00 Player"))
    }

    //? if > 1.8.9 {
    @Test
    fun `a custom font on part of the name is a server layout`() {
        assertTrue(VexminePlusBadge.usesServerGlyphs(Component.literal("Player ").append(Component.literal("VIP").withStyle(VexminePlusBadge.badgeIcon.style))))
    }

    //? if >= 26.4 {
    @Test
    fun `a name that repeats itself endlessly stops the scan`() {
        var name: Component = Component.literal("a")
        repeat(30) { name = Component.empty().append(name).append(name) }
        assertTimeoutPreemptively(Duration.ofSeconds(5)) { assertFalse(VexminePlusBadge.usesServerGlyphs(name)) }
    }
    //?}

    private fun usesGlyphs(name: String) = VexminePlusBadge.usesServerGlyphs(Component.literal(name))
    //?} else {
    /*private fun usesGlyphs(name: String) = VexminePlusBadge.usesServerGlyphs(name)
    *///?}
}
