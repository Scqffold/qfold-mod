package scqffold.qfoldmod.features.diana.hud

import net.hypixel.modapi.packet.impl.clientbound.event.ClientboundLocationPacket
import net.minecraft.client.Minecraft
import scqffold.qfoldmod.config.diana.DianaSession
import scqffold.qfoldmod.core.events.onHypixelEventPacket
import scqffold.qfoldmod.core.utils.minecraft.ChatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.features.diana.mechanics.MobTracker
import scqffold.qfoldmod.features.diana.mechanics.ProfitTracker
import scqffold.qfoldmod.gui.MainSetting

object DianaTrackerState {
    private val scope = DianaFeatures.scope.child("trackers")

    val feature: MainSetting by lazy {
        MainSetting(
            name = "Trackers",
            description = "Enables Diana session tracking",
            scope = scope,
            dropdown = listOf(ProfitTracker.feature, MobTracker.feature)
        )
    }

    enum class State { STOPPED, STANDBY, RUNNING }

    var state: State = State.STOPPED
        private set

    val isRunning get() = state == State.RUNNING
    val isStopped get() = state == State.STOPPED

    private var elapsedMs: Long = 0L
    private var startTimeMs: Long = 0L
    private var lastBurrowMs: Long = -1L

    private const val STANDBY_TIMEOUT_MS = 60_000L

    private var currentSession = DianaSession.SessionConfig()

    fun init() {
        currentSession = DianaSession.sessionConfig
        elapsedMs = currentSession.elapsedMs

        onHypixelEventPacket<ClientboundLocationPacket> {
            Minecraft.getInstance().execute {
                if (state == State.RUNNING) {
                    pause()
                }
            }
        }
    }

    fun getSession() = currentSession

    fun updateSession(session: DianaSession.SessionConfig) {
        currentSession = session
    }

    fun start() {
        if (state == State.STANDBY) {
            state = State.RUNNING
            startTimeMs = System.currentTimeMillis()
            if (lastBurrowMs != -1L) {
                lastBurrowMs = System.currentTimeMillis()
            }
            BurrowSpeedFeature.onTrackerStart()
        }
    }

    fun pause() {
        if (state == State.RUNNING) {
            elapsedMs += System.currentTimeMillis() - startTimeMs
        }
        state = State.STANDBY
        save()
    }

    fun stop() {
        if (state == State.RUNNING) {
            elapsedMs += System.currentTimeMillis() - startTimeMs
        }
        state = State.STOPPED
        lastBurrowMs = -1L
        save()
    }

    fun reset() {
        state = State.STOPPED
        elapsedMs = 0L
        startTimeMs = 0L
        lastBurrowMs = -1L
        BurrowSpeedFeature.resetSession()
        currentSession = DianaSession.SessionConfig()
        save()
    }

    fun onBurrowDug() {
        if (isStopped) return
        start()
        lastBurrowMs = System.currentTimeMillis()
    }

    fun tick() {
        val trackerEnabled = scope.getValue("enabled", default = false)
        if (!trackerEnabled) {
            if (state != State.STOPPED) stop()
            return
        }

        if (state == State.STOPPED) {
            state = State.STANDBY
        }

        if (state != State.RUNNING) return

        val now = System.currentTimeMillis()
        if (lastBurrowMs != -1L && now - lastBurrowMs >= STANDBY_TIMEOUT_MS) {
            pause()
            elapsedMs -= STANDBY_TIMEOUT_MS
            ChatUtils.sendMessage("§eTracker paused.")
        }
    }

    fun save() {
        DianaSession.save(currentSession.copy(elapsedMs = getElapsedMs()))
    }

    fun getElapsedMs(): Long {
        return if (state == State.RUNNING) elapsedMs + (System.currentTimeMillis() - startTimeMs)
        else elapsedMs
    }

    fun getFormattedTime(): String {
        val total = getElapsedMs() / 1000
        val hours = total / 3600
        val minutes = (total % 3600) / 60
        val seconds = total % 60
        return "%02d:%02d:%02d".format(hours, minutes, seconds)
    }
}