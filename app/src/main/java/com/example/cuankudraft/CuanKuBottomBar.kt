package com.example.cuankudraft

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colors
private val PinkPrimary = Color(0xFFF25C93)
private val PinkBg = Color(0xFFFCE7F3)
private val LightGreyText = Color(0xFF6B7280)

private enum class CuanKuBottomIconType { BERANDA, LAPORAN, CHATBOT, PROFIL }

@Composable
fun CuanKuBottomBar(
    activeTab: Int = 0, // 0: Beranda, 1: Laporan, 2: Chatbot, 3: Profil, -1: Netral
    onNavigateToDashboard: () -> Unit,
    onNavigateToLaporan: () -> Unit,
    onNavigateToCatat: () -> Unit,
    onNavigateToChatbot: () -> Unit,
    onNavigateToProfil: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Slot 1: Beranda
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CuanKuBottomNavItem(
                        title = "Beranda",
                        isSelected = (activeTab == 0),
                        iconType = CuanKuBottomIconType.BERANDA,
                        onClick = onNavigateToDashboard
                    )
                }

                // Slot 2: Laporan
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CuanKuBottomNavItem(
                        title = "Laporan",
                        isSelected = (activeTab == 1),
                        iconType = CuanKuBottomIconType.LAPORAN,
                        onClick = onNavigateToLaporan
                    )
                }

                // Slot 3: Empty Center Slot reserved for FAB (+)
                Spacer(modifier = Modifier.weight(1f))

                // Slot 4: Chatbot
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CuanKuBottomNavItem(
                        title = "Chatbot",
                        isSelected = (activeTab == 2),
                        iconType = CuanKuBottomIconType.CHATBOT,
                        onClick = onNavigateToChatbot
                    )
                }

                // Slot 5: Profil
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CuanKuBottomNavItem(
                        title = "Profil",
                        isSelected = (activeTab == 3),
                        iconType = CuanKuBottomIconType.PROFIL,
                        onClick = onNavigateToProfil
                    )
                }
            }
        }

        // Protruding Center FAB (+)
        FloatingActionButton(
            onClick = onNavigateToCatat,
            modifier = Modifier
                .offset(y = (-18).dp)
                .size(54.dp),
            shape = CircleShape,
            containerColor = PinkPrimary,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 3.dp.toPx()
                drawLine(color = Color.White, start = Offset(w * 0.15f, h * 0.5f), end = Offset(w * 0.85f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(w * 0.5f, h * 0.15f), end = Offset(w * 0.5f, h * 0.85f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun CuanKuBottomNavItem(
    title: String,
    isSelected: Boolean,
    iconType: CuanKuBottomIconType,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val contentColor = if (isSelected) PinkPrimary else LightGreyText

    val innerBgModifier = if (isSelected) {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PinkBg)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    } else {
        Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                indication = null,
                interactionSource = interactionSource
            ) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = innerBgModifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.dp.toPx()

                when (iconType) {
                    CuanKuBottomIconType.BERANDA -> {
                        val boxSize = w * 0.38f
                        drawRoundRect(color = contentColor, topLeft = Offset(0f, 0f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = contentColor, topLeft = Offset(w - boxSize, 0f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = contentColor, topLeft = Offset(0f, h - boxSize), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = contentColor, topLeft = Offset(w - boxSize, h - boxSize), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                    }
                    CuanKuBottomIconType.LAPORAN -> {
                        drawRoundRect(color = contentColor, topLeft = Offset(w * 0.15f, h * 0.45f), size = Size(w * 0.18f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = contentColor, topLeft = Offset(w * 0.41f, h * 0.2f), size = Size(w * 0.18f, h * 0.8f), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = contentColor, topLeft = Offset(w * 0.67f, h * 0.6f), size = Size(w * 0.18f, h * 0.4f), cornerRadius = CornerRadius(2.dp.toPx()))
                    }
                    CuanKuBottomIconType.CHATBOT -> {
                        drawRoundRect(color = contentColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.55f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                        drawLine(color = contentColor, start = Offset(w * 0.5f, h * 0.1f), end = Offset(w * 0.5f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawCircle(color = contentColor, radius = strokeW * 1.2f, center = Offset(w * 0.5f, h * 0.1f))
                        drawCircle(color = contentColor, radius = strokeW, center = Offset(w * 0.35f, h * 0.45f))
                        drawCircle(color = contentColor, radius = strokeW, center = Offset(w * 0.65f, h * 0.45f))
                        drawLine(color = contentColor, start = Offset(w * 0.35f, h * 0.65f), end = Offset(w * 0.65f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                    CuanKuBottomIconType.PROFIL -> {
                        drawCircle(color = contentColor, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.28f), style = Stroke(width = strokeW))
                        drawArc(color = contentColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.15f, h * 0.55f), size = Size(w * 0.7f, h * 0.4f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CuanKuBottomBarPreview() {
    CuanKuBottomBar(
        activeTab = 0,
        onNavigateToDashboard = {},
        onNavigateToLaporan = {},
        onNavigateToCatat = {},
        onNavigateToChatbot = {},
        onNavigateToProfil = {}
    )
}
