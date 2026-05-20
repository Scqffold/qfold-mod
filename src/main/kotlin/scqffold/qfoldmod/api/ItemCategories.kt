package scqffold.qfoldmod.api

object ItemCategories {

    val bazaarItems = setOf(
        "ENCHANTMENT_ULTIMATE_CHIMERA_1",
        "FATEFUL_STINGER",
        "BRAIN_FOOD",
        "DAEDALUS_STICK",
        "BRAIDED_GRIFFIN_FEATHER",
        "GRIFFIN_FEATHER",
        "MYTHOS_FRAGMENT",
        "ENCHANTED_GOLD",
        "ANCIENT_CLAW",
        "ENCHANTED_ANCIENT_CLAW"
    )

    val auctionItems = setOf(
        "SHIMMERING_WOOL",
        "MANTI_CORE",
        "MINOS_RELIC",
        "DWARF_TURTLE_SHELMET",
        "ANTIQUE_REMEDIES",
        "CROCHET_TIGER_PLUSHIE",
        "WASHED_UP_SOUVENIR",
        "MYTH_THE_FISH",
        "MYTHOLOGICAL_DYE"
    )

    val sackNameToIdMap = mapOf(
        "Enchanted Gold Ingot" to "ENCHANTED_GOLD",
        "Ancient Claw" to "ANCIENT_CLAW",
        "Enchanted Ancient Claw" to "ENCHANTED_ANCIENT_CLAW"
    )

    fun isBazaar(skyblockId: String) = skyblockId in bazaarItems
    fun isAuction(skyblockId: String) = skyblockId in auctionItems
}