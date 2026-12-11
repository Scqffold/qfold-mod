package scqffold.qfoldmod.core.utils.minecraft

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.core.events.ScreenInitEvent
import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.core.events.onEvent
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.world.inventory.ChestMenu
import net.minecraft.world.item.Item
import net.minecraft.world.item.TooltipFlag

object MenuScraperUtils {

    data class RawItemSnapshot(
        val slotIndex: Int,
        val displayName: String,
        val loreLines: List<String>
    )

    fun registerMenuHook(
        targetTitle: String,
        slots: List<Int>,
        onScrapeDone: (List<RawItemSnapshot>) -> Unit
    ): Subscription {
        var cancelled = false
        val subscription = onEvent<ScreenInitEvent> { event ->
            val screen = event.screen
            if (screen is AbstractContainerScreen<*>) {
                val containerScreen = screen
                if (containerScreen.title.string == targetTitle) {
                    val scrapedSlots = mutableSetOf<Int>()
                    val accumulatedSnapshots = mutableListOf<RawItemSnapshot>()
                    ScreenEvents.beforeExtract(containerScreen).register { _, _, _, _, _ ->
                        if (cancelled || scrapedSlots.containsAll(slots)) return@register
                        val menu = containerScreen.menu
                        if (menu is ChestMenu) {
                            val minecraft = Minecraft.getInstance()
                            val player = minecraft.player
                            val tooltipContext = player?.level()?.let { Item.TooltipContext.of(it) }
                                ?: Item.TooltipContext.EMPTY
                            val tooltipFlag = TooltipFlag.Default.NORMAL
                            var foundNewItemThisFrame = false
                            for (slotIndex in slots) {
                                if (scrapedSlots.contains(slotIndex)) continue
                                if (slotIndex < 0 || slotIndex >= menu.slots.size) continue
                                val itemStack = menu.slots[slotIndex].item
                                if (itemStack.isEmpty) continue
                                val displayName = itemStack.hoverName.string
                                val loreLines = mutableListOf<String>()
                                val tooltipLines = itemStack.getTooltipLines(tooltipContext, player, tooltipFlag)
                                if (tooltipLines.size > 1) {
                                    for (i in 1 until tooltipLines.size) {
                                        loreLines.add(tooltipLines[i].string)
                                    }
                                }
                                accumulatedSnapshots.add(RawItemSnapshot(slotIndex, displayName, loreLines))
                                scrapedSlots.add(slotIndex) // Mark this slot as permanently captured
                                foundNewItemThisFrame = true
                            }
                            if (foundNewItemThisFrame && accumulatedSnapshots.isNotEmpty()) {
                                onScrapeDone(accumulatedSnapshots.toList())
                            }
                        }
                    }
                }
            }
        }
        return Subscription {
            cancelled = true
            subscription.cancel()
        }
    }
}
