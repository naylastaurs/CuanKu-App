package com.example.cuankudraft

import java.text.NumberFormat
import java.util.Locale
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
import androidx.compose.foundation.layout.imePadding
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
    onNavigateToProfil: () -> Unit = {},
    totalPengeluaranPersonal: Long? = null,
    totalPenjualanUsaha: Long? = null,
    barChartData: BarChartData? = null,
    breakdownData: ExpenseBreakdownData? = null,
    aiTip: String? = null,
    labaBersihUsaha: Long = 0L,
    salesTrendDataUsaha: BarChartData? = null,
    produkTerlarisList: List<ProductData> = emptyList(),
    transaksiTerakhirList: List<TransactionData> = emptyList(),
    totalPemasukan: Long = 0L,
    financeNotification: FinanceNotificationData? = null,
    getBarChartData: ((isPersonal: Boolean, isBulanan: Boolean) -> BarChartData)? = null
) {
    // Mode States
    var isPersonalMode by remember { mutableStateOf(true) } // true: Personal, false: Penjualan
    var isBulanan by remember { mutableStateOf(true) } // true: Bulanan, false: Tahunan

    val activeBarChartData = getBarChartData?.invoke(isPersonalMode, isBulanan) ?: barChartData

    if (!isPersonalMode) {
        StatistikPenjualanScreen(
            onNavigateToPersonal = { isPersonalMode = true },
            onNavigateToBeranda = onNavigateToDashboard,
            onNavigateToStatistik = onNavigateToLaporan,
            onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
            onNavigateToChatbot = onNavigateToChatbot,
            onNavigateToProfil = onNavigateToProfil,
            totalOmzet = totalPenjualanUsaha ?: 0L,
            labaBersih = labaBersihUsaha,
            salesTrendData = salesTrendDataUsaha,
            produkTerlarisList = produkTerlarisList,
            transaksiTerakhirList = transaksiTerakhirList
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
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Kartu Total Utama (Personal vs Penjualan)
                    TotalExpenseCard(
                        isPersonalMode = isPersonalMode,
                        totalPengeluaranPersonal = totalPengeluaranPersonal,
                        totalPenjualanUsaha = totalPenjualanUsaha,
                        totalPemasukan = totalPemasukan,
                        labaBersihUsaha = labaBersihUsaha
                    )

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
                        onBarSelected = { selectedBarIndex = it },
                        barChartData = activeBarChartData
                    )

                    // 5. Expense Breakdown Section (Donut Chart + Legend Grid)
                    ExpenseBreakdownSection(
                        isPersonalMode = isPersonalMode,
                        onNavigateToLaporan = onNavigateToLaporan,
                        breakdownData = breakdownData
                    )

                    // 6. Kartu Financial AI Assistant (Interactive Tip Cycle)
                    FinancialAIAssistantCard(
                        isPersonalMode = isPersonalMode,
                        aiTip = aiTip
                    )

                    // 7. Bagian Kategori Pengeluaran / Penjualan
                    KategoriSection(
                        isPersonalMode = isPersonalMode,
                        onNavigateToLaporan = onNavigateToLaporan,
                        onCategoryClick = { selectedCategoryDetail = it },
                        categoryDataList = breakdownData?.categoryDataList
                    )

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // Notification Dialog
            if (showNotificationDialog) {
                NotificationDialog(
                    financeNotification = financeNotification,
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
    isPersonalMode: Boolean,
    totalPengeluaranPersonal: Long? = null,
    totalPenjualanUsaha: Long? = null,
    totalPemasukan: Long = 0L,
    labaBersihUsaha: Long = 0L
) {
    val titleText = if (isPersonalMode) "TOTAL PENGELUARAN" else "TOTAL PENJUALAN"
    val valAmount = if (isPersonalMode) (totalPengeluaranPersonal ?: 0L) else (totalPenjualanUsaha ?: 0L)
    val amountText = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(valAmount)

    val badgeText = if (isPersonalMode) {
        if (valAmount == 0L) "Aman (0%)"
        else if (totalPemasukan > 0L) {
            val pct = ((valAmount.toDouble() / totalPemasukan.toDouble()) * 100).toInt().coerceIn(0, 100)
            if (pct < 80) "Aman ($pct%)" else "Waspada ($pct%)"
        } else "Waspada (100%)"
    } else {
        if (valAmount == 0L) "Naik (0%)"
        else {
            val pct = if (valAmount > 0L) ((labaBersihUsaha.toDouble() / valAmount.toDouble()) * 100).toInt().coerceIn(0, 100) else 0
            "Naik ($pct%)"
        }
    }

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
    onBarSelected: (Int) -> Unit,
    barChartData: BarChartData? = null
) {
    val cal = java.util.Calendar.getInstance()
    val monthFormat = java.text.SimpleDateFormat("MMM", java.util.Locale("id", "ID"))
    val currentMonthShort = monthFormat.format(cal.time)
    val currentYear = cal.get(java.util.Calendar.YEAR)

    cal.add(java.util.Calendar.MONTH, -1)
    val prevMonthShort = monthFormat.format(cal.time)
    val prevYear = currentYear - 1

    val titleType = if (isPersonalMode) "Pengeluaran" else "Penjualan"
    val defaultTitle = if (isBulanan) "$titleType $currentMonthShort" else "$titleType $currentYear"
    val defaultComparison = if (isBulanan) "0% dari $prevMonthShort" else "0% dari $prevYear"

    val headerTitle = barChartData?.titleLabel ?: defaultTitle
    val formattedAmt = barChartData?.totalAmountFormatted ?: "Rp 0"
    val compText = barChartData?.comparisonText ?: defaultComparison

    val barHeights = barChartData?.heights ?: listOf(0f, 0f, 0f, 0f, 0f, 0f)
    val isChartEmpty = barHeights.all { it == 0f } || barHeights.isEmpty()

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
                        text = headerTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF713F12),
                        lineHeight = 20.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formattedAmt,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF713F12)
                    )
                    Text(
                        text = compText,
                        fontSize = 11.sp,
                        color = Color(0xFF713F12).copy(alpha = 0.8f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isChartEmpty) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Canvas(modifier = Modifier.size(32.dp)) {
                            val w = size.width
                            val h = size.height
                            val iconColor = Color(0xFF713F12).copy(alpha = 0.45f)

                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.55f), size = Size(w * 0.18f, h * 0.45f), cornerRadius = CornerRadius(2.dp.toPx()))
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.41f, h * 0.25f), size = Size(w * 0.18f, h * 0.75f), cornerRadius = CornerRadius(2.dp.toPx()))
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.67f, h * 0.4f), size = Size(w * 0.18f, h * 0.6f), cornerRadius = CornerRadius(2.dp.toPx()))
                        }

                        Text(
                            text = "Belum ada data pengeluaran pada periode ini",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF713F12).copy(alpha = 0.85f),
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Catat transaksi untuk melihat grafik tren",
                            fontSize = 10.sp,
                            color = Color(0xFF713F12).copy(alpha = 0.65f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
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
    onNavigateToLaporan: () -> Unit,
    breakdownData: ExpenseBreakdownData? = null
) {
    val totalAmount = breakdownData?.totalAmountText ?: "Rp 0"
    val legendItems = breakdownData?.legendItems ?: emptyList()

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

                        if (legendItems.isEmpty()) {
                            drawArc(
                                color = Color(0xFFE5E7EB),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = chartTopLeft,
                                size = chartSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        } else {
                            val gap = 6f
                            var startAngle = 270f
                            val totalSumAngle = 360f

                            legendItems.forEach { item ->
                                val sweepAngle = (totalSumAngle / legendItems.size.toFloat()) - gap
                                drawArc(
                                    color = item.color,
                                    startAngle = startAngle + (gap / 2f),
                                    sweepAngle = sweepAngle.coerceAtLeast(5f),
                                    useCenter = false,
                                    topLeft = chartTopLeft,
                                    size = chartSize,
                                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                )
                                startAngle += (totalSumAngle / legendItems.size.toFloat())
                            }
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

                if (legendItems.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada data transaksi",
                            fontSize = 13.sp,
                            color = LightGreyText,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        legendItems.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                rowItems.forEach { legend ->
                                    LegendItem(
                                        modifier = Modifier.weight(1f),
                                        color = legend.color,
                                        title = legend.title,
                                        subtitle = legend.subtitle
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

data class LegendData(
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
    isPersonalMode: Boolean,
    aiTip: String? = null
) {
    val tipText = aiTip ?: "Belum ada data transaksi."

    Card(
        modifier = Modifier.fillMaxWidth(),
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

enum class CategoryIconType {
    FOOD, TRANSPORT, EDUCATION, LIFESTYLE
}

// ---------------------------------------------------------------------------
// 8. BAGIAN KATEGORI PENGELUARAN / PENJUALAN
// ---------------------------------------------------------------------------
@Composable
private fun KategoriSection(
    isPersonalMode: Boolean,
    onNavigateToLaporan: () -> Unit,
    onCategoryClick: (String) -> Unit,
    categoryDataList: List<CategoryData>? = null
) {
    val sectionTitle = if (isPersonalMode) "Kategori Pengeluaran" else "Kategori Penjualan"
    val categories = categoryDataList ?: emptyList()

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

data class CategoryData(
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
    financeNotification: FinanceNotificationData? = null,
    onDismiss: () -> Unit
) {
    val statusText = financeNotification?.budgetStatusMessage ?: "Belum ada transaksi yang tercatat pada bulan ini."
    val reminderText = financeNotification?.billReminderMessage ?: "Tidak ada tagihan jatuh tempo dalam 7 hari ke depan."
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
                        desc = statusText
                    )
                    HorizontalDivider(color = Color(0xFFF3E8FF))
                    NotificationItemRow(
                        title = "Pengingat Tagihan",
                        desc = reminderText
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
