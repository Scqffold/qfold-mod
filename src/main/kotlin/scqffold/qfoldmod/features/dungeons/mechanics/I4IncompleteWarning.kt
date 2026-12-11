package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.minecraft.client.Minecraft
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.decoration.ArmorStand
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.Vec3
import scqffold.qfoldmod.core.events.ClientTickEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.hypixel.HypixelPartyUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.minecraft.TitleUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.core.utils.skyblock.Phase3ActionEvent
import scqffold.qfoldmod.core.utils.skyblock.Phase3Utils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object I4IncompleteWarning : Feature() {
    private val scope = DungeonsFeatures.scope.child("i4Warning")

    private const val CHECK_DELAY_MS = 100L
    private const val SEARCH_RADIUS = 5.0
    private val i4Device = Vec3(63.5, 127.0, 35.5)

    private val sendToParty = BoolSetting(
        name = "Send to party chat",
        scope = scope,
        key = "sendToParty"
    )

    override val setting = MainSetting(
        name = "I4 Incomplete Warning",
        description = "Sends a warning if I4 is not complete when the last section starts",
        scope = scope,
        dropdown = listOf(sendToParty)
    )

    private var checkAtMs = -1L

    override fun onStart() {
        track(onEvent<Phase3ActionEvent> { event ->
            if (!active || !event.sectionCleared || Phase3Utils.section != 4) return@onEvent
            Minecraft.getInstance().execute { if (active) checkAtMs = System.currentTimeMillis() + CHECK_DELAY_MS }
        })

        track(onEvent<ClientTickEvent> { if (active) tick() })
    }

    override fun onStop() {
        checkAtMs = -1L
    }

    private fun tick() {
        if (checkAtMs < 0) return
        if (DungeonUtils.phase != 3 || !active) {
            checkAtMs = -1L
            return
        }
        if (System.currentTimeMillis() < checkAtMs) return

        when (deviceState()) {
            "Active" -> checkAtMs = -1L
            "Inactive" -> {
                checkAtMs = -1L
                warn()
            }
        }
    }

    private fun deviceState(): String? {
        val level = Minecraft.getInstance().level ?: return null
        val box = AABB.ofSize(i4Device, SEARCH_RADIUS * 2, SEARCH_RADIUS * 2, SEARCH_RADIUS * 2)
        val names = level.getEntitiesOfClass(ArmorStand::class.java, box) {
            it.distanceToSqr(i4Device) <= SEARCH_RADIUS * SEARCH_RADIUS && it.hasCustomName()
        }.map { TextFormatUtils.strip(it.customName!!.string).trim() }
        return when {
            "Active" in names -> "Active"
            "Inactive" in names -> "Inactive"
            else -> null
        }
    }

    private fun warn() {
        TitleUtils.showTitle(title = "§cI4 Incomplete")
        SoundUtils.playSound(SoundEvents.NOTE_BLOCK_PLING)
        if (sendToParty.value) {
            HypixelPartyUtils.sendPartyChat("I4 Incomplete!")
        }
    }
}
