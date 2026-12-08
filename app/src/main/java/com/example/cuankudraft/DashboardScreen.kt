package com.example.cuankudraft

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.NumberFormat
import java.util.Locale

// Theme Colors
private val BrandBlue = Color(0xFF1E3A8A)
private val PinkPrimary = Color(0xFFEC4899)
private val PinkBg = Color(0xFFFCE7F3)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val GreenText = Color(0xFF16A34A)
private val DarkMagenta = Color(0xFF881337)
private val MagentaDark = Color(0xFFB81D5D)
private val DarkMaroonText = Color(0xFF881337)

// Tips Icons Colors (Sama dengan TipsTrickScreen.kt)
private val PurpleBg = Color(0xFFF3E8FF)
private val PurpleIcon = Color(0xFF9333EA)
private val GreenBg = Color(0xFFDCFCE7)
private val GreenIcon = Color(0xFF16A34A)

enum class DashboardCategoryType {
    FOOD, TRANSPORT, SHOPPING, BANK
}

data class DashboardTransactionData(
    val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val timeInfo: String,
    val amountText: String,
    val isIncome: Boolean,
    val categoryType: DashboardCategoryType
)

data class DashboardArticleData(
    val title: String,
    val description: String,
    val categoryType: ArticleCategoryType
)

private enum class QuickActionIconType {
    SCAN, LAPORAN, TIPS, CATAT
}

