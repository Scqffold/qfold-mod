package scqffold.qfoldmod.core.utils.hypixel

import scqffold.qfoldmod.core.utils.hypixel.HypixelPlayerUtils.PLAYER

object PartyMessages {
    private val CHANGE_PATTERNS = listOf(
        Regex("""^You have joined $PLAYER's party!$"""),
        Regex("""^$PLAYER joined the party\.$"""),
        Regex("""^You left the party\.$"""),
        Regex("""^$PLAYER has left the party\.$"""),
        Regex("""^$PLAYER has been removed from the party\.$"""),
        Regex("""^You have been kicked from the party by $PLAYER$"""),
        Regex("""^Kicked $PLAYER because they were offline\.$"""),
        Regex("""^$PLAYER was removed from your party because they disconnected\.$"""),
        Regex("""^$PLAYER has disbanded the party!$"""),
        Regex("""^The party was disbanded because (?:all invites expired and the party was empty|the party leader disconnected)\.$"""),
        Regex("""^The party was transferred to $PLAYER (?:by|because) $PLAYER(?: left)?$"""),
        Regex("""^$PLAYER has promoted $PLAYER to Party (?:Leader|Moderator)$"""),
        Regex("""^You are not this party's leader!$"""),

        // Party Finder
        Regex("""^Party Finder > Your party has been queued in the dungeon finder!$"""),
        Regex("""^Party Finder > $PLAYER joined the .*$"""),
    )

    fun isPartyChange(message: String): Boolean =
        CHANGE_PATTERNS.any { it.matches(message) }
}