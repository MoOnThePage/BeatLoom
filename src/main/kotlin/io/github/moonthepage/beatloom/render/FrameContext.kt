package io.github.moonthepage.beatloom.render

import org.openrndr.color.ColorRGBa
import io.github.moonthepage.beatloom.audio.BandLevels

/**
 * Everything the renderer needs to know about THIS frame, bundled in one immutable
 * data class. The renderer never reads audio or color state directly, which keeps
 * it independent and easy to extend (add a field here when you add a visual effect).
 */
data class FrameContext(
    /** True = music playing (fade and layer); false = still picture (wipe and stack). */
    val musicActive: Boolean,
    /** Clock that only runs while music plays. Drives the sweep and the rotation. */
    val musicTime: Double,
    /** Smoothed band levels, NOT scaled by the Beat strength slider. */
    val bass: Double,
    val mid: Double,
    val high: Double,
    /** Scaled levels the equations read to react to the music. */
    val equationBands: BandLevels,
    /** One color per slice of the fan (1 entry in single-color modes). */
    val bandColors: List<ColorRGBa>
)
