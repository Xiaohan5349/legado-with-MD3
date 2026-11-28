package io.legado.app.ui.theme

import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * 壁纸可读性遮罩的纯计算部分（不依赖 Android，便于单测）。
 *
 * 遮罩是一层「主题底色」，沿竖向分成 [WALLPAPER_SCRIM_BANDS] 条横带，每条只按本条的像素求最小不透明度：
 * 壁纸本身够安静的地方少遮，细碎或和文字撞色的地方多遮。
 */
internal const val WALLPAPER_SCRIM_BANDS = 24

/** 正文 / 次级文字的目标对比度取 WCAG AAA；多出的余量用来抵消壁纸纹理对字形的干扰（对比度公式衡量不到纹理）。 */
private const val BODY_TARGET = 7.0
private const val SECONDARY_TARGET = 4.5
private const val SEARCH_STEPS = 14

private val SRGB_TO_LINEAR = DoubleArray(256) {
    val s = it / 255.0
    if (s <= 0.04045) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
}

private fun relativeLuminance(argb: Int): Double =
    0.2126 * SRGB_TO_LINEAR[argb shr 16 and 0xFF] +
        0.7152 * SRGB_TO_LINEAR[argb shr 8 and 0xFF] +
        0.0722 * SRGB_TO_LINEAR[argb and 0xFF]

/** WCAG 对比度；两个颜色都按不透明处理。 */
internal fun contrastRatio(a: Int, b: Int): Double {
    val la = relativeLuminance(a)
    val lb = relativeLuminance(b)
    return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
}

/** 以 [alpha] 的比例把 [top] 叠在 [bottom] 上（sRGB 空间混合，结果不透明）。 */
internal fun mixArgb(top: Int, bottom: Int, alpha: Float): Int {
    fun channel(shift: Int): Int =
        ((top shr shift and 0xFF) * alpha + (bottom shr shift and 0xFF) * (1f - alpha))
            .roundToInt()
            .coerceIn(0, 255)
    return (0xFF shl 24) or (channel(16) shl 16) or (channel(8) shl 8) or channel(0)
}

/** 带透明度的文字色按自身 alpha 合成到不透明的 [bottom] 上（透明主题的次级文字是半透明黑）。 */
internal fun compositeOver(color: Int, bottom: Int): Int = mixArgb(color, bottom, (color ushr 24) / 255f)

/**
 * 每条横带需要的最小遮罩不透明度（0..1）。
 *
 * 目标：正文 ≥ 7:1、次级 ≥ 4.5:1。文字色本身在纯底色上就达不到时，以它在纯底色上的对比度为准——
 * 壁纸不能让可读性比主题本身更差，但也不为主题自身的弱点把壁纸整个盖住。
 * 结果再与相邻横带取最大，避免渐变过渡处不达标。
 *
 * @param pixels 缩小后的壁纸像素（ARGB，按行排列）
 */
internal fun wallpaperScrimAlphas(
    pixels: IntArray,
    width: Int,
    height: Int,
    background: Int,
    text: Int,
    secondaryText: Int,
    bands: Int = WALLPAPER_SCRIM_BANDS,
): FloatArray {
    val bg = background or (0xFF shl 24)
    val bodyTarget = min(BODY_TARGET, contrastRatio(compositeOver(text, bg), bg))
    val secondaryTarget = min(SECONDARY_TARGET, contrastRatio(compositeOver(secondaryText, bg), bg))

    fun readable(pixel: Int, alpha: Float): Boolean {
        val under = mixArgb(bg, pixel, alpha)
        return contrastRatio(compositeOver(text, under), under) >= bodyTarget &&
            contrastRatio(compositeOver(secondaryText, under), under) >= secondaryTarget
    }

    val raw = FloatArray(bands) { band ->
        val firstRow = band * height / bands
        val endRow = max(firstRow + 1, min(height, (band + 1) * height / bands))
        val start = firstRow * width
        val end = endRow * width

        fun bandReadable(alpha: Float): Boolean {
            for (i in start until end) if (!readable(pixels[i], alpha)) return false
            return true
        }

        if (bandReadable(0f)) {
            0f
        } else {
            var lo = 0f
            var hi = 1f
            repeat(SEARCH_STEPS) {
                val mid = (lo + hi) / 2f
                if (bandReadable(mid)) hi = mid else lo = mid
            }
            hi
        }
    }
    return FloatArray(bands) { i ->
        max(raw[i], max(raw.getOrElse(i - 1) { 0f }, raw.getOrElse(i + 1) { 0f }))
    }
}
