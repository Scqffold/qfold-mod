package scqffold.qfoldmod.hud

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.HudTextRendererUtils

class Tracker(
    val header: String,
    val trackerLines: Array<TrackerLine>,
    val visible: BooleanArray = BooleanArray(trackerLines.size) { true },
    var x: Int = 5,
    var y: Int = 5,
    var scale: Float = 1.0f
) {
    fun draw(graphics: GuiGraphics) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.translate(x.toFloat(), y.toFloat())
        pose.scale(scale, scale)

        val lineHeight = HudTextRendererUtils.textRenderer.lineHeight + 2
        var currentY = 0

        HudTextRendererUtils.drawText(graphics, Component.literal(header), 0, currentY)
        currentY += lineHeight

        trackerLines.forEachIndexed { index, line ->
            if (visible[index]) {
                HudTextRendererUtils.drawText(graphics, Component.literal(line.format()), 0, currentY)
                currentY += lineHeight
            }
        }

        pose.popMatrix()
    }
}