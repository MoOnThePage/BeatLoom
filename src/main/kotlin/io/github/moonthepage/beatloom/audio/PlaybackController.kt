package io.github.moonthepage.beatloom.audio

import java.io.File
import java.util.concurrent.ConcurrentLinkedQueue

/**
 * PlaybackController = the "brain" that connects the [Playlist] (what to play)
 * with the [MusicPlayer] (how to play).
 *
 * [loopEnabled] is a LAMBDA (a function stored in a variable) so this class can ask
 * "is looping on?" without depending on the GUI class.
 */
class PlaybackController(
    private val player: MusicPlayer,
    private val playlist: Playlist,
    private val loopEnabled: () -> Boolean
) {
    /**
     * Drop events may arrive from a different thread than the draw loop, so they wait
     * in a thread-safe queue and are processed at the start of the next frame.
     */
    private val pendingDrops = ConcurrentLinkedQueue<File>()

    /** Called from the window's drop listener. */
    fun enqueueDrop(files: List<File>) {
        if (files.isEmpty()) println("No supported audio file in the drop")
        else pendingDrops.addAll(files)
    }

    /** Call at the start of every frame: moves queued drops into the playlist. */
    fun flushPendingDrops() {
        if (pendingDrops.isEmpty()) return
        val batch = generateSequence { pendingDrops.poll() }.toList()
        val firstNew = playlist.addAll(batch)
        println("Added ${batch.size} file(s). Playlist now has ${playlist.size}.")
        // If nothing is playing, start with the first newly added file.
        if (!player.isActive) startAt(firstNew)
    }

    /**
     * Starts the entry at [startIndex] (wrapping around the ends). A file that cannot
     * be played is removed and the next is tried, so one broken file never freezes
     * the whole playlist.
     */
    fun startAt(startIndex: Int) {
        var i = startIndex
        while (!playlist.isEmpty) {
            i = Math.floorMod(i, playlist.size)
            if (player.load(playlist[i])) {
                playlist.currentIndex = i
                return
            }
            println("Removing unplayable file: ${playlist[i].name}")
            playlist.removeAt(i) // the following track now sits at index i
        }
        player.stop()
        playlist.currentIndex = -1
    }

    /**
     * Moves forward (+1) or backward (-1).
     * [auto] = true when called because a track ended by itself: running off the end
     * then stops playback if looping is off.
     */
    fun advance(step: Int, auto: Boolean) {
        if (playlist.isEmpty) {
            player.stop()
            return
        }
        val next = playlist.currentIndex + step
        if (auto && !loopEnabled() && next >= playlist.size) {
            player.stop()
            return
        }
        startAt(next)
    }

    fun next() = advance(+1, auto = false)
    fun previous() = advance(-1, auto = false)
    fun togglePause() = player.togglePause()

    fun clear() {
        player.stop()
        playlist.clear()
    }

    /** Call once per frame: if the current track finished by itself, go to the next. */
    fun advanceIfTrackEnded() {
        if (player.hasFinishedOnItsOwn) advance(+1, auto = true)
    }

    /** Text for the window title. */
    fun statusText(): String = when {
        player.trackName.isEmpty() -> "no music - drop audio files here"
        player.isPaused -> "paused: ${player.trackName} (${playlist.currentIndex + 1}/${playlist.size})"
        else -> "playing: ${player.trackName} (${playlist.currentIndex + 1}/${playlist.size})"
    }
}
