package com.alison.forkduel

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import com.alison.forkduel.navigation.ForkDuelNavigation
import com.alison.forkduel.ui.theme.ForkDuelTheme

// The app's only Activity. It doesn't contain any screen itself: it just
// hosts the Compose UI, and all navigation between screens happens inside
// ForkDuelNavigation (Navigation 3), not by starting other Activities.
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw behind the status/navigation bars. The app is always dark,
        // so the system bar icons are forced to the light (dark-style) variant.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            ForkDuelTheme {
                ForkDuelNavigation(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colorResource(R.color.background))
                        // Keeps content out from under the system bars, the
                        // display cutout and the keyboard.
                        .safeDrawingPadding()
                )
            }
        }
    }
}
