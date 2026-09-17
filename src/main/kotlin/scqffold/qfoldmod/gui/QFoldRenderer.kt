package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import scqffold.qfoldmod.core.utils.HudTextRendererUtils

object QFoldRenderer {

    private const val CHEVRON_MARGIN = 16
    const val EDIT_HUD_HEIGHT = 22

    private val COLOR_BG_DARK = 0xFF0D0D0D.toInt()
    private val COLOR_BG_MID = 0xFF1A1A1A.toInt()
    private val COLOR_BG_LIGHT = 0xFF262626.toInt()
    private val COLOR_BG_SUB = 0xFF1E1E1E.toInt()
    private val COLOR_BG_SELECTED = 0xFF2E2E2E.toInt()
    private val COLOR_BG_DISABLED = 0xFF141414.toInt()
    private val COLOR_BG_DISABLED_SUB = 0xFF111111.toInt()
    private val COLOR_BG_DISABLED_SELECTED = 0xFF1C1C1C.toInt()
    private val COLOR_BG_BANNER = 0xFF3A1A1A.toInt()
    private val COLOR_DIVIDER = 0xFF777777.toInt()
    private val COLOR_TEXT = 0xFFFFFFFF.toInt()
    private val COLOR_TEXT_SELECTED = 0xFF6AB0FF.toInt()
    private val COLOR_TEXT_MASTER = 0xFFFF5555.toInt()
    private val COLOR_TEXT_DISABLED = 0xFF666666.toInt()
    private val COLOR_TEXT_DISABLED_SELECTED = 0xFF888888.toInt()
    private val COLOR_TEXT_BANNER = 0xFFFF5555.toInt()
    private val COLOR_LINE = 0xFF4A9EFF.toInt()
    private val COLOR_LINE_DISABLED = 0xFF444444.toInt()
    private val COLOR_TOGGLE_DISABLED = 0xFF444444.toInt()

    private val legacyColorCodeRegex = Regex("§[0-9a-fk-or]")
    private fun stripFormatting(text: String): String = text.replace(legacyColorCodeRegex, "")

