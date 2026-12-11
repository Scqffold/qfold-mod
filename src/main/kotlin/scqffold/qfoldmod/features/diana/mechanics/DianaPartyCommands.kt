package scqffold.qfoldmod.features.diana.mechanics

import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.hypixel.PartyCommandHandler
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.data.MobData
import scqffold.qfoldmod.features.diana.data.ProfitData
import scqffold.qfoldmod.features.diana.data.SinceTracker
import scqffold.qfoldmod.features.diana.hud.DianaTrackerState
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object DianaPartyCommands : Feature(), PartyCommandHandler {
    private val scope = DianaFeatures.scope.child("partyCommands")

    private data class CommandSpec(
        val name: String,
        val minArgs: Int,
        val maxArgs: Int,
        val handler: (username: String, args: List<String>) -> Unit
    )

    private sealed class SinceTarget {
        abstract fun message(): String

        data class MobTarget(val mobName: String) : SinceTarget() {
            override fun message(): String {
                val count = SinceTracker.getMobSince(mobName)
                return "$count mobs since $mobName"
            }
        }

        data class DropTarget(val skyblockId: String, val dropName: String, val sourceMob: String) : SinceTarget() {
            override fun message(): String {
                val count = SinceTracker.getDropSince(skyblockId)
                return "$count $sourceMob since $dropName"
            }
        }
    }

    private val sinceTargets = mapOf(
        "king" to SinceTarget.MobTarget("King Minos"),
        "inq" to SinceTarget.MobTarget("Minos Inquisitor"),
        "inquisitor" to SinceTarget.MobTarget("Minos Inquisitor"),
        "manti" to SinceTarget.MobTarget("Manticore"),
        "manticore" to SinceTarget.MobTarget("Manticore"),
        "sphinx" to SinceTarget.MobTarget("Sphinx"),
        "sph" to SinceTarget.MobTarget("Sphinx"),
        "chim" to SinceTarget.DropTarget("ENCHANTMENT_ULTIMATE_CHIMERA_1", "Chimera", "Minos Inquisitor"),
        "chimera" to SinceTarget.DropTarget("ENCHANTMENT_ULTIMATE_CHIMERA_1", "Chimera", "Minos Inquisitor"),
        "wool" to SinceTarget.DropTarget("SHIMMERING_WOOL", "Shimmering Wool", "King Minos"),
        "core" to SinceTarget.DropTarget("MANTI_CORE", "Manti-core", "Manticore"),
        "relic" to SinceTarget.DropTarget("MINOS_RELIC", "Minos Relic", "Minos Champion"),
        "brain" to SinceTarget.DropTarget("BRAIN_FOOD", "Brain Food", "Sphinx"),
        "brainfood" to SinceTarget.DropTarget("BRAIN_FOOD", "Brain Food", "Sphinx"),
        "stick" to SinceTarget.DropTarget("DAEDALUS_STICK", "Daedalus Stick", "Minotaur")
    )

    private val crownSpec = CommandSpec("crown", minArgs = 0, maxArgs = 0, handler = { _, _ -> crown() })
    private val burrowSpec = CommandSpec("burrow", minArgs = 0, maxArgs = 0, handler = { _, _ -> burrow() })
    private val kingSpec = CommandSpec("king", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportMob("King Minos") })
    private val inqSpec = CommandSpec("inq", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportMob("Minos Inquisitor") })
    private val mantiSpec = CommandSpec("manti", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportMob("Manticore") })
    private val sphinxSpec = CommandSpec("sphinx", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportMob("Sphinx") })
    private val mobsSpec = CommandSpec("mobs", minArgs = 0, maxArgs = 0, handler = { _, _ -> mobs() })
    private val chimSpec = CommandSpec("chim", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportDrop("Chimera", "ENCHANTMENT_ULTIMATE_CHIMERA_1", "Minos Inquisitor") })
    private val woolSpec = CommandSpec("wool", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportDrop("Shimmering Wool", "SHIMMERING_WOOL", "King Minos") })
    private val coreSpec = CommandSpec("core", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportDrop("Manti-core", "MANTI_CORE", "Manticore") })
    private val relicSpec = CommandSpec("relic", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportDrop("Minos Relic", "MINOS_RELIC", "Minos Champion") })
    private val brainSpec = CommandSpec("brain", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportDrop("Brain Food", "BRAIN_FOOD", "Sphinx") })
    private val stickSpec = CommandSpec("stick", minArgs = 0, maxArgs = 0, handler = { _, _ -> reportDrop("Daedalus Stick", "DAEDALUS_STICK", "Minotaur") })
    private val profitSpec = CommandSpec("profit", minArgs = 0, maxArgs = 0, handler = { _, _ -> profit() })
    private val sinceSpec = CommandSpec("since", minArgs = 0, maxArgs = 1, handler = { _, args -> since(args) })

    private val commands = mapOf(
        "crown" to crownSpec, "coa" to crownSpec,
        "burrow" to burrowSpec, "burrows" to burrowSpec, "bph" to burrowSpec,
        "king" to kingSpec,
        "inq" to inqSpec, "inquisitor" to inqSpec,
        "manti" to mantiSpec, "manticore" to mantiSpec,
        "sphinx" to sphinxSpec, "sph" to sphinxSpec,
        "mobs" to mobsSpec, "mob" to mobsSpec,
        "chim" to chimSpec, "chimera" to chimSpec,
        "wool" to woolSpec,
        "core" to coreSpec,
        "relic" to relicSpec,
        "brain" to brainSpec, "brainfood" to brainSpec,
        "stick" to stickSpec,
        "profit" to profitSpec,
        "since" to sinceSpec
    )

    val commandNames: List<String> = commands.values.distinct().map { it.name }

    data class Config(
        val commandToggles: Map<String, Boolean> = commandNames.associateWith { true }
    )

    @Volatile
    var config: Config = Config()
        private set

    val commandToggleFeatures: List<BoolSetting> = commandNames.map { commandName ->
        BoolSetting(
            name = commandName,
            scope = scope,
            key = "commandToggles.$commandName"
        )
    }

    override val setting = MainSetting(
        name = "Party Commands",
        description = "Enables party commands for Diana",
        scope = scope,
        dropdown = commandToggleFeatures
    )

    override fun onStart() {
        config = scope.load(Config(), Config::class.java)
        track(HypixelPartyUtils.registerHandler(this))
    }

    override fun onPartyCommand(username: String, args: String): Boolean {
        if (!active) return false
        val parts = if (args.isBlank()) emptyList() else args.trim().split(Regex("\\s+"))
        val command = parts.firstOrNull()?.lowercase() ?: return false
        val rest = parts.drop(1)

        val spec = commands[command] ?: return false
        if (config.commandToggles[spec.name] == false) return false
        if (rest.size < spec.minArgs || rest.size > spec.maxArgs) return false

        spec.handler(username, rest)
        return true
    }

    private fun crown() {
        val crownCoins = ProfitData.getCrownCoins().toDouble()
        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
        val perHour = if (elapsedHours > 0) crownCoins / elapsedHours else 0.0
        HypixelPartyUtils.sendPartyChat("Crown: ${NumberFormatUtils.formatCoins(crownCoins)} (${NumberFormatUtils.formatCoins(perHour)}/h)")
    }

    private fun burrow() {
        val burrows = ProfitData.getBurrows()
        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
        val perHour = if (elapsedHours > 0) burrows / elapsedHours else 0.0
        HypixelPartyUtils.sendPartyChat("Burrows: ${NumberFormatUtils.formatItemCount(burrows)} (${NumberFormatUtils.formatItemRate(perHour)}/h)")
    }

    private fun reportMob(mobName: String) {
        val count = MobData.getCount(mobName)
        val chance = MobData.getMobChance(mobName)
        HypixelPartyUtils.sendPartyChat("$mobName: $count ($chance)")
    }

    private fun mobs() {
        val totalMobs = MobData.getTotalMobs()
        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
        val perHour = if (elapsedHours > 0) totalMobs / elapsedHours else 0.0
        HypixelPartyUtils.sendPartyChat("Mobs: ${NumberFormatUtils.formatItemCount(totalMobs)} (${NumberFormatUtils.formatItemRate(perHour)}/h)")
    }

    private fun reportDrop(label: String, skyblockId: String, dropSource: String) {
        val count = NumberFormatUtils.formatItemCount(ProfitData.getCount(skyblockId))
        val mobCount = MobData.getCount(dropSource)
        val itemCount = ProfitData.getCount(skyblockId)
        val chance = MobData.getDropChance(itemCount, mobCount)
        HypixelPartyUtils.sendPartyChat("$label: $count ($chance)")
    }

    private fun profit() {
        val total = ProfitData.totalProfit
        val elapsedHours = DianaTrackerState.getElapsedMs() / 3_600_000.0
        val perHour = if (elapsedHours > 0) total / elapsedHours else 0.0
        HypixelPartyUtils.sendPartyChat("Profit: ${NumberFormatUtils.formatCoins(total)} (${NumberFormatUtils.formatCoins(perHour)}/h)")
    }

    private fun since(args: List<String>) {
        val key = args.getOrElse(0) { "inq" }.lowercase()
        val target = sinceTargets[key] ?: return
        HypixelPartyUtils.sendPartyChat(target.message())
    }
}