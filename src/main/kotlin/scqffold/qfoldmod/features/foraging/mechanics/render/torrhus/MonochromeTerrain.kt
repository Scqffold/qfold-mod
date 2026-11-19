package scqffold.qfoldmod.features.foraging.mechanics.render.torrhus

import it.unimi.dsi.fastutil.ints.IntOpenHashSet
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.core.BlockPos
import net.minecraft.data.AtlasIds
import net.minecraft.resources.Identifier
import net.minecraft.world.level.EmptyBlockGetter
import net.minecraft.world.level.block.AbstractChestBlock
import net.minecraft.world.level.block.AbstractSkullBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.ButtonBlock
import net.minecraft.world.level.block.FenceGateBlock
import net.minecraft.world.level.block.LiquidBlock
import net.minecraft.world.level.block.SignBlock
import net.minecraft.world.level.block.state.BlockState
import scqffold.qfoldmod.QFoldMod
import scqffold.qfoldmod.features.foraging.mechanics.render.FlatQuads
import scqffold.qfoldmod.features.foraging.mechanics.render.MonochromeModel
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.gui.BoolSubfeature
import scqffold.qfoldmod.gui.TextSubfeature

object MonochromeTerrain {
    private val scope = Render.torrhusCanyonScope.child("monochromeTerrain")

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

    val showHoneyTrees = BoolSubfeature(
        name = "Show Honey Trees",
        description = "Keeps the unbreakable honey trees in their normal colors",
        scope = scope,
        key = "showHoneyTrees",
        default = true
    )

    val feature = BoolSubfeature(
        name = "Monochrome Terrain",
        description = "Dims non-tree blocks on the Helix island",
        scope = scope,
        dropdown = listOf(includeOutside, colorHex, showBeacon, showHoneyTrees)
    )

    private const val TERRAIN_RESOURCE = "/assets/qfold-mod/helix_terrain.txt"
    private const val DEFAULT_ARGB = 0xFF3A3A3A.toInt()

    private val FLAT_SPRITE = Identifier.fromNamespaceAndPath("qfold-mod", "block/monochrome")
    private val FLAT_TEXTURE = Identifier.fromNamespaceAndPath("qfold-mod", "textures/block/monochrome.png")
    private val flatEntityRenderType: RenderType by lazy { RenderTypes.entitySolid(FLAT_TEXTURE) }

    private const val X_MIN = -770
    private const val X_MAX = -499
    private const val Z_MIN = 127
    private const val Z_MAX = 311
    private const val X_SIZE = X_MAX - X_MIN + 1 // 272
    private const val Z_SIZE = Z_MAX - Z_MIN + 1 // 185

    private val TREE_BLOCKS: Set<Block> = setOf(
        Blocks.STRIPPED_BIRCH_WOOD,
        Blocks.STRIPPED_MANGROVE_WOOD,
        Blocks.OAK_LEAVES,
    )

    @Volatile private var active = false
    @Volatile private var grayOutside = false
    @Volatile private var keepBeacon = true
    @Volatile private var keepHoneyTrees = true
    @Volatile private var argb = DEFAULT_ARGB
    @Volatile private var flatQuads: FlatQuads? = null

    @Volatile private var terrain: IntOpenHashSet = loadTerrain()

    fun init() {
        ClientTickEvents.END_CLIENT_TICK.register { sync(it) }
    }

    private fun sync(mc: Minecraft) {
        val newActive = Render.feature.value && feature.value && LocationUtils.mode == Render.TORRHUS_CANYON_MODE
        val newGrayOutside = includeOutside.value
        val newKeepBeacon = showBeacon.value
        val newKeepHoneyTrees = showHoneyTrees.value
        val newArgb = parseColor(colorHex.value)

        var spriteChanged = false
        if (newActive) {
            val sprite = mc.atlasManager.getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(FLAT_SPRITE)
            if (flatQuads?.sprite !== sprite) {
                flatQuads = FlatQuads(sprite)
                spriteChanged = true
            }
        }

        val needsRemesh = newActive != active ||
            (newActive && (newGrayOutside != grayOutside || newKeepBeacon != keepBeacon ||
                newKeepHoneyTrees != keepHoneyTrees || newArgb != argb || spriteChanged))
        active = newActive
        grayOutside = newGrayOutside
        keepBeacon = newKeepBeacon
        keepHoneyTrees = newKeepHoneyTrees
        argb = newArgb
        if (needsRemesh) mc.levelExtractor.allChanged()
    }

    private fun parseColor(hex: String): Int {
        val rgb = hex.trim().removePrefix("#").toLongOrNull(16) ?: return DEFAULT_ARGB
        return (0xFF000000 or (rgb and 0xFFFFFF)).toInt()
    }

    @JvmStatic
    fun wrapModel(state: BlockState, x: Int, y: Int, z: Int, model: BlockStateModel): BlockStateModel {
        if (!shouldGray(state, x, y, z)) return model
        val quads = flatQuads ?: return model
        return MonochromeModel(model, quads, argb)
    }

    @JvmStatic
    fun blockEntityColor(pos: BlockPos): Int {
        if (!active) return 0
        val state = Minecraft.getInstance().level?.getBlockState(pos) ?: return 0
        val block = state.block
        if (block !is AbstractSkullBlock && block !is AbstractChestBlock<*>) return 0
        return if (shouldGray(state, pos.x, pos.y, pos.z)) argb else 0
    }

    @JvmStatic
    fun flatEntityRenderType(): RenderType = flatEntityRenderType

    private fun shouldGray(state: BlockState, x: Int, y: Int, z: Int): Boolean {
        if (!active) return false
        val block = state.block
        if (block is LiquidBlock) return false
        if (keepBeacon && block === Blocks.BEACON) return false
        if (!isAlwaysColored(block) && state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty) return false
        if (x !in X_MIN..X_MAX || z < Z_MIN || z > Z_MAX) return grayOutside
        // Honey trees are decided by type + region alone; they never reach the terrain-set lookup.
        if (HoneyTrees.isHoneyBlock(state, x, y, z)) return !keepHoneyTrees
        if (block !in TREE_BLOCKS) return true
        if (y < 0) return true
        return terrain.contains(pack(x, y, z))
    }

    fun isAlwaysColored(block: Block): Boolean =
        block is SignBlock || block is ButtonBlock || block is FenceGateBlock ||
            block is AbstractSkullBlock || block is AbstractChestBlock<*>

    private fun pack(x: Int, y: Int, z: Int): Int = (y * X_SIZE + (x - X_MIN)) * Z_SIZE + (z - Z_MIN)

    private fun loadTerrain(): IntOpenHashSet {
        val set = IntOpenHashSet()
        val stream = MonochromeTerrain::class.java.getResourceAsStream(TERRAIN_RESOURCE)
        if (stream == null) {
            QFoldMod.logger.warn("Monochrome Terrain: missing $TERRAIN_RESOURCE")
            return set
        }
        stream.bufferedReader().useLines { lines ->
            lines.forEachIndexed { i, line ->
                val trimmed = line.trim()
                if (trimmed.isEmpty()) return@forEachIndexed
                val parts = trimmed.split(Regex("\\s+")).mapNotNull { it.toIntOrNull() }
                if (parts.size == 3) set.add(pack(parts[0], parts[1], parts[2]))
                else QFoldMod.logger.warn("Monochrome Terrain: bad line ${i + 1}: '$line'")
            }
        }
        return set
    }
}
