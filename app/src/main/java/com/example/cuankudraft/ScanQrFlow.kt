package com.example.cuankudraft

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview as CameraXPreview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import java.io.File
import java.util.concurrent.Executors

// Colors
private val BrandBlue = Color(0xFF1E3A8A)
private val PinkPrimary = Color(0xFFF25C93)
private val PinkDark = Color(0xFFB81D5D)
private val MagentaDark = Color(0xFF9D174D)

private val PinkBg = Color(0xFFFCE7F3)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val DarkMaroonText = Color(0xFF881337)

// ---------------------------------------------------------------------------
// SCAN QR FLOW CONTAINER (STEP 1: CAMERA -> STEP 3: CONFIRM -> STEP 4: SUCCESS)
// ---------------------------------------------------------------------------
@Composable
fun ScanQrFlow(
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    onSaveTransaction: (amount: Long, title: String, categoryName: String) -> Unit = { _, _, _ -> }
) {
    var currentStep by remember { mutableIntStateOf(1) } // 1: Camera, 3: Confirm, 4: Success
    var scannedImageUri by remember { mutableStateOf<Uri?>(null) }
    var selectedCategoryName by remember { mutableStateOf("Makanan") }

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
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScanQrStepAnimation"
            ) { step ->
                when (step) {
                    1 -> ScanQrScreen(
                        onBackToDashboard = onBackToDashboard,
                        onNavigateToStatistik = onNavigateToStatistik,
                        onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                        onNavigateToChatbot = onNavigateToChatbot,
                        onNavigateToProfil = onNavigateToProfil,
                        onImageCaptured = { uri ->
                            scannedImageUri = uri
                            currentStep = 3
                        }
                    )
                    3 -> KonfirmasiKategoriScreen(
                        scannedImageUri = scannedImageUri,
                        onBackToDashboard = onBackToDashboard,
                        onNavigateToStatistik = onNavigateToStatistik,
                        onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                        onNavigateToChatbot = onNavigateToChatbot,
                        onNavigateToProfil = onNavigateToProfil,
                        onSave = { categoryName ->
                            selectedCategoryName = categoryName
                            onSaveTransaction(43500L, "Bread Talk", categoryName)
                            currentStep = 4
                        }
                    )
                    4 -> TransaksiBerhasilScreen(
                        categoryName = selectedCategoryName,
                        onBackToDashboard = onBackToDashboard,
                        onNavigateToStatistik = onNavigateToStatistik,
                        onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                        onNavigateToChatbot = onNavigateToChatbot,
                        onNavigateToProfil = onNavigateToProfil
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// LAYAR 1: PINDAI QR (LIVE CAMERAX & NATIVE GALLERY PICKER)
// ---------------------------------------------------------------------------
@Composable
fun ScanQrScreen(
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    onImageCaptured: (Uri?) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
        if (!isGranted) {
            Toast.makeText(context, "Izin kamera diperlukan untuk fitur Scan QR", Toast.LENGTH_SHORT).show()
        }
    }

    // Native Photo Picker Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onImageCaptured(uri)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var camera by remember { mutableStateOf<Camera?>(null) }
    var isFlashOn by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }

    val imageCapture = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }

    // Bind CameraX Lifecycle
    LaunchedEffect(hasCameraPermission) {
        if (hasCameraPermission) {
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = CameraXPreview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    cameraProvider.unbindAll()
                    camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview,
                        imageCapture
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    // Flashlight Toggle
    LaunchedEffect(isFlashOn) {
        camera?.cameraControl?.enableTorch(isFlashOn)
    }

    fun capturePhoto() {
        val photoFile = File(context.cacheDir, "scan_qr_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = Uri.fromFile(photoFile)
                    onImageCaptured(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    val fallbackUri = Uri.fromFile(photoFile)
                    onImageCaptured(fallbackUri)
                }
            }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScanFlowTopAppBar(
                onBackClick = onBackToDashboard,
                onNotifClick = { showNotifDialog = true }
            )
        },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 0,
                onNavigateToDashboard = onBackToDashboard,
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Camera Viewfinder Box
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .height(280.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF1F2937))
                    .clickable { capturePhoto() },
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Akses Kamera Diperlukan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                        ) {
                            Text("Izinkan Kamera", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Magenta Corner Brackets Overlay
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val bracketLen = 38.dp.toPx()
                    val strokeW = 4.dp.toPx()
                    val cornerColor = PinkDark

                    drawLine(cornerColor, Offset(18.dp.toPx(), 18.dp.toPx()), Offset(18.dp.toPx() + bracketLen, 18.dp.toPx()), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(18.dp.toPx(), 18.dp.toPx()), Offset(18.dp.toPx(), 18.dp.toPx() + bracketLen), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(w - 18.dp.toPx(), 18.dp.toPx()), Offset(w - 18.dp.toPx() - bracketLen, 18.dp.toPx()), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(w - 18.dp.toPx(), 18.dp.toPx()), Offset(w - 18.dp.toPx(), 18.dp.toPx() + bracketLen), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(18.dp.toPx(), h - 18.dp.toPx()), Offset(18.dp.toPx() + bracketLen, h - 18.dp.toPx()), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(18.dp.toPx(), h - 18.dp.toPx()), Offset(18.dp.toPx(), h - 18.dp.toPx() - bracketLen), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(w - 18.dp.toPx(), h - 18.dp.toPx()), Offset(w - 18.dp.toPx() - bracketLen, h - 18.dp.toPx()), strokeW, StrokeCap.Round)
                    drawLine(cornerColor, Offset(w - 18.dp.toPx(), h - 18.dp.toPx()), Offset(w - 18.dp.toPx(), h - 18.dp.toPx() - bracketLen), strokeW, StrokeCap.Round)
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Pindai QR / Struk", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                Text("Arahkan kode QR atau struk ke dalam kotak", fontSize = 13.sp, color = LightGreyText)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flashlight Button
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { isFlashOn = !isFlashOn },
                        shape = CircleShape,
                        color = if (isFlashOn) Color(0xFFFEF08A) else Color.White,
                        shadowElevation = 3.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val w = size.width
                                val h = size.height
                                val flashColor = if (isFlashOn) Color(0xFF854D0E) else DarkMaroonText
                                val flashPath = Path().apply {
                                    moveTo(w * 0.55f, h * 0.1f)
                                    lineTo(w * 0.25f, h * 0.55f)
                                    lineTo(w * 0.5f, h * 0.55f)
                                    lineTo(w * 0.45f, h * 0.9f)
                                    lineTo(w * 0.75f, h * 0.45f)
                                    lineTo(w * 0.5f, h * 0.45f)
                                    close()
                                }
                                drawPath(flashPath, flashColor)
                            }
                        }
                    }
                    Text("Senter", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }

                // Native Gallery Button
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(56.dp)
                            .clickable {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 3.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.dp.toPx()
                                drawRoundRect(color = DarkMaroonText, topLeft = Offset(w * 0.15f, h * 0.2f), size = Size(w * 0.7f, h * 0.6f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                drawCircle(color = DarkMaroonText, radius = w * 0.08f, center = Offset(w * 0.35f, h * 0.4f))
                                val mountain = Path().apply {
                                    moveTo(w * 0.2f, h * 0.75f)
                                    lineTo(w * 0.45f, h * 0.5f)
                                    lineTo(w * 0.6f, h * 0.65f)
                                    lineTo(w * 0.75f, h * 0.55f)
                                    lineTo(w * 0.8f, h * 0.75f)
                                }
                                drawPath(mountain, DarkMaroonText, style = Stroke(width = strokeW))
                            }
                        }
                    }
                    Text("Galeri", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showNotifDialog) {
        ScanNotifDialog(onDismiss = { showNotifDialog = false })
    }
}

