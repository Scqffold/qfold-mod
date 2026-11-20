package scqffold.qfoldmod.features.foraging.mechanics.render.torrhus

import scqffold.qfoldmod.features.foraging.mechanics.render.MonochromeTerrainFeature
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.features.foraging.mechanics.render.TreeType
import scqffold.qfoldmod.features.foraging.mechanics.render.torrhus.helix.HelixTrees

object MonochromeTerrain : MonochromeTerrainFeature(
    scope = Render.torrhusCanyonScope.child("monochromeTerrain"),
    mode = Render.TORRHUS_CANYON_MODE,
    islandName = "Torrhus Canyon",
    xMin = -770, xMax = -499,
    zMin = 127, zMax = 311,
) {
    override fun createTrees(): List<TreeType> = listOf(HelixTrees)
}
