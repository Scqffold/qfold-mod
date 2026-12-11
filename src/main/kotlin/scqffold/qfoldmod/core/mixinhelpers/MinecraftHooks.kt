package scqffold.qfoldmod.core.mixinhelpers

import scqffold.qfoldmod.core.events.ListenerList

object MinecraftHooks {
    val bowRelease = ListenerList<() -> Unit>()

    @JvmStatic
    fun onBowRelease() = bowRelease.forEach { it() }
}
