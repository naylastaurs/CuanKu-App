package com.example.cuankudraft

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Colors
private val PinkPrimary = Color(0xFFF05288)
private val PinkBg = Color(0xFFFCE7F3)
private val SoftYellow = Color(0xFFE4E677)
private val TopBarBg = Color(0xFFC5CEE6)

private val DarkBlueText = Color(0xFF1E3A8A)
private val DarkMaroonText = Color(0xFF881337)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatTransaksiScreen(
    onBackClick: () -> Unit = {},
    onNavigateToTambahKategori: (isPribadi: Boolean) -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    pribadiCategories: List<String> = listOf("Makanan", "Belanja", "Transport", "Tagihan", "Lifestyle", "Kesehatan", "Edukasi"),
    usahaCategories: List<String> = listOf("Stok Barang", "Pembelian", "Distribusi", "Tagihan", "Operasional", "Kesehatan", "Gaji"),
    onSaveTransaction: (amount: Long, type: String, mode: String, category: String, dateMillis: Long, formattedDate: String, note: String) -> Unit = { _, _, _, _, _, _, _ -> },
    totalKeuntunganUsahaInitial: Long = 0L
) {
    // Mode State
    var isPribadiMode by remember { mutableStateOf(true) } // true: PRIBADI, false: USAHA

    // Usaha Net Profit State
    var totalKeuntunganUsaha by remember(totalKeuntunganUsahaInitial) { mutableLongStateOf(totalKeuntunganUsahaInitial) }
    var showProfitDetailDialog by remember { mutableStateOf(false) }

    // Form States
    var selectedDateMillis by remember { mutableStateOf<Long?>(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var selectedType by remember { mutableStateOf("Pengeluaran") } // "Pemasukan" or "Pengeluaran"
    var amountText by remember { mutableStateOf("") }

    // Category States for both modes
    var selectedPribadiCategory by remember { mutableStateOf("Makanan") }
    var selectedUsahaCategory by remember { mutableStateOf("Stok Barang") }

    val activeCategory = if (isPribadiMode) selectedPribadiCategory else selectedUsahaCategory
    val activeCategoryList = if (isPribadiMode) pribadiCategories else usahaCategories

    var noteText by remember { mutableStateOf("") }

    // Dialog States
    var showSuccessDialog by remember { mutableStateOf(false) }
    var showSummaryDialog by remember { mutableStateOf(false) }

    // Date Format Helper
    val formattedDate = remember(selectedDateMillis) {
        if (selectedDateMillis != null) {
            val sdf = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault())
            sdf.format(Date(selectedDateMillis!!))
        } else {
            "24 Oktober 2023"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF5F8))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CatatTopAppBar(
                    onBackClick = onBackClick
                )
            },
            bottomBar = {
                CuanKuBottomBar(
                    activeTab = -1,
                    onNavigateToDashboard = onNavigateToDashboard,
                    onNavigateToLaporan = onBackClick,
                    onNavigateToCatat = { },
                    onNavigateToChatbot = onNavigateToChatbot,
                    onNavigateToProfil = onNavigateToProfil
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Switcher Mode: "PRIBADI" vs "USAHA"
                PribadiUsahaSwitcher(
                    isPribadiMode = isPribadiMode,
                    onModeChange = { isPribadiMode = it }
                )

                // 2. Kartu "Total Keuntungan Bersih" (Khusus Mode USAHA)
                if (!isPribadiMode) {
                    UsahaTotalProfitCard(
                        totalProfit = totalKeuntunganUsaha,
                        onClick = { showProfitDetailDialog = true }
                    )
                }

                // 3. Pemilih Tanggal Card
                DatePickerCard(
                    dateText = formattedDate,
                    onClick = { showDatePicker = true }
                )

                // 4. Toggle Pemasukan / Pengeluaran
                TypeToggleSection(
                    selectedType = selectedType,
                    onTypeSelected = { selectedType = it }
                )

                // 5. Input Jumlah Transaksi
                AmountInputSection(
                    amountText = amountText,
                    onAmountChange = { amountText = it }
                )

                // 6. Grid Kategori Dinamis (PRIBADI vs USAHA)
                CategoryGridSection(
                    categories = activeCategoryList,
                    selectedCategory = activeCategory,
                    onCategorySelected = { cat ->
                        if (isPribadiMode) selectedPribadiCategory = cat else selectedUsahaCategory = cat
                    },
                    onNavigateToTambahKategori = {
                        onNavigateToTambahKategori(isPribadiMode)
                    }
                )

                // 7. Kartu Detail Transaksi (Catatan Opsional)
                DetailTransaksiCard(
                    noteText = noteText,
                    onNoteChange = { noteText = it }
                )

                // 8. Tombol "Simpan"
                SimpanButton(
                    onClick = {
                        val inputVal = amountText.toLongOrNull() ?: 0L
                        if (inputVal <= 0L) {
                            SoundHelper.playErrorSound()
                        } else {
                            SoundHelper.playSuccessSound()
                            val modeStr = if (isPribadiMode) "PRIBADI" else "USAHA"
                            onSaveTransaction(
                                inputVal,
                                selectedType,
                                modeStr,
                                activeCategory,
                                selectedDateMillis ?: System.currentTimeMillis(),
                                formattedDate,
                                noteText
                            )
                            if (!isPribadiMode) {
                                if (selectedType == "Pemasukan") {
                                    totalKeuntunganUsaha += inputVal
                                } else {
                                    totalKeuntunganUsaha = (totalKeuntunganUsaha - inputVal).coerceAtLeast(0L)
                                }
                            }
                            showSuccessDialog = true
                        }
                    }
                )

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // DatePickerDialog
        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis()
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (datePickerState.selectedDateMillis != null) {
                                selectedDateMillis = datePickerState.selectedDateMillis
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK", color = PinkPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Batal", color = LightGreyText)
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        // Pop-up Dialog Sukses Simpan
        if (showSuccessDialog) {
            SuccessSaveDialog(
                onShowSummary = {
                    showSuccessDialog = false
                    showSummaryDialog = true
                },
                onClose = {
                    showSuccessDialog = false
                    amountText = ""
                    noteText = ""
                }
            )
        }

        // Pop-up Ringkasan Detail Pencatatan
        if (showSummaryDialog) {
            TransactionSummaryDialog(
                modeName = if (isPribadiMode) "PRIBADI" else "USAHA",
                tanggal = formattedDate,
                jenis = selectedType,
                nominal = if (amountText.isBlank()) "0" else amountText,
                kategori = activeCategory,
                catatan = noteText.ifBlank { "-" },
                onDismiss = { showSummaryDialog = false }
            )
        }

        // Pop-up Rincian Keuntungan Usaha
        if (showProfitDetailDialog) {
            ProfitDetailDialog(
                totalProfit = totalKeuntunganUsaha,
                onDismiss = { showProfitDetailDialog = false }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// TOP APP BAR
// ---------------------------------------------------------------------------
@Composable
private fun CatatTopAppBar(
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = TopBarBg,
        shadowElevation = 2.dp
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.clickable { onBackClick() }
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.5.dp.toPx()
                    val color = Color.White

                    drawLine(color = color, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = color, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = color, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }

                Text(
                    text = "Catat Transaksi",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRoundRect(color = DarkBlueText, cornerRadius = CornerRadius(w * 0.28f), size = size)
                    drawRoundRect(color = Color.White, topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = w * 0.1f))
                    drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(w * 0.6f, h * 0.5f))
                }

                Text(
                    text = "CuanKu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 1. SWITCHER MODE "PRIBADI" VS "USAHA"
// ---------------------------------------------------------------------------
@Composable
private fun PribadiUsahaSwitcher(
    isPribadiMode: Boolean,
    onModeChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Color(0xFFFDF2F5))
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Tab PRIBADI
            SwitcherTabButton(
                modifier = Modifier.weight(1f),
                title = "PRIBADI",
                isSelected = isPribadiMode,
                onClick = { onModeChange(true) }
            )

            // Tab USAHA
            SwitcherTabButton(
                modifier = Modifier.weight(1f),
                title = "USAHA",
                isSelected = !isPribadiMode,
                onClick = { onModeChange(false) }
            )
        }
    }
}

@Composable
private fun SwitcherTabButton(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) PinkPrimary else Color.Transparent
    val textColor = if (isSelected) Color.White else Color(0xFF8C737E)

    Box(
        modifier = modifier
            .height(42.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            letterSpacing = 0.5.sp
        )
    }
}

// ---------------------------------------------------------------------------
// 2. KARTU "TOTAL KEUNTUNGAN BERSIH" (KHUSUS USAHA)
// ---------------------------------------------------------------------------
@Composable
private fun UsahaTotalProfitCard(
    totalProfit: Long,
    onClick: () -> Unit
) {
    val formattedProfit = remember(totalProfit) {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        formatter.format(totalProfit)
    }

    val blueGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFF9BB1DC),
            Color(0xFF89A3D4)
        )
    )

    val growthText = if (totalProfit == 0L) "0% dari bulan lalu" else "+0.0% dari bulan lalu"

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
                .background(blueGradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Total Keuntungan Bersih",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )

                Text(
                    text = "Rp $formattedProfit",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Badge "+12.5% dari bulan lalu"
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Canvas(modifier = Modifier.size(12.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()
                        drawLine(color = Color.White, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = Color.White, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = Color.White, start = Offset(w * 0.8f, h * 0.55f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }

                    Text(
                        text = growthText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. PEMILIH TANGGAL CARD
// ---------------------------------------------------------------------------
@Composable
private fun DatePickerCard(
    dateText: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SoftYellow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(22.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()

                        drawRoundRect(
                            color = PinkPrimary,
                            topLeft = Offset(w * 0.15f, h * 0.25f),
                            size = Size(w * 0.7f, h * 0.65f),
                            cornerRadius = CornerRadius(3.dp.toPx()),
                            style = Stroke(width = strokeW)
                        )
                        drawLine(color = PinkPrimary, start = Offset(w * 0.35f, h * 0.1f), end = Offset(w * 0.35f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkPrimary, start = Offset(w * 0.65f, h * 0.1f), end = Offset(w * 0.65f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkPrimary, start = Offset(w * 0.15f, h * 0.45f), end = Offset(w * 0.85f, h * 0.45f), strokeWidth = strokeW)
                    }
                }

                Column {
                    Text(
                        text = "TANGGAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF71751D),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = dateText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.5.dp.toPx()
                drawLine(color = Color.White, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = Color.White, start = Offset(w * 0.7f, h * 0.5f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 4. TOGGLE PEMASUKAN / PENGELUARAN
// ---------------------------------------------------------------------------
@Composable
private fun TypeToggleSection(
    selectedType: String,
    onTypeSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TypeToggleButton(
            modifier = Modifier.weight(1f),
            title = "Pemasukan",
            isSelected = selectedType == "Pemasukan",
            onClick = { onTypeSelected("Pemasukan") }
        )

        TypeToggleButton(
            modifier = Modifier.weight(1f),
            title = "Pengeluaran",
            isSelected = selectedType == "Pengeluaran",
            onClick = { onTypeSelected("Pengeluaran") }
        )
    }
}

@Composable
private fun TypeToggleButton(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) Color(0xFFF4A4C0) else Color.White
    val textColor = if (isSelected) Color.White else Color(0xFF8BA0C6)
    val borderModifier = if (isSelected) Modifier else Modifier.border(1.dp, Color(0xFFD6E0F0), CircleShape)

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(bgColor)
            .then(borderModifier)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

// ---------------------------------------------------------------------------
// 5. INPUT JUMLAH TRANSAKSI
// ---------------------------------------------------------------------------
@Composable
private fun AmountInputSection(
    amountText: String,
    onAmountChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "JUMLAH TRANSAKSI",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LightGreyText,
            letterSpacing = 0.5.sp
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Rp ",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = PinkPrimary
            )

            BasicTextField(
                value = amountText,
                onValueChange = { newValue ->
                    if (newValue.all { it.isDigit() }) {
                        onAmountChange(newValue)
                    }
                },
                textStyle = TextStyle(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = PinkPrimary
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                cursorBrush = SolidColor(PinkPrimary),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (amountText.isEmpty()) {
                            Text(
                                text = "0",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = PinkPrimary
                            )
                        }
                        innerTextField()
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(PinkPrimary)
        )
    }
}

// ---------------------------------------------------------------------------
// 6. GRID KATEGORI DINAMIS
// ---------------------------------------------------------------------------
@Composable
private fun CategoryGridSection(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onNavigateToTambahKategori: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "KATEGORI",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LightGreyText,
            letterSpacing = 0.5.sp
        )

        val allItems = categories + "Lainnya"
        val rows = allItems.chunked(4)

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            for (rowItems in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (cat in rowItems) {
                        if (cat == "Lainnya") {
                            LainnyaCategoryItem(
                                onClick = onNavigateToTambahKategori
                            )
                        } else {
                            CategoryGridItem(
                                name = cat,
                                isSelected = cat == selectedCategory,
                                onClick = { onCategorySelected(cat) }
                            )
                        }
                    }
                    if (rowItems.size < 4) {
                        repeat(4 - rowItems.size) {
                            Spacer(modifier = Modifier.width(64.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryGridItem(
    name: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val iconColor = if (isSelected) PinkPrimary else DarkMaroonText
    val textColor = if (isSelected) PinkPrimary else DarkGreyText
    val circleModifier = if (isSelected) Modifier.border(2.dp, PinkPrimary, CircleShape) else Modifier

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color.White)
                .then(circleModifier),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(22.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.dp.toPx()

                when (name) {
                    "Makanan" -> {
                        drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.2f, h * 0.2f), end = Offset(w * 0.2f, h * 0.4f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.4f, h * 0.2f), end = Offset(w * 0.4f, h * 0.4f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawArc(color = iconColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeW))
                    }
                    "Belanja", "Pembelian" -> {
                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.35f, h * 0.15f), size = Size(w * 0.3f, h * 0.4f), style = Stroke(width = strokeW))
                    }
                    "Transport", "Distribusi" -> {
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
                    "Tagihan" -> {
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
                    "Lifestyle", "Operasional" -> {
                        val hangerPath = Path().apply {
                            moveTo(w * 0.5f, h * 0.3f)
                            cubicTo(w * 0.4f, h * 0.15f, w * 0.6f, h * 0.15f, w * 0.5f, h * 0.35f)
                            lineTo(w * 0.15f, h * 0.65f)
                            lineTo(w * 0.85f, h * 0.65f)
                            close()
                        }
                        drawPath(path = hangerPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                    "Kesehatan" -> {
                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.6f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                        drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.4f), end = Offset(w * 0.5f, h * 0.7f), strokeWidth = strokeW * 1.5f, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.55f), end = Offset(w * 0.65f, h * 0.55f), strokeWidth = strokeW * 1.5f, cap = StrokeCap.Round)
                    }
                    "Edukasi", "Gaji", "Stok Barang" -> {
                        val capPath = Path().apply {
                            moveTo(w * 0.5f, h * 0.25f)
                            lineTo(w * 0.9f, h * 0.45f)
                            lineTo(w * 0.5f, h * 0.65f)
                            lineTo(w * 0.1f, h * 0.45f)
                            close()
                        }
                        drawPath(path = capPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                    else -> {
                        drawCircle(color = iconColor, radius = w * 0.3f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = strokeW))
                    }
                }
            }
        }

        Text(
            text = name,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun LainnyaCategoryItem(
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(Color(0xFFFDE8F1)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val strokeW = 1.5.dp.toPx()

                val path = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(strokeW, strokeW, w - strokeW, h - strokeW))
                }
                drawPath(
                    path = path,
                    color = PinkPrimary.copy(alpha = 0.6f),
                    style = Stroke(width = strokeW, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
                )

                val plusStroke = 2.dp.toPx()
                drawLine(color = DarkMaroonText, start = Offset(w * 0.35f, h * 0.5f), end = Offset(w * 0.65f, h * 0.5f), strokeWidth = plusStroke, cap = StrokeCap.Round)
                drawLine(color = DarkMaroonText, start = Offset(w * 0.5f, h * 0.35f), end = Offset(w * 0.5f, h * 0.65f), strokeWidth = plusStroke, cap = StrokeCap.Round)
            }
        }

        Text(
            text = "Lainnya",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = LightGreyText,
            textAlign = TextAlign.Center
        )
    }
}

// ---------------------------------------------------------------------------
// 7. KARTU DETAIL TRANSAKSI
// ---------------------------------------------------------------------------
@Composable
private fun DetailTransaksiCard(
    noteText: String,
    onNoteChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SoftYellow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()

                        drawRoundRect(
                            color = PinkPrimary,
                            topLeft = Offset(w * 0.2f, h * 0.15f),
                            size = Size(w * 0.6f, h * 0.7f),
                            cornerRadius = CornerRadius(2.dp.toPx()),
                            style = Stroke(width = strokeW)
                        )
                        drawLine(color = PinkPrimary, start = Offset(w * 0.35f, h * 0.35f), end = Offset(w * 0.65f, h * 0.35f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkPrimary, start = Offset(w * 0.35f, h * 0.5f), end = Offset(w * 0.65f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkPrimary, start = Offset(w * 0.35f, h * 0.65f), end = Offset(w * 0.55f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                }

                Column {
                    Text(
                        text = "Detail Transaksi",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = "Tambahkan catatan opsional",
                        fontSize = 12.sp,
                        color = DarkGreyText.copy(alpha = 0.7f)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(14.dp)
            ) {
                BasicTextField(
                    value = noteText,
                    onValueChange = onNoteChange,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        color = DarkGreyText
                    ),
                    modifier = Modifier.fillMaxSize(),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.TopStart) {
                            if (noteText.isEmpty()) {
                                Text(
                                    text = "Tulis catatan di sini...",
                                    fontSize = 14.sp,
                                    color = LightGreyText
                                )
                            }
                            innerTextField()
                        }
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 8. TOMBOL SIMPAN
// ---------------------------------------------------------------------------
@Composable
private fun SimpanButton(
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        Text(
            text = "Simpan",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

// ---------------------------------------------------------------------------
// POP-UP DIALOG SUKSES SIMPAN & RINCIAN KEUNTUNGAN
// ---------------------------------------------------------------------------
@Composable
private fun SuccessSaveDialog(
    onShowSummary: () -> Unit,
    onClose: () -> Unit
) {
    Dialog(onDismissRequest = onClose) {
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
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDCFCE7)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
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
                    text = "Catatan transaksi berhasil disimpan!",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onShowSummary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEFEA7E))
                    ) {
                        Text(
                            text = "Detail pencatatan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText
                        )
                    }

                    Button(
                        onClick = onClose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD9D9D9))
                    ) {
                        Text(
                            text = "Tutup",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionSummaryDialog(
    modeName: String,
    tanggal: String,
    jenis: String,
    nominal: String,
    kategori: String,
    catatan: String,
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
                    text = "Ringkasan Transaksi",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(color = Color(0xFFF3E8FF))

                SummaryRow(label = "Mode Pencatatan", value = modeName)
                SummaryRow(label = "Tanggal", value = tanggal)
                SummaryRow(label = "Jenis Transaksi", value = jenis)
                SummaryRow(label = "Nominal", value = "Rp $nominal")
                SummaryRow(label = "Kategori", value = kategori)
                SummaryRow(label = "Catatan", value = catatan)

                Spacer(modifier = Modifier.height(4.dp))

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
private fun ProfitDetailDialog(
    totalProfit: Long,
    onDismiss: () -> Unit
) {
    val formattedProfit = remember(totalProfit) {
        val formatter = NumberFormat.getInstance(Locale("id", "ID"))
        formatter.format(totalProfit)
    }
    val growthText = if (totalProfit == 0L) "0% dari bulan lalu" else "+0.0% dari bulan lalu"
    val statusText = if (totalProfit > 0L) "Sangat Sehat & Menguntungkan" else "Belum Ada Transaksi Usaha"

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
                    text = "Detail Keuntungan Bersih Usaha",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkBlueText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = PinkBg)

                SummaryRow(label = "Total Keuntungan Bersih", value = "Rp $formattedProfit")
                SummaryRow(label = "Pertumbuhan", value = growthText)
                SummaryRow(label = "Status Usaha", value = statusText)

                Spacer(modifier = Modifier.height(4.dp))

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
private fun SummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = LightGreyText
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = DarkGreyText
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CatatTransaksiScreenPreview() {
    CatatTransaksiScreen()
}
