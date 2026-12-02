package com.yl.focus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.AppearanceSettings
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppColors

/**
 * Live, non-scrolling preview card reflecting the active appearance settings immediately.
 */
@Composable
fun ThemePreview(
    modifier: Modifier = Modifier,
    settings: AppearanceSettings = AppearanceSettings(),
) {
    val sampleColors = LocalAppColors.current
    val shapes = LocalAppShapes.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shapes.large)
            .background(sampleColors.background)
            .padding(14.dp),
    ) {
        CompositionLocalProvider(LocalContentColor provides sampleColors.textPrimary) {
            AppCard(
                modifier = Modifier.fillMaxWidth(),
                style = settings.style,
                colors = sampleColors,
                shapes = shapes,
                contentPadding = PaddingValues(16.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = settings.style.chineseTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "番茄 25 分钟 · 数学一",
                                style = MaterialTheme.typography.bodySmall,
                                color = sampleColors.textSecondary,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(sampleColors.accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = sampleColors.onAccent,
                            )
                        }
                    }
                    AppProgressBar(
                        progress = { 0.68f },
                        style = settings.style,
                        colors = sampleColors,
                        shapes = shapes,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Lv.28 · 连续专注 12 天",
                            style = MaterialTheme.typography.labelMedium,
                            color = sampleColors.textSecondary,
                        )
                        Text(
                            text = "68%",
                            style = MaterialTheme.typography.labelMedium,
                            color = sampleColors.accent,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

internal val AppStyle.chineseTitle: String
    get() = when (this) {
        AppStyle.CLASSIC -> "澄澈靛蓝"
        AppStyle.SOFT -> "柔和拟态"
        AppStyle.GLASS -> "磨砂玻璃"
        AppStyle.SKETCH -> "手绘纸感"
        AppStyle.LIQUID_GLASS -> "液态玻璃"
        AppStyle.MATERIAL_YOU -> "Material You"
    }

internal val AppStyle.chineseSubtitle: String
    get() = when (this) {
        AppStyle.CLASSIC -> "清透现代 · 专注深蓝"
        AppStyle.SOFT -> "温暖柔和 · 元气珊瑚"
        AppStyle.GLASS -> "自然清新 · 森系护眼"
        AppStyle.SKETCH -> "纸感温润 · 静心阅读"
        AppStyle.LIQUID_GLASS -> "灵动紫韵 · 柔和极光"
        AppStyle.MATERIAL_YOU -> "系统壁纸 · 动态配色"
    }
