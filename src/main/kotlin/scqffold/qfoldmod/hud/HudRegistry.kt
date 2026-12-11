package scqffold.qfoldmod.hud

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.gui.Toggleable
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList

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

    private val entries = CopyOnWriteArrayList<HudEntry>()
    private val draws = ConcurrentHashMap<String, (GuiGraphicsExtractor) -> Unit>()
    private val addedToFabric = mutableSetOf<String>()

    fun getEnabled(): List<HudEntry> = entries.filter { it.isEnabled() }
    fun getAll(): List<HudEntry> = entries.toList()

    // Fabric HUD elements can't be removed: each id is added once and draws whatever is registered under it now.
    fun registerElement(
        id: String,
        name: String,
        anchor: HudAnchor = HudAnchor.TOP_LEFT,
        feature: Toggleable,
        getX: () -> Int,
        getY: () -> Int,
        getScale: () -> Float,
        setPosition: (x: Int, y: Int, scale: Float) -> Unit,
        getWidth: () -> Int,
        getHeight: () -> Int,
        draw: (GuiGraphicsExtractor) -> Unit
    ): Subscription {
        val entry = HudEntry(id, name, anchor, { feature.value }, getX, getY, getScale, setPosition, getWidth, getHeight)
        val gatedDraw: (GuiGraphicsExtractor) -> Unit = { graphics -> if (feature.value) draw(graphics) }
        entries.add(entry)
        draws[id] = gatedDraw
        if (addedToFabric.add(id)) {
            HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("qfoldmod", id)) { graphics, _ ->
                draws[id]?.invoke(graphics)
            }
        }
        return Subscription {
            entries.remove(entry)
            draws.remove(id, gatedDraw)
        }
    }
}
