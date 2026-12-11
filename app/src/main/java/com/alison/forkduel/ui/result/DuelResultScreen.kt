package com.alison.forkduel.ui.result

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.alison.forkduel.AttributeScores
import com.alison.forkduel.ChallengeInfo
import com.alison.forkduel.R
import com.alison.forkduel.SolutionInfo
import com.alison.forkduel.data.MockPlayer
import com.alison.forkduel.data.PlayerProfile
import com.alison.forkduel.ui.components.BackButton
import com.alison.forkduel.ui.components.CardTitle
import com.alison.forkduel.ui.components.ForkDuelCard
import com.alison.forkduel.ui.components.cardSpacing
import com.alison.forkduel.ui.components.labeledValues
import com.alison.forkduel.ui.theme.ForkDuelTheme
import com.alison.forkduel.ui.theme.fontSizeResource

// Compose port of the old activity_result.xml. The challenge arrives as the
// DuelResultRoute argument (Navigation 3), instead of Intent extras.
@Composable
fun DuelResultScreen(
    challenge: ChallengeInfo,
    onBack: () -> Unit,
    player: PlayerProfile = MockPlayer.profile
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.spacing_md)),
        verticalArrangement = cardSpacing()
    ) {
        BackButton(onClick = onBack)
        ResultHeader(challenge)
        CodeComparison(challenge)
        AttributesComparison(
            playerAttributes = player.attributes,
            opponentAttributes = challenge.opponentAttributes
        )
        VerdictCard(challenge)
        UpdatedRankingCard(
            currentRanking = player.currentRanking,
            rankingDelta = challenge.rankingDelta
        )
    }
}

@Composable
private fun ResultHeader(challenge: ChallengeInfo) {
    Column {
        Text(
            text = stringResource(R.string.label_result_title),
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_display),
            fontWeight = FontWeight.Bold
        )
        Text(
            text = challenge.title,
            color = colorResource(R.color.text_secondary),
            fontSize = fontSizeResource(R.dimen.text_size_body),
            fontFamily = FontFamily.Monospace
        )

        // Optional values: each line only exists when the value is not null.
        // (Same rule as the old XML screen, which set the difficulty TextView to GONE.)
        challenge.difficulty?.let { difficulty ->
            Text(
                text = stringResource(R.string.result_difficulty_format, difficulty),
                color = colorResource(R.color.text_secondary),
                fontSize = fontSizeResource(R.dimen.text_size_caption)
            )
        }
        challenge.estimatedMinutes?.let { estimatedMinutes ->
            Text(
                text = stringResource(R.string.result_estimated_time_format, estimatedMinutes),
                color = colorResource(R.color.text_secondary),
                fontSize = fontSizeResource(R.dimen.text_size_caption)
            )
        }
    }
}

// The two solutions stacked vertically, with the round "VS" badge sitting on
// the seam between them (old vs_badge_background.xml). Stacked instead of
// side by side because real snippets are too wide for half a phone screen.
@Composable
private fun CodeComparison(challenge: ChallengeInfo) {
    val winnerColor = colorResource(R.color.success_green)
    val loserColor = colorResource(R.color.error_red)

    Box(contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))) {
            SolutionPanel(
                header = stringResource(R.string.panel_mine_header),
                solution = challenge.mySolution,
                complexityColor = if (challenge.playerWon) winnerColor else loserColor
            )
            SolutionPanel(
                header = challenge.opponentUsername,
                solution = challenge.opponentSolution,
                complexityColor = if (challenge.playerWon) loserColor else winnerColor
            )
        }
        VersusBadge()
    }
}

@Composable
private fun SolutionPanel(header: String, solution: SolutionInfo, complexityColor: Color) {
    val codeColors = CodeColors(
        keyword = colorResource(R.color.code_keyword),
        function = colorResource(R.color.code_function),
        string = colorResource(R.color.code_string),
        plain = colorResource(R.color.text_primary)
    )
    // Highlighting only needs to be redone if the code (or colors) change.
    val highlightedCode = remember(solution.code, codeColors) {
        highlightKotlin(solution.code, codeColors)
    }

    ForkDuelCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = header,
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_body),
            fontWeight = FontWeight.Bold
        )
        PanelDivider()
        // Code keeps its original line breaks; long lines scroll sideways
        // instead of wrapping, like in a real code editor.
        Text(
            text = highlightedCode,
            fontSize = fontSizeResource(R.dimen.text_size_caption),
            fontFamily = FontFamily.Monospace,
            softWrap = false,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        )
        PanelDivider()
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.execution_time_format, solution.executionTimeMs),
                color = colorResource(R.color.text_secondary),
                fontSize = fontSizeResource(R.dimen.text_size_caption),
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = solution.complexity,
                color = complexityColor,
                fontSize = fontSizeResource(R.dimen.text_size_caption),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PanelDivider() {
    HorizontalDivider(
        color = colorResource(R.color.border),
        thickness = dimensionResource(R.dimen.card_border_width),
        modifier = Modifier.padding(vertical = dimensionResource(R.dimen.spacing_sm))
    )
}

