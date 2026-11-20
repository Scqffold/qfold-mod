package scqffold.qfoldmod.features.foraging.mechanics.render

class Region private constructor(
    val minX: Int, val maxX: Int,
    val minY: Int, val maxY: Int,
    val minZ: Int, val maxZ: Int,
) {
    fun contains(x: Int, y: Int, z: Int): Boolean =
        x in minX..maxX && y in minY..maxY && z in minZ..maxZ

    companion object {
        fun of(x1: Int, x2: Int, y1: Int, y2: Int, z1: Int, z2: Int) = Region(
            minOf(x1, x2), maxOf(x1, x2),
            minOf(y1, y2), maxOf(y1, y2),
            minOf(z1, z2), maxOf(z1, z2),
        )
    }
}
