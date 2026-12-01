package com.example.cuankudraft

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// Color definitions matching design specs
private val PinkPrimary = Color(0xFFEC4899)
private val PinkDark = Color(0xFFB81D5D)
private val MagentaDark = Color(0xFF9D174D)
private val PinkAccentButton = Color(0xFFF45B93)
private val BluePrimary = Color(0xFF38BDF8)
private val PurplePrimary = Color(0xFFC084FC)
private val YellowPrimary = Color(0xFFEAB308)
private val SoftYellowBg = Color(0xFFE4E677)

private val PinkBg = Color(0xFFFCE7F3)
private val BlueBg = Color(0xFFE0F2FE)
private val PurpleBg = Color(0xFFF3E8FF)
private val YellowBg = Color(0xFFFEF9C3)

private val DarkBlueText = Color(0xFF1E3A8A)
private val DarkMaroonText = Color(0xFF881337)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)

@Composable
fun StatistikScreen(
    onNavigateToLaporan: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    // Mode States
    var isPersonalMode by remember { mutableStateOf(true) } // true: Personal, false: Penjualan

    if (!isPersonalMode) {
        StatistikPenjualanScreen(
            onNavigateToPersonal = { isPersonalMode = true },
            onNavigateToCatatTransaksi = onNavigateToCatatTransaksi
        )
    } else {
        var isBulanan by remember { mutableStateOf(true) } // true: Bulanan, false: Tahunan
        var selectedBarIndex by remember { mutableIntStateOf(4) } // Default 5th bar (Feb/Mar)

        // Notification Dialog State
        var showNotificationDialog by remember { mutableStateOf(false) }

        // Category Detail Dialog State
        var selectedCategoryDetail by remember { mutableStateOf<String?>(null) }

        val backgroundGradient = Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFFF6F9), // Soft reddish white top
                Color(0xFFF8E1F4), // Soft transition
                Color(0xFFEAB8F5)  // Pastel purple-pink bottom
            )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
        ) {
            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBarSection(
                        onNotificationClick = { showNotificationDialog = true }
                    )
                },
                bottomBar = {
                    CuanKuBottomBar(
                        activeTab = 1,
                        onNavigateToDashboard = onNavigateToDashboard,
                        onNavigateToLaporan = { },
                        onNavigateToCatat = onNavigateToCatatTransaksi,
                        onNavigateToChatbot = onNavigateToChatbot,
                        onNavigateToProfil = onNavigateToProfil
                    )
                }
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Kartu Total Utama (Personal vs Penjualan)
                    TotalExpenseCard(isPersonalMode = isPersonalMode)

                    // 2. Switcher Mode: "Statistik Personal" vs "Statistik Penjualan"
                    ModeSwitcherSection(
                        isPersonalMode = isPersonalMode,
                        onModeChange = { isPersonalMode = it }
                    )

                    // 3. Header "Ringkasan Statistik" & Tombol "UNDUH LAPORAN"
                    RingkasanHeaderSection(
                        onNavigateToLaporan = onNavigateToLaporan
                    )

                    // 4. Kartu Kuning "Ringkasan Statistik" & 6-Bar Interactive Bar Chart
                    BarChartYellowCard(
                        isPersonalMode = isPersonalMode,
                        isBulanan = isBulanan,
                        onBulananToggle = { isBulanan = it },
                        selectedBarIndex = selectedBarIndex,
                        onBarSelected = { selectedBarIndex = it }
                    )

                    // 5. Expense Breakdown Section (Donut Chart + Legend Grid)
                    ExpenseBreakdownSection(
                        isPersonalMode = isPersonalMode,
                        onNavigateToLaporan = onNavigateToLaporan
                    )

                    // 6. Kartu Financial AI Assistant (Interactive Tip Cycle)
                    FinancialAIAssistantCard(isPersonalMode = isPersonalMode)

                    // 7. Bagian Kategori Pengeluaran / Penjualan
                    KategoriSection(
                        isPersonalMode = isPersonalMode,
                        onNavigateToLaporan = onNavigateToLaporan,
                        onCategoryClick = { selectedCategoryDetail = it }
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Notification Dialog
            if (showNotificationDialog) {
                NotificationDialog(
                    onDismiss = { showNotificationDialog = false }
                )
            }

            // Category Detail Quick Breakdown Dialog
            if (selectedCategoryDetail != null) {
                CategoryDetailDialog(
                    categoryName = selectedCategoryDetail!!,
                    isPersonalMode = isPersonalMode,
                    onDismiss = { selectedCategoryDetail = null }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. TOP APP BAR
// ---------------------------------------------------------------------------
@Composable
private fun TopAppBarSection(
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Canvas(modifier = Modifier.size(28.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = DarkBlueText,
                    cornerRadius = CornerRadius(w * 0.28f),
                    size = size
                )
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(w * 0.25f, h * 0.25f),
                    size = Size(w * 0.5f, h * 0.5f),
                    cornerRadius = CornerRadius(w * 0.12f),
                    style = Stroke(width = w * 0.1f)
                )
                drawCircle(
                    color = Color.White,
                    radius = w * 0.08f,
                    center = Offset(w * 0.6f, h * 0.5f)
                )
            }

            Text(
                text = "CuanKu",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlueText
            )
        }

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .clickable { onNotificationClick() }
                .padding(4.dp)
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.15f)
                    cubicTo(w * 0.3f, h * 0.15f, w * 0.2f, h * 0.35f, w * 0.2f, h * 0.55f)
                    lineTo(w * 0.15f, h * 0.72f)
                    lineTo(w * 0.85f, h * 0.72f)
                    lineTo(w * 0.8f, h * 0.55f)
                    cubicTo(w * 0.8f, h * 0.35f, w * 0.7f, h * 0.15f, w * 0.5f, h * 0.15f)
                    close()
                }
                drawPath(
                    path = path,
                    color = PinkPrimary,
                    style = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = PinkPrimary,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.4f, h * 0.75f),
                    size = Size(w * 0.2f, h * 0.15f),
                    style = Stroke(width = w * 0.09f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. KARTU TOTAL UTAMA (Personal / Penjualan)
// ---------------------------------------------------------------------------
@Composable
private fun TotalExpenseCard(
    isPersonalMode: Boolean
) {
    val titleText = if (isPersonalMode) "TOTAL PENGELUARAN" else "TOTAL PENJUALAN"
    val amountText = if (isPersonalMode) "Rp 2.850.000" else "Rp 4.500.000"
    val badgeText = if (isPersonalMode) "Aman (12%)" else "Naik (18%)"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titleText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightGreyText,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = amountText,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkMaroonText
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFFDCFCE7))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        val w = size.width
                        val h = size.height
                        val checkPath = Path().apply {
                            moveTo(w * 0.2f, h * 0.5f)
                            lineTo(w * 0.45f, h * 0.75f)
                            lineTo(w * 0.85f, h * 0.25f)
                        }
                        drawPath(
                            path = checkPath,
                            color = Color(0xFF166534),
                            style = Stroke(width = w * 0.18f, cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = badgeText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF166534)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp, 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFFFF1F2))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()
                    val strokeColor = Color(0xFFF472B6).copy(alpha = 0.5f)
                    
                    drawRoundRect(
                        color = strokeColor,
                        size = Size(w, h),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(width = strokeW)
                    )
                    drawCircle(
                        color = strokeColor,
                        radius = h * 0.25f,
                        center = Offset(w * 0.5f, h * 0.5f),
                        style = Stroke(width = strokeW)
                    )
                    drawCircle(color = strokeColor, radius = strokeW, center = Offset(w * 0.2f, h * 0.5f))
                    drawCircle(color = strokeColor, radius = strokeW, center = Offset(w * 0.8f, h * 0.5f))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. SWITCHER MODE: STATISTIK PERSONAL VS STATISTIK PENJUALAN
