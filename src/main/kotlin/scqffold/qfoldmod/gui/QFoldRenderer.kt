package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphics
import scqffold.qfoldmod.core.utils.HudTextRendererUtils

object QFoldRenderer {

    const val CATEGORY_HEIGHT = 24
    const val FEATURE_PADDING = 2
    const val TOGGLE_RADIUS = 5
    const val TOGGLE_RADIUS_SUB = 4
    const val TOGGLE_MARGIN = 10

    private val COLOR_BG_DARK = 0xFF0D0D0D.toInt()
    private val COLOR_BG_MID = 0xFF1A1A1A.toInt()
    private val COLOR_BG_LIGHT = 0xFF262626.toInt()
    private val COLOR_BG_SUB = 0xFF1E1E1E.toInt()
    private val COLOR_BG_SELECTED = 0xFF2E2E2E.toInt()
    private val COLOR_DIVIDER = 0xFF777777.toInt()
    private val COLOR_TEXT = 0xFFFFFFFF.toInt()
    private val COLOR_TEXT_SELECTED = 0xFF6AB0FF.toInt()
    private val COLOR_LINE = 0xFF4A9EFF.toInt()

    fun drawMainContainer(graphics: GuiGraphics, layout: QFoldLayout, modVersion: String) {
        graphics.fill(0, 0, layout.splitX, layout.splitY, COLOR_BG_DARK)
        graphics.fill(0, layout.splitY, layout.splitX, layout.height, COLOR_BG_MID)
        graphics.fill(layout.splitX, 0, layout.width, layout.splitY, COLOR_BG_DARK)
        graphics.fill(layout.splitX, layout.splitY, layout.width, layout.height, COLOR_BG_LIGHT)

        val title = "QFold"
        val titleX = (layout.splitX - HudTextRendererUtils.textRenderer.width(title)) / 2
        val titleY = (layout.splitY - HudTextRendererUtils.textRenderer.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, title, titleX, titleY, COLOR_TEXT)
        drawModInfo(graphics, layout, modVersion)

        graphics.fill(0, layout.splitY, layout.width, layout.splitY + 1, COLOR_DIVIDER)
        graphics.fill(layout.splitX, 0, layout.splitX + 1, layout.height, COLOR_DIVIDER)
    }

    fun drawModInfo(graphics: GuiGraphics, layout: QFoldLayout, modVersion: String) {
        val text = "Version $modVersion"
        val x = layout.splitX + (layout.width - layout.splitX - HudTextRendererUtils.textRenderer.width(text)) / 2
        val y = (layout.splitY - HudTextRendererUtils.textRenderer.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, text, x, y, COLOR_TEXT)
    }

