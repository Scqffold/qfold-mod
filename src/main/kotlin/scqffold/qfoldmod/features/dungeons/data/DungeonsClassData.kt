package scqffold.qfoldmod.features.dungeons.data

data class DungeonsClassData(
    val dungeonClass: DungeonsClass,
    val currentLevel: Int,
    val currentXp: Long
) {

    companion object {
        fun fromLore(clazz: DungeonsClass, displayName: String, loreLines: List<String>): DungeonsClassData {
            val cleanName = displayName.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()
            val parts = cleanName.split(" ")

            val currentLevel = if (parts.size >= 2) parts[1].toIntOrNull() ?: 0 else 0

            if (currentLevel >= 50) {
                return DungeonsClassData(
                    dungeonClass = clazz,
                    currentLevel = 50,
                    currentXp = 0L
                )
            }

            var currentXpProgress = 0L
            for (line in loreLines) {
                val cleanLine = line.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()

                if (cleanLine.contains("/") && !cleanLine.contains("Progress to")) {
                    val rawLeftXp = cleanLine.split("/")[0].split(".")[0]
                    currentXpProgress = rawLeftXp.replace("[^0-9]".toRegex(), "").toLongOrNull() ?: 0L
                    break
                }
            }

            return DungeonsClassData(
                dungeonClass = clazz,
                currentLevel = currentLevel,
                currentXp = currentXpProgress
            )
        }
    }
}