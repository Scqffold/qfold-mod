package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils

object TooltipRenderer {

    private const val COLOR_BG = 0xEE1A1A1A.toInt()
    private const val COLOR_BORDER = 0xFFAAAAAA.toInt()
    private const val COLOR_TEXT = 0xFFEEEEEE.toInt()
    private const val PADDING = 5

    fun draw(graphics: GuiGraphicsExtractor, text: String, mouseX: Int, mouseY: Int, screenWidth: Int, screenHeight: Int) {
        val font = HudTextRendererUtils.textRenderer
        val textWidth = font.width(text)
        val boxWidth = textWidth + PADDING * 2
        val boxHeight = font.lineHeight + PADDING * 2

        var x = mouseX + 12
        var y = mouseY + 12

        // Keep tooltip on screen
        if (x + boxWidth > screenWidth) x = screenWidth - boxWidth - 4
        if (y + boxHeight > screenHeight) y = screenHeight - boxHeight - 4

        // Border (drawn slightly larger, background painted on top leaving a 1px ring)
        graphics.fill(x - 1, y - 1, x + boxWidth + 1, y + boxHeight + 1, COLOR_BORDER)
        graphics.fill(x, y, x + boxWidth, y + boxHeight, COLOR_BG)

        HudTextRendererUtils.drawText(graphics, text, x + PADDING, y + PADDING, COLOR_TEXT)
    }
}