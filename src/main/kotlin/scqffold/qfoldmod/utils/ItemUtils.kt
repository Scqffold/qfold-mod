package scqffold.qfoldmod.utils

import net.minecraft.core.component.DataComponents
import net.minecraft.nbt.CompoundTag
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import scqffold.qfoldmod.QFoldMod.logger
import kotlin.jvm.optionals.getOrNull

object ItemUtils {

    val ItemStack.customData: CompoundTag get() = getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()

    val ItemStack?.skyblockId: String
        get() {
            if (this == null || this.isEmpty) return ""
            val customData = this.customData
            var sbItemID: String? = null
            if (customData.contains("id")) sbItemID = customData.getString("id").getOrNull()?.replace(":", "-")
            return sbItemID.orEmpty()
        }

    val ItemStack.skyblockUuid: String?
        get() {
            if (this.isEmpty) return null
            val customData = this.customData
            if (!customData.contains("uuid")) return null
            val uuid = customData.getString("uuid").getOrNull()
            return uuid?.takeIf { it.isNotBlank() }
        }

    inline fun <reified T> ItemStack.skyblockData(tag: String): T? {
        if (this.isEmpty) return null
        val customData = this.customData
        if (!customData.contains(tag)) return null
        return when (T::class) {
            String::class -> customData.getString(tag).getOrNull()?.takeIf { it.isNotBlank() } as T?
            Long::class -> customData.getLong(tag).getOrNull() as T?
            Int::class -> customData.getInt(tag).getOrNull() as T?
            Float::class -> customData.getFloat(tag).getOrNull() as T?
            Double::class -> customData.getDouble(tag).getOrNull() as T?
            Boolean::class -> customData.getBoolean(tag).getOrNull() as T?
            else -> null
        }
    }
}