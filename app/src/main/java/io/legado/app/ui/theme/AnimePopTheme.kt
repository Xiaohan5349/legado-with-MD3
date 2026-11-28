package io.legado.app.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/*
 * Anime Pop 引擎（第 6 套）：Material 底座 + 番剧官网式的描边、白边、光泽胶囊、斜切标签和网点。
 * 风格来源：ui-restyle 预设卡 Anime Pop。颜色全部取自当前 ColorScheme（跟随配色主题），这里不写死色值。
 *
 * - 墨线 = onSurface（卡里要求「深靛、不用纯黑」，配色预设「番剧」的 onSurface 就是深靛）
 * - 白边 = surface 的不透明版本
 * - 强调色 = primary；角标 = tertiaryContainer
 */

/** 卡里的「标题 900、标签 700」：标题类压到 Black，较小标题和标签用 Bold，正文不变。 */
private fun TextStyle.weight(weight: FontWeight) = copy(fontWeight = weight)

internal fun Typography.toAnimePop(): Typography = copy(
    displayLarge = displayLarge.weight(FontWeight.Black),
    displayMedium = displayMedium.weight(FontWeight.Black),
    displaySmall = displaySmall.weight(FontWeight.Black),
    headlineLarge = headlineLarge.weight(FontWeight.Black),
    headlineMedium = headlineMedium.weight(FontWeight.Black),
    headlineSmall = headlineSmall.weight(FontWeight.Black),
    titleLarge = titleLarge.weight(FontWeight.Black),
    titleMedium = titleMedium.weight(FontWeight.Bold),
    titleSmall = titleSmall.weight(FontWeight.Bold),
    labelLarge = labelLarge.weight(FontWeight.Bold),
    labelMedium = labelMedium.weight(FontWeight.Bold),
    labelSmall = labelSmall.weight(FontWeight.Bold),
)

internal fun LegadoTypography.toAnimePop(): LegadoTypography = copy(
    headlineLarge = headlineLarge.weight(FontWeight.Black),
    headlineLargeEmphasized = headlineLargeEmphasized.weight(FontWeight.Black),
    headlineMedium = headlineMedium.weight(FontWeight.Black),
    headlineMediumEmphasized = headlineMediumEmphasized.weight(FontWeight.Black),
    headlineSmall = headlineSmall.weight(FontWeight.Black),
    headlineSmallEmphasized = headlineSmallEmphasized.weight(FontWeight.Black),
    titleLarge = titleLarge.weight(FontWeight.Black),
    titleLargeEmphasized = titleLargeEmphasized.weight(FontWeight.Black),
    titleMedium = titleMedium.weight(FontWeight.Bold),
    titleMediumEmphasized = titleMediumEmphasized.weight(FontWeight.ExtraBold),
    titleSmall = titleSmall.weight(FontWeight.Bold),
    titleSmallEmphasized = titleSmallEmphasized.weight(FontWeight.ExtraBold),
    labelLarge = labelLarge.weight(FontWeight.Bold),
    labelLargeEmphasized = labelLargeEmphasized.weight(FontWeight.ExtraBold),
    labelMedium = labelMedium.weight(FontWeight.Bold),
    labelMediumEmphasized = labelMediumEmphasized.weight(FontWeight.ExtraBold),
    labelSmall = labelSmall.weight(FontWeight.Bold),
    labelSmallEmphasized = labelSmallEmphasized.weight(FontWeight.ExtraBold),
)

/** 圆角体系 8 / 12 / 18 / 26 / 32：外层大、里层小；按钮另用胶囊。 */
internal val AnimePopShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** 在 Material 底座上换成 Anime Pop 的字重与形状；配色不动。 */
@Composable
internal fun ProvideAnimePopTheme(content: @Composable () -> Unit) {
    val materialTypography = MaterialTheme.typography
    val legadoTypography = LegadoTheme.typography
    val typography = remember(materialTypography) { materialTypography.toAnimePop() }
    val legado = remember(legadoTypography) { legadoTypography.toAnimePop() }
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = typography,
        shapes = AnimePopShapes,
    ) {
        CompositionLocalProvider(LocalLegadoTypography provides legado, content = content)
    }
}

