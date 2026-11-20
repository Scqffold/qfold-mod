package scqffold.qfoldmod.features.foraging.mechanics.render.torrhus

import scqffold.qfoldmod.features.foraging.mechanics.render.HideCollisionlessFeature
import scqffold.qfoldmod.features.foraging.mechanics.render.Render

object HideCollisionless : HideCollisionlessFeature(
    scope = Render.torrhusCanyonScope.child("hideCollisionless"),
    mode = Render.TORRHUS_CANYON_MODE,
)
