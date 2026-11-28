package io.legado.app.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.dp

@Composable
fun AppBackground(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val wallpaper = rememberAppWallpaper(darkTheme)

    Box(modifier = Modifier.fillMaxSize()) {

        if (wallpaper != null) {
            AppWallpaperLayer(
                wallpaper = wallpaper,
                modifier = Modifier.blur(wallpaper.blurDp.dp),
            )
        }

        content()
    }
}
