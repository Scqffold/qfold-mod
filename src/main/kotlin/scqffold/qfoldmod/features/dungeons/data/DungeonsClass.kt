package scqffold.qfoldmod.features.dungeons.data

import java.util.Locale

enum class DungeonsClass(val displayName: String, val color: Char) {
    HEALER("Healer", '5'),
    MAGE("Mage",     '9'),
    BERSERK("Berserk", '6'),
    ARCHER("Archer", 'c'),
    TANK("Tank",     'a');

    companion object {
        fun fromRawName(name: String): DungeonsClass? {
            val clean = name.replace("§[0-9a-fk-orxX]".toRegex(), "").trim().lowercase(Locale.ROOT)
            return entries.find { it.displayName.lowercase(Locale.ROOT) == clean }
        }
    }
}