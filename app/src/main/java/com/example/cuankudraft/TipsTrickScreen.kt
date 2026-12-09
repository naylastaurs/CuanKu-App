package com.example.cuankudraft

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.graphics.SolidColor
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
private val BrandBlue = Color(0xFF1E3A8A)
private val PinkPrimary = Color(0xFFF25C93)
private val DarkMagenta = Color(0xFF9D174D)

private val PinkBg = Color(0xFFFCE7F3)
private val PurpleBg = Color(0xFFF3E8FF)
private val GreenBg = Color(0xFFDCFCE7)
private val SoftYellowBg = Color(0xFFE4E677)

private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)
private val DarkMaroonText = Color(0xFF881337)

private val PurpleIcon = Color(0xFF9333EA)
private val GreenIcon = Color(0xFF16A34A)
private val PinkIcon = Color(0xFFEC4899)

enum class ArticleCategoryType {
    SHOPPING, SECURITY, INVESTMENT
}

data class ArticleModel(
    val id: Int,
    val title: String,
    val summary: String,
    val categoryTag: String, // "HEMAT", "INVESTASI", "KEAMANAN"
    val readTime: String,
    val categoryType: ArticleCategoryType,
    val contentParagraphs: List<String>,
    val actionSteps: List<String>,
    val isFeatured: Boolean = false
)

