package com.example.cuankudraft

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import java.text.NumberFormat
import java.util.Locale

// Colors
private val PinkPrimary = Color(0xFFF25C93)
private val PinkBg = Color(0xFFFCE7F3)
private val DarkMagenta = Color(0xFF9D174D)

private val DarkBlueText = Color(0xFF1E3A8A)
private val DarkMaroonText = Color(0xFF881337)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val GreenText = Color(0xFF16A34A)
private val RedText = Color(0xFFDC2626)

data class DashboardTransactionData(
    val title: String,
    val timeInfo: String,
    val amountText: String,
    val isIncome: Boolean,
    val categoryType: DashboardCategoryType
)

enum class DashboardCategoryType {
    FOOD, TRANSPORT, SHOPPING, BANK
}

data class DashboardArticleData(
    val title: String,
    val description: String
)

@Composable
fun DashboardScreen(
    totalBalance: Long = 0L,
    userName: String = "Nayla",
    recentTransactions: List<DashboardTransactionData> = emptyList(),
    topCategories: List<TopCategoryData> = listOf(TopCategoryData("Belum ada data", "Rp 0", 0L), TopCategoryData("Belum ada data", "Rp 0", 0L), TopCategoryData("Belum ada data", "Rp 0", 0L)),
    budgetSummary: BudgetSummaryData = BudgetSummaryData(0, 0f, "Rp 0", "Belum ada data transaksi"),
    streakDays: Int = 0,
    monthlyGrowth: Double = 0.0,
    onNavigateToScanQr: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToTipsTrick: (articleId: Int?) -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToLaporanList: () -> Unit = {},
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    // Dialog States
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showStreakDialog by remember { mutableStateOf(false) }
    var showBalanceDetailDialog by remember { mutableStateOf(false) }
    var showBudgetDetailDialog by remember { mutableStateOf(false) }
    var selectedCategoryDetail by remember { mutableStateOf<String?>(null) }
    var selectedTxDetail by remember { mutableStateOf<DashboardTransactionData?>(null) }
    var selectedArticleDetail by remember { mutableStateOf<DashboardArticleData?>(null) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8), // Soft reddish white top
            Color(0xFFFFFFFF)  // Pure white bottom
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
                DashboardTopAppBar(
                    onNotificationClick = { showNotificationDialog = true }
                )
            },
            bottomBar = {
                CuanKuBottomBar(
                    activeTab = 0,
                    onNavigateToDashboard = onNavigateToBeranda,
                    onNavigateToLaporan = onNavigateToStatistik,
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
                // 1. Greeting & Streak Card
                GreetingAndStreakSection(
                    userName = userName,
                    streakDays = streakDays,
                    onStreakClick = { showStreakDialog = true }
                )

                // 2. Total Saldo Card
                TotalBalanceCard(
                    totalBalance = totalBalance,
                    monthlyGrowth = monthlyGrowth,
                    onClick = { showBalanceDetailDialog = true }
                )

                // 3. Four Main Quick Actions (Scan QR, Laporan, Tips, Pencatatan)
                QuickActionsSection(
                    onNavigateToScanQr = onNavigateToScanQr,
                    onNavigateToStatistik = onNavigateToStatistik,
                    onNavigateToTipsTrick = { onNavigateToTipsTrick(null) },
                    onNavigateToCatatTransaksi = onNavigateToCatatTransaksi
                )

                // 4. Ringkasan Anggaran & Kategori Terboros
                BudgetAndTopCategoriesSection(
                    topCategories = topCategories,
                    budgetSummary = budgetSummary,
                    onSeeAllBudgetClick = { showBudgetDetailDialog = true },
                    onCategoryClick = { selectedCategoryDetail = it }
                )

                // 5. Transaksi Terakhir
                RecentTransactionsSection(
                    transactions = recentTransactions,
                    onSeeAllTxClick = onNavigateToStatistik,
                    onTxClick = { selectedTxDetail = it }
                )

                // 6. Tips & Trik Section (3 Article Cards)
                TipsAndTrickSection(
                    onReadTipsClick = { index, _ ->
                        val articleId = when (index) {
                            0 -> 4
                            1 -> 5
                            2 -> 6
                            else -> 0
                        }
                        onNavigateToTipsTrick(articleId)
                    }
                )

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Dialogs
        if (showNotificationDialog) {
            DashboardNotificationDialog(onDismiss = { showNotificationDialog = false })
        }

        if (showStreakDialog) {
            StreakAppreciationDialog(streakDays = streakDays, onDismiss = { showStreakDialog = false })
        }

        if (showBalanceDetailDialog) {
            BalanceDetailDialog(
                totalBalance = totalBalance,
                monthlyGrowth = monthlyGrowth,
                onDismiss = { showBalanceDetailDialog = false }
            )
        }

        if (showBudgetDetailDialog) {
            BudgetDetailDialog(budgetSummary = budgetSummary, onDismiss = { showBudgetDetailDialog = false })
        }

        if (selectedCategoryDetail != null) {
            DashboardCategoryDetailDialog(
                categoryName = selectedCategoryDetail!!,
                onDismiss = { selectedCategoryDetail = null }
            )
        }

        if (selectedTxDetail != null) {
            DashboardTxDetailDialog(
                tx = selectedTxDetail!!,
                onDismiss = { selectedTxDetail = null }
            )
        }

        if (selectedArticleDetail != null) {
            ArticleReaderDialog(
                article = selectedArticleDetail!!,
                onDismiss = { selectedArticleDetail = null }
            )
        }
    }
}