    fun drawMainContainer(graphics: GuiGraphicsExtractor, layout: QFoldLayout, modVersion: String) {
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

    fun drawModInfo(graphics: GuiGraphicsExtractor, layout: QFoldLayout, modVersion: String) {
        val text = "Version $modVersion"
        val x = layout.splitX + (layout.width - layout.splitX - HudTextRendererUtils.textRenderer.width(text)) / 2
        val y = (layout.splitY - HudTextRendererUtils.textRenderer.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, text, x, y, COLOR_TEXT)
    }

    fun drawEditHudButton(graphics: GuiGraphicsExtractor, layout: QFoldLayout, hovered: Boolean) {
        val y = layout.height - EDIT_HUD_HEIGHT - 3
        val bg = if (hovered) 0xFF222222.toInt() else 0xFF161616.toInt()
        val textColor = if (hovered) COLOR_TEXT_SELECTED else COLOR_TEXT
        val text = "Edit HUD"

        graphics.fill(0, y, layout.splitX, layout.height, bg)
        graphics.fill(0, y, layout.splitX, y + 1, COLOR_DIVIDER)

        val textX = (layout.splitX - HudTextRendererUtils.textRenderer.width(text)) / 2
        val textY = y + (EDIT_HUD_HEIGHT - HudTextRendererUtils.textRenderer.lineHeight) / 2 + 2
        HudTextRendererUtils.drawText(graphics, text, textX, textY, textColor)
    }

    fun drawCategories(graphics: GuiGraphicsExtractor, layout: QFoldLayout, categories: List<Category>, selected: Category) {
        var y = layout.splitY
        categories.forEach { category ->
            val isSelected = category == selected
            val isMaster = category.name == "Master"
            val isEnabled = FeatureRegistry.isCategoryEnabled(category)

            val bg = when {
                isMaster && isSelected -> COLOR_BG_SELECTED
                isMaster -> COLOR_BG_MID
                !isEnabled && isSelected -> COLOR_BG_DISABLED_SELECTED
                !isEnabled -> COLOR_BG_DISABLED
                isSelected -> COLOR_BG_SELECTED
                else -> COLOR_BG_MID
            }

            val textColor = when {
                isMaster && isSelected -> COLOR_TEXT_MASTER
                isMaster -> COLOR_TEXT
                !isEnabled && isSelected -> COLOR_TEXT_DISABLED_SELECTED
                !isEnabled -> COLOR_TEXT_DISABLED
                isSelected -> COLOR_TEXT_SELECTED
                else -> COLOR_TEXT
            }

            graphics.fill(0, y, layout.splitX, y + CATEGORY_HEIGHT, bg)

            val textX = (layout.splitX - HudTextRendererUtils.textRenderer.width(category.name)) / 2
            val textY = y + (CATEGORY_HEIGHT - HudTextRendererUtils.textRenderer.lineHeight) / 2
            HudTextRendererUtils.drawText(graphics, category.name, textX, textY, textColor)

            y += CATEGORY_HEIGHT
        }
        graphics.fill(0, layout.splitY, layout.splitX, layout.splitY + 1, COLOR_DIVIDER)
    }

    private fun drawChevron(graphics: GuiGraphicsExtractor, x: Int, centerY: Int, expanded: Boolean, color: Int) {
        if (expanded) {
            graphics.fill(x,     centerY - 2, x + 7, centerY - 1, color)
            graphics.fill(x + 1, centerY - 1, x + 6, centerY,     color)
            graphics.fill(x + 2, centerY,     x + 5, centerY + 1, color)
            graphics.fill(x + 3, centerY + 1, x + 4, centerY + 2, color)
        } else {
            graphics.fill(x + 2, centerY - 4, x + 3, centerY + 3, color)
            graphics.fill(x + 3, centerY - 3, x + 4, centerY + 2, color)
            graphics.fill(x + 4, centerY - 2, x + 5, centerY + 1, color)
            graphics.fill(x + 5, centerY - 1, x + 6, centerY,     color)
        }
    }

    private fun drawToggleRow(
        graphics: GuiGraphicsExtractor,
        x: Int, textY: Int, toggleY: Int, radius: Int,
        label: String, enabled: Boolean,
        textColor: Int, toggleColor: Int
    ) {
        ToggleRenderer.drawToggle(graphics, x, toggleY, radius, enabled, toggleColor)
        HudTextRendererUtils.drawText(graphics, label, x + radius + 6, textY, textColor)
    }

    fun drawWarningBanner(graphics: GuiGraphicsExtractor, layout: QFoldLayout, text: String) {
        val bannerY = layout.splitY + 1
        graphics.fill(layout.splitX + 1, bannerY, layout.width, bannerY + WARNING_BANNER_HEIGHT, COLOR_BG_BANNER)
        graphics.fill(layout.splitX + 1, bannerY + WARNING_BANNER_HEIGHT, layout.width, bannerY + WARNING_BANNER_HEIGHT + 1, COLOR_DIVIDER)
        val textX = layout.splitX + 1 + (layout.width - layout.splitX - HudTextRendererUtils.textRenderer.width(text)) / 2
        val textY = bannerY + (WARNING_BANNER_HEIGHT - HudTextRendererUtils.textRenderer.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, text, textX, textY, COLOR_TEXT_BANNER)
    }

    internal fun measureVisibleHeight(features: List<Feature>, animProgress: Map<Feature, Float>, indentLevel: Int): Int {
        val padding = if (indentLevel > 0) FEATURE_PADDING_SUB else FEATURE_PADDING
        var total = 0
        features.forEach { feature ->
            var featureHeight = feature.contentHeight
            if (feature.dropdown.isNotEmpty()) {
                val progress = animProgress.getOrDefault(feature, if (feature.expanded) 1f else 0f)
                if (progress > 0f) {
                    featureHeight += (progress * measureDropHeight(feature.dropdown, indentLevel + 1, animProgress)).toInt()
                }
            }
            total += featureHeight + padding
        }
        return total
    }

    fun drawFeatures(
        graphics: GuiGraphicsExtractor,
        layout: QFoldLayout,
        features: List<Feature>,
        hitboxes: MutableList<FeatureHitbox>,
        animProgress: Map<Feature, Float> = emptyMap(),
        isDisabled: Boolean = false,
        startYOffset: Int = 0,
        scrollOffset: Int = 0
    ): Int {
        val viewTop = layout.splitY + 1 + startYOffset
        val viewBottom = layout.height

        graphics.enableScissor(layout.splitX + 1, viewTop, layout.width, viewBottom)
        val (endY, _) = drawFeaturesInternal(
            graphics, layout, features, hitboxes,
            viewTop - scrollOffset, 0, -1, animProgress, isDisabled
        )
        graphics.disableScissor()

        if (isDisabled && endY < viewBottom) {
            graphics.fill(layout.splitX + 1, maxOf(endY, viewTop), layout.width, viewBottom, COLOR_BG_DISABLED)
        }

        return measureVisibleHeight(features, animProgress, 0)
    }

    private fun measureDropHeight(features: List<Feature>, indentLevel: Int, animProgress: Map<Feature, Float>): Int {
        val padding = if (indentLevel > 0) FEATURE_PADDING_SUB else FEATURE_PADDING
        var h = 0
        features.forEach { feature ->
            h += feature.contentHeight + padding
            if (feature.dropdown.isNotEmpty()) {
                val progress = animProgress.getOrDefault(feature, if (feature.expanded) 1f else 0f)
                if (progress > 0f) {
                    h += (progress * measureDropHeight(feature.dropdown, indentLevel + 1, animProgress)).toInt()
                }
            }
        }
        return h
    }

    private fun drawFeaturesInternal(
        graphics: GuiGraphicsExtractor,
        layout: QFoldLayout,
        features: List<Feature>,
        hitboxes: MutableList<FeatureHitbox>,
        startY: Int,
        indentLevel: Int,
        parentToggleX: Int,
        animProgress: Map<Feature, Float>,
        isDisabled: Boolean
    ): Pair<Int, Int> {
        val isSub = indentLevel > 0
        val radius = if (isSub) TOGGLE_RADIUS_SUB else TOGGLE_RADIUS
        val padding = if (isSub) FEATURE_PADDING_SUB else FEATURE_PADDING
        var y = startY
        var lastToggleY = -1

        val textColor = if (isDisabled) COLOR_TEXT_DISABLED else COLOR_TEXT
        val lineColor = if (isDisabled) COLOR_LINE_DISABLED else COLOR_LINE

        features.forEach { feature ->
            val rowHeight = feature.contentHeight
            val bgX1 = layout.splitX + 1
            val rowX2 = layout.width
            val rowY1 = y
            val rowY2 = y + rowHeight

            val progress = animProgress.getOrDefault(feature, if (feature.expanded) 1f else 0f)
            var visibleDropH = 0
            if (feature.dropdown.isNotEmpty() && progress > 0f) {
                val fullDropH = measureDropHeight(feature.dropdown, indentLevel + 1, animProgress)
                visibleDropH = (progress * fullDropH).toInt()
            }

            val bg = when {
                isDisabled && isSub -> COLOR_BG_DISABLED_SUB
                isDisabled -> COLOR_BG_DISABLED
                isSub -> COLOR_BG_SUB
                else -> COLOR_BG_LIGHT
            }
            graphics.fill(bgX1, rowY1, rowX2, rowY2, bg)

            val textY = rowY1 + (rowHeight - HudTextRendererUtils.textRenderer.lineHeight) / 2 + 1
            val toggleY = textY + HudTextRendererUtils.textRenderer.lineHeight / 2 - 1
            lastToggleY = toggleY

            val toggleX = if (isSub && parentToggleX >= 0) parentToggleX + 5 + radius
            else bgX1 + TOGGLE_MARGIN

            if (isSub && parentToggleX >= 0) {
                graphics.fill(parentToggleX, toggleY, toggleX - radius, toggleY + 1, lineColor)
            }

            val toggleColor = if (isDisabled) COLOR_TOGGLE_DISABLED else COLOR_LINE

            when (feature) {
                is MainFeature -> drawToggleRow(graphics, toggleX, textY, toggleY, radius, feature.name, feature.value, textColor, toggleColor)
                is BoolSubfeature -> drawToggleRow(graphics, toggleX, textY, toggleY, radius, feature.name, feature.value, textColor, toggleColor)
                is TrackerHeaderFeature -> HudTextRendererUtils.drawText(graphics, feature.name, toggleX, textY, textColor)
                is TrackerLineFeature -> {
                    val displayText = if (feature.isHidden()) "§7§m${stripFormatting(feature.name)}" else feature.name
                    HudTextRendererUtils.drawText(graphics, displayText, toggleX, textY, textColor)
                }
            }

            if (feature.dropdown.isNotEmpty()) {
                drawChevron(
                    graphics, rowX2 - CHEVRON_MARGIN, rowY1 + rowHeight / 2,
                    feature.expanded, if (isDisabled) COLOR_TEXT_DISABLED else COLOR_TEXT
                )
            }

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
                    clipTop, indentLevel + 1, toggleX, animProgress, isDisabled
                )
                graphics.disableScissor()

                if (childLastToggleY >= 0) {
                    val stemEnd = minOf(childLastToggleY, clipBottom)
                    graphics.fill(toggleX, toggleY + radius, toggleX + 1, stemEnd, lineColor)
                }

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