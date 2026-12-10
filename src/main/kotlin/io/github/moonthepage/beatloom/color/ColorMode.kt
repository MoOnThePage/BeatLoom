package io.github.moonthepage.beatloom.color

/** The three ways the line color can behave. Shown as a GUI dropdown. */
enum class ColorMode {
    /** You pick one color in the dropdown. */
    Manual,

    /** One color at a time, gliding to the next palette color on each beat. */
    BeatShift,

    /** Two or three palette colors visible at once, sliding on each beat. */
    MultiColor
}
