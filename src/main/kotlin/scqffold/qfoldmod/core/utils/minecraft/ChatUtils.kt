package scqffold.qfoldmod.core.utils.minecraft

import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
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
}
