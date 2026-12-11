package com.alison.forkduel.data

import com.alison.forkduel.AttributeScores

// The local player's data. Same mocked values the old XML screens used
// (attributes 86/72/92/64/78, ranking #42), now living in code instead of strings.xml.
data class PlayerProfile(
    val username: String,
    val currentRanking: Int,
    val solvedChallenges: Int,
    val attributes: AttributeScores
)

object MockPlayer {
    val profile = PlayerProfile(
        username = "@player-one",
        currentRanking = 42,
        solvedChallenges = 12,
        attributes = AttributeScores(
            logic = 86,
            speed = 72,
            accuracy = 92,
            consistency = 64,
            reading = 78
        )
    )
}
