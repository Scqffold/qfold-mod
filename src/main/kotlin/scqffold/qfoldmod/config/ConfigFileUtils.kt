package scqffold.qfoldmod.config

import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive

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
            ConfigManager.backupUnreadable(file, e)
            file.writeText(ConfigManager.gson.toJson(default))
            default
        }
    }

    fun <T> save(file: java.io.File, value: T) {
        file.writeText(ConfigManager.gson.toJson(value))
    }

    private fun resolveParentForWrite(root: JsonObject, parts: List<String>): JsonObject {
        var node = root
        for (part in parts) {
            if (!node.has(part) || !node.get(part).isJsonObject) {
                node.add(part, JsonObject())
            }
            node = node.getAsJsonObject(part)
        }
        return node
    }

    private fun resolveParentForRead(root: JsonObject, parts: List<String>): JsonObject? {
        var node = root
        for (part in parts) {
            val child = node.get(part) ?: return null
            if (!child.isJsonObject) return null
            node = child.asJsonObject
        }
        return node
    }

    fun getLeafPrimitive(root: JsonObject, path: String): JsonPrimitive? {
        val parts = path.split(".")
        val parent = resolveParentForRead(root, parts.dropLast(1)) ?: return null
        val leaf = parent.get(parts.last()) ?: return null
        return leaf.takeIf { it.isJsonPrimitive }?.asJsonPrimitive
    }

    private fun setLeaf(root: JsonObject, path: String, apply: JsonObject.(key: String) -> Unit) {
        val parts = path.split(".")
        val parent = resolveParentForWrite(root, parts.dropLast(1))
        parent.apply(parts.last())
    }

    @Suppress("UNCHECKED_CAST")
    fun <T> getValue(root: JsonObject, path: String, default: T): T {
        val leaf = getLeafPrimitive(root, path) ?: return default
        return when (default) {
            is Boolean -> (if (leaf.isBoolean) leaf.asBoolean else default) as T
            is String -> (if (leaf.isString) leaf.asString else default) as T
            else -> default
        }
    }

    fun <T> setValue(root: JsonObject, path: String, value: T) {
        setLeaf(root, path) { key ->
            when (value) {
                is Boolean -> addProperty(key, value)
                is String -> addProperty(key, value)
                else -> throw IllegalArgumentException("ConfigFileUtils.setValue: unsupported type ${value?.let { it::class.simpleName }}")
            }
        }
    }

    inline fun <reified T> hasValue(root: JsonObject, path: String): Boolean {
        val leaf = getLeafPrimitive(root, path) ?: return false
        return when (T::class) {
            Boolean::class -> leaf.isBoolean
            String::class -> leaf.isString
            else -> false
        }
    }

    fun setNestedObject(root: JsonObject, path: String, value: JsonObject) {
        if (path.isEmpty()) {
            for ((key, element) in value.entrySet()) root.add(key, element)
            return
        }
        val parts = path.split(".")
        val parent = resolveParentForWrite(root, parts.dropLast(1))
        parent.add(parts.last(), value)
    }
}