/** 组件里判断当前是否 Anime Pop 引擎。 */
internal val isAnimePopEngine: Boolean
    @Composable @ReadOnlyComposable
    get() = LegadoTheme.composeEngine == ComposeEngine.AnimePop

/** 引擎共用的颜色与尺寸，全部由 ColorScheme 推出。 */
internal object AnimePop {
    val OutlineWidth: Dp = 2.dp
    val RimWidth: Dp = 3.dp

    /** 墨线：卡要求深靛而非纯黑，取 onSurface。 */
    val ink: Color
        @Composable @ReadOnlyComposable
        get() = MaterialTheme.colorScheme.onSurface

    /** 白边：透明主题的 surface 是透明的，退回不透明的深浅底。 */
    val rim: Color
        @Composable @ReadOnlyComposable
        get() {
            val surface = MaterialTheme.colorScheme.surface
            return if (surface.alpha >= 1f) surface
            else surface.compositeOver(if (LegadoTheme.isDark) Color.Black else Color.White)
        }

    /** 光泽胶囊：主色上浅下深，竖向渐变。 */
    fun gloss(base: Color): Brush = Brush.verticalGradient(
        listOf(lerp(base, Color.White, 0.18f), base, lerp(base, Color.Black, 0.12f))
    )

    /** 光泽按钮外圈：比底色深一档。 */
    fun edge(base: Color): Color = lerp(base, Color.Black, 0.22f)
}

/**
 * 白边 + 墨线：外 [AnimePop.OutlineWidth] 墨线、内侧一圈白边。
 * 两层描边都画在组件边界内，不改变布局尺寸。
 */
@Composable
internal fun Modifier.animePopFrame(
    shape: Shape,
    ink: Color = AnimePop.ink,
    rim: Color = AnimePop.rim,
): Modifier = this
    .border(BorderStroke(AnimePop.OutlineWidth + AnimePop.RimWidth, rim), shape)
    .border(BorderStroke(AnimePop.OutlineWidth, ink), shape)

/** 斜切平行四边形（分组标签、筛选片）：上边向右错开 [skew]。 */
internal class ParallelogramShape(private val skew: Dp = 8.dp) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val s = with(density) { skew.toPx() }.coerceAtMost(size.width / 3f)
        return Outline.Generic(Path().apply {
            moveTo(s, 0f)
            lineTo(size.width, 0f)
            lineTo(size.width - s, size.height)
            lineTo(0f, size.height)
            close()
        })
    }
}

/**
 * 角落网点：从左上角向右下渐隐的圆点阵。静态绘制，`drawWithCache` 只在尺寸变化时重建；
 * 不用 SVG 滤镜和动画（卡的性能注意事项）。
 */
internal fun Modifier.animePopHalftone(color: Color, step: Dp = 12.dp, maxRadius: Dp = 1.6.dp, reach: Float = 0.42f): Modifier =
    drawWithCache {
        val stepPx = step.toPx()
        val maxR = maxRadius.toPx()
        val limit = size.minDimension * reach
        val dots = ArrayList<Pair<Offset, Float>>()
        var y = stepPx / 2
        while (y < limit) {
            var x = stepPx / 2
            while (x < limit) {
                // 距左上角越远越小，到 limit 处消失
                val fade = 1f - (x + y) / (limit * 1.2f)
                if (fade > 0.05f) dots += Offset(x, y) to maxR * fade
                x += stepPx
            }
            y += stepPx
        }
        onDrawBehind {
            dots.forEach { (center, radius) -> drawCircle(color, radius, center) }
        }
    }

/**
 * 顶栏标题：卡里的「描边 logo + 偏移色影」在长标题上的轻量版——只加主色硬投影（不描边，长标题也好读）。
 * 非 Anime Pop 引擎原样返回当前文字样式。
 */
@Composable
internal fun animePopTitleStyle(): TextStyle {
    val base = LocalTextStyle.current
    if (!isAnimePopEngine) return base
    val offset = with(LocalDensity.current) { 2.dp.toPx() }
    return base.copy(
        shadow = Shadow(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            offset = Offset(offset, offset),
            blurRadius = 0f,
        )
    )
}
