package scqffold.qfoldmod.gui

import com.mojang.blaze3d.platform.InputConstants
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.gui.textedit.TextEditActions
import scqffold.qfoldmod.gui.textedit.TextEditState
import scqffold.qfoldmod.gui.textedit.TextFocusState
import kotlin.math.abs

class QFoldScreen : Screen(Component.literal("QFoldMod")) {

    private val SCROLL_SPEED = 15
    private val ANIM_SPEED = 0.15f

    private var layout = QFoldLayout(0, 0, 0, 0)
    private var featureHitboxes = listOf<FeatureHitbox>()
    private val animProgress = java.util.IdentityHashMap<Setting, Float>()

    private var lastMouseX = -1
    private var lastMouseY = -1
    private var scrollOffset = 0
    private var maxScrollOffset = 0
    private var categoryScrollOffset = 0
    private var maxCategoryScrollOffset = 0
    private var mouseStillSince = 0L
    private var hoveredFeature: Setting? = null
    private var isHoveringEditHud = false
    private var dragTargetContentX1: Int = -1
    private var focusedFeature: TextSetting? = null
    private var focusedEditState: TextEditState = TextEditState()
    private var focusedScrollPx: Int = 0
    private val MAX_TEXT_INPUT_LENGTH = 24
    private var dropdownOptionHitboxes = listOf<QFoldRenderer.DropdownOptionHitbox>()
    private var openDropdownFeature: DropdownSetting? = null
    private val optionsAnimProgress = java.util.IdentityHashMap<DropdownSetting, Float>()

    private val modVersion: String = FabricLoader.getInstance()
        .getModContainer("qfold-mod")
        .orElse(null)
        ?.metadata?.version?.friendlyString ?: "unknown"

    val categories = FeatureRegistry.categories
    var selectedCategory = categories.first()

    init {
        collapseAll()
    }

    override fun init() {
        layout = QFoldLayout(
            splitX = (width * SPLIT_X_RATIO).toInt(),
            splitY = (height * SPLIT_Y_RATIO).toInt(),
            width = width,
            height = height
        )
    }

    private fun collapseAll() {
        animProgress.clear()
        categories.forEach { cat ->
            cat.features.forEach { collapseFeature(it) }
        }
    }

    private fun collapseFeature(feature: Setting) {
        feature.expanded = false
        if (feature is DropdownSetting) feature.optionsOpen = false
        feature.dropdown.forEach { collapseFeature(it) }
    }

    private fun updateAnimations() {
        categories.forEach { cat -> cat.features.forEach { updateFeatureAnim(it) } }
    }

    private fun updateFeatureAnim(feature: Setting) {
        if (feature.dropdown.isNotEmpty()) {
            animProgress[feature] = approach(animProgress.getOrDefault(feature, 0f), feature.expanded)
        }
        if (feature is DropdownSetting) {
            optionsAnimProgress[feature] = approach(optionsAnimProgress.getOrDefault(feature, 0f), feature.optionsOpen)
        }
        feature.dropdown.forEach { updateFeatureAnim(it) }
    }

    private fun approach(current: Float, open: Boolean): Float {
        val target = if (open) 1f else 0f
        val delta = target - current
        return if (abs(delta) < 0.005f) target else current + delta * ANIM_SPEED
    }

