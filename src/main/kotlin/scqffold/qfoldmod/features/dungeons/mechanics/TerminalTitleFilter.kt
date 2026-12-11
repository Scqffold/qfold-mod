package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import scqffold.qfoldmod.core.mixinhelpers.HudHooks
import net.minecraft.network.chat.Component
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.MainSetting

object TerminalTitleFilter : Feature() {
    private val scope = DungeonsFeatures.scope.child("terminalTitleFilter")

    override val setting = MainSetting(
        name = "Terminal Title Filter",
        description = "Hides titles from other players in phase 3",
        scope = scope
    )

    private val TerminalSubtitleRegex = Regex("^(\\w+) (?:activated|completed) a (?:terminal|device|lever)! \\((\\d+)/(\\d+)\\)$")

    override fun onStart() {
        track(HudHooks.titleFilters.add(::processTitle))
    }

    private fun processTitle(component: Component?): Boolean {
        if (!active) return true
        if (component == null) return true

        val rawText = component.string
        val cleanText = rawText.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()

        if (cleanText.isEmpty() && rawText.isEmpty()) return true

        val match = TerminalSubtitleRegex.find(cleanText)
        if (match != null) {
            val playerWhoCompleted = match.groups[1]?.value ?: ""
            val currentProgress = match.groups[2]?.value?.toIntOrNull() ?: 0
            val totalNeeded = match.groups[3]?.value?.toIntOrNull() ?: 0

            if (playerWhoCompleted != PlayerUtils.username && currentProgress < totalNeeded) {
                return false
            }
        }
        return true
    }
}