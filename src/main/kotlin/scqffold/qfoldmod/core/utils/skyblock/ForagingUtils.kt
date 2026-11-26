package scqffold.qfoldmod.core.utils.skyblock

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import java.util.Optional

data class TreeGiftEvent(
    val treeType: String,
    val treeColor: TextColor?,
    val percent: Double,
    val percentText: String,
    val percentColor: TextColor?,
) : Event

object ForagingUtils {
    val FORAGING_ISLANDS = setOf("foraging_2", "foraging_3")

    val treeGiftSeparatorRegex = Regex("""^▬+$""")
    val treeGiftTitleRegex = Regex("""^ {33}TREE GIFT$""")
    val treeGiftCutRegex = Regex("""^ +You helped cut (\d+(?:\.\d)?)% of the (.+) Tree\.$""")
    val treeGiftRewardsRegex = Regex("""^ +\+(\d+) rewards? gained!(?: \(hover\))?$""")
    val treeGiftBonusTitleRegex = Regex("""^ +BONUS GIFT$""")
    val treeGiftSpawnRegex = Regex("""^ +A (.+) fell from the Tree!$""")

    private val formattingRegex = Regex("§.")

    private var inTreeGift = false

    fun isOnForagingIsland(): Boolean = LocationUtils.mode in FORAGING_ISLANDS

    fun strip(text: String): String = text.replace(formattingRegex, "")

    fun init() {
        onEvent<ChatMessageEvent> { event ->
            if (!isOnForagingIsland()) return@onEvent
            val line = strip(event.message)
            when {
                treeGiftTitleRegex.matches(line) -> inTreeGift = true
                !inTreeGift -> {}
                treeGiftSeparatorRegex.matches(line) -> inTreeGift = false
                else -> parseTreeGiftCut(event.component)?.let {
                    inTreeGift = false
                    EventBus.post(it)
                }
            }
        }
    }

    fun parseTreeGiftCut(component: Component): TreeGiftEvent? {
        val match = treeGiftCutRegex.matchEntire(strip(component.string)) ?: return null
        val percent = match.groups[1]!!
        val tree = match.groups[2]!!
        return TreeGiftEvent(
            treeType = tree.value,
            treeColor = colorAt(component, tree.range.first),
            percent = percent.value.toDouble(),
            percentText = percent.value,
            percentColor = colorAt(component, percent.range.first),
        )
    }

    fun colorAt(component: Component, index: Int): TextColor? {
        var pos = 0
        var result: TextColor? = null
        component.visit({ style: Style, text: String ->
            var color = style.color
            var i = 0
            while (i < text.length) {
                if (text[i] == '§' && i + 1 < text.length) {
                    val format = ChatFormatting.getByCode(text[i + 1])
                    if (format == ChatFormatting.RESET) color = null
                    else TextColor.fromLegacyFormat(format ?: ChatFormatting.RESET)?.let { color = it }
                    i += 2
                    continue
                }
                if (pos == index) {
                    result = color
                    return@visit Optional.of(Unit)
                }
                pos++
                i++
            }
            Optional.empty<Unit>()
        }, Style.EMPTY)
        return result
    }

    fun hoverEventOf(component: Component): HoverEvent? =
        component.visit({ style: Style, _: String -> Optional.ofNullable(style.hoverEvent) }, Style.EMPTY).orElse(null)
}
