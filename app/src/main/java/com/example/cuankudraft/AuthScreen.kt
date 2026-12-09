
package com.example.cuankudraft

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

private const val WEB_CLIENT_ID = "766324361944-qu82p383hjbl115uc8o47af6sa6hvful.apps.googleusercontent.com"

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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    var isLoginMode by remember { mutableStateOf(initialIsLogin) }
    var isLoading by remember { mutableStateOf(false) }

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
    var pendingSuccessUser by remember { mutableStateOf<Pair<String, String>?>(null) }

    // Simpan profil user ke Firestore (users/{uid})
    fun saveUserProfileToFirestore(uid: String, name: String, email: String) {
        val userData = hashMapOf(
            "uid" to uid,
            "name" to name,
            "email" to email,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        db.collection("users").document(uid).set(userData, SetOptions.merge())
    }

    // Google Sign-In Launcher via play-services-auth
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account?.idToken
            if (idToken != null) {
                scope.launch {
                    isLoading = true
                    errorMessage = null
                    try {
                        val credential = GoogleAuthProvider.getCredential(idToken, null)
                        val authResult = auth.signInWithCredential(credential).await()
                        val user = authResult.user
                        if (user != null) {
                            val name = user.displayName ?: account.displayName ?: "Pengguna"
                            val email = user.email ?: account.email ?: ""
                            saveUserProfileToFirestore(user.uid, name, email)
                            SoundHelper.playSuccessSound()
                            onAuthSuccess(name, email)
                        } else {
                            SoundHelper.playErrorSound()
                            errorMessage = "Gagal mendapatkan data akun Google."
                        }
                    } catch (e: Exception) {
                        SoundHelper.playErrorSound()
                        errorMessage = "Login Google gagal: ${e.localizedMessage ?: "Periksa koneksi"}"
                    } finally {
                        isLoading = false
                    }
                }
            } else {
                SoundHelper.playErrorSound()
                errorMessage = "Gagal mendapatkan Google ID Token."
            }
        } catch (e: Exception) {
            SoundHelper.playErrorSound()
            errorMessage = "Login Google dibatalkan atau gagal."
        }
    }

    fun signInWithGoogle() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(WEB_CLIENT_ID)
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(context, gso)
        client.signOut().addOnCompleteListener {
            googleSignInLauncher.launch(client.signInIntent)
        }
    }

    val backgroundGradient = Brush.verticalGradient(
        colors = listOf(
            Color(0xFFFFF5F8),
            Color(0xFFFBFBE6),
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
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(12.dp))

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
                        AuthTabSwitcher(
                            isLoginMode = isLoginMode,
                            onTabSelected = {
                                isLoginMode = it
                                errorMessage = null
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = PinkPrimary)
                            }
                        } else {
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

                                        Box(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentAlignment = Alignment.CenterEnd
                                        ) {
                                            Text(
                                                text = "Lupa kata sandi?",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PinkLink,
                                                modifier = Modifier.clickable {
                                                    onNavigateToForgotPassword()
                                                }
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        AuthActionButton(
                                            text = "MASUK",
                                            onClick = {
                                                if (loginEmail.isBlank() || loginPassword.isBlank()) {
                                                    SoundHelper.playErrorSound()
                                                    errorMessage = "Email dan kata sandi wajib diisi."
                                                } else {
                                                    scope.launch {
                                                        isLoading = true
                                                        errorMessage = null
                                                        try {
                                                            val res = auth.signInWithEmailAndPassword(
                                                                loginEmail.trim(),
                                                                loginPassword
                                                            ).await()
                                                            val user = res.user
                                                            val name = user?.displayName?.takeIf {
                                                                it.isNotBlank()
                                                            } ?: loginEmail.substringBefore("@")

                                                            if (user != null) {
                                                                saveUserProfileToFirestore(
                                                                    user.uid,
                                                                    name,
                                                                    loginEmail.trim()
                                                                )
                                                            }

                                                            SoundHelper.playSuccessSound()
                                                            onAuthSuccess(name, loginEmail.trim())
                                                        } catch (_: Exception) {
                                                            SoundHelper.playErrorSound()
                                                            errorMessage =
                                                                "Login gagal: Email atau kata sandi salah."
                                                        } finally {
                                                            isLoading = false
                                                        }
                                                    }
                                                }
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(16.dp))

                                        SocialLoginSeparator()

                                        Spacer(modifier = Modifier.height(14.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            SocialIconButton(
                                                type = SocialType.GOOGLE,
                                                onClick = { signInWithGoogle() }
                                            )
                                            Spacer(modifier = Modifier.width(16.dp))
                                            SocialIconButton(
                                                type = SocialType.IOS,
                                                onClick = {
                                                    errorMessage =
                                                        "Login Apple hanya tersedia di perangkat iOS."
                                                }
                                            )
                                        }
                                    }
                                } else {
                                    // ---------------- REGISTER FORM ----------------
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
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

                                        AuthInputField(
                                            label = "Kata Sandi",
                                            value = registerPassword,
                                            onValueChange = {
                                                registerPassword = it
                                                errorMessage = null
                                            },
                                            placeholder = "Minimal 6 karakter",
                                            iconType = AuthIconType.PASSWORD,
                                            isPassword = true,
                                            isPasswordVisible = isRegisterPasswordVisible,
                                            onTogglePasswordVisibility = {
                                                isRegisterPasswordVisible =
                                                    !isRegisterPasswordVisible
                                            }
                                        )

                                        AuthInputField(
                                            label = "Konfirmasi Kata Sandi",
                                            value = registerConfirmPassword,
                                            onValueChange = {
                                                registerConfirmPassword = it
                                                errorMessage = null
                                            },
                                            placeholder = "Ulangi kata sandi",
                                            iconType = AuthIconType.SHIELD_CHECK,
                                            isPassword = true,
                                            isPasswordVisible = isRegisterConfirmPasswordVisible,
                                            onTogglePasswordVisibility = {
                                                isRegisterConfirmPasswordVisible =
                                                    !isRegisterConfirmPasswordVisible
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        AuthActionButton(
                                            text = "DAFTAR",
                                            onClick = {
                                                if (
                                                    registerFullName.isBlank() ||
                                                    registerEmail.isBlank() ||
                                                    registerPassword.isBlank()
                                                ) {
                                                    SoundHelper.playErrorSound()
                                                    errorMessage = "Semua kolom wajib diisi."
                                                } else if (registerPassword.length < 6) {
                                                    SoundHelper.playErrorSound()
                                                    errorMessage =
                                                        "Kata sandi minimal 6 karakter."
                                                } else if (
                                                    registerPassword != registerConfirmPassword
                                                ) {
                                                    SoundHelper.playErrorSound()
                                                    errorMessage =
                                                        "Konfirmasi kata sandi tidak cocok."
                                                } else {
                                                    scope.launch {
                                                        isLoading = true
                                                        errorMessage = null
                                                        try {
                                                            val res = auth.createUserWithEmailAndPassword(
                                                                registerEmail.trim(),
                                                                registerPassword
                                                            ).await()

                                                            val user = res.user

                                                            if (user != null) {
                                                                val profileUpdates =
                                                                    UserProfileChangeRequest.Builder()
                                                                        .setDisplayName(
                                                                            registerFullName.trim()
                                                                        )
                                                                        .build()

                                                                user.updateProfile(profileUpdates).await()

                                                                saveUserProfileToFirestore(
                                                                    user.uid,
                                                                    registerFullName.trim(),
                                                                    registerEmail.trim()
                                                                )
                                                            }

                                                            pendingSuccessUser = Pair(
                                                                registerFullName.trim(),
                                                                registerEmail.trim()
                                                            )

                                                            SoundHelper.playSuccessSound()
                                                            successNotification =
                                                                "Akun berhasil dibuat!"
                                                        } catch (e: Exception) {
                                                            SoundHelper.playErrorSound()
                                                            errorMessage =
                                                                "Pendaftaran gagal: ${e.localizedMessage}"
                                                        } finally {
                                                            isLoading = false
                                                        }
                                                    }
                                                }
                                            }
                                        )
                                    }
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
                            onClick = {
                                errorMessage =
                                    "Login Apple hanya tersedia di perangkat iOS."
                            }
                        )

                        SocialPillButton(
                            modifier = Modifier.weight(1f),
                            title = "Google",
                            type = SocialType.GOOGLE,
                            onClick = { signInWithGoogle() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }

        // Success Notification Dialog
        if (successNotification != null) {
            Dialog(
                onDismissRequest = {
                    val userPair = pendingSuccessUser
                    successNotification = null
                    if (userPair != null) {
                        onAuthSuccess(userPair.first, userPair.second)
                    }
                }
            ) {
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
                                drawPath(
                                    path = checkPath,
                                    color = Color(0xFF22C55E),
                                    style = Stroke(
                                        width = 3.5.dp.toPx(),
                                        cap = StrokeCap.Round
                                    )
                                )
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
                                val userPair = pendingSuccessUser
                                successNotification = null
                                if (userPair != null) {
                                    onAuthSuccess(userPair.first, userPair.second)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PinkPrimary
                            )
                        ) {
                            Text(
                                text = "Masuk ke Aplikasi",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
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
private enum class AuthIconType {
    EMAIL, PASSWORD, PERSON, SHIELD_CHECK
}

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
                Canvas(modifier = Modifier.size(20.dp)) {
                    val w = size.width
                    val h = size.height
                    val strokeW = 2.dp.toPx()
                    val iconColor = Color(0xFFC48B9F)

                    when (iconType) {
                        AuthIconType.EMAIL -> {
                            drawRoundRect(
                                color = iconColor,
                                topLeft = Offset(w * 0.1f, h * 0.25f),
                                size = Size(w * 0.8f, h * 0.5f),
                                cornerRadius = CornerRadius(2.dp.toPx()),
                                style = Stroke(width = strokeW)
                            )

                            val envelopePath = Path().apply {
                                moveTo(w * 0.1f, h * 0.25f)
                                lineTo(w * 0.5f, h * 0.55f)
                                lineTo(w * 0.9f, h * 0.25f)
                            }

                            drawPath(
                                path = envelopePath,
                                color = iconColor,
                                style = Stroke(
                                    width = strokeW,
                                    cap = StrokeCap.Round
                                )
                            )
                        }

                        AuthIconType.PASSWORD -> {
                            drawRoundRect(
                                color = iconColor,
                                topLeft = Offset(w * 0.2f, h * 0.45f),
                                size = Size(w * 0.6f, h * 0.45f),
                                cornerRadius = CornerRadius(3.dp.toPx()),
                                style = Stroke(width = strokeW)
                            )

                            drawArc(
                                color = iconColor,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(w * 0.32f, h * 0.2f),
                                size = Size(w * 0.36f, h * 0.4f),
                                style = Stroke(width = strokeW)
                            )
                        }

                        AuthIconType.PERSON -> {
                            drawCircle(
                                color = iconColor,
                                radius = w * 0.22f,
                                center = Offset(w * 0.5f, h * 0.3f),
                                style = Stroke(width = strokeW)
                            )

                            drawArc(
                                color = iconColor,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(w * 0.2f, h * 0.55f),
                                size = Size(w * 0.6f, h * 0.35f),
                                style = Stroke(
                                    width = strokeW,
                                    cap = StrokeCap.Round
                                )
                            )
                        }

                        AuthIconType.SHIELD_CHECK -> {
                            val shieldPath = Path().apply {
                                moveTo(w * 0.5f, h * 0.15f)
                                lineTo(w * 0.85f, h * 0.3f)
                                lineTo(w * 0.85f, h * 0.6f)
                                cubicTo(
                                    w * 0.85f, h * 0.85f,
                                    w * 0.5f, h * 0.95f,
                                    w * 0.5f, h * 0.95f
                                )
                                cubicTo(
                                    w * 0.5f, h * 0.95f,
                                    w * 0.15f, h * 0.85f,
                                    w * 0.15f, h * 0.6f
                                )
                                lineTo(w * 0.15f, h * 0.3f)
                                close()
                            }

                            drawPath(
                                path = shieldPath,
                                color = iconColor,
                                style = Stroke(
                                    width = strokeW,
                                    cap = StrokeCap.Round
                                )
                            )

                            val checkPath = Path().apply {
                                moveTo(w * 0.35f, h * 0.52f)
                                lineTo(w * 0.48f, h * 0.65f)
                                lineTo(w * 0.68f, h * 0.42f)
                            }

                            drawPath(
                                path = checkPath,
                                color = iconColor,
                                style = Stroke(
                                    width = strokeW,
                                    cap = StrokeCap.Round
                                )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(
                        fontSize = 14.sp,
                        color = TextDark,
                        fontWeight = FontWeight.Medium
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = keyboardType
                    ),
                    singleLine = true,
                    visualTransformation = if (
                        isPassword && !isPasswordVisible
                    ) {
                        PasswordVisualTransformation()
                    } else {
                        VisualTransformation.None
                    },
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

                if (isPassword) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                onTogglePasswordVisibility()
                            }
                            .padding(4.dp)
                    ) {
                        Canvas(modifier = Modifier.size(20.dp)) {
                            val w = size.width
                            val h = size.height
                            val strokeW = 2.dp.toPx()
                            val eyeColor = Color(0xFFC48B9F)

                            val eyePath = Path().apply {
                                moveTo(w * 0.1f, h * 0.5f)
                                quadraticTo(
                                    w * 0.5f, h * 0.15f,
                                    w * 0.9f, h * 0.5f
                                )
                                quadraticTo(
                                    w * 0.5f, h * 0.85f,
                                    w * 0.1f, h * 0.5f
                                )
                            }

                            drawPath(
                                path = eyePath,
                                color = eyeColor,
                                style = Stroke(
                                    width = strokeW,
                                    cap = StrokeCap.Round
                                )
                            )

                            drawCircle(
                                color = eyeColor,
                                radius = w * 0.15f,
                                center = Offset(w * 0.5f, h * 0.5f)
                            )

                            if (!isPasswordVisible) {
                                lineLine(
                                    color = eyeColor,
                                    start = Offset(w * 0.2f, h * 0.8f),
                                    end = Offset(w * 0.8f, h * 0.2f),
                                    strokeWidth = strokeW
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.lineLine(
    color: Color,
    start: Offset,
    end: Offset,
    strokeWidth: Float
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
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
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 4.dp
        ),
        contentPadding = PaddingValues(0.dp)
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
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFE5D5DC),
            thickness = 1.dp
        )

        Text(
            text = "Atau daftar menggunakan",
            fontSize = 12.sp,
            color = TextGrey,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = Color(0xFFE5D5DC),
            thickness = 1.dp
        )
    }
}

// ---------------------------------------------------------------------------
// SOCIAL BUTTONS FOR LOGIN (CIRCULAR CAPSULE)
// ---------------------------------------------------------------------------
private enum class SocialType {
    GOOGLE, IOS
}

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
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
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
private fun GoogleLogoIcon(size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = 3.dp.toPx()

        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 200f,
            sweepAngle = 100f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            style = Stroke(width = strokeW)
        )

        drawArc(
            color = Color(0xFF4285F4),
            startAngle = 300f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            style = Stroke(width = strokeW)
        )

        drawArc(
            color = Color(0xFF34A853),
            startAngle = 30f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            style = Stroke(width = strokeW)
        )

        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 120f,
            sweepAngle = 80f,
            useCenter = false,
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            style = Stroke(width = strokeW)
        )

        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(w * 0.45f, h * 0.5f),
            end = Offset(w * 0.95f, h * 0.5f),
            strokeWidth = strokeW
        )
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
