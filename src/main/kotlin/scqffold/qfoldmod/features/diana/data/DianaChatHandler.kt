package scqffold.qfoldmod.features.diana.data

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState

data class DianaBurrowEvent(val activeTimeMs: Long) : Event
data class DianaMobSpawnEvent(val mob: String) : Event

object DianaChatHandler : Util() {

    private data class SackDropResult(val itemName: String, val amount: Int)

    private val rareDrop = Regex("""^RARE DROP! (.+?)(?:\s+\(\+([\d,]+) Magic Find\))?$""")
    private val dugOut = Regex("""^(RARE DROP|Danger|Good Grief|Oi|Oh|Uh oh|Woah|Yikes)!\s*You dug out (?:a )?(.+?)!(.*)$""")
    private val mythFish = Regex("""^WOW! You just dug out a Myth the Fish!$""")
    private val mythDye = Regex("""^WOW! (?:\[.+?] )?\S+ found a Mythological Dye!$""")
    private val sackItemRegex = Regex("""\+([\d,]+) ([^(]+)""")
    private val shardDrop = Regex("""^§b§lCHARM! §7You charmed the §c§2(?:Blessed|Stalwart|Venerable|Exalted|Empyrean) (.+?) §7and received §a(\d+) """)

    private var dataLoaded = false

    override fun onStart() {
        if (!dataLoaded) {
            ProfitData.load()
            MobData.load()
            dataLoaded = true
        }
        track(onEvent<ChatMessageEvent> { event ->
            if (!active) return@onEvent
            val text = event.message

            if (text.startsWith("You dug out a Griffin Burrow!") ||
                text.startsWith("You finished the Griffin burrow chain!")
            ) {
                DianaTrackerState.startTimer()
                DianaTrackerState.onBurrowDug()
                ProfitData.incrementBurrows()
                EventBus.post(DianaBurrowEvent(DianaTrackerState.getElapsedMs()))
            }

            val sackDrops = parseSackMessageDirect(event.component)
            if (sackDrops.isNotEmpty()) {
                sackDrops.forEach { drop ->
                    val skyblockId = DianaDrops.sackNameToIdMap[drop.itemName] ?: return@forEach
                    ProfitData.incrementItem(skyblockId, drop.amount.toLong())
                }
                return@onEvent
            }

            rareDrop.matchEntire(text)?.let { match ->
                val rawItem = match.groupValues[1]
                val skyblockId = DianaDrops.bookNameToId[rawItem] ?: DianaDrops.nameToId[rawItem] ?: return@let
                if (skyblockId in DianaDrops.rareDrops) ProfitData.incrementItem(skyblockId)
                SinceTracker.onDropObtained(skyblockId)
            }

            dugOut.matchEntire(text)?.let { match ->
                val isTreasure = match.groupValues[1] == "RARE DROP"
                val mob = match.groupValues[2]
                DianaTrackerState.startTimer()
                if (isTreasure) {
                    val skyblockId = DianaDrops.nameToId[mob] ?: return@let
                    if (skyblockId in DianaDrops.treasures) ProfitData.incrementItem(skyblockId)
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
                if (skyblockId in DianaDrops.shards) ProfitData.incrementItem(skyblockId, count.toLong())
            }

            if (mythFish.matches(text)) ProfitData.incrementItem("MYTH_THE_FISH")
            if (mythDye.matches(text)) ProfitData.incrementItem("DYE_MYTHOLOGICAL")
        })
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