@Composable
fun DashboardScreen(
    selectedWalletMode: String = "PRIBADI",
    totalBalance: Long = 0L,
    incomeAmount: Long = 0L,
    expenseAmount: Long = 0L,
    otherWalletTitle: String = "Saldo Usaha",
    otherWalletBalance: Long = 0L,
    userName: String = "Nayla",
    photoBase64: String? = null,
    recentTransactions: List<DashboardTransactionData> = emptyList(),
    topCategories: List<TopCategoryData> = listOf(
        TopCategoryData("Belum ada data", "Rp 0", 0L),
        TopCategoryData("Belum ada data", "Rp 0", 0L),
        TopCategoryData("Belum ada data", "Rp 0", 0L)
    ),
    budgetSummary: BudgetSummaryData = BudgetSummaryData(0, 0f, "Rp 0", "Belum ada data transaksi"),
    streakDays: Int = 0,
    monthlyGrowth: Double = 0.0,
    onWalletModeChange: (String) -> Unit = {},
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
    var showBalanceDetailDialog by remember { mutableStateOf(false) }
    var showBudgetDetailDialog by remember { mutableStateOf(false) }
    var selectedCategoryDetail by remember { mutableStateOf<String?>(null) }
    var selectedTxDetail by remember { mutableStateOf<DashboardTransactionData?>(null) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8), // Soft reddish white top
            Color(0xFFFFFFFF)  // Pure white bottom
        )
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Transparent
    ) {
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
                        .verticalScroll(rememberScrollState())
                        .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Greeting Section
                    GreetingSection(
                        userName = userName
                    )

                    // 1.5. Segmented Tab Switcher (Pribadi vs Usaha)
                    WalletModeSwitcher(
                        selectedMode = selectedWalletMode,
                        onModeChange = onWalletModeChange
                    )

                    // 2. Total Saldo Card (Dynamic Color Identity)
                    TotalBalanceCard(
                        selectedWalletMode = selectedWalletMode,
                        totalBalance = totalBalance,
                        incomeAmount = incomeAmount,
                        expenseAmount = expenseAmount,
                        monthlyGrowth = monthlyGrowth,
                        onClick = { showBalanceDetailDialog = true }
                    )

                    // 2.5. Mini Banner "Intip Saldo Mode Sebelah"
                    OtherWalletBanner(
                        otherTitle = otherWalletTitle,
                        otherBalance = otherWalletBalance,
                        onClick = {
                            val nextMode = if (selectedWalletMode == "PRIBADI") "USAHA" else "PRIBADI"
                            onWalletModeChange(nextMode)
                        }
                    )

                    // 3. Four Main Quick Actions
                    QuickActionsSection(
                        onNavigateToScanQr = onNavigateToScanQr,
                        onNavigateToStatistik = onNavigateToStatistik,
                        onNavigateToTipsTrick = { onNavigateToTipsTrick(null) },
                        onNavigateToCatatTransaksi = onNavigateToCatatTransaksi
                    )

                    // 4. Ringkasan Anggaran & Kategori Teratas (Ikon sama dengan CatatTransaksiScreen)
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

                    // 6. Tips & Trik Section (Ikon sama dengan TipsTrickScreen)
                    TipsAndTrickSection(
                        onReadTipsClick = { index, _ ->
                            val articleId = when (index) {
                                0 -> 4
                                1 -> 0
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

            if (showBalanceDetailDialog) {
                BalanceDetailDialog(
                    selectedWalletMode = selectedWalletMode,
                    totalBalance = totalBalance,
                    incomeAmount = incomeAmount,
                    expenseAmount = expenseAmount,
                    monthlyGrowth = monthlyGrowth,
                    onDismiss = { showBalanceDetailDialog = false }
                )
            }

            if (showBudgetDetailDialog) {
                BudgetDetailDialog(budgetSummary = budgetSummary, onDismiss = { showBudgetDetailDialog = false })
            }

            if (selectedCategoryDetail != null) {
                CategoryQuickDetailDialog(categoryTitle = selectedCategoryDetail!!, onDismiss = { selectedCategoryDetail = null })
            }

            if (selectedTxDetail != null) {
                TransactionReceiptDialog(transaction = selectedTxDetail!!, onDismiss = { selectedTxDetail = null })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. DASHBOARD TOP APP BAR (Logo asli CuanKu + Lonceng persis LaporanScreen.kt)
// ---------------------------------------------------------------------------
@Composable
private fun DashboardTopAppBar(
    onNotificationClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Logo CuanKu (Sama persis dengan CatatTransaksiScreen & TambahKategoriScreen)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Canvas(modifier = Modifier.size(26.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = BrandBlue,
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
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = BrandBlue
            )
        }

        // Notification Bell Icon (Sama persis dengan LaporanScreen.kt)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .clickable { onNotificationClick() },
            contentAlignment = Alignment.Center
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
// 2. GREETING SECTION
// ---------------------------------------------------------------------------
@Composable
private fun GreetingSection(
    userName: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = "Halo, $userName 👋",
            fontSize = 24.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkGreyText
        )
        Text(
            text = "Catat pengeluaran kamu hari ini ya!",
            fontSize = 13.sp,
            color = LightGreyText
        )
    }
}

// ---------------------------------------------------------------------------
// 2.5. SEGMENTED TAB SWITCHER (PRIBADI VS USAHA)
// ---------------------------------------------------------------------------
@Composable
private fun WalletModeSwitcher(
    selectedMode: String,
    onModeChange: (String) -> Unit
) {
    val isPribadi = (selectedMode == "PRIBADI")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Pribadi Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (isPribadi) PinkPrimary else Color.Transparent)
                    .clickable { onModeChange("PRIBADI") },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("👤", fontSize = 14.sp)
                    Text(
                        text = "Pribadi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isPribadi) Color.White else DarkGreyText
                    )
                }
            }

            // Usaha Tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (!isPribadi) Color(0xFF0F172A) else Color.Transparent)
                    .clickable { onModeChange("USAHA") },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("🏪", fontSize = 13.sp)
                    Text(
                        text = "Usaha",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isPribadi) Color.White else DarkGreyText
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. TOTAL SALDO CARD (Dynamic Color Identity)
// ---------------------------------------------------------------------------
@Composable
private fun TotalBalanceCard(
    selectedWalletMode: String,
    totalBalance: Long,
    incomeAmount: Long,
    expenseAmount: Long,
    monthlyGrowth: Double = 0.0,
    onClick: () -> Unit
) {
    val isPribadi = (selectedWalletMode == "PRIBADI")
    val formattedBalance = remember(totalBalance) {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        formatter.format(totalBalance)
    }
    val formattedIncome = remember(incomeAmount) {
        NumberFormat.getInstance(Locale("id", "ID")).format(incomeAmount)
    }
    val formattedExpense = remember(expenseAmount) {
        NumberFormat.getInstance(Locale("id", "ID")).format(expenseAmount)
    }

    val cardTitle = if (isPribadi) "TOTAL SALDO" else "KAS & SALDO USAHA"
    val cardGradient = if (isPribadi) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFFEFCE8),
                Color.White
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0F172A),
                Color(0xFF1E293B)
            )
        )
    }

    val textColor = if (isPribadi) DarkGreyText else Color.White
    val subtitleColor = if (isPribadi) LightGreyText else Color.LightGray

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardGradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = cardTitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = subtitleColor,
                        letterSpacing = 0.5.sp
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isPribadi) PinkPrimary.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.2f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isPribadi) "👤 Pribadi" else "🏪 Usaha",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isPribadi) PinkPrimary else Color.White
                        )
                    }
                }

                Text(
                    text = "Rp $formattedBalance",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                )

                HorizontalDivider(color = subtitleColor.copy(alpha = 0.2f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(text = if (isPribadi) "Pemasukan" else "Total Omzet", fontSize = 10.sp, color = subtitleColor)
                        Text(text = "Rp $formattedIncome", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isPribadi) Color(0xFF16A34A) else Color(0xFF4ADE80))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(text = if (isPribadi) "Pengeluaran" else "Biaya Operasional", fontSize = 10.sp, color = subtitleColor)
                        Text(text = "Rp $formattedExpense", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (isPribadi) Color(0xFFDC2626) else Color(0xFFF87171))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3.5. MINI BANNER "INTIP SALDO MODE SEBELAH"
// ---------------------------------------------------------------------------
@Composable
private fun OtherWalletBanner(
    otherTitle: String,
    otherBalance: Long,
    onClick: () -> Unit
) {
    val formatted = NumberFormat.getInstance(Locale("id", "ID")).format(otherBalance)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("💡", fontSize = 14.sp)
                Column {
                    Text(
                        text = "$otherTitle: Rp $formatted",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = "Ketuk untuk beralih dompet",
                        fontSize = 10.sp,
                        color = LightGreyText
                    )
                }
            }

            Text("➔", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PinkPrimary)
        }
    }
}

