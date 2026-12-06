package com.pumpwatch.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.pumpwatch.app.ui.design.AppColor
import com.pumpwatch.app.ui.design.AppType
import com.pumpwatch.app.ui.design.Spacing
import com.pumpwatch.app.ui.design.TabPalette

@Composable
fun PWScaffold(
    tabKey: String,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val accent = TabPalette.accent(tabKey)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(AppColor.Bg, AppColor.Surface.copy(alpha = 0.55f), AppColor.Bg)
                )
            )
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = Spacing.s4,
                        end = Spacing.s4,
                        top = 44.dp,
                        bottom = Spacing.s3
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(title, style = AppType.title)
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .size(6.dp)
                        .background(accent, CircleShape)
                )
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = Spacing.s4),
                content = content,
            )
        }
    }
}
