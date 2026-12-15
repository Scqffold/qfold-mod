package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.core.events.WorldRenderEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.minecraft.WaypointStyle
import scqffold.qfoldmod.core.utils.minecraft.WaypointUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockData
import scqffold.qfoldmod.core.utils.skyblock.SkyblockItemUtils.skyblockId
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.MainSetting

object HighlightItemDrops : Feature() {
    private val scope = DungeonsFeatures.scope.child("highlightItemDrops")

    override val setting = MainSetting(
        name = "Highlight Item Drops",
        description = "Highlights dropped secret items in dungeons: green in pickup range, red out of range",
        scope = scope
    )

    private const val IN_RANGE_COLOR = 0x00FF00
    private const val OUT_OF_RANGE_COLOR = 0xFF0000
    private const val OPACITY = 1.0f

    private val secretItemIds = setOf(
        "CANDYCOMB",
        "DEFUSE_KIT",
        "DUNGEON_DECOY",
        "DUNGEON_CHEST_KEY",
        "DUNGEON_TRAP",
        "DYE_SECRET",
        "INFLATABLE_JERRY",
        "REVIVE_STONE",
        "SPIRIT_LEAP",
        "TRAINING_WEIGHTS",
        "TREASURE_TALISMAN",
    )

    override fun onStart() {
        track(onEvent<WorldRenderEvent> { if (active) render(it.partialTick) })
    }

    private fun render(partialTick: Float) {
        if (LocationUtils.mode != "dungeon") return
        val mc = Minecraft.getInstance()
        val level = mc.level ?: return
        val player = mc.player ?: return

        val range = 3.0
        val pickupArea = player.boundingBox.inflate(range, 0.5 * range, range)

        for (entity in level.entitiesForRendering()) {
            if (entity !is ItemEntity || !isSecretItem(entity.item)) continue
            val color = if (pickupArea.intersects(entity.boundingBox)) IN_RANGE_COLOR else OUT_OF_RANGE_COLOR
            WaypointUtils.drawWaypoint(
                WaypointUtils.entityCoordsOf(entity, partialTick),
                WaypointUtils.entityHitboxOf(entity),
                color,
                WaypointStyle.FILLED,
                OPACITY,
                depthCheck = false
            )
        }
    }

    private fun isSecretItem(stack: ItemStack): Boolean {
        val id = stack.skyblockId
        if (id in secretItemIds) return true
        return id == "POTION" && stack.skyblockData<String>("potion") == "healing"
    }
}
