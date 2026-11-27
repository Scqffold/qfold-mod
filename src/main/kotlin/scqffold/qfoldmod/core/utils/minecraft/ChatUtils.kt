package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import java.util.Optional
import scqffold.qfoldmod.QFoldMod.mc
import scqffold.qfoldmod.mixin.ChatComponentAccessor

object ChatUtils {
    fun regex(message: String, regex: Regex): List<String>? {
        val matchResult = regex.find(message) ?: return null
        return matchResult.groupValues.drop(1)
    }

    fun sendMessage(message: String) {
        mc.schedule { mc.gui.hud.chat.addClientSystemMessage(Component.literal("§8[§6QF§8] §r$message")) }
    }

    fun sendComponent(component: Component) {
        if (mc.isSameThread) mc.gui.hud.chat.addClientSystemMessage(component)
        else mc.schedule { mc.gui.hud.chat.addClientSystemMessage(component) }
    }

    fun trimStart(component: Component): MutableComponent {
        val result = Component.empty()
        var trimming = true
        component.visit({ style: Style, text: String ->
            var piece = text
            if (trimming) {
                val kept = StringBuilder()
                var i = 0
                while (i < piece.length) {
                    val c = piece[i]
                    if (c == '§' && i + 1 < piece.length) {
                        kept.append(c).append(piece[i + 1])
                        i += 2
                    } else if (c.isWhitespace()) {
                        i++
                    } else break
                }
                if (i < piece.length) trimming = false
                piece = kept.toString() + piece.substring(i)
            }
            if (piece.isNotEmpty()) result.append(Component.literal(piece).withStyle(style))
            Optional.empty<Unit>()
        }, Style.EMPTY)
        return result
    }

    fun removeLastMessageIf(predicate: (Component) -> Boolean): Boolean {
        val chat = mc.gui.hud.chat as ChatComponentAccessor
        val messages = chat.`qfold$getAllMessages`()
        val last = messages.firstOrNull() ?: return false
        if (!predicate(last.content())) return false
        messages.removeFirst()
        chat.`qfold$refreshTrimmedMessages`()
        return true
    }

    fun colorAt(component: Component, index: Int): TextColor? {
        var pos = 0
        var result: TextColor? = null
        component.visit({ style: Style, text: String ->
            var color = style.color
            var i = 0
            while (i < text.length) {
                if (text[i] == '§' && i + 1 < text.length) {
                    val format = ChatFormatting.getByCode(text[i + 1])
                    if (format == ChatFormatting.RESET) color = null
                    else TextColor.fromLegacyFormat(format ?: ChatFormatting.RESET)?.let { color = it }
                    i += 2
                    continue
                }
                if (pos == index) {
                    result = color
                    return@visit Optional.of(Unit)
                }
                pos++
                i++
            }
            Optional.empty<Unit>()
        }, Style.EMPTY)
        return result
    }

    fun hoverEventOf(component: Component): HoverEvent? =
        component.visit({ style: Style, _: String -> Optional.ofNullable(style.hoverEvent) }, Style.EMPTY).orElse(null)
}
