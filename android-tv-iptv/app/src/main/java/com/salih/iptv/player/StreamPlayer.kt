package com.salih.iptv.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/**
 * Media3 / ExoPlayer sarmalayıcı.
 * VLC alternatifi için aynı arayüzle libVLC bağlanabilir.
 */
class StreamPlayer(context: Context) {

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context.applicationContext).build().apply {
        repeatMode = Player.REPEAT_MODE_OFF
        playWhenReady = true
    }

    fun play(url: String) {
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.play()
    }

    fun pause() = exoPlayer.pause()

    fun resume() = exoPlayer.play()

    fun release() {
        exoPlayer.release()
    }
}