// ---------------------------------------------------------------------------
// 4. FOUR MAIN QUICK ACTIONS SECTION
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
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        QuickActionButton(iconType = QuickActionIconType.SCAN, label = "Scan QR", onClick = onNavigateToScanQr)
        QuickActionButton(iconType = QuickActionIconType.LAPORAN, label = "Laporan", onClick = onNavigateToStatistik)
        QuickActionButton(iconType = QuickActionIconType.TIPS, label = "Tips & Trick", onClick = onNavigateToTipsTrick)
        QuickActionButton(iconType = QuickActionIconType.CATAT, label = "Pencatatan", onClick = onNavigateToCatatTransaksi)
    }
}

@Composable
private fun QuickActionIcon(type: QuickActionIconType) {
    Canvas(modifier = Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = 2.dp.toPx()
        val iconColor = PinkPrimary

        when (type) {
            QuickActionIconType.SCAN -> {
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.1f, h * 0.1f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.55f, h * 0.1f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.1f, h * 0.55f), size = Size(w * 0.35f, h * 0.35f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawRect(color = iconColor, topLeft = Offset(w * 0.65f, h * 0.65f), size = Size(w * 0.2f, h * 0.2f))
            }
            QuickActionIconType.LAPORAN -> {
                drawRect(iconColor, topLeft = Offset(w * 0.15f, h * 0.5f), size = Size(w * 0.18f, h * 0.4f))
                drawRect(iconColor, topLeft = Offset(w * 0.41f, h * 0.2f), size = Size(w * 0.18f, h * 0.7f))
                drawRect(iconColor, topLeft = Offset(w * 0.67f, h * 0.35f), size = Size(w * 0.18f, h * 0.55f))
            }
            QuickActionIconType.TIPS -> {
                drawCircle(color = iconColor, radius = w * 0.32f, center = Offset(w * 0.5f, h * 0.4f), style = Stroke(width = strokeW))
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.38f, h * 0.72f), size = Size(w * 0.24f, h * 0.15f), cornerRadius = CornerRadius(2.dp.toPx()))
                drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.88f), end = Offset(w * 0.65f, h * 0.88f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
            QuickActionIconType.CATAT -> {
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.15f), size = Size(w * 0.6f, h * 0.7f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.4f), end = Offset(w * 0.65f, h * 0.4f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.6f), end = Offset(w * 0.65f, h * 0.6f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun QuickActionButton(
    iconType: QuickActionIconType,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(PinkBg),
            contentAlignment = Alignment.Center
        ) {
            QuickActionIcon(type = iconType)
        }
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = DarkGreyText
        )
    }
}

