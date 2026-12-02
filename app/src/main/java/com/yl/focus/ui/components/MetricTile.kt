package com.yl.focus.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.yl.focus.ui.theme.AppColors
import com.yl.focus.ui.theme.AppShapes
import com.yl.focus.ui.theme.AppStyle
import com.yl.focus.ui.theme.LocalAppColors
import com.yl.focus.ui.theme.LocalAppShapes
import com.yl.focus.ui.theme.LocalAppStyle

/**
 * Compact metric summary for dashboards and statistics.
 *
 * The label, value, optional unit and optional detail are combined into one accessibility
 * description so a tile is announced as a single item. Values use the semantic accent;
 * pass `emphasizeValue = false` for neutral metric tiles.
 *
 * @param label short metric name.
 * @param value formatted metric value.
 * @param modifier outer tile modifier.
 * @param unit optional unit displayed beside [value].
 * @param detail optional supporting line.
 * @param emphasizeValue whether to tint the value with the accent color.
 * @param style visual style; defaults to [LocalAppStyle].
 * @param colors semantic palette; defaults to [LocalAppColors].
 * @param shapes shape tokens; defaults to [LocalAppShapes].
 */
@Composable
fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    detail: String? = null,
    emphasizeValue: Boolean = true,
    style: AppStyle = LocalAppStyle.current,
    colors: AppColors = LocalAppColors.current,
    shapes: AppShapes = LocalAppShapes.current,
) {
    val description = buildString {
        append(label)
        append(": ")
        append(value)
        if (!unit.isNullOrBlank()) append(" $unit")
        if (!detail.isNullOrBlank()) append(". $detail")
    }
    AppCard(
        modifier = modifier,
        style = style,
        colors = colors,
        shapes = shapes,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics { this.contentDescription = description },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.textSecondary) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = androidx.compose.ui.Alignment.Bottom,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides if (emphasizeValue) colors.accent else colors.textPrimary,
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (!unit.isNullOrBlank()) {
                    CompositionLocalProvider(LocalContentColor provides colors.textSecondary) {
                        Text(text = unit, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            if (!detail.isNullOrBlank()) {
                CompositionLocalProvider(LocalContentColor provides colors.textSecondary) {
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
