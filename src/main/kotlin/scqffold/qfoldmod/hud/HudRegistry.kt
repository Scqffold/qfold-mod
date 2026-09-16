package scqffold.qfoldmod.hud

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.gui.BoolFeature

object HudRegistry {
    var isEditing = false

    data class HudEntry(
        val id: String,
        val name: String,
        val anchor: HudAnchor = HudAnchor.TOP_LEFT,
        val isEnabled: () -> Boolean,
        val getX: () -> Int,
        val getY: () -> Int,
        val getScale: () -> Float,
        val setPosition: (x: Int, y: Int, scale: Float) -> Unit,
        val getWidth: () -> Int,
        val getHeight: () -> Int
    )

    private val entries = mutableListOf<HudEntry>()

    fun register(entry: HudEntry) = entries.add(entry)
    fun getEnabled(): List<HudEntry> = entries.filter { it.isEnabled() }
    fun getAll(): List<HudEntry> = entries.toList()

    fun registerElement(
        id: String,
        name: String,
        anchor: HudAnchor = HudAnchor.TOP_LEFT,
        feature: BoolFeature,
        getX: () -> Int,
        getY: () -> Int,
        getScale: () -> Float,
        setPosition: (x: Int, y: Int, scale: Float) -> Unit,
        getWidth: () -> Int,
        getHeight: () -> Int,
        draw: (GuiGraphicsExtractor) -> Unit
    ) {
        register(HudEntry(id, name, anchor, { feature.value }, getX, getY, getScale, setPosition, getWidth, getHeight))
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", id)) { graphics, _ ->
            if (!feature.value) return@addLast
            draw(graphics)
        }
    }
}