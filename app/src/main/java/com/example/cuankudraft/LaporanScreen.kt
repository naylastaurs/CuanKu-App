package com.example.cuankudraft

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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

// Color constants
private val PinkPrimary = Color(0xFFEC4899)
private val PinkBg = Color(0xFFFCE7F3)

private val DarkBlueText = Color(0xFF1E3A8A)
private val DarkMaroonText = Color(0xFF881337)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val TableBorderColor = Color(0xFFFCE7F3)

data class TableRowData(
    val tanggal: String,
    val deskripsi: String,
    val kategori: String,
    val badgeBg: Color,
    val badgeTextColor: Color
)

@Composable
fun LaporanScreen(
    onBackClick: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    tableRows: List<TableRowData>? = null
) {
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showAllRows by remember { mutableStateOf(false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF4F8), // Soft light pink top
            Color(0xFFFCE8F6), // Soft transition
            Color(0xFFF3D5F5)  // Soft pastel bottom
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
                LaporanTopAppBar(
                    onBackClick = onBackClick
                )
            },
            bottomBar = {
                CuanKuBottomBar(
                    activeTab = 1,
                    onNavigateToDashboard = onNavigateToDashboard,
                    onNavigateToLaporan = onBackClick,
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
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                HeaderSection()
                PratinjauLaporanCard(
                    tableRows = tableRows,
                    showAllRows = showAllRows,
                    onToggleShowAll = { showAllRows = !showAllRows }
                )
                UnduhButton(
                    onClick = { showSuccessDialog = true }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Pop-up Dialog Sukses Unduh
        if (showSuccessDialog) {
            SuccessDownloadDialog(
                onDismiss = { showSuccessDialog = false }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 1. TOP APP BAR LAPORAN
// ---------------------------------------------------------------------------
@Composable
private fun LaporanTopAppBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back arrow + "Laporan"
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.clickable { onBackClick() }
        ) {
            Canvas(modifier = Modifier.size(24.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.5.dp.toPx()
                val color = DarkBlueText

                // Left Arrow (<-)
                drawLine(
                    color = color,
                    start = Offset(w * 0.85f, h * 0.5f),
                    end = Offset(w * 0.15f, h * 0.5f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.45f, h * 0.2f),
                    end = Offset(w * 0.15f, h * 0.5f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.45f, h * 0.8f),
                    end = Offset(w * 0.15f, h * 0.5f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }

            Text(
                text = "Laporan",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = DarkBlueText
            )
        }

        // Notification Bell Icon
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

// ---------------------------------------------------------------------------
// 2. HEADER SECTION
// ---------------------------------------------------------------------------
@Composable
private fun HeaderSection() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Laporan Keuangan",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )
        Text(
            text = "Siapkan data pengeluaranmu untuk analisis lebih lanjut.",
            fontSize = 13.sp,
            color = LightGreyText,
            lineHeight = 18.sp
        )
    }
}

// ---------------------------------------------------------------------------
// 3. KARTU PRATINJAU LAPORAN
// ---------------------------------------------------------------------------
@Composable
private fun PratinjauLaporanCard(
    tableRows: List<TableRowData>? = null,
    showAllRows: Boolean,
    onToggleShowAll: () -> Unit
) {
    val currentFileName = remember {
        val sdf = SimpleDateFormat("MMMM_yyyy", Locale("id", "ID"))
        val dateStr = sdf.format(Date()).uppercase(Locale("id", "ID"))
        "${dateStr}_FINANCE.XLSX"
    }

    val sourceRows = tableRows ?: emptyList()
    val displayRows = if (showAllRows) sourceRows else sourceRows.take(4)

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
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()
                        val greenColor = Color(0xFF22C55E)

                        drawRoundRect(
                            color = greenColor,
                            topLeft = Offset(w * 0.12f, h * 0.12f),
                            size = Size(w * 0.76f, h * 0.76f),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                            style = Stroke(width = strokeW)
                        )
                        drawLine(color = greenColor, start = Offset(w * 0.12f, h * 0.45f), end = Offset(w * 0.88f, h * 0.45f), strokeWidth = strokeW)
                        drawLine(color = greenColor, start = Offset(w * 0.45f, h * 0.12f), end = Offset(w * 0.45f, h * 0.88f), strokeWidth = strokeW)
                    }
                }

                Column {
                    Text(
                        text = "Pratinjau Laporan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = currentFileName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = LightGreyText,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, TableBorderColor, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFCE7F3))
                            .padding(vertical = 12.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TANGGAL",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMaroonText,
                            modifier = Modifier.weight(1.1f)
                        )
                        Text(
                            text = "DESKRIPSI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMaroonText,
                            modifier = Modifier.weight(1.1f)
                        )
                        Text(
                            text = "KATEGORI",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMaroonText,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = TableBorderColor, thickness = 1.dp)

                    if (displayRows.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Belum ada transaksi",
                                fontSize = 13.sp,
                                color = LightGreyText,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        displayRows.forEachIndexed { index, rowData ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .padding(vertical = 12.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rowData.tanggal,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = DarkGreyText,
                                    lineHeight = 16.sp,
                                    modifier = Modifier.weight(1.1f)
                                )
                                VerticalGridDivider()
                                Text(
                                    text = rowData.deskripsi,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkGreyText,
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .padding(horizontal = 4.dp)
                                )
                                VerticalGridDivider()
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = rowData.kategori,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = rowData.badgeTextColor,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(rowData.badgeBg)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (index < displayRows.size - 1) {
                                HorizontalDivider(color = TableBorderColor, thickness = 1.dp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onToggleShowAll() }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = if (showAllRows) "SEMBUNYIKAN BARIS" else "LIHAT SEMUA BARIS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkMaroonText,
                    letterSpacing = 0.5.sp
                )
                Canvas(modifier = Modifier.size(12.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()

                    if (showAllRows) {
                        drawLine(color = DarkMaroonText, start = Offset(w * 0.2f, h * 0.7f), end = Offset(w * 0.5f, h * 0.3f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = DarkMaroonText, start = Offset(w * 0.8f, h * 0.7f), end = Offset(w * 0.5f, h * 0.3f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    } else {
                        drawLine(color = DarkMaroonText, start = Offset(w * 0.2f, h * 0.3f), end = Offset(w * 0.5f, h * 0.7f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = DarkMaroonText, start = Offset(w * 0.8f, h * 0.3f), end = Offset(w * 0.5f, h * 0.7f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}

@Composable
private fun VerticalGridDivider() {
    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(1.dp)
            .background(TableBorderColor)
    )
}

// ---------------------------------------------------------------------------
// 4. TOMBOL UTAMA UNDUH
// ---------------------------------------------------------------------------
@Composable
private fun UnduhButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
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
                text = "Unduh File (.xlsx)",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 5. POP-UP DIALOG SUKSES UNDUH
// ---------------------------------------------------------------------------
@Composable
private fun SuccessDownloadDialog(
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
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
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
// 7. PREVIEW
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LaporanScreenPreview() {
    LaporanScreen()
}
