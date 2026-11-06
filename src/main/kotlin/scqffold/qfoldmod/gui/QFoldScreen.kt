package scqffold.qfoldmod.gui

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import org.lwjgl.glfw.GLFW
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.gui.textedit.TextEditActions
import scqffold.qfoldmod.gui.textedit.TextEditState
import scqffold.qfoldmod.gui.textedit.TextFocusState

class QFoldScreen : Screen(Component.literal("QFoldMod")) {

    private val SCROLL_SPEED = 15

    private var layout = QFoldLayout(0, 0, 0, 0)
    private var featureHitboxes = listOf<FeatureHitbox>()
    private val animProgress = java.util.IdentityHashMap<Feature, Float>()

    private var lastMouseX = -1
    private var lastMouseY = -1
    private var scrollOffset = 0
    private var maxScrollOffset = 0
    private var mouseStillSince = 0L
    private var hoveredFeature: Feature? = null
    private var isHoveringEditHud = false
    private var dragTargetContentX1: Int = -1
    private var focusedFeature: TextSubfeature? = null
    private var focusedEditState: TextEditState = TextEditState()
    private var focusedScrollPx: Int = 0
    private val MAX_TEXT_INPUT_LENGTH = 24
    private var dropdownOptionHitboxes = listOf<QFoldRenderer.DropdownOptionHitbox>()
    private var openDropdownFeature: DropdownSubfeature? = null
    private val optionsAnimProgress = java.util.IdentityHashMap<DropdownSubfeature, Float>()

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

    private fun collapseFeature(feature: Feature) {
        feature.expanded = false
        if (feature is DropdownSubfeature) feature.optionsOpen = false
        feature.dropdown.forEach { collapseFeature(it) }
    }

    private fun updateAnimations() {
        val speed = 0.15f
        categories.forEach { cat ->
            cat.features.forEach { feature ->
                updateFeatureAnim(feature, speed)
            }
        }
    }

    private fun updateFeatureAnim(feature: Feature, speed: Float) {
        if (feature.dropdown.isNotEmpty()) {
            val current = animProgress.getOrDefault(feature, 0f)
            val target = if (feature.expanded) 1f else 0f
            val delta = target - current
            animProgress[feature] = if (kotlin.math.abs(delta) < 0.005f) target
            else current + delta * speed
        }
        if (feature is DropdownSubfeature) {
            val current = optionsAnimProgress.getOrDefault(feature, 0f)
            val target = if (feature.optionsOpen) 1f else 0f
            val delta = target - current
            optionsAnimProgress[feature] = if (kotlin.math.abs(delta) < 0.005f) target
            else current + delta * speed
        }
        feature.dropdown.forEach { updateFeatureAnim(it, speed) }
    }

