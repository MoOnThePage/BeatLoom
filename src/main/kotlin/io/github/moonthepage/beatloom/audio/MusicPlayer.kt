package io.github.moonthepage.beatloom.audio

import ddf.minim.AudioPlayer
import ddf.minim.Minim
import ddf.minim.analysis.FFT
import java.io.File

/**
 * MusicPlayer = a thin wrapper around Minim. The rest of the program never touches
 * Minim directly, so if you ever swap the audio library, only this file changes.
 *
 * Responsibilities: load ONE file and play it (no looping), pause/resume, and
 * analyse the sound into bass/mid/high.
 * NOT its job: the playlist order (see [PlaybackController]).
 */
class MusicPlayer {

    private val minim: Minim? = try {
        Minim(MinimFileSystem())
    } catch (e: Exception) {
        println("Could not start the audio engine: ${e.message}")
        null
    }

    private var player: AudioPlayer? = null
    private var fft: FFT? = null          // frequency analyzer attached to the track

    var trackName = ""
        private set
    var isPaused = false
        private set

    /** True while a track is loaded. False = "still mode". */
    val isActive: Boolean get() = player != null && fft != null

    /** True when the track ran out by itself (not paused by the user). */
    val hasFinishedOnItsOwn: Boolean
        get() {
            val p = player ?: return false
            return !isPaused && !p.isPlaying
        }

    /** Loads and starts [file]. Returns false if it could not be played. */
    fun load(file: File): Boolean {
        val engine = minim ?: return false
        stop()
        return try {
            val newPlayer = engine.loadFile(file.absolutePath, 1024) ?: return false
            newPlayer.play()
            player = newPlayer
            fft = FFT(newPlayer.bufferSize(), newPlayer.sampleRate())
            trackName = file.name
            println("Playing ${file.name}")
            true
        } catch (e: Exception) {
            println("Could not load ${file.name}: ${e.message}")
            false
        }
    }

    /** Stops and releases the current track. The sketch returns to still mode. */
    fun stop() {
        try {
            player?.pause()
            player?.close()
        } catch (_: Exception) {
        }
        player = null
        fft = null
        trackName = ""
        isPaused = false
    }

    fun togglePause() {
        val p = player ?: return
        if (isPaused) p.play() else p.pause()
        isPaused = !isPaused
    }

    /**
     * Runs the FFT on what is playing right now and returns the three band averages
     * multiplied by [gain]. Returns null when nothing is playing.
     */
    fun readBands(gain: Double): BandReading? {
        val analyzer = fft ?: return null
        val p = player ?: return null
        analyzer.forward(p.mix)
        return BandReading(
            bass = analyzer.calcAvg(20.0f, 250.0f).toDouble() * gain,
            mid = analyzer.calcAvg(250.0f, 2000.0f).toDouble() * gain,
            high = analyzer.calcAvg(2000.0f, 8000.0f).toDouble() * gain
        )
    }

    /** Call once when the program ends. */
    fun shutdown() {
        try {
            player?.pause()
            player?.close()
            minim?.stop()
        } catch (_: Exception) {
        }
    }
}
