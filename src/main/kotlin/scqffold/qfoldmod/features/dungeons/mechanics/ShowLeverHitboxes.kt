package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.world.level.block.LeverBlock
import net.minecraft.world.level.chunk.status.ChunkStatus
import scqffold.qfoldmod.core.events.ClientTickEvent
import scqffold.qfoldmod.core.events.WorldRenderEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.minecraft.WaypointStyle
import scqffold.qfoldmod.core.utils.minecraft.WaypointUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.ColorSetting
import scqffold.qfoldmod.gui.DropdownSetting
import scqffold.qfoldmod.gui.MainSetting

object ShowLeverHitboxes : Feature() {
    private val scope = DungeonsFeatures.scope.child("showLeverHitboxes")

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

    override val setting = MainSetting(
        name = "Show Lever Hitboxes",
        description = "Draws the hitbox of every lever in dungeons",
        scope = scope,
        dropdown = listOf(waypointType, color)
    )

    private const val SCAN_INTERVAL_TICKS = 20

    private var levers: List<BlockPos> = emptyList()
    private var ticksUntilScan = 0

    override fun onStart() {
        track(onEvent<ClientTickEvent> { if (active) tick() })
        track(onEvent<WorldRenderEvent> { if (active) render() })
    }

    override fun onStop() {
        levers = emptyList()
        ticksUntilScan = 0
    }

    private fun tick() {
        if (LocationUtils.mode != "dungeon") {
            levers = emptyList()
            ticksUntilScan = 0
            return
        }
        if (--ticksUntilScan > 0) return
        ticksUntilScan = SCAN_INTERVAL_TICKS
        levers = scanLevers()
    }

    private fun scanLevers(): List<BlockPos> {
        val mc = Minecraft.getInstance()
        val level = mc.level ?: return emptyList()
        val player = mc.player ?: return emptyList()
        val radius = mc.options.effectiveRenderDistance
        val centerX = SectionPos.blockToSectionCoord(player.blockX)
        val centerZ = SectionPos.blockToSectionCoord(player.blockZ)
        val found = mutableListOf<BlockPos>()

        for (cx in centerX - radius..centerX + radius) for (cz in centerZ - radius..centerZ + radius) {
            val chunk = level.chunkSource.getChunk(cx, cz, ChunkStatus.FULL, false) ?: continue
            chunk.sections.forEachIndexed { index, section ->
                if (section.hasOnlyAir() || !section.maybeHas { it.block is LeverBlock }) return@forEachIndexed
                val baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index))
                for (y in 0..15) for (z in 0..15) for (x in 0..15) {
                    if (section.getBlockState(x, y, z).block is LeverBlock) {
                        found += BlockPos(SectionPos.sectionToBlockCoord(cx) + x, baseY + y, SectionPos.sectionToBlockCoord(cz) + z)
                    }
                }
            }
        }
        return found
    }

    private fun render() {
        if (levers.isEmpty()) return
        val level = Minecraft.getInstance().level ?: return
        val (style, opacity) = when (waypointType.value) {
            OUTLINE -> WaypointStyle.OUTLINE to 1.0f
            FILLED_OUTLINE -> WaypointStyle.FILLED_OUTLINE to 0.5f
            else -> WaypointStyle.FILLED to 1.0f
        }
        val rgb = color.rgb

        for (pos in levers) {
            val state = level.getBlockState(pos)
            if (state.block !is LeverBlock) continue
            for (box in state.getShape(level, pos).toAabbs()) {
                val worldBox = box.move(pos)
                WaypointUtils.drawWaypoint(
                    Triple(worldBox.center.x, worldBox.center.y, worldBox.center.z),
                    Triple(worldBox.xsize, worldBox.ysize, worldBox.zsize),
                    rgb,
                    style,
                    opacity,
                    depthCheck = true
                )
            }
        }
    }
}
