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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// Colors
private val PinkPrimary = Color(0xFFF05288)
private val PinkBg = Color(0xFFFCE7F3)
private val TopBarBg = Color(0xFFC5CEE6)

private val DarkBlueText = Color(0xFF1E3A8A)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)

@Composable
fun TambahKategoriScreen(
    isPribadiMode: Boolean = true,
    onBackClick: () -> Unit = {},
    onNavigateToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    onSaveCategory: (categoryName: String, isPribadi: Boolean) -> Unit = { _, _ -> }
) {
    var categoryNameInput by remember { mutableStateOf("") }
    var selectedColorIndex by remember { mutableIntStateOf(0) }
    var selectedIconName by remember { mutableStateOf("Belanja") }
    var showGalleryDialog by remember { mutableStateOf(false) }

    val colorOptions = remember {
        listOf(
            Color(0xFFEC4899), // Pink
            Color(0xFFEAB308), // Gold/Yellow
            Color(0xFF2DD4BF), // Mint
            Color(0xFF38BDF8), // Cyan/Blue
            Color(0xFF818CF8), // Lavender
            Color(0xFFF87171), // Coral
            Color(0xFF94A3B8)  // Slate/Grey
        )
    }

    val iconList = remember {
        listOf(
            "Belanja", "Olahraga", "Hewan", "Travel",
            "Makan", "Rumah", "Transport", "Hadiah",
            "Kesehatan", "Edukasi", "Hiburan", "Tambah icon dari galeri"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF5F8))
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TambahKategoriTopAppBar(onBackClick = onBackClick)
            },
            bottomBar = {
                CuanKuBottomBar(
                    activeTab = -1,
                    onNavigateToDashboard = onNavigateToDashboard,
                    onNavigateToLaporan = onNavigateToStatistik,
                    onNavigateToCatat = onBackClick,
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
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Card Input "Nama Kategori"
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Nama Kategori",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, PinkPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = categoryNameInput,
                                onValueChange = { categoryNameInput = it },
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    color = DarkGreyText
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (categoryNameInput.isEmpty()) {
                                            Text(
                                                text = "Masukkan nama kategori...",
                                                fontSize = 14.sp,
                                                color = PinkPrimary.copy(alpha = 0.5f)
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }

                // 2. Section "Pilih Warna"
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pilih Warna",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        colorOptions.forEachIndexed { index, color ->
                            val isSelected = index == selectedColorIndex
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .clickable { selectedColorIndex = index }
                                    .then(
                                        if (isSelected) Modifier.border(3.dp, Color.White, CircleShape) else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Canvas(modifier = Modifier.size(14.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        val checkPath = Path().apply {
                                            moveTo(w * 0.2f, h * 0.5f)
                                            lineTo(w * 0.45f, h * 0.75f)
                                            lineTo(w * 0.85f, h * 0.25f)
                                        }
                                        drawPath(
                                            path = checkPath,
                                            color = Color.White,
                                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Card "Pilih Ikon"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF7F2F6)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Pilih Ikon",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText,
                            textAlign = TextAlign.Center
                        )

                        // 4 Columns Grid of 12 Icon Items
                        val iconRows = iconList.chunked(4)
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            for (rowItems in iconRows) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    for (iconName in rowItems) {
                                        if (iconName == "Tambah icon dari galeri") {
                                            GalleryIconItem(
                                                onClick = { showGalleryDialog = true }
                                            )
                                        } else {
                                            SelectableIconItem(
                                                name = iconName,
                                                isSelected = iconName == selectedIconName,
                                                accentColor = colorOptions[selectedColorIndex],
                                                onClick = { selectedIconName = iconName }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Tombol "Simpan Kategori"
                Button(
                    onClick = {
                        val nameToSave = categoryNameInput.ifBlank { selectedIconName }
                        onSaveCategory(nameToSave, isPribadiMode)
                        onBackClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Simpan Kategori",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        // Gallery Picker Dialog
        if (showGalleryDialog) {
            GalleryPickerDialog(
                onSelectIcon = { pickedName ->
                    selectedIconName = pickedName
                    if (categoryNameInput.isBlank()) {
                        categoryNameInput = pickedName
                    }
                    showGalleryDialog = false
                },
                onDismiss = { showGalleryDialog = false }
            )
        }
    }
}

// Top App Bar
@Composable
private fun TambahKategoriTopAppBar(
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
                    text = "Tambah Kategori",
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

@Composable
private fun SelectableIconItem(
    name: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val iconColor = if (isSelected) accentColor else DarkGreyText.copy(alpha = 0.8f)
    val circleModifier = if (isSelected) Modifier.border(2.dp, accentColor, CircleShape) else Modifier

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
                    "Belanja" -> {
                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.35f, h * 0.15f), size = Size(w * 0.3f, h * 0.4f), style = Stroke(width = strokeW))
                    }
                    "Olahraga" -> {
                        drawLine(color = iconColor, start = Offset(w * 0.2f, h * 0.5f), end = Offset(w * 0.8f, h * 0.5f), strokeWidth = strokeW * 2f, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.25f, h * 0.3f), end = Offset(w * 0.25f, h * 0.7f), strokeWidth = strokeW * 2f, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.75f, h * 0.3f), end = Offset(w * 0.75f, h * 0.7f), strokeWidth = strokeW * 2f, cap = StrokeCap.Round)
                    }
                    "Hewan" -> {
                        drawCircle(color = iconColor, radius = w * 0.2f, center = Offset(w * 0.5f, h * 0.6f))
                        drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.25f, h * 0.3f))
                        drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.42f, h * 0.2f))
                        drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.58f, h * 0.2f))
                        drawCircle(color = iconColor, radius = w * 0.08f, center = Offset(w * 0.75f, h * 0.3f))
                    }
                    "Travel" -> {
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
                    "Makan" -> {
                        drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawArc(color = iconColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeW))
                    }
                    "Rumah" -> {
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
                    "Hadiah" -> {
                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.35f), end = Offset(w * 0.5f, h * 0.9f), strokeWidth = strokeW)
                        drawLine(color = iconColor, start = Offset(w * 0.15f, h * 0.48f), end = Offset(w * 0.85f, h * 0.48f), strokeWidth = strokeW)
                    }
                    "Kesehatan" -> {
                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.25f), size = Size(w * 0.7f, h * 0.6f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                        drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.4f), end = Offset(w * 0.5f, h * 0.7f), strokeWidth = strokeW * 1.5f, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.35f, h * 0.55f), end = Offset(w * 0.65f, h * 0.55f), strokeWidth = strokeW * 1.5f, cap = StrokeCap.Round)
                    }
                    "Edukasi" -> {
                        val capPath = Path().apply {
                            moveTo(w * 0.5f, h * 0.25f)
                            lineTo(w * 0.9f, h * 0.45f)
                            lineTo(w * 0.5f, h * 0.65f)
                            lineTo(w * 0.1f, h * 0.45f)
                            close()
                        }
                        drawPath(path = capPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                    "Hiburan" -> {
                        drawCircle(color = iconColor, radius = w * 0.15f, center = Offset(w * 0.35f, h * 0.7f))
                        drawLine(color = iconColor, start = Offset(w * 0.48f, h * 0.3f), end = Offset(w * 0.48f, h * 0.7f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = iconColor, start = Offset(w * 0.48f, h * 0.3f), end = Offset(w * 0.75f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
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
            color = if (isSelected) accentColor else DarkGreyText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun GalleryIconItem(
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
                .background(Color.White),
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
                    color = LightGreyText.copy(alpha = 0.6f),
                    style = Stroke(width = strokeW, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f))
                )

                val plusStroke = 2.dp.toPx()
                drawLine(color = DarkGreyText, start = Offset(w * 0.35f, h * 0.5f), end = Offset(w * 0.65f, h * 0.5f), strokeWidth = plusStroke, cap = StrokeCap.Round)
                drawLine(color = DarkGreyText, start = Offset(w * 0.5f, h * 0.35f), end = Offset(w * 0.5f, h * 0.65f), strokeWidth = plusStroke, cap = StrokeCap.Round)
            }
        }

        Text(
            text = "Tambah icon dari galeri",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = LightGreyText,
            textAlign = TextAlign.Center,
            lineHeight = 12.sp
        )
    }
}

@Composable
private fun GalleryPickerDialog(
    onSelectIcon: (String) -> Unit,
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
                Text(
                    text = "Pilih Ikon dari Galeri",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(color = PinkBg)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GalleryOptionRow(
                        title = "Kamera / Ambil Foto Baru",
                        onClick = { onSelectIcon("Foto Kamera") }
                    )
                    GalleryOptionRow(
                        title = "Pilih dari Galeri Gambar",
                        onClick = { onSelectIcon("Gambar Galeri") }
                    )
                    GalleryOptionRow(
                        title = "Koleksi Ikon Cloud CuanKu",
                        onClick = { onSelectIcon("Koleksi Cloud") }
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
                    Text(text = "Batal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun GalleryOptionRow(
    title: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PinkBg)
            .clickable { onClick() }
            .padding(14.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(text = title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TambahKategoriScreenPreview() {
    TambahKategoriScreen()
}
