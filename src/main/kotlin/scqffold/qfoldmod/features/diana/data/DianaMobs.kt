package scqffold.qfoldmod.features.diana.data

object DianaMobs {
    val trackedMobs = setOf(
        "Minos Inquisitor",
        "King Minos",
        "Manticore",
        "Sphinx",
        "Minos Champion",
        "Minotaur",
        "Gaia Construct",
        "Harpy",
        "Cretan Bull",
        "Stranded Nymph",
        "Siamese Lynxes",
        "Minos Hunter"
    )

    val rareMobs = setOf(
        "Minos Inquisitor",
        "King Minos",
        "Manticore",
        "Sphinx"
    )

    val mobPrefixes = setOf(
        "Blessed",
        "Stalwart",
        "Venerable",
        "Exalted",
        "Empyrean"
    )

    fun parseDianaMob(name: String): String? {
        return trackedMobs.firstOrNull { mob -> name.contains(mob, ignoreCase = true) }
    }
}