package dev.lonean.vexmineplus.client.party

import org.polyfrost.oneconfig.api.notifications.v1.Notification
import org.polyfrost.oneconfig.api.notifications.v1.NotificationAction
import org.polyfrost.oneconfig.api.notifications.v1.Notifications
import org.polyfrost.oneconfig.api.notifications.v1.NotificationsManager
import dev.lonean.vexmineplus.client.gui.VexminePlusLobbyScreen
import dev.lonean.vexmineplus.client.gui.SocialOverlayScreen
import dev.lonean.vexmineplus.client.social.SocialOverlay
import dev.lonean.vexmineplus.client.utils.ClientPlatform

internal object PartyNotices {
    const val INVITE_MS = 30_000L
    const val MOVE_MS = 60_000L

    fun send(
        message: String,
        durationMillis: Long,
        join: String,
        onJoin: () -> Unit,
        dismiss: String? = null,
        onDismiss: () -> Unit = {},
    ): Notification {
        val builder = Notifications.builder("VexminePlus", message)
            .duration(durationMillis)
            .action(NotificationAction(join, primary = true, onClick = { ClientPlatform.runOnMain(onJoin) }))
        if (dismiss != null) builder.action(NotificationAction(dismiss, onClick = { ClientPlatform.runOnMain(onDismiss) }))
        return builder.send()
    }

    fun retire(notification: Notification) = NotificationsManager.remove(notification)

    fun showDialogs() = ClientPlatform.runOnMain {
        when (ClientPlatform.currentScreen()) {
            is SocialOverlayScreen, is VexminePlusLobbyScreen -> Unit
            else -> SocialOverlay.open()
        }
    }
}
