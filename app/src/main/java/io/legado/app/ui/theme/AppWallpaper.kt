package io.legado.app.ui.theme

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.ImageLoader
import coil3.asDrawable
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import kotlin.math.max
import org.koin.core.context.GlobalContext

/**
 * 页面背景图。用户自己设置的优先；没有设置时，按当前组件引擎取默认壁纸。
 *
 * 默认壁纸放在 `assets/engine_wallpapers/`，只存在于本地构建（不进公开仓库），
 * 文件缺失时视为没有壁纸，界面与原来一致。
 */
@Immutable
data class AppWallpaper(
    val model: String,
    val blurDp: Int,
    /** 引擎默认壁纸要叠可读性遮罩；用户自己选的图保持原样。 */
    val isEngineDefault: Boolean,
)

internal object EngineWallpapers {
    private const val DIR = "engine_wallpapers"

    @Volatile
    private var available: Set<String>? = null

    fun fileName(engine: ComposeEngine, isDark: Boolean): String {
        val base = when (engine) {
            ComposeEngine.Material -> "material"
            ComposeEngine.Miuix -> "miuix"
            ComposeEngine.Mochi -> "mochi"
            ComposeEngine.Coui -> "coui"
            ComposeEngine.Oxygen -> "oxygen"
            ComposeEngine.AnimePop -> "anime_pop"
        }
        return "${base}_${if (isDark) "dark" else "light"}.webp"
    }

    fun uriOrNull(context: Context, engine: ComposeEngine, isDark: Boolean): String? {
        val names = available ?: runCatching { context.assets.list(DIR)?.toSet() }
            .getOrNull()
            .orEmpty()
            .also { available = it }
        val name = fileName(engine, isDark)
        return if (name in names) "file:///android_asset/$DIR/$name" else null
    }
}

@Composable
fun rememberAppWallpaper(isDark: Boolean): AppWallpaper? {
    val theme = LocalAppUiConfiguration.current.theme
    val engine = LegadoTheme.composeEngine
    val context = LocalContext.current
    val userPath = if (isDark) theme.backgroundImageDark else theme.backgroundImageLight
    val blur = if (isDark) theme.backgroundImageDarkBlurring else theme.backgroundImageBlurring
    // 默认壁纸的遮罩分析要用 Koin 里的 ImageLoader；拿不到时（Koin 未启动，或测试只装了部分模块）
    // 视同没有默认壁纸。正式 App 启动时一定注册了 ImageLoader。
    val imageLoaderReady = remember { GlobalContext.getOrNull()?.getOrNull<ImageLoader>() != null }
    return remember(userPath, blur, theme.useEngineDefaultWallpaper, engine, isDark, imageLoaderReady) {
        when {
            !userPath.isNullOrBlank() -> AppWallpaper(userPath, blur, isEngineDefault = false)
            theme.useEngineDefaultWallpaper && imageLoaderReady ->
                EngineWallpapers.uriOrNull(context, engine, isDark)
                    ?.let { AppWallpaper(it, blur, isEngineDefault = true) }
            else -> null
        }
    }
}

/**
 * 画背景图；引擎默认壁纸在遮罩算好之后才出现，避免先闪一帧看不清的文字。
 * 遮罩没算好（或分析失败）时画纯底色：页面容器此时已经是透明的，不能让窗口底色露出来。
 */
@Composable
internal fun AppWallpaperLayer(
    wallpaper: AppWallpaper,
    modifier: Modifier = Modifier,
) {
    val scrimColor = scrimBackgroundColor()
    val scrim = if (wallpaper.isEngineDefault) {
        rememberWallpaperScrim(
            model = wallpaper.model,
            background = scrimColor,
            text = LegadoTheme.colorScheme.onSurface,
            secondaryText = LegadoTheme.colorScheme.onSurfaceVariant,
        ) ?: run {
            Box(modifier.fillMaxSize().background(scrimColor))
            return
        }
    } else {
        null
    }
    AsyncImage(
        model = wallpaper.model,
        contentDescription = null,
        imageLoader = koinInject(),
        modifier = modifier
            .fillMaxSize()
            // 默认壁纸：原图加载完成前先显示纯底色，不露出透明的窗口底
            .then(if (scrim != null) Modifier.background(scrimColor).wallpaperScrim(scrim, scrimColor) else Modifier),
        contentScale = ContentScale.Crop,
    )
}

