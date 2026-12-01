package scqffold.qfoldmod.features.diana.data

object DianaDrops {

    val idToName = mapOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1" to "Chimera",
        "SHIMMERING_WOOL"               to "Shimmering Wool",
        "CROWN_OF_GREED"                to "Crown of Greed",
        "MANTI_CORE"                    to "Manti-core",
        "MINOS_RELIC"                   to "Minos Relic",
        "FATEFUL_STINGER"               to "Fateful Stinger",
        "ENCHANTMENT_LOOTING_NEW_7"     to "Looting 7",
        "BRAIN_FOOD"                    to "Brain Food",
        "DAEDALUS_STICK"                to "Daedalus Stick",
        "BRAIDED_GRIFFIN_FEATHER"       to "Braided Griffin Feather",
        "GRIFFIN_FEATHER"               to "Griffin Feather",
        "MYTHOS_FRAGMENT"               to "Mythos Fragment",
        "ANTIQUE_REMEDIES"              to "Antique Remedies",
        "CRETAN_URN"                    to "Cretan Urn",
        "CROCHET_TIGER_PLUSHIE"         to "Crochet Tiger Plushie",
        "DWARF_TURTLE_SHELMET"          to "Dwarf Turtle Shelmet",
        "WASHED_UP_SOUVENIR"            to "Washed-up Souvenir",
        "HILT_OF_REVELATIONS"           to "Hilt of Revelations",
        "MYTH_THE_FISH"                 to "Myth the Fish",
        "DYE_MYTHOLOGICAL"              to "Mythological Dye"
    )

    val nameToId = idToName.entries.associate { (k, v) -> v to k }

    val bookNameToId = mapOf(
        "Enchanted Book (Chimera I)" to "ENCHANTMENT_ULTIMATE_CHIMERA_1",
        "Enchanted Book (Looting VII)" to "ENCHANTMENT_LOOTING_NEW_7"
    )

    val sackNameToIdMap = mapOf(
        "Enchanted Gold Ingot" to "ENCHANTED_GOLD",
        "Ancient Claw" to "ANCIENT_CLAW",
        "Enchanted Ancient Claw" to "ENCHANTED_ANCIENT_CLAW"
    )

    val mobToShard = mapOf(
        "Cretan Bull" to "SHARD_CRETAN_BULL",
        "Harpy" to "SHARD_HARPY",
        "Minotaur" to "SHARD_MINOTAUR",
        "Sphinx" to "SHARD_SPHINX",
        "King Minos" to "SHARD_KING_MINOS"
    )

    val npcPrices = mapOf(
        "ANTIQUE_REMEDIES" to 250_000.0,
        "CRETAN_URN" to 250_000.0,
        "CROCHET_TIGER_PLUSHIE" to 250_000.0,
        "DWARF_TURTLE_SHELMET" to 250_000.0,
        "WASHED_UP_SOUVENIR" to 250_000.0,
        "HILT_OF_REVELATIONS" to 150_000.0
    )

    val bazaarItems = setOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1",
        "FATEFUL_STINGER",
        "ENCHANTMENT_LOOTING_NEW_7",
        "BRAIN_FOOD",
        "DAEDALUS_STICK",
        "BRAIDED_GRIFFIN_FEATHER",
        "GRIFFIN_FEATHER",
        "MYTHOS_FRAGMENT",
        "SHARD_CRETAN_BULL",
        "SHARD_HARPY",
        "SHARD_MINOTAUR",
        "SHARD_SPHINX",
        "SHARD_KING_MINOS",
        "ENCHANTED_GOLD",
        "ANCIENT_CLAW",
        "ENCHANTED_ANCIENT_CLAW"
    )

    val auctionItems = setOf(
        "SHIMMERING_WOOL",
        "MANTI_CORE",
        "MINOS_RELIC",
        "CROWN_OF_GREED",
        "MYTH_THE_FISH",
        "DYE_MYTHOLOGICAL"
    )

    val petItems = setOf(
        "ANTIQUE_REMEDIES",
        "CRETAN_URN",
        "CROCHET_TIGER_PLUSHIE",
        "DWARF_TURTLE_SHELMET",
        "WASHED_UP_SOUVENIR"
    )

    val sackItems = setOf(
        "ENCHANTED_GOLD",
        "ANCIENT_CLAW",
        "ENCHANTED_ANCIENT_CLAW"
    )

    val shards = setOf(
        "SHARD_CRETAN_BULL",
        "SHARD_HARPY",
        "SHARD_MINOTAUR",
        "SHARD_SPHINX",
        "SHARD_KING_MINOS"
    )

    val rareDrops = setOf(
        "SHIMMERING_WOOL",
        "MANTI_CORE",
        "MINOS_RELIC",
        "FATEFUL_STINGER",
        "ENCHANTMENT_LOOTING_NEW_7",
        "BRAIN_FOOD",
        "DAEDALUS_STICK",
        "ANTIQUE_REMEDIES",
        "CRETAN_URN",
        "CROCHET_TIGER_PLUSHIE",
        "DWARF_TURTLE_SHELMET",
        "WASHED_UP_SOUVENIR",
        "ENCHANTMENT_ULTIMATE_CHIMERA_1",
        "HILT_OF_REVELATIONS",
        "CROWN_OF_GREED"
    )

    val treasures = setOf(
        "BRAIDED_GRIFFIN_FEATHER",
        "GRIFFIN_FEATHER",
        "MYTHOS_FRAGMENT"
    )
}