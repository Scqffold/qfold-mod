package scqffold.qfoldmod.features.dungeons.data

import java.util.Locale

enum class DungeonsClass(val displayName: String) {
    HEALER("Healer"),
    MAGE("Mage"),
    BERSERK("Berserk"),
    ARCHER("Archer"),
    TANK("Tank");

    companion object {
        fun fromRawName(name: String): DungeonsClass? {
            val clean = name.replace("§[0-9a-fk-orxX]".toRegex(), "").trim().lowercase(Locale.ROOT)
            return entries.find { it.displayName.lowercase(Locale.ROOT) == clean }
        }
    }
}