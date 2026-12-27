package dev.lonean.vexmineplus.client.gui.screens.settings

import androidx.compose.runtime.Composable
import net.minecraft.client.gui.screens.Screen
import dev.lonean.vexmineplus.client.gui.screens.ScreenShell
import dev.lonean.vexmineplus.client.gui.screens.ShellScreen

class SettingsScreen(shell: ScreenShell, parent: Screen?) : ShellScreen(shell, parent) {
    override val shellTitle: String get() = "Settings"

    @Composable
    override fun Body() {
        SettingsBody({ this })
    }
}