    private fun updateTextScroll() {
        focusedScrollPx = QFoldRenderer.recomputeTextScroll(focusedEditState.text, focusedEditState.cursor, focusedScrollPx)
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        graphics.fill(0, 0, width, height, 0xAA000000.toInt())

        QFoldRenderer.drawMainContainer(graphics, layout, modVersion)
        QFoldRenderer.drawCategories(graphics, layout, categories, selectedCategory)

        isHoveringEditHud = mouseX < layout.splitX && mouseY >= layout.height - QFoldRenderer.EDIT_HUD_HEIGHT
        QFoldRenderer.drawEditHudButton(graphics, layout, isHoveringEditHud)

        updateAnimations()

        val isMaster = selectedCategory.name == "Master"
        val isDisabled = !FeatureRegistry.isCategoryEnabled(selectedCategory)

        if (isMaster) {
            QFoldRenderer.drawWarningBanner(
                graphics, layout,
                "WARNING: Master toggles will only take effect on the next launch!"
            )
        }

        if (isDisabled) {
            QFoldRenderer.drawWarningBanner(
                graphics, layout,
                "This category is disabled. To enable it, toggle this category in \"Master\"."
            )
        }

        val bannerOffset = when {
            isMaster || isDisabled -> WARNING_BANNER_HEIGHT + 2
            else -> 0
        }

        val hitboxes = mutableListOf<FeatureHitbox>()
        val textFocus = TextFocusState(focusedFeature, focusedEditState.text, focusedEditState.cursor, focusedEditState.selectionRange, focusedScrollPx)
        val contentHeight = QFoldRenderer.drawFeatures(
            graphics, layout, selectedCategory.features, hitboxes, animProgress, isDisabled, bannerOffset, scrollOffset,
            textFocus
        )

        val viewTop = layout.splitY + 1 + bannerOffset
        val viewportHeight = layout.height - viewTop
        maxScrollOffset = maxOf(0, contentHeight - viewportHeight)
        scrollOffset = scrollOffset.coerceIn(0, maxScrollOffset)

        featureHitboxes = if (isDisabled) emptyList()
        else hitboxes.filter { it.rowY2 > viewTop && it.rowY1 < layout.height }

        var newDropdownHitboxes = listOf<QFoldRenderer.DropdownOptionHitbox>()
        var newOpenFeature: DropdownSubfeature? = null
        featureHitboxes.firstOrNull { it.feature is DropdownSubfeature && it.feature.optionsOpen }?.let { hit ->
            val feature = hit.feature as DropdownSubfeature
            val progress = optionsAnimProgress.getOrDefault(feature, 0f)
            if (hit.textBoxX1 != null && hit.textBoxX2 != null) {
                newOpenFeature = feature
                newDropdownHitboxes = QFoldRenderer.drawDropdownOptions(
                    graphics, hit.textBoxX1, hit.textBoxX2, hit.rowY1, hit.rowY2 - hit.rowY1,
                    feature.options, feature.value, progress, mouseX, mouseY
                )
            }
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
        val hovered = featureHitboxes.firstOrNull {
            mouseX in it.rowX1..it.rowX2 && mouseY in it.rowY1..it.rowY2
        }
        val overDropdownBox = hovered != null && hovered.feature is DropdownSubfeature &&
                hovered.textBoxX1 != null && hovered.textBoxX2 != null &&
                mouseX in hovered.textBoxX1..hovered.textBoxX2
        val overOpenList = dropdownOptionHitboxes.any {
            mouseX in it.x1..it.x2 && mouseY in it.y1..it.y2
        }
        hoveredFeature = if (overDropdownBox || overOpenList) null else hovered?.feature
    }

    override fun mouseClicked(event: MouseButtonEvent, bl: Boolean): Boolean {
        val mx = event.x.toInt()
        val my = event.y.toInt()

        if (isHoveringEditHud) {
            minecraft.gui.setScreen(HudEditScreen(this))
            return true
        }

        val hit = featureHitboxes.firstOrNull { mx in it.rowX1..it.rowX2 && my in it.rowY1..it.rowY2 }
        val clickedOwnBox = hit?.feature === focusedFeature &&
                hit?.textBoxX1 != null && hit.textBoxX2 != null && mx in hit.textBoxX1..hit.textBoxX2
        if (focusedFeature != null && !clickedOwnBox) {
            commitFocusedText()
        }

        openDropdownFeature?.let { openFeature ->
            val clickedOption = dropdownOptionHitboxes.firstOrNull { mx in it.x1..it.x2 && my in it.y1..it.y2 }
            if (clickedOption != null) {
                if (event.button() == 0) {
                    openFeature.value = clickedOption.option
                    openFeature.optionsOpen = false
                }
                return true
            }
            val ownHit = hit?.takeIf { it.feature === openFeature }
            val insideOwnBox = ownHit?.textBoxX1 != null && ownHit.textBoxX2 != null &&
                    mx in ownHit.textBoxX1..ownHit.textBoxX2
            if (!insideOwnBox) openFeature.optionsOpen = false
        }

        if (mx < layout.splitX && my > layout.splitY) {
            var y = layout.splitY
            categories.forEach { category ->
                if (my in y..(y + CATEGORY_HEIGHT)) {
                    selectedCategory = category
                    scrollOffset = 0
                    return true
                }
                y += CATEGORY_HEIGHT
            }
        }

        if (!FeatureRegistry.isCategoryEnabled(selectedCategory)) return true

        if (hit != null) {
            when (event.button()) {
                0 -> when (val f = hit.feature) {
                    is MainFeature -> f.toggle(!f.value)
                    is BoolSubfeature -> f.toggle(!f.value)
                    is HeaderSubfeature -> {}
                    is TextSubfeature -> {
                        if (hit.resetIconX1 != null && hit.resetIconX2 != null && mx in hit.resetIconX1..hit.resetIconX2) {
                            f.resetToDefault()
                        } else if (hit.textBoxX1 != null && hit.textBoxX2 != null && mx in hit.textBoxX1..hit.textBoxX2) {
                            val displayText = TextFormatUtils.sectionToAmpersand(f.value)
                            focusedFeature = f
                            focusedEditState = TextEditState(text = displayText, cursor = displayText.length)
                            focusedScrollPx = 0
                            updateTextScroll()
                            dragTargetContentX1 = hit.textBoxContentX1 ?: hit.textBoxX1
                            val clickedIndex = QFoldRenderer.charIndexAtPixel(displayText, mx - dragTargetContentX1 + focusedScrollPx)
                            focusedEditState = focusedEditState.withCursor(clickedIndex, extendSelection = false)
                        }
                    }
                    is DropdownSubfeature -> {
                        if (hit.textBoxX1 != null && hit.textBoxX2 != null && mx in hit.textBoxX1..hit.textBoxX2) {
                            f.optionsOpen = !f.optionsOpen
                        }
                    }
                    is TrackerLineFeature -> f.onToggle()
                    is TrackerHeaderFeature -> {}
                    is Subfeature -> {}
                }
                1 -> if (hit.feature.dropdown.isNotEmpty()) hit.feature.expanded = !hit.feature.expanded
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
            val keyCode = event.key
            when (keyCode) {
                GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_ESCAPE -> {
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