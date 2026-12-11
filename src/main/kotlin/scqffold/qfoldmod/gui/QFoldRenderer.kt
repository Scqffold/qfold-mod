package scqffold.qfoldmod.gui

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.features.master.MasterFeatures
import scqffold.qfoldmod.gui.textedit.TextFocusState
import java.util.IdentityHashMap

object QFoldRenderer {

    private const val CHEVRON_MARGIN = 16
    private const val EDIT_HUD_HEIGHT = 22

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
    private const val COLOR_PICKER_BORDER = COLOR_TEXTBOX_BORDER
    private const val COLOR_PICKER_CURSOR = 0xFFFF0000.toInt()
    private const val PICKER_CURSOR_ARM = 3

    private val font get() = HudTextRendererUtils.textRenderer

    data class DropdownOptionHitbox(val option: String, val rect: Rect)

    /** [gradient] is null until the opening animation finishes. */
    data class ColorPickerHitbox(val panel: Rect, val gradient: Rect?)

    fun textInset(feature: TextSetting) = if (feature is ColorSetting) COLOR_TEXT_INSET else 0

    private fun swatchRect(box: Rect) = Rect(box.x1 + 1, box.y1 + 1, box.x1 + 1 + COLOR_SWATCH_SIZE, box.y2 - 1)

    private fun drawCentered(graphics: GuiGraphicsExtractor, text: String, x1: Int, x2: Int, y1: Int, height: Int, color: Int) {
        val x = x1 + (x2 - x1 - font.width(text)) / 2
        val y = y1 + (height - font.lineHeight) / 2
        HudTextRendererUtils.drawText(graphics, text, x, y, color)
    }

    private fun boxTextY(boxY1: Int) = boxY1 + (TEXTBOX_HEIGHT - font.lineHeight) / 2 + 2

    private fun boxRect(rowX2: Int, rowY1: Int, rowHeight: Int, width: Int): Rect {
        val x2 = rowX2 - CHEVRON_MARGIN - TEXTBOX_RIGHT_MARGIN
        val y1 = rowY1 + (rowHeight - TEXTBOX_HEIGHT) / 2
        return Rect(x2 - width, y1, x2, y1 + TEXTBOX_HEIGHT)
    }

    fun drawMainContainer(graphics: GuiGraphicsExtractor, layout: QFoldLayout, modVersion: String) {
        graphics.fill(0, 0, layout.splitX, layout.splitY, COLOR_BG_DARK)
        graphics.fill(0, layout.splitY, layout.splitX, layout.height, COLOR_BG_MID)
        graphics.fill(layout.splitX, 0, layout.width, layout.splitY, COLOR_BG_DARK)
        graphics.fill(layout.splitX, layout.splitY, layout.width, layout.height, COLOR_BG_LIGHT)

        drawCentered(graphics, "QFold", 0, layout.splitX, 0, layout.splitY, COLOR_TEXT)
        drawCentered(graphics, "Version $modVersion", layout.splitX, layout.width, 0, layout.splitY, COLOR_TEXT)

        graphics.fill(0, layout.splitY, layout.width, layout.splitY + 1, COLOR_DIVIDER)
        graphics.fill(layout.splitX, 0, layout.splitX + 1, layout.height, COLOR_DIVIDER)
    }

    fun editHudButtonRect(layout: QFoldLayout) = Rect(0, layout.height - EDIT_HUD_HEIGHT - 3, layout.splitX, layout.height)

    fun drawEditHudButton(graphics: GuiGraphicsExtractor, layout: QFoldLayout, hovered: Boolean) {
        val y = editHudButtonRect(layout).y1
        val bg = if (hovered) 0xFF222222.toInt() else 0xFF161616.toInt()
        val textColor = if (hovered) COLOR_TEXT_SELECTED else COLOR_TEXT

        graphics.fill(0, y, layout.splitX, layout.height, bg)
        graphics.fill(0, y, layout.splitX, y + 1, COLOR_DIVIDER)
        drawCentered(graphics, "Edit HUD", 0, layout.splitX, y + 2, EDIT_HUD_HEIGHT, textColor)
    }

