package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import scqffold.qfoldmod.core.events.ClientEvents
import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.misc.DelayUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.LocationUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.NumberSetting

object EndOfRun : Feature() {
    private val scope = DungeonsFeatures.scope.child("endOfRun")

    private val delay = NumberSetting(
        name = "Delay (ms):",
        description = "Waits this long after the run ends before sending the condensed summary and running /showextrastats",
        scope = scope,
        key = "delay",
        default = "0"
    )

    private val lineBreaks = BoolSetting(
        name = "Line breaks",
        description = "Keeps the separator lines above and below the condensed summary",
        scope = scope,
        key = "lineBreaks"
    )

    private val condense = BoolSetting(
        name = "Condense Run Summary",
        description = "Replaces the run summary with one line; hover it for the experience gained",
        scope = scope,
        key = "condense",
        dropdown = listOf(lineBreaks)
    )

    private val mergeIntoSummary = BoolSetting(
        name = "Merge into run summary",
        description = "Hides the extra stats message and adds the secrets found to the condensed run summary",
        scope = scope,
        key = "mergeIntoSummary"
    )

    private val showExtraStats = BoolSetting(
        name = "Show Extra Stats",
        description = "Automatically runs /showextrastats after a run",
        scope = scope,
        key = "showExtraStats",
        dropdown = listOf(mergeIntoSummary)
    )

    override val setting = MainSetting(
        name = "End Of Run",
        description = "Run summary and extra stats settings",
        scope = scope,
        dropdown = listOf(delay, condense, showExtraStats)
    )

    private const val MASTER_MODE = "Master Mode"

    private enum class Block { NONE, SUMMARY, STATS }

    private var block = Block.NONE
    private var hiding = false

    private var master = false
    private var floor: String? = null
    private var score: String? = null
    private var grade: String? = null
    private var gradeColor: TextColor? = null
    private var time: String? = null
    private var newRecord = false
    private var separatorLine: Component? = null
    private val experienceLines = mutableListOf<Component>()

    private var awaitingSecrets: Component? = null
    private var secretsCenterWidth = 0
    private var secretsHover: HoverEvent? = null
    private var secrets: String? = null

    override fun onStart() {
        track(ClientEvents.allowGameMessage { message, overlay -> overlay || allowMessage(message) })
    }

    override fun onStop() {
        block = Block.NONE
        resetSummary()
        awaitingSecrets = null
        secretsHover = null
        secrets = null
    }

    private fun allowMessage(message: Component): Boolean {
        if (!active) return true
        val raw = TextFormatUtils.strip(message.string)
        val line = raw.trim()

        if (LocationUtils.mode == "dungeon") {
            DungeonUtils.runSummaryTitleRegex.matchEntire(line)?.let { return startSummary(it) }
        }
        if (awaitingSecrets != null && DungeonUtils.runStatsTitleRegex.matches(line)) return startStats()

        return when (block) {
            Block.SUMMARY -> summaryLine(message, raw, line)
            Block.STATS -> statsLine(line)
            Block.NONE -> true
        }
    }

    private fun startSummary(title: MatchResult): Boolean {
        resetSummary()
        awaitingSecrets = null
        hiding = condense.value
        if (hiding) ChatUtils.removeLastMessageIf { isSeparator(it).also { matched -> if (matched) separatorLine = it } }
        block = Block.SUMMARY
        master = title.groupValues[1].contains(MASTER_MODE) || title.groupValues[2].contains(MASTER_MODE)
        floor = title.groupValues[2].removePrefix("$MASTER_MODE ").trim()
        return !hiding
    }

    private fun summaryLine(message: Component, raw: String, line: String): Boolean {
        if (line.isEmpty() || DungeonUtils.runExtraStatsRegex.matches(line) || DungeonUtils.runBitsRegex.matches(line)) {
            return !hiding
        }
        DungeonUtils.runScoreRegex.matchEntire(line)?.let {
            score = it.groupValues[1]
            grade = it.groupValues[2]
            gradeColor = ChatUtils.colorAt(message, raw.lastIndexOf("(") + 1)
            return !hiding
        }
        DungeonUtils.runDefeatedRegex.matchEntire(line)?.let {
            time = it.groupValues[2]
            newRecord = it.groupValues[3].isNotEmpty()
            return !hiding
        }
        if (DungeonUtils.runNewRecordRegex.matches(line)) {
            newRecord = true
            return !hiding
        }
        if (DungeonUtils.runExperienceRegex.matches(line)) {
            experienceLines += ChatUtils.trimStart(message)
            return !hiding
        }

        val separator = DungeonUtils.runSeparatorRegex.matches(line)
        if (separator && separatorLine == null) separatorLine = message
        val hideLine = hiding && separator
        block = Block.NONE
        finishSummary()
        return !hideLine
    }

