package scqffold.qfoldmod.features.diana.data

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.features.diana.hud.ProfitTracker
import scqffold.qfoldmod.features.diana.mechanics.SinceTracker

data class DianaBurrowEvent(val activeTimeMs: Long) : Event
data class DianaMobSpawnEvent(val mob: String) : Event

object DianaChatHandler {

    private data class SackDropResult(val itemName: String, val amount: Int)

    private val rareDrop = Regex("""^RARE DROP! (.+?)(?:\s+\(\+(\d+)  Magic Find\))?$""")
    private val dugOut = Regex("""^(RARE DROP|Danger|Good Grief|Oi|Oh|Uh oh|Woah|Yikes)!\s*You dug out (?:a )?(.+?)!(.*)$""")
    private val mythFish = Regex("""^WOW! You just dug out a Myth the Fish!$""")
    private val mythDye = Regex("""^WOW! (?:\[.+?] )?\S+ found a Mythological Dye!$""")
    private val sackItemRegex = Regex("""\+([\d,]+) ([^(]+)""")
    private val shardDrop = Regex("""^§b§lCHARM! §7You charmed the §c§2(?:Blessed|Stalwart|Venerable|Exalted|Empyrean) (.+?) §7and received §a(\d+) """)

    fun init() {
        onEvent<ChatMessageEvent> { event ->
            if (DianaTrackerState.isStopped) return@onEvent

            val text = event.message

            if (text.startsWith("You dug out a Griffin Burrow!") ||
                text.startsWith("You finished the Griffin burrow chain!")
            ) {
                DianaTrackerState.start()
                DianaTrackerState.onBurrowDug()
                ProfitData.incrementBurrows()
                EventBus.post(DianaBurrowEvent(DianaTrackerState.getElapsedMs()))
            }

            val sackDrops = parseSackMessageDirect(event.component)
            if (sackDrops.isNotEmpty()) {
                sackDrops.forEach { drop ->
                    val skyblockId = DianaDrops.sackNameToIdMap[drop.itemName] ?: return@forEach
                    incrementItem(skyblockId, drop.amount.toLong())
                }
                return@onEvent
            }

            rareDrop.matchEntire(text)?.let { match ->
                val rawItem = match.groupValues[1]
                val item = if (rawItem == "Enchanted Book (Chimera I)") "Chimera" else rawItem
                val skyblockId = DianaDrops.nameToId[item] ?: return@let
                if (skyblockId in DianaDrops.rareDrops) incrementItem(skyblockId)
                SinceTracker.onDropObtained(skyblockId)
            }

            dugOut.matchEntire(text)?.let { match ->
                val isTreasure = match.groupValues[1] == "RARE DROP"
                val mob = match.groupValues[2]
                DianaTrackerState.start()
                if (isTreasure) {
                    val skyblockId = DianaDrops.nameToId[mob] ?: return@let
                    if (skyblockId in DianaDrops.treasures) incrementItem(skyblockId)
                } else if (mob in DianaMobs.trackedMobs) {
                    MobData.incrementMob(mob)
                    SinceTracker.onMobDug(mob)
                    EventBus.post(DianaMobSpawnEvent(mob))
                }
            }

            shardDrop.find(text)?.let { match ->
                val mobName = match.groupValues[1]
                val count = match.groupValues[2].toIntOrNull() ?: return@let
                val skyblockId = DianaDrops.mobToShard[mobName] ?: return@let
                if (skyblockId in DianaDrops.shards) incrementItem(skyblockId, count.toLong())
            }

            if (mythFish.matches(text)) incrementItem("MYTH_THE_FISH")
            if (mythDye.matches(text)) incrementItem("DYE_MYTHOLOGICAL")
        }
    }

    private fun incrementItem(skyblockId: String, amount: Long = 1L) {
        val current = ProfitData.getCount(skyblockId)
        ProfitTracker.updateLine(skyblockId, current + amount)
    }

    private fun parseSackMessageDirect(message: Component): List<SackDropResult> {
        val discoveredDrops = mutableListOf<SackDropResult>()
        val plainText = message.string

        if (plainText.startsWith("[Sacks]")) {
            message.siblings.forEach { part ->
                if (part.string.contains(" item")) {
                    val hover = part.style.hoverEvent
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
        return discoveredDrops
    }
}