package io.legado.app.ui.widget.components.button

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import io.legado.app.ui.theme.AnimePop
import io.legado.app.ui.theme.LegadoTheme
import io.legado.app.ui.theme.animePopFrame

/**
 * Anime Pop 的胶囊按钮。
 * - [filled] = true：主色光泽胶囊（上浅下深渐变 + 深一档外描边 + 顶部高光 + 主色投影）
 * - [filled] = false：底色胶囊 + 白边墨线
 * 按下时下沉 1dp（卡：按钮上浮/按压反馈，不做循环动画）。
 */
@Composable
internal fun AnimePopButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    filled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = CircleShape
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val base = colors.primary
    val surfaceModifier = if (filled) {
        Modifier
            .shadow(if (enabled) 6.dp else 0.dp, shape, ambientColor = base, spotColor = base)
            .clip(shape)
            .background(AnimePop.gloss(base))
            .border(AnimePop.OutlineWidth, AnimePop.edge(base), shape)
            .drawWithContent {
                drawContent()
                // 顶部高光：一道半透明白线
                val inset = size.height / 2f
                drawLine(
                    color = Color.White.copy(alpha = 0.35f),
                    start = Offset(inset, 3.dp.toPx()),
                    end = Offset(size.width - inset, 3.dp.toPx()),
                    strokeWidth = 2.dp.toPx(),
                )
            }
    } else {
        Modifier
            .clip(shape)
            .background(AnimePop.rim)
            .animePopFrame(shape)
    }
    Box(
        modifier = modifier
            .graphicsLayer { translationY = if (pressed) 1.dp.toPx() else 0f }
            .alpha(if (enabled) 1f else 0.38f)
            .then(surfaceModifier)
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            // 与 Material 按钮一致的最小触控高度 48dp
            .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides if (filled) colors.onPrimary else AnimePop.ink,
            content = content,
        )
    }
}

@Composable
internal fun AnimePopTextButton(
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    text: String,
    filled: Boolean,
) {
    AnimePopButton(onClick, modifier, enabled, filled) {
        Text(text = text, style = LegadoTheme.typography.labelLarge, color = LocalContentColor.current)
    }
}
