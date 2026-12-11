package scqffold.qfoldmod.gui

import kotlin.math.roundToInt

/**
 * Hue × shade square: u = hue (0..1, red to red), v = white (0) -> full color (0.5) -> black (1).
 * That is HSL with saturation 1 and lightness 1 - v, so muted colors project onto their hue and lightness.
 */
object ColorPickerMath {
    fun hueColor(u: Double): Int {
        val h = (u.coerceIn(0.0, 1.0) * 6.0) % 6.0
        val x = 1.0 - kotlin.math.abs(h % 2.0 - 1.0)
        val (r, g, b) = when (h.toInt()) {
            0 -> Triple(1.0, x, 0.0)
            1 -> Triple(x, 1.0, 0.0)
            2 -> Triple(0.0, 1.0, x)
            3 -> Triple(0.0, x, 1.0)
            4 -> Triple(x, 0.0, 1.0)
            else -> Triple(1.0, 0.0, x)
        }
        return rgb(r, g, b)
    }

    fun colorAt(u: Double, v: Double): Int {
        val pure = hueColor(u)
        val t = v.coerceIn(0.0, 1.0)
        return if (t < 0.5) lerp(0xFFFFFF, pure, t * 2) else lerp(pure, 0x000000, (t - 0.5) * 2)
    }

    fun positionOf(rgb: Int): Pair<Double, Double> {
        val r = (rgb shr 16 and 0xFF) / 255.0
        val g = (rgb shr 8 and 0xFF) / 255.0
        val b = (rgb and 0xFF) / 255.0
        val max = maxOf(r, g, b)
        val min = minOf(r, g, b)
        val v = 1.0 - (max + min) / 2
        if (max == min) return 0.0 to v
        val d = max - min
        val h = when (max) {
            r -> ((g - b) / d).mod(6.0)
            g -> (b - r) / d + 2
            else -> (r - g) / d + 4
        }
        return h / 6.0 to v
    }

    fun toHex(rgb: Int): String = "%06X".format(rgb and 0xFFFFFF)

    private fun lerp(a: Int, b: Int, t: Double): Int {
        fun ch(shift: Int) = ((a shr shift and 0xFF) * (1 - t) + (b shr shift and 0xFF) * t).roundToInt()
        return (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }

    private fun rgb(r: Double, g: Double, b: Double) =
        ((r * 255).roundToInt() shl 16) or ((g * 255).roundToInt() shl 8) or (b * 255).roundToInt()
}
