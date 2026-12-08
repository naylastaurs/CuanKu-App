package com.example.cuankudraft

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// Colors matching CuanKu palette
private val BrandBlue = Color(0xFF335C81)
private val PinkPrimary = Color(0xFFF25C93)
private val MagentaDark = Color(0xFFB81D5D)
private val DarkMagenta = Color(0xFF9D174D)

private val PinkBg = Color(0xFFFCE7F3)
private val LightPinkBorder = Color(0xFFF4A4C0)
private val DarkGreyText = Color(0xFF1F2937)
private val LightGreyText = Color(0xFF6B7280)

// ---------------------------------------------------------------------------
// UTILITY FOR BASE64 COMPRESSION & DECODING
// ---------------------------------------------------------------------------
fun uriToCompressedBase64(context: Context, uri: Uri): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        if (originalBitmap == null) return null

        val maxDim = 200
        val width = originalBitmap.width
        val height = originalBitmap.height
        val scale = Math.min(maxDim.toFloat() / width, maxDim.toFloat() / height)

        val scaledWidth = (width * scale).toInt().coerceAtLeast(1)
        val scaledHeight = (height * scale).toInt().coerceAtLeast(1)

        val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, scaledWidth, scaledHeight, true)

        val outputStream = ByteArrayOutputStream()
        resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
        val byteArray = outputStream.toByteArray()

        android.util.Base64.encodeToString(byteArray, android.util.Base64.NO_WRAP)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
