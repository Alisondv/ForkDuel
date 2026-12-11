package com.alison.forkduel.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.TextUnit
import com.alison.forkduel.R

// App-wide Material 3 theme. The colors are NOT redefined here: they're read
// from res/values/colors.xml, so the existing GitHub-like dark palette is the
// single source of truth for both the window theme and Compose.
@Composable
fun ForkDuelTheme(content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = colorResource(R.color.accent_blue),
        onPrimary = colorResource(R.color.background),
        background = colorResource(R.color.background),
        onBackground = colorResource(R.color.text_primary),
        surface = colorResource(R.color.background),
        onSurface = colorResource(R.color.text_primary),
        surfaceVariant = colorResource(R.color.surface_card),
        onSurfaceVariant = colorResource(R.color.text_secondary),
        outline = colorResource(R.color.border),
        error = colorResource(R.color.error_red)
    )

    MaterialTheme(colorScheme = colorScheme, content = content)
}

// Compose has dimensionResource() for dp values, but no built-in equivalent
// for sp text sizes. This reads an sp dimen (e.g. R.dimen.text_size_body)
// from dimens.xml and converts it to a TextUnit usable as `fontSize`.
@Composable
fun fontSizeResource(@DimenRes id: Int): TextUnit {
    val sizeAsDp = dimensionResource(id)
    return with(LocalDensity.current) { sizeAsDp.toSp() }
}
