package scqffold.qfoldmod.config

import scqffold.qfoldmod.core.events.Subscription

class ConfigScope(private val path: String, val manager: ConfigManager = ConfigManager.main) {
    fun child(key: String): ConfigScope = ConfigScope(if (path.isEmpty()) key else "$path.$key", manager)

    fun <T> get(key: String, default: T): T =
        manager.getValue(fullPath(key), default)

    internal fun <T> set(key: String, value: T) =
        manager.setValue(fullPath(key), value)

    inline fun <reified T> has(key: String): Boolean = manager.hasValue<T>(fullPath(key))

    internal inline fun <reified T> ensure(key: String, default: T) = manager.ensureValue(fullPath(key), default)

    fun onChange(listener: (key: String) -> Unit): Subscription {
        val prefix = if (path.isEmpty()) "" else "$path."
        return manager.onChange { changed -> if (changed.startsWith(prefix)) listener(changed.removePrefix(prefix)) }
    }

    internal fun <T> load(default: T, type: Class<T>): T = manager.loadAt(path, default, type)
    internal fun <T> save(value: T) = manager.saveAt(path, value)

    fun fullPath(key: String) = if (path.isEmpty()) key else "$path.$key"
}
