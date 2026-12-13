package com.primevoice.shizuku
import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.Uri
import kotlin.concurrent.thread
class AudioMixerThread(private val context: Context, private val injector: MicInjectorUserService) {
    @Volatile private var running = false
    private var thread: Thread? = null
    @Volatile private var clipBuffer: ShortArray? = null
    @Volatile private var clipPosition = 0
    fun start() {
        if (running) return
        running = true
        thread = thread {
            val rate = 44100
            val minSize = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            if (minSize <= 0) { running = false; return@thread }
            val recorder = AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION, rate,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minSize)
            try {
                recorder.startRecording()
                val mic = ShortArray(minSize / 2)
                val out = ShortArray(mic.size)
                while (running) {
                    val read = recorder.read(mic, 0, mic.size)
                    if (read <= 0) continue
                    System.arraycopy(mic, 0, out, 0, read)
                    synchronized(this) {
                        clipBuffer?.let { clip ->
                            val count = minOf(read, clip.size - clipPosition)
                            for (i in 0 until count) {
                                val mixed = out[i].toInt() + clip[clipPosition + i].toInt()
                                out[i] = mixed.coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                            }
                            clipPosition += count
                            if (clipPosition >= clip.size) { clipBuffer = null; clipPosition = 0 }
                        }
                    }
                    injector.writePcm(out, read)
                }
            } finally {
                try { recorder.stop() } catch (_: Exception) {}
                recorder.release()
            }
        }
    }
    fun playAudioFile(uri: Uri) {
        thread(isDaemon = true) {
            try {
                val pcm = PcmDecoder.decodeToPcm(context, uri, 44100)
                if (pcm.isNotEmpty()) synchronized(this) { clipBuffer = pcm; clipPosition = 0 }
            } catch (_: Exception) { }
        }
    }
    fun stop() { running = false; thread?.join(1000); thread = null }
}
