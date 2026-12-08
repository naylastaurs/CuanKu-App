package com.example.cuankudraft

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.cuankudraft.ui.theme.CuankuDraftTheme
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.Locale

enum class Screen {
    Onboarding,
    Register,
    Login,
    ForgotPassword,
    Dashboard,
    Statistik,
    Laporan,
    CatatTransaksi,
    TambahKategori,
    ScanQr,
    TipsTrick,
    Chatbot,
    Profil
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CuankuDraftTheme {
                val mainViewModel: MainViewModel = viewModel()

                val auth = FirebaseAuth.getInstance()
                val isUserLoggedIn = auth.currentUser != null

                var currentScreen by remember {
                    mutableStateOf(if (isUserLoggedIn) Screen.Dashboard else Screen.Onboarding)
                }

                var targetIsPribadiMode by remember { mutableStateOf(true) }
                var targetTipsArticleId by remember { mutableStateOf<Int?>(null) }

                // Local profile image URI state
                var profileImageUri by remember { mutableStateOf<Uri?>(null) }

                val transactions by mainViewModel.transactions.collectAsState()
                val userProfile by mainViewModel.userProfile.collectAsState()

                val laporanTableRows = mainViewModel.getLaporanTableRows()
                val pribadiCategories = mainViewModel.getPribadiCategories()
                val usahaCategories = mainViewModel.getUsahaCategories()
                val totalPengeluaranPersonal = mainViewModel.getTotalPengeluaranPersonal()
                val totalPenjualanUsaha = mainViewModel.getTotalPenjualanUsaha()

                val fullName = userProfile?.name?.takeIf { it.isNotBlank() } ?: auth.currentUser?.displayName ?: "Nayla Siti Taurissa"
                val username = userProfile?.username?.takeIf { it.isNotBlank() } ?: auth.currentUser?.email?.substringBefore("@") ?: "naylataurissa"
                val nickname = userProfile?.nickname?.takeIf { it.isNotBlank() } ?: fullName.substringBefore(" ")
                val userEmail = userProfile?.email?.takeIf { it.isNotBlank() } ?: auth.currentUser?.email ?: "naylasititaurissa@gmail.com"

                val context = LocalContext.current
                var backPressedTime by remember { mutableStateOf(0L) }

                // 1. BackHandler for Dashboard / Beranda: Double back within 2 seconds to exit
                BackHandler(enabled = currentScreen == Screen.Dashboard) {
                    val currentTime = System.currentTimeMillis()
                    if (currentTime - backPressedTime < 2000) {
                        (context as? Activity)?.finish()
                    } else {
                        backPressedTime = currentTime
                        Toast.makeText(
                            context,
                            "Geser/tekan sekali lagi untuk keluar dari CuanKu",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                // 2. BackHandler for all other app screens: Navigate back to Dashboard first
                BackHandler(
                    enabled = currentScreen != Screen.Dashboard &&
                            currentScreen != Screen.Onboarding &&
                            currentScreen != Screen.Login &&
                            currentScreen != Screen.Register &&
                            currentScreen != Screen.ForgotPassword
                ) {
                    currentScreen = Screen.Dashboard
                }

                // 3. BackHandler for Auth sub-screens: Return to Login
                BackHandler(enabled = currentScreen == Screen.ForgotPassword || currentScreen == Screen.Register) {
                    currentScreen = Screen.Login
                }

                when (currentScreen) {
                    Screen.Onboarding -> {
                        OnboardingFlow(
                            onNavigateToRegister = { currentScreen = Screen.Register },
                            onNavigateToLogin = { currentScreen = Screen.Login }
                        )
                    }
                    Screen.Register -> {
                        AuthScreen(
                            initialIsLogin = false,
                            onAuthSuccess = { name, email ->
                                mainViewModel.updateProfile(name, email.substringBefore("@"), name.substringBefore(" "), email)
                                currentScreen = Screen.Dashboard
                            },
                            onNavigateToForgotPassword = { currentScreen = Screen.ForgotPassword }
                        )
                    }
                    Screen.Login -> {
                        AuthScreen(
                            initialIsLogin = true,
                            onAuthSuccess = { name, email ->
                                mainViewModel.updateProfile(name, email.substringBefore("@"), name.substringBefore(" "), email)
                                currentScreen = Screen.Dashboard
                            },
                            onNavigateToForgotPassword = { currentScreen = Screen.ForgotPassword }
                        )
                    }
                    Screen.ForgotPassword -> {
                        ForgotPasswordFlow(
                            onBackToLogin = { currentScreen = Screen.Login },
                            onResetPasswordSuccess = { currentScreen = Screen.Login }
                        )
                    }
                    Screen.Dashboard -> {
                        val selectedWalletMode by mainViewModel.selectedWalletMode.collectAsState()
                        val filteredBalance = mainViewModel.getFilteredTotalBalance()
                        val filteredIncome = mainViewModel.getFilteredIncome()
                        val filteredExpense = mainViewModel.getFilteredExpense()
                        val filteredTransactions = mainViewModel.getFilteredDashboardTransactions()
                        val otherWallet = mainViewModel.getOtherWalletSummary()

                        DashboardScreen(
                            selectedWalletMode = selectedWalletMode,
                            totalBalance = filteredBalance,
                            incomeAmount = filteredIncome,
                            expenseAmount = filteredExpense,
                            otherWalletTitle = otherWallet.first,
                            otherWalletBalance = otherWallet.second,
                            userName = nickname,
                            recentTransactions = filteredTransactions,
                            topCategories = mainViewModel.getTopCategoriesForDashboard(),
                            budgetSummary = mainViewModel.getRingkasanAnggaran(),
                            streakDays = mainViewModel.calculateStreakDays(),
                            monthlyGrowth = mainViewModel.calculateMonthlyGrowth(),
                            photoBase64 = userProfile?.photoBase64,
                            onWalletModeChange = { mainViewModel.setSelectedWalletMode(it) },
                            onNavigateToScanQr = { currentScreen = Screen.ScanQr },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToLaporanList = { currentScreen = Screen.Statistik },
                            onNavigateToTipsTrick = { articleId ->
                                targetTipsArticleId = articleId
                                currentScreen = Screen.TipsTrick
                            },
                            onNavigateToBeranda = { currentScreen = Screen.Dashboard },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil }
                        )
                    }
                    Screen.Statistik -> {
                        StatistikScreen(
                            onNavigateToLaporan = { currentScreen = Screen.Laporan },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil },
                            totalPengeluaranPersonal = totalPengeluaranPersonal,
                            totalPenjualanUsaha = totalPenjualanUsaha,
                            barChartData = mainViewModel.getBarChartData(isPersonalMode = true, isBulanan = true),
                            breakdownData = mainViewModel.getExpenseBreakdown(isPersonalMode = true),
                            aiTip = mainViewModel.getFinancialAiTip(isPersonalMode = true),
                            labaBersihUsaha = mainViewModel.getTotalKeuntunganUsaha(),
                            salesTrendDataUsaha = mainViewModel.getSalesTrendData("Harian"),
                            produkTerlarisList = mainViewModel.getProdukTerlarisUsaha(),
                            transaksiTerakhirList = mainViewModel.getTransaksiTerakhirUsaha(),
                            financeNotification = mainViewModel.getFinanceNotification(),
                            getBarChartData = { isPersonal, isBulanan -> mainViewModel.getBarChartData(isPersonal, isBulanan) }
                        )
                    }
                    Screen.Laporan -> {
                        LaporanScreen(
                            onBackClick = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil },
                            tableRows = laporanTableRows
                        )
                    }
                    Screen.CatatTransaksi -> {
                        CatatTransaksiScreen(
                            onBackClick = { currentScreen = Screen.Statistik },
                            onNavigateToTambahKategori = { isPribadi ->
                                targetIsPribadiMode = isPribadi
                                currentScreen = Screen.TambahKategori
                            },
                            onNavigateToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil },
                            pribadiCategories = pribadiCategories,
                            usahaCategories = usahaCategories,
                            totalKeuntunganUsahaInitial = mainViewModel.getTotalKeuntunganUsaha(),
                            onSaveTransaction = { amount, type, mode, category, dateMillis, formattedDate, note ->
                                mainViewModel.addTransaction(amount, type, mode, category, dateMillis, formattedDate, note)
                            }
                        )
                    }
                    Screen.TambahKategori -> {
                        TambahKategoriScreen(
                            isPribadiMode = targetIsPribadiMode,
                            onBackClick = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil },
                            onSaveCategory = { newCategoryName, isPribadi ->
                                if (newCategoryName.isNotBlank()) {
                                    mainViewModel.addCategory(newCategoryName, isPribadi)
                                }
                                currentScreen = Screen.CatatTransaksi
                            }
                        )
                    }
                    Screen.ScanQr -> {
                        ScanQrFlow(
                            onBackToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil },
                            onSaveTransaction = { amount, title, categoryName ->
                                mainViewModel.addTransaction(
                                    amount = amount,
                                    type = "Pengeluaran",
                                    mode = "PRIBADI",
                                    category = categoryName,
                                    dateMillis = System.currentTimeMillis(),
                                    formattedDate = "Baru saja",
                                    note = title
                                )
                            }
                        )
                    }
                    Screen.TipsTrick -> {
                        TipsTrickContainerScreen(
                            initialArticleId = targetTipsArticleId,
                            onBackToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil }
                        )
                    }
                    Screen.Chatbot -> {
                        val activeChatMode by mainViewModel.activeChatContextMode.collectAsState()
                        val pribadiBalance = mainViewModel.getPribadiBalance()
                        val pribadiIncome = mainViewModel.getPribadiIncome()
                        val pribadiExpense = mainViewModel.getPribadiExpense()
                        val usahaProfit = mainViewModel.getUsahaProfit()
                        val usahaRevenue = mainViewModel.getUsahaRevenue()

                        ChatbotContainerScreen(
                            activeMode = activeChatMode,
                            pribadiBalance = pribadiBalance,
                            pribadiIncome = pribadiIncome,
                            pribadiExpense = pribadiExpense,
                            usahaProfit = usahaProfit,
                            usahaRevenue = usahaRevenue,
                            isCoobyPro = userProfile?.isPremium ?: false,
                            freeQuestionCount = userProfile?.chatUsageCount ?: 0,
                            onUpdateActiveMode = { mainViewModel.setActiveChatContextMode(it) },
                            onUpdateCoobyPro = {},
                            onUpdateFreeCount = { mainViewModel.incrementChatUsageCount() },
                            onVerifyPayment = { uri, title, amount, ctx, success, error ->
                                mainViewModel.verifyAndSavePaymentTransaction(uri, title, amount, ctx, success, error)
                            },
                            onNavigateToBeranda = { currentScreen = Screen.Dashboard },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToProfil = { currentScreen = Screen.Profil }
                        )
                    }
                    Screen.Profil -> {
                        ProfilContainerScreen(
                            fullName = fullName,
                            username = username,
                            nickname = nickname,
                            email = userEmail,
                            profileImageUri = profileImageUri,
                            photoBase64 = userProfile?.photoBase64 ?: "",
                            onUpdateProfile = { name, uname, nick, mail, newUri ->
                                profileImageUri = newUri
                                mainViewModel.updateProfile(name, uname, nick, mail)
                            },
                            onUpdatePhotoBase64 = { base64 ->
                                mainViewModel.updateProfilePhoto(base64)
                            },
                            onLogout = {
                                mainViewModel.logout {
                                    currentScreen = Screen.Login
                                }
                            },
                            onNavigateToBeranda = { currentScreen = Screen.Dashboard },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot }
                        )
                    }
                }
            }
        }
    }
}
