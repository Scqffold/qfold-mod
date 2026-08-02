package scqffold.qfoldmod.core.utils

object Phase3Utils {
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

    data class ActionResult(
        val player: String,
        val section: Int,
        val isDevice: Boolean,
        val outOfSection: Boolean,
        val sectionCleared: Boolean
    )

    fun onPhase3Start() {
        section = 1
        sectionCounts.fill(0)
        devicesCompleted = 0
        gatesDestroyed = 0
        lastDeviceActionTick = -1L
        phase3StartMs = System.currentTimeMillis()
    }

    fun onAction(playerName: String, action: String, count: Int): ActionResult? {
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
                ActionResult(player = playerName, section = currentSection, isDevice = true, outOfSection = outOfSection, sectionCleared = cleared)
            }
            "terminal", "lever" -> {
                sectionCounts[section - 1] = count
                val cleared = tryClearSection()
                ActionResult(player = playerName, section = section, isDevice = false, outOfSection = false, sectionCleared = cleared)
            }
            else -> null
        }
    }

    fun onGateDestroyed(): ActionResult? {
        if (DungeonUtils.phase != 3) return null
        if (section !in 1..3) return null

        gatesDestroyed++
        val cleared = tryClearSection()
        return ActionResult(player = "", section = section, isDevice = false, outOfSection = false, sectionCleared = cleared)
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