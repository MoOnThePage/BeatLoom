package io.github.moonthepage.beatloom.config

/**
 * BeatLoomConfig = every FIXED tuning number of the sketch, in one place.
 *
 * "Fixed" means: you change it in code and re-run. Anything you want to tweak
 * WHILE running belongs in [io.github.moonthepage.beatloom.settings.Settings]
 * (the GUI) instead.
 *
 * An `object` is a singleton: exactly one instance exists, and you use it as
 * `BeatLoomConfig.BEAT_COOLDOWN`. `const val` values are inlined at compile time,
 * so they cost nothing at runtime (they must be primitives or Strings).
 */
object BeatLoomConfig {

    // ---------------- Window ----------------
    const val WINDOW_WIDTH = 1080 / 2
    const val WINDOW_HEIGHT = 1920 / 2

    // ---------------- Colors ----------------
    /** How many slices the fan of lines is cut into in multicolor mode.
     *  More slices = smoother gradient, but more draw calls. */
    const val MULTI_COLOR_BANDS = 24

    // ---------------- Beat detection ----------------
    /** Minimum seconds between two beats, so one kick can't trigger twice. */
    const val BEAT_COOLDOWN = 0.25

    /** Ignore very quiet bass so silence or noise never counts as a beat. */
    const val BEAT_MIN_LEVEL = 0.08

    // ---------------- Music reaction ----------------
    /** How slowly a loud value falls after a beat (0 = instantly, 0.99 = very slowly). */
    const val RELEASE = 0.9

    /** How much the whole picture zooms on a bass hit. */
    const val SCALE_PULSE = 0.08

    /** How much the bass speeds up the animation (2.5 = up to 3.5x faster on a hit). */
    const val SPEED_BOOST = 2.5

    /** How fast the picture turns, in degrees per unit of music time. */
    const val TURN_SPEED = 6.0

    // ---------------- Chalk look ----------------
    /** Dust pass: wide and faint. */
    const val CHALK_DUST_WIDTH = 3.5
    const val CHALK_DUST_ALPHA = 0.05

    /** Chalk pass: thin and brighter. */
    const val CHALK_LINE_WIDTH = 1.0

    /** How strongly the grain erodes the chalk (0 = none, 1 = very scratchy). */
    const val CHALK_GRAIN_STRENGTH = 0.8

    /** With no music there are no frames to build the chalk up, so the still
     *  picture is drawn this many times in one go. Raise for a brighter still image. */
    const val STILL_BUILDUP_PASSES = 12

    // ---------------- Audio files ----------------
    /** File extensions Minim can play. Anything else that is dropped is ignored. */
    val SUPPORTED_AUDIO: Set<String> = setOf("mp3", "wav", "aiff", "aif", "au", "snd")
}
