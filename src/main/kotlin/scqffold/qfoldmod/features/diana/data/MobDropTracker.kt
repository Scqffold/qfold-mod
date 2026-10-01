package scqffold.qfoldmod.features.diana.data

import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.InventoryUpdateEvent
import scqffold.qfoldmod.core.utils.ItemUtils.skyblockId
import scqffold.qfoldmod.core.utils.MobDeathEvent
import scqffold.qfoldmod.features.diana.data.DianaDrops.mobDrops

object MobDropTracker {
    private var ticks: Int = 0
    private var tickWindow: Int = 0
    private var lastDrop: String? = null
    private var lastMob: String? = null

    fun init() {
        onEvent<MobDeathEvent> { event -> onDeath(event) }
        onEvent<InventoryUpdateEvent> { event -> onInventory(event) }
        ServerTickEvent.register { tick() }
    }

    private fun onDeath(event: MobDeathEvent) {
        val mob = DianaMobs.stripPrefix(event.name)
        lastMob = mob
    }

    private fun onInventory(event: InventoryUpdateEvent) {
        val itemId = event.stack.skyblockId
        if (itemId !in mobDrops.values) return
        lastDrop = itemId
        tickWindow = 2
    }

    private fun onDrop(itemId: String) {
        ProfitData.incrementItem(itemId)
    }

    private fun tick() {
        val drop = lastDrop
        val mob = lastMob
        if (drop != null && mob != null) {
            if (mobDrops[mob] == drop) {
                onDrop(drop)
                lastDrop = null
                lastMob = null
                tickWindow = 0
            }
        }
        if (tickWindow > 0) tickWindow--
        if (tickWindow == 0) lastDrop = null
        lastMob = null

        ticks = (ticks+1) % 20
    }
}