// Global Article Collection
fun getAllArticles(): List<ArticleModel> {
    return listOf(
        ArticleModel(
            id = 0,
            title = "Membangun Dana Darurat dari Nol untuk Pemula",
            summary = "Panduan praktis menyiapkan dana cadangan minimal 3 hingga 6 bulan pengeluaran untuk keamanan finansial keluarga.",
            categoryTag = "HEMAT",
            readTime = "8 min baca",
            categoryType = ArticleCategoryType.SHOPPING,
            contentParagraphs = listOf(
                "Dana darurat adalah pondasi paling penting dalam perencanaan keuangan pribadi. Tanpa dana darurat yang memadai, setiap kejadian tak terduga seperti sakit atau kehabisan modal usaha bisa memaksa Anda berutang.",
                "Idealnya, seorang lajang disarankan memiliki dana darurat 3 kali pengeluaran bulanan, sedangkan keluarga dengan anak disarankan memiliki 6 hingga 12 kali pengeluaran."
            ),
            actionSteps = listOf(
                "Tentukan target dana darurat minimal 3x pengeluaran bulanan.",
                "Sisihkan 10% pendapatan bulanan di awal gajian.",
                "Simpan di rekening instrumen yang liquid (mudah dicairkan)."
            ),
            isFeatured = true
        ),
        ArticleModel(
            id = 1,
            title = "5 Cara Hemat Belanja Bulanan",
            summary = "Tips jitu memangkas pengeluaran dapur tanpa mengurangi kualitas konsumsi keluarga.",
            categoryTag = "HEMAT",
            readTime = "5 min baca",
            categoryType = ArticleCategoryType.SHOPPING,
            contentParagraphs = listOf(
                "Pengeluaran belanja bulanan sering menjadi kebocoran terbesar jika tidak direncanakan secara matang.",
                "Dengan menerapkan daftar belanja terstruktur, Anda bisa menghemat hingga 20% anggaran rumah tangga setiap bulan."
            ),
            actionSteps = listOf(
                "Buat daftar belanja kebutuhan sebelum pergi ke pasar/supermarket.",
                "Utamakan membeli bahan pokok dalam jumlah kemasan ekonomis.",
                "Hindari belanja saat lapar untuk mencegah impulsive buying."
            )
        ),
        ArticleModel(
            id = 2,
            title = "Waspada Penipuan Digital!",
            summary = "Cara mengenali link phising dan mengamankan akun perbankan dari kejahatan siber.",
            categoryTag = "KEAMANAN",
            readTime = "12 min baca",
            categoryType = ArticleCategoryType.SECURITY,
            contentParagraphs = listOf(
                "Kejahatan siber berbasis rekayasa sosial (social engineering) semakin marak menyasar pengguna aplikasi keuangan.",
                "Selalu jaga kerahasiaan data pribadi dan jangan pernah memberikan OTP atau PIN transaksi kepada siapapun."
            ),
            actionSteps = listOf(
                "Jangan pernah membagikan kode OTP atau PIN kepada siapapun.",
                "Periksa nama domain alamat URL sebelum login.",
                "Aktifkan Autentikasi Dua Faktor (2FA) pada seluruh aplikasi finansial."
            )
        ),
        ArticleModel(
            id = 3,
            title = "Mengenal Reksa Dana Campuran",
            summary = "Langkah pertama investasi cerdas dengan risiko terukur untuk pertumbuhan dana jangka menengah.",
            categoryTag = "INVESTASI",
            readTime = "7 min baca",
            categoryType = ArticleCategoryType.INVESTMENT,
            contentParagraphs = listOf(
                "Reksa dana campuran mengalokasikan dana ke dalam kombinasi saham dan obligasi untuk menyeimbangkan imbal hasil dan risiko.",
                "Sangat cocok bagi investor pemula yang menginginkan pertumbuhan kapital lebih optimal dibandingkan deposito."
            ),
            actionSteps = listOf(
                "Pahami alokasi portofolio campuran saham dan obligasi.",
                "Pilih Manajer Investasi (MI) yang terdaftar dan diawasi OJK.",
                "Lakukan investasi secara rutin tiap bulan (Dollar Cost Averaging)."
            )
        ),
        ArticleModel(
            id = 4,
            title = "Cara Hemat Belanja",
            summary = "Gunakan daftar belanja untuk menekan pengeluaran hingga 20%.",
            categoryTag = "HEMAT",
            readTime = "2 min baca",
            categoryType = ArticleCategoryType.SHOPPING,
            contentParagraphs = listOf(
                "Menulis daftar belanja adalah langkah paling efektif menghindari belanja impulsif.",
                "Fokuslah pada kebutuhan esensial dan manfaatkan diskon yang ada."
            ),
            actionSteps = listOf(
                "Tulis kebutuhan pokok sebelum berangkat belanja.",
                "Patuhi batasan anggaran yang sudah ditentukan."
            )
        ),
        ArticleModel(
            id = 5,
            title = "Atur Budget Makan Harian",
            summary = "Sisihkan batas harian agar pengeluaran jajan tetap terkendali.",
            categoryTag = "HEMAT",
            readTime = "3 min baca",
            categoryType = ArticleCategoryType.SHOPPING,
            contentParagraphs = listOf(
                "Biaya makan dan jajan harian jika dikumpulkan berjumlah cukup besar di akhir bulan.",
                "Menetapkan plafon harian membantu menjaga arus kas harian tetap seimbang."
            ),
            actionSteps = listOf(
                "Tetapkan kuota maksimal makan per hari.",
                "Bawa botol minum dan bekal dari rumah bila memungkinkan."
            )
        ),
        ArticleModel(
            id = 6,
            title = "Catat Pengeluaran Kecil",
            summary = "Transaksi receh sering tidak terasa, catat rutin setiap hari.",
            categoryTag = "HEMAT",
            readTime = "2 min baca",
            categoryType = ArticleCategoryType.SHOPPING,
            contentParagraphs = listOf(
                "Pengeluaran kecil seperti parkir, kopi, dan biaya transfer receh sering luput dari perhatian.",
                "Mencatat rutin seluruh transaksi kecil mencegah kebocoran halus anggaran bulanan."
            ),
            actionSteps = listOf(
                "Catat setiap pengeluaran receh seketika di CuanKu.",
                "Gunakan fitur Scan QR untuk mencatat struk belanja dengan cepat."
            )
        ),
        ArticleModel(
            id = 7,
            title = "Tips Pisahkan Kas Pribadi & Usaha UMKM",
            summary = "Hindari uang modal terpakai untuk konsumsi pribadi dengan manajemen rekening terpisah.",
            categoryTag = "INVESTASI",
            readTime = "6 min baca",
            categoryType = ArticleCategoryType.INVESTMENT,
            contentParagraphs = listOf(
                "Penyebab utama kegagalan UMKM adalah mencampurkan uang modal usaha dengan pengeluaran pribadi.",
                "Gunakan fitur switcher PRIBADI & USAHA di CuanKu untuk mencatat pembukuan secara independen."
            ),
            actionSteps = listOf(
                "Buat dua dompet/rekening terpisah untuk pribadi dan usaha.",
                "Gaji diri sendiri secara tetap bulanan dari keuntungan usaha.",
                "Gunakan pembukuan mode USAHA di CuanKu secara disiplin."
            )
        )
    )
}

