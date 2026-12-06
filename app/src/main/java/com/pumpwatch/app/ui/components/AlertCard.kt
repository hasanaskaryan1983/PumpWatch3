package com.pumpwatch.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.pumpwatch.app.ui.design.AppColor
import com.pumpwatch.app.ui.design.AppType
import com.pumpwatch.app.ui.design.Radius
import com.pumpwatch.app.ui.design.Spacing
import com.pumpwatch.app.ui.design.TabPalette

data class AlertView(
    val symbol: String,
    val type: String,
    val severity: Int,
    val title: String,
    val detail: String,
    val rank: Int?,
    val emoji: String,
    val source: String,
    val ageSec: Long,
    val contractChain: String? = null,
    val contractAddr: String? = null
)

@Composable
fun AlertCard(a: AlertView, tabKey: String) {
    val accent = TabPalette.accent(tabKey)
    val context = LocalContext.current
    val contractAddress = a.contractAddr
    var copied by remember(contractAddress) { mutableStateOf(false) }

    GlassCard(accent = accent, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    color = severityColor(a.severity).copy(alpha = 0.16f),
                    shape = RoundedCornerShape(Radius.chip)
                ) {
                    Text(
                        text = a.symbol,
                        style = AppType.sub.copy(color = severityColor(a.severity)),
                        modifier = Modifier.padding(
                            horizontal = Spacing.s2,
                            vertical = Spacing.s1
                        )
                    )
                }

                if (a.rank != null) {
                    Spacer(Modifier.width(Spacing.s2))
                    Text(text = "#${a.rank}", style = AppType.tinyNum)
                }

                Spacer(Modifier.weight(1f))
                SeverityChip(a.severity)
            }

            Spacer(Modifier.height(Spacing.s3))

            Text(text = a.title, style = AppType.body)

            Spacer(Modifier.height(Spacing.s1))

            Text(text = a.detail, style = AppType.sub)

            Spacer(Modifier.height(Spacing.s3))

            SourceAgeLine(source = a.source, ageSec = a.ageSec)

            if (contractAddress != null) {
                Spacer(Modifier.height(Spacing.s2))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (a.contractChain != null) {
                        Text(
                            text = a.contractChain,
                            style = AppType.tiny.copy(color = AppColor.Warn)
                        )
                        Spacer(Modifier.width(Spacing.s1))
                    }

                    Text(
                        text = addrShort(contractAddress),
                        style = AppType.tinyNum.copy(color = AppColor.Accent2),
                        modifier = Modifier.weight(1f)
                    )

                    Button(
                        onClick = {
                            try {
                                val clipboard = context.getSystemService(
                                    Context.CLIPBOARD_SERVICE
                                ) as ClipboardManager

                                clipboard.setPrimaryClip(
                                    ClipData.newPlainText("contract", contractAddress)
                                )
                                copied = true
                            } catch (_: Exception) {
                                copied = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AppColor.SurfaceHi,
                            contentColor = AppColor.Text
                        ),
                        shape = RoundedCornerShape(Radius.chip),
                        contentPadding = PaddingValues(
                            horizontal = Spacing.s2,
                            vertical = 2.dp
                        )
                    ) {
                        Text(
                            text = if (copied) "کپی شد" else "کپی",
                            style = AppType.tiny
                        )
                    }
                }
            } else if (a.contractChain != null) {
                Spacer(Modifier.height(Spacing.s2))
                Text(text = a.contractChain, style = AppType.tiny)
            }
        }
    }
}

private fun addrShort(address: String): String =
    if (address.length > 16) {
        "${address.take(6)}…${address.takeLast(4)}"
    } else {
        address
    }

@Composable
private fun SeverityChip(severity: Int) {
    val (label, color) = when (severity) {
        3 -> "شدید" to AppColor.Down
        2 -> "متوسط" to AppColor.Warn
        else -> "خفیف" to AppColor.Accent2
    }

    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(Radius.chip)
    ) {
        Text(
            text = label,
            style = AppType.tiny.copy(color = color),
            modifier = Modifier.padding(
                horizontal = Spacing.s2,
                vertical = Spacing.s1
            )
        )
    }
}

private fun severityColor(severity: Int): Color =
    when (severity) {
        3 -> AppColor.Down
        2 -> AppColor.Warn
        else -> AppColor.Accent2
    }
