@file:OptIn(ExperimentalOneConfigUiApi::class)

package dev.lonean.vexmineplus.client.emotes

import net.minecraft.client.Minecraft
import org.polyfrost.oneconfig.api.ui.v1.ExperimentalOneConfigUiApi
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindManager
import org.polyfrost.oneconfig.api.ui.v1.keybind.TextInputFocus
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.VexminePlusControllers
import dev.lonean.vexmineplus.client.gui.EmoteWheelOverlay
import dev.lonean.vexmineplus.client.gui.WheelOverlay
import dev.lonean.vexmineplus.client.utils.ClientPlatform

object EmoteWheelKeybind {
    @Volatile
    private var keyHeld = false

    @Volatile
    private var controllerHeld = false

    fun isHeld(): Boolean = keyHeld || controllerHeld

    fun onKeybindState(pressed: Boolean) {
        keyHeld = pressed
        if (!pressed || WheelOverlay.isOpen) return
        if (Minecraft.getInstance().player != null && ClientPlatform.currentScreen() == null) {
            EmoteWheelOverlay.open()
            return
        }
        EmoteWheelOverlay.openOverLobby()
    }

    fun onControllerState(pressed: Boolean) {
        controllerHeld = pressed
        if (!pressed || WheelOverlay.isOpen) return
        if (Minecraft.getInstance().player == null || ClientPlatform.currentScreen() != null) return
        EmoteWheelOverlay.open()
    }

    fun isBound(): Boolean = VexminePlusConfig.emoteWheelKeybind.isBound

    fun claimsKey(key: Int, modifiers: Int): Boolean {
        val wheel = VexminePlusConfig.emoteWheelKeybind
        if (!wheel.isBound || wheel.keyCodes?.contains(key) != true || TextInputFocus.isTyping) return false
        return wheel.test(KeybindManager.heldKeys + key, emptySet(), (modifiers and MODIFIER_MASK).toByte())
    }

    fun claimsButton(button: Int): Boolean {
        val wheel = VexminePlusConfig.emoteWheelKeybind
        return wheel.isBound && !TextInputFocus.isTyping && KeybindManager.isTriggeredByMouse(wheel, button)
    }

    private const val MODIFIER_MASK = 0xF

    fun canBindController(): Boolean = VexminePlusControllers.canBindEmoteWheel()

    fun conflictingKeybindNames(): List<String> {
        val wheel = VexminePlusConfig.emoteWheelKeybind
        if (!wheel.isBound) return emptyList()
        return runCatching {
            KeybindManager.configKeybinds().asSequence()
                .mapNotNull { entry ->
                    if (entry.keybind === wheel || !wheel.conflictsWith(entry.keybind)) return@mapNotNull null
                    entry.title
                }
                .distinct()
                .toList()
        }.getOrDefault(emptyList())
    }
}
