package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade

import it.unimi.dsi.fastutil.longs.LongOpenHashSet
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.QFoldMod
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.foraging.mechanics.render.FlatQuads
import scqffold.qfoldmod.features.foraging.mechanics.render.Monochrome
import scqffold.qfoldmod.features.foraging.mechanics.render.MonochromeModel
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.fig.FigTrees
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.mangrove.MangroveTrees
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.TextSubfeature

object MonochromeTerrain {
    val scope = Render.moongladeMarshScope.child("monochromeTerrain")

    private const val DEFAULT_HEX = "3A3A3A"

    val includeOutside = BoolSubfeature(
        name = "Include outside island",
        description = "Colors all blocks outside the island bounds regardless of type",
        scope = scope,
        key = "includeOutside"
    )

    val colorHex = TextSubfeature(
        name = "Color (hex)",
        description = "RGB hex color for monochrome blocks, e.g. $DEFAULT_HEX",
        scope = scope,
        key = "colorHex",
        default = DEFAULT_HEX
    )

    val showBeacon = BoolSubfeature(
        name = "Show Beacon",
        description = "Keeps beacon blocks in their normal colors",
        scope = scope,
        key = "showBeacon",
        default = true
    )

    val feature = BoolSubfeature(
        name = "Monochrome Terrain",
        description = "Dims non-tree blocks on Moonglade Marsh",
        scope = scope,
        dropdown = listOf(includeOutside, colorHex, showBeacon, MegaTree.showMegaTree, FigTrees.feature, MangroveTrees.feature)
    )

    private const val FIG_RESOURCE = "/assets/qfold-mod/fig_terrain.txt"
    private const val MANGROVE_RESOURCE = "/assets/qfold-mod/mangrove_terrain.txt"
    private const val DEFAULT_ARGB = 0xFF3A3A3A.toInt()

    private const val X_MIN = -775
    private const val X_MAX = -528
    private const val Z_MIN = -97
    private const val Z_MAX = 110

    private data class Settings(
        val grayOutside: Boolean = false,
        val keepBeacon: Boolean = true,
        val keepFigTrees: Boolean = true,
        val keepFigHoney: Boolean = true,
        val keepMangroveTrees: Boolean = true,
        val keepMangroveHoney: Boolean = true,
        val keepMegaTree: Boolean = true,
        val argb: Int = DEFAULT_ARGB,
    )

    @Volatile private var active = false
    @Volatile private var settings = Settings()
    @Volatile private var flatQuads: FlatQuads? = null

    @Volatile private var figTerrain: LongOpenHashSet = loadTerrain(FIG_RESOURCE)
    @Volatile private var mangroveTerrain: LongOpenHashSet = loadTerrain(MANGROVE_RESOURCE)

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { sync(it) }
    }

    private fun sync(mc: Minecraft) {
        val newActive = Render.feature.value && feature.value && LocationUtils.mode == Render.MOONGLADE_MARSH_MODE
        val newSettings = Settings(
            grayOutside = includeOutside.value,
            keepBeacon = showBeacon.value,
            keepFigTrees = FigTrees.showFigTrees.value,
            keepFigHoney = FigTrees.showHoneyTrees.value,
            keepMangroveTrees = MangroveTrees.showMangroveTrees.value,
            keepMangroveHoney = MangroveTrees.showHoneyTrees.value,
            keepMegaTree = MegaTree.showMegaTree.value,
            argb = Monochrome.parseColor(colorHex.value, DEFAULT_ARGB),
        )

        var spriteChanged = false
        if (newActive) {
            val quads = Monochrome.flatQuads(mc, flatQuads)
            spriteChanged = quads !== flatQuads
            flatQuads = quads
        }

        val needsRemesh = newActive != active || (newActive && (newSettings != settings || spriteChanged))
        active = newActive
        settings = newSettings
        if (needsRemesh) mc.levelExtractor.allChanged()
    }

    @JvmStatic
    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (!shouldGray(state, x, y, z)) return model
        val quads = flatQuads ?: return model
        return MonochromeModel(model, quads, settings.argb)
    }

    fun blockEntityColor(pos: BlockPos): Int {
        if (!active) return 0
        val state = Minecraft.getInstance().level?.getBlockState(pos) ?: return 0
        if (!Monochrome.isBlockEntityTarget(state.block)) return 0
        return if (shouldGray(state, pos.x, pos.y, pos.z)) settings.argb else 0
    }

    private fun shouldGray(state: BlockState, x: Int, y: Int, z: Int): Boolean {
        if (!active) return false
        val s = settings
        val block = state.block
        if (block is LiquidBlock) return false
        if (s.keepBeacon && block === Blocks.BEACON) return false
        if (!Monochrome.isAlwaysColored(block) && Monochrome.isCollisionless(state)) return false
        if (x !in X_MIN..X_MAX || z < Z_MIN || z > Z_MAX) return s.grayOutside
        if (FigTrees.isHoneyBlock(state, x, y, z)) return !s.keepFigHoney
        if (MangroveTrees.isHoneyBlock(state, x, y, z)) return !s.keepMangroveHoney
        val isFig = block in FigTrees.BLOCKS
        if (!isFig && block !in MangroveTrees.BLOCKS) return true
        if (y < 0) return true
        val listed = (if (isFig) figTerrain else mangroveTerrain).contains(BlockPos.asLong(x, y, z))
        if (!isFig && MegaTree.inRegion(x, y, z)) return if (listed) !s.keepMegaTree else !s.keepMangroveTrees
        if (listed) return true
        return !(if (isFig) s.keepFigTrees else s.keepMangroveTrees)
    }

    private fun loadTerrain(resource: String): LongOpenHashSet {
        val set = LongOpenHashSet()
        val stream = MonochromeTerrain::class.java.getResourceAsStream(resource)
        if (stream == null) {
            QFoldMod.logger.warn("Moonglade Monochrome Terrain: missing $resource")
            return set
        }
        stream.bufferedReader().useLines { lines ->
            lines.forEachIndexed { i, line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty()) return@forEachIndexed
                val parts = trimmed.split(Regex("\\s+")).mapNotNull { it.toIntOrNull() }
                if (parts.size == 3) set.add(BlockPos.asLong(parts[0], parts[1], parts[2]))
                else QFoldMod.logger.warn("Moonglade Monochrome Terrain: bad line ${i + 1} in $resource: '$line'")
            }
        }
        return set
    }
}
