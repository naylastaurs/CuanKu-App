package com.example.cuankudraft

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Optional Gemini API Key configuration placeholder
const val GEMINI_API_KEY: String = ""

// Colors
private val BrandBlue = Color(0xFF335C81)
private val PinkPrimary = Color(0xFFF25C93)
private val DarkMagenta = Color(0xFFC02678)
private val DeepMagenta = Color(0xFF9D174D)

private val PinkBg = Color(0xFFFCE7F3)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val DarkMaroonText = Color(0xFF881337)
private val GreenText = Color(0xFF166534)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: String = getCurrentTime(),
    val highlightedNominal: String? = null
)

private fun getCurrentTime(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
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
    totalBalance: Long = 0L,
    totalUsahaProfit: Long = 0L,
    isCoobyPro: Boolean = false,
    freeQuestionCount: Int = 0,
    onUpdateCoobyPro: (Boolean) -> Unit = {},
    onUpdateFreeCount: (Int) -> Unit = {},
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
                totalBalance = totalBalance,
                totalUsahaProfit = totalUsahaProfit,
                isCoobyPro = isCoobyPro,
                freeQuestionCount = freeQuestionCount,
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
            Color(0xFFFCE7F3)  // Soft light pink bottom
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        drawRoundRect(color = BrandBlue, cornerRadius = CornerRadius(w * 0.28f), size = size)
                        drawRoundRect(color = Color.White, topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = w * 0.1f))
                        drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(w * 0.6f, h * 0.5f))
                    }
                    Text(text = "CuanKu", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
                }
            }
        },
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

                Button(
                    onClick = onStartChat,
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Mulai Chat dengan Cooby",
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
// 2. MAIN CHAT ROOM SCREEN (IMAGE 2)
// ---------------------------------------------------------------------------
@Composable
fun CoobyChatScreen(
    totalBalance: Long = 0L,
    totalUsahaProfit: Long = 0L,
    isCoobyPro: Boolean = false,
    freeQuestionCount: Int = 0,
    onUpdateFreeCount: (Int) -> Unit = {},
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

        // Limitation check: If user asks 3rd question and is not PRO, show Subscription
        if (!isCoobyPro && freeQuestionCount >= 2) {
            onUpgradePro()
            return
        }

        // Add user message
        val currentFreeCount = freeQuestionCount + 1
        onUpdateFreeCount(currentFreeCount)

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

            // Generate Smart CoobyAI Response
            val (aiResponse, highlightedText, newTopic) = generateCoobyResponse(
                userQuery = userText,
                currentTopic = lastTopic,
                totalBalance = totalBalance,
                totalUsahaProfit = totalUsahaProfit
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
                            .background(if (isCoobyPro) Color(0xFFFEF08A) else PinkBg)
                            .clickable { if (!isCoobyPro) onUpgradePro() }
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isCoobyPro) "COOBY PRO ✨" else "Sisa Chat Gratis: ${maxOf(0, 2 - freeQuestionCount)}/2 ⚡",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCoobyPro) Color(0xFF854D0E) else DarkMagenta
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
        },
        bottomBar = {
            Column(
                modifier = Modifier.imePadding()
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
                                        .clickable { sendMessage(q) }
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
                                    .background(Color(0xFFF3F4F6))
                                    .padding(horizontal = 18.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                BasicTextField(
                                    value = inputMessageText,
                                    onValueChange = { inputMessageText = it },
                                    textStyle = TextStyle(fontSize = 13.sp, color = DarkGreyText, fontWeight = FontWeight.Medium),
                                    singleLine = true,
                                    cursorBrush = SolidColor(PinkPrimary),
                                    modifier = Modifier.fillMaxWidth(),
                                    decorationBox = { innerTextField ->
                                        Box(contentAlignment = Alignment.CenterStart) {
                                            if (inputMessageText.isEmpty()) {
                                                Text("Ketik pesan...", fontSize = 13.sp, color = LightGreyText)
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
                                    .background(DarkMagenta)
                                    .clickable { sendMessage(inputMessageText) },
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
    }
}

// ---------------------------------------------------------------------------
// CHAT BUBBLE ITEM
// ---------------------------------------------------------------------------
@Composable
private fun ChatBubbleItem(message: ChatMessage) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        if (message.isUser) {
            // User Message (Pink Pill)
            Card(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
                colors = CardDefaults.cardColors(containerColor = PinkPrimary),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(0.8f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = message.text,
                        fontSize = 13.sp,
                        color = Color.White,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.timestamp,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.8f),
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // CoobyAI Response (White Card with Bold Nominal Highlight)
            Card(
                shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth(0.85f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    if (message.highlightedNominal != null && message.text.contains(message.highlightedNominal)) {
                        val parts = message.text.split(message.highlightedNominal)
                        Text(
                            text = buildAnnotatedString {
                                append(parts.getOrElse(0) { "" })
                                withStyle(SpanStyle(color = DarkMagenta, fontWeight = FontWeight.Bold)) {
                                    append(message.highlightedNominal)
                                }
                                append(parts.getOrElse(1) { "" })
                            },
                            fontSize = 13.sp,
                            color = DarkGreyText,
                            lineHeight = 19.sp
                        )
                    } else {
                        Text(
                            text = message.text,
                            fontSize = 13.sp,
                            color = DarkGreyText,
                            lineHeight = 19.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.timestamp,
                        fontSize = 10.sp,
                        color = LightGreyText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun TypingIndicatorItem() {
    val infiniteTransition = rememberInfiniteTransition(label = "DotTransition")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(PinkPrimary.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. COOBY SUBSCRIPTION SCREEN (UPGRADE COOBY PRO)
// ---------------------------------------------------------------------------
@Composable
fun CoobySubscriptionScreen(
    onBack: () -> Unit = {},
    onSuccessSubscribe: () -> Unit = {}
) {
    var selectedPackageIndex by remember { mutableIntStateOf(1) } // Default 6-Month Package
    var showPaymentModal by remember { mutableStateOf(false) }
    var selectedPaymentMethod by remember { mutableStateOf("QRIS") }

    val packages = listOf(
        Triple("Paket 1 Bulan", "Rp 15.000", "Fleksibel untuk coba fitur Pro"),
        Triple("Paket 6 Bulan", "Rp 69.000", "Rp 11.500 / bulan"),
        Triple("Paket 1 Tahun", "Rp 109.000", "Rp 9.083 / bulan")
    )

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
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
                                    Text("HEMAT 39%", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }

                // Button "Berlangganan Sekarang"
                Button(
                    onClick = { showPaymentModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text("Berlangganan Sekarang", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        // Payment Methods Modal Dialog
        if (showPaymentModal) {
            Dialog(onDismissRequest = { showPaymentModal = false }) {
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text("Pilih Metode Pembayaran", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        HorizontalDivider(color = PinkBg)

                        val methods = listOf("QRIS", "GoPay", "DANA", "ShopeePay")
                        methods.forEach { method ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedPaymentMethod = method }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = (selectedPaymentMethod == method),
                                    onClick = { selectedPaymentMethod = method },
                                    colors = RadioButtonDefaults.colors(selectedColor = PinkPrimary)
                                )
                                Text(method, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DarkGreyText)
                            }
                        }

                        Button(
                            onClick = {
                                showPaymentModal = false
                                onSuccessSubscribe()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                        ) {
                            Text("Konfirmasi Pembayaran", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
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
// SMART LOCAL COOBY AI ENGINE FOR REAL-TIME CONTEXT & MULTI-TURN MEMORY
// ---------------------------------------------------------------------------
private fun generateCoobyResponse(
    userQuery: String,
    currentTopic: TopicContext,
    totalBalance: Long,
    totalUsahaProfit: Long
): Triple<String, String?, TopicContext> {
    val q = userQuery.lowercase()
    val formattedBalance = "Rp${NumberFormat.getInstance(Locale("id", "ID")).format(totalBalance)}"
    val formattedProfit = "Rp${NumberFormat.getInstance(Locale("id", "ID")).format(totalUsahaProfit)}"

    return when {
        q.contains("tabungan") || q.contains("saldo") || q.contains("sisa") -> {
            Triple("Tabungan kamu pada bulan ini masih ada $formattedBalance", formattedBalance, TopicContext.SAVINGS)
        }
        q.contains("boros") || q.contains("pengeluaran") -> {
            Triple("Analisis Cooby: Pengeluaran kamu tercatat secara otomatis berdasarkan data transaksi kamu di Cloud Firestore. Tetap tingkatkan pencatatan harianmu ya!", null, TopicContext.EXPENSE)
        }
        q.contains("usaha") || q.contains("bisnis") || q.contains("keuntungan") -> {
            Triple("Keuntungan bersih usaha kamu bulan ini tercatat sebesar $formattedProfit. Pertumbuhan modal usaha sangat baik!", formattedProfit, TopicContext.BUSINESS)
        }
        q.contains("tips") || q.contains("hemat") || q.contains("mahasiswa") -> {
            Triple("Tips hemat dari Cooby: 1. Selalu buat daftar belanja sebelum ke pasar, 2. Bawa bekal minum dari rumah, 3. Sisihkan 10% di awal gajian untuk tabungan!", null, TopicContext.BUDGETING)
        }
        // Follow-up responses based on lastTopic
        q.contains("kenapa") || q.contains("solusi") || q.contains("gimana") || q.contains("terus") -> {
            when (currentTopic) {
                TopicContext.SAVINGS -> Triple("Agar tabungan $formattedBalance aman sampai akhir bulan, usahakan batasi belanja yang kurang mendesak ya!", formattedBalance, TopicContext.SAVINGS)
                TopicContext.EXPENSE -> Triple("Solusinya: Tetapkan batas jajan harian maksimal Rp30.000 agar pengeluaran makanan tidak membesar lagi.", "Rp30.000", TopicContext.EXPENSE)
                TopicContext.BUSINESS -> Triple("Strategi usaha: Sisihkan 20% dari keuntungan $formattedProfit untuk menambah stok barang terlaris!", formattedProfit, TopicContext.BUSINESS)
                else -> Triple("Cooby menyarankan kamu untuk mencatat rutin setiap transaksi harian di CuanKu agar posisi keuangan selalu sehat!", null, TopicContext.GENERAL)
            }
        }
        else -> {
            Triple("Cooby di sini siap bantu! Kamu bisa tanya tentang tabungan, pengeluaran terboros, atau tips hemat harian.", null, TopicContext.GENERAL)
        }
    }
}

// ---------------------------------------------------------------------------
// PREVIEWS
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CoobyIntroScreenPreview() {
    CoobyIntroScreen()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CoobyChatScreenPreview() {
    CoobyChatScreen()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CoobySubscriptionScreenPreview() {
    CoobySubscriptionScreen()
}