// ---------------------------------------------------------------------------
// 5. BUDGET & TOP CATEGORIES SECTION
// (Ikon 100% sama dengan CategoryGridItem di CatatTransaksiScreen.kt)
// ---------------------------------------------------------------------------
@Composable
private fun CategoryIconCanvas(categoryName: String, iconColor: Color) {
    Canvas(modifier = Modifier.size(22.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = 2.dp.toPx()

        when (categoryName.trim().lowercase()) {
            "makanan", "makanan & minuman", "makan" -> {
                drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.2f, h * 0.2f), end = Offset(w * 0.2f, h * 0.4f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.4f, h * 0.2f), end = Offset(w * 0.4f, h * 0.4f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawArc(color = iconColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeW))
            }
            "belanja", "pembelian" -> {
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.35f, h * 0.15f), size = Size(w * 0.3f, h * 0.4f), style = Stroke(width = strokeW))
            }
            "transport", "distribusi" -> {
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
            "tagihan", "rumah" -> {
                val housePath = Path().apply {
                    moveTo(w * 0.15f, h * 0.45f)
                    lineTo(w * 0.5f, h * 0.18f)
                    lineTo(w * 0.85f, h * 0.45f)
                    lineTo(w * 0.8f, h * 0.82f)
                    lineTo(w * 0.2f, h * 0.82f)
                    close()
                }
                drawPath(path = housePath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            }
            "lifestyle", "operasional" -> {
                val hangerPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.3f)
                    cubicTo(w * 0.4f, h * 0.15f, w * 0.6f, h * 0.15f, w * 0.5f, h * 0.35f)
                    lineTo(w * 0.15f, h * 0.65f)
                    lineTo(w * 0.85f, h * 0.65f)
                    close()
                }
                drawPath(path = hangerPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            }
            "kesehatan" -> {
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.6f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.4f), end = Offset(w * 0.5f, h * 0.7f), strokeWidth = strokeW * 1.5f, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.55f), end = Offset(w * 0.65f, h * 0.55f), strokeWidth = strokeW * 1.5f, cap = StrokeCap.Round)
            }
            "edukasi", "gaji", "stok barang" -> {
                val capPath = Path().apply {
                    moveTo(w * 0.5f, h * 0.25f)
                    lineTo(w * 0.9f, h * 0.45f)
                    lineTo(w * 0.5f, h * 0.65f)
                    lineTo(w * 0.1f, h * 0.45f)
                    close()
                }
                drawPath(path = capPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            }
            "olahraga" -> {
                drawLine(color = iconColor, start = Offset(w * 0.2f, h * 0.5f), end = Offset(w * 0.8f, h * 0.5f), strokeWidth = strokeW * 2f, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.25f, h * 0.3f), end = Offset(w * 0.25f, h * 0.7f), strokeWidth = strokeW * 2f, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.75f, h * 0.3f), end = Offset(w * 0.75f, h * 0.7f), strokeWidth = strokeW * 2f, cap = StrokeCap.Round)
            }
            "hewan" -> {
                drawCircle(color = iconColor, radius = w * 0.2f, center = Offset(w * 0.5f, h * 0.6f))
                drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.25f, h * 0.3f))
                drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.42f, h * 0.2f))
                drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.58f, h * 0.2f))
                drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.75f, h * 0.3f))
            }
            "travel" -> {
                val planePath = Path().apply {
                    moveTo(w * 0.5f, h * 0.15f)
                    lineTo(w * 0.65f, h * 0.45f)
                    lineTo(w * 0.9f, h * 0.55f)
                    lineTo(w * 0.65f, h * 0.65f)
                    lineTo(w * 0.55f, h * 0.85f)
                    lineTo(w * 0.45f, h * 0.85f)
                    lineTo(w * 0.5f, h * 0.7f)
                    lineTo(w * 0.35f, h * 0.65f)
                    lineTo(w * 0.1f, h * 0.55f)
                    lineTo(w * 0.35f, h * 0.45f)
                    close()
                }
                drawPath(path = planePath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
            }
            "hadiah" -> {
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.35f), end = Offset(w * 0.5f, h * 0.9f), strokeWidth = strokeW)
                drawLine(color = iconColor, start = Offset(w * 0.15f, h * 0.48f), end = Offset(w * 0.85f, h * 0.48f), strokeWidth = strokeW)
            }
            "hiburan" -> {
                drawCircle(color = iconColor, radius = w * 0.15f, center = Offset(w * 0.35f, h * 0.7f))
                drawLine(color = iconColor, start = Offset(w * 0.48f, h * 0.3f), end = Offset(w * 0.48f, h * 0.7f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = iconColor, start = Offset(w * 0.48f, h * 0.3f), end = Offset(w * 0.75f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
            else -> {
                // Ikon grid 4 kotak untuk kategori default / belum ada data
                val boxSize = w * 0.3f
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.15f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.55f, h * 0.15f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.55f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.55f, h * 0.55f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
            }
        }
    }
}

@Composable
private fun BudgetAndTopCategoriesSection(
    topCategories: List<TopCategoryData>,
    budgetSummary: BudgetSummaryData,
    onSeeAllBudgetClick: () -> Unit,
    onCategoryClick: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ringkasan Anggaran",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )
            Text(
                text = "Lihat Semua",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PinkPrimary,
                modifier = Modifier.clickable { onSeeAllBudgetClick() }
            )
        }

        // Budget Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onSeeAllBudgetClick() },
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Kebutuhan",
                        fontSize = 13.sp,
                        color = LightGreyText
                    )
                    Text(
                        text = "${budgetSummary.percentage}%",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PinkPrimary
                    )
                }

                LinearProgressIndicator(
                    progress = { budgetSummary.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = PinkPrimary,
                    trackColor = PinkBg
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = budgetSummary.spentText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = budgetSummary.detailMessage,
                        fontSize = 11.sp,
                        color = LightGreyText
                    )
                }
            }
        }

        // Top Categories Cards (Kategori Terboros)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Kategori Terboros",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                topCategories.take(3).forEachIndexed { idx, cat ->
                    val (pastelBg, iconTint) = when (idx % 3) {
                        0 -> Pair(Color(0xFFFEF9C3), Color(0xFFD97706)) // Pastel Yellow + Amber Icon
                        1 -> Pair(Color(0xFFE0F2FE), Color(0xFF0284C7)) // Pastel Blue + Blue Icon
                        else -> Pair(Color(0xFFFCE7F3), PinkPrimary)    // Pastel Pink + Pink Icon
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onCategoryClick(cat.title) },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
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
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(pastelBg),
                                contentAlignment = Alignment.Center
                            ) {
                                CategoryIconCanvas(categoryName = cat.title, iconColor = iconTint)
                            }
                            Text(
                                text = cat.title.ifBlank { "Makanan" },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = cat.amount,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PinkPrimary,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. RECENT TRANSACTIONS SECTION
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
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )
            Text(
                text = "Semua",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PinkPrimary,
                modifier = Modifier.clickable { onSeeAllTxClick() }
            )
        }

        if (transactions.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Belum ada data transaksi tercatat",
                        fontSize = 13.sp,
                        color = LightGreyText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                transactions.take(5).forEach { tx ->
                    DashboardTransactionItem(transaction = tx, onClick = { onTxClick(tx) })
                }
            }
        }
    }
}

