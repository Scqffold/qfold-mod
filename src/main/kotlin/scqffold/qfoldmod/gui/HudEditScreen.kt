package scqffold.qfoldmod.gui

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.hud.HudRegistry
import scqffold.qfoldmod.hud.resolveTopLeft

class HudEditScreen(private val previous: QFoldScreen) : Screen(Component.literal("HUD Editor")) {

    private data class Hitbox(
        val entry: HudRegistry.HudEntry,
        val x: Int, val y: Int,
        val w: Int, val h: Int
    )

    private var hitboxes = listOf<Hitbox>()
    private var hoveredEntry: HudRegistry.HudEntry? = null
    private var draggedEntry: HudRegistry.HudEntry? = null
    private var lastDragX = 0
    private var lastDragY = 0

    init {
        HudRegistry.isEditing = true
    }

    override fun extractRenderState(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        val built = mutableListOf<Hitbox>()
        HudRegistry.getEnabled().forEach { entry ->
            val (tx, ty) = resolveTopLeft(
                entry.getX(), entry.getY(),
                entry.getWidth(), entry.getHeight(),
                entry.anchor
            )
            built.add(Hitbox(entry, tx, ty, entry.getWidth(), entry.getHeight()))
        }
        hitboxes = built

        hoveredEntry = if (draggedEntry != null) draggedEntry else {
            hitboxes.firstOrNull {
                mouseX in it.x..(it.x + it.w) && mouseY in it.y..(it.y + it.h)
            }?.entry
        }

        hitboxes.forEach { hb ->
            val active = hb.entry == hoveredEntry || hb.entry == draggedEntry
            drawHitbox(graphics, hb.x, hb.y, hb.w, hb.h, active)
            if (active) {
                val labelX = hb.x + (hb.w - HudTextRendererUtils.textRenderer.width(hb.entry.name)) / 2
                HudTextRendererUtils.drawText(graphics, hb.entry.name, labelX, hb.y + hb.h + 3, 0xFFFFFFFF.toInt())
            }
        }

        val hint = "Drag to move  •  Scroll to resize  •  Esc to save and exit"
        val hintX = (width - HudTextRendererUtils.textRenderer.width(hint)) / 2
        HudTextRendererUtils.drawText(graphics, hint, hintX, height - 35, 0xFF888888.toInt())

        super.extractRenderState(graphics, mouseX, mouseY, delta)
    }

    private fun drawHitbox(graphics: GuiGraphicsExtractor, x: Int, y: Int, w: Int, h: Int, hovered: Boolean) {
        if (!hovered) return

        graphics.fill(x, y, x + w, y + h, 0x22FFFFFF)

        graphics.fill(x - 1,     y - 1,     x + w + 1, y,         0xFFFFFFFF.toInt()) // top
        graphics.fill(x - 1,     y + h,     x + w + 1, y + h + 1, 0xFFFFFFFF.toInt()) // bottom
        graphics.fill(x - 1,     y - 1,     x,         y + h + 1, 0xFFFFFFFF.toInt()) // left
        graphics.fill(x + w,     y - 1,     x + w + 1, y + h + 1, 0xFFFFFFFF.toInt()) // right
    }

    override fun mouseClicked(event: MouseButtonEvent, bl: Boolean): Boolean {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            val hb = hitboxes.firstOrNull {
                event.x.toInt() in it.x..(it.x + it.w) &&
                        event.y.toInt() in it.y..(it.y + it.h)
            }
            if (hb != null) {
                draggedEntry = hb.entry
                lastDragX = event.x.toInt()
                lastDragY = event.y.toInt()
                return true
            }
        }
        return super.mouseClicked(event, bl)
    }

    override fun mouseDragged(event: MouseButtonEvent, deltaX: Double, deltaY: Double): Boolean {
        val dragged = draggedEntry ?: return super.mouseDragged(event, deltaX, deltaY)

        val currentX = event.x.toInt()
        val currentY = event.y.toInt()
        val dx = currentX - lastDragX
        val dy = currentY - lastDragY
        lastDragX = currentX
        lastDragY = currentY

        dragged.setPosition(dragged.getX() + dx, dragged.getY() + dy, dragged.getScale())
        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            draggedEntry = null
            return true
        }
        return super.mouseReleased(event)
    }

    override fun mouseScrolled(
        mouseX: Double, mouseY: Double,
        scrollX: Double, scrollY: Double
    ): Boolean {
        val hb = hitboxes.firstOrNull {
            mouseX.toInt() in it.x..(it.x + it.w) &&
                    mouseY.toInt() in it.y..(it.y + it.h)
        } ?: return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)

        val entry = hb.entry
        val newScale = (entry.getScale() + scrollY.toFloat() * 0.05f).coerceIn(0.5f, 3.0f)
        entry.setPosition(entry.getX(), entry.getY(), newScale)
        return true
    }

    override fun keyPressed(keyEvent: KeyEvent): Boolean {
        if (keyEvent.isEscape) {
            minecraft.gui.setScreen(previous)
            return true
        }
        return super.keyPressed(keyEvent)
    }

    override fun removed() {
        HudRegistry.isEditing = false
        super.removed()
    }

    override fun extractBackground(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTick: Float) {
        // no background — keep game world visible
    }

    override fun isPauseScreen() = false
}