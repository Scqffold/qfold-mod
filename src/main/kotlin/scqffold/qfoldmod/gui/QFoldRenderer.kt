package scqffold.qfoldmod.gui

import net.minecraft.client.gui.GuiGraphicsExtractor
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.gui.textedit.TextFocusState

object QFoldRenderer {

    private const val CHEVRON_MARGIN = 16
    const val EDIT_HUD_HEIGHT = 22

    private const val COLOR_BG_DARK = 0xFF0D0D0D.toInt()
    private const val COLOR_BG_MID = 0xFF1A1A1A.toInt()
    private const val COLOR_BG_LIGHT = 0xFF262626.toInt()
    private const val COLOR_BG_SUB = 0xFF1E1E1E.toInt()
    private const val COLOR_BG_SELECTED = 0xFF2E2E2E.toInt()
    private const val COLOR_BG_DISABLED = 0xFF141414.toInt()
    private const val COLOR_BG_DISABLED_SUB = 0xFF111111.toInt()
    private const val COLOR_BG_DISABLED_SELECTED = 0xFF1C1C1C.toInt()
    private const val COLOR_BG_BANNER = 0xFF3A1A1A.toInt()
    private const val COLOR_DIVIDER = 0xFF777777.toInt()
    private const val COLOR_TEXT = 0xFFFFFFFF.toInt()
    private const val COLOR_TEXT_SELECTED = 0xFF6AB0FF.toInt()
    private const val COLOR_TEXT_MASTER = 0xFFFF5555.toInt()
    private const val COLOR_TEXT_DISABLED = 0xFF666666.toInt()
    private const val COLOR_TEXT_DISABLED_SELECTED = 0xFF888888.toInt()
    private const val COLOR_TEXT_BANNER = 0xFFFF5555.toInt()
    private const val COLOR_LINE = 0xFF4A9EFF.toInt()
    private const val COLOR_LINE_DISABLED = 0xFF444444.toInt()
    private const val COLOR_TOGGLE_DISABLED = 0xFF444444.toInt()
    private const val COLOR_TEXTBOX_BG = 0xFF080808.toInt()
    private const val COLOR_TEXTBOX_BG_SELECTED = 0xFF242424.toInt()
    private const val COLOR_TEXTBOX_BORDER = 0xFF333333.toInt()
    private const val COLOR_TEXTBOX_SELECTION = 0xFF073BA6.toInt()
    private const val COLOR_DROPDOWN_BORDER = 0xFF141414.toInt()
    private const val COLOR_DROPDOWN_BG = COLOR_BG_SUB
    private const val COLOR_DROPDOWN_OPTION_BG = 0xFF191919.toInt()
    private const val COLOR_DROPDOWN_OPTION_BG_SELECTED = 0xFF101010.toInt()
    private const val COLOR_DROPDOWN_OPTION_BG_HOVER = COLOR_DROPDOWN_BG

    private data class TextBoxBounds(
        val boxX1: Int,
        val boxX2: Int,
        val contentX1: Int,
        val resetIconX1: Int?,
        val resetIconX2: Int?
    )

    data class DropdownOptionHitbox(
        val option: String,
        val x1: Int,
        val y1: Int,
        val x2: Int,
        val y2: Int
    )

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