// ---------------------------------------------------------------------------
// CONTAINER (LIST vs DETAIL READ SCREEN)
// ---------------------------------------------------------------------------
@Composable
fun TipsTrickContainerScreen(
    initialArticleId: Int? = null,
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {}
) {
    val allArticles = remember { getAllArticles() }
    var selectedArticle by remember {
        mutableStateOf<ArticleModel?>(
            initialArticleId?.let { id -> allArticles.find { it.id == id } }
        )
    }

    AnimatedContent(
        targetState = selectedArticle,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "TipsTrickAnimation"
    ) { article ->
        if (article != null) {
            TipsDetailScreen(
                article = article,
                onBack = { selectedArticle = null },
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi
            )
        } else {
            TipsTrickScreen(
                articles = allArticles,
                onBackToDashboard = onBackToDashboard,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = onNavigateToProfil,
                onArticleClick = { selectedArticle = it }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 1. MAIN LIST SCREEN: TIPS & TRICK
// ---------------------------------------------------------------------------
@Composable
fun TipsTrickScreen(
    articles: List<ArticleModel> = getAllArticles(),
    onBackToDashboard: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {},
    onNavigateToProfil: () -> Unit = {},
    onArticleClick: (ArticleModel) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterPill by remember { mutableStateOf("Terbaru") }
    var showAllArticles by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }

    val filterPillOptions = listOf("Terbaru", "Hemat", "Investasi", "Keamanan")

    val featuredArticle = articles.firstOrNull { it.isFeatured } ?: articles.first()

    // Filter Logic
    val filteredArticles = remember(searchQuery, selectedFilterPill, showAllArticles) {
        articles.filter { article ->
            val matchesSearch = article.title.contains(searchQuery, ignoreCase = true) ||
                    article.summary.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (selectedFilterPill) {
                "Hemat" -> article.categoryTag.equals("HEMAT", ignoreCase = true)
                "Investasi" -> article.categoryTag.equals("INVESTASI", ignoreCase = true)
                "Keamanan" -> article.categoryTag.equals("KEAMANAN", ignoreCase = true)
                else -> true
            }
            matchesSearch && matchesFilter
        }
    }

    val displayArticles = if (showAllArticles || searchQuery.isNotBlank() || selectedFilterPill != "Terbaru") {
        filteredArticles.filter { !it.isFeatured }
    } else {
        filteredArticles.filter { !it.isFeatured }.take(3)
    }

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
                TipsTopAppBar(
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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Titles
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Tips & Trick",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DarkGreyText
                    )
                    Text(
                        text = "Pelajari cara cerdas mengelola keuanganmu setiap hari.",
                        fontSize = 13.sp,
                        color = LightGreyText
                    )
                }

                // Interactive Search Bar
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Pink Magnifying Glass Icon
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 2.dp.toPx()
                            drawCircle(color = PinkPrimary, radius = w * 0.35f, center = Offset(w * 0.4f, h * 0.4f), style = Stroke(width = strokeW))
                            drawLine(color = PinkPrimary, start = Offset(w * 0.65f, h * 0.65f), end = Offset(w * 0.9f, h * 0.9f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            textStyle = TextStyle(fontSize = 13.sp, color = DarkGreyText, fontWeight = FontWeight.Medium),
                            singleLine = true,
                            cursorBrush = SolidColor(PinkPrimary),
                            modifier = Modifier.weight(1f),
                            decorationBox = { innerTextField ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (searchQuery.isEmpty()) {
                                        Text("Cari tips keuangan...", fontSize = 13.sp, color = Color(0xFFA1A1AA))
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        if (searchQuery.isNotEmpty()) {
                            Text(
                                text = "✕",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = LightGreyText,
                                modifier = Modifier.clickable { searchQuery = "" }
                            )
                        }
                    }
                }

                // Horizontal Filter Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filterPillOptions.forEach { filterName ->
                        val isSelected = filterName == selectedFilterPill
                        val bgColor = if (isSelected) DarkMagenta else Color.White
                        val textColor = if (isSelected) Color.White else DarkGreyText

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(bgColor)
                                .clickable { selectedFilterPill = filterName }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = filterName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }

                // Featured Card ("PILIHAN UTAMA")
                if (searchQuery.isBlank() && selectedFilterPill == "Terbaru") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clickable { onArticleClick(featuredArticle) },
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Artistic Background Canvas (Purple-Pink gradient + sprout illustration)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                val gradient = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF818CF8),
                                        Color(0xFF4C1D95),
                                        Color(0xFF1E1B4B)
                                    )
                                )
                                drawRect(brush = gradient)

                                // Soft bokeh circles
                                drawCircle(color = Color.White.copy(alpha = 0.15f), radius = w * 0.25f, center = Offset(w * 0.8f, h * 0.3f))
                                drawCircle(color = Color.White.copy(alpha = 0.1f), radius = w * 0.35f, center = Offset(w * 0.2f, h * 0.8f))

                                // Sprout Green Plant Illustration
                                val plantGreen = Color(0xFF4ADE80)
                                val stemPath = Path().apply {
                                    moveTo(w * 0.5f, h * 0.7f)
                                    quadraticTo(w * 0.48f, h * 0.45f, w * 0.5f, h * 0.25f)
                                }
                                drawPath(stemPath, plantGreen, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
                                // Left Leaf
                                val leftLeaf = Path().apply {
                                    moveTo(w * 0.5f, h * 0.4f)
                                    quadraticTo(w * 0.35f, h * 0.3f, w * 0.38f, h * 0.45f)
                                    quadraticTo(w * 0.45f, h * 0.5f, w * 0.5f, h * 0.4f)
                                }
                                drawPath(leftLeaf, plantGreen)
                                // Right Leaf
                                val rightLeaf = Path().apply {
                                    moveTo(w * 0.5f, h * 0.32f)
                                    quadraticTo(w * 0.65f, h * 0.22f, w * 0.62f, h * 0.37f)
                                    quadraticTo(w * 0.55f, h * 0.42f, w * 0.5f, h * 0.32f)
                                }
                                drawPath(rightLeaf, plantGreen)
                            }

                            // Dark overlay gradient at bottom
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.75f))
                                        )
                                    )
                            )

                            // Card Content
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.Bottom,
                                horizontalAlignment = Alignment.Start
                            ) {
                                // Badge "PILIHAN UTAMA"
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PinkPrimary)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "PILIHAN UTAMA",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = featuredArticle.title,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    lineHeight = 22.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Canvas(modifier = Modifier.size(12.dp)) {
                                        val w = size.width
                                        val h = size.height
                                        drawCircle(color = Color.White.copy(alpha = 0.9f), radius = w * 0.45f, style = Stroke(width = 1.5.dp.toPx()))
                                        drawLine(color = Color.White.copy(alpha = 0.9f), start = Offset(w * 0.5f, h * 0.5f), end = Offset(w * 0.5f, h * 0.25f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                                        drawLine(color = Color.White.copy(alpha = 0.9f), start = Offset(w * 0.5f, h * 0.5f), end = Offset(w * 0.75f, h * 0.5f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                                    }
                                    Text(
                                        text = featuredArticle.readTime,
                                        fontSize = 11.sp,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                }
                            }
                        }
                    }
                }

                // Educational Articles Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Artikel Edukasi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = if (showAllArticles) "TAMPILKAN RINGKAS" else "LIHAT SEMUA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PinkPrimary,
                        modifier = Modifier.clickable { showAllArticles = !showAllArticles }
                    )
                }

                // Article List Cards
                displayArticles.forEach { article ->
                    ArticleCardItem(
                        article = article,
                        onClick = { onArticleClick(article) }
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
            }
        }

        if (showNotifDialog) {
            DailyTipsNotifDialog(onDismiss = { showNotifDialog = false })
        }
    }
}

