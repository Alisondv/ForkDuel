package com.alison.forkduel.ui.home

import com.alison.forkduel.ChallengeInfo

// Every state the Home screen can be in. A sealed interface means the
// `when` in the UI must handle all four cases, or it won't compile.
sealed interface HomeUiState {

    // The (simulated) network request is in progress.
    data object Loading : HomeUiState

    // The request failed. The UI shows a message and a "Try again" button.
    data object Error : HomeUiState

    // The request worked, but there's nothing to show: either the list came
    // back empty, or the search query didn't match anything.
    // `searchQuery` is used to explain *why* it's empty.
    data class Empty(val searchQuery: String) : HomeUiState

    // The list of duels to display (already filtered by the search query).
    data class Success(val challenges: List<ChallengeInfo>) : HomeUiState
}
