package com.alison.forkduel.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alison.forkduel.ChallengeInfo
import com.alison.forkduel.data.ChallengeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import java.io.IOException

// Holds the Home screen state and survives configuration changes (rotation).
// Because the ViewModel is scoped to the Home entry of the Navigation 3 back
// stack, going to DuelResult and back keeps the loaded list instead of reloading.
//
// All constructor params have defaults, so Kotlin generates a no-arg
// constructor and the default viewModel() factory can create it.
class HomeViewModel(
    private val repository: ChallengeRepository = ChallengeRepository()
) : ViewModel() {

    // Private mutable state, exposed to the UI as a read-only StateFlow.
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Full, unfiltered list from the last successful load (null = not loaded yet).
    private var loadedChallenges: List<ChallengeInfo>? = null

    init {
        loadChallenges()
    }

    // Called on start and by the "Try again" button.
    fun loadChallenges() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                loadedChallenges = repository.fetchDailyChallenges()
                applySearchFilter()
            } catch (exception: IOException) {
                // Network failure (simulated). Only the state changes;
                // nothing is logged.
                _uiState.value = HomeUiState.Error
            } catch (exception: SerializationException) {
                // Malformed JSON would land here instead of crashing the app.
                _uiState.value = HomeUiState.Error
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
        // Only re-filter if there's data; while Loading/Error there's nothing to filter.
        if (loadedChallenges != null) {
            applySearchFilter()
        }
    }

    // Turns the full list + current query into Success or Empty.
    private fun applySearchFilter() {
        val challenges = loadedChallenges.orEmpty()
        val query = _searchQuery.value.trim()

        val filteredChallenges = if (query.isEmpty()) {
            challenges
        } else {
            challenges.filter { challenge ->
                challenge.title.contains(query, ignoreCase = true) ||
                    challenge.opponentUsername.contains(query, ignoreCase = true)
            }
        }

        _uiState.value = if (filteredChallenges.isEmpty()) {
            HomeUiState.Empty(searchQuery = query)
        } else {
            HomeUiState.Success(filteredChallenges)
        }
    }
}