    private fun updateTextScroll() {
        focusedScrollPx = QFoldRenderer.recomputeTextScroll(focusedEditState.text, focusedEditState.cursor, focusedScrollPx)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        graphics.fill(0, 0, width, height, 0xAA000000.toInt())

        QFoldRenderer.drawMainContainer(graphics, layout, modVersion)
        val categoriesHeight = QFoldRenderer.drawCategories(graphics, layout, categories, selectedCategory, categoryScrollOffset)
        maxCategoryScrollOffset = maxOf(0, categoriesHeight - (QFoldRenderer.categoriesBottom(layout) - layout.splitY))
        categoryScrollOffset = categoryScrollOffset.coerceIn(0, maxCategoryScrollOffset)

        isHoveringEditHud = QFoldRenderer.editHudButtonRect(layout).contains(mouseX, mouseY)
        QFoldRenderer.drawEditHudButton(graphics, layout, isHoveringEditHud)

        updateAnimations()

        val isDisabled = !FeatureRegistry.isCategoryEnabled(selectedCategory)
        val bannerText = when {
            isDisabled -> "This category is disabled. To enable it, toggle this category in \"Master\"."
            else -> null
        }
        bannerText?.let { QFoldRenderer.drawWarningBanner(graphics, layout, it) }
        val bannerOffset = if (bannerText != null) WARNING_BANNER_HEIGHT + 2 else 0

        val hitboxes = mutableListOf<FeatureHitbox>()
        val textFocus = TextFocusState(focusedFeature, focusedEditState.text, focusedEditState.cursor, focusedEditState.selectionRange, focusedScrollPx)
        val contentHeight = QFoldRenderer.drawFeatures(
            graphics, layout, selectedCategory.features, hitboxes, animProgress, isDisabled, bannerOffset, scrollOffset,
            textFocus
        )

        val viewTop = layout.featuresTop(bannerOffset)
        val viewportHeight = layout.height - viewTop
        maxScrollOffset = maxOf(0, contentHeight - viewportHeight)
        scrollOffset = scrollOffset.coerceIn(0, maxScrollOffset)

        featureHitboxes = if (isDisabled) emptyList()
        else hitboxes.filter { it.row.y2 > viewTop && it.row.y1 < layout.height }

        var newDropdownHitboxes = listOf<QFoldRenderer.DropdownOptionHitbox>()
        var newOpenFeature: DropdownSetting? = null
        featureHitboxes.firstOrNull { it.feature is DropdownSetting && it.feature.optionsOpen }?.let { hit ->
            val feature = hit.feature as DropdownSetting
            val box = hit.textBox ?: return@let
            newOpenFeature = feature
            newDropdownHitboxes = QFoldRenderer.drawDropdownOptions(
                graphics, box, feature.options, feature.value,
                optionsAnimProgress.getOrDefault(feature, 0f), mouseX, mouseY
            )
        }
        dropdownOptionHitboxes = newDropdownHitboxes
        openDropdownFeature = newOpenFeature

        updateHoverState(mouseX, mouseY)
        hoveredFeature?.let { feature ->
            if (feature.description.isNotBlank()) {
                TooltipRenderer.draw(graphics, feature.description, mouseX, mouseY, width, height)
            }
        }

        super.extractRenderState(graphics, mouseX, mouseY, delta)
    }

    private fun updateHoverState(mouseX: Int, mouseY: Int) {
        if (mouseX != lastMouseX || mouseY != lastMouseY) {
            lastMouseX = mouseX
            lastMouseY = mouseY
            mouseStillSince = System.currentTimeMillis()
            hoveredFeature = null
            return
        }
        if (System.currentTimeMillis() - mouseStillSince < 500) {
            hoveredFeature = null
            return
        }
        val hovered = hitAt(mouseX, mouseY)
        val overDropdownBox = hovered != null && hovered.feature is DropdownSetting &&
                hovered.textBoxContains(mouseX, mouseY)
        val overOpenList = dropdownOptionHitboxes.any { it.rect.contains(mouseX, mouseY) }
        hoveredFeature = if (overDropdownBox || overOpenList) null else hovered?.feature
    }

    private fun hitAt(x: Int, y: Int) = featureHitboxes.firstOrNull { it.row.contains(x, y) }

    override fun mouseClicked(event: MouseButtonEvent, bl: Boolean): Boolean {
        val mx = event.x.toInt()
        val my = event.y.toInt()

        if (isHoveringEditHud) {
            minecraft.gui.setScreen(HudEditScreen(this))
            return true
        }

        val hit = hitAt(mx, my)
        val clickedOwnBox = hit != null && hit.feature === focusedFeature && hit.textBoxContains(mx, my)
        if (focusedFeature != null && !clickedOwnBox) {
            commitFocusedText()
        }

        openDropdownFeature?.let { openFeature ->
            val clickedOption = dropdownOptionHitboxes.firstOrNull { it.rect.contains(mx, my) }
            if (clickedOption != null) {
                if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
                    openFeature.value = clickedOption.option
                    openFeature.optionsOpen = false
                }
                return true
            }
            val insideOwnBox = hit != null && hit.feature === openFeature && hit.textBoxContains(mx, my)
            if (!insideOwnBox) openFeature.optionsOpen = false
        }

