package com.pumpwatch.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pumpwatch.app.ui.design.AppColor
import com.pumpwatch.app.ui.design.AppType
import com.pumpwatch.app.ui.design.Radius
import com.pumpwatch.app.ui.design.Spacing

@Composable
fun GlassCard(
    accent: Color,
    modifier: Modifier = Modifier,
    radius: Dp = Radius.card,
    contentPadding: Dp = Spacing.s4,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(radius),
        color = AppColor.Surface,
        border = BorderStroke(1.dp, AppColor.Divider),
        shadowElevation = 0.dp
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun SourceAgeLine(
    source: String = "",
    ageSec: Long = -1L,
    tabKey: String = "",
    modifier: Modifier = Modifier,
    prefix: String = "",
    dim: Color = AppColor.TextOff
) {
    val ageText = when {
        ageSec < 0 -> "—"
        ageSec < 60 -> "${ageSec}s"
        ageSec < 3600 -> "${ageSec / 60}m"
        else -> "${ageSec / 3600}h"
    }
    val src = source.ifBlank { tabKey.ifBlank { "—" } }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.s1)
    ) {
        Text(src, style = AppType.tiny.copy(color = dim))
        Text("•", style = AppType.tiny.copy(color = dim))
        Text(ageText, style = AppType.tinyNum.copy(color = dim))
    }
}