@Composable
private fun DashboardTransactionItem(
    transaction: DashboardTransactionData,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (transaction.isIncome) Color(0xFFDCFCE7) else PinkBg),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()
                        val iconColor = if (transaction.isIncome) Color(0xFF16A34A) else PinkPrimary

                        if (transaction.isIncome) {
                            drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.1f), end = Offset(w * 0.5f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = iconColor, start = Offset(w * 0.25f, h * 0.55f), end = Offset(w * 0.5f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = iconColor, start = Offset(w * 0.75f, h * 0.55f), end = Offset(w * 0.5f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        } else {
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.35f), size = Size(w * 0.7f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.35f), end = Offset(w * 0.35f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = iconColor, start = Offset(w * 0.65f, h * 0.35f), end = Offset(w * 0.65f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = transaction.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = transaction.timeInfo,
                        fontSize = 11.sp,
                        color = LightGreyText
                    )
                }
            }

            Text(
                text = transaction.amountText,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (transaction.isIncome) GreenText else DarkMaroonText
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 7. TIPS & TRICK SECTION (Ikon 100% sama dengan ArticleCardItem di TipsTrickScreen.kt)
// ---------------------------------------------------------------------------
@Composable
private fun TipsAndTrickSection(
    onReadTipsClick: (index: Int, articleTitle: String) -> Unit
) {
    val articles = listOf(
        DashboardArticleData(
            title = "Cara Hemat Belanja",
            description = "Gunakan daftar belanja untuk menekan pengeluaran hingga 20%.",
            categoryType = ArticleCategoryType.SHOPPING
        ),
        DashboardArticleData(
            title = "Dana Darurat Ideal",
            description = "Mulai sisihkan 10% pendapatan untuk dana darurat minimal 3x pengeluaran.",
            categoryType = ArticleCategoryType.SECURITY
        )
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tips & Trik",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            articles.forEachIndexed { index, article ->
                val (iconBg, iconColor) = when (article.categoryType) {
                    ArticleCategoryType.SHOPPING -> Pair(PurpleBg, PurpleIcon)
                    ArticleCategoryType.SECURITY -> Pair(GreenBg, GreenIcon)
                    ArticleCategoryType.INVESTMENT -> Pair(PinkBg, PinkPrimary)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Pastel Circle Icon (Sama persis dengan TipsTrickScreen.kt)
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(22.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val strokeW = 2.dp.toPx()

                                    when (article.categoryType) {
                                        ArticleCategoryType.SHOPPING -> {
                                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.35f), size = Size(w * 0.7f, h * 0.45f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                            drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.15f), size = Size(w * 0.36f, h * 0.4f), style = Stroke(width = strokeW))
                                        }
                                        ArticleCategoryType.SECURITY -> {
                                            val path = Path().apply {
                                                moveTo(w * 0.5f, h * 0.1f)
                                                lineTo(w * 0.85f, h * 0.3f)
                                                lineTo(w * 0.85f, h * 0.6f)
                                                cubicTo(w * 0.85f, h * 0.85f, w * 0.5f, h * 0.95f, w * 0.5f, h * 0.95f)
                                                cubicTo(w * 0.5f, h * 0.95f, w * 0.15f, h * 0.85f, w * 0.15f, h * 0.6f)
                                                lineTo(w * 0.15f, h * 0.3f)
                                                close()
                                            }
                                            drawPath(path, iconColor, style = Stroke(width = strokeW))
                                        }
                                        ArticleCategoryType.INVESTMENT -> {
                                            drawLine(color = iconColor, start = Offset(w * 0.15f, h * 0.75f), end = Offset(w * 0.4f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                            drawLine(color = iconColor, start = Offset(w * 0.4f, h * 0.5f), end = Offset(w * 0.6f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                            drawLine(color = iconColor, start = Offset(w * 0.6f, h * 0.65f), end = Offset(w * 0.85f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                        }
                                    }
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = article.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreyText
                                )
                                Text(
                                    text = article.description,
                                    fontSize = 11.sp,
                                    color = LightGreyText,
                                    lineHeight = 15.sp
                                )
                            }
                        }

                        if (index == 0) {
                            Button(
                                onClick = { onReadTipsClick(index, article.title) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = MagentaDark)
                            ) {
                                Text("Baca Tips", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onReadTipsClick(index, article.title) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = CircleShape,
                                border = androidx.compose.foundation.BorderStroke(1.dp, PinkPrimary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PinkPrimary)
                            ) {
                                Text("Cek Progres", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PinkPrimary)
                            }
                        }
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
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Notifikasi CuanKu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Text(text = "Tidak ada notifikasi baru saat ini. Semua catatan keuangan Anda terpantau aman dan terkendali.", fontSize = 13.sp, color = LightGreyText, textAlign = TextAlign.Center)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun BalanceDetailDialog(
    selectedWalletMode: String,
    totalBalance: Long,
    incomeAmount: Long,
    expenseAmount: Long,
    monthlyGrowth: Double,
    onDismiss: () -> Unit
) {
    val isPribadi = (selectedWalletMode == "PRIBADI")
    val title = if (isPribadi) "Rincian Saldo Pribadi" else "Rincian Kas & Saldo Usaha"
    val formatted = NumberFormat.getInstance(Locale("id", "ID")).format(totalBalance)
    val formattedInc = NumberFormat.getInstance(Locale("id", "ID")).format(incomeAmount)
    val formattedExp = NumberFormat.getInstance(Locale("id", "ID")).format(expenseAmount)

    val growthFormatted = String.format(Locale("id", "ID"), "%.1f", monthlyGrowth)
    val growthText = if (monthlyGrowth == 0.0) "0% bulan ini" else if (monthlyGrowth > 0.0) "+$growthFormatted% bulan ini" else "$growthFormatted% bulan ini"
    val growthColor = if (monthlyGrowth < 0) Color.Red else GreenText

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = BrandBlue, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isPribadi) "Total Saldo Pribadi" else "Total Kas Usaha", fontSize = 13.sp, color = LightGreyText)
                    Text("Rp$formatted", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isPribadi) "Total Pemasukan" else "Total Omzet", fontSize = 13.sp, color = LightGreyText)
                    Text("Rp$formattedInc", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = GreenText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(if (isPribadi) "Total Pengeluaran" else "Biaya Operasional", fontSize = 13.sp, color = LightGreyText)
                    Text("Rp$formattedExp", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.Red)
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
private fun CategoryQuickDetailDialog(categoryTitle: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Kategori: $categoryTitle", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Text(text = "Semua transaksi untuk kategori '$categoryTitle' tercatat dan dikelompokkan secara otomatis di laporan.", fontSize = 13.sp, color = LightGreyText, textAlign = TextAlign.Center)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun TransactionReceiptDialog(transaction: DashboardTransactionData, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(text = "Rincian Transaksi", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Judul", fontSize = 13.sp, color = LightGreyText)
                    Text(transaction.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Waktu", fontSize = 13.sp, color = LightGreyText)
                    Text(transaction.timeInfo, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Nominal", fontSize = 13.sp, color = LightGreyText)
                    Text(transaction.amountText, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (transaction.isIncome) GreenText else DarkMaroonText)
                }
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}