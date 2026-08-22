package scqffold.qfoldmod.gui

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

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
        feature.dropdown.forEach { updateFeatureAnim(it, speed) }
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
        val contentHeight = QFoldRenderer.drawFeatures(
            graphics, layout, selectedCategory.features, hitboxes, animProgress, isDisabled, bannerOffset, scrollOffset
        )

        val viewTop = layout.splitY + 1 + bannerOffset
        val viewportHeight = layout.height - viewTop
        maxScrollOffset = maxOf(0, contentHeight - viewportHeight)
        scrollOffset = scrollOffset.coerceIn(0, maxScrollOffset)

        featureHitboxes = if (isDisabled) emptyList()
        else hitboxes.filter { it.rowY2 > viewTop && it.rowY1 < layout.height }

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
        hoveredFeature = featureHitboxes.firstOrNull {
            mouseX in it.rowX1..it.rowX2 && mouseY in it.rowY1..it.rowY2
        }?.feature
    }

    override fun mouseClicked(event: MouseButtonEvent, bl: Boolean): Boolean {
        val mx = event.x.toInt()
        val my = event.y.toInt()

        if (isHoveringEditHud) {
            minecraft.setScreen(HudEditScreen(this))
            return true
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

        val hit = featureHitboxes.firstOrNull { mx in it.rowX1..it.rowX2 && my in it.rowY1..it.rowY2 }
        if (hit != null) {
            when (event.button()) {
                0 -> {
                    when (hit.feature) {
                        is BoolFeature -> {
                            val newValue = !hit.feature.getter()
                            hit.feature.writer(hit.feature.configPath, newValue)
                        }
                        is TrackerLineFeature -> hit.feature.onToggle()
                        else -> {}
                    }
                }
                1 -> {
                    if (hit.feature.dropdown.isNotEmpty()) {
                        hit.feature.expanded = !hit.feature.expanded
                    }
                }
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

    override fun isPauseScreen() = false
}