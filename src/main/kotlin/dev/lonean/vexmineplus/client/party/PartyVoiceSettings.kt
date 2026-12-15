package dev.lonean.vexmineplus.client.party

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.lonean.vexmineplus.client.VexminePlusConfig
import dev.lonean.vexmineplus.client.network.eos.EosNativeSupport
import kotlin.math.log10

object PartyVoiceSettings {
    private const val DEFAULT_VOLUME = 1f
    private const val MAX_VOLUME = 2f
    private const val MIN_DB = -70f
    private const val DB_PER_STEP = 0.6f

    var memberVolumes by mutableStateOf(parseVolumes(VexminePlusConfig.voiceMemberVolumes))
        private set

    var memberMutes by mutableStateOf(parseMutes(VexminePlusConfig.voiceMemberMutes))
        private set

    var soundVolumes by mutableStateOf(parseVolumes(VexminePlusConfig.voiceSoundMemberVolumes))
        private set

    var soundMutes by mutableStateOf(parseMutes(VexminePlusConfig.voiceSoundMemberMutes))
        private set

    fun inputDevice(): String = VexminePlusConfig.voiceInputDevice

    fun outputDevice(): String = VexminePlusConfig.voiceOutputDevice

    fun inputGain(): Float = VexminePlusConfig.voiceInputVolume / 100f

    fun outputGain(): Float = VexminePlusConfig.voiceOutputVolume / 100f

    fun inputVolume(): Float = VexminePlusConfig.voiceInputVolume

    fun outputVolume(): Float = VexminePlusConfig.voiceOutputVolume

    fun setInputVolume(percent: Float) {
        VexminePlusConfig.voiceInputVolume = percent
    }

    fun setOutputVolume(percent: Float) {
        VexminePlusConfig.voiceOutputVolume = percent
    }

    fun saveVolumes() = VexminePlusConfig.save()

    fun inputMode(): VoiceInputMode = VexminePlusConfig.voiceInputMode

    fun setInputMode(mode: VoiceInputMode) {
        VexminePlusConfig.voiceInputMode = mode
        VexminePlusConfig.save()
    }

    fun proximityRange(): Float = VexminePlusConfig.voiceProximityRange.coerceIn(16f, 128f)

    fun pushToTalk(): Boolean = VexminePlusConfig.voiceInputMode == VoiceInputMode.PUSH_TO_TALK

    fun pushToMute(): Boolean = VexminePlusConfig.voiceInputMode == VoiceInputMode.PUSH_TO_MUTE

    fun autoSensitivity(): Boolean = VexminePlusConfig.voiceAutoSensitivity && NoiseSuppressor.available

    fun setAutoSensitivity(enabled: Boolean) {
        VexminePlusConfig.voiceAutoSensitivity = enabled
        VexminePlusConfig.save()
    }

    fun noiseStrength(): Float = VexminePlusConfig.voiceNoiseStrength.coerceIn(0f, 100f)

    fun setNoiseStrength(percent: Float) {
        VexminePlusConfig.voiceNoiseStrength = percent.coerceIn(0f, 100f)
    }

    fun echoCancellation(): Boolean = VexminePlusConfig.voiceEchoCancellation

    fun setEchoCancellation(enabled: Boolean) {
        VexminePlusConfig.voiceEchoCancellation = enabled
        VexminePlusConfig.save()
        PartyVoice.onSettingsChanged()
    }

    fun announceJoins(): Boolean = VexminePlusConfig.voiceAnnounceJoins

    fun setAnnounceJoins(enabled: Boolean) {
        VexminePlusConfig.voiceAnnounceJoins = enabled
        VexminePlusConfig.save()
    }

    fun soundboardOthers(): Float = VexminePlusConfig.voiceSoundboardOthers

    fun setSoundboardOthers(percent: Float) {
        VexminePlusConfig.voiceSoundboardOthers = percent
    }

    fun soundVolumeOf(player: String): Float = soundVolumes[player.lowercase()] ?: DEFAULT_VOLUME

    fun isSoundMuted(player: String): Boolean = player.lowercase() in soundMutes

