package scqffold.qfoldmod.core.utils.misc

object TextFormatUtils {
    private val legacyColorCodeRegex = Regex("§[0-9a-fk-or]")
    private val ampersandCodeRegex = Regex("&(?=[0-9a-fk-or])")

    fun strip(text: String): String = text.replace(legacyColorCodeRegex, "")

    fun sectionToAmpersand(text: String): String = text.replace('§', '&')
    fun ampersandToSection(text: String): String = ampersandCodeRegex.replace(text, "§")
}