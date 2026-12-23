package androidx.compose.ui.platform

import android.content.Context
import android.content.DesktopContext
import android.content.res.Configuration
import android.content.res.Resources
import android.view.View
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf

/** The locals that Compose only has on Android. Main.kt provides the activity and the size of the window. */
val LocalContext = staticCompositionLocalOf<Context> { DesktopContext }
val LocalConfiguration = compositionLocalOf<Configuration> { Resources.system.configuration }
val LocalView = staticCompositionLocalOf { View() }
