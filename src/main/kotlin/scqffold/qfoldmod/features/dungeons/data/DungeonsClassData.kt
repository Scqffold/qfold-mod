package scqffold.qfoldmod.features.dungeons.data

data class DungeonsClassData(
    val dungeonClass: DungeonsClass,
    val targetLevel: Int, // The "Progress to Level X" value parsed from the lore
    val currentXp: Long,  // The current active loose progress XP inside that level
    val targetXp: Long   // The total XP required to finish that specific level
) {

    companion object {
        private val LEVEL_REGEX = """Progress to Level (\d+)""".toRegex()
        private val XP_REGEX = """([\d,]+)/([\d,]+)""".toRegex()

        fun fromLore(dungeonClass: DungeonsClass, displayName: String, loreList: List<String>): DungeonsClassData? {
            val cleanDisplayName = displayName.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()
            val maxLevelPattern = """${dungeonClass.displayName}\s+50""".toRegex(RegexOption.IGNORE_CASE)
            if (maxLevelPattern.containsMatchIn(cleanDisplayName)) {
                return DungeonsClassData(dungeonClass, 50, 0L, 0L)
            }
            var extractedTargetLevel = 0
            var extractedCurrentXp = 0L
            var extractedTargetXp = 0L

            for (rawLine in loreList) {
                val cleanLine = rawLine.replace("§[0-9a-fk-orxX]".toRegex(), "").trim()
                if (cleanLine.contains("Progress to Level")) {
                    LEVEL_REGEX.find(cleanLine)?.let { match ->
                        extractedTargetLevel = match.groupValues[1].toIntOrNull() ?: 0
                    }
                    continue
                }
                if (cleanLine.contains("/")) {
                    val sanitizedLine = cleanLine.replace(",", "") // Strip commas for safe number casting
                    XP_REGEX.find(sanitizedLine)?.let { match ->
                        extractedCurrentXp = match.groupValues[1].toLongOrNull() ?: 0L
                        extractedTargetXp = match.groupValues[2].toLongOrNull() ?: 0L
                    }
                }
            }
            if (extractedTargetLevel == 0) return null
            return DungeonsClassData(dungeonClass, extractedTargetLevel, extractedCurrentXp, extractedTargetXp)
        }
    }
}