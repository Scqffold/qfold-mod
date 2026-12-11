package scqffold.qfoldmod.config

class ConfigScope(private val path: String, val manager: ConfigManager = ConfigManager.main) {
    fun child(key: String): ConfigScope = ConfigScope(if (path.isEmpty()) key else "$path.$key", manager)

    fun <T> getValue(key: String, default: T): T =
        manager.getValue(fullPath(key), default)

    fun <T> setValue(key: String, value: T) =
        manager.setValue(fullPath(key), value)

    inline fun <reified T> hasValue(key: String): Boolean = manager.hasValue<T>(fullPath(key))

    inline fun <reified T> ensureValue(key: String, default: T) = manager.ensureValue(fullPath(key), default)

    fun <T> load(default: T, type: Class<T>): T = manager.loadAt(path, default, type)
    fun <T> save(value: T) = manager.saveAt(path, value)

    fun fullPath(key: String) = if (path.isEmpty()) key else "$path.$key"
}
