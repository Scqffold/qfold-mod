package scqffold.qfoldmod.config

class ConfigScope(private val path: String) {
    fun child(key: String): ConfigScope = ConfigScope(if (path.isEmpty()) key else "$path.$key")

    fun getBoolean(key: String, default: Boolean = false): Boolean =
        ConfigManager.getBoolean(fullPath(key), default)

    fun setBoolean(key: String, value: Boolean) =
        ConfigManager.setBoolean(fullPath(key), value)

    fun ensureBoolean(key: String, default: Boolean) {
        ConfigManager.ensureBoolean(fullPath(key), default)
    }

    fun <T> load(default: T, type: Class<T>): T = ConfigManager.loadAt(path, default, type)

    fun <T> save(value: T) = ConfigManager.saveAt(path, value)

    private fun fullPath(key: String) = if (path.isEmpty()) key else "$path.$key"
}