    private fun finishSummary() {
        val hover = buildHover()
        val summary = if (hiding) buildSummary()?.withHover(hover) else null
        val separator = separatorLine?.takeIf { summary != null && lineBreaks.value }?.let {
            val line = if (master) ChatUtils.recolor(it, ChatFormatting.RED) else it
            line.withHover(hover)
        }
        val runCommand = showExtraStats.value
        val mergeSecrets = summary != null && runCommand && mergeIntoSummary.value
        resetSummary()

        DelayUtils.runAfterMs(delay.value.toLongOrNull() ?: 0L) {
            if (!active) return@runAfterMs
            if (summary != null) {
                val centerWidth = separator?.let { Minecraft.getInstance().font.width(it) } ?: 0
                val line = centered(summary, centerWidth)
                separator?.let { ChatUtils.sendComponent(it) }
                ChatUtils.sendComponent(line)
                separator?.let { ChatUtils.sendComponent(it) }
                if (mergeSecrets) {
                    awaitingSecrets = line
                    secretsCenterWidth = centerWidth
                    secretsHover = hover
                }
            }
            if (runCommand) Minecraft.getInstance().player?.connection?.sendCommand("showextrastats")
        }
    }

    private fun startStats(): Boolean {
        ChatUtils.removeLastMessageIf { isSeparator(it) }
        block = Block.STATS
        secrets = null
        return false
    }

    private fun statsLine(line: String): Boolean {
        DungeonUtils.runSecretsRegex.matchEntire(line)?.let {
            secrets = it.groupValues[1]
            return false
        }
        if (line.isEmpty() || DungeonUtils.runScoreRegex.matches(line) || DungeonUtils.runDefeatedRegex.matches(line) ||
            DungeonUtils.runStatLineRegex.matches(line)
        ) return false

        val separator = DungeonUtils.runSeparatorRegex.matches(line)
        block = Block.NONE
        addSecrets()
        return !separator
    }

    private fun addSecrets() {
        val summary = awaitingSecrets
        val count = secrets
        awaitingSecrets = null
        secrets = null
        val hover = secretsHover
        secretsHover = null
        if (summary == null || count == null) return
        val secretsLine = centered(Component.literal("§fSecrets: §b$count").withHover(hover), secretsCenterWidth)
        val merged = Component.empty().append(summary).append("\n").append(secretsLine)
        if (!ChatUtils.replaceMessage(summary, merged)) ChatUtils.sendComponent(secretsLine)
    }

    private fun buildSummary(): Component? {
        val floor = floor ?: return null
        val text = Component.empty()
        text.append(Component.literal(if (master) "§c$MASTER_MODE §e$floor" else "§aThe Catacombs §e$floor"))
        score?.let { text.append(Component.literal(" §8- §a$it")) }
        grade?.let {
            text.append(Component.literal(" §8("))
            val color = gradeColor ?: TextColor.fromLegacyFormat(ChatFormatting.GOLD)
            text.append(Component.literal(it).withStyle(Style.EMPTY.withColor(color).withBold(true)))
            text.append(Component.literal("§8)"))
        }
        time?.let { text.append(Component.literal(" §r§ein §a$it")) }
        if (newRecord) text.append(Component.literal(" §d§l(NEW RECORD!)"))
        return text
    }

    private fun buildHover(): HoverEvent? {
        if (experienceLines.isEmpty()) return null
        val tooltip = Component.empty()
        experienceLines.forEachIndexed { i, line ->
            if (i > 0) tooltip.append("\n")
            tooltip.append(line)
        }
        return HoverEvent.ShowText(tooltip)
    }

    private fun Component.withHover(hover: HoverEvent?): Component =
        if (hover == null) this else copy().withStyle(Style.EMPTY.withHoverEvent(hover))

    private fun resetSummary() {
        hiding = false
        master = false
        floor = null
        score = null
        grade = null
        gradeColor = null
        time = null
        newRecord = false
        separatorLine = null
        experienceLines.clear()
    }

    private fun centered(text: Component, width: Int): Component {
        val font = Minecraft.getInstance().font
        val spaces = (width - font.width(text)) / 2 / font.width(" ")
        if (spaces <= 0) return text
        return Component.empty().append(" ".repeat(spaces)).append(text)
    }

    private fun isSeparator(component: Component): Boolean =
        DungeonUtils.runSeparatorRegex.matches(TextFormatUtils.strip(component.string).trim())
}
