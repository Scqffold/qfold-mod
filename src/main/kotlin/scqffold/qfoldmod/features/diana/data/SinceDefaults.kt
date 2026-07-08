package scqffold.qfoldmod.features.diana.data

object SinceDefaults {
    val rareMobCounts: Map<String, Long> = mapOf(
        "Minos Inquisitor" to 0L,
        "King Minos" to 0L,
        "Sphinx" to 0L,
        "Manticore" to 0L
    )

    val rareDropCounts: Map<String, Long> = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to 0L,
        "SHIMMERING_WOOL" to 0L,
        "MANTI_CORE" to 0L,
        "MINOS_RELIC" to 0L,
        "BRAIN_FOOD" to 0L,
        "DAEDALUS_STICK" to 0L
    )

    val dropSource: Map<String, String> = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to "Minos Inquisitor",
        "SHIMMERING_WOOL" to "King Minos",
        "MANTI_CORE" to "Manticore",
        "MINOS_RELIC" to "Minos Champion",
        "BRAIN_FOOD" to "Sphinx",
        "DAEDALUS_STICK" to "Minotaur"
    )
}