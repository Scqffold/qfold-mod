package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.resources.Identifier
import scqffold.qfoldmod.core.events.ListenerList

object TooltipRenderHooks {
    // (computed sprite, "background" | "frame") -> replacement
    val tooltipSprite = ListenerList<(Identifier?, String) -> Identifier?>()

    @JvmStatic
    fun tooltipSprite(computed: Identifier?, kind: String): Identifier? =
        tooltipSprite.firstNotNullOrNull { it(computed, kind) }
}
