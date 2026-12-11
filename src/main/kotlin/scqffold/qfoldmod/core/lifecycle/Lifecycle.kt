package scqffold.qfoldmod.core.lifecycle

import scqffold.qfoldmod.core.events.Subscription
import scqffold.qfoldmod.gui.MainSetting

abstract class Lifecycle {
    @Volatile
    var active: Boolean = false
        private set

    private val subscriptions = mutableListOf<Subscription>()

    fun start() {
        if (active) return
        active = true
        onStart()
    }

    fun stop() {
        if (!active) return
        active = false
        onStop()
        subscriptions.forEach { it.cancel() }
        subscriptions.clear()
    }

    protected open fun onStart() {}
    protected open fun onStop() {}

    protected fun track(subscription: Subscription): Subscription {
        subscriptions += subscription
        return subscription
    }
}

abstract class Util : Lifecycle()

abstract class Feature : Lifecycle() {
    abstract val setting: MainSetting
}