    fun categoriesBottom(layout: QFoldLayout) = editHudButtonRect(layout).y1

    fun categoryAt(layout: QFoldLayout, categories: List<Category>, x: Int, y: Int, scrollOffset: Int): Category? {
        if (x >= layout.splitX || y <= layout.splitY || y >= categoriesBottom(layout)) return null
        return categories.getOrNull((y - layout.splitY + scrollOffset) / CATEGORY_HEIGHT)
    }

    fun drawCategories(
        graphics: GuiGraphicsExtractor, layout: QFoldLayout, categories: List<Category>, selected: Category, scrollOffset: Int
    ): Int {
        graphics.enableScissor(0, layout.splitY + 1, layout.splitX, categoriesBottom(layout))
        var y = layout.splitY - scrollOffset
        categories.forEach { category ->
            val isSelected = category === selected
            val isEnabled = FeatureRegistry.isCategoryEnabled(category)

            val bg = when {
                isSelected && isEnabled -> COLOR_BG_SELECTED
                isSelected -> COLOR_BG_DISABLED_SELECTED
                isEnabled -> COLOR_BG_MID
                else -> COLOR_BG_DISABLED
            }
            val textColor = when {
                !isEnabled -> if (isSelected) COLOR_TEXT_DISABLED_SELECTED else COLOR_TEXT_DISABLED
                !isSelected -> COLOR_TEXT
                MasterFeatures.isMaster(category) -> COLOR_TEXT_MASTER
                else -> COLOR_TEXT_SELECTED
            }

            graphics.fill(0, y, layout.splitX, y + CATEGORY_HEIGHT, bg)
            drawCentered(graphics, category.name, 0, layout.splitX, y, CATEGORY_HEIGHT, textColor)
            y += CATEGORY_HEIGHT
        }
        graphics.disableScissor()
        graphics.fill(0, layout.splitY, layout.splitX, layout.splitY + 1, COLOR_DIVIDER)
        return categories.size * CATEGORY_HEIGHT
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
        graphics: GuiGraphicsExtractor, box: Rect,
        value: String, cursorIndex: Int, selection: IntRange?, scrollPx: Int, isFocused: Boolean,
        showResetIcon: Boolean, textInset: Int = 0
    ): Rect? {
        val (boxX1, boxY1, boxX2, boxY2) = box

        var resetIcon: Rect? = null
        if (showResetIcon) {
            val iconX2 = boxX1 - RESET_ICON_GAP
            val iconX1 = iconX2 - RESET_ICON_SIZE
            val iconY1 = boxY1 + (TEXTBOX_HEIGHT - RESET_ICON_SIZE) / 2
            drawResetIcon(graphics, iconX1, iconY1)
            resetIcon = Rect(iconX1, iconY1, iconX2, iconY1 + RESET_ICON_SIZE)
        }

        graphics.fill(boxX1 - 1, boxY1 - 1, boxX2 + 1, boxY2 + 1, COLOR_TEXTBOX_BORDER)
        graphics.fill(boxX1, boxY1, boxX2, boxY2, if (isFocused) COLOR_TEXTBOX_BG_SELECTED else COLOR_TEXTBOX_BG)

        val textX = boxX1 + textInset + TEXTBOX_TEXT_PADDING - scrollPx
        graphics.enableScissor(boxX1 + textInset + TEXTBOX_TEXT_PADDING, boxY1, boxX2 - TEXTBOX_TEXT_PADDING, boxY2)

        if (isFocused && selection != null) {
            val startPx = cursorPixelOffset(value, selection.first) + 1
            val endPx = cursorPixelOffset(value, selection.last + 1)
            graphics.fill(textX + startPx, boxY1 + 1, textX + endPx, boxY2 - 1, COLOR_TEXTBOX_SELECTION)
        }

        HudTextRendererUtils.drawText(graphics, value, textX, boxTextY(boxY1), COLOR_TEXT)

        if (isFocused && selection == null && (System.currentTimeMillis() / 500) % 2 == 0L) {
            val cursorX = textX + cursorPixelOffset(value, cursorIndex)
            graphics.fill(cursorX, boxY1 + 2, cursorX + 1, boxY2 - 2, COLOR_TEXT)
        }
        graphics.disableScissor()

        return resetIcon
    }

