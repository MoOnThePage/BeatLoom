import io.github.moonthepage.beatloom.app.beatLoomApplication

/**
 * ENTRY POINT.
 *
 * Main.kt stays in the default package (the root of src/main/kotlin) on purpose:
 * the OPENRNDR Gradle template points "mainClass" at "MainKt", so keeping this
 * file here means build.gradle.kts does not need to change.
 *
 * All the real work lives in the `chalk` packages. This file only starts it.
 */

fun main() = beatLoomApplication()