// ---------------------------------------------------------------------------
// LAYAR 3: KONFIRMASI KATEGORI
// ---------------------------------------------------------------------------
@Composable
fun KonfirmasiKategoriScreen(
    scannedImageUri: Uri? = null,
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    onSave: (categoryName: String) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("Makanan") }
    var showScanDetailsDialog by remember { mutableStateOf(false) }

    val categories = listOf("Makanan", "Belanja", "Transport", "Tagihan", "Hiburan", "Lainnya")
    val realBitmap = rememberBitmapFromUri(scannedImageUri)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScanFlowTopAppBar(onBackClick = onBackToDashboard)
        },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 0,
                onNavigateToDashboard = onBackToDashboard,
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("TOTAL TERDETEKSI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightGreyText, letterSpacing = 0.5.sp)
                    Text("Rp 43.500", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MagentaDark)
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFFFFF1F2))
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.size(12.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 1.5.dp.toPx()
                            drawRoundRect(color = DarkMaroonText, topLeft = Offset(0f, 0f), size = Size(w, h), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        }
                        Text("Nota dari Bread Talk", fontSize = 11.sp, color = DarkMaroonText)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih Kategori", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                Text(
                    text = "Kami mendeteksi transaksi ini sebagai Food & Drink. Apakah ini benar?",
                    fontSize = 12.sp,
                    color = LightGreyText,
                    lineHeight = 16.sp
                )

                val categoryRows = categories.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categoryRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            rowItems.forEach { catName ->
                                val isSelected = catName == selectedCategory

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 4.dp)
                                        .clickable { selectedCategory = catName }
                                        .then(
                                            if (isSelected) Modifier.border(2.dp, PinkPrimary, RoundedCornerShape(20.dp)) else Modifier
                                        ),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(if (isSelected) PinkPrimary else PinkBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.size(20.dp)) {
                                                val w = size.width
                                                val h = size.height
                                                val strokeW = 2.dp.toPx()
                                                val iconColor = if (isSelected) Color.White else DarkMaroonText

                                                when (catName) {
                                                    "Makanan" -> {
                                                        drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                                        drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                                    }
                                                    "Belanja" -> {
                                                        drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.35f), size = Size(w * 0.6f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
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
                                                        drawCircle(color = iconColor, radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = strokeW))
                                                    }
                                                }
                                            }
                                        }

                                        Text(
                                            text = catName,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) PinkPrimary else DarkGreyText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clickable { showScanDetailsDialog = true },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF374151))
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomStart) {
                    if (realBitmap != null) {
                        Image(
                            bitmap = realBitmap,
                            contentDescription = "Real Scanned Receipt",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("BreadTalk Receipt Scan", fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                            Text("Total 4 items • Rp 43.500", fontSize = 11.sp, color = Color.LightGray)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("👁 Lihat Hasil Scan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Button(
                    onClick = onBackToDashboard,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkBg)
                ) {
                    Text("Batal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                }

                Button(
                    onClick = { onSave(selectedCategory) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaDark),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Canvas(modifier = Modifier.size(16.dp)) {
                            val w = size.width
                            val h = size.height
                            val checkPath = Path().apply {
                                moveTo(w * 0.2f, h * 0.5f)
                                lineTo(w * 0.45f, h * 0.75f)
                                lineTo(w * 0.85f, h * 0.25f)
                            }
                            drawPath(checkPath, Color.White, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round))
                        }
                        Text("Simpan Transaksi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showScanDetailsDialog) {
        ReceiptScanItemsDialog(
            realBitmap = realBitmap,
            onDismiss = { showScanDetailsDialog = false }
        )
    }
}

// ---------------------------------------------------------------------------
// LAYAR 4: TRANSAKSI BERHASIL DICATAT
// ---------------------------------------------------------------------------
@Composable
fun TransaksiBerhasilScreen(
    categoryName: String = "Makanan",
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    var showDetailDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScanFlowTopAppBar(onBackClick = onBackToDashboard)
        },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 0,
                onNavigateToDashboard = onBackToDashboard,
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
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.mascot_welcome_3),
                contentDescription = "Mascot Success",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(160.dp)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Transaksi Berhasil Dicatat!",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MagentaDark,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Yeay! Catatan keuanganmu makin rapi.",
                    fontSize = 13.sp,
                    color = LightGreyText,
                    textAlign = TextAlign.Center
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("TOTAL BELANJA", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightGreyText, letterSpacing = 0.5.sp)
                    Text("Rp 43.500", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkGreyText)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF8FA))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("KATEGORI", fontSize = 10.sp, color = LightGreyText)
                                Text(categoryName, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF8FA))
                                .padding(12.dp)
                        ) {
                            Column {
                                Text("METODE", fontSize = 10.sp, color = LightGreyText)
                                Text("Debit BCA", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                            }
                        }
                    }

                    HorizontalDivider(color = PinkBg)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("22 APRIL 2026, 14:20", fontSize = 10.sp, color = LightGreyText)
                        Text(
                            text = "Lihat Detail",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PinkPrimary,
                            modifier = Modifier.clickable { showDetailDialog = true }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBackToDashboard,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = "Kembali ke Dashboard",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showDetailDialog) {
        ReceiptScanItemsDialog(onDismiss = { showDetailDialog = false })
    }
}

