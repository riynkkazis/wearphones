package com.wearphones.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
    DEVICE("Perangkat", Icons.Rounded.Headphones, emptyList()),
    SOUND("Suara", Icons.Rounded.GraphicEq, listOf("Player", "EQ", "Tidur")),
    TRANSLATE("AI", Icons.Rounded.Translate, listOf("Mode", "Teks")),
    PROFILE("Audit", Icons.Rounded.Person, listOf("Spek", "Cari", "BT"))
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
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Connected floating sub-pill (inspired by ref 232278.jpg)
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
                        .border(1.dp, WpAccent.copy(alpha = 0.28f), CircleShape)
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                color = if (active) Color.Black else WpTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
                // Subtle vertical connector line to dock
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(8.dp)
                        .background(WpAccent.copy(alpha = 0.65f))
                )
            }
        }

        // Main pill dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(36.dp))
                .background(WpDock)
                .border(1.dp, Color(0xFF323230), RoundedCornerShape(36.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MainTab.entries.forEach { tab ->
                val isSelected = tab == selectedTab
                val pillModifier = if (isSelected) {
                    Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF181816))
                        .border(1.2.dp, WpAccent, CircleShape)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                } else {
                    Modifier
                        .clip(CircleShape)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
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
                        Spacer(modifier = Modifier.width(6.dp))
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
