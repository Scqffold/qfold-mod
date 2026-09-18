package scqffold.qfoldmod.core.utils

object TextFormatUtils {
    private val legacyColorCodeRegex = Regex("§[0-9a-fk-or]")
    fun strip(text: String): String = text.replace(legacyColorCodeRegex, "")
}