    private fun drawDropdownBox(graphics: GuiGraphicsExtractor, box: Rect, value: String, outlineBottom: Int = box.y2) {
        val (boxX1, boxY1, boxX2, boxY2) = box
        graphics.fill(boxX1 - 1, boxY1 - 1, boxX2 + 1, outlineBottom + 1, COLOR_DROPDOWN_BORDER)
        graphics.fill(boxX1, boxY1, boxX2, boxY2, COLOR_DROPDOWN_BG)

        graphics.enableScissor(boxX1 + TEXTBOX_TEXT_PADDING, boxY1, boxX2 - TEXTBOX_TEXT_PADDING, boxY2)
        HudTextRendererUtils.drawText(graphics, value, boxX1 + TEXTBOX_TEXT_PADDING, boxTextY(boxY1), COLOR_TEXT)
        graphics.disableScissor()
    }

    fun drawDropdownOptions(
        graphics: GuiGraphicsExtractor,
        box: Rect,
        options: List<String>, selected: String, progress: Float,
        mouseX: Int, mouseY: Int
    ): List<DropdownOptionHitbox> {
        if (progress <= 0f) return emptyList()

        val (boxX1, _, boxX2, boxY2) = box
        val listBottom = boxY2 + (options.size * DROPDOWN_OPTION_HEIGHT * progress).toInt()

        // redrawn on top of the rows below, with one outline around box and list
        drawDropdownBox(graphics, box, selected, listBottom)

        val hitboxes = mutableListOf<DropdownOptionHitbox>()
        graphics.enableScissor(boxX1, boxY2, boxX2, listBottom)

        var y = boxY2
        options.forEach { option ->
            if (y >= listBottom) return@forEach
            val optY2 = y + DROPDOWN_OPTION_HEIGHT
            val hitbox = DropdownOptionHitbox(option, Rect(boxX1, y, boxX2, minOf(optY2, listBottom) - 1))

            val bg = when {
                hitbox.rect.contains(mouseX, mouseY) -> COLOR_DROPDOWN_OPTION_BG_HOVER
                option == selected -> COLOR_DROPDOWN_OPTION_BG_SELECTED
                else -> COLOR_DROPDOWN_OPTION_BG
            }
            graphics.fill(boxX1, y, boxX2, optY2, bg)
            HudTextRendererUtils.drawText(graphics, option, boxX1 + TEXTBOX_TEXT_PADDING, boxTextY(y), COLOR_TEXT)

            hitboxes.add(hitbox)
            y = optY2
        }

        graphics.disableScissor()
        return hitboxes
    }

    fun drawColorPicker(graphics: GuiGraphicsExtractor, box: Rect, feature: ColorSetting, progress: Float): ColorPickerHitbox? {
        if (progress <= 0f) return null
        val (boxX1, _, boxX2, boxY2) = box
        val panelBottom = boxY2 + (COLOR_PICKER_PANEL_SIZE * progress).toInt()

        graphics.fill(boxX1 - 1, boxY2, boxX2 + 1, panelBottom + 1, COLOR_PICKER_BORDER)

        val gradient = Rect(boxX1, boxY2, boxX2, boxY2 + COLOR_PICKER_PANEL_SIZE)

        graphics.enableScissor(boxX1, boxY2, boxX2, panelBottom)
        drawPickerGradient(graphics, gradient, feature)
        graphics.disableScissor()

        val panel = Rect(boxX1 - 1, boxY2, boxX2 + 1, panelBottom + 1)
        return ColorPickerHitbox(panel, if (progress >= 1f) gradient else null)
    }

