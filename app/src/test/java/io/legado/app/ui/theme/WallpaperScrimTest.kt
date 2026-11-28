package io.legado.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperScrimTest {

    // 默认 GR 浅色：background / onSurface / onSurfaceVariant
    private val lightBg = 0xFFF9FAEF.toInt()
    private val lightText = 0xFF1A1C16.toInt()
    private val lightSecondary = 0xFF44483D.toInt()

    private fun image(width: Int, height: Int, color: (x: Int, y: Int) -> Int) =
        IntArray(width * height) { color(it % width, it / width) }

    private fun readable(alpha: Float, pixel: Int, text: Int = lightText, secondary: Int = lightSecondary): Boolean {
        val under = mixArgb(lightBg, pixel, alpha)
        return contrastRatio(compositeOver(text, under), under) >= 7.0 &&
            contrastRatio(compositeOver(secondary, under), under) >= 4.5
    }

    @Test
    fun `壁纸和底色一致时不加遮罩`() {
        val alphas = wallpaperScrimAlphas(image(12, 48) { _, _ -> lightBg }, 12, 48, lightBg, lightText, lightSecondary)

        alphas.forEach { assertEquals(0f, it, 0f) }
    }

    @Test
    fun `纯黑壁纸上加的遮罩刚好让正文和次级文字达标`() {
        val black = 0xFF000000.toInt()
        val alphas = wallpaperScrimAlphas(image(12, 48) { _, _ -> black }, 12, 48, lightBg, lightText, lightSecondary)

        alphas.forEach { alpha ->
            assertTrue("遮罩不应满到 1：$alpha", alpha < 1f)
            assertTrue("遮罩 $alpha 后仍不可读", readable(alpha, black))
            assertTrue("遮罩 $alpha 不是最小值", !readable(alpha - 0.02f, black))
        }
    }

    @Test
    fun `只遮需要遮的横带`() {
        val black = 0xFF000000.toInt()
        val height = 48
        val alphas = wallpaperScrimAlphas(
            image(12, height) { _, y -> if (y < height / 2) lightBg else black },
            12, height, lightBg, lightText, lightSecondary,
        )
        val half = alphas.size / 2

        // 上半区和底色一致；与下半区交界的一条因相邻取最大而带上遮罩
        (0 until half - 1).forEach { assertEquals("第 $it 条", 0f, alphas[it], 0f) }
        (half until alphas.size).forEach { assertTrue("第 $it 条", alphas[it] > 0.5f) }
    }

    @Test
    fun `半透明次级文字按合成后的颜色计算`() {
        val translucentSecondary = 0xB3000000.toInt() // 70% 黑
        val grey = 0xFF808080.toInt()
        val alphas = wallpaperScrimAlphas(image(12, 48) { _, _ -> grey }, 12, 48, lightBg, lightText, translucentSecondary)

        alphas.forEach { assertTrue("遮罩 $it 后仍不可读", readable(it, grey, secondary = translucentSecondary)) }
    }

    @Test
    fun `文字色本身达不到目标时以主题在纯底色上的对比度为准`() {
        // 透明主题的 onSurfaceVariant 是 50% 黑，在近白底上本身就不到 4.5:1
        val weakSecondary = 0x80000000.toInt()
        val onPlainBg = contrastRatio(compositeOver(weakSecondary, lightBg), lightBg)
        assertTrue(onPlainBg < 4.5)
        val grey = 0xFF808080.toInt()
        val alphas = wallpaperScrimAlphas(image(12, 48) { _, _ -> grey }, 12, 48, lightBg, lightText, weakSecondary)

        alphas.forEach { alpha ->
            assertTrue(alpha <= 1f)
            val under = mixArgb(lightBg, grey, alpha)
            assertTrue(contrastRatio(compositeOver(lightText, under), under) >= 7.0)
            assertTrue(contrastRatio(compositeOver(weakSecondary, under), under) >= onPlainBg - 1e-3)
        }
    }
}
