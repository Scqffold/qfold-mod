package scqffold.qfoldmod.core.utils

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.QFoldMod.mc

object HudTextRendererUtils {

    val textRenderer get() = mc.font

    fun drawText(graphics: GuiGraphics, text: String, x: Int, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        graphics.drawString(textRenderer, text, x, y, color, false)
    }

    fun drawText(graphics: GuiGraphics, text: Component, x: Int, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        graphics.drawString(textRenderer, text, x, y, color, false)
    }

    fun drawTextCenteredX(graphics: GuiGraphics, text: String, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        val x = (mc.window.guiScaledWidth - textRenderer.width(text)) / 2
        graphics.drawString(textRenderer, text, x, y, color, false)
    }

    fun drawTextRightAligned(graphics: GuiGraphics, text: String, x: Int, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        val alignedX = x - textRenderer.width(text)
        graphics.drawString(textRenderer, text, alignedX, y, color, false)
    }

    fun screenWidth() = mc.window.guiScaledWidth
    fun screenHeight() = mc.window.guiScaledHeight
}