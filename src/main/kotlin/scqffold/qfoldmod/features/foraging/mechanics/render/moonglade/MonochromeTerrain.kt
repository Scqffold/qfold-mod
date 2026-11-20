package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade

import scqffold.qfoldmod.features.foraging.mechanics.render.MonochromeTerrainFeature
import scqffold.qfoldmod.features.foraging.mechanics.render.Render
import scqffold.qfoldmod.features.foraging.mechanics.render.TreeType
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.fig.FigTrees
import scqffold.qfoldmod.features.foraging.mechanics.render.moonglade.mangrove.MangroveTrees
import scqffold.qfoldmod.gui.Feature

object MonochromeTerrain : MonochromeTerrainFeature(
    scope = Render.moongladeMarshScope.child("monochromeTerrain"),
    mode = Render.MOONGLADE_MARSH_MODE,
    islandName = "Moonglade Marsh",
    xMin = -775, xMax = -528,
    zMin = -97, zMax = 110,
) {
    override fun createTrees(): List<TreeType> = listOf(FigTrees, MangroveTrees)

    override fun extraSettings(): List<Feature> = listOf(MegaTree.showMegaTree)

    override fun syncExtra(): Boolean = MegaTree.sync()

    override fun special(tree: TreeType, listed: Boolean, x: Int, y: Int, z: Int): Boolean? {
        if (tree !== MangroveTrees || !MegaTree.inRegion(x, y, z)) return null
        return if (listed) !MegaTree.keep else !tree.keepTrees
    }
}
