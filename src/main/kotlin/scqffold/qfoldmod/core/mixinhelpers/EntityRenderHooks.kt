package scqffold.qfoldmod.core.mixinhelpers

import net.minecraft.world.entity.Entity
import scqffold.qfoldmod.core.events.ListenerList

object EntityRenderHooks {
    val hideEntity = ListenerList<(Entity) -> Boolean>()

    @JvmStatic
    fun shouldHide(entity: Entity): Boolean = hideEntity.any { it(entity) }
}
