package io.github.moonthepage.beatloom.equations

/**
 * EquationType = the REGISTRY of equations AND the GUI dropdown, in one enum.
 *
 * Each entry carries its implementation, so the dropdown and the list of equations can
 * never get out of sync (no more "keep the same order as CHALK_PRESETS" comments).
 *
 * TO ADD A NEW EQUATION:
 *   1. create `MyEquation.kt` with `object MyEquation : BratLoomEquation { ... }`
 *   2. add one line here, with a name that differs from the object's name, e.g.
 *      `Mine(MyEquation),`  (this name is what the dropdown shows)
 */
enum class EquationType(val equation: BeatLoomEquation) {
    Lissajous(LissajousEquation),
    Hypotrochoid(HypotrochoidEquation),
    Epitrochoid(EpitrochoidEquation),
    Rose(RoseEquation),
    Epicycles(EpicyclesEquation),
    Harmonograph(HarmonographEquation),
    Butterfly(ButterflyEquation),
    Superformula(SuperformulaEquation),
    Superellipse(SuperellipseEquation)
}
