package io.github.moonthepage.beatloom.audio

import java.io.File

/**
 * Playlist = PURE DATA: the ordered files and which one is current.
 * It does not play anything; [PlaybackController] does that.
 */
class Playlist {
    private val files = ArrayList<File>()

    /** Index of the playing entry, or -1 when nothing is playing. */
    var currentIndex = -1

    val size: Int get() = files.size
    val isEmpty: Boolean get() = files.isEmpty()

    operator fun get(index: Int): File = files[index]

    /** Appends files and returns the index of the FIRST new one. */
    fun addAll(newFiles: List<File>): Int {
        val first = files.size
        files.addAll(newFiles)
        return first
    }

    fun removeAt(index: Int) {
        files.removeAt(index)
    }

    fun clear() {
        files.clear()
        currentIndex = -1
    }
}
