package scqffold.qfoldmod.features.foraging.mechanics.render

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.core.BlockPos
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.config.ConfigScope
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.Feature
import scqffold.qfoldmod.gui.TextSubfeature

abstract class MonochromeTerrainFeature(
    val scope: ConfigScope,
    val mode: String,
    private val islandName: String,
    val xMin: Int, val xMax: Int,
    val zMin: Int, val zMax: Int,
) {
    val includeOutside = BoolSubfeature(
        name = "Include outside island",
        description = "Colors all blocks outside the island bounds regardless of type",
        scope = scope,
        key = "includeOutside"
    )

    val colorHex = TextSubfeature(
        name = "Color",
        description = "RGB hex color for monochrome blocks",
        scope = scope,
        key = "colorHex",
        default = DEFAULT_HEX
    )

    val showBeacon = BoolSubfeature(
        name = "Show Beacon",
        description = "Keeps beacon normal",
        scope = scope,
        key = "showBeacon",
        default = true
    )

    val feature: BoolSubfeature by lazy {
        BoolSubfeature(
            name = "Monochrome Terrain",
            description = "Dims non-tree blocks on $islandName",
            scope = scope,
            dropdown = listOf(colorHex) + trees.map { it.feature } + listOf(includeOutside, showBeacon) + extraSettings()
        )
    }

    val trees: List<TreeType> by lazy { createTrees() }

    protected abstract fun createTrees(): List<TreeType>

    protected open fun extraSettings(): List<Feature> = emptyList()

    protected open fun syncExtra(): Boolean = false

    protected open fun special(tree: TreeType, listed: Boolean, x: Int, y: Int, z: Int): Boolean? = null

    private data class Common(val grayOutside: Boolean, val keepBeacon: Boolean, val argb: Int)

    @Volatile private var active = false
    @Volatile private var common = Common(grayOutside = false, keepBeacon = true, argb = DEFAULT_ARGB)
    @Volatile private var flatQuads: FlatQuads? = null

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { sync(it) }
    }

    private fun sync(mc: Minecraft) {
        val newActive = Render.feature.value && feature.value && LocationUtils.mode == mode
        val newCommon = Common(
            grayOutside = includeOutside.value,
            keepBeacon = showBeacon.value,
            argb = Monochrome.parseColor(colorHex.value, DEFAULT_ARGB),
        )
        var changed = newCommon != common
        common = newCommon
        for (tree in trees) if (tree.sync()) changed = true
        if (syncExtra()) changed = true

        if (newActive) {
            val quads = Monochrome.flatQuads(mc, flatQuads)
            if (quads !== flatQuads) changed = true
            flatQuads = quads
        }

        val needsRemesh = newActive != active || (newActive && changed)
        active = newActive
        if (needsRemesh) mc.levelExtractor.allChanged()
    }

    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (!shouldGray(state, x, y, z)) return model
        val quads = flatQuads ?: return model
        return MonochromeModel(model, quads, common.argb)
    }

    fun blockEntityColor(pos: BlockPos): Int {
        if (!active) return 0
        val state = Minecraft.getInstance().level?.getBlockState(pos) ?: return 0
        if (!Monochrome.isBlockEntityTarget(state.block)) return 0
        return if (shouldGray(state, pos.x, pos.y, pos.z)) common.argb else 0
    }

    fun inBounds(x: Int, z: Int): Boolean = x in xMin..xMax && z in zMin..zMax

    fun treeOf(block: Block): TreeType? = trees.firstOrNull { block in it.blocks }

    fun isHoneyBlock(state: BlockState, x: Int, y: Int, z: Int): Boolean =
        trees.any { it.isHoneyBlock(state, x, y, z) }

    private fun shouldGray(state: BlockState, x: Int, y: Int, z: Int): Boolean {
        if (!active) return false
        val c = common
        val block = state.block
        if (block is LiquidBlock) return false
        if (c.keepBeacon && block === Blocks.BEACON) return false
        if (!Monochrome.isAlwaysColored(block) && Monochrome.isCollisionless(state)) return false
        if (!inBounds(x, z)) return c.grayOutside
        for (tree in trees) if (tree.isHoneyBlock(state, x, y, z)) return !tree.keepHoney
        val tree = treeOf(block) ?: return true
        if (y < 0) return true
        val listed = tree.terrain.contains(BlockPos.asLong(x, y, z))
        special(tree, listed, x, y, z)?.let { return it }
        return listed || !tree.keepTrees
    }

    private companion object {
        const val DEFAULT_HEX = "3A3A3A"
        const val DEFAULT_ARGB = 0xFF3A3A3A.toInt()
    }
}