    private fun drawTextBox(
        graphics: GuiGraphicsExtractor,
        rowX2: Int, rowY1: Int, rowHeight: Int,
        value: String, cursorIndex: Int, selection: IntRange?, scrollPx: Int, isFocused: Boolean,
        showResetIcon: Boolean
    ): TextBoxBounds {
        val boxX2 = rowX2 - CHEVRON_MARGIN - TEXTBOX_RIGHT_MARGIN
        val boxX1 = boxX2 - TEXTBOX_WIDTH
        val boxY1 = rowY1 + (rowHeight - TEXTBOX_HEIGHT) / 2
        val boxY2 = boxY1 + TEXTBOX_HEIGHT

        var resetIconX1: Int? = null
        var resetIconX2: Int? = null
        if (showResetIcon) {
            val iconX2 = boxX1 - RESET_ICON_GAP
            val iconX1 = iconX2 - RESET_ICON_SIZE
            val iconY1 = boxY1 + (TEXTBOX_HEIGHT - RESET_ICON_SIZE) / 2
            drawResetIcon(graphics, iconX1, iconY1)
            resetIconX1 = iconX1
            resetIconX2 = iconX2
        }

        graphics.fill(boxX1 - 1, boxY1 - 1, boxX2 + 1, boxY2 + 1, COLOR_TEXTBOX_BORDER)
        graphics.fill(boxX1, boxY1, boxX2, boxY2, if (isFocused) COLOR_TEXTBOX_BG_SELECTED else COLOR_TEXTBOX_BG)

        val contentX1 = boxX1 + TEXTBOX_TEXT_PADDING
        val contentX2 = boxX2 - TEXTBOX_TEXT_PADDING
        val textY = boxY1 + (TEXTBOX_HEIGHT - HudTextRendererUtils.textRenderer.lineHeight) / 2 + 2

        graphics.enableScissor(contentX1, boxY1, contentX2, boxY2)

        if (isFocused && selection != null) {
            val startPx = cursorPixelOffset(value, selection.first) + 1
            val endPx = cursorPixelOffset(value, selection.last + 1)
            val highlightX1 = contentX1 - scrollPx + startPx
            val highlightX2 = contentX1 - scrollPx + endPx
            graphics.fill(highlightX1, boxY1 + 1, highlightX2, boxY2 - 1, COLOR_TEXTBOX_SELECTION)
        }

        HudTextRendererUtils.drawText(graphics, value, contentX1 - scrollPx, textY, COLOR_TEXT)

        if (isFocused && selection == null && (System.currentTimeMillis() / 500) % 2 == 0L) {
            val cursorPx = cursorPixelOffset(value, cursorIndex)
            val cursorX = contentX1 - scrollPx + cursorPx
            graphics.fill(cursorX, boxY1 + 2, cursorX + 1, boxY2 - 2, COLOR_TEXT)
        }
        graphics.disableScissor()

        return TextBoxBounds(boxX1, boxX2, contentX1, resetIconX1, resetIconX2)
    }

    private fun dropdownBoxY1(rowY1: Int, rowHeight: Int) = rowY1 + (rowHeight - TEXTBOX_HEIGHT) / 2

    private fun drawDropdownBox(
        graphics: GuiGraphicsExtractor,
        rowX2: Int, rowY1: Int, rowHeight: Int,
        selectedValue: String, width: Int
    ): TextBoxBounds {
        val boxX2 = rowX2 - CHEVRON_MARGIN - TEXTBOX_RIGHT_MARGIN
        val boxX1 = boxX2 - width
        val boxY1 = dropdownBoxY1(rowY1, rowHeight)
        val boxY2 = boxY1 + TEXTBOX_HEIGHT

        graphics.fill(boxX1 - 1, boxY1 - 1, boxX2 + 1, boxY2 + 1, COLOR_DROPDOWN_BORDER)
        graphics.fill(boxX1, boxY1, boxX2, boxY2, COLOR_DROPDOWN_BG)

        val contentX1 = boxX1 + TEXTBOX_TEXT_PADDING
        val textY = boxY1 + (TEXTBOX_HEIGHT - HudTextRendererUtils.textRenderer.lineHeight) / 2 + 2
        graphics.enableScissor(contentX1, boxY1, boxX2 - TEXTBOX_TEXT_PADDING, boxY2)
        HudTextRendererUtils.drawText(graphics, selectedValue, contentX1, textY, COLOR_TEXT)
        graphics.disableScissor()

        return TextBoxBounds(boxX1, boxX2, contentX1, null, null)
    }

