package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import kotlin.math.sqrt

object ToggleRenderer {

    private const val GAP = 1

    private class Span(val dy: Int, val dx1: Int, val dx2: Int)

    private val spanCache = HashMap<Int, List<Span>>()

    fun drawToggle(graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int, radius: Int, enabled: Boolean, color: Int) {
        draw(graphics, centerX, centerY, spans(radius, ring = true, dot = enabled), color)
    }

    fun drawDot(graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int, radius: Int, color: Int) {
        draw(graphics, centerX, centerY, spans(radius, ring = false, dot = true), color)
    }

    fun dotExtent(radius: Int): Int = spans(radius, ring = false, dot = true).maxOf { it.dy }

    private fun draw(graphics: GuiGraphicsExtractor, centerX: Int, centerY: Int, spans: List<Span>, color: Int) {
        spans.forEach {
            graphics.fill(centerX + it.dx1, centerY + it.dy, centerX + it.dx2, centerY + it.dy + 1, color)
        }
    }

    private fun spans(r: Int, ring: Boolean, dot: Boolean) = spanCache.getOrPut(r * 4 + (if (ring) 2 else 0) + (if (dot) 1 else 0)) {
        val outer = r + 0.5
        val inner = r - 0.35
        val dotRadius = r - GAP - 0.5
        buildList {
            for (dy in -r..r) {
                var start: Int? = null
                for (dx in -r..r + 1) {
                    val dist = sqrt((dx * dx + dy * dy).toDouble())
                    val on = dx <= r && ((ring && dist <= outer && dist > inner) || (dot && dist <= dotRadius))
                    if (on && start == null) start = dx
                    if (!on && start != null) {
                        add(Span(dy, start, dx))
                        start = null
                    }
                }
            }
        }
    }
}
