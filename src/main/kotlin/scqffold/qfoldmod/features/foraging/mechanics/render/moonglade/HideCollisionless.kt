package scqffold.qfoldmod.features.foraging.mechanics.render.moonglade

import scqffold.qfoldmod.features.foraging.mechanics.render.HideCollisionlessFeature
import scqffold.qfoldmod.features.foraging.mechanics.render.Render

object HideCollisionless : HideCollisionlessFeature(
    scope = Render.moongladeMarshScope.child("hideCollisionless"),
    mode = Render.MOONGLADE_MARSH_MODE,
)
