package com.alison.forkduel.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alison.forkduel.ChallengeInfo
import com.alison.forkduel.R
import com.alison.forkduel.ui.components.AppHeader
import com.alison.forkduel.ui.components.Avatar
import com.alison.forkduel.ui.components.ForkDuelCard
import com.alison.forkduel.ui.components.Pill
import com.alison.forkduel.ui.components.SecondaryText
import com.alison.forkduel.ui.components.cardSpacing
import com.alison.forkduel.ui.theme.ForkDuelTheme
import com.alison.forkduel.ui.theme.fontSizeResource

// Stateful entry point: gets the ViewModel and observes its StateFlows.
// collectAsStateWithLifecycle stops collecting while the app is in the
// background, which is the lifecycle-aware version of collectAsState().
@Composable
fun HomeScreen(
    onChallengeClick: (ChallengeInfo) -> Unit,
    onProfileClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    HomeContent(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onRetryClick = viewModel::loadChallenges,
        onChallengeClick = onChallengeClick,
        onProfileClick = onProfileClick
    )
}

// Stateless UI: everything it shows comes in as parameters, so it can be
// previewed in each state without a ViewModel.
@Composable
fun HomeContent(
    uiState: HomeUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onRetryClick: () -> Unit,
    onChallengeClick: (ChallengeInfo) -> Unit,
    onProfileClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.spacing_md))
    ) {
        AppHeader(
            modifier = Modifier.fillMaxWidth(),
            trailingContent = {
                IconButton(onClick = onProfileClick) {
                    Avatar(
                        size = dimensionResource(R.dimen.avatar_icon_size)
                    )
                }
            }
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_lg)))

        Text(
            text = stringResource(R.string.label_todays_duels),
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_display),
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))

        // The search field only makes sense once there's data to filter.
        if (uiState is HomeUiState.Success || uiState is HomeUiState.Empty) {
            SearchField(query = searchQuery, onQueryChange = onSearchQueryChange)
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))
        }

        when (uiState) {
            HomeUiState.Loading -> LoadingState()
            HomeUiState.Error -> ErrorState(onRetryClick = onRetryClick)
            is HomeUiState.Empty -> EmptyState(searchQuery = uiState.searchQuery)
            is HomeUiState.Success -> ChallengeList(
                challenges = uiState.challenges,
                onChallengeClick = onChallengeClick
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { SecondaryText(stringResource(R.string.label_search_hint)) },
        singleLine = true,
        shape = RoundedCornerShape(dimensionResource(R.dimen.button_corner_radius)),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = colorResource(R.color.surface_card),
            unfocusedContainerColor = colorResource(R.color.surface_card),
            focusedBorderColor = colorResource(R.color.accent_blue),
            unfocusedBorderColor = colorResource(R.color.border)
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun LoadingState() {
    CenteredMessage {
        CircularProgressIndicator(color = colorResource(R.color.accent_blue))
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))
        SecondaryText(stringResource(R.string.label_loading_duels))
    }
}

@Composable
private fun ErrorState(onRetryClick: () -> Unit) {
    CenteredMessage {
        SecondaryText(
            text = stringResource(R.string.label_error_loading_duels),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))
        Button(
            onClick = onRetryClick,
            shape = RoundedCornerShape(dimensionResource(R.dimen.button_corner_radius)),
            colors = ButtonDefaults.buttonColors(
                containerColor = colorResource(R.color.accent_blue),
                contentColor = colorResource(R.color.background)
            )
        ) {
            Text(text = stringResource(R.string.button_retry), fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyState(searchQuery: String) {
    CenteredMessage {
        if (searchQuery.isBlank()) {
            SecondaryText(stringResource(R.string.label_empty_duels))
        } else {
            SecondaryText(
                text = stringResource(R.string.label_empty_search, searchQuery),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CenteredMessage(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            content()
        }
    }
}

// LazyColumn only composes the items currently on screen.
// `key` gives each item a stable identity (its id), so Compose can keep
// the right item state when the list changes (e.g. while filtering).
@Composable
private fun ChallengeList(
    challenges: List<ChallengeInfo>,
    onChallengeClick: (ChallengeInfo) -> Unit
) {
    LazyColumn(verticalArrangement = cardSpacing()) {
        items(items = challenges, key = { challenge -> challenge.id }) { challenge ->
            ChallengeCard(challenge = challenge, onClick = { onChallengeClick(challenge) })
        }
    }
}

@Composable
private fun ChallengeCard(challenge: ChallengeInfo, onClick: () -> Unit) {
    ForkDuelCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar()
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_md)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = challenge.title,
                    color = colorResource(R.color.text_primary),
                    fontSize = fontSizeResource(R.dimen.text_size_heading),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.label_versus_opponent, challenge.opponentUsername),
                    color = colorResource(R.color.accent_blue),
                    fontSize = fontSizeResource(R.dimen.text_size_body),
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Optional fields: each pill is only added when its value exists.
        // No placeholder like "-" or "0 min" is ever shown for a null value.
        val difficulty = challenge.difficulty
        val estimatedMinutes = challenge.estimatedMinutes
        if (difficulty != null || estimatedMinutes != null) {
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
                if (difficulty != null) {
                    Pill(text = difficulty)
                }
                if (estimatedMinutes != null) {
                    Pill(text = stringResource(R.string.estimated_time_format, estimatedMinutes))
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
private fun HomeErrorPreview() {
    ForkDuelTheme {
        HomeContent(
            uiState = HomeUiState.Error,
            searchQuery = "",
            onSearchQueryChange = {},
            onRetryClick = {},
            onChallengeClick = {},
            onProfileClick = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
private fun HomeEmptyPreview() {
    ForkDuelTheme {
        HomeContent(
            uiState = HomeUiState.Empty(searchQuery = "graph"),
            searchQuery = "graph",
            onSearchQueryChange = {},
            onRetryClick = {},
            onChallengeClick = {},
            onProfileClick = {}
        )
    }
}