// Filled with the screen background (not the card color), so it looks like a
// hole punched between the two panels - same idea as the old drawable.
@Composable
private fun VersusBadge() {
    Box(
        modifier = Modifier
            .size(dimensionResource(R.dimen.vs_badge_size))
            .background(colorResource(R.color.background), CircleShape)
            .border(dimensionResource(R.dimen.vs_badge_border_width), colorResource(R.color.accent_blue), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.vs_label),
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_caption),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun AttributesComparison(
    playerAttributes: AttributeScores,
    opponentAttributes: AttributeScores
) {
    ForkDuelCard(modifier = Modifier.fillMaxWidth()) {
        CardTitle(stringResource(R.string.label_attributes_comparison))
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))

        // zip pairs up the same attribute from both players, in the same order.
        val rows = playerAttributes.labeledValues().zip(opponentAttributes.labeledValues())
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
            rows.forEach { (playerAttribute, opponentAttribute) ->
                val (labelId, playerValue) = playerAttribute
                val opponentValue = opponentAttribute.second
                AttributeComparisonRow(
                    label = stringResource(labelId),
                    playerValue = playerValue,
                    opponentValue = opponentValue
                )
            }
        }
    }
}

@Composable
private fun AttributeComparisonRow(label: String, playerValue: Int, opponentValue: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_body),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = playerValue.toString(),
            color = colorResource(R.color.accent_blue),
            fontSize = fontSizeResource(R.dimen.text_size_body),
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.End,
            modifier = Modifier.width(dimensionResource(R.dimen.spacing_xl))
        )
        Text(
            text = stringResource(R.string.comparison_vs_label),
            color = colorResource(R.color.text_secondary),
            fontSize = fontSizeResource(R.dimen.text_size_caption),
            textAlign = TextAlign.Center,
            modifier = Modifier.width(dimensionResource(R.dimen.spacing_xl))
        )
        Text(
            text = opponentValue.toString(),
            color = colorResource(R.color.text_secondary),
            fontSize = fontSizeResource(R.dimen.text_size_body),
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.width(dimensionResource(R.dimen.spacing_xl))
        )
    }
}

// Green tinted card on a win (old verdict_card_background.xml), red tinted on a loss.
@Composable
private fun VerdictCard(challenge: ChallengeInfo) {
    val playerWon = challenge.playerWon
    val backgroundColor = if (playerWon) {
        colorResource(R.color.success_green_bg)
    } else {
        colorResource(R.color.error_red).copy(alpha = VERDICT_LOSS_BACKGROUND_ALPHA)
    }
    val borderColor = if (playerWon) {
        colorResource(R.color.success_green_border)
    } else {
        colorResource(R.color.error_red).copy(alpha = VERDICT_LOSS_BORDER_ALPHA)
    }

    ForkDuelCard(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = backgroundColor,
        borderColor = borderColor
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (playerWon) {
                Image(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(dimensionResource(R.dimen.avatar_icon_size))
                )
                Spacer(Modifier.width(dimensionResource(R.dimen.spacing_md)))
            }
            Column {
                Text(
                    text = if (playerWon) {
                        stringResource(R.string.label_verdict_win_title)
                    } else {
                        stringResource(R.string.label_verdict_loss_title, challenge.opponentUsername)
                    },
                    color = colorResource(R.color.text_primary),
                    fontSize = fontSizeResource(R.dimen.text_size_heading),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (playerWon) {
                        stringResource(R.string.label_verdict_win_subtitle)
                    } else {
                        stringResource(R.string.label_verdict_loss_subtitle)
                    },
                    color = colorResource(R.color.text_secondary),
                    fontSize = fontSizeResource(R.dimen.text_size_body)
                )
            }
        }
    }
}

@Composable
private fun UpdatedRankingCard(currentRanking: Int, rankingDelta: Int) {
    // A positive delta means climbing, i.e. a smaller ranking number (#42 -> #38).
    val updatedRanking = currentRanking - rankingDelta

    ForkDuelCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.ranking_icon_size))
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            Text(
                text = stringResource(R.string.label_updated_ranking),
                color = colorResource(R.color.text_primary),
                fontSize = fontSizeResource(R.dimen.text_size_body),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.ranking_value_format, updatedRanking),
                color = colorResource(R.color.text_primary),
                fontSize = fontSizeResource(R.dimen.text_size_heading),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            Text(
                text = stringResource(R.string.ranking_delta_format, rankingDelta),
                color = if (rankingDelta >= 0) {
                    colorResource(R.color.success_green)
                } else {
                    colorResource(R.color.error_red)
                },
                fontSize = fontSizeResource(R.dimen.text_size_body),
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

private const val VERDICT_LOSS_BACKGROUND_ALPHA = 0.12f
private const val VERDICT_LOSS_BORDER_ALPHA = 0.4f

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
private fun DuelResultPreview() {
    ForkDuelTheme {
        DuelResultScreen(
            challenge = ChallengeInfo(
                id = 1,
                title = "Reverse a string",
                opponentUsername = "@octocat-dev",
                difficulty = null,
                estimatedMinutes = 5,
                mySolution = SolutionInfo("fun solve(s: String) = s.reversed()", 1.2, "O(n)"),
                opponentSolution = SolutionInfo("fun solve(s: String) = s.reversed()", 3.8, "O(n²)"),
                opponentAttributes = AttributeScores(74, 88, 61, 82, 70),
                rankingDelta = 4
            ),
            onBack = {}
        )
    }
}
