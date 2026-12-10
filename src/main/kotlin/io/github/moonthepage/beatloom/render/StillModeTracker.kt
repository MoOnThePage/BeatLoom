package io.github.moonthepage.beatloom.render

import io.github.moonthepage.beatloom.settings.Settings

/**
 * In still mode (no music) the canvas is only repainted when something changed.
 * Each frame we build a "signature" of the settings that change the picture and
 * compare it with the previous one. If you add a GUI setting that changes the
 * look, add it to the signature below.
 */
class StillModeTracker {
    private var lastSignature: List<Any> = emptyList()

    var needsRedraw = true
        private set

    /** Call once per frame, before deciding whether to draw. */
    fun observe(s: Settings) {
        val signature = listOf<Any>(s.equation, s.copies, s.colorMode, s.color, s.colorsAtOnce)
        if (signature != lastSignature) {
            lastSignature = signature
            needsRedraw = true
        }
    }

    /** Call after a repaint happened. */
    fun markDrawn() {
        needsRedraw = false
    }
}