    fun drawCategories(graphics: GuiGraphics, layout: QFoldLayout, categories: List<Category>, selected: Category) {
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

    private fun drawChevron(graphics: GuiGraphics, x: Int, centerY: Int, expanded: Boolean) {
        if (expanded) {
            // Down chevron
            graphics.fill(x,     centerY - 2, x + 7, centerY - 1, COLOR_TEXT)
            graphics.fill(x + 1, centerY - 1, x + 6, centerY,     COLOR_TEXT)
            graphics.fill(x + 2, centerY,     x + 5, centerY + 1, COLOR_TEXT)
            graphics.fill(x + 3, centerY + 1, x + 4, centerY + 2, COLOR_TEXT)
        } else {
            // Right chevron
            graphics.fill(x + 1, centerY - 3, x + 2, centerY + 4, COLOR_TEXT)
            graphics.fill(x + 2, centerY - 2, x + 3, centerY + 3, COLOR_TEXT)
            graphics.fill(x + 3, centerY - 1, x + 4, centerY + 2, COLOR_TEXT)
            graphics.fill(x + 4, centerY,     x + 5, centerY + 1, COLOR_TEXT)
        }
    }

    fun drawFeatures(
        graphics: GuiGraphics,
        layout: QFoldLayout,
        features: List<Feature>,
        hitboxes: MutableList<FeatureHitbox>,
        animProgress: Map<Feature, Float> = emptyMap()
    ) {
        drawFeaturesInternal(graphics, layout, features, hitboxes, layout.splitY + 1, 0, -1, animProgress)
    }

    private fun measureDropHeight(
        features: List<Feature>,
        indentLevel: Int
    ): Int {
        val rowHeight = if (indentLevel > 0) 18 else 24
        val padding = if (indentLevel > 0) 0 else FEATURE_PADDING
        var h = 0
        features.forEach { feature ->
            h += rowHeight + padding
            if (feature.dropdown.isNotEmpty()) {
                h += measureDropHeight(feature.dropdown, indentLevel + 1)
            }
        }
        return h
    }

    private fun drawFeaturesInternal(
        graphics: GuiGraphics,
        layout: QFoldLayout,
        features: List<Feature>,
        hitboxes: MutableList<FeatureHitbox>,
        startY: Int,
        indentLevel: Int,
        parentToggleX: Int,
        animProgress: Map<Feature, Float>
    ): Pair<Int, Int> {
        val isSub = indentLevel > 0
        val radius = if (isSub) TOGGLE_RADIUS_SUB else TOGGLE_RADIUS
        val rowHeight = if (isSub) 18 else 24
        val padding = if (isSub) 0 else FEATURE_PADDING
        var y = startY
        var lastToggleY = -1

        features.forEach { feature ->
            val bgX1 = layout.splitX + 1
            val rowX2 = layout.width
            val rowY1 = y
            val rowY2 = y + rowHeight

            // Compute progress and visibleDropH first so separator can react to it
            val progress = animProgress.getOrDefault(feature, if (feature.expanded) 1f else 0f)
            var visibleDropH = 0
            var fullDropH: Int
            if (feature.dropdown.isNotEmpty() && progress > 0f) {
                fullDropH = measureDropHeight(feature.dropdown, indentLevel + 1)
                visibleDropH = (progress * fullDropH).toInt()
            }

            val bg = if (isSub) COLOR_BG_SUB else COLOR_BG_LIGHT
            graphics.fill(bgX1, rowY1, rowX2, rowY2, bg)

            val textY = rowY1 + (rowHeight - HudTextRendererUtils.textRenderer.lineHeight) / 2 + 1
            val toggleY = textY + HudTextRendererUtils.textRenderer.lineHeight / 2 - 1
            lastToggleY = toggleY

            val toggleX = if (isSub && parentToggleX >= 0) parentToggleX + 5 + radius
            else bgX1 + TOGGLE_MARGIN

            if (isSub && parentToggleX >= 0) {
                graphics.fill(parentToggleX, toggleY, toggleX - radius, toggleY + 1, COLOR_LINE)
            }

            ToggleRenderer.drawToggle(graphics, toggleX, toggleY, radius, feature.enabled)

            val textX = toggleX + radius + 6
            HudTextRendererUtils.drawText(graphics, feature.name, textX, textY, COLOR_TEXT)

            if (feature.dropdown.isNotEmpty()) {
                drawChevron(graphics, rowX2 - 16, rowY1 + rowHeight / 2, feature.expanded)
            }

            // Bottom separator: fixed when collapsed, replaced by trailing separator when expanding
            if (!isSub && visibleDropH == 0) {
                graphics.fill(bgX1, rowY2, rowX2, rowY2 + 1, COLOR_DIVIDER)
            }

            if (visibleDropH > 0) {
                val clipTop = rowY2
                val clipBottom = clipTop + visibleDropH
                graphics.enableScissor(bgX1, clipTop, rowX2, clipBottom)
                val (_, childLastToggleY) = drawFeaturesInternal(
                    graphics, layout, feature.dropdown,
                    if (progress >= 1f) hitboxes else mutableListOf(),
                    clipTop, indentLevel + 1, toggleX, animProgress
                )
                graphics.disableScissor()

                if (childLastToggleY >= 0) {
                    val stemEnd = minOf(childLastToggleY, clipBottom)
                    graphics.fill(toggleX, toggleY + radius, toggleX + 1, stemEnd, COLOR_LINE)
                }

                // Trailing separator at bottom of visible drop area — acts as top border for next feature
                if (!isSub) {
                    graphics.fill(bgX1, clipBottom, rowX2, clipBottom + 1, COLOR_DIVIDER)
                }
            }

            hitboxes.add(
                FeatureHitbox(
                    feature = feature,
                    rowX1 = bgX1, rowY1 = rowY1, rowX2 = rowX2, rowY2 = rowY2,
                    toggleX = toggleX, toggleY = toggleY, toggleRadius = radius,
                    indentLevel = indentLevel
                )
            )

            y = rowY2 + visibleDropH + padding
        }
        return Pair(y, lastToggleY)
    }
}