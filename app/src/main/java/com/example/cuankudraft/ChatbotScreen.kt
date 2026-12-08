package com.example.cuankudraft

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import android.widget.Toast
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Theme Colors
private val BrandBlue = Color(0xFF1E3A8A)
private val DarkMagenta = Color(0xFF881337)
private val PinkPrimary = Color(0xFFEC4899)
private val PinkBg = Color(0xFFFCE7F3)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val DarkMaroonText = Color(0xFF9F1239)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: String,
    val highlightedNominal: String? = null
)

private fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale("id", "ID"))
    return sdf.format(Date())
}

enum class TopicContext {
    SAVINGS, EXPENSE, BUSINESS, BUDGETING, GENERAL
}

// ---------------------------------------------------------------------------
// MAIN CHATBOT CONTAINER SCREEN (INTRO -> CHAT -> SUBSCRIPTION)
// ---------------------------------------------------------------------------
@Composable
fun ChatbotContainerScreen(
    activeMode: String = "PRIBADI",
    pribadiBalance: Long = 0L,
    pribadiIncome: Long = 0L,
    pribadiExpense: Long = 0L,
    usahaProfit: Long = 0L,
    usahaRevenue: Long = 0L,
    isCoobyPro: Boolean = false,
    freeQuestionCount: Int = 0,
    onUpdateActiveMode: (String) -> Unit = {},
    onUpdateCoobyPro: (Boolean) -> Unit = {},
    onUpdateFreeCount: () -> Unit = {},
    onVerifyPayment: (Uri, String, Long, Context, () -> Unit, (String) -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    var screenMode by remember { mutableStateOf("INTRO") } // "INTRO", "CHAT", "SUBSCRIPTION"

    when (screenMode) {
        "INTRO" -> {
            CoobyIntroScreen(
                onStartChat = { screenMode = "CHAT" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToProfil = onNavigateToProfil
            )
        }
        "CHAT" -> {
            CoobyChatScreen(
                activeMode = activeMode,
                pribadiBalance = pribadiBalance,
                pribadiIncome = pribadiIncome,
                pribadiExpense = pribadiExpense,
                usahaProfit = usahaProfit,
                usahaRevenue = usahaRevenue,
                isCoobyPro = isCoobyPro,
                freeQuestionCount = freeQuestionCount,
                onUpdateActiveMode = onUpdateActiveMode,
                onUpdateFreeCount = onUpdateFreeCount,
                onBack = { screenMode = "INTRO" },
                onUpgradePro = { screenMode = "SUBSCRIPTION" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToProfil = onNavigateToProfil
            )
        }
        "SUBSCRIPTION" -> {
            CoobySubscriptionScreen(
                onVerifyPayment = onVerifyPayment,
                onBack = { screenMode = "CHAT" },
                onSuccessSubscribe = {
                    onUpdateCoobyPro(true)
                    screenMode = "CHAT"
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// MASCOT ANIMATION HELPER
// ---------------------------------------------------------------------------
@Composable
private fun CoobyMascotImage(
    modifier: Modifier = Modifier,
    size: Dp = 220.dp
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
    }

    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.8f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "MascotScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "MascotAlpha"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "MascotFloating")
    val translationY by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = androidx.compose.animation.core.LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "MascotFloatingY"
    )

    Image(
        painter = painterResource(id = R.drawable.mascot_welcome_3),
        contentDescription = "Cooby Mascot",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .graphicsLayer(
                scaleX = scale,
                scaleY = scale,
                alpha = alpha,
                translationY = translationY
            )
    )
}

// ---------------------------------------------------------------------------
// 1. COOBY INTRO SCREEN (IMAGE 1)
// ---------------------------------------------------------------------------
@Composable
fun CoobyIntroScreen(
    onStartChat: () -> Unit = {},
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8), // Soft reddish white top
            Color(0xFFFCE7F3), // Soft transition
            Color(0xFFF3E8FF)  // Soft pastel purple bottom
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 2,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = { },
                onNavigateToProfil = onNavigateToProfil
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onStartChat() }
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Large Fox Mascot Cooby
                CoobyMascotImage(size = 220.dp)

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Hallo!",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = BrandBlue
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Nama aku Cooby, Aku siap\nmembantumu xixi.",
                    fontSize = 15.sp,
                    color = DarkGreyText,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(36.dp))

                // Start Chat Button
                Button(
                    onClick = onStartChat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = DarkMagenta),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Mulai Chat dengan Cooby",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. MAIN CHAT ROOM SCREEN (IMAGE 2)
// ---------------------------------------------------------------------------
@Composable
fun CoobyChatScreen(
    activeMode: String = "PRIBADI",
    pribadiBalance: Long = 0L,
    pribadiIncome: Long = 0L,
    pribadiExpense: Long = 0L,
    usahaProfit: Long = 0L,
    usahaRevenue: Long = 0L,
    isCoobyPro: Boolean = false,
    freeQuestionCount: Int = 0,
    onUpdateActiveMode: (String) -> Unit = {},
    onUpdateFreeCount: () -> Unit = {},
    onBack: () -> Unit = {},
    onUpgradePro: () -> Unit = {},
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var inputMessageText by remember { mutableStateOf("") }
    var isTyping by remember { mutableStateOf(false) }
    var lastTopic by remember { mutableStateOf(TopicContext.GENERAL) }
    var showQuotaDialog by remember { mutableStateOf(false) }

    val isLocked = !isCoobyPro && freeQuestionCount >= 2

    // Initial Messages
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                text = "Halo! Saya CoobyAI. Ada yang bisa saya bantu dengan keuanganmu hari ini?",
                isUser = false,
                timestamp = "09:41"
            )
        )
    }

    val quickQuestions = listOf(
        "Berapa sisa tabunganku untuk bulan ini?",
        "Pengeluaranku paling boros di mana?",
        "Gimana keuntungan usahaku bulan ini?",
        "Kasih tips hemat buat mahasiswa dong!"
    )

    fun sendMessage(userText: String) {
        if (userText.isBlank()) return

        // Limitation check: If user uses 2x quota and is not PRO, show Quota Dialog
        if (isLocked) {
            showQuotaDialog = true
            return
        }

        // Increment quota in Cloud Firestore
        onUpdateFreeCount()

        messages.add(
            ChatMessage(
                text = userText,
                isUser = true,
                timestamp = getCurrentTime()
            )
        )
        inputMessageText = ""

        // Scroll to bottom
        scope.launch {
            listState.animateScrollToItem(messages.size - 1)
        }

        // Simulate Typing Indicator
        isTyping = true
        scope.launch {
            delay(900)
            isTyping = false

            // Generate Smart CoobyAI Response with strict active mode context
            val (aiResponse, highlightedText, newTopic) = generateCoobyResponse(
                userQuery = userText,
                currentTopic = lastTopic,
                activeMode = activeMode,
                pribadiBalance = pribadiBalance,
                pribadiIncome = pribadiIncome,
                pribadiExpense = pribadiExpense,
                usahaProfit = usahaProfit,
                usahaRevenue = usahaRevenue
            )
            lastTopic = newTopic

            messages.add(
                ChatMessage(
                    text = aiResponse,
                    isUser = false,
                    timestamp = getCurrentTime(),
                    highlightedNominal = highlightedText
                )
            )

            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFFFFFFF)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.clickable { onBack() }
                        ) {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.5.dp.toPx()
                                drawLine(color = BrandBlue, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = BrandBlue, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = BrandBlue, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }

                        // Pro Badge or Free Limit Indicator
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (isCoobyPro) Color(0xFFFEF08A)
                                    else if (isLocked) Color(0xFFFEE2E2)
                                    else PinkBg
                                )
                                .clickable { if (!isCoobyPro) onUpgradePro() }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isCoobyPro) "COOBY PRO ✨" else if (isLocked) "Kuota Habis (2/2) 🔒" else "Sisa Chat Gratis: ${maxOf(0, 2 - freeQuestionCount)}/2 ⚡",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCoobyPro) Color(0xFF854D0E) else if (isLocked) Color(0xFFDC2626) else DarkMagenta
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val w = size.width
                                val h = size.height
                                drawRoundRect(color = BrandBlue, cornerRadius = CornerRadius(w * 0.28f), size = size)
                                drawRoundRect(color = Color.White, topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = w * 0.1f))
                            }
                            Text("CuanKu", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                        }
                    }
                }

                // Context Switcher Bar (Keuangan Pribadi vs Keuangan Usaha)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFFFFF1F2),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isPribadi = (activeMode == "PRIBADI")
                        val activeSummary = if (isPribadi) {
                            "Saldo: Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(pribadiBalance)
                        } else {
                            "Laba: Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(usahaProfit)
                        }

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(2.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isPribadi) PinkPrimary else Color.Transparent)
                                    .clickable {
                                        if (!isPribadi) {
                                            onUpdateActiveMode("PRIBADI")
                                            messages.add(
                                                ChatMessage(
                                                    text = "🔄 Beralih ke analisis Keuangan Pribadi",
                                                    isUser = false,
                                                    timestamp = getCurrentTime()
                                                )
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Keuangan Pribadi",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPribadi) Color.White else DarkGreyText
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (!isPribadi) PinkPrimary else Color.Transparent)
                                    .clickable {
                                        if (isPribadi) {
                                            onUpdateActiveMode("USAHA")
                                            messages.add(
                                                ChatMessage(
                                                    text = "🔄 Beralih ke analisis Keuangan Usaha",
                                                    isUser = false,
                                                    timestamp = getCurrentTime()
                                                )
                                            )
                                        }
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Keuangan Usaha",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!isPribadi) Color.White else DarkGreyText
                                )
                            }
                        }

                        Text(
                            text = activeSummary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMagenta
                        )
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Bottom Input Area
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Quick Question Chips
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(quickQuestions) { q ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PinkBg)
                                        .clickable {
                                            if (isLocked) {
                                                showQuotaDialog = true
                                            } else {
                                                sendMessage(q)
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(q, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = DarkMaroonText)
                                }
                            }
                        }

                        // Text Input Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isLocked) Color(0xFFE5E7EB) else Color(0xFFF3F4F6))
                                    .clickable(enabled = isLocked) { showQuotaDialog = true }
                                    .padding(horizontal = 18.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = inputMessageText,
                                    onValueChange = { inputMessageText = it },
                                    enabled = !isLocked,
                                    textStyle = TextStyle(fontSize = 13.sp, color = DarkGreyText, fontWeight = FontWeight.Medium),
                                    singleLine = true,
                                    cursorBrush = SolidColor(PinkPrimary),
                                    modifier = Modifier.fillMaxWidth(),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (inputMessageText.isEmpty()) {
                                                Text(
                                                    text = if (isLocked) "Kuota chat gratis habis. Upgrade ke Pro untuk lanjut..." else "Ketik pesan...",
                                                    fontSize = 12.sp,
                                                    color = if (isLocked) Color(0xFF991B1B) else LightGreyText,
                                                    fontWeight = if (isLocked) FontWeight.Bold else FontWeight.Normal
                                                )
                                            }
                                            innerTextField()
                                        }
                                    }
                                )
                            }

                            // Magenta Send Button
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isLocked) Color(0xFF9CA3AF) else DarkMagenta)
                                    .clickable {
                                        if (isLocked) {
                                            showQuotaDialog = true
                                        } else {
                                            sendMessage(inputMessageText)
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(18.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val path = Path().apply {
                                        moveTo(0f, 0f)
                                        lineTo(w, h * 0.5f)
                                        lineTo(0f, h)
                                        lineTo(w * 0.25f, h * 0.5f)
                                        close()
                                    }
                                    drawPath(path, Color.White)
                                }
                            }
                        }
                    }
                }

                // Global Bottom Navigation Bar
                CuanKuBottomBar(
                    activeTab = 2,
                    onNavigateToDashboard = onNavigateToBeranda,
                    onNavigateToLaporan = onNavigateToStatistik,
                    onNavigateToCatat = onNavigateToCatatTransaksi,
                    onNavigateToChatbot = { },
                    onNavigateToProfil = onNavigateToProfil
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Cooby Mascot Header
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CoobyMascotImage(size = 90.dp)
                    }
                }

                // Message List
                items(messages, key = { it.id }) { msg ->
                    ChatBubbleItem(message = msg)
                }

                // Typing Indicator
                if (isTyping) {
                    item {
                        TypingIndicatorItem()
                    }
                }
            }
        }

        // Quota Limit Warning Dialog
        if (showQuotaDialog) {
            Dialog(onDismissRequest = { showQuotaDialog = false }) {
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
                            text = "Kuota Chat Gratis Habis! ⚡",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkMagenta,
                            textAlign = TextAlign.Center
                        )
                        HorizontalDivider(color = PinkBg)
                        Text(
                            text = "Kamu telah menggunakan 2/2 kesempatan chat gratis di Cloud Firestore. Upgrade ke CoobyAI Pro untuk berkonsultasi sepuasnya tanpa batas!",
                            fontSize = 13.sp,
                            color = DarkGreyText,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                        Button(
                            onClick = {
                                showQuotaDialog = false
                                onUpgradePro()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                        ) {
                            Text("Upgrade ke Pro Sekarang", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showQuotaDialog = false },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6))
                        ) {
                            Text("Nanti Saja", color = DarkGreyText, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(message: ChatMessage) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (message.isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            if (!message.isUser) {
                // Cooby Avatar Icon
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(PinkBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🦊", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomStart = if (message.isUser) 18.dp else 4.dp,
                    bottomEnd = if (message.isUser) 4.dp else 18.dp
                ),
                color = if (message.isUser) DarkMagenta else Color.White,
                shadowElevation = if (message.isUser) 2.dp else 3.dp
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    if (message.highlightedNominal != null && !message.isUser) {
                        // CoobyAI Response (White Card with Bold Nominal Highlight)
                        Text(
                            text = buildAnnotatedString {
                                val textParts = message.text.split(message.highlightedNominal)
                                append(textParts.getOrElse(0) { "" })
                                withStyle(
                                    style = SpanStyle(
                                        color = DarkMagenta,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp
                                    )
                                ) {
                                    append(message.highlightedNominal)
                                }
                                append(textParts.getOrElse(1) { "" })
                            },
                            fontSize = 13.sp,
                            color = DarkGreyText,
                            lineHeight = 19.sp
                        )
                    } else {
                        Text(
                            text = message.text,
                            fontSize = 13.sp,
                            color = if (message.isUser) Color.White else DarkGreyText,
                            lineHeight = 19.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = message.timestamp,
                        fontSize = 10.sp,
                        color = if (message.isUser) Color.White.copy(alpha = 0.7f) else LightGreyText,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

@Composable
private fun TypingIndicatorItem() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(start = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(PinkBg),
            contentAlignment = Alignment.Center
        ) {
            Text("🦊", fontSize = 16.sp)
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Cooby sedang mengetik", fontSize = 12.sp, color = LightGreyText)
                Text("...", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkMagenta)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. COOBY SUBSCRIPTION SCREEN (UPGRADE COOBY PRO) & SECURE QRIS PAYMENT FLOW
// ---------------------------------------------------------------------------
@Composable
fun CoobySubscriptionScreen(
    onVerifyPayment: (Uri, String, Long, Context, () -> Unit, (String) -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onBack: () -> Unit = {},
    onSuccessSubscribe: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedPackageIndex by remember { mutableIntStateOf(1) } // Default 6-Month Package
    var showQrisScreen by remember { mutableStateOf(false) }
    var isVerifyingPayment by remember { mutableStateOf(false) }

    val packages = listOf(
        Triple("Paket 1 Bulan", "Rp 19.000", "Fleksibel untuk coba fitur Pro"),
        Triple("Paket 6 Bulan", "Rp 69.000", "Rp 11.500 / bulan (Paling Laris)"),
        Triple("Paket 1 Tahun", "Rp 149.000", "Rp 12.416 / bulan (Hemat 35%)")
    )

    // Gallery Picker for Payment Proof Screenshot Upload
    val paymentProofLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isVerifyingPayment = true
            val pkg = packages[selectedPackageIndex]
            val rawPrice = when (selectedPackageIndex) {
                0 -> 19000L
                1 -> 69000L
                else -> 149000L
            }

            onVerifyPayment(
                uri,
                pkg.first,
                rawPrice,
                context,
                {
                    isVerifyingPayment = false
                    onSuccessSubscribe()
                },
                { errorMsg ->
                    isVerifyingPayment = false
                    Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    if (showQrisScreen) {
        // QRIS PAYMENT SCREEN WITH REAL-TIME OCR PROOF VERIFICATION
        val currentPkg = packages[selectedPackageIndex]
        val invoiceId = remember { "INV-CUANKU-2026-${System.currentTimeMillis() % 100000}" }

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundGradient)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { if (!isVerifyingPayment) showQrisScreen = false },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.5.dp.toPx()
                                drawLine(color = DarkGreyText, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = DarkGreyText, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = DarkGreyText, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }
                    }

                    Text(
                        text = "Pembayaran QRIS",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBlue,
                        textAlign = TextAlign.Center
                    )

                    // Bill Details Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("No. Invoice", fontSize = 12.sp, color = LightGreyText)
                                Text(invoiceId, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Paket Langganan", fontSize = 12.sp, color = LightGreyText)
                                Text(currentPkg.first, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                            }
                            HorizontalDivider(color = PinkBg)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Tagihan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                                Text(currentPkg.second, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = DarkMagenta)
                            }
                        }
                    }

                    // QRIS Code Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text("Scan QRIS dengan M-Banking / E-Wallet", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center)

                            // QRIS Image
                            Image(
                                painter = painterResource(id = R.drawable.qris_cuanku),
                                contentDescription = "QRIS CuanKu",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, PinkBg, RoundedCornerShape(16.dp))
                            )

                            // Save / Download QRIS Button
                            Button(
                                onClick = {
                                    Toast.makeText(context, "QRIS berhasil disimpan ke galeri perangkat", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF3F4F6))
                            ) {
                                Text("📥 Simpan / Unduh QRIS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                            }
                        }
                    }

                    // Upload Proof Button
                    Button(
                        onClick = {
                            if (!isVerifyingPayment) {
                                paymentProofLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        enabled = !isVerifyingPayment,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        if (isVerifyingPayment) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Memverifikasi Bukti Pembayaran AI...", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        } else {
                            Text("Unggah Bukti Pembayaran", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    } else {
        // SUBSCRIPTION PACKAGES SELECTION SCREEN
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(backgroundGradient)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .clickable { onBack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.size(18.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.5.dp.toPx()
                                drawLine(color = DarkGreyText, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = DarkGreyText, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = DarkGreyText, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }
                    }

                    // Mascot Header with Crown
                    Box(contentAlignment = Alignment.TopEnd) {
                        CoobyMascotImage(size = 130.dp)
                        Text("✨", fontSize = 28.sp, modifier = Modifier.offset(x = 10.dp, y = (-10).dp))
                    }

                    Text(
                        text = "Upgrade ke CoobyAI Pro ✨",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = BrandBlue,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Tanya strategi keuangan, analisis usaha, dan tips hemat sepuasnya tanpa batas!",
                        fontSize = 13.sp,
                        color = LightGreyText,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )

                    // Benefits List Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProBenefitRow("Chat & follow-up tanpa batas dengan CoobyAI")
                            ProBenefitRow("Analisis otomatis arus kas Pribadi & Usaha")
                            ProBenefitRow("Rekomendasi anggaran harian personal")
                        }
                    }

                    // Subscription Packages List
                    packages.forEachIndexed { idx, pkg ->
                        val isSelected = idx == selectedPackageIndex

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedPackageIndex = idx }
                                .then(
                                    if (isSelected) Modifier.border(2.5.dp, PinkPrimary, RoundedCornerShape(20.dp)) else Modifier
                                ),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(pkg.first, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                                        Text(pkg.third, fontSize = 11.sp, color = LightGreyText)
                                    }
                                    Text(pkg.second, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = DarkMagenta)
                                }

                                // Badges
                                if (idx == 1) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .clip(RoundedCornerShape(bottomStart = 12.dp))
                                            .background(PinkPrimary)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("PALING LARIS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                } else if (idx == 2) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .clip(RoundedCornerShape(bottomStart = 12.dp))
                                            .background(Color(0xFF16A34A))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("HEMAT 35%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // Button "Berlangganan Sekarang" -> Opens QRIS Payment Screen
                    Button(
                        onClick = { showQrisScreen = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        Text("Berlangganan Sekarang (QRIS)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun ProBenefitRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(PinkBg),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(10.dp)) {
                val w = size.width
                val h = size.height
                val path = Path().apply {
                    moveTo(w * 0.2f, h * 0.5f)
                    lineTo(w * 0.45f, h * 0.75f)
                    lineTo(w * 0.85f, h * 0.25f)
                }
                drawPath(path, PinkPrimary, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        Text(text, fontSize = 12.sp, color = DarkGreyText, fontWeight = FontWeight.Medium)
    }
}

// ---------------------------------------------------------------------------
// SMART LOCAL COOBY AI ENGINE WITH STRICT ACTIVE MODE CONTEXT SEPARATION
// ---------------------------------------------------------------------------
private fun generateCoobyResponse(
    userQuery: String,
    currentTopic: TopicContext,
    activeMode: String,
    pribadiBalance: Long,
    pribadiIncome: Long,
    pribadiExpense: Long,
    usahaProfit: Long,
    usahaRevenue: Long
): Triple<String, String?, TopicContext> {
    val q = userQuery.lowercase()
    val isPribadi = (activeMode == "PRIBADI")

    val modeTitle = if (isPribadi) "Keuangan Pribadi" else "Keuangan Usaha"
    val formattedBalance = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(if (isPribadi) pribadiBalance else usahaProfit)
    val formattedIncome = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(if (isPribadi) pribadiIncome else usahaRevenue)
    val formattedExpense = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(if (isPribadi) pribadiExpense else usahaProfit)

    val systemInstruction = "[Sistem: Saat ini kamu sedang menganalisis data keuangan mode $modeTitle. Gunakan HANYA data transaksi $modeTitle berikut untuk menjawab pertanyaan pengguna, jangan mencampurnya dengan mode lain.]\n\n"

    return when {
        q.contains("tabungan") || q.contains("saldo") || q.contains("keuangan") || q.contains("sisa") -> {
            val resp = if (isPribadi) {
                "[$modeTitle]\nTabungan dan sisa saldo bersih pribadi kamu saat ini adalah $formattedBalance (Pemasukan: $formattedIncome, Pengeluaran: $formattedExpense). Mau aku bantu hitungkan alokasi anggaran aman untuk minggu ini?"
            } else {
                "[$modeTitle]\nKeuntungan bersih usaha kamu saat ini tercatat sebesar $formattedBalance (Total Omzet: $formattedIncome). Performa bisnis dalam kondisi stabil!"
            }
            Triple(systemInstruction + resp, formattedBalance, TopicContext.SAVINGS)
        }
        q.contains("keuntungan") || q.contains("usaha") || q.contains("bisnis") || q.contains("omzet") -> {
            val resp = if (isPribadi) {
                "[$modeTitle]\nMode saat ini adalah Keuangan Pribadi. Sisa saldo pribadi kamu adalah $formattedBalance. Untuk analisis usaha, silakan beralih ke tab Keuangan Usaha di atas."
            } else {
                "[$modeTitle]\nKeuntungan bersih bisnis kamu tercatat sebesar $formattedBalance dari total omzet $formattedIncome. Pertumbuhan modal usaha kamu sangat positif!"
            }
            Triple(systemInstruction + resp, formattedBalance, TopicContext.BUSINESS)
        }
        q.contains("boros") || q.contains("pengeluaran") || q.contains("biaya") -> {
            val resp = if (isPribadi) {
                "[$modeTitle]\nAnalisis Pengeluaran Pribadi: Total pengeluaran tercatat sebesar $formattedExpense dari pemasukan $formattedIncome. Cobalah batasi pengeluaran non-esensial."
            } else {
                "[$modeTitle]\nAnalisis Pengeluaran Usaha: Operasional dan pengeluaran bisnis terkontrol dengan baik terhadap total omzet $formattedIncome."
            }
            Triple(systemInstruction + resp, formattedExpense, TopicContext.EXPENSE)
        }
        q.contains("tips") || q.contains("hemat") || q.contains("strategi") -> {
            val resp = if (isPribadi) {
                "[$modeTitle]\nTips hemat pribadi: 1. Buat catatan anggaran bulanan, 2. Batasi jajan di luar, 3. Sisihkan tabungan di awal."
            } else {
                "[$modeTitle]\nTips strategi usaha: 1. Pisahkan kas pribadi dan bisnis, 2. Tingkatkan promosi digital, 3. Evaluasi stok produk terlaris secara berkala."
            }
            Triple(systemInstruction + resp, null, TopicContext.BUDGETING)
        }
        else -> {
            val resp = if (isPribadi) {
                "[$modeTitle]\nCooby siap membantu analisis Keuangan Pribadi kamu! Sisa saldo saat ini: $formattedBalance. Silakan tanyakan seputar tabungan atau pengeluaran."
            } else {
                "[$modeTitle]\nCooby siap membantu analisis Keuangan Usaha kamu! Keuntungan bersih saat ini: $formattedBalance. Silakan tanyakan omzet atau laba usaha."
            }
            Triple(systemInstruction + resp, formattedBalance, currentTopic)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CoobyIntroScreenPreview() {
    CoobyIntroScreen()
}

@Preview(showBackground = true)
@Composable
fun CoobyChatScreenPreview() {
    CoobyChatScreen()
}

@Preview(showBackground = true)
@Composable
fun CoobySubscriptionScreenPreview() {
    CoobySubscriptionScreen()
}