// ---------------------------------------------------------------------------
// HELPER FOR CONVERTING URI TO IMAGEBITMAP SAFELY
// ---------------------------------------------------------------------------
@Composable
private fun rememberBitmapFromUri(uri: Uri?): ImageBitmap? {
    val context = LocalContext.current
    return remember(uri) {
        if (uri == null) return@remember null
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)
                }
            }
            bitmap?.asImageBitmap()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

// ---------------------------------------------------------------------------
// HELPER TOP APP BAR & BOTTOM NAVIGATION FOR SCAN FLOW
// ---------------------------------------------------------------------------
@Composable
private fun ScanFlowTopAppBar(
    onBackClick: () -> Unit,
    onNotifClick: () -> Unit = {}
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.clickable { onBackClick() }
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.5.dp.toPx()
                    drawLine(color = BrandBlue, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = BrandBlue, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = BrandBlue, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }

                Text(
                    text = "Dashboard",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlue
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onNotifClick() }
                    .padding(4.dp)
            ) {
                Canvas(modifier = Modifier.size(22.dp)) {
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
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// DIALOG RECEIPT ITEM BREAKDOWN
// ---------------------------------------------------------------------------
@Composable
private fun ReceiptScanItemsDialog(
    realBitmap: ImageBitmap? = null,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Rincian Struk BreadTalk", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                HorizontalDivider(color = PinkBg)

                if (realBitmap != null) {
                    Image(
                        bitmap = realBitmap,
                        contentDescription = "Full Scanned Photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    HorizontalDivider(color = PinkBg)
                }

                ReceiptRow("1x Bread Butter Pudding", "Rp 11.500")
                ReceiptRow("1x Cream Bruille", "Rp 14.000")
                ReceiptRow("1x Choco Croissant", "Rp 10.500")
                ReceiptRow("1x Bank Of Chocolat", "Rp 7.500")
                HorizontalDivider(color = PinkBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Pembayaran", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                    Text("Rp 43.500", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MagentaDark)
                }
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ReceiptRow(name: String, price: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(name, fontSize = 12.sp, color = DarkGreyText)
        Text(price, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
    }
}

@Composable
private fun ScanNotifDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Notifikasi Pemindaian", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                HorizontalDivider(color = PinkBg)
                Text("Fitur pemindaian nota otomatis mengidentifikasi total belanjaan Anda.", fontSize = 13.sp, color = LightGreyText, textAlign = TextAlign.Center)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Mengerti", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// PREVIEWS
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ScanQrScreenPreview() {
    ScanQrScreen()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun KonfirmasiKategoriScreenPreview() {
    KonfirmasiKategoriScreen()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TransaksiBerhasilScreenPreview() {
    TransaksiBerhasilScreen()
}
