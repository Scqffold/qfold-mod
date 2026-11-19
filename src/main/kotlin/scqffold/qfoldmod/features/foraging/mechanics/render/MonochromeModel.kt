package scqffold.qfoldmod.features.foraging.mechanics.render

import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter
import net.fabricmc.fabric.api.client.renderer.v1.mesh.ShadeMode
import net.fabricmc.fabric.api.util.TriState
import net.minecraft.client.model.geom.builders.UVPair
import net.minecraft.client.renderer.block.dispatch.BlockStateModel
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart
import net.minecraft.client.renderer.chunk.ChunkSectionLayer
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.client.resources.model.geometry.BakedQuad
import net.minecraft.client.resources.model.sprite.Material
import net.minecraft.core.Direction
import net.minecraft.util.RandomSource
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Predicate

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
            sprite, ChunkSectionLayer.SOLID, info.itemRenderType(), -1, info.shade(), info.lightEmission()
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
