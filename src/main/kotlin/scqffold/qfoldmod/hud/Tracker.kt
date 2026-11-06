package scqffold.qfoldmod.hud

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils

class Tracker(
    val header: String,
    val trackerLines: Array<TrackerLine>,
    private val getHiddenLines: () -> List<String> = { emptyList() },
    var x: Int = 5,
    var y: Int = 5,
    var scale: Float = 1.0f,
    val baseWidth: Int,
) {
    val visible: BooleanArray
        get() {
            val hiddenIds = getHiddenLines().toSet()
            return BooleanArray(trackerLines.size) { i -> trackerLines[i].id !in hiddenIds }
        }

    val width: Int get() = (baseWidth * scale).toInt()
    val lineHeight get() = HudTextRendererUtils.textRenderer.lineHeight + 2
    val baseHeight get() = (visible.count { it } + 1) * lineHeight - 3
    val height: Int get() = (baseHeight * scale).toInt()

    fun draw(graphics: GuiGraphicsExtractor) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(x.toFloat(), y.toFloat())
        pose.scale(scale, scale)

        val lineHeight = HudTextRendererUtils.textRenderer.lineHeight + 2
        var currentY = 0
        val visibleNow = visible

        HudTextRendererUtils.drawText(graphics, Component.literal(header), 0, currentY)
        currentY += lineHeight

        trackerLines.forEachIndexed { index, line ->
            if (visibleNow[index]) {
                HudTextRendererUtils.drawText(graphics, Component.literal(line.format()), 0, currentY)
                currentY += lineHeight
            }
        }

        pose.popMatrix()
    }
}