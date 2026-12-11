package scqffold.qfoldmod.core.utils.skyblock

import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.lifecycle.Util
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils

data class Phase3ActionEvent(
    val player: String,
    val section: Int,
    val isDevice: Boolean,
    val outOfSection: Boolean,
    val sectionCleared: Boolean
) : Event

object Phase3Utils : Util() {
    private val P3ActionRegex = Regex("^(\\w+) (?:activated|completed) a (terminal|device|lever)! \\((\\d+)/[78]\\)$")
    private val P3GateRegex = Regex("^The gate has been destroyed!$")

    var section: Int = 0
        private set

    private val sectionTotals = intArrayOf(7, 8, 7, 7)
    private val sectionCounts = IntArray(4)

    var devicesCompleted: Int = 0
        private set

    var gatesDestroyed: Int = -1
        private set

    var phase3StartMs: Long = -1L
        private set

    private var lastDeviceActionTick: Long = -1L

    override fun onStart() {
        track(onEvent<ChatMessageEvent> { event ->
            if (!active) return@onEvent
            val cleanText = event.message.trim()

            val p3ActionMatch = ChatUtils.regex(cleanText, P3ActionRegex)
            if (p3ActionMatch != null) {
                val playerName = p3ActionMatch[0]
                val action = p3ActionMatch[1]
                val count = p3ActionMatch[2].toInt()
                onAction(playerName, action, count)?.let { EventBus.post(it) }
                return@onEvent
            }

            if (ChatUtils.regex(cleanText, P3GateRegex) != null) {
                onGateDestroyed()?.let { EventBus.post(it) }
            }
        })
    }

    override fun onStop() {
        reset()
    }

    fun onPhase3Start() {
        section = 1
        sectionCounts.fill(0)
        devicesCompleted = 0
        gatesDestroyed = 0
        lastDeviceActionTick = -1L
        phase3StartMs = System.currentTimeMillis()
    }

    fun onAction(playerName: String, action: String, count: Int): Phase3ActionEvent? {
        if (DungeonUtils.phase != 3) return null
        if (section !in 1..4) return null

        return when (action) {
            "device" -> {
                if (DungeonUtils.getPhaseTick(3) == lastDeviceActionTick) return null
                lastDeviceActionTick = DungeonUtils.getPhaseTick(3)

                val currentSection = section
                val currentCount = sectionCounts[section - 1]
                val outOfSection = count <= currentCount

                if (!outOfSection) sectionCounts[section - 1] = count
                devicesCompleted++

                val cleared = !outOfSection && tryClearSection()
                Phase3ActionEvent(player = playerName, section = currentSection, isDevice = true, outOfSection = outOfSection, sectionCleared = cleared)
            }
            "terminal", "lever" -> {
                sectionCounts[section - 1] = count
                val cleared = tryClearSection()
                Phase3ActionEvent(player = playerName, section = section, isDevice = false, outOfSection = false, sectionCleared = cleared)
            }
            else -> null
        }
    }

    fun onGateDestroyed(): Phase3ActionEvent? {
        if (DungeonUtils.phase != 3) return null
        if (section !in 1..3) return null

        gatesDestroyed++
        val cleared = tryClearSection()
        return Phase3ActionEvent(player = "", section = section, isDevice = false, outOfSection = false, sectionCleared = cleared)
    }

    private fun tryClearSection(): Boolean {
        val tasksComplete = sectionCounts[section - 1] >= sectionTotals[section - 1]
        val gateDone = section == 4 || gatesDestroyed >= section

        if (tasksComplete && gateDone && section in 1..3) {
            section++
            return true
        }
        return false
    }

    fun reset() {
        section = 0
        sectionCounts.fill(0)
        gatesDestroyed = -1
        devicesCompleted = 0
        lastDeviceActionTick = -1L
        phase3StartMs = -1L
    }
}