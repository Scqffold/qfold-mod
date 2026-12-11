package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.network.chat.Component
import net.minecraft.world.scores.Objective
import net.minecraft.world.scores.PlayerScoreEntry
import scqffold.qfoldmod.core.events.ListenerList

object HudHooks {
    // Returns false to block the title/subtitle.
    val titleFilters = ListenerList<(Component?) -> Boolean>()
    val sidebarFilters = ListenerList<(Collection<PlayerScoreEntry>, Objective) -> Collection<PlayerScoreEntry>>()

    @JvmStatic
    fun allowTitle(title: Component?): Boolean = !titleFilters.any { !it(title) }

    @JvmStatic
    fun filterSidebar(entries: Collection<PlayerScoreEntry>, objective: Objective): Collection<PlayerScoreEntry> =
        sidebarFilters.fold(entries) { acc, filter -> filter(acc, objective) }
}
