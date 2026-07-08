package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.config.diana.DianaData
import scqffold.qfoldmod.features.diana.data.SinceDefaults

object SinceTracker {

    fun onMobDug(mobName: String) {
        val current = DianaData.sinceData

        val updatedMobs = current.rareMobs.mapValues { (name, count) ->
            if (name == mobName) 0L else count + 1L
        }

        val updatedDrops = current.rareDrops.mapValues { (skyblockId, count) ->
            if (SinceDefaults.dropSource[skyblockId] == mobName) count + 1L else count   // increment only, never reset here
        }

        DianaData.saveSinceData(current.copy(rareMobs = updatedMobs, rareDrops = updatedDrops))
    }

    fun onDropObtained(skyblockId: String) {
        val current = DianaData.sinceData
        if (skyblockId !in current.rareDrops) return

        val updated = current.rareDrops.toMutableMap()
        updated[skyblockId] = 0L        // only this ever resets a drop counter
        DianaData.saveSinceData(current.copy(rareDrops = updated))
    }

    fun getMobSince(mobName: String): Long = DianaData.sinceData.rareMobs[mobName] ?: 0L
    fun getDropSince(skyblockId: String): Long = DianaData.sinceData.rareDrops[skyblockId] ?: 0L
}