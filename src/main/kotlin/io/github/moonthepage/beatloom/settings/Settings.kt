package io.github.moonthepage.beatloom.settings

import org.openrndr.extra.parameters.ActionParameter
import org.openrndr.extra.parameters.BooleanParameter
import org.openrndr.extra.parameters.DoubleParameter
import org.openrndr.extra.parameters.IntParameter
import org.openrndr.extra.parameters.OptionParameter

import io.github.moonthepage.beatloom.color.ColorMode
import io.github.moonthepage.beatloom.color.LineColor
import io.github.moonthepage.beatloom.equations.EquationType

/**
 * Everything you tweak WHILE running.
 *
 * orx-gui reads this class with reflection and builds one control per annotated member:
 * sliders for numbers, checkboxes for booleans, dropdowns for enums, buttons for
 * functions marked @ActionParameter. The class and the enums it uses must be PUBLIC.
 *
 * This class holds DATA ONLY. It does not know about audio or drawing. The buttons just
 * call the lambdas below, which the app fills in (see ChalkApp).
 */
class Settings {
    // ----- Playlist buttons (filled in by the app) -----
    var onPrevious: () -> Unit = {}
    var onPauseResume: () -> Unit = {}
    var onNext: () -> Unit = {}
    var onClear: () -> Unit = {}

    @ActionParameter("Previous track", order = 0)
    fun previousTrack() = onPrevious()

    @ActionParameter("Pause / resume", order = 1)
    fun pauseResume() = onPauseResume()

    @ActionParameter("Next track", order = 2)
    fun nextTrack() = onNext()

    @ActionParameter("Clear playlist", order = 3)
    fun clearPlaylist() = onClear()

    @BooleanParameter("Loop playlist", order = 4)
    var loopPlaylist = true

    // ----- The picture -----
    @OptionParameter("Equation", order = 10)
    var equation = EquationType.Lissajous

    @IntParameter("Mirrored copies", 1, 8, order = 11)
    var copies = 3

    // ----- Color -----
    @OptionParameter("Color mode", order = 20)
    var colorMode = ColorMode.Manual

    @OptionParameter("Manual color", order = 21)
    var color = LineColor.White

    @IntParameter("Colors at once (multicolor)", 2, 3, order = 22)
    var colorsAtOnce = 3

    @DoubleParameter("Color glide speed", 0.5, 10.0, order = 23)
    var colorEaseSpeed = 3.0

    // ----- Music reaction -----
    @DoubleParameter("Music gain", 0.01, 0.5, order = 30)
    var gain = 0.1

    @DoubleParameter("Beat strength", 0.0, 2.0, order = 31)
    var beatStrength = 1.0

    @DoubleParameter("Beat sensitivity", 1.05, 2.5, order = 32)
    var beatSensitivity = 1.3

    @DoubleParameter("Chalk fade", 0.02, 0.6, order = 33)
    var chalkFade = 0.2
}