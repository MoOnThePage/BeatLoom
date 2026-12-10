package io.github.moonthepage.beatloom.audio

import io.github.moonthepage.beatloom.config.BeatLoomConfig
import java.io.File

/** Turns dropped paths (files and/or folders) into a clean list of audio files. */
object AudioFileScanner {

    /**
     * A dropped folder contributes its audio files sorted by name.
     * Anything that is not a supported audio file is silently skipped.
     */
    fun collect(paths: List<String>): List<File> =
        paths
            .map { File(it) }
            .flatMap { dropped ->
                if (dropped.isDirectory) dropped.listFiles()?.sortedBy { it.name } ?: emptyList()
                else listOf(dropped)
            }
            .filter { it.isFile && it.extension.lowercase() in BeatLoomConfig.SUPPORTED_AUDIO }
}
