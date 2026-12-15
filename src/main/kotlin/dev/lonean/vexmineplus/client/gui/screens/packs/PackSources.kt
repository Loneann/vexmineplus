package dev.lonean.vexmineplus.client.gui.screens.packs

import java.nio.file.Path
//? if > 1.8.9 {
import net.minecraft.server.packs.FilePackResources
import net.minecraft.server.packs.PathPackResources
import net.minecraft.server.packs.repository.Pack
import dev.lonean.vexmineplus.mixin.client.access.PackFileSupplierAccessor
import dev.lonean.vexmineplus.mixin.client.access.PackPathSupplierAccessor
import dev.lonean.vexmineplus.mixin.client.access.PackResourcesAccessor

internal object PackSources {
    fun pathOf(pack: Pack): Path? = runCatching {
        when (val supplier = (pack as Any as PackResourcesAccessor).`vexmineplus$resources`()) {
            is PathPackResources.PathResourcesSupplier -> (supplier as Any as PackPathSupplierAccessor).`vexmineplus$content`()
            is FilePackResources.FileResourcesSupplier -> (supplier as Any as PackFileSupplierAccessor).`vexmineplus$content`()?.toPath()
            else -> null
        }
    }.getOrNull()
}
//?}
