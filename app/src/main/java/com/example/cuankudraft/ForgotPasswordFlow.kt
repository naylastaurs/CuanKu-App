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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

// Colors
private val BrandBlue = Color(0xFF335C81)
private val PinkPrimary = Color(0xFFF25C93)
private val PinkDarkText = Color(0xFFC02678)
private val TextGrey = Color(0xFF6B5E62)
private val TextDark = Color(0xFF4A3E42)
private val GreenSuccess = Color(0xFF16A34A)

private val FieldBg = Color(0xFFFDF2F5)
private val FieldBorder = Color(0xFFFDE8F0)

// ---------------------------------------------------------------------------
// FORGOT PASSWORD FLOW CONTAINER (SCREEN 1 -> SCREEN 2 -> SCREEN 3)
// ---------------------------------------------------------------------------
@Composable
fun ForgotPasswordFlow(
    onBackToLogin: () -> Unit = {},
    onResetPasswordSuccess: () -> Unit = {}
) {
    var currentStep by remember { mutableIntStateOf(1) } // 1: Email, 2: OTP, 3: New Password
    var emailInput by remember { mutableStateOf("") }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8), // Soft reddish white top
            Color(0xFFFBFBE6), // Soft yellowish cream aura
            Color(0xFFF7ECFC)  // Soft light purple-pink bottom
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
                label = "StepAnimation"
            ) { step ->
                when (step) {
                    1 -> LupaKataSandiScreen(
                        email = emailInput,
                        onEmailChange = { emailInput = it },
                        onNext = { currentStep = 2 },
                        onBackToLogin = onBackToLogin
                    )
                    2 -> VerifikasiKodeScreen(
                        email = emailInput.ifBlank { "yourname@email.com" },
                        onBack = { currentStep = 1 },
                        onNext = { currentStep = 3 }
                    )
                    3 -> BuatKataSandiBaruScreen(
                        onSuccess = onResetPasswordSuccess
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SCREEN 1: LUPA KATA SANDI (EMAIL INPUT)
// ---------------------------------------------------------------------------
@Composable
fun LupaKataSandiScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    onNext: () -> Unit,
    onBackToLogin: () -> Unit
) {
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(36.dp))

        // Title 2 lines: "Lupa Kata\nSandi?"
        Text(
            text = "Lupa Kata\nSandi?",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = BrandBlue,
            textAlign = TextAlign.Center,
            lineHeight = 44.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        // Main White Card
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
                // Email Field
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Email",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(CircleShape)
                            .background(FieldBg)
                            .border(1.dp, FieldBorder, CircleShape)
                            .padding(horizontal = 18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Envelope Icon
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val w = size.width
                                val h = size.height
                                val strokeW = 2.dp.toPx()
                                val iconColor = Color(0xFFC48B9F)

                                drawRoundRect(color = iconColor, topLeft = Offset(w * 0.1f, h * 0.25f), size = Size(w * 0.8f, h * 0.5f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                                val path = Path().apply {
                                    moveTo(w * 0.1f, h * 0.25f)
                                    lineTo(w * 0.5f, h * 0.55f)
                                    lineTo(w * 0.9f, h * 0.25f)
                                }
                                drawPath(path = path, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            BasicTextField(
                                value = email,
                                onValueChange = {
                                    onEmailChange(it)
                                    errorMessage = null
                                },
                                textStyle = TextStyle(fontSize = 14.sp, color = TextDark, fontWeight = FontWeight.Medium),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                cursorBrush = SolidColor(PinkPrimary),
                                modifier = Modifier.weight(1f),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (email.isEmpty()) {
                                            Text(text = "yourname@email.com", fontSize = 14.sp, color = Color(0xFFD4A5B5))
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Tombol "Kirim Kode"
                Button(
                    onClick = {
                        if (email.isBlank()) {
                            errorMessage = "Silakan masukkan email Anda."
                        } else {
                            onNext()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(text = "Kirim Kode", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Link "<- Kembali ke masuk"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onBackToLogin() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Canvas(modifier = Modifier.size(16.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.dp.toPx()
                        drawLine(color = PinkDarkText, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkDarkText, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                        drawLine(color = PinkDarkText, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Kembali ke masuk",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PinkDarkText
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// SCREEN 2: VERIFIKASI KODE OTP 6 DIGIT
// ---------------------------------------------------------------------------
@Composable
fun VerifikasiKodeScreen(
    email: String,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    var otpCode by remember { mutableStateOf("") }
    var resendNotification by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        // Top-left Back Circle Button
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onBack() }
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(20.dp)) {
                val w = size.width
                val h = size.height
                val strokeW = 2.5.dp.toPx()
                drawLine(color = TextDark, start = Offset(w * 0.85f, h * 0.5f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = TextDark, start = Offset(w * 0.45f, h * 0.2f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(color = TextDark, start = Offset(w * 0.45f, h * 0.8f), end = Offset(w * 0.15f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Main White Card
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
                // Top Pink Circle with Lock Icon
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PinkPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(26.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeW = 2.5.dp.toPx()
                        drawRoundRect(color = Color.White, topLeft = Offset(w * 0.2f, h * 0.45f), size = Size(w * 0.6f, h * 0.45f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                        drawArc(color = Color.White, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.2f), size = Size(w * 0.36f, h * 0.4f), style = Stroke(width = strokeW))
                    }
                }

                Text(
                    text = "Verifikasi Kode",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Text(
                    text = "Masukkan 6 Digit kode yang telah dikirimkan ke email anda",
                    fontSize = 13.sp,
                    color = TextGrey,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 6-Box OTP Input Layer
                BasicTextField(
                    value = otpCode,
                    onValueChange = { newValue ->
                        if (newValue.length <= 6 && newValue.all { it.isDigit() }) {
                            otpCode = newValue
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    decorationBox = {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            repeat(6) { index ->
                                val char = otpCode.getOrNull(index)
                                val isFocused = index == otpCode.length || (index == 5 && otpCode.length == 6)

                                Box(
                                    modifier = Modifier
                                        .size(42.dp, 52.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(FieldBg)
                                        .border(
                                            width = if (isFocused) 2.dp else 1.dp,
                                            color = if (isFocused) PinkPrimary else FieldBorder,
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (char != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(TextDark)
                                        )
                                    }
                                }
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Tombol "Verifikasi"
                Button(
                    onClick = {
                        if (otpCode.length == 6) {
                            onNext()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Text(text = "Verifikasi", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom Resend Link
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Tidak mendapatkan kode?",
                fontSize = 13.sp,
                color = TextGrey
            )
            Text(
                text = "Kirim ulang",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = PinkPrimary,
                modifier = Modifier.clickable {
                    resendNotification = "Kode verifikasi baru telah dikirim ke email Anda"
                }
            )
        }

        // Resend Notification Dialog
        if (resendNotification != null) {
            Dialog(onDismissRequest = { resendNotification = null }) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 12.dp,
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = resendNotification!!,
                            fontSize = 14.sp,
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { resendNotification = null },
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
}

// ---------------------------------------------------------------------------
// SCREEN 3: BUAT KATA SANDI BARU (REAL-TIME VALIDATION)
// ---------------------------------------------------------------------------
@Composable
fun BuatKataSandiBaruScreen(
    onSuccess: () -> Unit
) {
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isNewPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Real-Time Requirement Checks
    val isMin8Chars = newPassword.length >= 8
    val hasNumberOrSymbol = newPassword.any { it.isDigit() || !it.isLetterOrDigit() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Title 2 lines: "Buat Kata\nSandi Baru"
        Text(
            text = "Buat Kata\nSandi Baru",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = BrandBlue,
            textAlign = TextAlign.Center,
            lineHeight = 42.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Pastikan kata sandi baru Anda aman dan unik",
            fontSize = 13.sp,
            color = TextGrey,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Main White Card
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
                // New Password Input
                AuthInputField(
                    label = "Kata sandi baru",
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        errorMessage = null
                    },
                    placeholder = "••••••••",
                    iconType = ForgotAuthIconType.PASSWORD,
                    isPassword = true,
                    isPasswordVisible = isNewPasswordVisible,
                    onTogglePasswordVisibility = { isNewPasswordVisible = !isNewPasswordVisible }
                )

                // Confirm Password Input
                AuthInputField(
                    label = "Konfirmasi kata sandi",
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        errorMessage = null
                    },
                    placeholder = "••••••••",
                    iconType = ForgotAuthIconType.PASSWORD,
                    isPassword = true,
                    isPasswordVisible = isConfirmPasswordVisible,
                    onTogglePasswordVisibility = { isConfirmPasswordVisible = !isConfirmPasswordVisible }
                )

                // Real-Time Requirement Box
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFAF5F7))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RequirementRow(
                        label = "Minimal 8 karakter",
                        isMet = isMin8Chars
                    )
                    RequirementRow(
                        label = "Mengandung angka atau simbol",
                        isMet = hasNumberOrSymbol
                    )
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Tombol "Atur Ulang"
                Button(
                    onClick = {
                        if (!isMin8Chars || !hasNumberOrSymbol) {
                            errorMessage = "Kata sandi belum memenuhi syarat keamanan."
                        } else if (newPassword != confirmPassword) {
                            errorMessage = "Konfirmasi kata sandi tidak cocok."
                        } else {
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
                    Text(text = "Atur Ulang", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }

    // Success Dialog
    if (showSuccessDialog) {
        Dialog(onDismissRequest = {
            showSuccessDialog = false
            onSuccess()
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
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            showSuccessDialog = false
                            onSuccess()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                    ) {
                        Text(text = "Masuk Kembali", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun RequirementRow(
    label: String,
    isMet: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val w = size.width
            val h = size.height
            val strokeW = 1.5.dp.toPx()

            if (isMet) {
                drawCircle(color = GreenSuccess, radius = w * 0.5f)
                val checkPath = Path().apply {
                    moveTo(w * 0.25f, h * 0.5f)
                    lineTo(w * 0.45f, h * 0.7f)
                    lineTo(w * 0.75f, h * 0.3f)
                }
                drawPath(path = checkPath, color = Color.White, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
            } else {
                drawCircle(color = TextGrey.copy(alpha = 0.5f), radius = w * 0.45f, style = Stroke(width = strokeW))
            }
        }

        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (isMet) FontWeight.Bold else FontWeight.Medium,
            color = if (isMet) GreenSuccess else TextGrey
        )
    }
}

// ---------------------------------------------------------------------------
// INPUT FIELD COMPONENT FOR FORGOT PASSWORD SCREEN
// ---------------------------------------------------------------------------
private enum class ForgotAuthIconType { PASSWORD }

@Composable
private fun AuthInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconType: ForgotAuthIconType = ForgotAuthIconType.PASSWORD,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {}
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(CircleShape)
                .background(FieldBg)
                .border(1.dp, FieldBorder, CircleShape)
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()
                    val iconColor = Color(0xFFC48B9F)

                    drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.45f), size = Size(w * 0.6f, h * 0.45f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                    drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.2f), size = Size(w * 0.36f, h * 0.4f), style = Stroke(width = strokeW))
                }

                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(fontSize = 14.sp, color = TextDark, fontWeight = FontWeight.Medium),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    singleLine = true,
                    visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    cursorBrush = SolidColor(PinkPrimary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(text = placeholder, fontSize = 14.sp, color = Color(0xFFD4A5B5))
                            }
                            innerTextField()
                        }
                    }
                )

                if (isPassword) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onTogglePasswordVisibility() }
                            .padding(4.dp)
                    ) {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 2.dp.toPx()
                            val eyeColor = Color(0xFFC48B9F)

                            val eyePath = Path().apply {
                                moveTo(w * 0.1f, h * 0.5f)
                                quadraticTo(w * 0.5f, h * 0.15f, w * 0.9f, h * 0.5f)
                                quadraticTo(w * 0.5f, h * 0.85f, w * 0.1f, h * 0.5f)
                            }
                            drawPath(path = eyePath, color = eyeColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            drawCircle(color = eyeColor, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.5f))

                            if (!isPasswordVisible) {
                                drawLine(color = eyeColor, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }
                    }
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
fun LupaKataSandiScreenPreview() {
    LupaKataSandiScreen(email = "yourname@email.com", onEmailChange = {}, onNext = {}, onBackToLogin = {})
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun VerifikasiKodeScreenPreview() {
    VerifikasiKodeScreen(email = "yourname@email.com", onBack = {}, onNext = {})
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun BuatKataSandiBaruScreenPreview() {
    BuatKataSandiBaruScreen(onSuccess = {})
}