/** 透明主题的底色是透明的，遮罩改用它的不透明版本。 */
@Composable
private fun scrimBackgroundColor(): Color {
    val background = LegadoTheme.colorScheme.background
    return if (background.alpha >= 1f) background else rememberOpaqueColorScheme().background
}

/** 各横带不透明度，以及原图宽高比（用来把横带对齐到 Crop 之后的位置）。 */
@Immutable
internal class WallpaperScrim(val alphas: FloatArray, val aspect: Float)

private data class ScrimKey(val model: String, val background: Int, val text: Int, val secondaryText: Int)

/** 跨页面复用：每个 AppScaffold 都会画背景，同一张壁纸和同一套配色只分析一次。 */
private object WallpaperScrimCache {
    private const val MAX_ENTRIES = 8
    private val entries = object : LinkedHashMap<ScrimKey, WallpaperScrim>(MAX_ENTRIES, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<ScrimKey, WallpaperScrim>?) =
            size > MAX_ENTRIES
    }

    @Synchronized
    fun get(key: ScrimKey): WallpaperScrim? = entries[key]

    @Synchronized
    fun put(key: ScrimKey, value: WallpaperScrim) {
        entries[key] = value
    }
}

@Composable
private fun rememberWallpaperScrim(
    model: String,
    background: Color,
    text: Color,
    secondaryText: Color,
): WallpaperScrim? {
    val key = ScrimKey(model, background.toArgb(), text.toArgb(), secondaryText.toArgb())
    val imageLoader: ImageLoader = koinInject()
    val context = LocalContext.current
    var scrim by remember(key) { mutableStateOf(WallpaperScrimCache.get(key)) }
    LaunchedEffect(key) {
        if (scrim == null) {
            scrim = analyzeWallpaper(imageLoader, context, key)?.also { WallpaperScrimCache.put(key, it) }
        }
    }
    return scrim
}

/** 采样尺寸：每个采样点约对应 1080 宽屏幕上 10×10px，与正文笔画同一量级，细碎纹理不会被平均掉。 */
private const val SAMPLE_WIDTH = 108
private const val SAMPLE_HEIGHT = 240

private suspend fun analyzeWallpaper(imageLoader: ImageLoader, context: Context, key: ScrimKey): WallpaperScrim? {
    val request = ImageRequest.Builder(context)
        .data(key.model)
        .allowHardware(false)
        .size(Size(SAMPLE_WIDTH, SAMPLE_HEIGHT))
        .build()
    val result = withContext(Dispatchers.IO) { imageLoader.execute(request) } as? SuccessResult
        ?: return null
    return withContext(Dispatchers.Default) {
        runCatching {
            val bitmap = result.image.asDrawable(context.resources).toSafeBitmap(SAMPLE_HEIGHT)
            val pixels = IntArray(bitmap.width * bitmap.height)
            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
            WallpaperScrim(
                alphas = wallpaperScrimAlphas(
                    pixels, bitmap.width, bitmap.height, key.background, key.text, key.secondaryText,
                ),
                aspect = bitmap.width.toFloat() / bitmap.height,
            )
        }.getOrNull()
    }
}

/** 与 [ContentScale.Crop] 对齐：按原图高度计算缩放后的绘制区域，横带跟着图走。 */
private fun Modifier.wallpaperScrim(scrim: WallpaperScrim, color: Color): Modifier = drawWithContent {
    drawContent()
    val drawnHeight = max(size.width / scrim.aspect, size.height)
    val top = (size.height - drawnHeight) / 2f
    val count = scrim.alphas.size
    val stops = Array(count) { i -> (i + 0.5f) / count to color.copy(alpha = scrim.alphas[i]) }
    drawRect(Brush.verticalGradient(*stops, startY = top, endY = top + drawnHeight))
}
