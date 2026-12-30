package com.wearphones.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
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
    caseBatteryText: String,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "hwMotion")
    val floatL by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatL"
    )
    val floatR by transition.animateFloat(
        initialValue = 5f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatR"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(175.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(165.dp)
        ) {
            val cx = size.width / 2f
            val cy = size.height / 2f

            if (earphoneId == EarphoneId.HTC_NE40C) {
                // HTC NE40C side-by-side (ref 232281.jpg composition)
                drawDetailedBud(Offset(cx - 210f, cy + floatL), isLeft = true, hasSiliconeTip = true)
                drawDetailedBud(Offset(cx - 105f, cy + floatR), isLeft = false, hasSiliconeTip = true)

                val cLeft = cx + 18f
                val cTop = cy - 66f
                val cW = 148f
                val cH = 132f

                // Rotary knob on right edge
                drawRoundRect(
                    color = Color(0xFF56565C),
                    topLeft = Offset(cLeft + cW - 3f, cy - 16f),
                    size = Size(14f, 32f),
                    cornerRadius = CornerRadius(5f, 5f)
                )

                // Dark matte case body
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF28282B), Color(0xFF0E0E10))),
                    topLeft = Offset(cLeft, cTop),
                    size = Size(cW, cH),
                    cornerRadius = CornerRadius(34f, 34f)
                )
                drawRoundRect(
                    color = Color(0xFF3E3E42),
                    topLeft = Offset(cLeft, cTop),
                    size = Size(cW, cH),
                    cornerRadius = CornerRadius(34f, 34f),
                    style = Stroke(width = 2f)
                )

                // Full-color smart touch screen
                drawRoundRect(
                    color = Color(0xFF070709),
                    topLeft = Offset(cLeft + 16f, cTop + 16f),
                    size = Size(cW - 32f, cH - 32f),
                    cornerRadius = CornerRadius(22f, 22f)
                )
                drawRoundRect(
                    color = WpAccent.copy(alpha = pulse * 0.65f),
                    topLeft = Offset(cLeft + 16f, cTop + 16f),
                    size = Size(cW - 32f, cH - 32f),
                    cornerRadius = CornerRadius(22f, 22f),
                    style = Stroke(width = 1.6f)
                )

                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#EBE5DD")
                    textSize = 24f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    caseBatteryText,
                    cLeft + cW / 2f,
                    cy - 2f,
                    paint
                )
                val sub = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#CBB194")
                    textSize = 14f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    "NE40C",
                    cLeft + cW / 2f,
                    cy + 20f,
                    sub
                )
            } else {
                // Vivan Infinity GT2S side-by-side semi-in-ear + oval LED case
                drawDetailedBud(Offset(cx - 210f, cy + floatL), isLeft = true, hasSiliconeTip = false)
                drawDetailedBud(Offset(cx - 105f, cy + floatR), isLeft = false, hasSiliconeTip = false)

                val cLeft = cx + 8f
                val cTop = cy - 58f
                val cW = 178f
                val cH = 116f

                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(Color(0xFF28282B), Color(0xFF0C0C0E))),
                    topLeft = Offset(cLeft, cTop),
                    size = Size(cW, cH),
                    cornerRadius = CornerRadius(58f, 58f)
                )
                drawRoundRect(
                    color = Color(0xFF3E3E42),
                    topLeft = Offset(cLeft, cTop),
                    size = Size(cW, cH),
                    cornerRadius = CornerRadius(58f, 58f),
                    style = Stroke(width = 2f)
                )
                drawLine(
                    color = Color(0xFF353538),
                    start = Offset(cLeft + 10f, cy - 10f),
                    end = Offset(cLeft + cW - 10f, cy - 10f),
                    strokeWidth = 1.6f
                )
                // Glowing green LED digital display
                val ledW = 74f
                drawRoundRect(
                    color = Color(0xFF040D07),
                    topLeft = Offset(cLeft + (cW - ledW) / 2f, cy + 4f),
                    size = Size(ledW, 34f),
                    cornerRadius = CornerRadius(9f, 9f)
                )
                val ledPaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#30D158")
                    textSize = 21f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText(
                    caseBatteryText.replace("%", ""),
                    cLeft + cW / 2f,
                    cy + 28f,
                    ledPaint
                )
                drawLine(
                    color = WpGreen.copy(alpha = pulse),
                    start = Offset(cLeft + 26f, cy + 21f),
                    end = Offset(cLeft + 42f, cy + 21f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = WpGreen.copy(alpha = pulse),
                    start = Offset(cLeft + cW - 42f, cy + 21f),
                    end = Offset(cLeft + cW - 26f, cy + 21f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawDetailedBud(center: Offset, isLeft: Boolean, hasSiliconeTip: Boolean) {
    val dir = if (isLeft) 1f else -1f
    // Stem
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF3A3A3F), Color(0xFF141416))),
        topLeft = Offset(center.x - 10f, center.y + 4f),
        size = Size(20f, 58f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    // Head shell
    val path = Path().apply {
        addOval(Rect(center.x - 26f, center.y - 26f, center.x + 26f, center.y + 20f))
    }
    drawPath(
        path = path,
        brush = Brush.radialGradient(
            listOf(Color(0xFF4F4F56), Color(0xFF151517)),
            center = Offset(center.x - dir * 6f, center.y - 10f),
            radius = 34f
        )
    )
    if (hasSiliconeTip) {
        drawOval(
            color = Color(0xFF26262A),
            topLeft = Offset(center.x + dir * 13f - 10f, center.y - 15f),
            size = Size(20f, 22f)
        )
    } else {
        drawRoundRect(
            color = Color(0xFF0A0A0C),
            topLeft = Offset(center.x + dir * 10f - 4f, center.y - 12f),
            size = Size(8f, 17f),
            cornerRadius = CornerRadius(4f, 4f)
        )
    }
    // Subtle specular highlight
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = 4f,
        center = Offset(center.x - dir * 7f, center.y - 14f)
    )
}

@Composable
fun BatteryRingsRow(
    leftPct: Int?,
    rightPct: Int?,
    casePct: Int?,
    isCharging: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        BatteryRingRef(badge = "L", percent = leftPct, showBolt = isCharging)
        BatteryRingRef(badge = "R", percent = rightPct, showBolt = false)
        BatteryRingRef(badge = "Case", percent = casePct, showBolt = false)
    }
}

@Composable
private fun BatteryRingRef(badge: String, percent: Int?, showBolt: Boolean) {
    val sweep = ((percent ?: 0).coerceIn(0, 100) / 100f) * 360f
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(54.dp)) {
                val stroke = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = Color(0xFF232325),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                if (percent != null) {
                    drawArc(
                        color = WpGreen,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke
                    )
                }
            }
            if (showBolt) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = WpGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(horizontal = if (badge.length == 1) 5.dp else 6.dp, vertical = 1.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badge,
                    color = Color.Black,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = percent?.let { "$it%" } ?: "--%",
                color = WpTextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
