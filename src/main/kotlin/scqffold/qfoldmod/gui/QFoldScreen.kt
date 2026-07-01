package scqffold.qfoldmod.gui

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

class QFoldScreen : Screen(Component.literal("QFoldMod")) {

    private var layout = QFoldLayout(0, 0, 0, 0)
    private var featureHitboxes = listOf<FeatureHitbox>()
    private val animProgress = java.util.IdentityHashMap<Feature, Float>()

    private var lastMouseX = -1
    private var lastMouseY = -1
    private var mouseStillSince = 0L
    private var hoveredFeature: Feature? = null

    private val modVersion: String = FabricLoader.getInstance()
        .getModContainer("qfold-mod")
        .orElse(null)
        ?.metadata?.version?.friendlyString ?: "unknown"

    val categories = listOf(
        Category("Diana", listOf(
            Feature("Burrow Splits", "Tracks time between burrows", contentHeight = 20, dropdown = listOf(
                Feature("Show in HUD", "Displays splits on your HUD", contentHeight = 16),
                Feature("Auto Reset", "Resets splits each new burrow session", contentHeight = 16),
                Feature("Auto Reset", "Resets splits each new burrow session", contentHeight = 16),
                Feature("Auto Reset", "Resets splits each new burrow session", contentHeight = 16)
            )),
            Feature("Shard Tracker", "Tracks shards per mob", contentHeight = 20, dropdown = listOf(
                Feature("Show in HUD", "Displays shard count on HUD", contentHeight = 16),
                Feature("Per Mob Breakdown", "Shows shards per mob type", contentHeight = 16)
            )),
            Feature("Burrow Chime", "Plays a sound when a burrow is nearby", contentHeight = 20),
            Feature("Profit Tracker", "Tracks Diana session profit", contentHeight = 20, dropdown = listOf(
                Feature("Include Pet Items", "Counts pet item drops in profit", contentHeight = 16)
            ))
        )),
        Category("Dungeons", listOf(
            Feature("Run Tracker", "Tracks dungeon runs", contentHeight = 20, dropdown = listOf(
                Feature("Show Floor", "Displays current floor", contentHeight = 16),
                Feature("Show Deaths", "Tracks deaths per run", contentHeight = 16)
            )),
            Feature("Last Breath Timer", "Shows bow release timing", contentHeight = 20)
        ))
    )

    var selectedCategory = categories.first()

    override fun init() {
        layout = QFoldLayout(
            splitX = (width * 0.20).toInt(),
            splitY = (height * 0.25).toInt(),
            width = width,
            height = height
        )
    }

    private fun updateAnimations() {
        val speed = 0.15f
        categories.forEach { cat ->
            cat.features.forEach { feature ->
                if (feature.dropdown.isNotEmpty()) {
                    val current = animProgress.getOrDefault(feature, 0f)
                    val target = if (feature.expanded) 1f else 0f
                    val delta = target - current
                    animProgress[feature] = if (kotlin.math.abs(delta) < 0.005f) target
                    else current + delta * speed
                }
            }
        }
    }

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        graphics.fill(0, 0, width, height, 0xAA000000.toInt())

        QFoldRenderer.drawMainContainer(graphics, layout, modVersion)
        QFoldRenderer.drawCategories(graphics, layout, categories, selectedCategory)

        updateAnimations()

        val hitboxes = mutableListOf<FeatureHitbox>()
        QFoldRenderer.drawFeatures(graphics, layout, selectedCategory.features, hitboxes, animProgress)
        featureHitboxes = hitboxes

        updateHoverState(mouseX, mouseY)
        hoveredFeature?.let { feature ->
            TooltipRenderer.draw(graphics, feature.description, mouseX, mouseY, width, height)
        }

        super.render(graphics, mouseX, mouseY, delta)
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

        if (mx < layout.splitX && my > layout.splitY) {
            var y = layout.splitY
            categories.forEach { category ->
                if (my in y..(y + QFoldRenderer.CATEGORY_HEIGHT)) {
                    selectedCategory = category
                    return true
                }
                y += QFoldRenderer.CATEGORY_HEIGHT
            }
        }

        val hit = featureHitboxes.firstOrNull { mx in it.rowX1..it.rowX2 && my in it.rowY1..it.rowY2 }
        if (hit != null) {
            when (event.button()) {
                0 -> hit.feature.enabled = !hit.feature.enabled
                1 -> hit.feature.expanded = !hit.feature.expanded
            }
            return true
        }

        return super.mouseClicked(event, bl)
    }

    override fun isPauseScreen() = false
}