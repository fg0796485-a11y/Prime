package com.primevoice.audio
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
object AudioPlayerManager {
    private var exoPlayer: ExoPlayer? = null
    fun getPlayer(context: Context): ExoPlayer {
        if (exoPlayer == null) exoPlayer = ExoPlayer.Builder(context.applicationContext).build().apply { repeatMode = Player.REPEAT_MODE_OFF }
        return exoPlayer!!
    }
    fun play(context: Context, uriString: String) {
        val player = getPlayer(context)
        player.stop(); player.clearMediaItems()
        player.setMediaItem(MediaItem.fromUri(Uri.parse(uriString))); player.prepare(); player.play()
    }
    fun stop() { exoPlayer?.stop() }
}
