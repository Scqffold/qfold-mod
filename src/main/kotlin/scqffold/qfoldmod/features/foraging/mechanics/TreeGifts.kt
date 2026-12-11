package scqffold.qfoldmod.features.foraging.mechanics

import scqffold.qfoldmod.core.events.ClientEvents
import scqffold.qfoldmod.core.lifecycle.Feature
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.sounds.SoundEvent
import net.minecraft.sounds.SoundEvents
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.core.utils.minecraft.SoundUtils
import scqffold.qfoldmod.core.utils.misc.TextFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.ForagingUtils
import scqffold.qfoldmod.core.utils.skyblock.TreeGiftEvent
import scqffold.qfoldmod.features.foraging.ForagingFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting

object TreeGifts : Feature() {
    private val scope = ForagingFeatures.scope.child("treeGifts")

    val includeSpawnedMobs = BoolSetting(
        name = "Include spawned mobs",
        description = "Adds mobs that spawn from trees to the condensed message",
        scope = scope,
        key = "includeSpawnedMobs"
    )

    val condenseMessage = BoolSetting(
        name = "Condense tree gift message",
        scope = scope,
        key = "condenseMessage",
        dropdown = listOf(includeSpawnedMobs)
    )

    val muteSounds = BoolSetting(
        name = "Mute tree gift sounds",
        description = "Mute tree gift sounds sent by the server when you or another player breaks a tree",
        scope = scope,
        key = "muteSounds"
    )

    val playSound = BoolSetting(
        name = "Play sound on tree gift",
        description = "Plays a sound on you when you get a tree gift",
        scope = scope,
        key = "playSound"
    )

    override val setting = MainSetting(
        name = "Tree Gifts",
        description = "Tree gift message and sound settings",
        scope = scope,
        dropdown = listOf(condenseMessage, muteSounds, playSound)
    )

    private val CREAKING_DEATH = SoundEvents.CREAKING_DEATH.location()

    private val giftSound: SoundEvent = SoundEvents.CREAKING_DEATH
    private const val GIFT_VOLUME = 1.0f
    private const val GIFT_PITCH = 1.0f

    private var inGiftMessage = false
    private var pendingGift: TreeGiftEvent? = null
    private var pendingHover: HoverEvent? = null
    private var pendingMob: String? = null
    private val pendingBonusLines = mutableListOf<Component>()
    private var inBonusGift = false

    override fun onStart() {
        track(SoundUtils.registerMute { shouldMute(it.identifier) })
        track(onEvent<TreeGiftEvent> {
            if (!active || !playSound.value) return@onEvent
            SoundUtils.playSound(giftSound, GIFT_VOLUME, GIFT_PITCH)
        })

        track(ClientEvents.allowGameMessage { message, overlay ->
            overlay || allowMessage(message)
        })
    }

    override fun onStop() {
        inGiftMessage = false
        resetPending()
    }

    private fun allowMessage(message: Component): Boolean {
        if (!active || !condenseMessage.value || !ForagingUtils.isOnForagingIsland()) {
            inGiftMessage = false
            resetPending()
            return true
        }
        val line = TextFormatUtils.strip(message.string)

        if (ForagingUtils.treeGiftTitleRegex.matches(line)) {
            ChatUtils.removeLastMessageIf { ForagingUtils.treeGiftSeparatorRegex.matches(TextFormatUtils.strip(it.string)) }
            inGiftMessage = true
            resetPending()
            return false
        }
        if (!inGiftMessage) return true

        ForagingUtils.parseTreeGiftCut(message)?.let {
            pendingGift = it
            return false
        }
        if (ForagingUtils.treeGiftRewardsRegex.matches(line)) {
            pendingHover = ChatUtils.hoverEventOf(message)
            return false
        }
        ForagingUtils.treeGiftSpawnRegex.matchEntire(line)?.let {
            pendingMob = it.groupValues[1]
            inBonusGift = false
            return false
        }
        if (line.isBlank()) return false
        if (ForagingUtils.treeGiftBonusTitleRegex.matches(line)) {
            inBonusGift = true
            return false
        }
        if (inBonusGift && !ForagingUtils.treeGiftSeparatorRegex.matches(line)) {
            pendingBonusLines += ChatUtils.trimStart(message)
            return false
        }

        val separator = ForagingUtils.treeGiftSeparatorRegex.matches(line)
        sendCondensed()
        inGiftMessage = false
        return !separator
    }

    private fun resetPending() {
        pendingGift = null
        pendingHover = null
        pendingMob = null
        pendingBonusLines.clear()
        inBonusGift = false
    }

    private fun sendCondensed() {
        val gift = pendingGift ?: return resetPending()
        val hover = tooltip()
        val mob = pendingMob
        resetPending()
        val text = Component.empty()
            .append(
                Component.literal("${gift.treeType.uppercase()} TREE GIFT")
                    .withStyle(Style.EMPTY.withColor(gift.treeColor).withBold(true))
            )
            .append(Component.literal(" - ").withStyle(ChatFormatting.GRAY))
            .append(Component.literal("${gift.percentText}%").withStyle(Style.EMPTY.withColor(gift.percentColor)))
        if (mob != null && includeSpawnedMobs.value) text.append(Component.literal(" §7(§d$mob§7)"))
        ChatUtils.sendComponent(if (hover != null) text.withStyle(Style.EMPTY.withHoverEvent(hover)) else text)
    }

    private fun tooltip(): HoverEvent? {
        if (pendingBonusLines.isEmpty()) return pendingHover
        val text = Component.empty()
        (pendingHover as? HoverEvent.ShowText)?.let { text.append(it.value()).append("\n\n") }
        pendingBonusLines.forEachIndexed { i, line ->
            if (i > 0) text.append("\n")
            text.append(line)
        }
        return HoverEvent.ShowText(text)
    }

    private fun shouldMute(soundId: Identifier): Boolean {
        if (!active || !muteSounds.value) return false
        return soundId == CREAKING_DEATH && ForagingUtils.isOnForagingIsland()
    }
}
