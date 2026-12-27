@file:OptIn(ExperimentalDesignUiApi::class)

package dev.lonean.vexmineplus.client.gui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.polyfrost.design.ui.ExperimentalDesignUiApi
import org.polyfrost.design.ui.components.ControlSize
import org.polyfrost.design.ui.components.ProgressBar
import org.polyfrost.design.ui.components.ProgressBarDefaults
import org.polyfrost.design.ui.components.Slider
import org.polyfrost.design.ui.components.Text
import org.polyfrost.design.ui.components.rememberHoverState
import org.polyfrost.design.ui.theme.PolyTheme
import org.polyfrost.mediasession.MediaInfo
import org.polyfrost.mediasession.cleanTitle
import dev.lonean.vexmineplus.client.gui.pausescreen.Artwork
import dev.lonean.vexmineplus.client.gui.pausescreen.MENU_HINT
import dev.lonean.vexmineplus.client.gui.pausescreen.MediaGlyph
import dev.lonean.vexmineplus.client.gui.pausescreen.MediaMenuHinted
import dev.lonean.vexmineplus.client.gui.pausescreen.PanelWash
import dev.lonean.vexmineplus.client.gui.pausescreen.PauseMediaTrack
import dev.lonean.vexmineplus.client.gui.pausescreen.PlayButton
import dev.lonean.vexmineplus.client.gui.pausescreen.SkipButton
import dev.lonean.vexmineplus.client.gui.pausescreen.TabularLabel
import dev.lonean.vexmineplus.client.gui.pausescreen.Title
import dev.lonean.vexmineplus.client.gui.pausescreen.asset
import dev.lonean.vexmineplus.client.gui.pausescreen.mediaClock
import dev.lonean.vexmineplus.client.gui.pausescreen.equalizer
import dev.lonean.vexmineplus.client.gui.pausescreen.learnsMenu
import dev.lonean.vexmineplus.client.gui.pausescreen.rememberClock
import dev.lonean.vexmineplus.client.gui.pausescreen.rememberFrame
import dev.lonean.vexmineplus.client.gui.pausescreen.rememberMediaTrack
import dev.lonean.vexmineplus.client.gui.pausescreen.rememberTone
import dev.lonean.vexmineplus.client.gui.pausescreen.vivid
import dev.lonean.vexmineplus.client.media.PendingSeek
import dev.lonean.vexmineplus.client.media.SEEK_HOLD_MILLIS
import dev.lonean.vexmineplus.client.media.SystemMedia
import dev.lonean.vexmineplus.client.media.positionKnown
import dev.lonean.vexmineplus.client.media.seekable
import dev.lonean.vexmineplus.client.media.timeAt

private val CARD_RADIUS = 16.dp
private val CARD_PADDING_X = 12.dp
private val CARD_PADDING_Y = 13.dp
private val TOP_ROW = 64.dp
private val ART_RADIUS = 12.dp
private val ROW_GAP = 10.dp
private val BOTTOM_ROW = 24.dp
private val INNER_GAP = 12.dp
private val PLAY = 36.dp
private val PLAY_ICON = 14.dp
private val SKIP = 28.dp
private val SKIP_ICON = 12.dp
private val PROGRESS = 4.dp
private val PROGRESS_GAP = 8.dp
private const val META_SEPARATOR = " · "
private const val UNKNOWN_TIME = "--:--"
private const val SEEK_KEY_STEP = 5_000f

object MediaCardWidget : ShellWidget {
    override val id = "vexmineplus:media"
    override val title = "Media"
    override val icon = asset("headphones-02")
    override val size = WidgetSize.CARD
    override val surfaces = setOf(WidgetSurface.LOBBY, WidgetSurface.PAUSE)
    override val bleed = true

    override fun isAvailable(surface: WidgetSurface): Boolean = SystemMedia.supported()

    @Composable
    override fun Content(scope: WidgetScope) = MediaCard(scope.reducedMotion)
}