        QFoldRenderer.categoryAt(layout, categories, mx, my, categoryScrollOffset)?.let { category ->
            selectedCategory = category
            scrollOffset = 0
            return true
        }

        if (!FeatureRegistry.isCategoryEnabled(selectedCategory)) return true

        if (hit != null) {
            when (event.button()) {
                InputConstants.MOUSE_BUTTON_LEFT -> when (val f = hit.feature) {
                    is Toggleable -> {
                        f.toggle(!f.value)
                    }
                    is TextSetting -> {
                        val box = hit.textBox
                        if (hit.resetIcon?.contains(mx, my) == true) {
                            f.resetToDefault()
                        } else if (box != null && box.contains(mx, my)) {
                            val displayText = TextFormatUtils.sectionToAmpersand(f.value)
                            focusedFeature = f
                            focusedEditState = TextEditState(text = displayText, cursor = displayText.length)
                            focusedScrollPx = 0
                            updateTextScroll()
                            dragTargetContentX1 = box.x1 + TEXTBOX_TEXT_PADDING
                            val clickedIndex = QFoldRenderer.charIndexAtPixel(displayText, mx - dragTargetContentX1 + focusedScrollPx)
                            focusedEditState = focusedEditState.withCursor(clickedIndex, extendSelection = false)
                        }
                    }
                    is DropdownSetting -> if (hit.textBoxContains(mx, my)) f.optionsOpen = !f.optionsOpen
                    is TrackerLineSetting -> f.onToggle()
                    else -> {}
                }
                InputConstants.MOUSE_BUTTON_RIGHT -> if (hit.feature.dropdown.isNotEmpty()) hit.feature.expanded = !hit.feature.expanded
            }
            return true
        }

        return super.mouseClicked(event, bl)
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        if (mouseX >= layout.splitX && mouseY > layout.splitY) {
            scrollOffset = (scrollOffset - (scrollY * SCROLL_SPEED).toInt()).coerceIn(0, maxScrollOffset)
            return true
        }
        if (mouseX < layout.splitX && mouseY > layout.splitY && mouseY < QFoldRenderer.categoriesBottom(layout)) {
            categoryScrollOffset = (categoryScrollOffset - (scrollY * SCROLL_SPEED).toInt()).coerceIn(0, maxCategoryScrollOffset)
            return true
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        if (focusedFeature != null && dragTargetContentX1 >= 0) {
            val mx = event.x.toInt()
            val targetPx = mx - dragTargetContentX1 + focusedScrollPx
            val index = QFoldRenderer.charIndexAtPixel(focusedEditState.text, targetPx)
            focusedEditState = focusedEditState.withCursor(index, extendSelection = true)
            updateTextScroll()
            return true
        }
        return super.mouseDragged(event, dragX, dragY)
    }

    override fun charTyped(event: CharacterEvent): Boolean {
        val feature = focusedFeature ?: return super.charTyped(event)
        val chars = event.codepointAsString()
        if (feature.isCharAllowed(chars)) {
            focusedEditState = TextEditActions.insertChars(focusedEditState, chars, MAX_TEXT_INPUT_LENGTH)
            updateTextScroll()
        }
        return true
    }

    override fun keyPressed(event: KeyEvent): Boolean {
        if (focusedFeature != null) {
            val keyCode = event.keycode
            if (event.isEscape) {
                commitFocusedText()
                return true
            }
            when (keyCode) {
                InputConstants.KEYCODE_RETURN, InputConstants.KEYCODE_NUMPADENTER -> {
                    commitFocusedText()
                    return true
                }
                else -> {
                    val ctrl = event.hasControlDown()
                    val shift = event.hasShiftDown()
                    val next = TextEditActions.handleKeyPress(focusedEditState, keyCode, ctrl, shift)
                    if (next != null) {
                        focusedEditState = next
                        updateTextScroll()
                        return true
                    }
                }
            }
        }
        return super.keyPressed(event)
    }

    override fun onClose() {
        commitFocusedText()
        super.onClose()
    }

    private fun commitFocusedText() {
        focusedFeature?.value = TextFormatUtils.ampersandToSection(focusedEditState.text)
        focusedFeature = null
        focusedEditState = TextEditState()
        focusedScrollPx = 0
    }

    override fun isPauseScreen() = false
}