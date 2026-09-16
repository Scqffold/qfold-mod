package scqffold.qfoldmod.config

import com.google.gson.JsonObject

object ConfigFileUtils {
    fun <T> loadMerged(file: java.io.File, default: T, type: Class<T>): T {
        // unchanged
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

    /** Reads a boolean at a dot-path, returning [default] if any segment is missing or not a boolean. */
    fun getBoolean(root: JsonObject, path: String, default: Boolean): Boolean {
        var node: JsonObject = root
        val parts = path.split(".")
        for (part in parts.dropLast(1)) {
            node = node.getAsJsonObject(part) ?: return default
        }
        val leaf = node.get(parts.last()) ?: return default
        return if (leaf.isJsonPrimitive) leaf.asBoolean else default
    }

    fun hasBoolean(root: JsonObject, path: String): Boolean {
        var node: JsonObject = root
        val parts = path.split(".")
        for (part in parts.dropLast(1)) {
            val child = node.get(part) ?: return false
            if (!child.isJsonObject) return false
            node = child.asJsonObject
        }
        val leaf = node.get(parts.last()) ?: return false
        return leaf.isJsonPrimitive && leaf.asJsonPrimitive.isBoolean
    }

    /** Replaces the JsonObject at a dot-path wholesale, creating missing intermediate objects. */
    fun setNestedObject(root: JsonObject, path: String, value: JsonObject) {
        if (path.isEmpty()) {
            for ((key, element) in value.entrySet()) root.add(key, element)
            return
        }
        val parts = path.split(".")
        var node = root
        for (part in parts.dropLast(1)) {
            if (!node.has(part) || !node.get(part).isJsonObject) node.add(part, JsonObject())
            node = node.getAsJsonObject(part)
        }
        node.add(parts.last(), value)
    }
}