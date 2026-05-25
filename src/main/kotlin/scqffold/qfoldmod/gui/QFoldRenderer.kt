package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphics
import scqffold.qfoldmod.core.utils.HudTextRendererUtils

object QFoldRenderer {

    const val CATEGORY_HEIGHT = 24
    const val FEATURE_PADDING = 6

    private val COLOR_BG_DARK = 0xFF0D0D0D.toInt()
    private val COLOR_BG_MID = 0xFF1A1A1A.toInt()
    private val COLOR_BG_LIGHT = 0xFF262626.toInt()
    private val COLOR_BG_SELECTED = 0xFF2E2E2E.toInt()
    private val COLOR_DIVIDER = 0xFF555555.toInt()
    private val COLOR_TEXT = 0xFFFFFFFF.toInt()
    private val COLOR_TEXT_SELECTED = 0xFF6AB0FF.toInt()

    fun drawMainContainer(
        graphics: GuiGraphics,
        layout: QFoldLayout,
        modVersion: String
    ) {
        // Panels
        graphics.fill(0, 0, layout.splitX, layout.splitY, COLOR_BG_DARK)
        graphics.fill(0, layout.splitY, layout.splitX, layout.height, COLOR_BG_MID)
        graphics.fill(layout.splitX, 0, layout.width, layout.splitY, COLOR_BG_DARK)
        graphics.fill(layout.splitX, layout.splitY, layout.width, layout.height, COLOR_BG_LIGHT)

        // Text
        val title = "QFold"
        val titleX = (layout.splitX - HudTextRendererUtils.textRenderer.width(title)) / 2
        val titleY = (layout.splitY - HudTextRendererUtils.textRenderer.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, title, titleX, titleY, COLOR_TEXT)
        drawModInfo(graphics, layout, modVersion)

        // Dividers
        graphics.fill(0, layout.splitY, layout.width, layout.splitY + 1, COLOR_DIVIDER)
        graphics.fill(layout.splitX, 0, layout.splitX + 1, layout.height, COLOR_DIVIDER)
    }

    fun drawModInfo(
        graphics: GuiGraphics,
        layout: QFoldLayout,
        modVersion: String
    ) {
        val text = "Version $modVersion"
        val x = layout.splitX + (layout.width - layout.splitX - HudTextRendererUtils.textRenderer.width(text)) / 2
        val y = (layout.splitY - HudTextRendererUtils.textRenderer.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, text, x, y, COLOR_TEXT)
    }

    fun drawCategories(
        graphics: GuiGraphics,
        layout: QFoldLayout,
        categories: List<Category>,
        selected: Category
    ) {
        var y = layout.splitY
        categories.forEach { category ->
            val isSelected = category == selected
            val bg = if (isSelected) COLOR_BG_SELECTED else COLOR_BG_MID
            val textColor = if (isSelected) COLOR_TEXT_SELECTED else COLOR_TEXT
            graphics.fill(0, y, layout.splitX, y + CATEGORY_HEIGHT, bg)

            val textX = (layout.splitX - HudTextRendererUtils.textRenderer.width(category.name)) / 2
            val textY = y + (CATEGORY_HEIGHT - HudTextRendererUtils.textRenderer.lineHeight) / 2
            HudTextRendererUtils.drawText(graphics, category.name, textX, textY, textColor)

            y += CATEGORY_HEIGHT
        }
        graphics.fill(0, layout.splitY, layout.splitX, layout.splitY + 1, COLOR_DIVIDER)
    }

    fun drawFeatures(
        graphics: GuiGraphics,
        layout: QFoldLayout,
        features: List<Feature>,
        indentLevel: Int = 0
    ): Int {
        val indent = indentLevel * 12
        var y = layout.splitY + 1

        features.forEach { feature ->
            val bg = if (indentLevel > 0) 0xFF1E1E1E.toInt() else COLOR_BG_LIGHT
            graphics.fill(layout.splitX + indent + 1, y, layout.width, y + feature.contentHeight, bg)

            val textY = y + (feature.contentHeight - HudTextRendererUtils.textRenderer.lineHeight) / 2
            HudTextRendererUtils.drawText(graphics, feature.name, layout.splitX + indent + 7, textY, COLOR_TEXT)
            HudTextRendererUtils.drawTextRightAligned(graphics, feature.description, layout.width - 6, textY, 0xFFAAAAAA.toInt())

            graphics.fill(layout.splitX + indent + 1, y + feature.contentHeight, layout.width, y + feature.contentHeight + 1, 0x22FFFFFF)

            y += feature.contentHeight + FEATURE_PADDING

            if (feature.expanded && feature.dropdown.isNotEmpty()) {
                y = drawFeatures(graphics, layout, feature.dropdown, indentLevel + 1)
            }
        }
        return y
    }
}