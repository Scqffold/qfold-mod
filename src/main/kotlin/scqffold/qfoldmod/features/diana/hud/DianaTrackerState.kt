package scqffold.qfoldmod.features.diana.hud

import scqffold.qfoldmod.config.ConfigManager
import scqffold.qfoldmod.config.DianaConfig
import scqffold.qfoldmod.core.utils.ChatUtils
import scqffold.qfoldmod.features.diana.mechanics.BurrowSpeedFeature

object DianaTrackerState {

    var isRunning: Boolean = false
        private set

    private var elapsedMs: Long = 0L
    private var startTimeMs: Long = 0L
    private var autoStopAtMs: Long = -1L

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
        if (!ConfigManager.mainConfig.masterToggles.diana) {
            isRunning = false
            return
        }

        if (isRunning) return
        isRunning = true
        startTimeMs = System.currentTimeMillis()
        autoStopAtMs = if (autoStopSeconds > 0) elapsedMs + (autoStopSeconds * 1000L) else -1L
        BurrowSpeedFeature.onTrackerStart()
        save()
    }

    fun stop() {
        if (!isRunning) return
        elapsedMs += System.currentTimeMillis() - startTimeMs
        isRunning = false
        autoStopAtMs = -1L
        save()
    }

    fun reset() {
        isRunning = false
        elapsedMs = 0L
        startTimeMs = 0L
        autoStopAtMs = -1L
        BurrowSpeedFeature.resetSession()
        currentSession = DianaConfig.SessionConfig()
        save()
    }

    fun tick() {
        if (!ConfigManager.mainConfig.masterToggles.diana) {
            isRunning = false
            return
        }

        if (!isRunning) return
        if (autoStopAtMs != -1L && getElapsedMs() >= autoStopAtMs) {
            stop()
            ChatUtils.sendMessage("§eTimer stopped automatically.")
        }
    }

    fun save() {
        DianaConfig.saveDianaSession(currentSession.copy(elapsedMs = getElapsedMs()))
    }

    fun getElapsedMs(): Long {
        return if (isRunning) elapsedMs + (System.currentTimeMillis() - startTimeMs)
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