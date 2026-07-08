package scqffold.qfoldmod.config

import com.google.gson.JsonObject

object ConfigFileUtils {
    fun <T> loadMerged(file: java.io.File, default: T, type: Class<T>): T {
        if (!file.exists()) {
            file.writeText(ConfigManager.gson.toJson(default))
            return default
        }
        return try {
            val defaultJson = ConfigManager.gson.toJsonTree(default).asJsonObject
            val existingJson = ConfigManager.gson.fromJson(file.readText(), JsonObject::class.java)
            ConfigManager.deepMergeJson(defaultJson, existingJson)
            val merged = ConfigManager.gson.fromJson(defaultJson, type)
            file.writeText(ConfigManager.gson.toJson(merged))
            merged
        } catch (e: Exception) {
            e.printStackTrace()
            file.writeText(ConfigManager.gson.toJson(default))
            default
        }
    }

    fun <T> save(file: java.io.File, value: T) {
        file.writeText(ConfigManager.gson.toJson(value))
    }

    /** Sets a dot-path value on [root], creating missing intermediate objects. */
    fun setNestedValue(root: JsonObject, path: String, value: Boolean) {
        val parts = path.split(".")
        var node = root
        for (part in parts.dropLast(1)) {
            if (!node.has(part) || !node.get(part).isJsonObject) {
                node.add(part, JsonObject())
            }
            node = node.getAsJsonObject(part)
        }
        node.addProperty(parts.last(), value)
    }
}