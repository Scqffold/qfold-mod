package scqffold.qfoldmod.api

object SkyblockItems {

    val idToName = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to "Chimera",
        "SHIMMERING_WOOL"               to "Shimmering Wool",
        "MANTI_CORE"                    to "Manti-core",
        "MINOS_RELIC"                   to "Minos Relic",
        "FATEFUL_STINGER"               to "Fateful Stinger",
        "BRAIN_FOOD"                    to "Brain Food",
        "DAEDALUS_STICK"                to "Daedalus Stick",
        "BRAIDED_GRIFFIN_FEATHER"       to "Braided Griffin Feather",
        "GRIFFIN_FEATHER"               to "Griffin Feather",
        "MYTHOS_FRAGMENT"               to "Mythos Fragment",
        "ANTIQUE_REMEDIES"              to "Antique Remedies",
        "CRETAN_URN"                    to "Cretan Urn",
        "CROCHET_TIGER_PLUSHIE"         to "Crochet Tiger Plushie",
        "DWARF_TURTLE_SHELMET"          to "Dwarf Turtle Shelmet",
        "WASHED_UP_SOUVENIR"            to "Washed-Up Souvenir",
        "MYTH_THE_FISH"                 to "Myth the Fish",
        "DYE_MYTHOLOGICAL"              to "Mythological Dye"
    )

    val nameToId = idToName.entries.associate { (k, v) -> v to k }

    val sackNameToIdMap = mapOf(
        "Enchanted Gold Ingot" to "ENCHANTED_GOLD",
        "Ancient Claw" to "ANCIENT_CLAW",
        "Enchanted Ancient Claw" to "ENCHANTED_ANCIENT_CLAW"
    )

    val mobToShard = mapOf(
        "Cretan Bull" to "SHARD_CRETAN_BULL",
        "Harpy" to "SHARD_HARPY",
        "King Minos" to "SHARD_KING_MINOS",
        "Minotaur" to "SHARD_MINOTAUR",
        "Sphinx" to "SHARD_SPHINX"
    )
}