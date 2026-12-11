package com.alison.forkduel.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.alison.forkduel.AttributeScores
import com.alison.forkduel.R
import com.alison.forkduel.ui.theme.fontSizeResource

// Compose version of the old card_background.xml drawable:
// surface_card fill, 1dp border, 12dp rounded corners, 16dp inner padding.
// The colors can be overridden (the verdict card uses a green/red tint).
@Composable
fun ForkDuelCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = colorResource(R.color.surface_card),
    borderColor: Color = colorResource(R.color.border),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius))
    Column(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(dimensionResource(R.dimen.card_border_width), borderColor, shape)
            .padding(dimensionResource(R.dimen.card_padding)),
        content = content
    )
}

// Compose version of pill_background.xml: a small rounded tag, e.g. "Easy" or "~5 min".
@Composable
fun Pill(text: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.pill_corner_radius))
    Text(
        text = text,
        color = colorResource(R.color.text_secondary),
        fontSize = fontSizeResource(R.dimen.text_size_caption),
        modifier = modifier
            .clip(shape)
            .background(colorResource(R.color.surface_card))
            .border(dimensionResource(R.dimen.card_border_width), colorResource(R.color.border), shape)
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_sm),
                vertical = dimensionResource(R.dimen.spacing_xs)
            )
    )
}

// Title used at the top of each card ("Attributes", "Updated ranking", ...).
@Composable
fun CardTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        color = colorResource(R.color.text_primary),
        fontSize = fontSizeResource(R.dimen.text_size_heading),
        fontWeight = FontWeight.Bold,
        modifier = modifier
    )
}

// "ForkDuel" header with the outlined blue dot (old logo_dot_background.xml).
// `trailingContent` lets a screen add something on the right, like the profile button.
@Composable
fun AppHeader(
    modifier: Modifier = Modifier,
    trailingContent: @Composable () -> Unit = {}
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.logo_dot_size))
                .border(dimensionResource(R.dimen.card_border_width), colorResource(R.color.accent_blue), CircleShape)
        )
        Spacer(Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Text(
            text = stringResource(R.string.app_name),
            color = colorResource(R.color.text_primary),
            fontSize = fontSizeResource(R.dimen.text_size_heading),
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f)
        )
        trailingContent()
    }
}

// Pentagon frame with the default profile icon on top (same two vector
// drawables the old XML layout stacked in a FrameLayout).
@Composable
fun Avatar(
    modifier: Modifier = Modifier,
    size: Dp = dimensionResource(R.dimen.avatar_size)
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Image(
            painter = painterResource(R.drawable.ic_avatar_frame),
            contentDescription = null,
            modifier = Modifier.size(size)
        )
        Image(
            painter = painterResource(R.drawable.ic_default_profile),
            contentDescription = stringResource(R.string.content_description_avatar),
            modifier = Modifier.size(size / 2)
        )
    }
}

// Explicit "← Back" action. The system Back gesture does the same thing
// (NavDisplay's onBack); this is just a visible, tappable version of it.
@Composable
fun BackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.button_back),
        color = colorResource(R.color.accent_blue),
        fontSize = fontSizeResource(R.dimen.text_size_body),
        modifier = modifier
            .clip(RoundedCornerShape(dimensionResource(R.dimen.button_corner_radius)))
            .clickable(onClick = onClick)
            .padding(dimensionResource(R.dimen.spacing_sm))
    )
}

// Pairs each attribute's label (from strings.xml) with its value, in the
// display order used everywhere in the app. Keeps the screens from repeating
// the same five rows by hand like the old XML layouts did.
fun AttributeScores.labeledValues(): List<Pair<Int, Int>> = listOf(
    R.string.attribute_logic to logic,
    R.string.attribute_speed to speed,
    R.string.attribute_accuracy to accuracy,
    R.string.attribute_consistency to consistency,
    R.string.attribute_reading to reading
)

// Spacing between stacked cards on every screen.
@Composable
fun cardSpacing(): Arrangement.Vertical =
    Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))

// Body-sized text in the secondary (gray) color, used for hints and
// state messages (loading/error/empty).
@Composable
fun SecondaryText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null
) {
    Text(
        text = text,
        color = colorResource(R.color.text_secondary),
        fontSize = fontSizeResource(R.dimen.text_size_body),
        textAlign = textAlign,
        modifier = modifier
    )
}
