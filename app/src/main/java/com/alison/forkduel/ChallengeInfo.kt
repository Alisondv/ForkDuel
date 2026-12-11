package com.alison.forkduel

import kotlinx.serialization.Serializable

// Immutable model for one daily challenge/duel.
// It is @Serializable for two reasons:
// 1. The (mocked) network response is a JSON list of these, decoded with
//    kotlinx.serialization in ChallengeRepository.
// 2. It travels as the argument of the DuelResultRoute in Navigation 3, and
//    route keys must be serializable so the back stack survives process death.
//
// `difficulty` and `estimatedMinutes` are optional on purpose: not every
// challenge has them, so they're nullable instead of defaulting to a fake
// value like "" or 0. The UI hides them entirely when they're null.
@Serializable
data class ChallengeInfo(
    val id: Int,
    val title: String,
    val opponentUsername: String,
    val difficulty: String? = null,
    val estimatedMinutes: Int? = null,
    val mySolution: SolutionInfo,
    val opponentSolution: SolutionInfo,
    val opponentAttributes: AttributeScores,
    // How many positions the player moves in the ranking after this duel.
    // Positive = climbed (e.g. #42 -> #38 is +4), negative = dropped.
    val rankingDelta: Int
) {
    // The duel is decided by execution time: the faster solution wins.
    // This is a computed property (no backing field), so it's not part of the JSON.
    val playerWon: Boolean
        get() = mySolution.executionTimeMs < opponentSolution.executionTimeMs
}

// One side of the code comparison.
@Serializable
data class SolutionInfo(
    val code: String,
    val executionTimeMs: Double,
    val complexity: String
)

// The five performance attributes shown on the profile and in the comparison.
@Serializable
data class AttributeScores(
    val logic: Int,
    val speed: Int,
    val accuracy: Int,
    val consistency: Int,
    val reading: Int
) {
    val average: Int
        get() = (logic + speed + accuracy + consistency + reading) / 5
}
