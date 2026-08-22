package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.sqrt

object ToggleRenderer {

    private const val GAP = 1

    fun drawToggle(graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int, radius: Int, enabled: Boolean, color: Int) {
        if (enabled) drawRingWithFill(graphics, centerX, centerY, radius, color)
        else drawRing(graphics, centerX, centerY, radius, color)
    }

    private fun drawRing(graphics: GuiGraphicsExtractor, cx: Int, cy: Int, r: Int, color: Int) {
        val outer = r + 0.5
        val inner = r - 0.35
        for (dy in -r..r) {
            for (dx in -r..r) {
                val dist = sqrt((dx * dx + dy * dy).toDouble())
                if (dist <= outer && dist > inner) {
                    graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color)
                }
            }
        }
    }

    private fun drawRingWithFill(graphics: GuiGraphicsExtractor, cx: Int, cy: Int, r: Int, color: Int) {
        drawRing(graphics, cx, cy, r, color)
        val innerR = r - GAP
        if (innerR > 0) {
            val threshold = innerR - 0.5
            for (dy in -innerR..innerR) {
                for (dx in -innerR..innerR) {
                    val dist = sqrt((dx * dx + dy * dy).toDouble())
                    if (dist <= threshold) {
                        graphics.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, color)
                    }
                }
            }
        }
    }
}