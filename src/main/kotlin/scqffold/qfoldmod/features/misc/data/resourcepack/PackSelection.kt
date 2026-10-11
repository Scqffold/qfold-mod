package scqffold.qfoldmod.features.misc.data.resourcepack

import net.minecraft.client.Minecraft

object PackSelection {
    private fun id(fileName: String) = "file/$fileName"

    fun current(): String? =
        Minecraft.getInstance().resourcePackRepository.selectedIds
            .firstOrNull { it.startsWith("file/") && LocalPack.OWN_FILE.matches(it.removePrefix("file/")) }
            ?.removePrefix("file/")

    fun swap(oldName: String, newName: String) {
        val mc = Minecraft.getInstance()
        val repo = mc.resourcePackRepository
        repo.reload()
        val selected = repo.selectedIds.toMutableList()
        val slot = selected.indexOf(id(oldName))
        if (slot < 0) return
        selected[slot] = id(newName)
        repo.setSelected(selected)
        mc.options.updateResourcePacks(repo)
    }
}