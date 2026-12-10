package io.github.moonthepage.beatloom.render

import org.openrndr.draw.Drawer
import org.openrndr.draw.isolated
import org.openrndr.draw.isolatedWithTarget
import org.openrndr.draw.renderTarget
import org.openrndr.math.Vector2
import io.github.moonthepage.beatloom.color.BeatLoomColors
import io.github.moonthepage.beatloom.config.BeatLoomConfig
import io.github.moonthepage.beatloom.equations.BeatLoomEquation
import io.github.moonthepage.beatloom.settings.Settings

/**
 * Renderer owns everything about DRAWING: the chalkboard canvas, the grain,
 * and the two-pass chalk strokes. It knows nothing about audio or the playlist;
 * it just receives a [FrameContext] and draws it.
 *
 * Two steps each frame:
 *   1. [draw]    paints onto the off-screen canvas (only when something changed)
 *   2. [present] puts canvas + grain on the screen (every frame)
 */
class BeatLoomRenderer(drawer: Drawer, initialWidth: Int, initialHeight: Int) {

    private var canvas = renderTarget(initialWidth.coerceAtLeast(1), initialHeight.coerceAtLeast(1)) { colorBuffer() }
    private var grain = BeatLoomGrain.create(initialWidth.coerceAtLeast(1), initialHeight.coerceAtLeast(1))

    // Reused every frame so we do not allocate a new list 60 times per second.
    private val segments = ArrayList<Vector2>()

    init {
        clearCanvas(drawer)
    }

    /** Ensures the off-screen canvas and grain texture match the current drawer size. Returns true if resized. */
    fun ensureSize(drawer: Drawer): Boolean {
        val targetW = drawer.width
        val targetH = drawer.height
        if (targetW <= 0 || targetH <= 0) return false
        if (targetW == canvas.width && targetH == canvas.height) return false

        canvas.colorBuffer(0).destroy()
        canvas.detachColorAttachments()
        canvas.destroy()
        grain.destroy()

        canvas = renderTarget(targetW, targetH) { colorBuffer() }
        grain = BeatLoomGrain.create(targetW, targetH)
        clearCanvas(drawer)
        return true
    }

    private fun clearCanvas(drawer: Drawer) {
        drawer.isolatedWithTarget(canvas) {
            ortho(canvas)
            clear(BeatLoomColors.BACKGROUND)
        }
    }

    /** Paints one frame onto the canvas. */
    fun draw(drawer: Drawer, equation: BeatLoomEquation, frame: FrameContext, s: Settings) {
        ensureSize(drawer)
        buildSegments(equation, frame)

        val w = canvas.width.toDouble()
        val h = canvas.height.toDouble()

        // Scale the visual proportionally to the current window size relative to the base config
        val responsiveScale = minOf(
            w / BeatLoomConfig.WINDOW_WIDTH.toDouble(),
            h / BeatLoomConfig.WINDOW_HEIGHT.toDouble()
        )

        // Mids make the lines more opaque, highs make them thicker.
        val lineAlpha = (0.2 + frame.mid * 0.2).coerceIn(0.0, 1.0)
        val lineWidth = BeatLoomConfig.CHALK_LINE_WIDTH + frame.high * 2.0

        // With music: one layer per frame on top of the fading old picture.
        // Without music: wipe the board and stack several layers at once.
        val passes = if (frame.musicActive) 1 else BeatLoomConfig.STILL_BUILDUP_PASSES
        val bandCount = frame.bandColors.size

        drawer.isolatedWithTarget(canvas) {
            ortho(canvas)
            stroke = null

            if (frame.musicActive) {
                // Fade the old chalk toward the background (smudge trails).
                fill = BeatLoomColors.BACKGROUND.opacify(s.chalkFade)
                rectangle(0.0, 0.0, w, h)
            } else {
                clear(BeatLoomColors.BACKGROUND)
            }

            // Middle of the window, responsive window scale + bass zoom pulse, then turn.
            translate(w / 2.0, h / 2.0)
            scale(responsiveScale * (1.0 + frame.bass * BeatLoomConfig.SCALE_PULSE))
            rotate(frame.musicTime * BeatLoomConfig.TURN_SPEED)

            fill = null

            repeat(passes) {
                for (copy in 0 until s.copies) {
                    isolated {
                        rotate(360.0 / s.copies * copy)

                        // Draw the fan one band at a time, each in its own color.
                        // Every line owns TWO consecutive entries in `segments`
                        // (start and end point), hence the "* 2".
                        for (b in 0 until bandCount) {
                            val from = (b * equation.lines / bandCount) * 2
                            val to = ((b + 1) * equation.lines / bandCount) * 2
                            if (to <= from) continue
                            val slice = segments.subList(from, to)
                            val bandColor = frame.bandColors[b]

                            // Pass 1: wide, faint "chalk dust".
                            strokeWeight = BeatLoomConfig.CHALK_DUST_WIDTH + frame.high
                            stroke = bandColor.opacify(BeatLoomConfig.CHALK_DUST_ALPHA + frame.mid * 0.05)
                            lineSegments(slice)

                            // Pass 2: thin chalk line.
                            strokeWeight = lineWidth
                            stroke = bandColor.opacify(lineAlpha)
                            lineSegments(slice)
                        }
                    }
                }
            }
        }
    }

    /** Shows the board: background, then the chalk canvas, then the grain on top. */
    fun present(drawer: Drawer) {
        drawer.isolated {
            drawer.ortho()
            drawer.clear(BeatLoomColors.BACKGROUND)
            drawer.image(canvas.colorBuffer(0), 0.0, 0.0, drawer.width.toDouble(), drawer.height.toDouble())
            drawer.image(grain, 0.0, 0.0, drawer.width.toDouble(), drawer.height.toDouble())
        }
    }

    /** Computes this frame's line endpoints into [segments]. */
    private fun buildSegments(equation: BeatLoomEquation, frame: FrameContext) {
        segments.clear()
        val base = frame.musicTime * equation.speed
        for (i in 0 until equation.lines) {
            val t = base + i * equation.spacing
            segments.add(equation.curveA(t, frame.equationBands))
            segments.add(equation.curveB(t, frame.equationBands))
        }
    }
}