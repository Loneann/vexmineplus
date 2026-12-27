package dev.lonean.vexmineplus.test

import dev.lonean.vexmineplus.client.cosmetics.capes.CapeOrder
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider.MOJANG
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider.VEXMINEPLUS
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider.VEXMINE_CAPES
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider.WYNNTILS
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CapeOrderTest {
    @Test
    fun `a new player gets the default order`() {
        assertEquals(listOf(VEXMINEPLUS, VEXMINE_CAPES, WYNNTILS, MOJANG), CapeOrder.merge(""))
    }

    @Test
    fun `an order saved before Vexmine Capes existed keeps its own order below it`() {
        assertEquals(listOf(VEXMINEPLUS, VEXMINE_CAPES, MOJANG, WYNNTILS), CapeOrder.merge("vexmineplus,mojang,wynntils"))
    }

    @Test
    fun `a saved place for Vexmine Capes is kept`() {
        assertEquals(listOf(VEXMINEPLUS, MOJANG, VEXMINE_CAPES, WYNNTILS), CapeOrder.merge("vexmineplus,mojang,vexmine-capes,wynntils"))
    }

    @Test
    fun `cape mods that are no longer listed leave the order`() {
        assertEquals(
            listOf(VEXMINEPLUS, VEXMINE_CAPES, MOJANG, WYNNTILS),
            CapeOrder.merge("vexmineplus,optifine,vexmine-capes,mojang,minecraftcapes,cosmetica,wynntils,other"),
        )
    }

    @Test
    fun `an unlisted Minecraft cape is the last resort`() {
        assertArrayEquals(arrayOf(VEXMINEPLUS, VEXMINE_CAPES, MOJANG), CapeOrder.mojangLast(arrayOf(VEXMINEPLUS, MOJANG, VEXMINE_CAPES)))
    }
}
