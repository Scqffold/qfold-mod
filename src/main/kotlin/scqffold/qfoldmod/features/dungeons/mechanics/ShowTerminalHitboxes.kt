package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.phys.EntityHitResult
import scqffold.qfoldmod.core.events.WorldRenderEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.EntityRenderHooks
import scqffold.qfoldmod.core.utils.minecraft.WaypointStyle
import scqffold.qfoldmod.core.utils.minecraft.WaypointUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object ShowTerminalHitboxes : Feature() {
    private val scope = DungeonsFeatures.scope.child("showTerminalHitboxes")

    private val hideNametags = BoolSetting(
        name = "Hide Nametags",
        scope = scope,
        key = "hideNametags"
    )

    override val setting = MainSetting(
        name = "Show Terminal Hitboxes",
        scope = scope,
        dropdown = listOf(hideNametags)
    )

    private const val GREEN = 0x00FF00
    private const val RED = 0xFF0000

    private const val TERMINAL_NAME = "Inactive Terminal"
    private const val CLICK_HERE_NAME = "CLICK HERE"

    override fun onStart() {
        track(onEvent<WorldRenderEvent> { if (active) render(it.partialTick) })
        track(EntityRenderHooks.hideEntity.add { entity ->
            active && hideNametags.value && DungeonUtils.phase == 3 && entity is ArmorStand &&
                strippedName(entity).let { it == TERMINAL_NAME || it == CLICK_HERE_NAME }
        })
    }

    private fun render(partialTick: Float) {
        if (DungeonUtils.phase != 3) return
        val mc = Minecraft.getInstance()
        val level = mc.level ?: return
        val target = (mc.hitResult as? EntityHitResult)?.entity

        for (entity in level.entitiesForRendering()) {
            if (entity !is ArmorStand || !isTerminalStand(entity)) continue
            WaypointUtils.drawWaypoint(
                WaypointUtils.entityCoordsOf(entity, partialTick),
                WaypointUtils.entityHitboxOf(entity),
                if (entity == target) GREEN else RED,
                WaypointStyle.FILLED,
                1.0f,
                depthCheck = true
            )
        }
    }

    private fun isTerminalStand(stand: ArmorStand): Boolean = strippedName(stand) == TERMINAL_NAME

    private fun strippedName(stand: ArmorStand): String? =
        stand.customName?.let { TextFormatUtils.strip(it.string).trim() }
}