// Default 3 initial transaction items
private fun defaultDashboardTransactions(): List<DashboardTransactionData> {
    return emptyList()
}

// ---------------------------------------------------------------------------
// 1. TOP APP BAR
// ---------------------------------------------------------------------------
@Composable
private fun DashboardTopAppBar(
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
                drawRoundRect(color = DarkBlueText, cornerRadius = CornerRadius(w * 0.28f), size = size)
                drawRoundRect(color = Color.White, topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = w * 0.1f))
                drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(w * 0.6f, h * 0.5f))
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
                drawPath(path = path, color = PinkPrimary, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
                drawArc(color = PinkPrimary, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.4f, h * 0.75f), size = Size(w * 0.2f, h * 0.15f), style = Stroke(width = w * 0.09f))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. GREETING & STREAK CARD
// ---------------------------------------------------------------------------
@Composable
private fun GreetingAndStreakSection(
    userName: String,
    streakDays: Int,
    onStreakClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "Halo, $userName 👋",
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                color = DarkGreyText
            )
            Text(
                text = "Catat pengeluaran kamu hari ini ya!",
                fontSize = 13.sp,
                color = LightGreyText
            )
        }

        // Streak Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onStreakClick() },
            shape = CircleShape,
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Fox face avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFF1E4)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        val foxOrange = Color(0xFFF6A65D)

                        drawCircle(color = foxOrange, radius = w * 0.45f, center = Offset(w * 0.5f, h * 0.5f))
                        drawCircle(color = Color.White, radius = w * 0.2f, center = Offset(w * 0.5f, h * 0.6f))
                        drawCircle(color = Color(0xFF4A2810), radius = w * 0.06f, center = Offset(w * 0.35f, h * 0.45f))
                        drawCircle(color = Color(0xFF4A2810), radius = w * 0.06f, center = Offset(w * 0.65f, h * 0.45f))
                        drawCircle(color = Color(0xFF4A2810), radius = w * 0.04f, center = Offset(w * 0.5f, h * 0.55f))
                    }
                }

                val titleText = if (streakDays > 0) "$streakDays Hari Berturut-turut!" else "Mulai Streak Kamu!"
                val subText = if (streakDays > 0) "Pertahankan streak kamu! 🔥" else "Catat transaksi setiap hari 🔥"

                Column {
                    Text(
                        text = titleText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = subText,
                        fontSize = 11.sp,
                        color = LightGreyText
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. TOTAL SALDO CARD (Cream-Yellow Gradient to White)
// ---------------------------------------------------------------------------
@Composable
private fun TotalBalanceCard(
    totalBalance: Long,
    monthlyGrowth: Double = 0.0,
    onClick: () -> Unit
) {
    val formattedBalance = remember(totalBalance) {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        formatter.format(totalBalance)
    }

    val growthFormatted = String.format(Locale("id", "ID"), "%.1f", monthlyGrowth)
    val badgeText = if (monthlyGrowth == 0.0) "0% bulan ini"
                    else if (monthlyGrowth > 0.0) "+$growthFormatted% bulan ini"
                    else "$growthFormatted% bulan ini"
    val badgeColor = if (monthlyGrowth < 0.0) Color.Red else GreenText
    val badgeBg = if (monthlyGrowth < 0.0) Color(0xFFFEE2E2) else Color(0xFFDCFCE7)

    val cardGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFEFCE8), // Soft cream-yellow
            Color.White
        )
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "TOTAL SALDO",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightGreyText,
                    letterSpacing = 0.5.sp
                )

                Text(
                    text = "Rp$formattedBalance",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkGreyText
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Bright green or red pill badge
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(badgeBg)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Canvas(modifier = Modifier.size(10.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 1.5.dp.toPx()
                            if (monthlyGrowth < 0.0) {
                                drawLine(color = Color.Red, start = Offset(w * 0.2f, h * 0.2f), end = Offset(w * 0.8f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = Color.Red, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.8f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = Color.Red, start = Offset(w * 0.8f, h * 0.45f), end = Offset(w * 0.8f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            } else {
                                drawLine(color = GreenText, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = GreenText, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = GreenText, start = Offset(w * 0.8f, h * 0.55f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }
                        Text(
                            text = badgeText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor
                        )
                    }

                    // Mini bar chart illustration on bottom-right
                    Canvas(modifier = Modifier.size(48.dp, 28.dp)) {
                        val w = size.width
                        val h = size.height
                        val barColor = Color(0xFF64748B).copy(alpha = 0.4f)
                        val barWidth = 6.dp.toPx()

                        drawRoundRect(color = barColor, topLeft = Offset(w * 0.1f, h * 0.5f), size = Size(barWidth, h * 0.5f), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = barColor, topLeft = Offset(w * 0.35f, h * 0.3f), size = Size(barWidth, h * 0.7f), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = barColor, topLeft = Offset(w * 0.6f, h * 0.1f), size = Size(barWidth, h * 0.9f), cornerRadius = CornerRadius(2.dp.toPx()))
                        drawRoundRect(color = barColor, topLeft = Offset(w * 0.85f, h * 0.4f), size = Size(barWidth, h * 0.6f), cornerRadius = CornerRadius(2.dp.toPx()))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. FOUR MAIN QUICK ACTIONS (Scan QR, Laporan, Tips, Pencatatan)
// ---------------------------------------------------------------------------
@Composable
private fun QuickActionsSection(
    onNavigateToScanQr: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToTipsTrick: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.Top
    ) {
        QuickActionButton(
            title = "Scan QR",
            iconType = QuickIconType.SCAN_QR,
            onClick = onNavigateToScanQr
        )
        QuickActionButton(
            title = "Laporan\nKeuangan",
            iconType = QuickIconType.LAPORAN,
            onClick = onNavigateToStatistik
        )
        QuickActionButton(
            title = "Tips & Trick",
            iconType = QuickIconType.TIPS,
            onClick = onNavigateToTipsTrick
        )
        QuickActionButton(
            title = "Pencatatan\nKeuangan",
            iconType = QuickIconType.CATAT,
            onClick = onNavigateToCatatTransaksi
        )
    }
}

private enum class QuickIconType {
    SCAN_QR, LAPORAN, TIPS, CATAT
}

@Composable
private fun QuickActionButton(
    title: String,
    iconType: QuickIconType,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(76.dp)
            .clickable { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 3.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()

                    when (iconType) {
                        QuickIconType.SCAN_QR -> {
                            // QR Frame
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(0f, 0f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(w * 0.65f, 0f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(0f, h * 0.65f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawLine(color = PinkPrimary, start = Offset(w * 0.1f, h * 0.5f), end = Offset(w * 0.9f, h * 0.5f), strokeWidth = strokeW * 1.2f, cap = StrokeCap.Round)
                        }
                        QuickIconType.LAPORAN -> {
                            // Bar Chart
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(w * 0.15f, h * 0.45f), size = Size(w * 0.18f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()))
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(w * 0.41f, h * 0.2f), size = Size(w * 0.18f, h * 0.8f), cornerRadius = CornerRadius(2.dp.toPx()))
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(w * 0.67f, h * 0.6f), size = Size(w * 0.18f, h * 0.4f), cornerRadius = CornerRadius(2.dp.toPx()))
                        }
                        QuickIconType.TIPS -> {
                            // Lightbulb
                            drawCircle(color = DarkMagenta, radius = w * 0.3f, center = Offset(w * 0.5f, h * 0.4f), style = Stroke(width = strokeW))
                            drawLine(color = DarkMagenta, start = Offset(w * 0.35f, h * 0.75f), end = Offset(w * 0.65f, h * 0.75f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }
                        QuickIconType.CATAT -> {
                            // Document / Receipt
                            drawRoundRect(color = DarkMagenta, topLeft = Offset(w * 0.2f, h * 0.15f), size = Size(w * 0.6f, h * 0.75f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                            drawLine(color = DarkMagenta, start = Offset(w * 0.35f, h * 0.35f), end = Offset(w * 0.65f, h * 0.35f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = DarkMagenta, start = Offset(w * 0.35f, h * 0.55f), end = Offset(w * 0.65f, h * 0.55f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }
                    }
                }
            }
        }

        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DarkGreyText,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}

// ---------------------------------------------------------------------------
// 5. RINGKASAN ANGGARAN & KATEGORI TERBOROS
// ---------------------------------------------------------------------------
@Composable
private fun BudgetAndTopCategoriesSection(
    topCategories: List<TopCategoryData>,
    budgetSummary: BudgetSummaryData,
    onSeeAllBudgetClick: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Budget Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ringkasan Anggaran",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )
            Text(
                text = "Lihat Semua",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText,
                modifier = Modifier.clickable { onSeeAllBudgetClick() }
            )
        }

        // Budget Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kebutuhan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = "${budgetSummary.percentage}%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                }

                LinearProgressIndicator(
                    progress = { budgetSummary.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = PinkPrimary,
                    trackColor = PinkBg,
                )
            }
        }

        // Kategori Terboros Section
        Text(
            text = "Kategori Terboros",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val cat1 = topCategories.getOrNull(0) ?: TopCategoryData("-", "Rp 0", 0L)
            val cat2 = topCategories.getOrNull(1) ?: TopCategoryData("-", "Rp 0", 0L)
            val cat3 = topCategories.getOrNull(2) ?: TopCategoryData("-", "Rp 0", 0L)

            TopCategoryCard(
                modifier = Modifier.weight(1f),
                title = cat1.title,
                amount = cat1.amount,
                bgColor = Color(0xFFFFEDD5),
                iconColor = Color(0xFFEA580C),
                onClick = { if (cat1.title != "-" && cat1.title != "Belum ada data") onCategoryClick(cat1.title) }
            )
            TopCategoryCard(
                modifier = Modifier.weight(1f),
                title = cat2.title,
                amount = cat2.amount,
                bgColor = Color(0xFFE0F2FE),
                iconColor = Color(0xFF0284C7),
                onClick = { if (cat2.title != "-" && cat2.title != "Belum ada data") onCategoryClick(cat2.title) }
            )
            TopCategoryCard(
                modifier = Modifier.weight(1f),
                title = cat3.title,
                amount = cat3.amount,
                bgColor = Color(0xFFFCE7F3),
                iconColor = Color(0xFFEC4899),
                onClick = { if (cat3.title != "-" && cat3.title != "Belum ada data") onCategoryClick(cat3.title) }
            )
        }
    }
}

@Composable
private fun TopCategoryCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    bgColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()

                    when (title) {
                        "Makanan" -> {
                            drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawArc(color = iconColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeW))
                        }
                        "Transport" -> {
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
                            drawPath(path = carPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                        }
                        else -> {
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.35f, h * 0.15f), size = Size(w * 0.3f, h * 0.4f), style = Stroke(width = strokeW))
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    color = LightGreyText
                )
                Text(
                    text = amount,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. TRANSAKSI TERAKHIR
// ---------------------------------------------------------------------------
@Composable
private fun RecentTransactionsSection(
    transactions: List<DashboardTransactionData>,
    onSeeAllTxClick: () -> Unit,
    onTxClick: (DashboardTransactionData) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Transaksi Terakhir",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )
            Text(
                text = "Semua",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = DarkMaroonText,
                modifier = Modifier.clickable { onSeeAllTxClick() }
            )
        }

        if (transactions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada transaksi",
                        fontSize = 13.sp,
                        color = LightGreyText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            transactions.take(4).forEach { tx ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTxClick(tx) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val iconBg = if (tx.isIncome) Color(0xFFF0FDF4) else Color(0xFFFFF1F2)
                        val iconColor = if (tx.isIncome) GreenText else RedText

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(iconBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.dp.toPx()

                                when (tx.categoryType) {
                                    DashboardCategoryType.TRANSPORT -> {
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
                                        drawPath(path = carPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                                    }
                                    DashboardCategoryType.BANK -> {
                                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.5f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                        drawCircle(color = iconColor, radius = h * 0.12f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = strokeW))
                                    }
                                    DashboardCategoryType.FOOD -> {
                                        drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                        drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                        drawArc(color = iconColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeW))
                                    }
                                    else -> {
                                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = tx.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText
                            )
                            Text(
                                text = tx.timeInfo,
                                fontSize = 11.sp,
                                color = LightGreyText
                            )
                        }
                    }

                    Text(
                        text = tx.amountText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (tx.isIncome) GreenText else RedText
                    )
                }
            }
        }
    }
}
}

// ---------------------------------------------------------------------------
// 7. TIPS & TRIK SECTION (3 ARTICLE CARDS)
// ---------------------------------------------------------------------------
@Composable
private fun TipsAndTrickSection(
    onReadTipsClick: (index: Int, article: DashboardArticleData) -> Unit
) {
    val articles = remember {
        listOf(
            DashboardArticleData(
                title = "Cara Hemat Belanja",
                description = "Gunakan daftar belanja untuk menekan pengeluaran hingga 20%."
            ),
            DashboardArticleData(
                title = "Atur Budget Makan Harian",
                description = "Sisihkan batas harian agar pengeluaran jajan tetap terkendali."
            ),
            DashboardArticleData(
                title = "Catat Pengeluaran Kecil",
                description = "Transaksi receh sering tidak terasa, catat rutin setiap hari."
            )
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Tips & Trik",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )

        articles.forEachIndexed { index, article ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PinkBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.dp.toPx()
                                drawRoundRect(color = DarkMagenta, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                drawArc(color = DarkMagenta, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.35f, h * 0.15f), size = Size(w * 0.3f, h * 0.4f), style = Stroke(width = strokeW))
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = article.title,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = article.description,
                                fontSize = 12.sp,
                                color = LightGreyText,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Button(
                        onClick = { onReadTipsClick(index, article) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkMagenta),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = "Baca Tips",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// DIALOGS
// ---------------------------------------------------------------------------
@Composable
private fun DashboardNotificationDialog(onDismiss: () -> Unit) {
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
                Text(text = "Notifikasi CuanKu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                HorizontalDivider(color = PinkBg)
                Text(text = "🔥 Selamat! Anda telah mencatat pengeluaran 7 hari berturut-turut.", fontSize = 13.sp, color = DarkGreyText)
                Text(text = "💡 Anggaran Kebutuhan Anda mencapai 75%. Tetap bijak berbelanja!", fontSize = 13.sp, color = DarkGreyText)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun StreakAppreciationDialog(streakDays: Int, onDismiss: () -> Unit) {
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
                val title = if (streakDays > 0) "$streakDays Hari Berturut-turut! 🔥" else "Mulai Streak Kamu! 🔥"
                val desc = if (streakDays > 0)
                    "Hebat sekali! Anda konsisten mencatat keuangan selama $streakDays hari berturut-turut. Kebiasaan baik ini adalah kunci finansial yang stabil."
                else
                    "Belum ada catatan streak aktif. Mulai catat transaksi Anda hari ini untuk membangun kebiasaan keuangan yang baik!"

                Text(text = title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkMagenta, textAlign = TextAlign.Center)
                Text(text = desc, fontSize = 13.sp, color = LightGreyText, textAlign = TextAlign.Center)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Pertahankan!", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BalanceDetailDialog(totalBalance: Long, monthlyGrowth: Double, onDismiss: () -> Unit) {
    val formatted = NumberFormat.getInstance(Locale("id", "ID")).format(totalBalance)
    val growthFormatted = String.format(Locale("id", "ID"), "%.1f", monthlyGrowth)
    val growthText = if (monthlyGrowth >= 0) "+$growthFormatted%" else "$growthFormatted%"
    val growthColor = if (monthlyGrowth >= 0) GreenText else Color.Red

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Rincian Total Saldo", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkBlueText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Saldo Saat Ini", fontSize = 13.sp, color = LightGreyText)
                    Text("Rp$formatted", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pertumbuhan Bulan Ini", fontSize = 13.sp, color = LightGreyText)
                    Text(growthText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = growthColor)
                }
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BudgetDetailDialog(budgetSummary: BudgetSummaryData, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Detail Anggaran Bulanan", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Text(text = budgetSummary.detailMessage, fontSize = 13.sp, color = DarkGreyText)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DashboardCategoryDetailDialog(categoryName: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Detail Kategori: $categoryName", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Text(text = "Total pengeluaran bulan ini di kategori $categoryName berada dalam tingkat terboros. Disarankan untuk menekan transaksi yang kurang prioritas.", fontSize = 13.sp, color = LightGreyText)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DashboardTxDetailDialog(tx: DashboardTransactionData, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Detail Transaksi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Judul", fontSize = 13.sp, color = LightGreyText)
                    Text(tx.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Waktu", fontSize = 13.sp, color = LightGreyText)
                    Text(tx.timeInfo, fontSize = 13.sp, color = DarkGreyText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Nominal", fontSize = 13.sp, color = LightGreyText)
                    Text(tx.amountText, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = if (tx.isIncome) GreenText else RedText)
                }
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ArticleReaderDialog(article: DashboardArticleData, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = article.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkMagenta, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Text(text = article.description, fontSize = 14.sp, color = DarkGreyText, lineHeight = 20.sp)
                Text(text = "Tips Tambahan: Selalu lakukan evaluasi mingguan pada setiap catatan pengeluaran agar finansial Anda tetap sehat dan terencana dengan baik.", fontSize = 13.sp, color = LightGreyText, lineHeight = 18.sp)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = DarkMagenta)) {
                    Text("Paham & Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// PREVIEW
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DashboardScreenPreview() {
    DashboardScreen()
}
