package io.github.moonthepage.beatloom.math

import org.openrndr.math.Vector2
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/**
 * Curves = the mathematical building blocks, one function per equation FAMILY.
 * They are generic (all the numbers are parameters). The files in `equations/`
 * choose the numbers and connect them to the music.
 * Each takes a parameter [t] (an angle or time) and returns a point.
 */
object Curves {

    /** x = size*sin(a*t + phase), y = size*sin(b*t) */
    fun lissajous(t: Double, a: Double, b: Double, phase: Double, size: Double) =
        Vector2(size * sin(a * t + phase), size * sin(b * t))

    /** Point on a small circle (r) rolling INSIDE a big one (bigR), pen at distance d. */
    fun hypotrochoid(t: Double, bigR: Double, r: Double, d: Double, scale: Double) =
        Vector2(
            scale * ((bigR - r) * cos(t) + d * cos((bigR - r) / r * t)),
            scale * ((bigR - r) * sin(t) - d * sin((bigR - r) / r * t))
        )

    /** Like the hypotrochoid, but the small circle rolls OUTSIDE the big one. */
    fun epitrochoid(t: Double, bigR: Double, r: Double, d: Double, scale: Double) =
        Vector2(
            scale * ((bigR + r) * cos(t) - d * cos((bigR + r) / r * t)),
            scale * ((bigR + r) * sin(t) - d * sin((bigR + r) / r * t))
        )

    /** Polar rose: radius = size*cos(k*theta). */
    fun rose(theta: Double, k: Double, size: Double): Vector2 {
        val radius = size * cos(k * theta)
        return Vector2(radius * cos(theta), radius * sin(theta))
    }

    /** Sum of rotating arms. Each term is (radius, frequency). */
    fun epicycles(t: Double, terms: List<Pair<Double, Double>>): Vector2 {
        var x = 0.0
        var y = 0.0
        for ((radius, frequency) in terms) {
            x += radius * cos(frequency * t)
            y += radius * sin(frequency * t)
        }
        return Vector2(x, y)
    }

    /** One AXIS of a harmonograph: two decaying sine waves. Call twice (x and y). */
    fun harmonograph(
        t: Double,
        a1: Double, f1: Double, p1: Double, d1: Double,
        a2: Double, f2: Double, p2: Double, d2: Double
    ): Double {
        val tt = t % 25.0 // loop so the decay restarts instead of fading to nothing
        return a1 * sin(f1 * tt + p1) * exp(-d1 * tt) + a2 * sin(f2 * tt + p2) * exp(-d2 * tt)
    }

    /** The "butterfly curve" (Temple Fay). */
    fun butterfly(t: Double, scale: Double): Vector2 {
        val theta = t % (12.0 * PI)
        val radius = exp(sin(theta)) - 2.0 * cos(4.0 * theta) + sin((2.0 * theta - PI) / 24.0).pow(5)
        return Vector2(scale * radius * sin(theta), -scale * radius * cos(theta))
    }

    /** Gielis superformula. */
    fun superformula(theta: Double, m: Double, n1: Double, n2: Double, n3: Double, size: Double): Vector2 {
        val c = abs(cos(m * theta / 4.0)).pow(n2)
        val s = abs(sin(m * theta / 4.0)).pow(n3)
        val radius = size * (c + s).pow(-1.0 / n1)
        return Vector2(radius * cos(theta), radius * sin(theta))
    }

    /** Lamé curve: n=2 is an ellipse, n>2 squarer, n<2 star-like. */
    fun superellipse(t: Double, a: Double, b: Double, n: Double) =
        Vector2(
            a * sign(cos(t)) * abs(cos(t)).pow(2.0 / n),
            b * sign(sin(t)) * abs(sin(t)).pow(2.0 / n)
        )
}