@Composable
private fun MediaCard(reduced: Boolean) {
    val track = rememberMediaTrack()
    val tone = rememberTone(track)
    val accent = vivid(tone.accent, PolyTheme.accent)
    val hover = rememberHoverState()
    val shape = PolyTheme.shape(CARD_RADIUS)
    MediaMenuHinted(MENU_HINT, Modifier.fillMaxWidth().height(WidgetSize.CARD.height)) {
        Box(Modifier.fillMaxSize().clip(shape).hoverable(hover.interactionSource).learnsMenu()) {
            PanelWash(tone)
            Column(Modifier.fillMaxSize().padding(horizontal = CARD_PADDING_X, vertical = CARD_PADDING_Y)) {
                Row(Modifier.fillMaxWidth().height(TOP_ROW), verticalAlignment = Alignment.CenterVertically) {
                    Artwork(track?.art, TOP_ROW, ART_RADIUS, tone)
                    Spacer(Modifier.width(INNER_GAP))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        if (track == null) {
                            Text("Nothing playing", color = PolyTheme.current.mutedText, style = PolyTheme.current.typography.body.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
                            Text("Play something in another app", color = PolyTheme.current.mutedText, style = PolyTheme.current.typography.body.copy(fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
                        } else {
                            Title(remember(track.info.displayTitle) { cleanTitle(track.info.displayTitle) }, 14.sp, hover.hovered && !reduced)
                            MetaLine(track, accent, reduced)
                        }
                    }
                    Spacer(Modifier.width(INNER_GAP))
                    PlayButton(track?.info?.playing == true, track != null, tone, PLAY, PLAY_ICON, track?.info?.canToggle == true)
                }
                Spacer(Modifier.height(ROW_GAP))
                Row(Modifier.fillMaxWidth().height(BOTTOM_ROW), verticalAlignment = Alignment.CenterVertically) {
                    SkipButton(MediaGlyph.PREVIOUS, "Previous", SKIP, SKIP_ICON, track?.info?.canPrevious == true, SystemMedia::previous)
                    Progress(track, accent, Modifier.weight(1f).padding(horizontal = PROGRESS_GAP))
                    SkipButton(MediaGlyph.NEXT, "Next", SKIP, SKIP_ICON, track?.info?.canNext == true, SystemMedia::next)
                }
            }
        }
    }
}

@Composable
private fun MetaLine(track: PauseMediaTrack, accent: Color, reduced: Boolean) {
    val meta = listOf(track.info.artist.trim(), track.info.appName).filter { it.isNotBlank() }.distinct().joinToString(META_SEPARATOR)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (meta.isNotEmpty()) Text(meta, Modifier.weight(1f, fill = false), color = PolyTheme.current.mutedText, style = PolyTheme.current.typography.body.copy(fontSize = 12.sp), maxLines = 1, overflow = TextOverflow.Ellipsis, softWrap = false)
        if (track.info.playing) Equalizer(accent, reduced)
    }
}

@Composable
private fun Equalizer(color: Color, reduced: Boolean) {
    if (reduced) {
        Canvas(Modifier.size(10.dp, 9.dp)) { equalizer(color, 0L) }
        return
    }
    val frame = rememberFrame()
    Canvas(Modifier.size(10.dp, 9.dp)) { equalizer(color, frame.value) }
}

@Composable
private fun Progress(track: PauseMediaTrack?, accent: Color, modifier: Modifier) {
    val muted = PolyTheme.current.mutedText
    if (track == null) {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            TabularLabel(mediaClock(0L), 10.sp, muted, FontWeight.Normal)
            ProgressBar(0f, Modifier.weight(1f).padding(horizontal = PROGRESS_GAP), tint = accent, thickness = PROGRESS)
            TabularLabel(mediaClock(0L), 10.sp, muted, FontWeight.Normal)
        }
        return
    }
    val info = track.info
    key(info.session, info.title, info.artist, info.seekable) { TrackProgress(info, accent, modifier) }
}

@Composable
private fun TrackProgress(info: MediaInfo, accent: Color, modifier: Modifier) {
    val muted = PolyTheme.current.mutedText
    val now = rememberClock(info.playing)
    var dragged by remember { mutableStateOf<Float?>(null) }
    var pending by remember { mutableStateOf<PendingSeek?>(null) }
    LaunchedEffect(pending) {
        delay(SEEK_HOLD_MILLIS)
        pending = null
    }
    LaunchedEffect(info) {
        if (pending?.landed(info) == true) pending = null
    }
    val latest by rememberUpdatedState(info)
    val position = remember {
        derivedStateOf {
            dragged?.let(latest::timeAt)
                ?: pending?.positionAt(latest, now.value)
                ?: latest.positionAt(now.value)
        }
    }
    val seconds by remember { derivedStateOf { position.value / 1000L } }
    val length = if (info.lengthMs > 0) mediaClock(info.lengthMs) else UNKNOWN_TIME
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(contentAlignment = Alignment.CenterEnd) {
            // Reserves the final width, so the seek bar doesn't move under the pointer when the time gains a digit.
            TabularLabel(length, 10.sp, muted, FontWeight.Normal, Modifier.alpha(0f).clearAndSetSemantics {})
            TabularLabel(if (info.positionKnown) mediaClock(seconds * 1000L) else UNKNOWN_TIME, 10.sp, muted, FontWeight.Normal)
        }
        SeekBar(
            info,
            position = { position.value },
            accent,
            onDrag = { dragged = it },
            onSeek = {
                if (dragged != null) {
                    val target = position.value
                    SystemMedia.seek(info, target)
                    pending = PendingSeek(target, System.currentTimeMillis())
                }
                dragged = null
            },
            Modifier.weight(1f).padding(horizontal = PROGRESS_GAP),
        )
        TabularLabel(length, 10.sp, muted, FontWeight.Normal)
    }
}

@Composable
private fun SeekBar(info: MediaInfo, position: () -> Long, accent: Color, onDrag: (Float) -> Unit, onSeek: () -> Unit, modifier: Modifier) {
    val fraction = if (info.lengthMs > 0) (position().toFloat() / info.lengthMs).coerceIn(0f, 1f) else 0f
    if (!info.seekable) {
        ProgressBar(fraction, modifier, tint = accent, thickness = PROGRESS)
        return
    }
    Slider(
        value = fraction,
        onValueChange = onDrag,
        modifier = modifier,
        onValueChangeFinished = onSeek,
        size = ControlSize.Compact,
        keyStep = SEEK_KEY_STEP / info.lengthMs,
        contentDescription = "Seek",
        valueDescription = { mediaClock(info.timeAt(it)) },
        trackColor = ProgressBarDefaults.trackColor(PolyTheme.current),
        sound = null,
        fillColor = accent,
    )
}