    fun drawDropdownOptions(
        graphics: GuiGraphicsExtractor,
        boxX1: Int, boxX2: Int, rowY1: Int, rowHeight: Int,
        options: List<String>, selected: String, progress: Float,
        mouseX: Int, mouseY: Int
    ): List<DropdownOptionHitbox> {
        if (progress <= 0f) return emptyList()

        val boxY1 = dropdownBoxY1(rowY1, rowHeight)
        val boxY2 = boxY1 + TEXTBOX_HEIGHT
        val visibleHeight = (options.size * DROPDOWN_OPTION_HEIGHT * progress).toInt()
        val listBottom = boxY2 + visibleHeight
        val lineHeight = HudTextRendererUtils.textRenderer.lineHeight
        val textX = boxX1 + TEXTBOX_TEXT_PADDING

        // one outline encasing the selected row and the list
        graphics.fill(boxX1 - 1, boxY1 - 1, boxX2 + 1, listBottom + 1, COLOR_DROPDOWN_BORDER)

        // top row: the currently selected value, identical to the closed box
        graphics.fill(boxX1, boxY1, boxX2, boxY2, COLOR_DROPDOWN_BG)
        HudTextRendererUtils.drawText(
            graphics, selected, textX, boxY1 + (TEXTBOX_HEIGHT - lineHeight) / 2 + 2, COLOR_TEXT
        )

        val hitboxes = mutableListOf<DropdownOptionHitbox>()
        graphics.enableScissor(boxX1, boxY2, boxX2, listBottom)

        var y = boxY2
        options.forEach { option ->
            if (y >= listBottom) return@forEach
            val optY2 = y + DROPDOWN_OPTION_HEIGHT
            val hitbox = DropdownOptionHitbox(option, boxX1, y, boxX2, minOf(optY2, listBottom) - 1)
            val hovered = mouseX in hitbox.x1..hitbox.x2 && mouseY in hitbox.y1..hitbox.y2

            val bg = when {
                hovered -> COLOR_DROPDOWN_OPTION_BG_HOVER
                option == selected -> COLOR_DROPDOWN_OPTION_BG_SELECTED
                else -> COLOR_DROPDOWN_OPTION_BG
            }
            graphics.fill(boxX1, y, boxX2, optY2, bg)
            HudTextRendererUtils.drawText(
                graphics, option, textX, y + (DROPDOWN_OPTION_HEIGHT - lineHeight) / 2 + 2, COLOR_TEXT
            )

            hitboxes.add(hitbox)
            y = optY2
        }

        graphics.disableScissor()
        return hitboxes
    }

    private val RESET_ICON_PIXELS = listOf(
        "000000000000",
        "000011110000",
        "000111111010",
        "001100011110",
        "001000001110",
        "000000011110",
        "011110000000",
        "011100000100",
        "011110001100",
        "010111111000",
        "000011110000",
        "000000000000"
    )

    private fun drawResetIcon(graphics: GuiGraphicsExtractor, x1: Int, y1: Int) {
        val color = 0xFFAAAAAA.toInt()
        RESET_ICON_PIXELS.forEachIndexed { row, line ->
            line.forEachIndexed { col, c ->
                if (c == '1') {
                    graphics.fill(x1 + col, y1 + row, x1 + col + 1, y1 + row + 1, color)
                }
            }
        }
    }

    private fun cursorPixelOffset(text: String, index: Int): Int {
        val clamped = index.coerceIn(0, text.length)
        val raw = HudTextRendererUtils.textRenderer.width(text.substring(0, clamped))
        return if (clamped == 0) 0 else (raw - 1).coerceAtLeast(0)
    }

    fun charIndexAtPixel(text: String, targetPx: Int): Int {
        if (targetPx <= 0) return 0
        var prevWidth = 0
        for (i in text.indices) {
            val width = HudTextRendererUtils.textRenderer.width(text.substring(0, i + 1))
            val midpoint = (prevWidth + width) / 2
            if (targetPx < midpoint) return i
            prevWidth = width
        }
        return text.length
    }