    // Drawn in real screen pixels (pose scaled by 1/guiScale) so the gradient is smooth and the cursor is 1px thin.
    private fun drawPickerGradient(graphics: GuiGraphicsExtractor, gradient: Rect, feature: ColorSetting) {
        val scale = Minecraft.getInstance().window.guiScale
        val x0 = gradient.x1 * scale
        val y0 = gradient.y1 * scale
        val w = (gradient.x2 - gradient.x1) * scale
        val h = (gradient.y2 - gradient.y1) * scale
        val yMid = y0 + h / 2

        val pose = graphics.pose()
        pose.pushMatrix()
        pose.scale(1f / scale, 1f / scale)

        for (i in 0 until w) {
            val pure = ColorPickerMath.hueColor((i + 0.5) / w) or OPAQUE
            graphics.fillGradient(x0 + i, y0, x0 + i + 1, yMid, 0xFFFFFFFF.toInt(), pure)
            graphics.fillGradient(x0 + i, yMid, x0 + i + 1, y0 + h, pure, 0xFF000000.toInt())
        }

        val hex = feature.displayHex
        val (u, v) = if (feature.pickHex == hex) feature.pickU to feature.pickV
        else ColorPickerMath.positionOf(hex.toInt(16))
        val cx = x0 + (u * w).toInt().coerceIn(0, w - 1)
        val cy = y0 + (v * h).toInt().coerceIn(0, h - 1)
        val arm = PICKER_CURSOR_ARM * scale
        graphics.fill(cx - arm, cy, cx + arm + 1, cy + 1, COLOR_PICKER_CURSOR)
        graphics.fill(cx, cy - arm, cx + 1, cy + arm + 1, COLOR_PICKER_CURSOR)

        pose.popMatrix()
    }

