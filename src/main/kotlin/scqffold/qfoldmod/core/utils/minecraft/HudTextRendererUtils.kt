package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.QFoldMod.mc

object HudTextRendererUtils {

    val textRenderer get() = mc.font

    fun drawText(graphics: GuiGraphicsExtractor, text: String, x: Int, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        graphics.text(textRenderer, text, x, y, color, false)
    }

    fun drawText(graphics: GuiGraphicsExtractor, text: Component, x: Int, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        graphics.text(textRenderer, text, x, y, color, false)
    }

    fun drawTextCenteredX(graphics: GuiGraphicsExtractor, text: String, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        val x = (mc.window.guiScaledWidth - textRenderer.width(text)) / 2
        graphics.text(textRenderer, text, x, y, color, false)
    }

    fun drawTextRightAligned(graphics: GuiGraphicsExtractor, text: String, x: Int, y: Int, color: Int = 0xFFFFFFFF.toInt()) {
        val alignedX = x - textRenderer.width(text)
        graphics.text(textRenderer, text, alignedX, y, color, false)
    }

    fun screenWidth() = mc.window.guiScaledWidth
    fun screenHeight() = mc.window.guiScaledHeight
}