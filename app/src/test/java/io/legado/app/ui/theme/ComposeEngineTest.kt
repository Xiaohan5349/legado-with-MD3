package io.legado.app.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class ComposeEngineTest {
    @Test
    fun persistedStylesPreserveCaseInsensitiveMiuixSelection() {
        listOf("miuix", "Miuix", "MIUIX").forEach { value ->
            assertEquals(value, ComposeEngine.Miuix, ThemeResolver.resolveComposeEngine(value))
        }
    }

    @Test
    fun missingOrUnknownStylesKeepTheMaterialFallback() {
        listOf("material", "Material", "", "unknown", " miuix ").forEach { value ->
            assertEquals(value, ComposeEngine.Material, ThemeResolver.resolveComposeEngine(value))
        }
    }

    @Test
    fun persistedMochiStyleIsCaseInsensitive() {
        listOf("mochi", "Mochi", "MOCHI").forEach { value ->
            assertEquals(value, ComposeEngine.Mochi, ThemeResolver.resolveComposeEngine(value))
        }
    }

    @Test
    fun persistedAnimePopStyleIsCaseInsensitive() {
        listOf("anime_pop", "Anime_Pop", "ANIME_POP").forEach { value ->
            assertEquals(value, ComposeEngine.AnimePop, ThemeResolver.resolveComposeEngine(value))
        }
    }

    @Test
    fun animePopPresetIdResolvesWithoutShiftingExistingIds() {
        assertEquals(AppThemeMode.AnimePop, ThemeResolver.resolveThemeMode("14"))
        // 新预设插在列表中间显示，但已存的编号不能变
        assertEquals(AppThemeMode.Mujika, ThemeResolver.resolveThemeMode("11"))
        assertEquals(AppThemeMode.Custom, ThemeResolver.resolveThemeMode("12"))
        assertEquals(AppThemeMode.Transparent, ThemeResolver.resolveThemeMode("13"))
    }
}
