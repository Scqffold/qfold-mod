package scqffold.qfoldmod.features.dungeons.mechanics

import scqffold.qfoldmod.core.lifecycle.Feature
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.core.component.DataComponents
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket
import net.minecraft.world.item.ItemStack
import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.core.events.ChatMessageEvent
import scqffold.qfoldmod.core.events.DisconnectEvent
import scqffold.qfoldmod.core.events.onEvent
import scqffold.qfoldmod.core.events.onPacket
import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayerUtils.NAME
import scqffold.qfoldmod.core.utils.minecraft.HudTextRendererUtils
import scqffold.qfoldmod.core.utils.minecraft.PlayerUtils
import scqffold.qfoldmod.core.utils.misc.NumberFormatUtils
import scqffold.qfoldmod.core.utils.skyblock.Floor7PhaseEvent
import scqffold.qfoldmod.core.utils.skyblock.DungeonUtils
import scqffold.qfoldmod.features.dungeons.DungeonsFeatures
import scqffold.qfoldmod.gui.BoolSetting
import scqffold.qfoldmod.gui.MainSetting
import scqffold.qfoldmod.gui.NumberSetting
import scqffold.qfoldmod.hud.HudAnchor
import scqffold.qfoldmod.hud.HudRegistry
import java.util.Base64

object CrystalSpawnTimer : Feature() {
    private val scope = DungeonsFeatures.scope.child("crystalSpawnTimer")

    private const val DEFAULT_SPAWN_DELAY_MS = "2000"
    private const val STUN_HEAD_TEXTURE = "81400f73bbeb7115ec80e035a544caa47cf2cc95d0303ac6229661e050a039ca"

    val pickupRegex = Regex("^($NAME) picked up an Energy Crystal!$")

    @Volatile
    var config: Config = Config()
        private set

    data class Config(
        val position: ConfigManager.GuiItem = ConfigManager.GuiItem()
    )

    private val onlyIfPickedUp = BoolSetting(
        name = "Only show when you pick up a crystal",
        scope = scope,
        key = "onlyIfPickedUp"
    )

    private val spawnDelay = NumberSetting(
        name = "Spawn delay (ms):",
        scope = scope,
        key = "spawnDelayMs",
        default = DEFAULT_SPAWN_DELAY_MS
    )

    override val setting = MainSetting(
        name = "Crystal Spawn Timer",
        description = "Displays a timer until the next set of crystal spawns",
        scope = scope,
        dropdown = listOf(onlyIfPickedUp, spawnDelay)
    )

    private val spawnDelayMs: Long
        get() = spawnDelay.value.toLongOrNull() ?: DEFAULT_SPAWN_DELAY_MS.toLong()

    @Volatile
    private var spawnAtMs = 0L

    private val headWearers = java.util.concurrent.ConcurrentHashMap.newKeySet<Int>()

    @Volatile
    private var pickedUpCrystal = false

    private val dx get() = config.position.x
    private val dy get() = config.position.y
    private val scale get() = config.position.scale

    private fun screenX() = HudTextRendererUtils.screenWidth() / 2 + dx
    private fun screenY() = HudTextRendererUtils.screenHeight() / 2 + dy

    private fun saveGuiPosition(x: Int, y: Int, s: Float) {
        val current = scope.load(Config(), Config::class.java)
        val updated = current.copy(position = ConfigManager.GuiItem(x, y, s))
        scope.save(updated)
        config = updated
    }

    override fun onStart() {
        config = scope.load(Config(), Config::class.java)

        track(HudRegistry.registerElement(
            id = "crystal_spawn_timer",
            name = "Crystal Spawn Timer",
            anchor = HudAnchor.CENTER,
            feature = setting,
            getX = { screenX() },
            getY = { screenY() },
            getScale = { scale },
            setPosition = { x, y, s ->
                saveGuiPosition(
                    x - HudTextRendererUtils.screenWidth() / 2,
                    y - HudTextRendererUtils.screenHeight() / 2,
                    s
                )
            },
            getWidth = { (HudTextRendererUtils.textRenderer.width(text(msLeft())) * scale).toInt() },
            getHeight = { (HudTextRendererUtils.textRenderer.lineHeight * scale).toInt() },
            draw = { graphics -> draw(graphics) }
        ))

        track(onPacket<ClientboundSetEquipmentPacket> { packet ->
            if (!active || DungeonUtils.phase != 1) return@onPacket
            if (packet.slots.none { isLaserHead(it.second) }) {
                headWearers.remove(packet.entity)
                return@onPacket
            }
            if (headWearers.add(packet.entity)) spawnAtMs = System.currentTimeMillis() + spawnDelayMs
        })

        track(onPacket<ClientboundRemoveEntitiesPacket> { packet ->
            if (!active) return@onPacket
            packet.entityIds.forEach { headWearers.remove(it) }
        })

        track(onEvent<ChatMessageEvent> { event ->
            if (!active || DungeonUtils.phase != 1) return@onEvent
            val message = event.message.trim()
            val pickup = pickupRegex.matchEntire(message) ?: return@onEvent
            if (pickup.groupValues[1] == PlayerUtils.username) pickedUpCrystal = true
        })

        track(onEvent<Floor7PhaseEvent> { event ->
            if (!active || event.phase != 1) return@onEvent
            pickedUpCrystal = false
            headWearers.clear()
        })

        track(onEvent<DisconnectEvent> { if (active) spawnAtMs = 0L })
    }

    override fun onStop() {
        spawnAtMs = 0L
        pickedUpCrystal = false
        headWearers.clear()
    }

    fun isLaserHead(stack: ItemStack): Boolean {
        val profile = stack.get(DataComponents.PROFILE) ?: return false
        return profile.partialProfile().properties().get("textures").any { property ->
            runCatching { String(Base64.getDecoder().decode(property.value())) }.getOrNull()
                ?.contains(STUN_HEAD_TEXTURE) == true
        }
    }

    private fun msLeft() = spawnAtMs - System.currentTimeMillis()

    private fun text(ms: Long) = "§d${NumberFormatUtils.formatMs(ms.coerceAtLeast(0))}"

    private fun draw(graphics: GuiGraphicsExtractor) {
        val ms = msLeft()
        if (HudRegistry.isEditing) {
            drawText(graphics, text(ms))
            return
        }
        if (!active || ms <= 0 || DungeonUtils.phase != 1) return
        if (onlyIfPickedUp.value && !pickedUpCrystal) return
        drawText(graphics, text(ms))
    }

    private fun drawText(graphics: GuiGraphicsExtractor, text: String) {
        val pose = graphics.pose()
        pose.pushMatrix()
        pose.scale(scale, scale)
        val drawX = (screenX() / scale).toInt() - HudTextRendererUtils.textRenderer.width(text) / 2
        val drawY = (screenY() / scale).toInt() - HudTextRendererUtils.textRenderer.lineHeight / 2
        HudTextRendererUtils.drawText(graphics, text, drawX, drawY)
        pose.popMatrix()
    }
}
