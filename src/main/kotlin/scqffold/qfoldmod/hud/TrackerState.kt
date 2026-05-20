package scqffold.qfoldmod.tracker

import scqffold.qfoldmod.config.ConfigManager

object TrackerState {

    var isRunning: Boolean = false
        private set

    private var elapsedMs: Long = 0L
    private var startTimeMs: Long = 0L

    fun start() {
        if (isRunning) return
        isRunning = true
        startTimeMs = System.currentTimeMillis()
    }

    fun stop() {
        if (!isRunning) return
        elapsedMs += System.currentTimeMillis() - startTimeMs
        isRunning = false
    }

    fun reset() {
        isRunning = false
        elapsedMs = 0L
        startTimeMs = 0L
        ConfigManager.resetProfitCounts()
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