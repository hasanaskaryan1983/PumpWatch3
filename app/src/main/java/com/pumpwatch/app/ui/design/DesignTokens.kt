package com.pumpwatch.app.ui.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.abs

object Spacing {
    val s1 = 4.dp
    val s2 = 8.dp
    val s3 = 12.dp
    val s4 = 16.dp
    val s5 = 24.dp
}

object Radius {
    val chip = 8.dp
    val card = 12.dp
    val sheet = 20.dp
}

object AppColor {
    val Bg = Color(0xFF0B0F1A)
    val Surface = Color(0xFF141A2A)
    val SurfaceHi = Color(0xFF1C2438)
    val Divider = Color(0x14FFFFFF)

    val Accent = Color(0xFF7C5CFF)
    val Accent2 = Color(0xFF22D3EE)

    val Up = Color(0xFF16C784)
    val Down = Color(0xFFEA3943)
    val Warn = Color(0xFFF7A600)

    val Text = Color(0xFFFFFFFF)
    val TextSub = Color(0x99FFFFFF)
    val TextOff = Color(0x59FFFFFF)
}

private const val TNUM = "tnum"

object AppType {
    val title = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold,
        color = AppColor.Text
    )

    val section = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = 17.sp,
        fontWeight = FontWeight.SemiBold,
        color = AppColor.Text
    )

    val body = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium,
        color = AppColor.Text
    )

    val sub = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = AppColor.TextSub
    )

    val tiny = TextStyle(
        fontFamily = AppFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        color = AppColor.TextSub
    )

    val titleNum = title.copy(fontFeatureSettings = TNUM)
    val sectionNum = section.copy(fontFeatureSettings = TNUM)
    val bodyNum = body.copy(fontFeatureSettings = TNUM)
    val subNum = sub.copy(fontFeatureSettings = TNUM)
    val tinyNum = tiny.copy(fontFeatureSettings = TNUM)
}

fun formatPrice(value: Double?): String {
    if (value == null) return "—"
    return when {
        value >= 1.0 -> "$" + String.format(Locale.US, "%,.2f", value)
        value >= 0.01 -> "$" + String.format(Locale.US, "%.4f", value)
        else -> "$" + String.format(Locale.US, "%.8f", value).trimEnd('0').trimEnd('.')
    }
}

fun formatPercent(value: Double?): String {
    if (value == null) return "—"
    return String.format(Locale.US, "%+.2f%%", value)
}

fun formatCompact(value: Double?): String {
    if (value == null) return "—"
    val a = abs(value)
    return when {
        a >= 1_000_000_000 -> String.format(Locale.US, "%.1fB", value / 1_000_000_000)
        a >= 1_000_000 -> String.format(Locale.US, "%.1fM", value / 1_000_000)
        a >= 1_000 -> String.format(Locale.US, "%.1fK", value / 1_000)
        else -> String.format(Locale.US, "%.0f", value)
    }
}

fun dirColor(change: Double?): Color = when {
    change == null -> AppColor.TextSub
    change >= 0.0 -> AppColor.Up
    else -> AppColor.Down
}
