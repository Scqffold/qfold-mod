package scqffold.qfoldmod.hud

object HudRegistry {
    var isEditing = false
    data class HudEntry(
        val id: String,
        val name: String,
        val anchor: HudAnchor = HudAnchor.TOP_LEFT,
        val isEnabled: () -> Boolean,
        val getX: () -> Int,
        val getY: () -> Int,
        val getScale: () -> Float,
        val setPosition: (x: Int, y: Int, scale: Float) -> Unit,
        val getWidth: () -> Int,
        val getHeight: () -> Int
    )

    private val entries = mutableListOf<HudEntry>()

    fun register(entry: HudEntry) = entries.add(entry)

    fun getEnabled(): List<HudEntry> = entries.filter { it.isEnabled() }

    fun getAll(): List<HudEntry> = entries.toList()
}