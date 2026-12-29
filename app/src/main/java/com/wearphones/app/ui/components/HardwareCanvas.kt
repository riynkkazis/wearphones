package com.wearphones.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wearphones.app.data.EarphoneId
import com.wearphones.app.ui.theme.WpAccent
import com.wearphones.app.ui.theme.WpGreen
import com.wearphones.app.ui.theme.WpTextPrimary
import com.wearphones.app.ui.theme.WpTextSecondary

@Composable
fun EarphoneHeroAnimation(
    earphoneId: EarphoneId,
    caseBattery: Int,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "earphoneFloat")
    val floatLeft by transition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatLeft"
    )
    val floatRight by transition.animateFloat(
        initialValue = 6f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatRight"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Ambient spotlight glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        (if (earphoneId == EarphoneId.HTC_NE40C) WpAccent else WpGreen)
                            .copy(alpha = glowPulse * 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(cx + 55f, cy),
                    radius = 220f
                ),
                radius = 220f,
                center = Offset(cx + 55f, cy)
            )

            if (earphoneId == EarphoneId.HTC_NE40C) {
                // HTC NE40C: Floating in-ear buds (with silicone tips)
                drawInEarBud(Offset(cx - 190f, cy - 10f + floatLeft), isLeft = true)
                drawInEarBud(Offset(cx - 100f, cy - 10f + floatRight), isLeft = false)

                // HTC NE40C: Square-rounded smart touch screen charging case + rotary knob
                val caseLeft = cx + 10f
                val caseTop = cy - 72f
                val caseW = 152f
                val caseH = 144f

                // Rotary knob on right side
                drawRoundRect(
                    color = Color(0xFF5A5A60),
                    topLeft = Offset(caseLeft + caseW - 4f, cy - 18f),
                    size = Size(16f, 36f),
                    cornerRadius = CornerRadius(6f, 6f)
                )

                // Case body
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF333336), Color(0xFF141416))
                    ),
                    topLeft = Offset(caseLeft, caseTop),
                    size = Size(caseW, caseH),
                    cornerRadius = CornerRadius(38f, 38f)
                )
                drawRoundRect(
                    color = Color(0xFF48484D),
                    topLeft = Offset(caseLeft, caseTop),
                    size = Size(caseW, caseH),
                    cornerRadius = CornerRadius(38f, 38f),
                    style = Stroke(width = 2.5f)
                )

                // Full-color smart touch screen bezel
                val scrPad = 18f
                drawRoundRect(
                    color = Color(0xFF0A0A0C),
                    topLeft = Offset(caseLeft + scrPad, caseTop + scrPad),
                    size = Size(caseW - scrPad * 2, caseH - scrPad * 2),
                    cornerRadius = CornerRadius(24f, 24f)
                )
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(WpAccent.copy(alpha = glowPulse), Color(0xFF2B2B2E))
                    ),
                    topLeft = Offset(caseLeft + scrPad, caseTop + scrPad),
                    size = Size(caseW - scrPad * 2, caseH - scrPad * 2),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 1.8f)
                )

                // Smart screen mini UI readout
                val textPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#EBE5DD")
                    textSize = 26f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "$caseBattery%",
                    caseLeft + caseW / 2f,
                    cy - 2f,
                    textPaint
                )
                val subPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#CBB194")
                    textSize = 16f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "AI · NE40C",
                    caseLeft + caseW / 2f,
                    cy + 24f,
                    subPaint
                )
            } else {
                // Vivan Infinity GT2S: Floating semi-in-ear buds (no rubber tips)
                drawSemiInEarBud(Offset(cx - 190f, cy - 8f + floatLeft), isLeft = true)
                drawSemiInEarBud(Offset(cx - 102f, cy - 8f + floatRight), isLeft = false)

                // Vivan GT2S: Sleek oval case with green LED digital battery readout
                val caseLeft = cx - 4f
                val caseTop = cy - 58f
                val caseW = 178f
                val caseH = 116f

                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF2C2C2F), Color(0xFF101012))
                    ),
                    topLeft = Offset(caseLeft, caseTop),
                    size = Size(caseW, caseH),
                    cornerRadius = CornerRadius(58f, 58f)
                )
                drawRoundRect(
                    color = Color(0xFF454549),
                    topLeft = Offset(caseLeft, caseTop),
                    size = Size(caseW, caseH),
                    cornerRadius = CornerRadius(58f, 58f),
                    style = Stroke(width = 2.2f)
                )

                // Lid seam line
                drawLine(
                    color = Color(0xFF3E3E42),
                    start = Offset(caseLeft + 10f, cy - 10f),
                    end = Offset(caseLeft + caseW - 10f, cy - 10f),
                    strokeWidth = 2f
                )

                // Green LED digital display window
                val ledW = 78f
                val ledH = 38f
                drawRoundRect(
                    color = Color(0xFF061109),
                    topLeft = Offset(caseLeft + (caseW - ledW) / 2f, cy + 4f),
                    size = Size(ledW, ledH),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                val ledPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#30D158")
                    textSize = 24f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "$caseBattery",
                    caseLeft + caseW / 2f,
                    cy + 31f,
                    ledPaint
                )
                // Mini charging bar lines
                drawLine(
                    color = WpGreen.copy(alpha = glowPulse + 0.35f),
                    start = Offset(caseLeft + 26f, cy + 23f),
                    end = Offset(caseLeft + 40f, cy + 23f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = WpGreen.copy(alpha = glowPulse + 0.35f),
                    start = Offset(caseLeft + caseW - 40f, cy + 23f),
                    end = Offset(caseLeft + caseW - 26f, cy + 23f),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawInEarBud(
    center: Offset,
    isLeft: Boolean
) {
    val dir = if (isLeft) 1f else -1f
    // Stem
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF444448), Color(0xFF1A1A1D))),
        topLeft = Offset(center.x - 11f, center.y + 4f),
        size = Size(22f, 64f),
        cornerRadius = CornerRadius(11f, 11f)
    )
    // Head body
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFF56565C), Color(0xFF19191B)),
            center = Offset(center.x, center.y - 8f),
            radius = 30f
        ),
        radius = 27f,
        center = Offset(center.x, center.y - 4f)
    )
    // Silicone ear tip
    drawOval(
        color = Color(0xFF28282C),
        topLeft = Offset(center.x + dir * 12f - 10f, center.y - 16f),
        size = Size(20f, 22f)
    )
    // Subtle metallic accent
    drawCircle(
        color = WpAccent.copy(alpha = 0.7f),
        radius = 3.5f,
        center = Offset(center.x, center.y + 52f)
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSemiInEarBud(
    center: Offset,
    isLeft: Boolean
) {
    val dir = if (isLeft) 1f else -1f
    // Slim stem
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF3F3F44), Color(0xFF18181A))),
        topLeft = Offset(center.x - 9f, center.y + 6f),
        size = Size(18f, 60f),
        cornerRadius = CornerRadius(9f, 9f)
    )
    // Sculpted semi-in-ear head (no rubber tip)
    val path = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - 24f,
                top = center.y - 26f,
                right = center.x + 24f,
                bottom = center.y + 18f
            )
        )
    }
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            listOf(Color(0xFF606066), Color(0xFF1C1C1F)),
            center = Offset(center.x - dir * 6f, center.y - 10f),
            radius = 32f
        )
    )
    // Acoustic grille slot
    drawRoundRect(
        color = Color(0xFF0A0A0C),
        topLeft = Offset(center.x + dir * 9f - 4f, center.y - 12f),
        size = Size(8f, 18f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    // Tiny green LED dot
    drawCircle(
        color = WpGreen.copy(alpha = 0.85f),
        radius = 3f,
        center = Offset(center.x, center.y + 52f)
    )
}

@Composable
fun BatteryRingsRow(
    left: Int,
    right: Int,
    casePct: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BatteryRingItem(label = "Kiri (L)", percent = left)
        BatteryRingItem(label = "Kanan (R)", percent = right)
        BatteryRingItem(label = "Case", percent = casePct)
    }
}

@Composable
private fun BatteryRingItem(label: String, percent: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(64.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(64.dp)) {
                val stroke = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = Color(0xFF262629),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                drawArc(
                    color = WpGreen,
                    startAngle = -90f,
                    sweepAngle = 360f * (percent.coerceIn(0, 100) / 100f),
                    useCenter = false,
                    style = stroke
                )
            }
            Text(
                text = "$percent%",
                color = WpTextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = WpTextSecondary,
            fontSize = 12.sp
        )
    }
}