// ---------------------------------------------------------------------------
@Composable
private fun ModeSwitcherSection(
    isPersonalMode: Boolean,
    onModeChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Button: Statistik Personal
        ModeButton(
            modifier = Modifier.weight(1f),
            title = "Statistik\nPersonal",
            isSelected = isPersonalMode,
            iconType = ModeIconType.PERSONAL,
            onClick = { onModeChange(true) }
        )

        // Right Button: Statistik Penjualan
        ModeButton(
            modifier = Modifier.weight(1f),
            title = "Statistik\nPenjualan",
            isSelected = !isPersonalMode,
            iconType = ModeIconType.PENJUALAN,
            onClick = { onModeChange(false) }
        )
    }
}

private enum class ModeIconType { PERSONAL, PENJUALAN }

@Composable
private fun ModeButton(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    iconType: ModeIconType,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) PinkDark else PurpleBg
    val contentColor = if (isSelected) Color.White else DarkGreyText.copy(alpha = 0.7f)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor)
            .clickable { onClick() }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Canvas(modifier = Modifier.size(18.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.dp.toPx()

                when (iconType) {
                    ModeIconType.PERSONAL -> {
                        drawCircle(color = contentColor, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.3f), style = Stroke(width = strokeW))
                        drawArc(color = contentColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.15f, h * 0.55f), size = Size(w * 0.7f, h * 0.4f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                    ModeIconType.PENJUALAN -> {
                        drawRoundRect(color = contentColor, topLeft = Offset(w * 0.15f, h * 0.35f), size = Size(w * 0.7f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        drawLine(color = contentColor, start = Offset(w * 0.15f, h * 0.35f), end = Offset(w * 0.5f, h * 0.15f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = contentColor, start = Offset(w * 0.85f, h * 0.35f), end = Offset(w * 0.5f, h * 0.15f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                }
            }

            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 4. HEADER "RINGKASAN STATISTIK" & TOMBOL "UNDUH LAPORAN"
// ---------------------------------------------------------------------------
@Composable
private fun RingkasanHeaderSection(
    onNavigateToLaporan: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Ringkasan Statistik",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )

        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(PinkAccentButton)
                .clickable { onNavigateToLaporan() }
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "UNDUH\nLAPORAN",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                letterSpacing = 0.5.sp
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. KARTU KUNING "RINGKASAN STATISTIK" & 6-BAR INTERACTIVE BAR CHART
// ---------------------------------------------------------------------------
@Composable
private fun BarChartYellowCard(
    isPersonalMode: Boolean,
    isBulanan: Boolean,
    onBulananToggle: (Boolean) -> Unit,
    selectedBarIndex: Int,
    onBarSelected: (Int) -> Unit
) {
    val periodLabels = if (isBulanan) {
        listOf("Okt", "Nov", "Des", "Jan", "Feb", "Mar")
    } else {
        listOf("2021", "2022", "2023", "2024", "2025", "2026")
    }

    val periodNominals = if (isPersonalMode) {
        if (isBulanan) {
            listOf("1.400k", "1.650k", "2.100k", "1.900k", "2.050k", "1.800k")
        } else {
            listOf("18.5M", "21.2M", "24.0M", "22.8M", "25.4M", "28.5M")
        }
    } else {
        if (isBulanan) {
            listOf("3.200k", "3.800k", "4.900k", "4.100k", "4.200k", "4.500k")
        } else {
            listOf("35.0M", "42.0M", "48.5M", "51.0M", "54.2M", "60.0M")
        }
    }

    val barHeights = listOf(0.45f, 0.60f, 0.85f, 0.70f, 0.95f, 0.75f)

    val currentLabel = periodLabels.getOrElse(selectedBarIndex) { "Mar" }
    val currentAmount = periodNominals.getOrElse(selectedBarIndex) { "1.800k" }
    val titleType = if (isPersonalMode) "Pengeluaran" else "Penjualan"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SoftYellowBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.6f))
                            .padding(2.dp)
                    ) {
                        PillToggleItem(
                            title = "BULANAN",
                            isSelected = isBulanan,
                            onClick = { onBulananToggle(true) }
                        )
                        PillToggleItem(
                            title = "TAHUNAN",
                            isSelected = !isBulanan,
                            onClick = { onBulananToggle(false) }
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "$titleType\n$currentLabel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF713F12),
                        lineHeight = 20.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Rp $currentAmount",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF713F12)
                    )
                    Text(
                        text = if (isPersonalMode) "↓ 12% dari Feb" else "↑ 18% dari Feb",
                        fontSize = 11.sp,
                        color = Color(0xFF713F12).copy(alpha = 0.8f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    barHeights.forEachIndexed { index, fillRatio ->
                        val isSelected = index == selectedBarIndex
                        val barColor = if (isSelected) PinkAccentButton else Color(0xFFD4C27A)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable { onBarSelected(index) }
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.65f)
                                    .fillMaxHeight(fillRatio)
                                    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                    .background(barColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillToggleItem(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) PinkAccentButton else Color.Transparent
    val textColor = if (isSelected) Color.White else Color(0xFF713F12)

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            letterSpacing = 0.5.sp
        )
    }
}

// ---------------------------------------------------------------------------
// 6. EXPENSE BREAKDOWN SECTION (Donut Chart + Legend Grid)
// ---------------------------------------------------------------------------
@Composable
private fun ExpenseBreakdownSection(
    isPersonalMode: Boolean,
    onNavigateToLaporan: () -> Unit
) {
    val totalAmount = if (isPersonalMode) "Rp 1.800k" else "Rp 4.500k"

    val legendItems = if (isPersonalMode) {
        listOf(
            LegendData("Makanan & Minuman", "Rp 720.000 (40%)", PinkPrimary),
            LegendData("Edukasi", "Rp 450.000 (30%)", BluePrimary),
            LegendData("Transport", "Rp 360.000 (20%)", PurplePrimary),
            LegendData("Lifestyle", "Rp 270.000 (10%)", YellowPrimary)
        )
    } else {
        listOf(
            LegendData("Produk Terlaris", "Rp 1.800.000 (40%)", PinkPrimary),
            LegendData("Kemasan & Botol", "Rp 1.350.000 (30%)", BluePrimary),
            LegendData("Ongkos Kirim", "Rp 900.000 (20%)", PurplePrimary),
            LegendData("Promosi Ads", "Rp 450.000 (10%)", YellowPrimary)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Expense Breakdown",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToLaporan() },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .clip(CircleShape)
                        .clickable { onNavigateToLaporan() },
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 26.dp.toPx()
                        val outerOffset = strokeWidth / 2
                        val chartSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val chartTopLeft = Offset(outerOffset, outerOffset)

                        val gap = 6f
                        var startAngle = 270f

                        val items = listOf(
                            Pair(144f, PinkPrimary),
                            Pair(108f, BluePrimary),
                            Pair(72f, PurplePrimary),
                            Pair(36f, YellowPrimary)
                        )

                        for ((angle, color) in items) {
                            val sweepAngle = angle - gap
                            drawArc(
                                color = color,
                                startAngle = startAngle + (gap / 2f),
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                topLeft = chartTopLeft,
                                size = chartSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                            startAngle += angle
                        }

                        val innerStrokeWidth = 6.dp.toPx()
                        val innerOffset = strokeWidth + innerStrokeWidth
                        val innerSize = Size(size.width - (innerOffset * 2), size.height - (innerOffset * 2))
                        val innerTopLeft = Offset(innerOffset, innerOffset)

                        var innerStartAngle = 270f
                        val innerItems = listOf(
                            Pair(144f, PinkBg),
                            Pair(108f, BlueBg),
                            Pair(72f, PurpleBg),
                            Pair(36f, YellowBg)
                        )
                        for ((angle, color) in innerItems) {
                            drawArc(
                                color = color,
                                startAngle = innerStartAngle + (gap / 2f),
                                sweepAngle = angle - gap,
                                useCenter = false,
                                topLeft = innerTopLeft,
                                size = innerSize,
                                style = Stroke(width = innerStrokeWidth, cap = StrokeCap.Round)
                            )
                            innerStartAngle += angle
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TOTAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = LightGreyText,
                            letterSpacing = 0.5.sp
                        )
                        Text(
                            text = totalAmount,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LegendItem(
                            modifier = Modifier.weight(1f),
                            color = legendItems[0].color,
                            title = legendItems[0].title,
                            subtitle = legendItems[0].subtitle
                        )
                        LegendItem(
                            modifier = Modifier.weight(1f),
                            color = legendItems[1].color,
                            title = legendItems[1].title,
                            subtitle = legendItems[1].subtitle
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LegendItem(
                            modifier = Modifier.weight(1f),
                            color = legendItems[2].color,
                            title = legendItems[2].title,
                            subtitle = legendItems[2].subtitle
                        )
                        LegendItem(
                            modifier = Modifier.weight(1f),
                            color = legendItems[3].color,
                            title = legendItems[3].title,
                            subtitle = legendItems[3].subtitle
                        )
                    }
                }
            }
        }
    }
}

private data class LegendData(
    val title: String,
    val subtitle: String,
    val color: Color
)

@Composable
private fun LegendItem(
    modifier: Modifier = Modifier,
    color: Color,
    title: String,
    subtitle: String
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = LightGreyText
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. KARTU FINANCIAL AI ASSISTANT (Interactive Tip Cycle)
// ---------------------------------------------------------------------------
@Composable
private fun FinancialAIAssistantCard(
    isPersonalMode: Boolean
) {
    var aiTipIndex by remember { mutableIntStateOf(0) }

    val personalTips = remember {
        listOf(
            "Pengeluaran kamu menurun 12% dibandingkan bulan lalu. Pertahankan kebiasaan baik ini dan tetap bijak dalam mengatur prioritas agar kondisi keuangan semakin stabil.",
            "Alokasi Makanan & Minuman mencapai 40% dari total pengeluaran. Cobalah food prep mingguan untuk menghemat hingga Rp 250.000 bulan ini.",
            "Pengeluaran kategori Lifestyle berada di angka aman (10%). Kamu memiliki potensi sisa anggaran Rp 350.000 yang dapat disisihkan ke tabungan darurat."
        )
    }

    val salesTips = remember {
        listOf(
            "Penjualan bisnis kamu meningkat 18% bulan ini! Produk terlaris memberikan margin tertinggi. Tingkatkan stok untuk menganticipasi permintaan minggu depan.",
            "Biaya promosi ads (10%) menghasilkan Return on Ad Spend (ROAS) sebesar 4.2x. Sangat direkomendasikan menambah anggaran promosi sebesar 5%.",
            "Efisiensi pengemasan berhasil menekan HPP sebesar 8%. Pertahankan vendor bahan baku saat ini untuk menjaga margin keuntungan bisnis."
        )
    }

    val activeTips = if (isPersonalMode) personalTips else salesTips
    val currentTip = activeTips.getOrElse(aiTipIndex % activeTips.size) { activeTips[0] }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { aiTipIndex = (aiTipIndex + 1) % activeTips.size },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(PinkDark),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()

                    drawCircle(color = Color.White, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.4f), style = Stroke(width = strokeW))
                    drawLine(color = Color.White, start = Offset(w * 0.4f, h * 0.75f), end = Offset(w * 0.6f, h * 0.75f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = Color.White, start = Offset(w * 0.5f, h * 0.1f), end = Offset(w * 0.5f, h * 0.02f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Financial AI Assistant",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkMaroonText
                )

                Spacer(modifier = Modifier.height(4.dp))

                AnimatedContent(
                    targetState = currentTip,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "AITipAnimation"
                ) { tipText ->
                    Text(
                        text = tipText,
                        fontSize = 12.sp,
                        color = DarkMaroonText.copy(alpha = 0.9f),
                        lineHeight = 17.sp
                    )
                }
            }
        }
    }
}

private enum class CategoryIconType {
    FOOD, TRANSPORT, EDUCATION, LIFESTYLE
}

// ---------------------------------------------------------------------------
// 8. BAGIAN KATEGORI PENGELUARAN / PENJUALAN
// ---------------------------------------------------------------------------
@Composable
private fun KategoriSection(
    isPersonalMode: Boolean,
    onNavigateToLaporan: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    val sectionTitle = if (isPersonalMode) "Kategori Pengeluaran" else "Kategori Penjualan"

    val categories = if (isPersonalMode) {
        listOf(
            CategoryData("Makanan &\nMinuman", "Rp 720.000", PinkPrimary, PinkBg, 0.40f, CategoryIconType.FOOD),
            CategoryData("Transport", "Rp 360.000", PurplePrimary, PurpleBg, 0.20f, CategoryIconType.TRANSPORT),
            CategoryData("Edukasi", "Rp 450.000", BluePrimary, BlueBg, 0.30f, CategoryIconType.EDUCATION),
            CategoryData("Lifestyle", "Rp 270.000", YellowPrimary, YellowBg, 0.10f, CategoryIconType.LIFESTYLE)
        )
    } else {
        listOf(
            CategoryData("Produk Terlaris", "Rp 1.800.000", PinkPrimary, PinkBg, 0.40f, CategoryIconType.FOOD),
            CategoryData("Kemasan & Botol", "Rp 1.350.000", BluePrimary, BlueBg, 0.30f, CategoryIconType.EDUCATION),
            CategoryData("Ongkos Kirim", "Rp 900.000", PurplePrimary, PurpleBg, 0.20f, CategoryIconType.TRANSPORT),
            CategoryData("Promosi Ads", "Rp 450.000", YellowPrimary, YellowBg, 0.10f, CategoryIconType.LIFESTYLE)
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = sectionTitle,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText
            )
            Text(
                text = "Lihat Semua",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable { onNavigateToLaporan() }
            )
        }

        categories.forEach { catData ->
            CategoryCard(
                data = catData,
                onClick = { onCategoryClick(catData.title.replace("\n", " ")) }
            )
        }
    }
}

private data class CategoryData(
    val title: String,
    val amount: String,
    val accentColor: Color,
    val bgColor: Color,
    val progress: Float,
    val iconType: CategoryIconType
)

@Composable
private fun CategoryCard(
    data: CategoryData,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(data.bgColor),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeWidth = 2.dp.toPx()

                    when (data.iconType) {
                        CategoryIconType.FOOD -> {
                            drawLine(color = data.accentColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                            drawLine(color = data.accentColor, start = Offset(w * 0.2f, h * 0.2f), end = Offset(w * 0.2f, h * 0.4f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                            drawLine(color = data.accentColor, start = Offset(w * 0.4f, h * 0.2f), end = Offset(w * 0.4f, h * 0.4f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                            drawLine(color = data.accentColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                            drawArc(color = data.accentColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeWidth))
                        }
                        CategoryIconType.TRANSPORT -> {
                            val carPath = Path().apply {
                                moveTo(w * 0.15f, h * 0.6f)
                                lineTo(w * 0.25f, h * 0.4f)
                                lineTo(w * 0.75f, h * 0.4f)
                                lineTo(w * 0.85f, h * 0.6f)
                                lineTo(w * 0.9f, h * 0.6f)
                                lineTo(w * 0.9f, h * 0.75f)
                                lineTo(w * 0.1f, h * 0.75f)
                                lineTo(w * 0.1f, h * 0.6f)
                                close()
                            }
                            drawPath(path = carPath, color = data.accentColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                            drawCircle(color = data.accentColor, radius = strokeWidth * 1.2f, center = Offset(w * 0.3f, h * 0.75f))
                            drawCircle(color = data.accentColor, radius = strokeWidth * 1.2f, center = Offset(w * 0.7f, h * 0.75f))
                        }
                        CategoryIconType.EDUCATION -> {
                            val capPath = Path().apply {
                                moveTo(w * 0.5f, h * 0.25f)
                                lineTo(w * 0.9f, h * 0.45f)
                                lineTo(w * 0.5f, h * 0.65f)
                                lineTo(w * 0.1f, h * 0.45f)
                                close()
                            }
                            drawPath(path = capPath, color = data.accentColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                            val baseCap = Path().apply {
                                moveTo(w * 0.3f, h * 0.56f)
                                lineTo(w * 0.3f, h * 0.75f)
                                cubicTo(w * 0.3f, h * 0.85f, w * 0.7f, h * 0.85f, w * 0.7f, h * 0.75f)
                                lineTo(w * 0.7f, h * 0.56f)
                            }
                            drawPath(path = baseCap, color = data.accentColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                        }
                        CategoryIconType.LIFESTYLE -> {
                            val hangerPath = Path().apply {
                                moveTo(w * 0.5f, h * 0.3f)
                                cubicTo(w * 0.4f, h * 0.15f, w * 0.6f, h * 0.15f, w * 0.5f, h * 0.35f)
                                lineTo(w * 0.15f, h * 0.65f)
                                lineTo(w * 0.85f, h * 0.65f)
                                close()
                            }
                            drawPath(path = hangerPath, color = data.accentColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText,
                        lineHeight = 18.sp
                    )
                    Text(
                        text = data.amount,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = data.accentColor
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { data.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = data.accentColor,
                    trackColor = data.bgColor,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// DIALOG NOTIFIKASI KEUANGAN
// ---------------------------------------------------------------------------
@Composable
private fun NotificationDialog(
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(28.dp)) {
                        val w = size.width
                        val h = size.height
                        val checkPath = Path().apply {
                            moveTo(w * 0.2f, h * 0.5f)
                            lineTo(w * 0.42f, h * 0.72f)
                            lineTo(w * 0.82f, h * 0.28f)
                        }
                        drawPath(
                            path = checkPath,
                            color = Color(0xFF22C55E),
                            style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Text(
                    text = "Notifikasi Keuangan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NotificationItemRow(
                        title = "Status Anggaran Bulan Ini",
                        desc = "Pengeluaran Anda sejauh ini berada pada batas aman (12% lebih hemat)."
                    )
                    HorizontalDivider(color = Color(0xFFF3E8FF))
                    NotificationItemRow(
                        title = "Pengingat Tagihan",
                        desc = "Tidak ada tagihan jatuh tempo dalam 7 hari ke depan."
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text(
                        text = "Mengerti",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun NotificationItemRow(
    title: String,
    desc: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DarkMaroonText
        )
        Text(
            text = desc,
            fontSize = 12.sp,
            color = LightGreyText,
            lineHeight = 16.sp
        )
    }
}

// ---------------------------------------------------------------------------
// DIALOG DETAIL KATEGORI QUICK BREAKDOWN
// ---------------------------------------------------------------------------
@Composable
private fun CategoryDetailDialog(
    categoryName: String,
    isPersonalMode: Boolean,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Detail Rincian: $categoryName",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkMaroonText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = Color(0xFFF3E8FF))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isPersonalMode) {
                        DetailItemRow("Transaksi Terakhir", "17 Maret 2026")
                        DetailItemRow("Total Bulan Ini", "Rp 720.000")
                        DetailItemRow("Persentase Anggaran", "40% dari total")
                        DetailItemRow("Status", "Normal & Terkendali")
                    } else {
                        DetailItemRow("Item Penjualan Teratas", "Paket Bundling A")
                        DetailItemRow("Total Omset Kategori", "Rp 1.800.000")
                        DetailItemRow("Jumlah Unit Terjual", "120 Pcs")
                        DetailItemRow("Kontribusi Penjualan", "40% dari total toko")
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                ) {
                    Text(
                        text = "Tutup",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailItemRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 12.sp, color = LightGreyText)
        Text(text = value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
    }
}

// ---------------------------------------------------------------------------
// 10. PREVIEW
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StatistikScreenPreview() {
    StatistikScreen()
}
