package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade

import scqffold.qfoldmod.features.foraging.mechanics.render.Region
import scqffold.qfoldmod.gui.BoolSubfeature

object MegaTree {
    val showMegaTree = BoolSubfeature(
        name = "Show Mega Tree",
        description = "Keeps the unbreakable mega mangrove tree in its normal colors",
        scope = MonochromeTerrain.scope,
        key = "showMegaTree",
        default = true
    )

    private val REGIONS: List<Region> = listOf(
        Region.of(-670, -627, 88, 124, -15, 29),
    )

    @Volatile var keep = true
        private set

    fun sync(): Boolean {
        val newKeep = showMegaTree.value
        val changed = newKeep != keep
        keep = newKeep
        return changed
    }

    fun inRegion(x: Int, y: Int, z: Int): Boolean = REGIONS.any { it.contains(x, y, z) }
}
