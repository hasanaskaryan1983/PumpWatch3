package com.pumpwatch.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.pumpwatch.app.ui.design.AppColor
import com.pumpwatch.app.ui.design.AppType
import com.pumpwatch.app.ui.design.Radius
import com.pumpwatch.app.ui.design.Spacing
import com.pumpwatch.app.ui.design.TabPalette
import com.pumpwatch.app.ui.design.dirColor
import com.pumpwatch.app.ui.design.formatPercent
import com.pumpwatch.app.ui.design.formatPrice

data class SignalView(
    val symbol: String,
    val entry: Double?,
    val target: Double?,
    val stop: Double?,
    val confidence: Int?,
    val reasons: List<String>,
    val spark: List<Float>,
    val source: String,
    val ageSec: Long,
)

@Composable
fun SignalCard(s: SignalView, tabKey: String) {
    val accent = TabPalette.accent(tabKey)
    GlassCard(accent = accent, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth()) {
            Text(s.symbol, style = AppType.section)
            Spacer(Modifier.height(Spacing.s3))
            PriceLine("Entry", s.entry, AppColor.Accent2)
            PriceLine("Target", s.target, AppColor.Up)
            PriceLine("Stop", s.stop, AppColor.Down)
            Spacer(Modifier.height(Spacing.s4))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ConfidenceRing(score = s.confidence, accent = AppColor.Accent)
                Spacer(Modifier.width(Spacing.s4))
                MiniSparkline(
                    points = s.spark,
                    color = AppColor.Accent2,
                    modifier = Modifier.weight(1f).height(48.dp)
                )
            }
            Spacer(Modifier.height(Spacing.s3))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s2)) {
                s.reasons.forEach { ReasonChip(it) }
            }
            Spacer(Modifier.height(Spacing.s3))
            SourceAgeLine(s.source, s.ageSec)
        }
    }
}

@Composable
private fun PriceLine(label: String, value: Double?, color: Color) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = AppType.sub)
        Text(
            formatPrice(value),
            style = AppType.bodyNum.copy(
                color = if (value == null) AppColor.TextSub else color
            ),
        )
    }
}

@Composable
fun ConfidenceRing(score: Int?, accent: Color, ringSize: Int = 64) {
    Box(Modifier.size(ringSize.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxWidth()) {
            val stroke = 5.dp.toPx()
            val r = (this.size.minDimension - stroke) / 2f
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val tl = Offset(cx - r, cy - r)
            val sz = Size(r * 2, r * 2)
            drawArc(
                Color.White.copy(alpha = 0.08f), -90f, 360f, false,
                style = Stroke(stroke, cap = StrokeCap.Round), topLeft = tl, size = sz
            )
            val frac = (score ?: 0).coerceIn(0, 100) / 100f
            if (frac > 0f) drawArc(
                color = AppColor.Accent,
                startAngle = -90f, sweepAngle = 360f * frac, useCenter = false,
                style = Stroke(stroke, cap = StrokeCap.Round), topLeft = tl, size = sz,
            )
        }
        Text(
            score?.let { "$it" } ?: "—",
            style = AppType.sectionNum.copy(
                color = if (score == null) AppColor.TextSub else AppColor.Text
            ),
        )
    }
}

@Composable
fun MiniSparkline(points: List<Float>, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (points.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val step = w / (points.size - 1)
        val path = Path()
        points.forEachIndexed { i, v ->
            val x = i * step
            val y = h - (v.coerceIn(0f, 1f) * h * 0.8f + h * 0.1f)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(path, color, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun ReasonChip(text: String) {
    Box(
        Modifier
            .background(AppColor.SurfaceHi, RoundedCornerShape(Radius.chip))
            .padding(horizontal = Spacing.s2, vertical = Spacing.s1)
    ) { Text(text, style = AppType.tiny) }
}

data class CoinRowView(
    val symbol: String,
    val price: Double?,
    val change24h: Double?,
    val spark: List<Float>,
    val source: String,
    val ageSec: Long,
)

@Composable
fun CoinRow(c: CoinRowView, tabKey: String) {
    val accent = TabPalette.accent(tabKey)
    GlassCard(
        accent = accent,
        modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.s1),
        radius = Radius.card,
        contentPadding = Spacing.s3
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(32.dp).background(AppColor.SurfaceHi, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    c.symbol.take(1).uppercase(),
                    style = AppType.sub.copy(color = AppColor.Accent)
                )
            }
            Spacer(Modifier.width(Spacing.s3))
            Column(Modifier.weight(1f)) {
                Text(c.symbol, style = AppType.body)
                Text(c.source.ifBlank { "—" }, style = AppType.tiny)
            }
            MiniSparkline(
                c.spark,
                color = dirColor(c.change24h),
                modifier = Modifier.width(56.dp).height(24.dp)
            )
            Spacer(Modifier.width(Spacing.s3))
            Column(horizontalAlignment = Alignment.End) {
                Text(formatPrice(c.price), style = AppType.bodyNum)
                Text(
                    formatPercent(c.change24h),
                    style = AppType.subNum.copy(color = dirColor(c.change24h))
                )
            }
        }
    }
}

@Composable
fun StatTile(title: String, value: String, accent: Color, sub: String? = null) {
    GlassCard(accent = accent, modifier = Modifier.fillMaxWidth(), radius = Radius.card) {
        Column(Modifier.fillMaxWidth()) {
            Text(title, style = AppType.tiny)
            Spacer(Modifier.height(Spacing.s1))
            Text(value, style = AppType.sectionNum)
            if (sub != null) {
                Spacer(Modifier.height(Spacing.s1))
                Text(sub, style = AppType.tiny.copy(color = AppColor.Accent))
            }
        }
    }
}
