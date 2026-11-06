package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.client.Minecraft
import net.minecraft.network.protocol.game.ClientboundSetObjectivePacket
import net.minecraft.network.protocol.game.ClientboundSetPlayerTeamPacket
import net.minecraft.network.protocol.game.ClientboundSetScorePacket
import net.minecraft.world.scores.DisplaySlot
import scqffold.qfoldmod.core.events.Event
import scqffold.qfoldmod.core.events.EventBus
import scqffold.qfoldmod.core.events.ServerTickEvent
import scqffold.qfoldmod.core.events.onPacket

data class ScoreboardChangeEvent(
    val title: String,
    val lines: List<String>,
    val previousLines: List<String>
) : Event

object ScoreboardUtils {

    @Volatile
    private var dirty = false

    @Volatile
    var currentTitle: String? = null
        private set

    @Volatile
    var currentLines: List<String> = emptyList()
        private set

    fun init() {
        onPacket<ClientboundSetScorePacket> { markDirty() }
        onPacket<ClientboundSetObjectivePacket> { markDirty() }
        onPacket<ClientboundSetPlayerTeamPacket> { markDirty() }

        ServerTickEvent.register {
            if (dirty) {
                dirty = false
                rebuild()
            }
        }
    }

    private fun markDirty() {
        dirty = true
    }

    private fun rebuild() {
        val scoreboard = Minecraft.getInstance().level?.scoreboard ?: return

        val objective = scoreboard.getDisplayObjective(DisplaySlot.SIDEBAR)
        if (objective == null) {
            if (currentLines.isNotEmpty() || currentTitle != null) {
                currentTitle = null
                currentLines = emptyList()
            }
            return
        }

        val title = objective.displayName.string

        val rawEntries = scoreboard.listPlayerScores(objective)

        val lines = rawEntries
            .filterNot { it.isHidden }
            .sortedByDescending { it.value() }
            .take(15)
            .map { entry ->
                val team = scoreboard.getPlayersTeam(entry.owner())
                if (team != null) {
                    "${team.playerPrefix.string}${entry.owner()}${team.playerSuffix.string}"
                } else {
                    entry.owner()
                }
            }
            .reversed()

        if (title != currentTitle || lines != currentLines) {
            val previous = currentLines
            currentTitle = title
            currentLines = lines
            EventBus.post(ScoreboardChangeEvent(title, lines, previous))
        }
    }
}