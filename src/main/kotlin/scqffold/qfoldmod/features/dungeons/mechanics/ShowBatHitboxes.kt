package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ambient.Bat
import scqffold.qfoldmod.core.events.WorldRenderEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.EntityRenderHooks
import scqffold.qfoldmod.core.utils.minecraft.WaypointStyle
import scqffold.qfoldmod.core.utils.minecraft.WaypointUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.ColorSetting
import scqffold.qfoldmod.gui.DropdownSetting
import scqffold.qfoldmod.gui.MainSetting

object ShowBatHitboxes : Feature() {
    private val scope = DungeonsFeatures.scope.child("showBatHitboxes")

    private const val FILLED = "Filled"
    private const val OUTLINE = "Outline"
    private const val FILLED_OUTLINE = "Filled Outline"

    private val waypointType = DropdownSetting(
        name = "Waypoint type",
        scope = scope,
        key = "waypointType",
        options = listOf(FILLED, OUTLINE, FILLED_OUTLINE),
        fitWidthToOptions = true
    )

    private val color = ColorSetting(
        name = "Color",
        scope = scope,
        key = "color",
        default = "00FF00"
    )

    private val hideBat = BoolSetting(
        name = "Hide bat",
        scope = scope,
        key = "hideEntity"
    )

    override val setting = MainSetting(
        name = "Show Bat Hitboxes",
        scope = scope,
        dropdown = listOf(waypointType, color, hideBat)
    )

    private const val VANILLA_BAT_MAX_HEALTH = 6.0f

    override fun onStart() {
        track(onEvent<WorldRenderEvent> { if (active) render(it.partialTick) })
        track(EntityRenderHooks.hideEntity.add { entity ->
            active && isSecretBat(entity) && hideBat.value && LocationUtils.mode == "dungeon"
        })
    }

    private fun render(partialTick: Float) {
        if (LocationUtils.mode != "dungeon") return
        val level = Minecraft.getInstance().level ?: return
        val (style, opacity) = when (waypointType.value) {
            OUTLINE -> WaypointStyle.OUTLINE to 1.0f
            FILLED_OUTLINE -> WaypointStyle.FILLED_OUTLINE to 0.5f
            else -> WaypointStyle.FILLED to 1.0f
        }
        val rgb = color.rgb

        for (entity in level.entitiesForRendering()) {
            if (!isSecretBat(entity)) continue
            WaypointUtils.drawWaypoint(
                WaypointUtils.entityCoordsOf(entity, partialTick),
                WaypointUtils.entityHitboxOf(entity),
                rgb,
                style,
                opacity,
                depthCheck = true
            )
        }
    }

    private fun isSecretBat(entity: Entity): Boolean =
        entity is Bat && entity.isAlive && entity.maxHealth != VANILLA_BAT_MAX_HEALTH
}
