package com.example.cuankudraft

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
import java.text.NumberFormat
import java.util.Locale

// Color definitions matching design specs
private val PinkPrimary = Color(0xFFEC4899)
private val MagentaDark = Color(0xFF9D174D)
private val PinkAccentButton = Color(0xFFF45B93)
private val PinkPastel = Color(0xFFF9A8D4)
private val PinkCardBg = Color(0xFFF9EEF8)
private val PinkPillBg = Color(0xFFFCE7F3)
private val PurpleBg = Color(0xFFF3E8FF)
private val BlueBg = Color(0xFFE0F2FE)

private val DarkBlueText = Color(0xFF1E3A8A)
private val DarkMaroonText = Color(0xFF881337)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val GreenText = Color(0xFF16A34A)

data class ProductData(
    val name: String,
    val salesCount: String,
    val progress: Float,
    val price: String,
    val revenue: String,
    val stock: String
)

data class TransactionData(
    val txId: String,
    val timeInfo: String,
    val amount: String,
    val status: String,
    val isPinkIcon: Boolean,
    val itemsSummary: String,
    val paymentMethod: String
)

@Composable
fun StatistikPenjualanScreen(
    onNavigateToPersonal: () -> Unit = {},
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    totalOmzet: Long = 0L,
    labaBersih: Long = 0L,
    salesTrendData: BarChartData? = null,
    produkTerlarisList: List<ProductData> = emptyList(),
    transaksiTerakhirList: List<TransactionData> = emptyList()
) {
    // Interactivity States
    var selectedPeriod by remember { mutableStateOf("Harian") } // "Harian", "Mingguan", "Bulanan"
    var selectedSalesBarIndex by remember { mutableIntStateOf(6) } // Default last bar

    // Dialog States
    var showNotificationDialog by remember { mutableStateOf(false) }
    var showOmzetDetailDialog by remember { mutableStateOf(false) }
    var selectedProductDetail by remember { mutableStateOf<ProductData?>(null) }
    var selectedTxDetail by remember { mutableStateOf<TransactionData?>(null) }
    var showSalesDownloadDialog by remember { mutableStateOf(false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF6F9), // Soft reddish white top
            Color(0xFFF8E5F6), // Soft transition
            Color(0xFFF3E8FF)  // Soft pastel purple-pink bottom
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
                SalesTopAppBar(
                    onNotificationClick = { showNotificationDialog = true }
                )
            },
            bottomBar = {
                SalesBottomNavigationBar(
                    onNavigateToBeranda = onNavigateToBeranda,
                    onNavigateToStatistik = onNavigateToStatistik,
                    onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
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
                // 1. Switcher 2 Tombol (Personal vs Penjualan)
                SalesSwitcherSection(
                    onNavigateToPersonal = onNavigateToPersonal
                )

                // 2. Dua Kartu Ringkasan Utama (Total Omzet & Laba Bersih)
                TwoSummaryCardsSection(
                    totalOmzet = totalOmzet,
                    labaBersih = labaBersih,
                    onClickCard = { showOmzetDetailDialog = true }
                )

                // 3. Kartu "Tren Penjualan" & Bar Chart Batang
                SalesTrendCard(
                    selectedPeriod = selectedPeriod,
                    onPeriodClick = {
                        selectedPeriod = when (selectedPeriod) {
                            "Harian" -> "Mingguan"
                            "Mingguan" -> "Bulanan"
                            else -> "Harian"
                        }
                    },
                    selectedBarIndex = selectedSalesBarIndex,
                    onBarSelected = { selectedSalesBarIndex = it },
                    salesTrendData = salesTrendData
                )

                // 4. Bagian "Produk Terlaris"
                ProdukTerlarisSection(
                    products = produkTerlarisList,
                    onProductClick = { selectedProductDetail = it }
                )

                // 5. Bagian "Transaksi Terakhir"
                TransaksiTerakhirSection(
                    transactions = transaksiTerakhirList,
                    onTxClick = { selectedTxDetail = it }
                )

                // 6. Tombol Utama "Unduh Laporan Penjualan"
                UnduhSalesButton(
                    onClick = { showSalesDownloadDialog = true }
                )

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Dialogs
        if (showNotificationDialog) {
            SalesNotificationDialog(onDismiss = { showNotificationDialog = false })
        }

        if (showOmzetDetailDialog) {
            OmzetDetailDialog(
                totalOmzet = totalOmzet,
                labaBersih = labaBersih,
                onDismiss = { showOmzetDetailDialog = false }
            )
        }

        if (selectedProductDetail != null) {
            ProductDetailDialog(
                product = selectedProductDetail!!,
                onDismiss = { selectedProductDetail = null }
            )
        }

        if (selectedTxDetail != null) {
            TransactionReceiptDialog(
                tx = selectedTxDetail!!,
                onDismiss = { selectedTxDetail = null }
            )
        }

        if (showSalesDownloadDialog) {
            SalesDownloadSuccessDialog(onDismiss = { showSalesDownloadDialog = false })
        }
    }
}

// ---------------------------------------------------------------------------
// 1. TOP APP BAR LAPORAN PENJUALAN
// ---------------------------------------------------------------------------
@Composable
private fun SalesTopAppBar(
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
                    color = MagentaDark,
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
                drawPath(path = path, color = PinkPrimary, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
                drawArc(color = PinkPrimary, startAngle = 0f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.4f, h * 0.75f), size = Size(w * 0.2f, h * 0.15f), style = Stroke(width = w * 0.09f))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. SWITCHER SECTION (Personal vs Penjualan)
// ---------------------------------------------------------------------------
@Composable
private fun SalesSwitcherSection(
    onNavigateToPersonal: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Button: Statistik Personal (Inactive)
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(PurpleBg)
                .clickable { onNavigateToPersonal() }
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
                    val color = DarkGreyText.copy(alpha = 0.7f)

                    drawCircle(color = color, radius = w * 0.28f, center = Offset(w * 0.5f, h * 0.3f), style = Stroke(width = strokeW))
                    drawArc(color = color, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.15f, h * 0.55f), size = Size(w * 0.7f, h * 0.4f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
                }
                Text(
                    text = "Statistik\nPersonal",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }

        // Right Button: Statistik Penjualan (Active Magenta)
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(MagentaDark)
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
                    val color = Color.White

                    drawRoundRect(color = color, topLeft = Offset(w * 0.15f, h * 0.35f), size = Size(w * 0.7f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                    drawLine(color = color, start = Offset(w * 0.15f, h * 0.35f), end = Offset(w * 0.5f, h * 0.15f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = color, start = Offset(w * 0.85f, h * 0.35f), end = Offset(w * 0.5f, h * 0.15f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }
                Text(
                    text = "Statistik\nPenjualan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. DUA KARTU RINGKASAN UTAMA (Omzet & Laba)
// ---------------------------------------------------------------------------
@Composable
private fun TwoSummaryCardsSection(
    totalOmzet: Long,
    labaBersih: Long,
    onClickCard: () -> Unit
) {
    val formattedOmzet = NumberFormat.getInstance(Locale("id", "ID")).format(totalOmzet)
    val formattedLaba = NumberFormat.getInstance(Locale("id", "ID")).format(labaBersih)

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left Card: TOTAL OMZET (White)
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onClickCard() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "TOTAL OMZET",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightGreyText,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Rp $formattedOmzet",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkMaroonText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 1.5.dp.toPx()
                        drawLine(color = GreenText, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = GreenText, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = GreenText, start = Offset(w * 0.8f, h * 0.55f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                    Text(
                        text = if (totalOmzet > 0) "+0.0%" else "0%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenText
                    )
                }
            }
        }

        // Right Card: LABA BERSIH (Soft Pink/Purple Bg)
        Card(
            modifier = Modifier
                .weight(1f)
                .clickable { onClickCard() },
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PinkCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "LABA BERSIH",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightGreyText,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Rp $formattedLaba",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkMaroonText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Canvas(modifier = Modifier.size(10.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 1.5.dp.toPx()
                        drawLine(color = GreenText, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = GreenText, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = GreenText, start = Offset(w * 0.8f, h * 0.55f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                    Text(
                        text = if (labaBersih > 0) "+0.0%" else "0%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GreenText
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. KARTU "TREN PENJUALAN" & BAR CHART BATANG
// ---------------------------------------------------------------------------
@Composable
private fun SalesTrendCard(
    selectedPeriod: String,
    onPeriodClick: () -> Unit,
    selectedBarIndex: Int,
    onBarSelected: (Int) -> Unit,
    salesTrendData: BarChartData? = null
) {
    val subtitleText = when (selectedPeriod) {
        "Harian" -> "Periode Terbaru"
        "Mingguan" -> "Minggu Ini"
        else -> "Bulan Ini"
    }

    val dateLabels = salesTrendData?.labels ?: listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Ming")
    val barHeights = salesTrendData?.heights ?: listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)
    val barOmzets = salesTrendData?.nominals ?: listOf("0", "0", "0", "0", "0", "0", "0")

    val currentBarOmzet = barOmzets.getOrElse(selectedBarIndex) { "0" }

    val isChartEmpty = barHeights.all { it == 0f } || barHeights.isEmpty()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Tren Penjualan",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = subtitleText,
                        fontSize = 12.sp,
                        color = LightGreyText
                    )
                }

                // Small Pink Pill "Harian / Mingguan / Bulanan"
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PinkPillBg)
                        .clickable { onPeriodClick() }
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = selectedPeriod,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkMaroonText
                    )
                }
            }

            // Selected Bar Omzet Info Badge
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Omzet: Rp $currentBarOmzet",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = PinkPrimary,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PinkPillBg)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            // Vertical Capsule Bars or Empty State
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isChartEmpty) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Canvas(modifier = Modifier.size(36.dp)) {
                            val w = size.width
                            val h = size.height
                            val iconColor = PinkPrimary.copy(alpha = 0.45f)

                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.55f), size = Size(w * 0.18f, h * 0.45f), cornerRadius = CornerRadius(2.dp.toPx()))
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.41f, h * 0.25f), size = Size(w * 0.18f, h * 0.75f), cornerRadius = CornerRadius(2.dp.toPx()))
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.67f, h * 0.4f), size = Size(w * 0.18f, h * 0.6f), cornerRadius = CornerRadius(2.dp.toPx()))
                        }

                        Text(
                            text = "Belum ada data penjualan",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Catat transaksi usaha untuk melihat tren penjualan",
                            fontSize = 11.sp,
                            color = LightGreyText,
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
                            val barColor = if (isSelected) PinkPrimary else PinkPastel.copy(alpha = 0.7f)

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
                                        .fillMaxWidth(0.55f)
                                        .fillMaxHeight(fillRatio)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(barColor)
                                )
                            }
                        }
                    }
                }
            }

            // X-Axis Date Labels (Only shown when chart has data)
            if (!isChartEmpty) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dateLabels.forEach { label ->
                        Text(
                            text = label,
                            fontSize = 10.sp,
                            color = LightGreyText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 5. BAGIAN "PRODUK TERLARIS"
// ---------------------------------------------------------------------------
@Composable
private fun ProdukTerlarisSection(
    products: List<ProductData>,
    onProductClick: (ProductData) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Produk Terlaris",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (products.isEmpty()) {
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
                    products.forEachIndexed { index, product ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onProductClick(product) },
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = product.name,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkGreyText
                                )
                                Text(
                                    text = product.salesCount,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkMaroonText
                                )
                            }

                            LinearProgressIndicator(
                                progress = { product.progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = PinkPrimary,
                                trackColor = PinkPillBg,
                            )
                        }

                        if (index < products.size - 1) {
                            HorizontalDivider(color = PinkPillBg, thickness = 1.dp)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. BAGIAN "TRANSAKSI TERAKHIR"
// ---------------------------------------------------------------------------
@Composable
private fun TransaksiTerakhirSection(
    transactions: List<TransactionData>,
    onTxClick: (TransactionData) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Transaksi Terakhir",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )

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
                        text = "Belum ada data transaksi",
                        fontSize = 13.sp,
                        color = LightGreyText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            transactions.forEach { tx ->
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
                            val iconBg = if (tx.isPinkIcon) PinkPillBg else BlueBg
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(iconBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(20.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val strokeW = 2.dp.toPx()
                                    val iconColor = if (tx.isPinkIcon) DarkMaroonText else DarkBlueText

                                    if (tx.isPinkIcon) {
                                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                        drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.35f, h * 0.15f), size = Size(w * 0.3f, h * 0.4f), style = Stroke(width = strokeW))
                                    } else {
                                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.5f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                        drawCircle(color = iconColor, radius = h * 0.12f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = strokeW))
                                    }
                                }
                            }

                            Column {
                                Text(
                                    text = tx.txId,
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

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = tx.amount,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tx.status,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color(0xFFDCFCE7))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 7. TOMBOL UTAMA "UNDUH LAPORAN PENJUALAN"
// ---------------------------------------------------------------------------
@Composable
private fun UnduhSalesButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = MagentaDark),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.5.dp.toPx()

                drawLine(color = Color.White, start = Offset(w * 0.5f, h * 0.15f), end = Offset(w * 0.5f, h * 0.62f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(w * 0.25f, h * 0.42f), end = Offset(w * 0.5f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(w * 0.75f, h * 0.42f), end = Offset(w * 0.5f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(w * 0.2f, h * 0.85f), end = Offset(w * 0.8f, h * 0.85f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }

            Text(
                text = "Unduh Laporan Penjualan",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ---------------------------------------------------------------------------
// DIALOG NOTIFIKASI PENJUALAN
// ---------------------------------------------------------------------------
@Composable
private fun SalesNotificationDialog(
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
                        drawPath(path = checkPath, color = Color(0xFF22C55E), style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round))
                    }
                }

                Text(
                    text = "Notifikasi Penjualan Toko",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SalesNotifRow("Pencapaian Target", "Pencapaian omzet dihitung langsung dari transaksi toko Anda.")
                    HorizontalDivider(color = PinkPillBg)
                    SalesNotifRow("Produk Terlaris", "Daftar produk teratas diurutkan berdasarkan jumlah penjualan aktual.")
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaDark)
                ) {
                    Text(text = "Tutup", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SalesNotifRow(title: String, desc: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
        Text(text = desc, fontSize = 12.sp, color = LightGreyText, lineHeight = 16.sp)
    }
}

// ---------------------------------------------------------------------------
// DIALOG DETAIL OMZET & LABA BERSIH
// ---------------------------------------------------------------------------
@Composable
private fun OmzetDetailDialog(
    totalOmzet: Long,
    labaBersih: Long,
    onDismiss: () -> Unit
) {
    val formattedOmzet = NumberFormat.getInstance(Locale("id", "ID")).format(totalOmzet)
    val formattedLaba = NumberFormat.getInstance(Locale("id", "ID")).format(labaBersih)
    val hpp = (totalOmzet - labaBersih).coerceAtLeast(0L)
    val formattedHpp = NumberFormat.getInstance(Locale("id", "ID")).format(hpp)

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
                    text = "Rincian Omzet & Laba Bersih",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = PinkPillBg)

                SalesSummaryDetailRow("Total Omzet Kotor", "Rp $formattedOmzet")
                SalesSummaryDetailRow("Total Biaya Modal (HPP)", "Rp $formattedHpp")
                SalesSummaryDetailRow("Laba Bersih Usaha", "Rp $formattedLaba")

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaDark)
                ) {
                    Text(text = "Tutup", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun SalesSummaryDetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontSize = 13.sp, color = LightGreyText)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
    }
}

// ---------------------------------------------------------------------------
// DIALOG DETAIL PRODUK TERLARIS
// ---------------------------------------------------------------------------
@Composable
private fun ProductDetailDialog(
    product: ProductData,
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
                    text = "Detail Produk: ${product.name}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkMaroonText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = PinkPillBg)

                SalesSummaryDetailRow("Harga Satuan", product.price)
                SalesSummaryDetailRow("Jumlah Terjual", product.salesCount)
                SalesSummaryDetailRow("Total Pendapatan", product.revenue)
                SalesSummaryDetailRow("Sisa Stok Tersedia", product.stock)

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaDark)
                ) {
                    Text(text = "Tutup", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// DIALOG RECEIPT STRUK TRANSAKSI TERAKHIR
// ---------------------------------------------------------------------------
@Composable
private fun TransactionReceiptDialog(
    tx: TransactionData,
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
                    text = "Struk Transaksi ${tx.txId}",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = PinkPillBg)

                SalesSummaryDetailRow("Waktu Transaksi", tx.timeInfo)
                SalesSummaryDetailRow("Rincian Item", tx.itemsSummary)
                SalesSummaryDetailRow("Metode Pembayaran", tx.paymentMethod)
                SalesSummaryDetailRow("Total Pembayaran", tx.amount)
                SalesSummaryDetailRow("Status Pembayaran", tx.status)

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaDark)
                ) {
                    Text(text = "Tutup Struk", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// POP-UP DIALOG SUKSES UNDUH LAPORAN PENJUALAN
// ---------------------------------------------------------------------------
@Composable
private fun SalesDownloadSuccessDialog(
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
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(32.dp)) {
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
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Text(
                    text = "Laporan Berhasil\nDiunduh!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp
                )

                Text(
                    text = "File Anda telah tersimpan di perangkat. Silakan periksa folder unduhan Anda.",
                    fontSize = 13.sp,
                    color = LightGreyText,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkAccentButton),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = "Tutup",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 8. BOTTOM NAVIGATION BAR
// ---------------------------------------------------------------------------
@Composable
private fun SalesBottomNavigationBar(
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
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
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. Beranda
                SalesBottomNavItem(
                    title = "Beranda",
                    isSelected = false,
                    iconType = SalesBottomIconType.BERANDA,
                    onClick = onNavigateToBeranda
                )

                // 2. Laporan (Active Tab #2)
                SalesBottomNavItem(
                    title = "Laporan",
                    isSelected = true,
                    iconType = SalesBottomIconType.LAPORAN,
                    onClick = onNavigateToStatistik
                )

                // Gap for Center FAB
                Spacer(modifier = Modifier.width(48.dp))

                // 3. Chatbot
                SalesBottomNavItem(
                    title = "Chatbot",
                    isSelected = false,
                    iconType = SalesBottomIconType.CHATBOT,
                    onClick = onNavigateToChatbot
                )

                // 4. Profil
                SalesBottomNavItem(
                    title = "Profil",
                    isSelected = false,
                    iconType = SalesBottomIconType.PROFIL,
                    onClick = onNavigateToProfil
                )
            }
        }

        // Protruding FAB (+) -> Navigates to CatatTransaksiScreen
        FloatingActionButton(
            onClick = onNavigateToCatatTransaksi,
            modifier = Modifier
                .offset(y = (-20).dp)
                .size(58.dp),
            shape = CircleShape,
            containerColor = PinkPrimary,
            contentColor = Color.White,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp)
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 3.dp.toPx()
                drawLine(color = Color.White, start = Offset(w * 0.15f, h * 0.5f), end = Offset(w * 0.85f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(w * 0.5f, h * 0.15f), end = Offset(w * 0.5f, h * 0.85f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }
    }
}

private enum class SalesBottomIconType {
    BERANDA, LAPORAN, CHATBOT, PROFIL
}

@Composable
private fun SalesBottomNavItem(
    title: String,
    isSelected: Boolean,
    iconType: SalesBottomIconType,
    onClick: () -> Unit
) {
    val contentColor = if (isSelected) PinkPrimary else LightGreyText
    val bgModifier = if (isSelected) {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PinkPillBg)
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    } else {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 6.dp)
    }

    Column(
        modifier = bgModifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            val strokeW = 2.dp.toPx()

            when (iconType) {
                SalesBottomIconType.BERANDA -> {
                    val boxSize = w * 0.38f
                    drawRoundRect(color = contentColor, topLeft = Offset(0f, 0f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                    drawRoundRect(color = contentColor, topLeft = Offset(w - boxSize, 0f), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                    drawRoundRect(color = contentColor, topLeft = Offset(0f, h - boxSize), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                    drawRoundRect(color = contentColor, topLeft = Offset(w - boxSize, h - boxSize), size = Size(boxSize, boxSize), cornerRadius = CornerRadius(2.dp.toPx()))
                }
                SalesBottomIconType.LAPORAN -> {
                    drawRoundRect(color = contentColor, topLeft = Offset(w * 0.15f, h * 0.45f), size = Size(w * 0.18f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()))
                    drawRoundRect(color = contentColor, topLeft = Offset(w * 0.41f, h * 0.2f), size = Size(w * 0.18f, h * 0.8f), cornerRadius = CornerRadius(2.dp.toPx()))
                    drawRoundRect(color = contentColor, topLeft = Offset(w * 0.67f, h * 0.6f), size = Size(w * 0.18f, h * 0.4f), cornerRadius = CornerRadius(2.dp.toPx()))
                }
                SalesBottomIconType.CHATBOT -> {
                    drawRoundRect(color = contentColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.55f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                    drawLine(color = contentColor, start = Offset(w * 0.5f, h * 0.1f), end = Offset(w * 0.5f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawCircle(color = contentColor, radius = strokeW * 1.2f, center = Offset(w * 0.5f, h * 0.1f))
                    drawCircle(color = contentColor, radius = strokeW, center = Offset(w * 0.35f, h * 0.45f))
                    drawCircle(color = contentColor, radius = strokeW, center = Offset(w * 0.65f, h * 0.45f))
                    drawLine(color = contentColor, start = Offset(w * 0.35f, h * 0.65f), end = Offset(w * 0.65f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }
                SalesBottomIconType.PROFIL -> {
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

// ---------------------------------------------------------------------------
// PREVIEW
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun StatistikPenjualanScreenPreview() {
    StatistikPenjualanScreen()
}
