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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

// Colors
private val BrandBlue = Color(0xFF1E3A8A)
private val PinkPrimary = Color(0xFFF25C93)
private val MagentaDark = Color(0xFF9D174D)

private val PinkBg = Color(0xFFFCE7F3)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val DarkMaroonText = Color(0xFF881337)

data class ScannedReceiptResult(
    val merchantName: String = "Struk Belanja",
    val totalAmount: Long = 0L,
    val formattedAmount: String = "Rp 0",
    val dateStr: String = "",
    val category: String = "Makanan & Minuman",
    val rawText: String = "",
    val detectedItems: List<Pair<String, String>> = emptyList()
)

// ---------------------------------------------------------------------------
// REAL-TIME ML KIT TEXT RECOGNITION (OCR) PROCESSOR - FULL LINE RECONSTRUCTION
// ---------------------------------------------------------------------------
fun recognizeReceiptText(
    context: Context,
    imageUri: Uri,
    onSuccess: (ScannedReceiptResult) -> Unit,
    onError: (String) -> Unit
) {
    try {
        val inputImage = InputImage.fromFilePath(context, imageUri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                if (visionText.textBlocks.isEmpty() && visionText.text.isBlank()) {
                    onError("Teks struk tidak terdeteksi. Pastikan foto struk cukup jelas dan terang.")
                    return@addOnSuccessListener
                }

                // Gabungkan kembali teks berdasarkan posisi vertikal (Y) dari kiri ke kanan
                // agar kolom nama barang di kiri dan harga di kanan terbaca dalam satu baris utuh
                val allElements = visionText.textBlocks.flatMap { block ->
                    block.lines.flatMap { it.elements }
                }

                val reconstructedText = if (allElements.isNotEmpty()) {
                    val sortedByY = allElements.sortedBy { it.boundingBox?.top ?: 0 }
                    val mergedRows = mutableListOf<MutableList<Text.Element>>()

                    for (el in sortedByY) {
                        val box = el.boundingBox ?: continue
                        val centerY = box.centerY()
                        val tolerance = (box.height() * 0.65f).toInt().coerceAtLeast(14)

                        val existingRow = mergedRows.lastOrNull { row ->
                            val rowCenterY = row.mapNotNull { it.boundingBox?.centerY() }.average()
                            abs(centerY - rowCenterY) <= tolerance
                        }

                        if (existingRow != null) {
                            existingRow.add(el)
                        } else {
                            mergedRows.add(mutableListOf(el))
                        }
                    }

                    mergedRows.joinToString("\n") { row ->
                        row.sortedBy { it.boundingBox?.left ?: 0 }
                            .joinToString(" ") { it.text }
                    }
                } else {
                    visionText.text
                }

                val parsed = parseReceiptText(reconstructedText)
                onSuccess(parsed)
            }
            .addOnFailureListener { e ->
                onError("Gagal membaca teks struk: ${e.localizedMessage ?: "Foto buram atau kurang jelas"}")
            }
    } catch (e: Exception) {
        onError("Gagal memproses gambar: ${e.localizedMessage}")
    }
}

