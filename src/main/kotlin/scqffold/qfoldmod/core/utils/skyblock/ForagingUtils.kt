package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.lifecycle.Util
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils

data class TreeGiftEvent(
    val treeType: String,
    val treeColor: TextColor?,
    val percent: Double,
    val percentText: String,
    val percentColor: TextColor?,
) : Event

object ForagingUtils : Util() {
    val FORAGING_ISLANDS = setOf("foraging_2", "foraging_3")

    val treeGiftSeparatorRegex = Regex("""^▬+$""")
    val treeGiftTitleRegex = Regex("""^ {33}TREE GIFT$""")
    val treeGiftCutRegex = Regex("""^ +You helped cut (\d+(?:\.\d)?)% of the (.+) Tree\.$""")
    val treeGiftRewardsRegex = Regex("""^ +\+(\d+) rewards? gained!(?: \(hover\))?$""")
    val treeGiftBonusTitleRegex = Regex("""^ +BONUS GIFT$""")
    val treeGiftSpawnRegex = Regex("""^ +A (.+) fell from the Tree!$""")

    private var inTreeGift = false

    fun isOnForagingIsland(): Boolean = LocationUtils.mode in FORAGING_ISLANDS

    override fun onStart() {
        track(onEvent<ChatMessageEvent> { event ->
            if (!active || !isOnForagingIsland()) return@onEvent
            val line = TextFormatUtils.strip(event.message)
            when {
                treeGiftTitleRegex.matches(line) -> inTreeGift = true
                !inTreeGift -> {}
                treeGiftSeparatorRegex.matches(line) -> inTreeGift = false
                else -> parseTreeGiftCut(event.component)?.let {
                    inTreeGift = false
                    EventBus.post(it)
                }
            }
        })
    }

    override fun onStop() {
        inTreeGift = false
    }

    fun parseTreeGiftCut(component: Component): TreeGiftEvent? {
        val match = treeGiftCutRegex.matchEntire(TextFormatUtils.strip(component.string)) ?: return null
        val percent = match.groups[1]!!
        val tree = match.groups[2]!!
        return TreeGiftEvent(
            treeType = tree.value,
            treeColor = ChatUtils.colorAt(component, tree.range.first),
            percent = percent.value.toDouble(),
            percentText = percent.value,
            percentColor = ChatUtils.colorAt(component, percent.range.first),
        )
    }
}
