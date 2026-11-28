package io.legado.app.help.config

import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * 「恢复预设」只换配色：白天/夜间的背景与文字颜色（及随背景明暗走的状态栏图标），
 * 字号、间距、边距、字体、EInk 配色等一律保留当前样式的值。
 */
class ReadConfigPresetColorsTest {

    private val gson = Gson()

    private fun json(config: ReadBookConfig.Config) = gson.toJsonTree(config).asJsonObject

    @Test
    fun `预设只覆盖白天夜间的背景与文字颜色`() {
        val current = ReadBookConfig.Config(
            name = "我的样式",
            textSize = 20,
            lineSpacingExtra = 11,
            paragraphSpacing = 8,
            letterSpacing = 0f,
            paddingLeft = 20,
            paddingRight = 20,
            textFont = "/sdcard/fonts/x.ttf",
            bgStrEInk = "#FAFAFA",
        )
        val preset = gson.fromJson(
            """{"name":"Kindle·薄荷","bgStr":"#C5E6CE","bgType":0,"textColor":"#3B4C44",
               "bgStrNight":"#121212","bgTypeNight":0,"textColorNight":"#A5A5A5",
               "darkStatusIcon":true,"darkStatusIconNight":false,
               "textSize":30,"paddingLeft":5,"bgStrEInk":"#000000"}""",
            ReadBookConfig.Config::class.java,
        )

        val result = json(current.withPresetColors(preset))

        assertEquals("#C5E6CE", result["bgStr"].asString)
        assertEquals("#3B4C44", result["textColor"].asString)
        assertEquals("#121212", result["bgStrNight"].asString)
        assertEquals("#A5A5A5", result["textColorNight"].asString)
        assertEquals(false, result["darkStatusIconNight"].asBoolean)
        // 排版、名字、EInk 配色不动
        assertEquals("我的样式", result["name"].asString)
        assertEquals(20, result["textSize"].asInt)
        assertEquals(11, result["lineSpacingExtra"].asInt)
        assertEquals(8, result["paragraphSpacing"].asInt)
        assertEquals(20, result["paddingLeft"].asInt)
        assertEquals("/sdcard/fonts/x.ttf", result["textFont"].asString)
        assertEquals("#FAFAFA", result["bgStrEInk"].asString)
    }
}
