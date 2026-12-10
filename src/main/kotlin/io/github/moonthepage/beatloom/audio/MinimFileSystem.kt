package io.github.moonthepage.beatloom.audio

import java.io.File
import java.io.InputStream

/**
 * Minim (the audio library) normally lives inside a Processing sketch. Outside
 * Processing it needs a "parent" object with two methods, which it calls by
 * REFLECTION (it looks them up by name): sketchPath and createInput.
 *
 * It is a normal PUBLIC class (not an anonymous object) so reflection can reach it.
 * The method names must NOT be changed.
 */
class MinimFileSystem {
    fun sketchPath(fileName: String?): String = fileName ?: ""

    fun createInput(fileName: String?): InputStream? =
        File(fileName ?: "").inputStream()
}