    fun setSoundVolume(player: String, volume: Float) {
        val key = player.lowercase()
        val clamped = volume.coerceIn(0f, MAX_VOLUME)
        soundVolumes = if (clamped == DEFAULT_VOLUME) soundVolumes - key else soundVolumes + (key to clamped)
        VexminePlusConfig.voiceSoundMemberVolumes = soundVolumes.entries.joinToString(",") { "${it.key}=${it.value}" }
        VexminePlusConfig.save()
    }

    fun toggleSoundMute(player: String) {
        val key = player.lowercase()
        soundMutes = if (key in soundMutes) soundMutes - key else soundMutes + key
        VexminePlusConfig.voiceSoundMemberMutes = soundMutes.joinToString(",")
        VexminePlusConfig.save()
    }

    fun activityThreshold(): Float {
        val db = MIN_DB + VexminePlusConfig.voiceActivityThreshold.coerceIn(0f, 100f) * DB_PER_STEP
        return Math.pow(10.0, db / 20.0).toFloat()
    }

    fun sensitivity(): Float = VexminePlusConfig.voiceActivityThreshold

    fun setSensitivity(value: Float) {
        VexminePlusConfig.voiceActivityThreshold = value.coerceIn(0f, 100f)
    }

    fun levelPosition(level: Float): Float {
        if (level <= 0f) return 0f
        val db = 20f * log10(level)
        return ((db - MIN_DB) / (DB_PER_STEP * 100f)).coerceIn(0f, 1f)
    }

    fun noiseSuppression(): Boolean = VexminePlusConfig.voiceNoiseSuppression && NoiseSuppressor.available

    fun setNoiseSuppression(enabled: Boolean) {
        VexminePlusConfig.voiceNoiseSuppression = enabled
        VexminePlusConfig.save()
    }

    fun soundboardVolume(): Float = VexminePlusConfig.voiceSoundboardVolume

    fun setSoundboardVolume(percent: Float) {
        VexminePlusConfig.voiceSoundboardVolume = percent
    }

    fun soundboardMonitor(): Float = VexminePlusConfig.voiceSoundboardMonitor

    fun setSoundboardMonitor(percent: Float) {
        VexminePlusConfig.voiceSoundboardMonitor = percent
    }

    fun voiceAvailable(): Boolean = VexminePlusConfig.voiceEnabled && EosNativeSupport.unsupportedReason == null

    fun volumeOf(player: String): Float = memberVolumes[player.lowercase()] ?: DEFAULT_VOLUME

    fun isMuted(player: String): Boolean = player.lowercase() in memberMutes

    fun setVolume(player: String, volume: Float) {
        val key = player.lowercase()
        val clamped = volume.coerceIn(0f, MAX_VOLUME)
        memberVolumes = if (clamped == DEFAULT_VOLUME) memberVolumes - key else memberVolumes + (key to clamped)
        VexminePlusConfig.voiceMemberVolumes = memberVolumes.entries.joinToString(",") { "${it.key}=${it.value}" }
        VexminePlusConfig.save()
    }

    fun toggleMute(player: String) {
        val key = player.lowercase()
        memberMutes = if (key in memberMutes) memberMutes - key else memberMutes + key
        VexminePlusConfig.voiceMemberMutes = memberMutes.joinToString(",")
        VexminePlusConfig.save()
    }

    fun setInputDevice(name: String) {
        VexminePlusConfig.voiceInputDevice = name
        VexminePlusConfig.save()
        PartyVoice.onSettingsChanged(restartAudio = true)
    }

    fun setOutputDevice(name: String) {
        VexminePlusConfig.voiceOutputDevice = name
        VexminePlusConfig.save()
        PartyVoice.onSettingsChanged(restartAudio = true)
    }

    private fun parseVolumes(raw: String): Map<String, Float> = raw.split(',').mapNotNull { entry ->
        val key = entry.substringBefore('=', "").trim().lowercase()
        val value = entry.substringAfter('=', "").toFloatOrNull()
        if (key.isEmpty() || value == null) null else key to value.coerceIn(0f, MAX_VOLUME)
    }.toMap()

    private fun parseMutes(raw: String): Set<String> = raw.split(',').map { it.trim().lowercase() }.filter { it.isNotEmpty() }.toSet()
}
