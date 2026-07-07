package scqffold.qfoldmod.features.diana.hud

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.DianaConfig
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature

object DianaTrackerState {

    enum class State { STOPPED, STANDBY, RUNNING }

    var state: State = State.STOPPED
        private set

    val isRunning get() = state == State.RUNNING
    val isStopped get() = state == State.STOPPED

    private var elapsedMs: Long = 0L
    private var startTimeMs: Long = 0L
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

    fun start() {
        if (state == State.STANDBY) {
            state = State.RUNNING
            startTimeMs = System.currentTimeMillis()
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
        currentSession = DianaConfig.SessionConfig()
        save()
    }

    fun onBurrowDug() {
        start()
        lastBurrowMs = System.currentTimeMillis()
    }

    fun tick() {
        val trackerEnabled = ConfigManager.mainConfig.runtimeToggles.diana.trackers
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