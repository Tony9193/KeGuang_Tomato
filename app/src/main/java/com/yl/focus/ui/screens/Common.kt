package com.yl.focus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.yl.focus.core.DurationFormatter
import com.yl.focus.ui.components.AppCard
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppDimens
import com.yl.focus.ui.theme.LocalAppStyle
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.ln

/** Curated Material classic & subject color presets. */
internal val ColorPresets: List<String> = listOf(
    "#3F51B5",
    "#009688",
    "#2196F3",
    "#FF4081",
    "#FF6D00",
    "#F44336",
    "#673AB7",
    "#4CAF50",
    "#E91E63",
    "#607D8B",
)

@Composable
internal fun ScreenTitle(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingMedium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                )
            }
        }
        trailing?.invoke(this)
    }
}

@Composable
internal fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            modifier = Modifier.weight(1f).semantics { heading() },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
        )
        trailing?.invoke()
    }
}

@Composable
internal fun PillBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalAppColors.current.primaryContainer,
    contentColor: Color = LocalAppColors.current.onPrimaryContainer,
) {
    val style = LocalAppStyle.current
    val shape = when (style) {
        AppStyle.MATERIAL_1 -> RoundedCornerShape(2.dp)
        AppStyle.MATERIAL_2 -> RoundedCornerShape(4.dp)
        AppStyle.MATERIAL_3, AppStyle.MATERIAL_3_EXPRESSIVE -> RoundedCornerShape(999.dp)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (style == AppStyle.MATERIAL_3_EXPRESSIVE) FontWeight.Bold else FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
        )
    }
}

@Composable
internal fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    content: @Composable () -> Unit,
) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    AppCard(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(dimens.spacingMedium)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
                if (!description.isNullOrBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                    )
                }
            }
            content()
        }
    }
}

internal fun parseHexColor(value: String): Color? {
    val normalized = value.trim().removePrefix("#")
    if (normalized.length == 3) {
        val expanded = buildString(6) {
            normalized.forEach { append(it); append(it) }
        }
        return parseHexColor("#$expanded")
    }
    if (normalized.length != 6 && normalized.length != 8) return null
    if (normalized.any { it.digitToIntOrNull(16) == null }) return null
    val argb = if (normalized.length == 6) "FF$normalized" else normalized
    return runCatching { Color(argb.toLong(16).toInt()) }.getOrNull()
}

internal fun Color.contrastingContentColor(): Color =
    if (luminance() > 0.45f) Color.Black else Color.White

internal fun heatColorFor(ms: Long, maxMs: Long, colors: AppColors): Color {
    val scale = colors.heatScale
    if (scale.isEmpty()) return colors.surfaceElevated
    if (ms <= 0L) return scale.first()
    if (maxMs <= 0L) return scale.first()
    val ratio = if (maxMs <= 1L) 1f else (ln(ms.toDouble() + 1.0) / ln(maxMs.toDouble() + 1.0)).toFloat()
    val index = ceil(ratio.coerceIn(0f, 1f) * (scale.size - 1)).toInt().coerceAtLeast(1)
    return scale[index.coerceAtMost(scale.lastIndex)]
}

internal fun formatDecimal(value: Double, decimals: Int = 1): String =
    if (!value.isFinite()) "0" else String.format(Locale.ROOT, "%.${decimals.coerceIn(0, 3)}f", value)
        .trimEnd('0').trimEnd('.')

internal fun formatHoursWithUnit(hours: Double): String =
    DurationFormatter.formatHoursPrecise(hours)

internal fun formatPercent(value: Double): String =
    "${(value.coerceIn(0.0, 1.0) * 100).toInt()}%"

@Composable
internal fun CenteredMessage(text: String, modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    val dimens = LocalAppDimens.current
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimens.spacingSmall),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
        )
    }
}
