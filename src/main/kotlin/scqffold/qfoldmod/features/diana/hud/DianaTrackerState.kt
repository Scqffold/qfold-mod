package scqffold.qfoldmod.features.diana.hud

import scqffold.qfoldmod.config.DianaConfig
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.features.diana.DianaFeatures
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature
import scqffold.qfoldmod.gui.FeatureRegistry

object DianaTrackerState {

    enum class State { STOPPED, STANDBY, RUNNING }

    var state: State = State.STOPPED
        private set

    val isRunning get() = state == State.RUNNING
    val isStandby get() = state == State.STANDBY
    val isStopped get() = state == State.STOPPED

    private var elapsedMs: Long = 0L
    private var startTimeMs: Long = 0L
    private var autoStopAtMs: Long = -1L
    private var lastBurrowMs: Long = -1L

    private const val STANDBY_TIMEOUT_MS = 60_000L

    private var currentSession = DianaConfig.SessionConfig()

    fun init() {
        currentSession = DianaConfig.loadDianaSession()
        elapsedMs = currentSession.elapsedMs
    }

    fun getSession() = currentSession

    fun updateSession(session: DianaConfig.SessionConfig) {
        currentSession = session
    }

    fun start(autoStopSeconds: Long = -1L) {
        state = State.STANDBY
        autoStopAtMs = if (autoStopSeconds > 0) elapsedMs + (autoStopSeconds * 1000L) else -1L
        save()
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
        autoStopAtMs = -1L
        lastBurrowMs = -1L
        save()
    }

    fun reset() {
        state = State.STOPPED
        elapsedMs = 0L
        startTimeMs = 0L
        autoStopAtMs = -1L
        lastBurrowMs = -1L
        BurrowSpeedFeature.resetSession()
        currentSession = DianaConfig.SessionConfig()
        save()
    }

    fun onBurrowDug() {
        val now = System.currentTimeMillis()
        if (state == State.STANDBY) {
            state = State.RUNNING
            startTimeMs = now
            BurrowSpeedFeature.onTrackerStart()
        }
        lastBurrowMs = now
    }

    fun tick() {
        if (!FeatureRegistry.isCategoryEnabled(DianaFeatures.category)) {
            if (state == State.RUNNING) stop()
            return
        }
        if (state != State.RUNNING) return
        val now = System.currentTimeMillis()
        if (autoStopAtMs != -1L && getElapsedMs() >= autoStopAtMs) {
            stop()
            ChatUtils.sendMessage("§eTimer stopped automatically.")
            return
        }
        if (lastBurrowMs != -1L && now - lastBurrowMs >= STANDBY_TIMEOUT_MS) {
            pause()
            elapsedMs -= 60000
            ChatUtils.sendMessage("§eTracker automatically paused.")
        }
    }

    fun save() {
        DianaConfig.saveDianaSession(currentSession.copy(elapsedMs = getElapsedMs()))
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