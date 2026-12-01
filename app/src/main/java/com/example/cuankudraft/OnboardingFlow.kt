package com.example.cuankudraft

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Colors
private val BrandBlue = Color(0xFF335C81)
private val PinkButton = Color(0xFFF25C93)
private val DarkMagenta = Color(0xFF9D174D)
private val TextGrey = Color(0xFF6B5E62)
private val TextDark = Color(0xFF4A3E42)
private val DotInactive = Color(0xFFD8C8CE)

// ---------------------------------------------------------------------------
// ONBOARDING FLOW CONTAINER (SPLASH -> WELCOME PAGER)
// ---------------------------------------------------------------------------
@Composable
fun OnboardingFlow(
    onNavigateToRegister: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    var isSplashFinished by remember { mutableStateOf(false) }

    if (!isSplashFinished) {
        SplashScreen(
            onSplashFinished = { isSplashFinished = true }
        )
    } else {
        WelcomeScreen(
            onNavigateToRegister = onNavigateToRegister,
            onNavigateToLogin = onNavigateToLogin
        )
    }
}

// ---------------------------------------------------------------------------
// 1. SPLASH SCREEN WITH SEQUENTIAL LOGO ANIMATION
// ---------------------------------------------------------------------------
@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    val rotation = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetX = remember { Animatable(40f) }
    val screenAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Stage 1 (0 - 400ms): Icon appears centered
        delay(400)

        // Stage 2 (400 - 900ms): Icon tilts -45 deg, then returns to 0 deg with bounce
        rotation.animateTo(-45f, animationSpec = tween(220))
        rotation.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )

        // Stage 3 (900 - 1400ms): Icon shifts left & text "CuanKu" fades in and slides in
        launch {
            textAlpha.animateTo(1f, animationSpec = tween(400))
        }
        launch {
            textOffsetX.animateTo(0f, animationSpec = tween(400))
        }

        // Stage 4 (1400 - 2100ms): Hold briefly, then fade out screen and transition
        delay(800)
        screenAlpha.animateTo(0f, animationSpec = tween(500))
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = screenAlpha.value }
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Animated Wallet Icon
            Box(
                modifier = Modifier.graphicsLayer {
                    rotationZ = rotation.value
                }
            ) {
                CuanKuWalletLogo(iconSize = 54.dp)
            }

            // Animated Text "CuanKu"
            if (textAlpha.value > 0.05f) {
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "CuanKu",
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlue,
                    modifier = Modifier.graphicsLayer {
                        alpha = textAlpha.value
                        translationX = textOffsetX.value
                    }
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. WELCOME SCREEN WITH 3-PAGE HORIZONTAL PAGER
// ---------------------------------------------------------------------------
@Composable
fun WelcomeScreen(
    onNavigateToRegister: () -> Unit = {},
    onNavigateToLogin: () -> Unit = {}
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()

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
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Horizontal Pager for 3 pages
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    when (page) {
                        0 -> WelcomePageOne()
                        1 -> WelcomePageTwo()
                        2 -> WelcomePageThree()
                    }
                }

                // Bottom Control Area (Page Indicator + Main Button + Login link)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 44.dp, top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 3-Dot Page Indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { index ->
                            val isSelected = index == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .height(8.dp)
                                    .width(if (isSelected) 28.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) PinkButton else DotInactive)
                            )
                        }
                    }

                    // Main Pink Button
                    Button(
                        onClick = {
                            if (pagerState.currentPage < 2) {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            } else {
                                onNavigateToRegister()
                            }
                        },
                        modifier = Modifier
                            .width(260.dp)
                            .height(54.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = PinkButton),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (pagerState.currentPage < 2) {
                                Text(
                                    text = "SELANJUTNYA",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Canvas(modifier = Modifier.size(16.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val strokeW = 2.5.dp.toPx()
                                    drawLine(
                                        color = Color.White,
                                        start = Offset(w * 0.15f, h * 0.5f),
                                        end = Offset(w * 0.85f, h * 0.5f),
                                        strokeWidth = strokeW,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color.White,
                                        start = Offset(w * 0.55f, h * 0.2f),
                                        end = Offset(w * 0.85f, h * 0.5f),
                                        strokeWidth = strokeW,
                                        cap = StrokeCap.Round
                                    )
                                    drawLine(
                                        color = Color.White,
                                        start = Offset(w * 0.55f, h * 0.8f),
                                        end = Offset(w * 0.85f, h * 0.5f),
                                        strokeWidth = strokeW,
                                        cap = StrokeCap.Round
                                    )
                                }
                            } else {
                                Text(
                                    text = "MULAI",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                    }

                    // Login Link on Page 3
                    if (pagerState.currentPage == 2) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "Sudah memiliki akun? ",
                                fontSize = 13.sp,
                                color = Color(0xFF7A6E72)
                            )
                            Text(
                                text = "Masuk",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkMagenta,
                                modifier = Modifier.clickable { onNavigateToLogin() }
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// PAGE 1 CONTENT (Logo CuanKu + Subtitle)
// ---------------------------------------------------------------------------
@Composable
private fun WelcomePageOne() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CuanKuWalletLogo(iconSize = 80.dp)

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "CuanKu",
            fontSize = 42.sp,
            fontWeight = FontWeight.Bold,
            color = BrandBlue
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Pantau arus kas harianmu tanpa ribet hitung manual.",
            fontSize = 15.sp,
            color = TextGrey,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

// ---------------------------------------------------------------------------
// PAGE 2 CONTENT (Title + Mascot Image 2)
// ---------------------------------------------------------------------------
@Composable
private fun WelcomePageTwo() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Catat setiap pemasukan dan pengeluaran dalam satu tempat.",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Image(
            painter = painterResource(id = R.drawable.mascot_welcome_2),
            contentDescription = "Mascot Page 2",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(280.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// PAGE 3 CONTENT (Title + Mascot Image 3)
// ---------------------------------------------------------------------------
@Composable
private fun WelcomePageThree() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Lihat perkembangan usaha Anda dengan data yang jelas dan akurat.",
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = TextDark,
            textAlign = TextAlign.Center,
            lineHeight = 24.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Image(
            painter = painterResource(id = R.drawable.mascot_welcome_3),
            contentDescription = "Mascot Page 3",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(280.dp)
        )
    }
}

// ---------------------------------------------------------------------------
// LOGO WALLET DRAWING (REUSABLE)
// ---------------------------------------------------------------------------
@Composable
fun CuanKuWalletLogo(
    iconSize: androidx.compose.ui.unit.Dp = 48.dp
) {
    Canvas(modifier = Modifier.size(iconSize)) {
        val w = size.width
        val h = size.height

        drawRoundRect(
            color = BrandBlue,
            cornerRadius = CornerRadius(w * 0.28f),
            size = size
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.25f, h * 0.25f),
            size = Size(w * 0.5f, h * 0.5f),
            cornerRadius = CornerRadius(w * 0.12f),
            style = Stroke(width = w * 0.1f)
        )
        drawCircle(
            color = Color.White,
            radius = w * 0.08f,
            center = Offset(w * 0.6f, h * 0.5f)
        )
    }
}

// ---------------------------------------------------------------------------
// PREVIEWS
// ---------------------------------------------------------------------------
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WelcomeScreenPreview() {
    WelcomeScreen()
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(onSplashFinished = {})
}
