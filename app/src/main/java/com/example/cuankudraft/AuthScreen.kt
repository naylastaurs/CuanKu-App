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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Colors
private val BrandBlue = Color(0xFF335C81)
private val PinkPrimary = Color(0xFFF25C93)
private val PinkLightGradient = Color(0xFFF9A8D4)
private val PinkLink = Color(0xFFD9468F)
private val TextGrey = Color(0xFF6B5E62)
private val TextDark = Color(0xFF4A3E42)

private val FieldBg = Color(0xFFFFF8FA)
private val FieldBorder = Color(0xFFFDE8F0)
private val SwitcherBg = Color(0xFFFDF2F5)

@Composable
fun AuthScreen(
    initialIsLogin: Boolean = true,
    onAuthSuccess: (name: String, email: String) -> Unit = { _, _ -> },
    onNavigateToForgotPassword: () -> Unit = {}
) {
    var isLoginMode by remember { mutableStateOf(initialIsLogin) }

    // Login Form State
    var loginEmail by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var isLoginPasswordVisible by remember { mutableStateOf(false) }

    // Register Form State
    var registerFullName by remember { mutableStateOf("") }
    var registerEmail by remember { mutableStateOf("") }
    var registerPassword by remember { mutableStateOf("") }
    var registerConfirmPassword by remember { mutableStateOf("") }
    var isRegisterPasswordVisible by remember { mutableStateOf(false) }
    var isRegisterConfirmPasswordVisible by remember { mutableStateOf(false) }

    // Error & Notification Dialog State
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successNotification by remember { mutableStateOf<String?>(null) }

    // Social Auth Modals State
    var showGoogleModal by remember { mutableStateOf(false) }
    var showIosModal by remember { mutableStateOf(false) }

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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                // Dynamic Header based on Mode
                AnimatedContent(
                    targetState = isLoginMode,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "HeaderAnimation"
                ) { isLogin ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isLogin) {
                            // Login Header: Logo CuanKu
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                CuanKuWalletLogo(iconSize = 36.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "CuanKu",
                                    fontSize = 34.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = BrandBlue
                                )
                            }
                        } else {
                            // Register Header: "Buat Akun"
                            Text(
                                text = "Buat Akun",
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Bold,
                                color = BrandBlue,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Pantau arus kas harianmu tanpa ribet\nhitung manual.",
                            fontSize = 14.sp,
                            color = TextGrey,
                            textAlign = TextAlign.Center,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Error Text if any
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = Color.Red,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }

                // Main White Card Container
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
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Switcher Tab "Masuk" vs "Buat Akun"
                        AuthTabSwitcher(
                            isLoginMode = isLoginMode,
                            onTabSelected = {
                                isLoginMode = it
                                errorMessage = null
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Animated Form Content
                        AnimatedContent(
                            targetState = isLoginMode,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "FormAnimation"
                        ) { isLogin ->
                            if (isLogin) {
                                // ---------------- LOGIN FORM ----------------
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Email Input
                                    AuthInputField(
                                        label = "Email",
                                        value = loginEmail,
                                        onValueChange = {
                                            loginEmail = it
                                            errorMessage = null
                                        },
                                        placeholder = "example@email.com",
                                        iconType = AuthIconType.EMAIL,
                                        keyboardType = KeyboardType.Email
                                    )

                                    // Password Input
                                    AuthInputField(
                                        label = "Kata Sandi",
                                        value = loginPassword,
                                        onValueChange = {
                                            loginPassword = it
                                            errorMessage = null
                                        },
                                        placeholder = "••••••••",
                                        iconType = AuthIconType.PASSWORD,
                                        isPassword = true,
                                        isPasswordVisible = isLoginPasswordVisible,
                                        onTogglePasswordVisibility = {
                                            isLoginPasswordVisible = !isLoginPasswordVisible
                                        }
                                    )

                                    // Forgot Password Link
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.CenterEnd
                                    ) {
                                        Text(
                                            text = "Lupa kata sandi?",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = PinkLink,
                                            modifier = Modifier.clickable { onNavigateToForgotPassword() }
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // MASUK Button
                                    AuthActionButton(
                                        text = "MASUK",
                                        onClick = {
                                            if (loginEmail.isBlank() || loginPassword.isBlank()) {
                                                errorMessage = "Email dan kata sandi wajib diisi."
                                            } else {
                                                onAuthSuccess("Nayla", loginEmail)
                                            }
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Separator & Social Buttons inside Card for Login
                                    SocialLoginSeparator()

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        SocialIconButton(
                                            type = SocialType.GOOGLE,
                                            onClick = { showGoogleModal = true }
                                        )
                                        Spacer(modifier = Modifier.width(16.dp))
                                        SocialIconButton(
                                            type = SocialType.IOS,
                                            onClick = { showIosModal = true }
                                        )
                                    }
                                }
                            } else {
                                // ---------------- REGISTER FORM ----------------
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // Full Name Input
                                    AuthInputField(
                                        label = "Nama Lengkap",
                                        value = registerFullName,
                                        onValueChange = {
                                            registerFullName = it
                                            errorMessage = null
                                        },
                                        placeholder = "Nama Lengkap",
                                        iconType = AuthIconType.PERSON
                                    )

                                    // Email Input
                                    AuthInputField(
                                        label = "Email",
                                        value = registerEmail,
                                        onValueChange = {
                                            registerEmail = it
                                            errorMessage = null
                                        },
                                        placeholder = "example@email.com",
                                        iconType = AuthIconType.EMAIL,
                                        keyboardType = KeyboardType.Email
                                    )

                                    // Password Input
                                    AuthInputField(
                                        label = "Kata Sandi",
                                        value = registerPassword,
                                        onValueChange = {
                                            registerPassword = it
                                            errorMessage = null
                                        },
                                        placeholder = "Buat Kata Sandi",
                                        iconType = AuthIconType.PASSWORD,
                                        isPassword = true,
                                        isPasswordVisible = isRegisterPasswordVisible,
                                        onTogglePasswordVisibility = {
                                            isRegisterPasswordVisible = !isRegisterPasswordVisible
                                        }
                                    )

                                    // Confirm Password Input
                                    AuthInputField(
                                        label = "Konfirmasi Kata Sandi",
                                        value = registerConfirmPassword,
                                        onValueChange = {
                                            registerConfirmPassword = it
                                            errorMessage = null
                                        },
                                        placeholder = "Ulangi Kata Sandi",
                                        iconType = AuthIconType.SHIELD_CHECK,
                                        isPassword = true,
                                        isPasswordVisible = isRegisterConfirmPasswordVisible,
                                        onTogglePasswordVisibility = {
                                            isRegisterConfirmPasswordVisible = !isRegisterConfirmPasswordVisible
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // DAFTAR Button
                                    AuthActionButton(
                                        text = "DAFTAR",
                                        onClick = {
                                            if (registerFullName.isBlank() || registerEmail.isBlank() || registerPassword.isBlank()) {
                                                errorMessage = "Seluruh kolom pendaftaran wajib diisi."
                                            } else if (registerPassword != registerConfirmPassword) {
                                                errorMessage = "Konfirmasi kata sandi tidak cocok."
                                            } else {
                                                successNotification = "Akun berhasil dibuat!"
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // Social Login Buttons OUTSIDE card for Register mode
                if (!isLoginMode) {
                    Spacer(modifier = Modifier.height(20.dp))
                    SocialLoginSeparator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SocialPillButton(
                            modifier = Modifier.weight(1f),
                            title = "Apple",
                            type = SocialType.IOS,
                            onClick = { showIosModal = true }
                        )
                        SocialPillButton(
                            modifier = Modifier.weight(1f),
                            title = "Google",
                            type = SocialType.GOOGLE,
                            onClick = { showGoogleModal = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Success Notification Dialog
        if (successNotification != null) {
            Dialog(onDismissRequest = {
                successNotification = null
                onAuthSuccess("Nayla", registerEmail.ifBlank { "naylasititaurissa@gmail.com" })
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
                            text = successNotification!!,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                successNotification = null
                                onAuthSuccess("Nayla", registerEmail.ifBlank { "naylasititaurissa@gmail.com" })
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = PinkPrimary)
                        ) {
                            Text(text = "Masuk ke Aplikasi", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        // Modal 1: Google Account Chooser
        if (showGoogleModal) {
            GoogleAccountPickerModal(
                onDismiss = { showGoogleModal = false },
                onSelectAccount = { name, email ->
                    showGoogleModal = false
                    onAuthSuccess(name, email)
                }
            )
        }

        // Modal 2: Apple ID Sign-In
        if (showIosModal) {
            AppleIdSignInModal(
                onDismiss = { showIosModal = false },
                onConfirmAppleAuth = { name, email ->
                    showIosModal = false
                    onAuthSuccess(name, email)
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------
// GOOGLE ACCOUNT PICKER MODAL
// ---------------------------------------------------------------------------
@Composable
private fun GoogleAccountPickerModal(
    onDismiss: () -> Unit,
    onSelectAccount: (name: String, email: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Google Logo G
                GoogleLogoIcon(size = 32.dp)

                Text(
                    text = "Pilih akun",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Text(
                    text = "untuk melanjutkan ke CuanKu",
                    fontSize = 13.sp,
                    color = TextGrey,
                    modifier = Modifier.offset(y = (-10).dp)
                )

                HorizontalDivider(color = Color(0xFFF0F0F0))

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PinkPrimary)
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Account 1: Nayla Siti Taurissa
                        GoogleAccountRowItem(
                            initials = "N",
                            avatarBg = Color(0xFFFCE7F3),
                            avatarTextColor = PinkPrimary,
                            name = "Nayla Siti Taurissa",
                            email = "naylasititaurissa@gmail.com",
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    delay(400)
                                    onSelectAccount("Nayla", "naylasititaurissa@gmail.com")
                                }
                            }
                        )

                        HorizontalDivider(color = Color(0xFFF5F5F5))

                        // Account 2: Nayla Taurissa (Kampus)
                        GoogleAccountRowItem(
                            initials = "NT",
                            avatarBg = Color(0xFFE0F2FE),
                            avatarTextColor = BrandBlue,
                            name = "Nayla Taurissa (Kampus)",
                            email = "nayla.taurissa@student.unsri.ac.id",
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    delay(400)
                                    onSelectAccount("Nayla", "nayla.taurissa@student.unsri.ac.id")
                                }
                            }
                        )

                        HorizontalDivider(color = Color(0xFFF5F5F5))

                        // Add Another Account Option
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    scope.launch {
                                        isLoading = true
                                        delay(400)
                                        onSelectAccount("Nayla", "naylasititaurissa@gmail.com")
                                    }
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF3F4F6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextGrey)
                            }
                            Text("Gunakan akun lain", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoogleAccountRowItem(
    initials: String,
    avatarBg: Color,
    avatarTextColor: Color,
    name: String,
    email: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(avatarBg),
            contentAlignment = Alignment.Center
        ) {
            Text(initials, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = avatarTextColor)
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text(email, fontSize = 12.sp, color = TextGrey)
        }
    }
}

// ---------------------------------------------------------------------------
// APPLE ID SIGN-IN MODAL
// ---------------------------------------------------------------------------
@Composable
private fun AppleIdSignInModal(
    onDismiss: () -> Unit,
    onConfirmAppleAuth: (name: String, email: String) -> Unit
) {
    var selectedAppleOption by remember { mutableStateOf(1) } // 1: Share Email, 2: Hide Email

    val emailShare = "nayla.taurissa@icloud.com"
    val emailHide = "cuanku.nayla89@privaterelay.appleid.com"

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.White,
            shadowElevation = 16.dp,
            modifier = Modifier.fillMaxWidth(0.95f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("", fontSize = 36.sp, color = Color.Black)

                Text(
                    text = "Masuk dengan ID Apple",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )

                Text(
                    text = "Gunakan akun iOS Anda untuk melanjutkan ke CuanKu.",
                    fontSize = 13.sp,
                    color = TextGrey,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                HorizontalDivider(color = Color(0xFFF0F0F0))

                // Profile Info
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9FAFB))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("AKUN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextGrey)
                        Text("Nayla Siti Taurissa", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)

                        HorizontalDivider(color = Color(0xFFE5E7EB))

                        // Radio Option 1: Share Email
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedAppleOption = 1 },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedAppleOption == 1),
                                onClick = { selectedAppleOption = 1 },
                                colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
                            )
                            Column {
                                Text("Bagikan Email Saya", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Text(emailShare, fontSize = 11.sp, color = TextGrey)
                            }
                        }

                        // Radio Option 2: Hide Email
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedAppleOption = 2 },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = (selectedAppleOption == 2),
                                onClick = { selectedAppleOption = 2 },
                                colors = RadioButtonDefaults.colors(selectedColor = Color.Black)
                            )
                            Column {
                                Text("Sembunyikan Email Saya", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Text(emailHide, fontSize = 11.sp, color = TextGrey)
                            }
                        }
                    }
                }

                // Button "Lanjutkan"
                Button(
                    onClick = {
                        val chosenEmail = if (selectedAppleOption == 1) emailShare else emailHide
                        onConfirmAppleAuth("Nayla", chosenEmail)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
                ) {
                    Text("Lanjutkan", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// TAB SWITCHER "Masuk" vs "Buat Akun"
// ---------------------------------------------------------------------------
@Composable
private fun AuthTabSwitcher(
    isLoginMode: Boolean,
    onTabSelected: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CircleShape)
            .background(SwitcherBg)
            .padding(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            TabButton(
                modifier = Modifier.weight(1f),
                title = "Masuk",
                isSelected = isLoginMode,
                onClick = { onTabSelected(true) }
            )

            TabButton(
                modifier = Modifier.weight(1f),
                title = "Buat Akun",
                isSelected = !isLoginMode,
                onClick = { onTabSelected(false) }
            )
        }
    }
}

@Composable
private fun TabButton(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) PinkPrimary else Color.Transparent
    val textColor = if (isSelected) Color.White else TextGrey

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .background(bgColor)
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
// AUTH INPUT FIELD
// ---------------------------------------------------------------------------
private enum class AuthIconType { EMAIL, PASSWORD, PERSON, SHIELD_CHECK }

@Composable
private fun AuthInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    iconType: AuthIconType,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text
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
                // Left Icon
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()
                    val iconColor = Color(0xFFC48B9F)

                    when (iconType) {
                        AuthIconType.EMAIL -> {
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.1f, h * 0.25f), size = Size(w * 0.8f, h * 0.5f), cornerRadius = CornerRadius(2.dp.toPx()), style = Stroke(width = strokeW))
                            val envelopePath = Path().apply {
                                moveTo(w * 0.1f, h * 0.25f)
                                lineTo(w * 0.5f, h * 0.55f)
                                lineTo(w * 0.9f, h * 0.25f)
                            }
                            drawPath(path = envelopePath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                        }
                        AuthIconType.PASSWORD -> {
                            drawRoundRect(color = iconColor, topLeft = Offset(w * 0.2f, h * 0.45f), size = Size(w * 0.6f, h * 0.45f), cornerRadius = CornerRadius(3.dp.toPx()), style = Stroke(width = strokeW))
                            drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.32f, h * 0.2f), size = Size(w * 0.36f, h * 0.4f), style = Stroke(width = strokeW))
                        }
                        AuthIconType.PERSON -> {
                            drawCircle(color = iconColor, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.3f), style = Stroke(width = strokeW))
                            drawArc(color = iconColor, startAngle = 180f, sweepAngle = 180f, useCenter = false, topLeft = Offset(w * 0.2f, h * 0.55f), size = Size(w * 0.6f, h * 0.35f), style = Stroke(width = strokeW, cap = StrokeCap.Round))
                        }
                        AuthIconType.SHIELD_CHECK -> {
                            val shieldPath = Path().apply {
                                moveTo(w * 0.5f, h * 0.15f)
                                lineTo(w * 0.85f, h * 0.3f)
                                lineTo(w * 0.85f, h * 0.6f)
                                cubicTo(w * 0.85f, h * 0.85f, w * 0.5f, h * 0.95f, w * 0.5f, h * 0.95f)
                                cubicTo(w * 0.5f, h * 0.95f, w * 0.15f, h * 0.85f, w * 0.15f, h * 0.6f)
                                lineTo(w * 0.15f, h * 0.3f)
                                close()
                            }
                            drawPath(path = shieldPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            val checkPath = Path().apply {
                                moveTo(w * 0.35f, h * 0.52f)
                                lineTo(w * 0.48f, h * 0.65f)
                                lineTo(w * 0.68f, h * 0.42f)
                            }
                            drawPath(path = checkPath, color = iconColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Text Input
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        color = TextDark,
                        fontWeight = FontWeight.Medium
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                    singleLine = true,
                    visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                    cursorBrush = SolidColor(PinkPrimary),
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    fontSize = 14.sp,
                                    color = Color(0xFFD4A5B5)
                                )
                            }
                            innerTextField()
                        }
                    }
                )

                // Right Eye Icon for Password Toggle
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

                            // Eye outline
                            val eyePath = Path().apply {
                                moveTo(w * 0.1f, h * 0.5f)
                                quadraticTo(w * 0.5f, h * 0.15f, w * 0.9f, h * 0.5f)
                                quadraticTo(w * 0.5f, h * 0.85f, w * 0.1f, h * 0.5f)
                            }
                            drawPath(path = eyePath, color = eyeColor, style = Stroke(width = strokeW, cap = StrokeCap.Round))
                            drawCircle(color = eyeColor, radius = w * 0.15f, center = Offset(w * 0.5f, h * 0.5f))

                            if (!isPasswordVisible) {
                                lineLine(color = eyeColor, start = Offset(w * 0.2f, h * 0.8f), end = Offset(w * 0.8f, h * 0.2f), strokeWidth = strokeW)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.lineLine(
    color: Color, start: Offset, end: Offset, strokeWidth: Float
) {
    drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
}

// ---------------------------------------------------------------------------
// ACTION BUTTON (MASUK / DAFTAR)
// ---------------------------------------------------------------------------
@Composable
private fun AuthActionButton(
    text: String,
    onClick: () -> Unit
) {
    val pinkGradient = Brush.horizontalGradient(
        colors = listOf(
            PinkPrimary,
            PinkLightGradient
        )
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(pinkGradient),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 1.sp
            )
        }
    }
}

// ---------------------------------------------------------------------------
// SEPARATOR "Atau daftar menggunakan"
// ---------------------------------------------------------------------------
@Composable
private fun SocialLoginSeparator() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE5D5DC), thickness = 1.dp)
        Text(
            text = "Atau daftar menggunakan",
            fontSize = 12.sp,
            color = TextGrey,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFFE5D5DC), thickness = 1.dp)
    }
}

