package com.primevoice.shizuku
import android.annotation.SuppressLint
import android.content.Context
import android.media.*
import android.media.audiopolicy.AudioMix
import android.media.audiopolicy.AudioMixingRule
import android.media.audiopolicy.AudioPolicy
class MicInjectorUserService(private val context: Context) {
    private var audioPolicy: AudioPolicy? = null
    private var injectTrack: AudioTrack? = null
    @SuppressLint("MissingPermission", "PrivateApi")
    fun startInjection(targetUid: Int) {
        val rules = AudioMixingRule.Builder()
        rules.addMixRule(AudioMixingRule.RULE_MATCH_UID, targetUid)
        rules.addMixRule(AudioMixingRule.RULE_MATCH_ATTRIBUTE_CAPTURE_PRESET,
            AudioAttributes.Builder().setCapturePreset(MediaRecorder.AudioSource.MIC).build())
        val format = AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setSampleRate(44100).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build()
        val mix = AudioMix.Builder(rules.build()).setFormat(format).build()
        val policy = AudioPolicy.Builder(context).addMix(mix).build()
        if (policy.register() != AudioManager.SUCCESS) throw IllegalStateException("Audio policy registration failed")
        audioPolicy = policy
        injectTrack = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
            .setAudioFormat(format).setTransferMode(AudioTrack.MODE_STREAM)
            .setBufferSizeInBytes(8820).build().also { it.play() }
    }
    fun writePcm(buffer: ShortArray, length: Int) { injectTrack?.write(buffer, 0, length) }
    fun stopInjection() {
        try { injectTrack?.stop() } catch (_: Exception) {}
        injectTrack?.release(); injectTrack = null
        audioPolicy?.unregister(); audioPolicy = null
    }
}
