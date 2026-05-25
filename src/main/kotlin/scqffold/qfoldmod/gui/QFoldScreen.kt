package scqffold.qfoldmod.gui

import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component

class QFoldScreen : Screen(Component.literal("QFoldMod")) {

    private var layout = QFoldLayout(0, 0, 0, 0)

    private val modVersion: String = FabricLoader.getInstance()
        .getModContainer("qfold-mod")
        .orElse(null)
        ?.metadata?.version?.friendlyString ?: "unknown"

    val categories = listOf(
        Category("Diana", listOf(
            Feature("Burrow Splits", "Tracks time between burrows", contentHeight = 20),
            Feature("Shard Tracker", "Tracks shards per mob", contentHeight = 20)
        )),
        Category("Dungeons", listOf(
            Feature("Run Tracker", "Tracks dungeon runs", contentHeight = 20)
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

    override fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, delta: Float) {
        graphics.fill(0, 0, width, height, 0xAA000000.toInt())

        QFoldRenderer.drawMainContainer(graphics, layout, modVersion)
        QFoldRenderer.drawCategories(graphics, layout, categories, selectedCategory)
        QFoldRenderer.drawFeatures(graphics, layout, selectedCategory.features)

        super.render(graphics, mouseX, mouseY, delta)
    }

    override fun mouseClicked(event: MouseButtonEvent, bl: Boolean): Boolean {
        val mx = event.x.toInt()
        val my = event.y.toInt()

        // Category click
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

        return super.mouseClicked(event, bl)
    }

    override fun isPauseScreen() = false
}