// ---------------------------------------------------------------------------
// INDONESIAN RECEIPT TEXT PARSER (ENHANCED FOR FULL RECEIPT ACCURACY)
// ---------------------------------------------------------------------------
fun parseReceiptText(rawText: String): ScannedReceiptResult {
    val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }

    // 1. Merchant Name Extraction (Filtering addresses, phone numbers, and standard headers)
    val ignoreMerchantKeywords = listOf(
        "selamat datang", "terima kasih", "welcome", "thank you", "kuitansi", "nota",
        "struk", "bukti", "cashier", "kasir", "jl", "jalan", "telp", "phone", "npwp", "no:",
        "rt", "rw", "kec", "kab", "kota", "fax", "email", "www", "http", "tgl", "jam", "tanggal"
    )

    var merchantName = ""
    for (line in lines.take(8)) {
        val lower = line.lowercase()
        val isIgnored = ignoreMerchantKeywords.any { lower.contains(it) }
        val isNumericOrPhone = line.matches(Regex("^[0-9/\\-:\\.\\s\\+\\(\\)]+$")) ||
                lower.startsWith("08") || lower.startsWith("021") || lower.startsWith("+62")
        if (!isIgnored && !isNumericOrPhone && line.length >= 3) {
            merchantName = line
            break
        }
    }
    if (merchantName.isBlank()) {
        merchantName = lines.firstOrNull { it.length in 3..35 } ?: "Struk Belanja"
    }

    // 2. Total Amount Extraction (Memindai seluruh baris & mengambil total pembayaran akhir)
    fun cleanAmount(rawStr: String): Long {
        var clean = rawStr.replace("(?i)rp".toRegex(), "")
            .replace("o", "0", ignoreCase = true)
            .trim()
        if (clean.contains(",") && clean.lastIndexOf(',') > clean.length - 4) {
            clean = clean.substring(0, clean.lastIndexOf(','))
        } else if (clean.contains(".") && clean.lastIndexOf('.') > clean.length - 4) {
            clean = clean.substring(0, clean.lastIndexOf('.'))
        }
        clean = clean.replace(".", "").replace(",", "").replace(" ", "")
        return clean.toLongOrNull() ?: 0L
    }

    val numberRegex = Regex("([0-9]{1,3}(?:[.,][0-9]{3})+(?:[.,][0-9]{2})?|[0-9]{4,9})")
    val priorityKeywords1 = listOf("grand total", "total bayar", "total belanja", "total harga", "total tagihan", "jumlah bayar", "total payment", "total penjualan")
    val priorityKeywords2 = listOf("total", "jumlah", "bayar", "nett", "tunai", "qris", "debit")
    val negativeKeywords = listOf("subtotal", "sub total", "total item", "total qty", "total item/qty", "total barang", "total diskon", "diskon", "hemat", "kembali", "kembalian", "change")

    val p1Candidates = mutableListOf<Long>()
    val p2Candidates = mutableListOf<Long>()
    val allNumbers = mutableListOf<Long>()

    for (i in lines.indices) {
        val line = lines[i]
        val lowerLine = line.lowercase()

        numberRegex.findAll(line).forEach { m ->
            val cand = cleanAmount(m.value)
            if (cand in 500..100_000_000) allNumbers.add(cand)
        }

        if (negativeKeywords.any { lowerLine.contains(it) }) continue

        val hasP1 = priorityKeywords1.any { lowerLine.contains(it) }
        val hasP2 = priorityKeywords2.any { lowerLine.contains(it) }

        if (hasP1 || hasP2) {
            val foundInLine = numberRegex.findAll(line)
                .map { cleanAmount(it.value) }
                .filter { it in 500..100_000_000 }
                .toList()

            if (foundInLine.isNotEmpty()) {
                val chosen = foundInLine.last()
                if (hasP1) p1Candidates.add(chosen) else p2Candidates.add(chosen)
            } else {
                // Check 1-2 lines below if amount is on the next line
                for (offset in 1..2) {
                    if (i + offset < lines.size) {
                        val nextFound = numberRegex.findAll(lines[i + offset])
                            .map { cleanAmount(it.value) }
                            .filter { it in 500..100_000_000 }
                            .toList()
                        if (nextFound.isNotEmpty()) {
                            val chosen = nextFound.last()
                            if (hasP1) p1Candidates.add(chosen) else p2Candidates.add(chosen)
                            break
                        }
                    }
                }
            }
        }
    }

    val totalAmount = when {
        p1Candidates.isNotEmpty() -> p1Candidates.last()
        p2Candidates.isNotEmpty() -> p2Candidates.last()
        allNumbers.isNotEmpty() -> allNumbers.maxOrNull() ?: 0L
        else -> 0L
    }

    // 3. Transaction Date Extraction
    val dateRegex = Regex("(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4}|\\d{1,2}\\s+(?:Jan|Feb|Mar|Apr|Mei|Jun|Jul|Agus?|Sep|Okt|Nov|Des)\\w*\\s+\\d{2,4})", RegexOption.IGNORE_CASE)
    var dateStr = ""
    for (line in lines) {
        val match = dateRegex.find(line)
        if (match != null) {
            dateStr = match.value
            break
        }
    }
    if (dateStr.isBlank()) {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("id", "ID"))
        dateStr = sdf.format(Date())
    }

    // 4. Category Classification based on Merchant / Text (Disesuaikan dengan Kategori Laporan/Statistik)
    val fullLower = rawText.lowercase()
    val category = when {
        fullLower.contains("pertamina") || fullLower.contains("spbu") || fullLower.contains("bensin") ||
                fullLower.contains("shell") || fullLower.contains("gojek") || fullLower.contains("grab") ||
                fullLower.contains("parkir") || fullLower.contains("toll") || fullLower.contains("transport") -> "Transportasi"

        fullLower.contains("buku") || fullLower.contains("gramedia") || fullLower.contains("atk") ||
                fullLower.contains("fotokopi") || fullLower.contains("print") || fullLower.contains("kampus") ||
                fullLower.contains("kursus") || fullLower.contains("pendidikan") -> "Pendidikan"

        fullLower.contains("mart") || fullLower.contains("indomaret") || fullLower.contains("alfamart") ||
                fullLower.contains("supermarket") || fullLower.contains("hypermart") || fullLower.contains("transmart") ||
                fullLower.contains("belanja") || fullLower.contains("fashion") || fullLower.contains("baju") ||
                fullLower.contains("skincare") || fullLower.contains("bioskop") || fullLower.contains("xxi") -> "Gaya Hidup"

        else -> "Makanan & Minuman"
    }

    val formattedAmount = NumberFormat.getInstance(Locale("id", "ID")).format(totalAmount)

    // 5. Items list extraction for receipt details preview
    val items = mutableListOf<Pair<String, String>>()
    val itemPriceRegex = Regex("^(.+?)\\s+(?:Rp\\.?\\s*)?([0-9]{1,3}(?:[.,][0-9]{3})+|[0-9]{4,8})$", RegexOption.IGNORE_CASE)
    val skipItemKeywords = listOf("total", "subtotal", "tunai", "kembali", "ppn", "pajak", "diskon", "qris", "debit", "cash")

    for (line in lines) {
        val lower = line.lowercase()
        if (skipItemKeywords.any { lower.contains(it) }) continue
        val match = itemPriceRegex.find(line)
        if (match != null) {
            val itemName = match.groupValues[1].trim()
            val priceNum = cleanAmount(match.groupValues[2])
            if (itemName.length >= 2 && priceNum >= 500) {
                val formattedItemPrice = NumberFormat.getInstance(Locale("id", "ID")).format(priceNum)
                items.add(Pair(itemName, "Rp $formattedItemPrice"))
            }
        }
    }

    return ScannedReceiptResult(
        merchantName = merchantName,
        totalAmount = totalAmount,
        formattedAmount = "Rp $formattedAmount",
        dateStr = dateStr,
        category = category,
        rawText = rawText,
        detectedItems = items
    )
}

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
    val context = LocalContext.current
    var currentStep by remember { mutableIntStateOf(1) } // 1: Camera, 3: Confirm, 4: Success
    var scannedImageUri by remember { mutableStateOf<Uri?>(null) }
    var scannedReceiptResult by remember { mutableStateOf<ScannedReceiptResult?>(null) }
    var isOcrLoading by remember { mutableStateOf(false) }

    var selectedCategoryName by remember { mutableStateOf("Makanan & Minuman") }
    var lastSavedAmount by remember { mutableLongStateOf(0L) }
    var lastSavedMerchant by remember { mutableStateOf("") }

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
                            if (uri != null) {
                                isOcrLoading = true
                                recognizeReceiptText(
                                    context = context,
                                    imageUri = uri,
                                    onSuccess = { result ->
                                        scannedReceiptResult = result
                                        selectedCategoryName = result.category
                                        isOcrLoading = false
                                        currentStep = 3
                                    },
                                    onError = { errorMsg ->
                                        isOcrLoading = false
                                        Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                                        scannedReceiptResult = ScannedReceiptResult(merchantName = "Struk Belanja", totalAmount = 0L)
                                        currentStep = 3
                                    }
                                )
                            }
                        }
                    )
                    3 -> KonfirmasiKategoriScreen(
                        scannedImageUri = scannedImageUri,
                        scannedResult = scannedReceiptResult,
                        onBackToDashboard = onBackToDashboard,
                        onNavigateToStatistik = onNavigateToStatistik,
                        onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                        onNavigateToChatbot = onNavigateToChatbot,
                        onNavigateToProfil = onNavigateToProfil,
                        onSave = { amount, merchant, categoryName ->
                            selectedCategoryName = categoryName
                            lastSavedAmount = amount
                            lastSavedMerchant = merchant
                            onSaveTransaction(amount, merchant, categoryName)
                            currentStep = 4
                        }
                    )
                    4 -> TransaksiBerhasilScreen(
                        categoryName = selectedCategoryName,
                        amount = lastSavedAmount,
                        merchantName = lastSavedMerchant,
                        onBackToDashboard = onBackToDashboard,
                        onNavigateToStatistik = onNavigateToStatistik,
                        onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                        onNavigateToChatbot = onNavigateToChatbot,
                        onNavigateToProfil = onNavigateToProfil
                    )
                }
            }

            // OCR Loading Overlay Dialog
            if (isOcrLoading) {
                Dialog(onDismissRequest = { }) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White,
                        shadowElevation = 16.dp,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            CircularProgressIndicator(
                                color = MagentaDark,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(40.dp)
                            )
                            Text(
                                text = "Membaca teks struk dengan AI ML Kit...",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText,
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

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }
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

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScanFlowTopAppBar(
                title = "Pindai Struk Belanja",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (hasCameraPermission) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Meminta izin kamera...",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            // Dark Camera Overlay Cutout Frame
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val frameSize = w * 0.75f
                val left = (w - frameSize) / 2
                val top = (h - frameSize) / 2.4f

                drawRect(color = Color.Black.copy(alpha = 0.5f))

                val cornerLen = 28.dp.toPx()
                val strokeW = 4.dp.toPx()

                // Top-Left Corner
                drawLine(color = PinkPrimary, start = Offset(left, top), end = Offset(left + cornerLen, top), strokeWidth = strokeW)
                drawLine(color = PinkPrimary, start = Offset(left, top), end = Offset(left, top + cornerLen), strokeWidth = strokeW)

                // Top-Right Corner
                drawLine(color = PinkPrimary, start = Offset(left + frameSize, top), end = Offset(left + frameSize - cornerLen, top), strokeWidth = strokeW)
                drawLine(color = PinkPrimary, start = Offset(left + frameSize, top), end = Offset(left + frameSize, top + cornerLen), strokeWidth = strokeW)

                // Bottom-Left Corner
                drawLine(color = PinkPrimary, start = Offset(left, top + frameSize), end = Offset(left + cornerLen, top + frameSize), strokeWidth = strokeW)
                drawLine(color = PinkPrimary, start = Offset(left, top + frameSize), end = Offset(left, top + frameSize - cornerLen), strokeWidth = strokeW)

                // Bottom-Right Corner
                drawLine(color = PinkPrimary, start = Offset(left + frameSize, top + frameSize), end = Offset(left + frameSize - cornerLen, top + frameSize), strokeWidth = strokeW)
                drawLine(color = PinkPrimary, start = Offset(left + frameSize, top + frameSize), end = Offset(left + frameSize, top + frameSize - cornerLen), strokeWidth = strokeW)
            }

            // Bottom Controls Row
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Posisikan struk di dalam kotak untuk OCR otomatis",
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Flash Toggle Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                            .clickable {
                                isFlashOn = !isFlashOn
                                camera?.cameraControl?.enableTorch(isFlashOn)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isFlashOn) "⚡" else "💡", fontSize = 20.sp)
                    }

                    // Shutter Capture Button
                    FloatingActionButton(
                        onClick = {
                            val photoFile = File(context.cacheDir, "scan_receipt_${System.currentTimeMillis()}.jpg")
                            val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

                            imageCapture.takePicture(
                                outputOptions,
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageSavedCallback {
                                    override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                                        val savedUri = outputFileResults.savedUri ?: Uri.fromFile(photoFile)
                                        onImageCaptured(savedUri)
                                    }

                                    override fun onError(exception: ImageCaptureException) {
                                        Toast.makeText(context, "Gagal mengambil foto struk", Toast.LENGTH_SHORT).show()
                                        val fallbackUri = Uri.fromFile(photoFile)
                                        onImageCaptured(fallbackUri)
                                    }
                                }
                            )
                        },
                        containerColor = MagentaDark,
                        contentColor = Color.White,
                        modifier = Modifier.size(68.dp),
                        shape = CircleShape
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                    }

                    // Gallery Picker Button
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.3f))
                            .clickable {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🖼️", fontSize = 20.sp)
                    }
                }
            }
        }
    }

    if (showNotifDialog) {
        ScanNotifDialog(onDismiss = { showNotifDialog = false })
    }
}

