package dev.lonean.vexmineplus.client.featured

interface FeaturedServerEntryAccess {
    fun `vexmineplus$featuredRow`(): FeaturedServerRowRegistry.Row? = throw AssertionError("implemented by a mixin")

    fun `vexmineplus$setFeaturedRow`(row: FeaturedServerRowRegistry.Row): Unit = throw AssertionError("implemented by a mixin")
}
