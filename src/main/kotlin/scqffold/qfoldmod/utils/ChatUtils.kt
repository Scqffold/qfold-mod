package scqffold.qfoldmod.utils

import net.minecraft.network.chat.Component
import scqffold.qfoldmod.QFoldMod.mc

object ChatUtils {

    // RARE DROP! Minos Relic (+346 ✯ Magic Find)
    private val rareDrop = Regex("""^RARE DROP! (.+?)(?:\s+\(\+(\d+) ✯ Magic Find\))?$""")

    // Oi! You dug out a Stranded Nymph!
    // RARE DROP! You dug out a Griffin Feather!
    private val dugOut = Regex("""^(.+?)! You dug out a (.+?)!$""")

    data class RareDropResult(val item: String, val magicFind: Int)
    data class DugOutResult(val mob: String, val isTreasure: Boolean)

    fun parseRareDrop(message: String): RareDropResult? {
        val match = rareDrop.matchEntire(message) ?: return null
        val item = match.groupValues[1]
        val mf = match.groupValues[2].toIntOrNull() ?: -1
        return RareDropResult(item, mf)
    }

    fun parseDugOut(message: String): DugOutResult? {
        val match = dugOut.matchEntire(message) ?: return null
        val prefix = match.groupValues[1]
        val mob = match.groupValues[2]
        val isTreasure = prefix == "RARE DROP"
        return DugOutResult(mob, isTreasure)
    }

    fun sendMessage(message: String) {
        mc.player?.displayClientMessage(
            Component.literal("§8[§6QFoldMod§8] §r$message"),
            false
        )
    }
}