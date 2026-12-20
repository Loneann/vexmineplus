package dev.lonean.vexmineplus.test

import dev.lonean.vexmineplus.client.cosmetics.capes.CapeOrder
import dev.lonean.vexmineplus.client.cosmetics.capes.CapeProvider
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class CapeOrderTest {
    @Test
    fun `Vexmine Capes comes second when nothing is saved`() {
        val order = CapeOrder.merge(emptyList())
        assertEquals(listOf(CapeProvider.VEXMINEPLUS, CapeProvider.VEXMINE_CAPES), order.take(2))
        assertEquals(CapeProvider.entries.toSet(), order.toSet())
    }

    @Test
    fun `an order saved before Vexmine Capes existed keeps its own order below it`() {
        val saved = listOf(CapeProvider.VEXMINEPLUS, CapeProvider.MOJANG, CapeProvider.OPTIFINE)
        assertEquals(
            listOf(CapeProvider.VEXMINEPLUS, CapeProvider.VEXMINE_CAPES, CapeProvider.MOJANG, CapeProvider.OPTIFINE),
            CapeOrder.merge(saved).take(4),
        )
    }

    @Test
    fun `a saved place for Vexmine Capes is kept`() {
        val saved = listOf(CapeProvider.VEXMINEPLUS, CapeProvider.OPTIFINE, CapeProvider.VEXMINE_CAPES)
        assertEquals(saved, CapeOrder.merge(saved).take(3))
    }

    @Test
    fun `an unlisted Minecraft cape is the last resort`() {
        val order = arrayOf(CapeProvider.VEXMINEPLUS, CapeProvider.MOJANG, CapeProvider.VEXMINE_CAPES)
        assertArrayEquals(
            arrayOf(CapeProvider.VEXMINEPLUS, CapeProvider.VEXMINE_CAPES, CapeProvider.MOJANG),
            CapeOrder.mojangLast(order),
        )
    }
}