// ---------------------------------------------------------------------------
// LAYAR 3: KONFIRMASI HASIL OCR & KATEGORI (IKON SERAGAM DENGAN LAPORAN)
// ---------------------------------------------------------------------------
@Composable
fun KonfirmasiKategoriScreen(
    scannedImageUri: Uri? = null,
    scannedResult: ScannedReceiptResult? = null,
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    onSave: (amount: Long, merchantName: String, categoryName: String) -> Unit = { _, _, _ -> }
) {
    val initialAmount = scannedResult?.totalAmount ?: 0L
    var amountText by remember(scannedResult) {
        mutableStateOf(if (initialAmount > 0L) initialAmount.toString() else "")
    }
    var merchantNameText by remember(scannedResult) {
        mutableStateOf(scannedResult?.merchantName ?: "Struk Belanja")
    }
    var selectedCategory by remember(scannedResult) {
        mutableStateOf(scannedResult?.category ?: "Makanan & Minuman")
    }
    var showScanDetailsDialog by remember { mutableStateOf(false) }

    // Daftar kategori & ikon disamakan persis dengan kategori laporan (StatistikScreen)
    val categories = listOf(
        CategoryData("Makanan & Minuman", "", Color(0xFFEC4899), Color(0xFFFCE7F3), 1f, CategoryIconType.FOOD),
        CategoryData("Transportasi", "", Color(0xFF38BDF8), Color(0xFFE0F2FE), 1f, CategoryIconType.TRANSPORT),
        CategoryData("Pendidikan", "", Color(0xFFC084FC), Color(0xFFF3E8FF), 1f, CategoryIconType.EDUCATION),
        CategoryData("Gaya Hidup", "", Color(0xFFEAB308), Color(0xFFFEF9C3), 1f, CategoryIconType.LIFESTYLE)
    )
    val realBitmap = rememberBitmapFromUri(scannedImageUri)

    val currentAmountLong = amountText.toLongOrNull() ?: 0L
    val formattedDisplayAmount = NumberFormat.getInstance(Locale("id", "ID")).format(currentAmountLong)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScanFlowTopAppBar(title = "Konfirmasi Transaksi", onBackClick = onBackToDashboard)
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("TOTAL TERDETEKSI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightGreyText, letterSpacing = 0.5.sp)
                    Text("Rp $formattedDisplayAmount", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MagentaDark)

                    // Editable Nominal Field
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() }) amountText = input
                        },
                        label = { Text("Edit Total Nominal (Rp)") },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGreyText),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkPrimary,
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Editable Merchant Name Field
                    OutlinedTextField(
                        value = merchantNameText,
                        onValueChange = { merchantNameText = it },
                        label = { Text("Nama Toko / Merchant") },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 13.sp, color = DarkGreyText),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PinkPrimary,
                            unfocusedBorderColor = Color(0xFFE5E7EB)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Pilih Kategori", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                Text(
                    text = "Kategori terdeteksi sebagai $selectedCategory. Pilih kategori yang sesuai:",
                    fontSize = 12.sp,
                    color = LightGreyText,
                    lineHeight = 16.sp
                )

                val categoryRows = categories.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    categoryRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { catData ->
                                val isSelected = catData.title == selectedCategory

                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { selectedCategory = catData.title }
                                        .then(
                                            if (isSelected) Modifier.border(2.dp, catData.accentColor, RoundedCornerShape(18.dp)) else Modifier
                                        ),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(if (isSelected) catData.accentColor else catData.bgColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.size(22.dp)) {
                                                val w = size.width
                                                val h = size.height
                                                val strokeWidth = 2.dp.toPx()
                                                val iconColor = if (isSelected) Color.White else catData.accentColor

                                                when (catData.iconType) {
                                                    CategoryIconType.FOOD -> {
                                                        drawLine(color = iconColor, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.3f, h * 0.8f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                                                        drawLine(color = iconColor, start = Offset(w * 0.2f, h * 0.2f), end = Offset(w * 0.2f, h * 0.4f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                                                        drawLine(color = iconColor, start = Offset(w * 0.4f, h * 0.2f), end = Offset(w * 0.4f, h * 0.4f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                                                        drawLine(color = iconColor, start = Offset(w * 0.7f, h * 0.2f), end = Offset(w * 0.7f, h * 0.8f), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                                                        drawArc(color = iconColor, startAngle = 270f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.55f, h * 0.2f), size = Size(w * 0.3f, h * 0.35f), style = Stroke(width = strokeWidth))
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
                                                        drawPath(path = carPath, color = iconColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                                                        drawCircle(color = iconColor, radius = strokeWidth * 1.2f, center = Offset(w * 0.3f, h * 0.75f))
                                                        drawCircle(color = iconColor, radius = strokeWidth * 1.2f, center = Offset(w * 0.7f, h * 0.75f))
                                                    }
                                                    CategoryIconType.EDUCATION -> {
                                                        val capPath = Path().apply {
                                                            moveTo(w * 0.5f, h * 0.25f)
                                                            lineTo(w * 0.9f, h * 0.45f)
                                                            lineTo(w * 0.5f, h * 0.65f)
                                                            lineTo(w * 0.1f, h * 0.45f)
                                                            close()
                                                        }
                                                        drawPath(path = capPath, color = iconColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                                                        val baseCap = Path().apply {
                                                            moveTo(w * 0.3f, h * 0.56f)
                                                            lineTo(w * 0.3f, h * 0.75f)
                                                            cubicTo(w * 0.3f, h * 0.85f, w * 0.7f, h * 0.85f, w * 0.7f, h * 0.75f)
                                                            lineTo(w * 0.7f, h * 0.56f)
                                                        }
                                                        drawPath(path = baseCap, color = iconColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                                                    }
                                                    CategoryIconType.LIFESTYLE -> {
                                                        val hangerPath = Path().apply {
                                                            moveTo(w * 0.5f, h * 0.3f)
                                                            cubicTo(w * 0.4f, h * 0.15f, w * 0.6f, h * 0.15f, w * 0.5f, h * 0.35f)
                                                            lineTo(w * 0.15f, h * 0.65f)
                                                            lineTo(w * 0.85f, h * 0.65f)
                                                            close()
                                                        }
                                                        drawPath(path = hangerPath, color = iconColor, style = Stroke(width = strokeWidth, cap = StrokeCap.Round))
                                                    }
                                                }
                                            }
                                        }

                                        Text(
                                            text = catData.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) catData.accentColor else DarkGreyText,
                                            lineHeight = 15.sp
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
                            Text(merchantNameText, fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f))
                            Text("Total Rp $formattedDisplayAmount", fontSize = 11.sp, color = Color.LightGray)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.7f))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("👁 Lihat Rincian & Foto Struk", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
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
                    onClick = {
                        onSave(currentAmountLong, merchantNameText.ifBlank { "Struk Belanja" }, selectedCategory)
                    },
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
            scannedResult = scannedResult,
            onDismiss = { showScanDetailsDialog = false }
        )
    }
}

// ---------------------------------------------------------------------------
// LAYAR 4: TRANSAKSI BERHASIL DICATAT
// ---------------------------------------------------------------------------
@Composable
fun TransaksiBerhasilScreen(
    categoryName: String = "Makanan & Minuman",
    amount: Long = 0L,
    merchantName: String = "Struk Belanja",
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    val formattedAmount = NumberFormat.getInstance(Locale("id", "ID")).format(amount)

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ScanFlowTopAppBar(title = "Transaksi Berhasil", onBackClick = onBackToDashboard)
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
                    Text("Rp $formattedAmount", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DarkGreyText)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailBadge("Merchant", merchantName, Modifier.weight(1f))
                        DetailBadge("Kategori", categoryName, Modifier.weight(1f))
                    }
                }
            }

            Button(
                onClick = onBackToDashboard,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = MagentaDark),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text("Kembali ke Beranda", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun DetailBadge(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, color = LightGreyText)
            Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center)
        }
    }
}

