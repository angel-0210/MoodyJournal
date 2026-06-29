package com.example.journalapp.util

import android.content.Context
import android.media.MediaPlayer
import androidx.core.net.toUri
import java.io.File

interface AudioPlayer {
    fun playFile(file: File)
    fun stop()
    fun pause()
    fun resume()
    fun seekTo(position: Int)
    fun release()
    val isPlaying: Boolean
    val currentPosition: Int
    val duration: Int
}

class AndroidAudioPlayer(
    private val context: Context
) : AudioPlayer {

    private var player: MediaPlayer? = null

    override val isPlaying: Boolean
        get() = player?.isPlaying ?: false

    override val currentPosition: Int
        get() = player?.currentPosition ?: 0

    override val duration: Int
        get() = player?.duration ?: 0

    override fun playFile(file: File) {
        MediaPlayer.create(context, file.toUri()).apply {
            player = this
            start()
        }
    }

    override fun stop() {
        player?.stop()
        player?.release()
        player = null
    }

    override fun pause() {
        player?.pause()
    }

    override fun resume() {
        player?.start()
    }

    override fun seekTo(position: Int) {
        player?.seekTo(position)
    }

    override fun release() {
        player?.release()
        player = null
    }
}
