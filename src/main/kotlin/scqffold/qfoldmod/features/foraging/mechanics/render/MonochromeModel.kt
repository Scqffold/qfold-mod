package scqffold.qfoldmod.features.foraging.mechanics.render

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter
import net.fabricmc.fabric.api.client.renderer.v1.mesh.ShadeMode
import net.fabricmc.fabric.api.util.TriState
import net.minecraft.client.Minecraft
import net.minecraft.client.model.geom.builders.UVPair
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.chunk.ChunkSectionLayer
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.client.renderer.rendertype.RenderTypes
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.data.AtlasIds
import net.minecraft.resources.Identifier
import net.minecraft.util.RandomSource
import net.minecraft.world.level.EmptyBlockGetter
import net.minecraft.world.level.block.AbstractChestBlock
import net.minecraft.world.level.block.AbstractSkullBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.ButtonBlock
import net.minecraft.world.level.block.FenceGateBlock
import net.minecraft.world.level.block.SignBlock
import net.minecraft.world.level.block.state.BlockState
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Predicate

object Monochrome {
    private val FLAT_SPRITE = Identifier.fromNamespaceAndPath("qfold-mod", "block/monochrome")
    private val FLAT_TEXTURE = Identifier.fromNamespaceAndPath("qfold-mod", "textures/block/monochrome.png")
    val flatEntityRenderType: RenderType by lazy { RenderTypes.entitySolid(FLAT_TEXTURE) }

    fun flatQuads(mc: Minecraft, current: FlatQuads?): FlatQuads {
        val sprite = mc.atlasManager.getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(FLAT_SPRITE)
        return if (current?.sprite === sprite) current else FlatQuads(sprite)
    }

    fun parseColor(hex: String, default: Int): Int {
        val rgb = hex.trim().removePrefix("#").toLongOrNull(16) ?: return default
        return (0xFF000000 or (rgb and 0xFFFFFF)).toInt()
    }

    fun isAlwaysColored(block: Block): Boolean =
        block is SignBlock || block is ButtonBlock || block is FenceGateBlock ||
            block is AbstractSkullBlock || block is AbstractChestBlock<*>

    fun isCollisionless(state: BlockState): Boolean =
        state.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty

    fun isBlockEntityTarget(block: Block): Boolean = block is AbstractSkullBlock || block is AbstractChestBlock<*>
}

class FlatQuads(val sprite: TextureAtlasSprite) {
    private val cache = ConcurrentHashMap<BakedQuad, BakedQuad>()
    private val centerUV = UVPair.pack((sprite.u0 + sprite.u1) / 2f, (sprite.v0 + sprite.v1) / 2f)

    fun convert(quads: List<BakedQuad>): List<BakedQuad> {
        if (quads.isEmpty()) return quads
        return quads.map { quad -> cache.computeIfAbsent(quad, ::flatten) }
    }

    private fun flatten(quad: BakedQuad): BakedQuad {
        val info = quad.materialInfo()
        val flatInfo = BakedQuad.MaterialInfo(
            sprite, ChunkSectionLayer.SOLID, info.itemRenderType(), info.itemGlintRenderType(),
            info.itemGlintSpecialRenderType(), -1, info.shadeDirectionOverride(), info.lightEmission()
        )
        return BakedQuad(
            quad.position0(), quad.position1(), quad.position2(), quad.position3(),
            centerUV, centerUV, centerUV, centerUV,
            quad.direction(), flatInfo
        )
    }
}

class MonochromeModel(
    private val delegate: BlockStateModel,
    private val quads: FlatQuads,
    private val argb: Int,
) : BlockStateModel {
    override fun collectParts(random: RandomSource, output: MutableList<BlockStateModelPart>) {
        val start = output.size
        delegate.collectParts(random, output)
        for (i in start until output.size) output[i] = MonochromePart(output[i], quads, argb)
    }

    override fun particleMaterial(): Material.Baked = delegate.particleMaterial()

    override fun materialFlags(): Int = 0 // opaque, not animated
}

class HiddenModel(private val delegate: BlockStateModel) : BlockStateModel {
    override fun collectParts(random: RandomSource, output: MutableList<BlockStateModelPart>) {}

    override fun particleMaterial(): Material.Baked = delegate.particleMaterial()

    override fun materialFlags(): Int = 0
}

private class MonochromePart(
    private val delegate: BlockStateModelPart,
    private val quads: FlatQuads,
    private val argb: Int,
) : BlockStateModelPart {
    override fun getQuads(direction: Direction?): List<BakedQuad> = quads.convert(delegate.getQuads(direction))

    override fun emitQuads(emitter: QuadEmitter, cullTest: Predicate<Direction?>) {
        val ao = if (useAmbientOcclusion()) TriState.DEFAULT else TriState.FALSE
        for (face in FACES) {
            if (cullTest.test(face)) continue
            for (quad in getQuads(face)) {
                emitter.cullFace(face)
                emitter.fromBakedQuad(quad)
                emitter.ambientOcclusion(ao)
                emitter.shadeMode(ShadeMode.VANILLA)
                emitter.color(argb, argb, argb, argb)
                emitter.emit()
            }
        }
    }

    override fun useAmbientOcclusion(): Boolean = delegate.useAmbientOcclusion()

    override fun particleMaterial(): Material.Baked = delegate.particleMaterial()

    override fun materialFlags(): Int = 0

    private companion object {
        val FACES: Array<Direction?> = arrayOf(*Direction.entries.toTypedArray(), null)
    }
}
