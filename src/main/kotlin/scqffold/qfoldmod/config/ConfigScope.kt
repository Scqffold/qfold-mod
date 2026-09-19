package scqffold.qfoldmod.config

class ConfigScope(private val path: String) {
    fun child(key: String): ConfigScope = ConfigScope(if (path.isEmpty()) key else "$path.$key")

    fun <T> getValue(key: String, default: T): T =
        ConfigManager.getValue(fullPath(key), default)

    fun <T> setValue(key: String, value: T) =
        ConfigManager.setValue(fullPath(key), value)

    inline fun <reified T> hasValue(key: String): Boolean = ConfigManager.hasValue<T>(fullPath(key))

    inline fun <reified T> ensureValue(key: String, default: T) = ConfigManager.ensureValue(fullPath(key), default)

    fun <T> load(default: T, type: Class<T>): T = ConfigManager.loadAt(path, default, type)
    fun <T> save(value: T) = ConfigManager.saveAt(path, value)

    fun fullPath(key: String) = if (path.isEmpty()) key else "$path.$key"
}