    fun recomputeTextScroll(text: String, cursorIndex: Int, currentScrollPx: Int): Int {
        val cursorPx = cursorPixelOffset(text, cursorIndex)
        val totalWidth = HudTextRendererUtils.textRenderer.width(text)
        var scroll = currentScrollPx
        if (cursorPx < scroll) scroll = cursorPx
        if (cursorPx - scroll > TEXTBOX_INNER_WIDTH - 1) scroll = cursorPx - (TEXTBOX_INNER_WIDTH - 1)
        val maxScroll = (totalWidth - TEXTBOX_INNER_WIDTH).coerceAtLeast(0)
        return scroll.coerceIn(0, maxScroll)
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
        scrollOffset: Int = 0,
        textFocus: TextFocusState = TextFocusState()
    ): Int {
        val viewTop = layout.splitY + 1 + startYOffset
        val viewBottom = layout.height

        graphics.enableScissor(layout.splitX + 1, viewTop, layout.width, viewBottom)
        val (endY, _) = drawFeaturesInternal(
            graphics, layout, features, hitboxes,
            viewTop - scrollOffset, 0, -1, animProgress, isDisabled, textFocus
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
        isDisabled: Boolean,
        textFocus: TextFocusState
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

            val labelX = toggleX + radius + 6
            val stemEndX = when (feature) {
                is MainFeature -> toggleX - radius
                is BoolSubfeature -> toggleX - radius
                is HeaderSubfeature -> toggleX + radius
                is TextSubfeature -> toggleX + radius
                is DropdownSubfeature -> toggleX + radius
                is TrackerHeaderFeature -> toggleX + radius
                is TrackerLineFeature -> toggleX + radius
                is Subfeature -> toggleX + radius
            }

            if (isSub && parentToggleX >= 0) {
                graphics.fill(parentToggleX, toggleY, stemEndX, toggleY + 1, lineColor)
            }

            val toggleColor = if (isDisabled) COLOR_TOGGLE_DISABLED else COLOR_LINE

            var textBoxBounds: TextBoxBounds? = null
            when (feature) {
                is MainFeature -> drawToggleRow(graphics, toggleX, textY, toggleY, radius, feature.name, feature.value, textColor, toggleColor)
                is BoolSubfeature -> drawToggleRow(graphics, toggleX, textY, toggleY, radius, feature.name, feature.value, textColor, toggleColor)
                is HeaderSubfeature -> HudTextRendererUtils.drawText(graphics, feature.name, labelX, textY, textColor)
                is TextSubfeature -> {
                    HudTextRendererUtils.drawText(graphics, feature.name, labelX, textY, textColor)
                    val isFocused = feature === textFocus.feature
                    val displayValue = if (isFocused) textFocus.buffer else TextFormatUtils.sectionToAmpersand(feature.value)
                    val cursor = if (isFocused) textFocus.cursorIndex else displayValue.length
                    val selection = if (isFocused) textFocus.selection else null
                    val scroll = if (isFocused) textFocus.scrollPx else 0
                    val showResetIcon = feature.value != feature.default
                    textBoxBounds = drawTextBox(graphics, rowX2, rowY1, rowHeight, displayValue, cursor, selection, scroll, isFocused, showResetIcon)
                }
                is DropdownSubfeature -> {
                    HudTextRendererUtils.drawText(graphics, feature.name, labelX, textY, textColor)
                    textBoxBounds = drawDropdownBox(graphics, rowX2, rowY1, rowHeight, feature.value, feature.width)
                }
                is TrackerHeaderFeature -> HudTextRendererUtils.drawText(graphics, feature.name, labelX, textY, textColor)
                is TrackerLineFeature -> {
                    val displayText = if (feature.isHidden()) "§7§m${TextFormatUtils.strip(feature.name)}" else feature.name
                    HudTextRendererUtils.drawText(graphics, displayText, labelX, textY, textColor)
                }
                is Subfeature -> HudTextRendererUtils.drawText(graphics, feature.name, labelX, textY, textColor)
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
                    clipTop, indentLevel + 1, toggleX, animProgress, isDisabled, textFocus
                )
                graphics.disableScissor()

                if (childLastToggleY >= 0) {
                    val stemEnd = minOf(childLastToggleY, clipBottom)
                    val hasToggleCircle = feature is MainFeature || feature is BoolSubfeature
                    val stemStartY = if (hasToggleCircle) toggleY + radius else toggleY
                    graphics.fill(toggleX, stemStartY, toggleX + 1, stemEnd, lineColor)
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
                    indentLevel = indentLevel,
                    textBoxX1 = textBoxBounds?.boxX1,
                    textBoxX2 = textBoxBounds?.boxX2,
                    textBoxContentX1 = textBoxBounds?.contentX1,
                    resetIconX1 = textBoxBounds?.resetIconX1,
                    resetIconX2 = textBoxBounds?.resetIconX2
                )
            )

            y = rowY2 + visibleDropH + padding
        }
        return Pair(y, lastToggleY)
    }
}