// HELPER FOR CONVERTING URI TO IMAGEBITMAP SAFELY
@Composable
private fun rememberBitmapFromUri(uri: Uri?): ImageBitmap? {
    val context = LocalContext.current
    if (uri == null) return null

    return remember(uri) {
        try {
            val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            } else {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
            bitmap?.asImageBitmap()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

// HELPER TOP APP BAR & BOTTOM NAVIGATION FOR SCAN FLOW
@Composable
private fun ScanFlowTopAppBar(
    title: String = "Pindai Struk",
    onBackClick: () -> Unit = {},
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
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.clickable { onBackClick() }
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.5.dp.toPx()
                    drawLine(color = BrandBlue, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = BrandBlue, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    drawLine(color = BrandBlue, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                }
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(PinkBg)
                    .clickable { onNotifClick() },
                contentAlignment = Alignment.Center
            ) {
                Text("🔔", fontSize = 16.sp)
            }
        }
    }
}

// DIALOG RINCIAN HASIL SCAN STRUK (MENAMPILKAN SELURUH BARIS STRUK)
@Composable
private fun ReceiptScanItemsDialog(
    realBitmap: ImageBitmap? = null,
    scannedResult: ScannedReceiptResult? = null,
    onDismiss: () -> Unit
) {
    val title = scannedResult?.merchantName ?: "Rincian Hasil Scan Struk"
    val formattedTotal = scannedResult?.formattedAmount ?: "Rp 0"
    val items = scannedResult?.detectedItems ?: emptyList()

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Rincian $title", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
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

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (items.isNotEmpty()) {
                        items.forEach { (itemName, price) ->
                            ReceiptRow(itemName, price)
                        }
                    } else {
                        Text(
                            text = "Seluruh Teks Terdeteksi:\n${scannedResult?.rawText ?: "Foto struk berhasil diproses"}",
                            fontSize = 11.sp,
                            color = LightGreyText,
                            lineHeight = 15.sp
                        )
                    }
                }

                HorizontalDivider(color = PinkBg)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Pembayaran", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                    Text(formattedTotal, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MagentaDark)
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
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Bantuan Scan Struk ML Kit", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                HorizontalDivider(color = PinkBg)
                Text(
                    text = "Arahkan kamera ke struk belanja Anda atau pilih foto dari galeri. Teknologi AI ML Kit akan membaca nama toko dan total belanja secara otomatis.",
                    fontSize = 13.sp,
                    color = LightGreyText,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Mengerti", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ScanQrScreenPreview() {
    ScanQrScreen()
}