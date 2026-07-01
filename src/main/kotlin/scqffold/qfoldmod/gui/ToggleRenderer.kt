package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphics
import kotlin.math.sqrt

object ToggleRenderer {

    private const val COLOR_BLUE = 0xFF4A9EFF.toInt()
    private const val GAP = 1

    fun drawToggle(graphics: GuiGraphics, centerX: Int, centerY: Int, radius: Int, enabled: Boolean) {
        if (enabled) drawRingWithFill(graphics, centerX, centerY, radius)
        else drawRing(graphics, centerX, centerY, radius)
    }

    private fun drawRing(graphics: GuiGraphics, cx: Int, cy: Int, r: Int) {
        val outer = r + 0.5
        val inner = r - 0.35
        for (dy in -r..r) {
            for (dx in -r..r) {
                val dist = sqrt((dx * dx + dy * dy).toDouble())
                if (dist <= outer && dist > inner) {
                    graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, COLOR_BLUE)
                }
            }
        }
    }

    private fun drawRingWithFill(graphics: GuiGraphics, cx: Int, cy: Int, r: Int) {
        drawRing(graphics, cx, cy, r)
        val innerR = r - GAP
        if (innerR > 0) {
            val threshold = innerR - 0.5
            for (dy in -innerR..innerR) {
                for (dx in -innerR..innerR) {
                    val dist = sqrt((dx * dx + dy * dy).toDouble())
                    if (dist <= threshold) {
                        graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, COLOR_BLUE)
                    }
                }
            }
        }
    }
}