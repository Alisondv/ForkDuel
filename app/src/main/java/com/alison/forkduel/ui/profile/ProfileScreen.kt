package com.alison.forkduel.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.alison.forkduel.R
import com.alison.forkduel.data.MockPlayer
import com.alison.forkduel.data.PlayerProfile
import com.alison.forkduel.ui.components.Avatar
import com.alison.forkduel.ui.components.BackButton
import com.alison.forkduel.ui.components.CardTitle
import com.alison.forkduel.ui.components.ForkDuelCard
import com.alison.forkduel.ui.components.cardSpacing
import com.alison.forkduel.ui.components.labeledValues
import com.alison.forkduel.ui.theme.ForkDuelTheme
import com.alison.forkduel.ui.theme.fontSizeResource

// Player's attributes and ranking - the content the old Tela 1 showed in
// its "Attributes" and "Current ranking" cards, now on its own screen.
@Composable
fun ProfileScreen(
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
        Text(
            text = stringResource(R.string.label_profile_title),
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_display),
            fontWeight = FontWeight.Bold
        )
        PlayerCard(player)
        RankingCard(player.currentRanking)
        AttributesCard(player)
    }
}

@Composable
private fun PlayerCard(player: PlayerProfile) {
    ForkDuelCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar()
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_md)))
            Column {
                Text(
                    text = player.username,
                    color = colorResource(R.color.accent_blue),
                    fontSize = fontSizeResource(R.dimen.text_size_heading),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = stringResource(R.string.label_solved_challenges, player.solvedChallenges),
                    color = colorResource(R.color.text_secondary),
                    fontSize = fontSizeResource(R.dimen.text_size_body)
                )
            }
        }
    }
}

@Composable
private fun RankingCard(currentRanking: Int) {
    ForkDuelCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_star),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.ranking_icon_size))
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_sm)))
            Text(
                text = stringResource(R.string.label_current_ranking),
                color = colorResource(R.color.text_primary),
                fontSize = fontSizeResource(R.dimen.text_size_body),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.ranking_value_format, currentRanking),
                color = colorResource(R.color.text_primary),
                fontSize = fontSizeResource(R.dimen.text_size_heading),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
private fun AttributesCard(player: PlayerProfile) {
    ForkDuelCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CardTitle(
                text = stringResource(R.string.label_attributes),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = stringResource(R.string.attributes_average_format, player.attributes.average),
                color = colorResource(R.color.text_secondary),
                fontSize = fontSizeResource(R.dimen.text_size_body),
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))

        // Same radar chart illustration used on the old Tela 1.
        Image(
            painter = painterResource(R.drawable.ic_radar_chart),
            contentDescription = null,
            modifier = Modifier
                .size(dimensionResource(R.dimen.radar_chart_size))
                .align(Alignment.CenterHorizontally)
        )

        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_md)))

        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))) {
            player.attributes.labeledValues().forEach { (labelId, value) ->
                AttributeBar(label = stringResource(labelId), value = value)
            }
        }
    }
}

// One attribute as label + value + a horizontal bar filled value/100.
@Composable
private fun AttributeBar(label: String, value: Int) {
    Column {
        Row {
            Text(
                text = label,
                color = colorResource(R.color.text_primary),
                fontSize = fontSizeResource(R.dimen.text_size_body),
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value.toString(),
                color = colorResource(R.color.accent_blue),
                fontSize = fontSizeResource(R.dimen.text_size_body),
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_xs)))
        LinearProgressIndicator(
            progress = { value / MAX_ATTRIBUTE_VALUE },
            color = colorResource(R.color.accent_blue),
            trackColor = colorResource(R.color.avatar_fill),
            strokeCap = StrokeCap.Round,
            drawStopIndicator = {},
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private const val MAX_ATTRIBUTE_VALUE = 100f

@Preview(showBackground = true, backgroundColor = 0xFF0D1117)
@Composable
private fun ProfilePreview() {
    ForkDuelTheme {
        ProfileScreen(onBack = {})
    }
}
