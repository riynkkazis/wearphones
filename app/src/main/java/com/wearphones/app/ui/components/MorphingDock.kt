package com.wearphones.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wearphones.app.ui.theme.WpAccent
import com.wearphones.app.ui.theme.WpDock
import com.wearphones.app.ui.theme.WpSubPill
import com.wearphones.app.ui.theme.WpTextPrimary
import com.wearphones.app.ui.theme.WpTextSecondary

enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val subTabs: List<String>
) {
    DEVICE("Perangkat", Icons.Outlined.Headphones, emptyList()),
    SOUND("Suara", Icons.Outlined.GraphicEq, listOf("Player", "EQ", "Tidur")),
    TRANSLATE("AI", Icons.Outlined.Translate, listOf("Mode", "Bicara")),
    PROFILE("Audit", Icons.Outlined.Person, listOf("Spek", "Cari", "BT"))
}

@Composable
fun MorphingDock(
    selectedTab: MainTab,
    selectedSubTabIndex: Int,
    onSelectTab: (MainTab) -> Unit,
    onSelectSubTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Connected floating sub-pill with flared organic neck (ref 232278.jpg)
        AnimatedVisibility(
            visible = selectedTab.subTabs.isNotEmpty(),
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(WpDock)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    selectedTab.subTabs.forEachIndexed { index, title ->
                        val active = index == selectedSubTabIndex
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) WpSubPill else Color.Transparent)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onSelectSubTab(index) }
                                .padding(horizontal = 18.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (active) Color(0xFF1A1A18) else WpTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Smooth concave flared bridge connecting sub-pill to dock (ref 232278.jpg)
                Canvas(
                    modifier = Modifier
                        .width(38.dp)
                        .height(10.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val bridge = Path().apply {
                        moveTo(0f, 0f)
                        quadraticBezierTo(w * 0.42f, h * 0.25f, w * 0.48f, h)
                        lineTo(w * 0.52f, h)
                        quadraticBezierTo(w * 0.58f, h * 0.25f, w, 0f)
                        close()
                    }
                    drawPath(path = bridge, color = WpDock)
                    val leftEdge = Path().apply {
                        moveTo(0f, 0f)
                        quadraticBezierTo(w * 0.42f, h * 0.25f, w * 0.48f, h)
                    }
                    val rightEdge = Path().apply {
                        moveTo(w, 0f)
                        quadraticBezierTo(w * 0.58f, h * 0.25f, w * 0.52f, h)
                    }
                    drawPath(leftEdge, WpAccent.copy(alpha = 0.72f), style = Stroke(width = 2.2f))
                    drawPath(rightEdge, WpAccent.copy(alpha = 0.72f), style = Stroke(width = 2.2f))
                }
            }
        }

        // Main ultra-clean pill dock (ref 232278.jpg)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(40.dp))
                .background(WpDock)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val pillModifier = if (isSelected) {
                    Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1D1D1B))
                        .border(1.3.dp, WpAccent, CircleShape)
                        .padding(horizontal = 18.dp, vertical = 11.dp)
                } else {
                    Modifier
                        .clip(CircleShape)
                        .padding(horizontal = 16.dp, vertical = 11.dp)
                }

                Row(
                    modifier = pillModifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onSelectTab(tab) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) WpTextPrimary else WpTextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = tab.label,
                            color = WpTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}
