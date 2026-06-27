package scqffold.qfoldmod.features.dungeons.mechanics

import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.config.ConfigManager

object TerminalTitleFilter {
    private val TerminalSubtitleRegex = Regex("^(\\w+) (?:activated|completed) a (?:terminal|device|lever)! \\((\\d+)/(\\d+)\\)$")
    fun processTitle(component: Component?, type: String): Boolean {
        if (!ConfigManager.mainConfig.masterToggles.dungeons) return true
        if (!ConfigManager.mainConfig.runtimeToggles.dungeons.terminalTitleFilter) return true
        if (component == null) return true

        val rawText = component.string
        val cleanText = rawText.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()

        if (cleanText.isEmpty() && rawText.isEmpty()) return true

        val match = TerminalSubtitleRegex.find(cleanText)
        if (match != null) {
            val playerWhoCompleted = match.groups[1]?.value ?: ""
            val currentProgress = match.groups[2]?.value?.toIntOrNull() ?: 0
            val totalNeeded = match.groups[3]?.value?.toIntOrNull() ?: 0

            val localName = Minecraft.getInstance().gameProfile.name

            if (playerWhoCompleted != localName && currentProgress < totalNeeded) {
                return false
            }
        }
        return true
    }
}