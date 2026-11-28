package io.legado.app.ui.theme

/** Component implementation selected after resolving the persisted theme-style value. */
enum class ComposeEngine {
    Material,
    Miuix,
    Mochi,
    Coui,
    Oxygen,
    /** 番剧官网风：Material 底座 + 描边、白边、光泽胶囊（见 AnimePopTheme.kt） */
    AnimePop,
}