    private const val OPAQUE = 0xFF000000.toInt()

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
        val raw = font.width(text.substring(0, clamped))
        return if (clamped == 0) 0 else (raw - 1).coerceAtLeast(0)
    }

    fun charIndexAtPixel(text: String, targetPx: Int): Int {
        if (targetPx <= 0) return 0
        var prevWidth = 0
        for (i in text.indices) {
            val width = font.width(text.substring(0, i + 1))
            val midpoint = (prevWidth + width) / 2
            if (targetPx < midpoint) return i
            prevWidth = width
        }
        return text.length
    }

    fun recomputeTextScroll(text: String, cursorIndex: Int, currentScrollPx: Int): Int {
        val cursorPx = cursorPixelOffset(text, cursorIndex)
        val totalWidth = font.width(text)
        var scroll = currentScrollPx
        if (cursorPx < scroll) scroll = cursorPx
        if (cursorPx - scroll > TEXTBOX_INNER_WIDTH - 1) scroll = cursorPx - (TEXTBOX_INNER_WIDTH - 1)
        val maxScroll = (totalWidth - TEXTBOX_INNER_WIDTH).coerceAtLeast(0)
        return scroll.coerceIn(0, maxScroll)
    }

    fun drawWarningBanner(graphics: GuiGraphicsExtractor, layout: QFoldLayout, text: String) {
        val bannerY = layout.splitY + 1
        graphics.fill(layout.splitX + 1, bannerY, layout.width, bannerY + WARNING_BANNER_HEIGHT, COLOR_BG_BANNER)
        graphics.fill(layout.splitX + 1, bannerY + WARNING_BANNER_HEIGHT, layout.width, bannerY + WARNING_BANNER_HEIGHT + 1, COLOR_DIVIDER)
        drawCentered(graphics, text, layout.splitX + 1, layout.width, bannerY, WARNING_BANNER_HEIGHT, COLOR_TEXT_BANNER)
    }

    private fun dropProgress(feature: Setting, animProgress: Map<Setting, Float>) =
        animProgress.getOrDefault(feature, if (feature.expanded) 1f else 0f)

    // Top-level rows are always main height, even config-less groups (SubSetting) that addons put there.
    private fun rowHeight(feature: Setting, isSub: Boolean) =
        if (isSub) feature.contentHeight else maxOf(feature.contentHeight, FEATURE_HEIGHT)

    // Fills dropHeights with each open dropdown's full (unanimated) height; returns the list's visible height.
    private fun measureHeight(
        features: List<Setting>, isSub: Boolean,
        animProgress: Map<Setting, Float>, dropHeights: MutableMap<Setting, Int>
    ): Int {
        val padding = if (isSub) FEATURE_PADDING_SUB else FEATURE_PADDING
        var total = 0
        features.forEach { feature ->
            total += rowHeight(feature, isSub) + padding
            val progress = dropProgress(feature, animProgress)
            if (feature.dropdown.isNotEmpty() && progress > 0f) {
                val full = measureHeight(feature.dropdown, true, animProgress, dropHeights)
                dropHeights[feature] = full
                total += (progress * full).toInt()
            }
        }
        return total
    }

    fun drawFeatures(
        graphics: GuiGraphicsExtractor,
        layout: QFoldLayout,
        features: List<Setting>,
        hitboxes: MutableList<FeatureHitbox>,
        animProgress: Map<Setting, Float>,
        isDisabled: Boolean,
        startYOffset: Int,
        scrollOffset: Int,
        textFocus: TextFocusState
    ): Int {
        val viewTop = layout.featuresTop(startYOffset)
        val viewBottom = layout.height

        val dropHeights = IdentityHashMap<Setting, Int>()
        val contentHeight = measureHeight(features, false, animProgress, dropHeights)

        graphics.enableScissor(layout.splitX + 1, viewTop, layout.width, viewBottom)
        val (endY, _) = drawFeaturesInternal(
            graphics, layout, features, hitboxes,
            viewTop - scrollOffset, false, -1, animProgress, dropHeights, isDisabled, textFocus
        )
        graphics.disableScissor()

        if (isDisabled && endY < viewBottom) {
            graphics.fill(layout.splitX + 1, maxOf(endY, viewTop), layout.width, viewBottom, COLOR_BG_DISABLED)
        }

        return contentHeight
    }

    private fun drawFeaturesInternal(
        graphics: GuiGraphicsExtractor,
        layout: QFoldLayout,
        features: List<Setting>,
        hitboxes: MutableList<FeatureHitbox>,
        startY: Int,
        isSub: Boolean,
        parentToggleX: Int,
        animProgress: Map<Setting, Float>,
        dropHeights: Map<Setting, Int>,
        isDisabled: Boolean,
        textFocus: TextFocusState
    ): Pair<Int, Int> {
        val radius = if (isSub) TOGGLE_RADIUS_SUB else TOGGLE_RADIUS
        val padding = if (isSub) FEATURE_PADDING_SUB else FEATURE_PADDING
        val rowX1 = layout.splitX + 1
        val rowX2 = layout.width
        val toggleX = if (isSub) parentToggleX + 5 + radius else rowX1 + TOGGLE_MARGIN
        val labelX = toggleX + radius + 6

        val bg = when {
            isDisabled && isSub -> COLOR_BG_DISABLED_SUB
            isDisabled -> COLOR_BG_DISABLED
            isSub -> COLOR_BG_SUB
            else -> COLOR_BG_LIGHT
        }
        val textColor = if (isDisabled) COLOR_TEXT_DISABLED else COLOR_TEXT
        val lineColor = if (isDisabled) COLOR_LINE_DISABLED else COLOR_LINE
        val toggleColor = if (isDisabled) COLOR_TOGGLE_DISABLED else COLOR_LINE

        var y = startY
        var lastToggleY = -1

        features.forEach { feature ->
            val rowHeight = rowHeight(feature, isSub)
            val rowY1 = y
            val rowY2 = y + rowHeight

            val progress = dropProgress(feature, animProgress)
            val visibleDropH = (progress * (dropHeights[feature] ?: 0)).toInt()

            graphics.fill(rowX1, rowY1, rowX2, rowY2, bg)

            val textY = rowY1 + (rowHeight - font.lineHeight) / 2 + 1
            val toggleY = textY + font.lineHeight / 2 - 1
            lastToggleY = toggleY

            val hasToggleCircle = feature is Toggleable
            // A group without a toggle (any depth) gets a ring-less dot for the stems to connect to.
            val hasDot = !hasToggleCircle && feature.dropdown.isNotEmpty()
            if (hasDot) ToggleRenderer.drawDot(graphics, toggleX, toggleY, radius, toggleColor)
            if (isSub) {
                val stemEndX = when {
                    hasToggleCircle -> toggleX - radius
                    hasDot -> toggleX - ToggleRenderer.dotExtent(radius)
                    else -> toggleX + radius
                }
                graphics.fill(parentToggleX, toggleY, stemEndX, toggleY + 1, lineColor)
            }

            val label = if (feature is TrackerLineSetting && feature.isHidden()) "§7§m${TextFormatUtils.strip(feature.name)}"
            else feature.name
            HudTextRendererUtils.drawText(graphics, label, labelX, textY, textColor)

            var textBox: Rect? = null
            var resetIcon: Rect? = null
            var swatch: Rect? = null
            when (feature) {
                is Toggleable -> ToggleRenderer.drawToggle(graphics, toggleX, toggleY, radius, feature.value, toggleColor)
                is ColorSetting -> {
                    val isFocused = feature === textFocus.feature
                    val displayValue = if (isFocused) textFocus.buffer else feature.displayHex
                    val cursor = if (isFocused) textFocus.cursorIndex else displayValue.length
                    val selection = if (isFocused) textFocus.selection else null
                    textBox = boxRect(rowX2, rowY1, rowHeight, TEXTBOX_WIDTH)
                    resetIcon = drawTextBox(
                        graphics, textBox, displayValue, cursor, selection, 0, isFocused,
                        showResetIcon = feature.value != feature.default, textInset = COLOR_TEXT_INSET
                    )
                    val swatchHex = (if (isFocused) ColorSetting.normalize(textFocus.buffer) else null) ?: feature.displayHex
                    swatch = swatchRect(textBox)
                    graphics.fill(swatch.x1, swatch.y1, swatch.x2, swatch.y2, swatchHex.toInt(16) or OPAQUE)
                }
                is TextSetting -> {
                    val isFocused = feature === textFocus.feature
                    val displayValue = if (isFocused) textFocus.buffer else TextFormatUtils.sectionToAmpersand(feature.value)
                    val cursor = if (isFocused) textFocus.cursorIndex else displayValue.length
                    val selection = if (isFocused) textFocus.selection else null
                    val scroll = if (isFocused) textFocus.scrollPx else 0
                    textBox = boxRect(rowX2, rowY1, rowHeight, TEXTBOX_WIDTH)
                    resetIcon = drawTextBox(
                        graphics, textBox, displayValue, cursor, selection, scroll, isFocused,
                        showResetIcon = feature.value != feature.default
                    )
                }
                is DropdownSetting -> {
                    textBox = boxRect(rowX2, rowY1, rowHeight, feature.width)
                    drawDropdownBox(graphics, textBox, feature.value)
                }
                else -> {}
            }

            if (feature.dropdown.isNotEmpty()) {
                drawChevron(graphics, rowX2 - CHEVRON_MARGIN, rowY1 + rowHeight / 2, feature.expanded, textColor)
            }

            if (!isSub && visibleDropH == 0) {
                graphics.fill(rowX1, rowY2, rowX2, rowY2 + 1, COLOR_DIVIDER)
            }

            if (visibleDropH > 0) {
                val clipBottom = rowY2 + visibleDropH
                graphics.enableScissor(rowX1, rowY2, rowX2, clipBottom)
                val (_, childLastToggleY) = drawFeaturesInternal(
                    graphics, layout, feature.dropdown,
                    if (progress >= 1f) hitboxes else mutableListOf(),
                    rowY2, true, toggleX, animProgress, dropHeights, isDisabled, textFocus
                )
                graphics.disableScissor()

                if (childLastToggleY >= 0) {
                    val stemStartY = when {
                        hasToggleCircle -> toggleY + radius
                        hasDot -> toggleY + ToggleRenderer.dotExtent(radius) + 1
                        else -> toggleY
                    }
                    graphics.fill(toggleX, stemStartY, toggleX + 1, minOf(childLastToggleY, clipBottom), lineColor)
                }

                if (!isSub) {
                    graphics.fill(rowX1, clipBottom, rowX2, clipBottom + 1, COLOR_DIVIDER)
                }
            }

            hitboxes.add(FeatureHitbox(feature, Rect(rowX1, rowY1, rowX2, rowY2), textBox, resetIcon, swatch))

            y = rowY2 + visibleDropH + padding
        }
        return Pair(y, lastToggleY)
    }
}
