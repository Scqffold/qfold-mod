package scqffold.qfoldmod.core.utils.misc

object NumberFormatUtils {

    fun formatCoins(value: Double): String {
        return when {
            value >= 1_000_000_000 -> formatSigFigs(value / 1_000_000_000) + "b"
            value >= 1_000_000 -> formatSigFigs(value / 1_000_000) + "m"
            value >= 1_000 -> formatSigFigs(value / 1_000) + "k"
            else -> value.toLong().toString()
        }
    }

    private fun formatSigFigs(value: Double): String {
        return when {
            value >= 1000 -> "%.0f".format(value)
            value >= 100 -> "%.1f".format(value)
            value >= 10 -> "%.2f".format(value)
            else -> "%.3f".format(value)
        }
    }

    fun formatItemCount(value: Long): String {
        return "%,d".format(value)
    }

    fun formatItemRate(value: Double): String {
        return "%,.2f".format(value)
    }

    fun formatTimeSplit(msDiff: Long): String {
        val seconds = msDiff / 1000.0
        val formattedValue = "%.2f".format(Math.abs(seconds))
        if (formattedValue == "0.00") return "§f0.00"
        return when {
            msDiff > 0 -> "§c+$formattedValue"
            else -> "§a-$formattedValue"
        }
    }

    fun formatMs(ms: Long) : String {
        return "%.2f".format(Math.abs(ms / 1000.0))
    }

    fun formatTicks(ticks: Long): String {
        return "%.2f".format(ticks / 20.0)
    }
}