// ---------------------------------------------------------------------------
// SOCIAL BUTTONS FOR LOGIN (CIRCULAR CAPSULE)
// ---------------------------------------------------------------------------
private enum class SocialType { GOOGLE, IOS }

@Composable
private fun SocialIconButton(
    type: SocialType,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp, 44.dp)
            .clip(CircleShape)
            .border(1.dp, Color(0xFFE5C8D2), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (type == SocialType.GOOGLE) {
            GoogleLogoIcon(size = 20.dp)
        } else {
            Text(
                text = "iOS",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}

// ---------------------------------------------------------------------------
// SOCIAL BUTTONS FOR REGISTER (PILL WITH LABEL)
// ---------------------------------------------------------------------------
@Composable
private fun SocialPillButton(
    modifier: Modifier = Modifier,
    title: String,
    type: SocialType,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(48.dp)
            .clickable { onClick() },
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (type == SocialType.GOOGLE) {
                GoogleLogoIcon(size = 20.dp)
            } else {
                Text(
                    text = "iOS ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
        }
    }
}

@Composable
private fun GoogleLogoIcon(size: androidx.compose.ui.unit.Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 3.dp.toPx()

        // Google G Multicolor
        drawArc(color = Color(0xFFEA4335), startAngle = 200f, sweepAngle = 100f, useCenter = false, topLeft = Offset(0f, 0f), size = Size(w, h), style = Stroke(width = strokeW))
        drawArc(color = Color(0xFF4285F4), startAngle = 300f, sweepAngle = 90f, useCenter = false, topLeft = Offset(0f, 0f), size = Size(w, h), style = Stroke(width = strokeW))
        drawArc(color = Color(0xFF34A853), startAngle = 30f, sweepAngle = 90f, useCenter = false, topLeft = Offset(0f, 0f), size = Size(w, h), style = Stroke(width = strokeW))
        drawArc(color = Color(0xFFFBBC05), startAngle = 120f, sweepAngle = 80f, useCenter = false, topLeft = Offset(0f, 0f), size = Size(w, h), style = Stroke(width = strokeW))
        drawLine(color = Color(0xFF4285F4), start = Offset(w * 0.45f, h * 0.5f), end = Offset(w * 0.95f, h * 0.5f), strokeWidth = strokeW)
    }
}

// ---------------------------------------------------------------------------
// PREVIEWS
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun LoginScreenPreview() {
    AuthScreen(initialIsLogin = true)
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    AuthScreen(initialIsLogin = false)
}
