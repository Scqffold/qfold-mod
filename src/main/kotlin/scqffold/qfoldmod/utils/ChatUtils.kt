package scqffold.qfoldmod.utils

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import scqffold.qfoldmod.QFoldMod.mc

object ChatUtils {
    private var isSending = false

    data class SackDropResult(val itemName: String, val amount: Int)
    data class ShardResult(val mobName: String, val amount: Int)

    private val rareDrop = Regex("""^RARE DROP! (.+?)(?:\s+\(\+(\d+) ✯ Magic Find\))?$""")
    private val dugOut = Regex("""^(RARE DROP|Danger|Good grief|Oi|Oh|Uh oh|Woah|Yikes)!\s*You dug out (?:a )?(.+?)!(.*)$""")
    private val mythFish = Regex("""^WOW! You just dug out a Myth the Fish!$""")
    private val mythDye = Regex("""^WOW! (?:\[.+?] )?\S+ found a Mythological Dye!$""")
    private val sackItemRegex = Regex("""\+([\d,]+) ([^(]+)""")
    private val shardDrop = Regex("""^(?:CHARM|NAGA|SALT) You charmed a (.+?) and (?:captured (\d+) Shards from it|captured its Shard)\.$""")

    data class RareDropResult(val item: String, val magicFind: Int)
    data class DugOutResult(val mob: String, val isTreasure: Boolean)

    fun isBurrowDug(text: String): Boolean {
        return text.startsWith("You dug out a Griffin Burrow!") ||
                text.startsWith("You finished the Griffin burrow chain!")
    }

    fun parseRareDrop(message: String): RareDropResult? {
        if (isSending) return null
        val match = rareDrop.matchEntire(message) ?: return null
        val rawItem = match.groupValues[1]
        val item = if (rawItem == "Enchanted Book (Chimera I)") "Chimera" else rawItem
        val mf = match.groupValues[2].toIntOrNull() ?: -1
        return RareDropResult(item, mf)
    }

    fun parseDugOut(message: String): DugOutResult? {
        if (isSending) return null
        val match = dugOut.matchEntire(message) ?: return null
        val prefix = match.groupValues[1]
        val mob = match.groupValues[2]
        val isTreasure = prefix == "RARE DROP"
        return DugOutResult(mob, isTreasure)
    }

    fun parseShardDrop(message: String): ShardResult? {
        if (isSending) return null
        val match = shardDrop.matchEntire(message) ?: return null
        val mobName = match.groupValues[1]
        val countText = match.groupValues[2]
        val count = if (countText.isEmpty()) 1 else countText.toIntOrNull() ?: 0
        return ShardResult(mobName, count)
    }

    fun parseMythFish(message: String): Boolean {
        if (isSending) return false
        return mythFish.matches(message)
    }
    fun parseMythDye(message: String): Boolean {
        if (isSending) return false
        return mythDye.matches(message)
    }

    fun sendMessage(message: String) {
        if (isSending) return
        isSending = true
        mc.player?.displayClientMessage(
            Component.literal("§8[§6QFoldMod§8] §r$message"),
            false
        )
        isSending = false
    }

    fun parseSackMessageDirect(message: Component): List<SackDropResult> {
        val discoveredDrops = mutableListOf<SackDropResult>()
        if (isSending) return discoveredDrops
        val plainText = message.string

        if (plainText.startsWith("[Sacks]")) {
            message.siblings.forEach { part ->
                if (part.string.contains(" item")) {
                    val hover = part.style.hoverEvent
                    if (hover != null) {
                        if (hover is HoverEvent.ShowText) {
                            val plainTooltipText = hover.value().string
                            sackItemRegex.findAll(plainTooltipText).forEach { match ->
                                val amount = match.groupValues[1].replace(",", "").toIntOrNull() ?: 0
                                val item = match.groupValues[2].trim()
                                discoveredDrops.add(SackDropResult(item, amount))
                            }
                        }
                    }
                }
            }
        }
        return discoveredDrops
    }
/* DEBUG */
    private val shardDebug = Regex(""".*[Ss]hard.*""")

    fun debugShardMessage(message: Component): String? {
        if (isSending) return null
        val plainText = message.string
        if (!shardDebug.containsMatchIn(plainText)) return null
        return plainText
    }
}