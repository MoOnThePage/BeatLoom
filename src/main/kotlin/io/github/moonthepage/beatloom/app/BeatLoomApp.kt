package io.github.moonthepage.beatloom.app

import org.openrndr.KEY_ESCAPE
import org.openrndr.application
import org.openrndr.extra.gui.GUI

import io.github.moonthepage.beatloom.audio.AudioFileScanner
import io.github.moonthepage.beatloom.audio.MusicPlayer
import io.github.moonthepage.beatloom.audio.MusicReactor
import io.github.moonthepage.beatloom.audio.PlaybackController
import io.github.moonthepage.beatloom.audio.Playlist
import io.github.moonthepage.beatloom.color.ColorController
import io.github.moonthepage.beatloom.config.BeatLoomConfig
import io.github.moonthepage.beatloom.render.BeatLoomRenderer
import io.github.moonthepage.beatloom.render.FrameContext
import io.github.moonthepage.beatloom.render.StillModeTracker
import io.github.moonthepage.beatloom.settings.Settings
import org.openrndr.Fullscreen

/**
 * THE COMPOSITION ROOT: the only place that knows about ALL the parts.
 * It creates every object, connects them, and runs the frame loop.
 * It contains no equations, no drawing code and no audio code, only wiring.
 *
 * Rule of thumb when you extend the project: new feature = new class in its own
 * package + a few lines here to connect it.
 */
fun beatLoomApplication() = application {

    configure {
        width = BeatLoomConfig.WINDOW_WIDTH
        height = BeatLoomConfig.WINDOW_HEIGHT
        windowResizable = true
//        fullscreen = Fullscreen.CURRENT_DISPLAY_MODE
    }

    program {

        // ---------- 1. CREATE THE PARTS ----------
        val settings = Settings()                       // what the GUI edits
        val musicPlayer = MusicPlayer()                 // plays one file
        val playlist = Playlist()                       // ordered files
        val playback = PlaybackController(musicPlayer, playlist) { settings.loopPlaylist }
        val reactor = MusicReactor()                    // sound -> numbers + beats
        val colors = ColorController()                  // color state and gliding
        val renderer = BeatLoomRenderer(drawer, drawer.width, drawer.height)
        val stillTracker = StillModeTracker()           // repaint only if changed (still mode)

        // ---------- 2. CONNECT EVENTS ----------
        // Dropped files/folders -> queue (processed at the start of the next frame).
        window.drop.listen { event ->
            playback.enqueueDrop(AudioFileScanner.collect(event.files))
        }

        // GUI buttons -> playback actions.
        settings.onNext = { playback.next() }
        settings.onPrevious = { playback.previous() }
        settings.onClear = { playback.clear() }
        settings.onPauseResume = { playback.togglePause() }

        // GUI() builds the panel, add() fills it from our settings object,
        // extend() makes it draw on top of the sketch.
        val gui = GUI()
        gui.add(settings, "Controls")
        extend(gui)

        // The ONLY keyboard control: ESC quits.
        keyboard.keyDown.listen {
            if (it.key == KEY_ESCAPE) application.exit()
        }

        ended.listen { musicPlayer.shutdown() }

        // ---------- 3. THE FRAME LOOP ----------
        var lastSeconds = 0.0

        extend {
            val dt = seconds - lastSeconds
            lastSeconds = seconds

            // A) Housekeeping: new drops, GUI changes, finished tracks, window resize.
            playback.flushPendingDrops()
            stillTracker.observe(settings)
            playback.advanceIfTrackEnded()
            val resized = renderer.ensureSize(drawer)

            // B) Sound -> numbers. A beat nudges the colors.
            val isBeat = reactor.update(musicPlayer, dt, seconds, settings)
            if (isBeat) colors.onBeat(settings.colorMode)
            colors.update(dt, settings.colorMode, settings.color, settings.colorEaseSpeed)

            val musicActive = musicPlayer.isActive
            val equation = settings.equation.equation
            window.title = "${equation.name}  |  ${playback.statusText()}  |  ESC = quit"

            // C) Paint the canvas only if needed:
            //    music playing -> every frame; still -> after a change, resize, or during a color glide.
            if (musicActive || stillTracker.needsRedraw || colors.isGliding(settings.colorMode) || resized) {
                val frame = FrameContext(
                    musicActive = musicActive,
                    musicTime = reactor.musicTime,
                    bass = reactor.smoothBass,
                    mid = reactor.smoothMid,
                    high = reactor.smoothHigh,
                    equationBands = reactor.equationBands,
                    bandColors = colors.bandColors(settings.colorMode, settings.colorsAtOnce)
                )
                renderer.draw(drawer, equation, frame, settings)
                stillTracker.markDrawn()
            }

            // D) Show the board. The GUI draws itself on top after this.
            renderer.present(drawer)
        }
    }
}