fun rememberBitmapFromBase64(photoBase64: String?): ImageBitmap? {
    if (photoBase64.isNullOrBlank()) return null
    return remember(photoBase64) {
        try {
            val byteArray = android.util.Base64.decode(photoBase64, android.util.Base64.NO_WRAP)
            val bitmap = BitmapFactory.decodeByteArray(byteArray, 0, byteArray.size)
            bitmap?.asImageBitmap()
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

// ---------------------------------------------------------------------------
// CONTAINER SCREEN (MAIN PROFILE vs EDIT PROFILE vs CHANGE PASSWORD vs NOTIF vs HELP vs CS vs ABOUT)
// ---------------------------------------------------------------------------
@Composable
fun ProfilContainerScreen(
    fullName: String = "Nayla Siti Taurissa",
    username: String = "naylataurissa",
    nickname: String = "Nayla",
    email: String = "naylasititaurissa@gmail.com",
    profileImageUri: Uri? = null,
    photoBase64: String = "",
    onUpdateProfile: (String, String, String, String, Uri?) -> Unit = { _, _, _, _, _ -> },
    onUpdatePhotoBase64: (String) -> Unit = {},
    onLogout: () -> Unit = {},
    onNavigateToBeranda: () -> Unit = {},
    onNavigateToStatistik: () -> Unit = {},
    onNavigateToCatatTransaksi: () -> Unit = {},
    onNavigateToChatbot: () -> Unit = {}
) {
    var subScreen by remember { mutableStateOf("MAIN") } // "MAIN", "EDIT", "PASSWORD", "NOTIF", "HELP", "CUSTOMER_SERVICE", "ABOUT_APP"

    AnimatedContent(
        targetState = subScreen,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "ProfilAnimation"
    ) { screen ->
        when (screen) {
            "EDIT" -> EditProfilScreen(
                initialFullName = fullName,
                initialUsername = username,
                initialNickname = nickname,
                initialEmail = email,
                initialImageUri = profileImageUri,
                photoBase64 = photoBase64,
                onUpdatePhotoBase64 = onUpdatePhotoBase64,
                onBack = { subScreen = "MAIN" },
                onSave = { newFull, newUser, newNick, newEmail, newUri ->
                    onUpdateProfile(newFull, newUser, newNick, newEmail, newUri)
                    subScreen = "MAIN"
                },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
            "PASSWORD" -> UbahKataSandiScreen(
                onBack = { subScreen = "MAIN" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
            "NOTIF" -> PengaturanNotifikasiScreen(
                onBack = { subScreen = "MAIN" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
            "HELP" -> BantuanScreen(
                onBack = { subScreen = "MAIN" },
                onNavigateToCustomerService = { subScreen = "CUSTOMER_SERVICE" },
                onNavigateToAboutApp = { subScreen = "ABOUT_APP" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
            "CUSTOMER_SERVICE" -> CustomerServiceScreen(
                onBack = { subScreen = "HELP" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
            "ABOUT_APP" -> TentangAplikasiScreen(
                onBack = { subScreen = "HELP" },
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
            else -> ProfilMainScreen(
                fullName = fullName,
                username = username,
                email = email,
                profileImageUri = profileImageUri,
                photoBase64 = photoBase64,
                onNavigateToEdit = { subScreen = "EDIT" },
                onNavigateToPassword = { subScreen = "PASSWORD" },
                onNavigateToNotif = { subScreen = "NOTIF" },
                onNavigateToHelp = { subScreen = "HELP" },
                onLogout = onLogout,
                onNavigateToBeranda = onNavigateToBeranda,
                onNavigateToStatistik = onNavigateToStatistik,
                onNavigateToCatatTransaksi = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot
            )
        }
    }
}

// ---------------------------------------------------------------------------
// MAIN PROFILE SCREEN (`ProfilMainScreen`)
// ---------------------------------------------------------------------------
@Composable
fun ProfilMainScreen(
    fullName: String,
    username: String,
    email: String,
    profileImageUri: Uri?,
    photoBase64: String = "",
    onNavigateToEdit: () -> Unit,
    onNavigateToPassword: () -> Unit,
    onNavigateToNotif: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogout: () -> Unit,
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8), // Soft reddish white top
            Color(0xFFF7ECFC)  // Soft light purple bottom
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ProfilTopAppBar()
        },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Profile Avatar & Info Header
                val decodedBitmap = rememberBitmapFromBase64(photoBase64)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(PinkBg)
                            .border(3.dp, PinkPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (decodedBitmap != null) {
                            Image(
                                bitmap = decodedBitmap,
                                contentDescription = "Foto Profil",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.mascot_welcome_3),
                                contentDescription = "Profile Avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    Text(
                        text = fullName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )

                    Text(
                        text = "@$username",
                        fontSize = 13.sp,
                        color = LightGreyText
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Menu Cards List
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProfilMenuCard(
                        title = "Edit Profil",
                        subtitle = "Ubah foto, username, nickname, dan email",
                        iconType = ProfilMenuIcon.EDIT,
                        onClick = onNavigateToEdit
                    )
                    ProfilMenuCard(
                        title = "Ubah Kata Sandi",
                        subtitle = "Perbarui keamanan kata sandi akun",
                        iconType = ProfilMenuIcon.PASSWORD,
                        onClick = onNavigateToPassword
                    )
                    ProfilMenuCard(
                        title = "Pengaturan Notifikasi",
                        subtitle = "Atur pengingat pencatatan & GPS Ingat Cuan",
                        iconType = ProfilMenuIcon.NOTIF,
                        onClick = onNavigateToNotif
                    )
                    ProfilMenuCard(
                        title = "Pusat Bantuan",
                        subtitle = "Customer service & info aplikasi CuanKu",
                        iconType = ProfilMenuIcon.HELP,
                        onClick = onNavigateToHelp
                    )
                    ProfilMenuCard(
                        title = "Keluar Akun",
                        subtitle = "Sesi aktif akan berakhir",
                        iconType = ProfilMenuIcon.LOGOUT,
                        isDestructive = true,
                        onClick = { showLogoutDialog = true }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showLogoutDialog) {
        KeluarDialog(
            onDismiss = { showLogoutDialog = false },
            onConfirmLogout = onLogout
        )
    }
}

// ---------------------------------------------------------------------------
// SUB-PAGE 1: EDIT PROFIL (`EditProfilScreen`)
// ---------------------------------------------------------------------------
@Composable
fun EditProfilScreen(
    initialFullName: String,
    initialUsername: String,
    initialNickname: String,
    initialEmail: String,
    initialImageUri: Uri?,
    photoBase64: String = "",
    onUpdatePhotoBase64: (String) -> Unit = {},
    onBack: () -> Unit,
    onSave: (String, String, String, String, Uri?) -> Unit,
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isUploadingPhoto by remember { mutableStateOf(false) }

    val decodedBitmap = rememberBitmapFromBase64(photoBase64)

    var fullNameInput by remember { mutableStateOf(initialFullName) }
    var usernameInput by remember { mutableStateOf(initialUsername) }
    var nicknameInput by remember { mutableStateOf(initialNickname) }
    var emailInput by remember { mutableStateOf(initialEmail) }
    var imageUri by remember { mutableStateOf(initialImageUri) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            imageUri = uri
            isUploadingPhoto = true
            scope.launch(Dispatchers.IO) {
                val base64 = uriToCompressedBase64(context, uri)
                withContext(Dispatchers.Main) {
                    isUploadingPhoto = false
                    if (!base64.isNullOrBlank()) {
                        onUpdatePhotoBase64(base64)
                        Toast.makeText(context, "Foto profil berhasil disimpan", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Gagal mengompres foto profil", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ProfilSubTopAppBar(title = "Profil", onBackClick = onBack)
        },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Profile Picture with Camera Badge
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .clickable {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(PinkBg)
                            .border(3.dp, PinkPrimary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isUploadingPhoto) {
                            CircularProgressIndicator(color = PinkPrimary, modifier = Modifier.size(36.dp))
                        } else if (decodedBitmap != null) {
                            Image(
                                bitmap = decodedBitmap,
                                contentDescription = "Avatar Edit",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.mascot_welcome_3),
                                contentDescription = "Avatar Edit",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    // Camera Icon Button
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PinkPrimary)
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(16.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 1.8.dp.toPx()
                            drawRoundRect(color = Color.White, topLeft = Offset(w * 0.1f, h * 0.3f), size = Size(w * 0.8f, h * 0.55f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            drawCircle(color = Color.White, radius = w * 0.2f, center = Offset(w * 0.5f, h * 0.57f), style = Stroke(width = strokeW))
                            drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(w * 0.75f, h * 0.42f))
                        }
                    }
                }

                Text(
                    text = fullNameInput,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText
                )

                Text(
                    text = "@$usernameInput",
                    fontSize = 13.sp,
                    color = LightGreyText
                )

                // Account Information Card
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
                        Text(
                            text = "Informasi Akun",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText
                        )

                        EditProfileField(
                            label = "USERNAME",
                            value = usernameInput,
                            onValueChange = { usernameInput = it },
                            isUsername = true
                        )

                        EditProfileField(
                            label = "NICKNAME",
                            value = nicknameInput,
                            onValueChange = { nicknameInput = it }
                        )

                        EditProfileField(
                            label = "EMAIL",
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            isEmail = true
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Button "Simpan Perubahan"
                Button(
                    onClick = {
                        onSave(fullNameInput, usernameInput, nicknameInput, emailInput, imageUri)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Simpan Perubahan",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun EditProfileField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    isUsername: Boolean = false,
    isEmail: Boolean = false
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = LightGreyText,
            letterSpacing = 0.5.sp
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFF8FA))
                .border(1.dp, LightPinkBorder, CircleShape)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isUsername) {
                    Text("@", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = LightGreyText)
                    Spacer(modifier = Modifier.width(4.dp))
                } else if (isEmail) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 1.8.dp.toPx()
                        drawRoundRect(color = LightGreyText, topLeft = Offset(0f, h * 0.2f), size = Size(w, h * 0.6f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        val path = Path().apply {
                            moveTo(0f, h * 0.2f)
                            lineTo(w * 0.5f, h * 0.6f)
                            lineTo(w, h * 0.2f)
                        }
                        drawPath(path, LightGreyText, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 1.8.dp.toPx()
                        drawCircle(color = LightGreyText, radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.35f), style = Stroke(width = strokeW))
                        drawArc(color = LightGreyText, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.15f, h * 0.5f), size = Size(w * 0.7f, h * 0.4f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(fontSize = 14.sp, color = DarkGreyText, fontWeight = FontWeight.Medium),
                    singleLine = true,
                    cursorBrush = SolidColor(PinkPrimary),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SUB-PAGE 2: UBAH KATA SANDI (`UbahKataSandiScreen`)
// ---------------------------------------------------------------------------
@Composable
fun UbahKataSandiScreen(
    onBack: () -> Unit,
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isCurrentVisible by remember { mutableStateOf(false) }
    var isNewVisible by remember { mutableStateOf(false) }
    var isConfirmVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            ProfilSubTopAppBar(title = "Profil", onBackClick = onBack)
        },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Ubah Kata Sandi",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = "Pastikan kata sandi baru Anda kuat dan sulit ditebak untuk keamanan akun.",
                        fontSize = 12.sp,
                        color = LightGreyText,
                        textAlign = TextAlign.Center,
                        lineHeight = 16.sp
                    )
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
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProfilePasswordInput(
                            placeholder = "Kata sandi saat ini",
                            value = currentPassword,
                            onValueChange = { currentPassword = it },
                            isVisible = isCurrentVisible,
                            onToggleVisibility = { isCurrentVisible = !isCurrentVisible }
                        )

                        ProfilePasswordInput(
                            placeholder = "Kata sandi baru",
                            value = newPassword,
                            onValueChange = { newPassword = it },
                            isVisible = isNewVisible,
                            onToggleVisibility = { isNewVisible = !isNewVisible }
                        )

                        ProfilePasswordInput(
                            placeholder = "Konfirmasi kata sandi baru",
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            isVisible = isConfirmVisible,
                            onToggleVisibility = { isConfirmVisible = !isConfirmVisible }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE0F2FE))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0284C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("i", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(
                                text = "Gunakan minimal 8 karakter dengan kombinasi huruf besar, kecil, dan angka.",
                                fontSize = 11.sp,
                                color = Color(0xFF0369A1),
                                lineHeight = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(text = errorMessage!!, color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        if (newPassword.length < 8) {
                            errorMessage = "Kata sandi baru minimal 8 karakter."
                        } else if (newPassword != confirmPassword) {
                            errorMessage = "Konfirmasi kata sandi tidak cocok."
                        } else {
                            errorMessage = null
                            showSuccessDialog = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(
                        text = "Ubah Kata Sandi",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (showSuccessDialog) {
        Dialog(onDismissRequest = {
            showSuccessDialog = false
            onBack()
        }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 16.dp,
                modifier = Modifier.fillMaxWidth(0.9f)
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
                        text = "Kata sandi berhasil diperbarui!",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                    ) {
                        Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfilePasswordInput(
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    isVisible: Boolean,
    onToggleVisibility: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(CircleShape)
            .background(Color(0xFFFFF8FA))
            .border(1.dp, LightPinkBorder, CircleShape)
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(fontSize = 14.sp, color = DarkGreyText, fontWeight = FontWeight.Medium),
                singleLine = true,
                visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
                cursorBrush = SolidColor(PinkPrimary),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isEmpty()) {
                            Text(placeholder, fontSize = 14.sp, color = Color(0xFFD4A5B5))
                        }
                        innerTextField()
                    }
                }
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { onToggleVisibility() }
                    .padding(4.dp)
            ) {
                Canvas(modifier = Modifier.size(18.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 1.8.dp.toPx()
                    val eyeColor = LightGreyText

                    val eyePath = Path().apply {
                        moveTo(w * 0.1f, h * 0.5f)
                        quadraticTo(w * 0.5f, h * 0.15f, w * 0.9f, h * 0.5f)
                        quadraticTo(w * 0.5f, h * 0.85f, w * 0.1f, h * 0.5f)
                    }
                    drawPath(path = eyePath, color = eyeColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                    drawCircle(color = eyeColor, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.5f))
                    if (!isVisible) {
                        drawLine(color = eyeColor, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SUB-PAGE 3: PENGATURAN NOTIFIKASI (`PengaturanNotifikasiScreen`)
// ---------------------------------------------------------------------------
@Composable
fun PengaturanNotifikasiScreen(
    onBack: () -> Unit,
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    var pencatatanHarianOn by remember { mutableStateOf(true) }
    var edukasiKeuanganOn by remember { mutableStateOf(true) }
    var gpsIngatCuanOn by remember { mutableStateOf(true) }

    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { ProfilSubTopAppBar(title = "Profil", onBackClick = onBack) },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Pengaturan Notifikasi",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = "Sesuaikan dengan keinginan notifikasi Anda.",
                        fontSize = 13.sp,
                        color = LightGreyText
                    )
                }

                // 1. Pencatatan Harian
                NotificationToggleCard(
                    title = "Pencatatan Harian",
                    subtitle = "Catat pengeluaran setiap jam 8 malam.",
                    iconType = NotifIconType.BELL,
                    isOn = pencatatanHarianOn,
                    activeBg = Color(0xFFE4E677),
                    activeSwitchColor = PinkPrimary,
                    onToggle = {
                        pencatatanHarianOn = it
                        snackbarMessage = if (it) "Notifikasi Pencatatan Harian diaktifkan" else "Notifikasi Pencatatan Harian dimatikan"
                    }
                )

                // 2. Edukasi Keuangan
                NotificationToggleCard(
                    title = "Edukasi Keuangan",
                    subtitle = "Tips harian cara mengelola keuangan",
                    iconType = NotifIconType.HAT,
                    isOn = edukasiKeuanganOn,
                    activeBg = Color(0xFFC5CEE6),
                    activeSwitchColor = Color(0xFF9D174D),
                    onToggle = {
                        edukasiKeuanganOn = it
                        snackbarMessage = if (it) "Notifikasi Edukasi Keuangan diaktifkan" else "Notifikasi Edukasi Keuangan dimatikan"
                    }
                )

                // 3. GPS "Ingat Cuan"
                NotificationToggleCard(
                    title = "GPS \"Ingat Cuan\"",
                    subtitle = "Pengingat saat berada di area ramai belanja",
                    iconType = NotifIconType.GPS,
                    isOn = gpsIngatCuanOn,
                    activeBg = Color(0xFFE5C5F2),
                    activeSwitchColor = Color(0xFF1E3A5F),
                    onToggle = {
                        gpsIngatCuanOn = it
                        snackbarMessage = if (it) "GPS Ingat Cuan diaktifkan" else "GPS Ingat Cuan dimatikan"
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Snackbar Notification
            if (snackbarMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 20.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1F2937),
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .clickable { snackbarMessage = null }
                    ) {
                        Text(
                            text = snackbarMessage!!,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }
    }
}

private enum class NotifIconType { BELL, HAT, GPS }

@Composable
private fun NotificationToggleCard(
    title: String,
    subtitle: String,
    iconType: NotifIconType,
    isOn: Boolean,
    activeBg: Color,
    activeSwitchColor: Color,
    onToggle: (Boolean) -> Unit
) {
    val cardBg = if (isOn) activeBg else Color.White

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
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
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.8f)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()
                        val iconColor = Color(0xFF881337)

                        when (iconType) {
                            NotifIconType.BELL -> {
                                val path = Path().apply {
                                    moveTo(w * 0.5f, h * 0.15f)
                                    cubicTo(w * 0.3f, h * 0.15f, w * 0.2f, h * 0.35f, w * 0.2f, h * 0.55f)
                                    lineTo(w * 0.15f, h * 0.72f)
                                    lineTo(w * 0.85f, h * 0.72f)
                                    lineTo(w * 0.8f, h * 0.55f)
                                    cubicTo(w * 0.8f, h * 0.35f, w * 0.7f, h * 0.15f, w * 0.5f, h * 0.15f)
                                    close()
                                }
                                drawPath(path, iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            }
                            NotifIconType.HAT -> {
                                val path = Path().apply {
                                    moveTo(w * 0.5f, h * 0.2f)
                                    lineTo(w * 0.85f, h * 0.4f)
                                    lineTo(w * 0.5f, h * 0.6f)
                                    lineTo(w * 0.15f, h * 0.4f)
                                    close()
                                }
                                drawPath(path, iconColor, style = Stroke(width = strokeW))
                            }
                            NotifIconType.GPS -> {
                                drawCircle(color = iconColor, radius = w * 0.35f, center = Offset(w * 0.5f, h * 0.4f), style = Stroke(width = strokeW))
                                drawCircle(color = iconColor, radius = w * 0.12f, center = Offset(w * 0.5f, h * 0.4f))
                            }
                        }
                    }
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGreyText
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = if (isOn) DarkGreyText.copy(alpha = 0.8f) else LightGreyText
                    )
                }
            }

            Switch(
                checked = isOn,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = activeSwitchColor,
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color(0xFFE5E7EB)
                )
            )
        }
    }
}

// ---------------------------------------------------------------------------
// SUB-PAGE 4: PUSAT BANTUAN (`BantuanScreen`)
// ---------------------------------------------------------------------------
@Composable
fun BantuanScreen(
    onBack: () -> Unit,
    onNavigateToCustomerService: () -> Unit = {},
    onNavigateToAboutApp: () -> Unit = {},
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    val bannerGradient = Brush.horizontalGradient(
        colors = listOf(
            Color(0xFFF25C93),
            Color(0xFFD884E8)
        )
    )

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { ProfilSubTopAppBar(title = "Profil", onBackClick = onBack) },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Spacer(modifier = Modifier.height(8.dp))

                // Help Banner Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(bannerGradient)
                            .padding(20.dp)
                    ) {
                        // Watermark Headset Icon
                        Canvas(modifier = Modifier.size(80.dp).align(Alignment.TopEnd).offset(x = 10.dp, y = (-10).dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 4.dp.toPx()
                            drawArc(color = Color.White.copy(alpha = 0.25f), startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(0f, 0f), size = Size(w, h), style = Stroke(width = strokeW))
                        }

                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Ada yang bisa dibantu?",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Temukan jawaban dan\nhubungi kami.",
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.9f),
                                lineHeight = 18.sp
                            )
                        }
                    }
                }

                // Customer Service Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToCustomerService() },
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
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF3E8FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(20.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val strokeW = 2.dp.toPx()
                                    drawRoundRect(color = Color(0xFF7C3AED), topLeft = Offset(0f, 0f), size = Size(w, h * 0.8f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                                }
                            }

                            Column {
                                Text("Hubungi Customer Service", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                                Text("Atur pengingat tagihan dan laporan", fontSize = 11.sp, color = LightGreyText)
                            }
                        }

                        Canvas(modifier = Modifier.size(14.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 2.dp.toPx()
                            drawLine(color = LightGreyText, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = LightGreyText, start = Offset(w * 0.3f, h * 0.8f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }
                    }
                }

                // About App Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToAboutApp() },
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
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFE0F2FE)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("i", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                            }

                            Column {
                                Text("Tentang Aplikasi", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                                Text("Cuanku", fontSize = 11.sp, color = LightGreyText)
                            }
                        }

                        Canvas(modifier = Modifier.size(14.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 2.dp.toPx()
                            drawLine(color = LightGreyText, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            drawLine(color = LightGreyText, start = Offset(w * 0.3f, h * 0.8f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SUB-PAGE 5: HUBUNGI CUSTOMER SERVICE (`CustomerServiceScreen`)
// ---------------------------------------------------------------------------
@Composable
fun CustomerServiceScreen(
    onBack: () -> Unit,
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    val context = LocalContext.current
    var showWhatsappDialog by remember { mutableStateOf(false) }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    fun openWhatsApp() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/6282178252703?text=Halo%20Tim%20CuanKu,%20saya%20butuh%20bantuan"))
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            showWhatsappDialog = true
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { ProfilSubTopAppBar(title = "Bantuan", onBackClick = onBack) },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Large CS Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Cooby Mascot Avatar with Chat Badge
                        Box(contentAlignment = Alignment.BottomEnd) {
                            Image(
                                painter = painterResource(id = R.drawable.mascot_welcome_3),
                                contentDescription = "Cooby CS",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(150.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DarkMagenta),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("💬", fontSize = 16.sp)
                            }
                        }

                        Text(
                            text = "Kami siap\nmembantu",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGreyText,
                            textAlign = TextAlign.Center,
                            lineHeight = 30.sp
                        )

                        Text(
                            text = "Hubungkan dengan tim bantuan kami secara instan di WhatsApp untuk bantuan personal.",
                            fontSize = 13.sp,
                            color = LightGreyText,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )

                        // Response Time Badge
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0xFFF3E8FF))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("🕒", fontSize = 12.sp)
                            Text("Waktu respon tipikal: < 5 menit", fontSize = 11.sp, color = Color(0xFF7C3AED), fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Button "Chat di WhatsApp"
                        Button(
                            onClick = { openWhatsApp() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = DarkMagenta),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Canvas(modifier = Modifier.size(16.dp)) {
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
                                Text("Chat di WhatsApp", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        if (showWhatsappDialog) {
            Dialog(onDismissRequest = { showWhatsappDialog = false }) {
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
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Customer Service CuanKu", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkGreyText)
                        HorizontalDivider(color = PinkBg)
                        Text("Nomor WhatsApp CS: +62 821-7825-2703\n\nPesan: \"Halo Tim CuanKu, saya butuh bantuan\"", fontSize = 13.sp, color = DarkGreyText, textAlign = TextAlign.Center, lineHeight = 18.sp)
                        Button(onClick = { showWhatsappDialog = false }, modifier = Modifier.fillMaxWidth().height(46.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)) {
                            Text("Tutup", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SUB-PAGE 6: TENTANG APLIKASI (`TentangAplikasiScreen`)
// ---------------------------------------------------------------------------
@Composable
fun TentangAplikasiScreen(
    onBack: () -> Unit,
    onNavigateToBeranda: () -> Unit,
    onNavigateToStatistik: () -> Unit,
    onNavigateToCatatTransaksi: () -> Unit,
    onNavigateToChatbot: () -> Unit
) {
    val iconGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFD9468F),
            Color(0xFFB83280)
        )
    )

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFF7ECFC)
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { ProfilSubTopAppBar(title = "Bantuan", onBackClick = onBack) },
        bottomBar = {
            CuanKuBottomBar(
                activeTab = 3,
                onNavigateToDashboard = onNavigateToBeranda,
                onNavigateToLaporan = onNavigateToStatistik,
                onNavigateToCatat = onNavigateToCatatTransaksi,
                onNavigateToChatbot = onNavigateToChatbot,
                onNavigateToProfil = { }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradient)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // App Icon Box
                Box(contentAlignment = Alignment.TopEnd) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(iconGradient),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(48.dp)) {
                            val w = size.width
                            val h = size.height
                            drawRoundRect(color = Color.White, cornerRadius = CornerRadius(w * 0.28f), size = size)
                            drawRoundRect(color = Color(0xFFD9468F), topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = w * 0.1f))
                            drawCircle(color = Color(0xFFD9468F), radius = w * 0.08f, center = Offset(w * 0.6f, h * 0.5f))
                        }
                    }

                    // Sparkle Badge
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .offset(x = 6.dp, y = (-6).dp)
                            .clip(CircleShape)
                            .background(Color(0xFF38BDF8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("✨", fontSize = 12.sp)
                    }
                }

                Text(
                    text = "CuanKu",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkGreyText
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(PinkBg)
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Text("v1.2.0", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PinkPrimary)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Description Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Text(
                        text = "CuanKu adalah asisten keuangan pribadi untuk membantu mencatat pengeluaran dan menabung dengan cerdas. Kelola finansialmu dengan gaya yang lebih ceria.",
                        fontSize = 13.sp,
                        color = DarkGreyText,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ---------------------------------------------------------------------------
// DIALOG KELUAR AKUN (IMAGE 3)
// ---------------------------------------------------------------------------
@Composable
fun KeluarDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top pink circle with logout icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PinkBg),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.5.dp.toPx()
                        drawRoundRect(color = PinkPrimary, topLeft = Offset(0f, h * 0.15f), size = Size(w * 0.6f, h * 0.7f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                        drawLine(color = PinkPrimary, start = Offset(w * 0.45f, h * 0.5f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkPrimary, start = Offset(w * 0.75f, h * 0.25f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkPrimary, start = Offset(w * 0.75f, h * 0.75f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                }

                Text(
                    text = "Keluar dari Sesi?",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkGreyText
                )

                Text(
                    text = "Apakah Anda yakin ingin keluar? Anda harus masuk kembali untuk mengakses data Anda.",
                    fontSize = 12.sp,
                    color = LightGreyText,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Button "Ya, Keluar"
                Button(
                    onClick = {
                        onDismiss()
                        onConfirmLogout()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = MagentaDark)
                ) {
                    Text(text = "Ya, Keluar", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                // Button "Batal"
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, MagentaDark, CircleShape),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                ) {
                    Text(text = "Batal", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MagentaDark)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// MENU CARD ITEM COMPONENT
// ---------------------------------------------------------------------------
private enum class ProfilMenuIcon { EDIT, PASSWORD, NOTIF, HELP, LOGOUT }

@Composable
private fun ProfilMenuCard(
    title: String,
    subtitle: String,
    iconType: ProfilMenuIcon,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val iconBg = if (isDestructive) Color(0xFFFFF1F2) else when (iconType) {
        ProfilMenuIcon.EDIT -> PinkBg
        ProfilMenuIcon.PASSWORD -> Color(0xFFE0F2FE)
        ProfilMenuIcon.NOTIF -> Color(0xFFFEF9C3)
        ProfilMenuIcon.HELP -> Color(0xFFF3E8FF)
        else -> PinkBg
    }

    val iconColor = if (isDestructive) PinkPrimary else when (iconType) {
        ProfilMenuIcon.EDIT -> PinkPrimary
        ProfilMenuIcon.PASSWORD -> Color(0xFF0284C7)
        ProfilMenuIcon.NOTIF -> Color(0xFFCA8A04)
        ProfilMenuIcon.HELP -> Color(0xFF7C3AED)
        else -> PinkPrimary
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
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()

                        when (iconType) {
                            ProfilMenuIcon.EDIT -> {
                                drawCircle(color = iconColor, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.3f), style = Stroke(width = strokeW))
                                drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.2f, h * 0.55f), size = Size(w * 0.6f, h * 0.35f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            }
                            ProfilMenuIcon.PASSWORD -> {
                                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.45f), size = Size(w * 0.6f, h * 0.45f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                                drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.2f), size = Size(w * 0.36f, h * 0.4f), style = Stroke(width = strokeW))
                            }
                            ProfilMenuIcon.NOTIF -> {
                                val path = Path().apply {
                                    moveTo(w * 0.5f, h * 0.15f)
                                    cubicTo(w * 0.3f, h * 0.15f, w * 0.2f, h * 0.35f, w * 0.2f, h * 0.55f)
                                    lineTo(w * 0.15f, h * 0.72f)
                                    lineTo(w * 0.85f, h * 0.72f)
                                    lineTo(w * 0.8f, h * 0.55f)
                                    cubicTo(w * 0.8f, h * 0.35f, w * 0.7f, h * 0.15f, w * 0.5f, h * 0.15f)
                                    close()
                                }
                                drawPath(path, iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            }
                            ProfilMenuIcon.HELP -> {
                                drawCircle(color = iconColor, radius = w * 0.35f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = strokeW))
                                drawLine(color = iconColor, start = Offset(w * 0.5f, h * 0.45f), end = Offset(w * 0.5f, h * 0.75f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawCircle(color = iconColor, radius = strokeW * 0.8f, center = Offset(w * 0.5f, h * 0.28f))
                            }
                            ProfilMenuIcon.LOGOUT -> {
                                drawRoundRect(color = iconColor, topLeft = Offset(0f, h * 0.15f), size = Size(w * 0.6f, h * 0.7f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                drawLine(color = iconColor, start = Offset(w * 0.45f, h * 0.5f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = iconColor, start = Offset(w * 0.75f, h * 0.25f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(color = iconColor, start = Offset(w * 0.75f, h * 0.75f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }
                    }
                }

                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDestructive) PinkPrimary else DarkGreyText
                    )
                    Text(
                        text = subtitle,
                        fontSize = 11.sp,
                        color = LightGreyText
                    )
                }
            }

            Canvas(modifier = Modifier.size(14.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.dp.toPx()
                drawLine(color = LightGreyText, start = Offset(w * 0.3f, h * 0.2f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = LightGreyText, start = Offset(w * 0.3f, h * 0.8f), end = Offset(w * 0.7f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// HELPER TOP APP BARS FOR PROFIL
// ---------------------------------------------------------------------------
@Composable
private fun ProfilTopAppBar() {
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
            Text(
                text = "Profil",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkGreyText
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    drawRoundRect(color = BrandBlue, cornerRadius = CornerRadius(w * 0.28f), size = size)
                    drawRoundRect(color = Color.White, topLeft = Offset(w * 0.25f, h * 0.25f), size = Size(w * 0.5f, h * 0.5f), cornerRadius = CornerRadius(w * 0.12f), style = Stroke(width = w * 0.1f))
                    drawCircle(color = Color.White, radius = w * 0.08f, center = Offset(w * 0.6f, h * 0.5f))
                }
                Text("CuanKu", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BrandBlue)
            }
        }
    }
}

@Composable
private fun ProfilSubTopAppBar(
    title: String,
    onBackClick: () -> Unit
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
        }
    }
}

// ---------------------------------------------------------------------------
// PREVIEWS
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfilMainScreenPreview() {
    ProfilMainScreen(
        fullName = "Nayla Siti Taurissa",
        username = "naylataurissa",
        email = "naylasititaurissa@gmail.com",
        profileImageUri = null,
        onNavigateToEdit = {},
        onNavigateToPassword = {},
        onNavigateToNotif = {},
        onNavigateToHelp = {},
        onLogout = {},
        onNavigateToBeranda = {},
        onNavigateToStatistik = {},
        onNavigateToCatatTransaksi = {},
        onNavigateToChatbot = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PengaturanNotifikasiScreenPreview() {
    PengaturanNotifikasiScreen(
        onBack = {},
        onNavigateToBeranda = {},
        onNavigateToStatistik = {},
        onNavigateToCatatTransaksi = {},
        onNavigateToChatbot = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BantuanScreenPreview() {
    BantuanScreen(
        onBack = {},
        onNavigateToCustomerService = {},
        onNavigateToAboutApp = {},
        onNavigateToBeranda = {},
        onNavigateToStatistik = {},
        onNavigateToCatatTransaksi = {},
        onNavigateToChatbot = {}
    )
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun TentangAplikasiScreenPreview() {
    TentangAplikasiScreen(
        onBack = {},
        onNavigateToBeranda = {},
        onNavigateToStatistik = {},
        onNavigateToCatatTransaksi = {},
        onNavigateToChatbot = {}
    )
}
