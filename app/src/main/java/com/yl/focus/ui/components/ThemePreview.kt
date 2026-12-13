package com.yl.focus.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.AppearanceSettings
import com.yl.focus.ui.theme.ColorPreset
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppShapes

/**
 * Live miniature diorama preview showing the active Material generation's signature
 * status bar, app bar, card elevation/corners, progress bar, and FAB silhouette.
 */
@Composable
fun ThemePreview(
    modifier: Modifier = Modifier,
    settings: AppearanceSettings = AppearanceSettings(),
) {
    val sampleColors = LocalAppColors.current
    val shapes = LocalAppShapes.current
    val outerShape = when (settings.style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(8.dp)
        AppStyle.MATERIAL_3 -> RoundedCornerShape(20.dp)
        AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(28.dp)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(outerShape)
            .border(1.dp, sampleColors.divider, outerShape)
            .background(sampleColors.background),
    ) {
        // Mini top bar mirroring the generation's exact header language
        when (settings.style) {
            AppStyle.MATERIAL_1 -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .background(sampleColors.primaryDark),
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .shadow(4.dp, clip = false)
                        .background(sampleColors.primary)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "刻光 · Material 1",
                        style = MaterialTheme.typography.labelLarge,
                        color = sampleColors.onPrimary,
                    )
                    Text(
                        text = "2014",
                        style = MaterialTheme.typography.labelSmall,
                        color = sampleColors.onPrimary.copy(alpha = 0.8f),
                    )
                }
            }
            AppStyle.MATERIAL_2 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(sampleColors.surface)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "刻光 · Material 2",
                        style = MaterialTheme.typography.labelLarge,
                        color = sampleColors.textPrimary,
                    )
                    Text(
                        text = "2018",
                        style = MaterialTheme.typography.labelSmall,
                        color = sampleColors.textSecondary,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = sampleColors.divider)
            }
            AppStyle.MATERIAL_3 -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "刻光 · Material 3",
                        style = MaterialTheme.typography.labelLarge,
                        color = sampleColors.textPrimary,
                    )
                    Text(
                        text = "2021",
                        style = MaterialTheme.typography.labelSmall,
                        color = sampleColors.textSecondary,
                    )
                }
            }
            AppStyle.MATERIAL_3_EXPRESSIVE -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "刻光 · M3 Expressive",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = sampleColors.textPrimary,
                    )
                    Text(
                        text = "2025",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = sampleColors.accent,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
        ) {
            CompositionLocalProvider(LocalContentColor provides sampleColors.textPrimary) {
                AppCard(
                    modifier = Modifier.fillMaxWidth(),
                    style = settings.style,
                    colors = sampleColors,
                    shapes = shapes,
                    elevated = settings.style == AppStyle.MATERIAL_3_EXPRESSIVE,
                    contentPadding = PaddingValues(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = settings.style.chineseTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (settings.style == AppStyle.MATERIAL_3_EXPRESSIVE) {
                                        FontWeight.ExtraBold
                                    } else {
                                        FontWeight.SemiBold
                                    },
                                    color = if (settings.style == AppStyle.MATERIAL_3_EXPRESSIVE) {
                                        sampleColors.onPrimaryContainer
                                    } else {
                                        sampleColors.textPrimary
                                    },
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "番茄 25 分钟 · 数学一",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sampleColors.textSecondary,
                                    maxLines = 1,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                )
                            }
                            MiniFabPreview(style = settings.style)
                        }
                        AppProgressBar(
                            progress = { 0.68f },
                            style = settings.style,
                            colors = sampleColors,
                            shapes = shapes,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Lv.28 · 连续专注 12 天",
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.labelMedium,
                                color = sampleColors.textSecondary,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "68%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (settings.style == AppStyle.MATERIAL_1) sampleColors.accent else sampleColors.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniFabPreview(style: AppStyle) {
    val colors = LocalAppColors.current
    when (style) {
        AppStyle.MATERIAL_1 -> Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(6.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.5f))
                .clip(CircleShape)
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(20.dp))
        }
        AppStyle.MATERIAL_2 -> Row(
            modifier = Modifier
                .height(32.dp)
                .shadow(3.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(colors.primary)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = colors.onPrimary, modifier = Modifier.size(16.dp))
            Text("专注", style = MaterialTheme.typography.labelSmall, color = colors.onPrimary, fontWeight = FontWeight.SemiBold)
        }
        AppStyle.MATERIAL_3 -> Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(20.dp))
        }
        AppStyle.MATERIAL_3_EXPRESSIVE -> Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.accent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = colors.onAccent, modifier = Modifier.size(24.dp))
        }
    }
}

internal val AppStyle.chineseTitle: String
    get() = when (this) {
        AppStyle.MATERIAL_1 -> "Material 1 · 拟物纸片"
        AppStyle.MATERIAL_2 -> "Material 2 · 现代净白"
        AppStyle.MATERIAL_3 -> "Material 3 · Material You"
        AppStyle.MATERIAL_3_EXPRESSIVE -> "M3 Expressive · 表现主义"
    }

internal val AppStyle.chineseSubtitle: String
    get() = when (this) {
        AppStyle.MATERIAL_1 -> "2014 拟物物理阴影 · 实色顶栏 · 圆形 FAB"
        AppStyle.MATERIAL_2 -> "2018 净白描边卡片 · 胶囊拓展 FAB"
        AppStyle.MATERIAL_3 -> "2021 无阴影色阶容器 · 方圆 FAB · 药丸底栏"
        AppStyle.MATERIAL_3_EXPRESSIVE -> "2025 夸张大色块 · 弹簧形变 · 悬浮药丸栏"
    }

internal val AppStyle.eraBadge: String
    get() = when (this) {
        AppStyle.MATERIAL_1 -> "2014 · 1代"
        AppStyle.MATERIAL_2 -> "2018 · 2代"
        AppStyle.MATERIAL_3 -> "2021 · 3代"
        AppStyle.MATERIAL_3_EXPRESSIVE -> "2025 · 4代"
    }

internal val ColorPreset.chineseTitle: String
    get() = when (this) {
        ColorPreset.INDIGO_PINK -> "靛蓝 × 玫红"
        ColorPreset.TEAL_AMBER -> "青绿 × 琥珀橙"
        ColorPreset.BLUE_CORAL -> "谷歌蓝 × 珊瑚红"
        ColorPreset.SYSTEM_DYNAMIC -> "系统壁纸取色"
    }

internal val ColorPreset.chineseSubtitle: String
    get() = when (this) {
        ColorPreset.INDIGO_PINK -> "Android 5.0 官方默认标杆"
        ColorPreset.TEAL_AMBER -> "Lollipop 系统与时钟经典"
        ColorPreset.BLUE_CORAL -> "早期 Inbox / 日历经典"
        ColorPreset.SYSTEM_DYNAMIC -> "Android 12+ 动态壁纸色系"
    }