// ---------------------------------------------------------------------------
// ARTICLE CARD ITEM COMPONENT
// ---------------------------------------------------------------------------
@Composable
private fun ArticleCardItem(
    article: ArticleModel,
    onClick: () -> Unit
) {
    val (iconBg, iconColor) = when (article.categoryType) {
        ArticleCategoryType.SHOPPING -> Pair(PurpleBg, PurpleIcon)
        ArticleCategoryType.SECURITY -> Pair(GreenBg, GreenIcon)
        ArticleCategoryType.INVESTMENT -> Pair(PinkBg, PinkIcon)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Pastel Circle Icon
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
                            // Shopping Cart
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.15f, h * 0.35f), size = Size(w * 0.7f, h * 0.45f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.15f), size = Size(w * 0.36f, h * 0.4f), style = Stroke(width = strokeW))
                        }
                        ArticleCategoryType.SECURITY -> {
                            // Lock Shield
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
                            // Rising Trend Chart
                            drawLine(color = iconColor, start = Offset(w * 0.15f, h * 0.75f), end = Offset(w * 0.4f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = iconColor, start = Offset(w * 0.4f, h * 0.5f), end = Offset(w * 0.6f, h * 0.65f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = iconColor, start = Offset(w * 0.6f, h * 0.65f), end = Offset(w * 0.85f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = article.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = article.summary,
                    fontSize = 11.sp,
                    color = LightGreyText,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = article.categoryTag,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PinkPrimary
                    )
                    Text(
                        text = " • ${article.readTime}",
                        fontSize = 10.sp,
                        color = LightGreyText
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. ARTICLE READER DETAIL SCREEN: TIPS DETAIL
// ---------------------------------------------------------------------------
@Composable
fun TipsDetailScreen(
    article: ArticleModel,
    onBack: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit = {}
) {
    var isBookmarked by remember { mutableStateOf(false) }
    var bookmarkSnackbarMessage by remember { mutableStateOf<String?>(null) }
    val checkedSteps = remember { mutableStateListOf(false, false, false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFFFFFFF)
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
                    .verticalScroll(rememberScrollState())
            ) {
                // Detail Top App Bar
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
                            modifier = Modifier.clickable { onBack() }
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
                                text = "Tips & Trick",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue
                            )
                        }

                        // Bookmark Icon Toggle
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    isBookmarked = !isBookmarked
                                    bookmarkSnackbarMessage = if (isBookmarked) "Artikel disimpan" else "Artikel dihapus dari simpanan"
                                }
                                .padding(6.dp)
                        ) {
                            Canvas(modifier = Modifier.size(22.dp)) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(w * 0.2f, h * 0.1f)
                                    lineTo(w * 0.8f, h * 0.1f)
                                    lineTo(w * 0.8f, h * 0.9f)
                                    lineTo(w * 0.5f, h * 0.65f)
                                    lineTo(w * 0.2f, h * 0.9f)
                                    close()
                                }
                                if (isBookmarked) {
                                    drawPath(path, PinkPrimary)
                                } else {
                                    drawPath(path, LightGreyText, style = Stroke(width = 2.dp.toPx()))
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Header Banner Card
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PinkBg)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = article.categoryTag,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkMagenta
                                    )
                                }
                                Text(text = article.readTime, fontSize = 11.sp, color = LightGreyText)
                            }

                            Text(
                                text = article.title,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText,
                                lineHeight = 28.sp
                            )
                        }
                    }

                    // Content Paragraphs Card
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
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            article.contentParagraphs.forEach { para ->
                                Text(
                                    text = para,
                                    fontSize = 14.sp,
                                    color = DarkGreyText,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }

                    // Action Checklist Card ("Praktikkan Sekarang")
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
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Praktikkan Sekarang",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkGreyText
                            )

                            article.actionSteps.forEachIndexed { idx, stepText ->
                                val isChecked = checkedSteps.getOrElse(idx) { false }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (idx < checkedSteps.size) {
                                                checkedSteps[idx] = !checkedSteps[idx]
                                            }
                                        }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (isChecked) PinkPrimary else PinkBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isChecked) {
                                            Canvas(modifier = Modifier.size(12.dp)) {
                                                val w = size.width
                                                val h = size.height
                                                val path = Path().apply {
                                                    moveTo(w * 0.2f, h * 0.5f)
                                                    lineTo(w * 0.45f, h * 0.75f)
                                                    lineTo(w * 0.85f, h * 0.25f)
                                                }
                                                drawPath(path, Color.White, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                                            }
                                        } else {
                                            Text("${idx + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = DarkMaroonText)
                                        }
                                    }

                                    Text(
                                        text = stepText,
                                        fontSize = 13.sp,
                                        color = if (isChecked) LightGreyText else DarkGreyText,
                                        fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // CuanKu Call-To-Action Banner Card (#E4E677)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftYellowBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Langsung Terapkan di CuanKu!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF713F12),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Catat transaksi harianmu sekarang agar keuangan tetap sehat dan terkontrol.",
                                fontSize = 12.sp,
                                color = Color(0xFF854D0E),
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onNavigateToCatatTransaksi,
                                modifier = Modifier
                                    .fillMaxWidth(0.9f)
                                    .height(46.dp),
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                            ) {
                                Text("Mulai Catat Keuangan", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(28.dp))
                }
            }

            // Snackbar Notification
            if (bookmarkSnackbarMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 24.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1F2937),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .clickable { bookmarkSnackbarMessage = null }
                    ) {
                        Text(
                            text = bookmarkSnackbarMessage!!,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// HELPER APP BAR & BOTTOM BAR FOR TIPS TRICK
// ---------------------------------------------------------------------------
@Composable
private fun TipsTopAppBar(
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

@Composable
private fun DailyTipsNotifDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = Color.White, shadowElevation = 16.dp, modifier = Modifier.fillMaxWidth(0.92f)) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Pengingat Tips Harian 💡", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                HorizontalDivider(color = PinkBg)
                Text("Luangkan 5 menit setiap hari untuk membaca artikel tips finansial agar pengelolaan uang kamu semakin bijak!", fontSize = 13.sp, color = LightGreyText, textAlign = TextAlign.Center)
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                    Text("Siap!", color = Color.White, fontWeight = FontWeight.Bold)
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
fun TipsTrickScreenPreview() {
    TipsTrickScreen()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TipsDetailScreenPreview() {
    TipsDetailScreen(article = getAllArticles().first(), onBack = {})
}
