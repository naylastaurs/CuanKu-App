package com.example.cuankudraft

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.cuankudraft.ui.theme.CuankuDraftTheme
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
                var currentScreen by remember { mutableStateOf(Screen.Onboarding) }
                var targetIsPribadiMode by remember { mutableStateOf(true) }
                var targetTipsArticleId by remember { mutableStateOf<Int?>(null) }

                // CoobyAI State
                var isCoobyPro by remember { mutableStateOf(false) }
                var freeQuestionCount by remember { mutableIntStateOf(0) }

                // App-level state for User Profile
                var fullName by remember { mutableStateOf("Nayla Siti Taurissa") }
                var username by remember { mutableStateOf("naylataurissa") }
                var nickname by remember { mutableStateOf("Nayla") }
                var userEmail by remember { mutableStateOf("naylasititaurissa@gmail.com") }
                var profileImageUri by remember { mutableStateOf<Uri?>(null) }

                // App-level state for total balance & recent transactions
                var totalBalance by remember { mutableLongStateOf(2500000L) }

                val dashboardTransactions = remember {
                    mutableStateListOf(
                        DashboardTransactionData("Bensin", "Tadi Siang, 14:20", "-Rp20.000", false, DashboardCategoryType.TRANSPORT),
                        DashboardTransactionData("Transfer Masuk", "Kemarin, 09:15", "+Rp 1.000.000", true, DashboardCategoryType.BANK),
                        DashboardTransactionData("Ayam Geprek", "2 hari lalu, 12:30", "-Rp 10.000", false, DashboardCategoryType.FOOD)
                    )
                }

                // Dynamic Category Lists
                val pribadiCategories = remember {
                    mutableStateListOf("Makanan", "Belanja", "Transport", "Tagihan", "Lifestyle", "Kesehatan", "Edukasi")
                }

                val usahaCategories = remember {
                    mutableStateListOf("Stok Barang", "Pembelian", "Distribusi", "Tagihan", "Operasional", "Kesehatan", "Gaji")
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
                                nickname = name
                                userEmail = email
                                currentScreen = Screen.Dashboard
                            },
                            onNavigateToForgotPassword = { currentScreen = Screen.ForgotPassword }
                        )
                    }
                    Screen.Login -> {
                        AuthScreen(
                            initialIsLogin = true,
                            onAuthSuccess = { name, email ->
                                nickname = name
                                userEmail = email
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
                        DashboardScreen(
                            totalBalance = totalBalance,
                            userName = nickname,
                            recentTransactions = dashboardTransactions,
                            onNavigateToScanQr = { currentScreen = Screen.ScanQr },
                            onNavigateToStatistik = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToLaporanList = { currentScreen = Screen.Laporan },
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
                            onNavigateToProfil = { currentScreen = Screen.Profil }
                        )
                    }
                    Screen.Laporan -> {
                        LaporanScreen(
                            onBackClick = { currentScreen = Screen.Statistik },
                            onNavigateToCatatTransaksi = { currentScreen = Screen.CatatTransaksi },
                            onNavigateToDashboard = { currentScreen = Screen.Dashboard },
                            onNavigateToChatbot = { currentScreen = Screen.Chatbot },
                            onNavigateToProfil = { currentScreen = Screen.Profil }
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
                            usahaCategories = usahaCategories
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
                                    if (isPribadi) {
                                        if (!pribadiCategories.contains(newCategoryName)) {
                                            pribadiCategories.add(newCategoryName)
                                        }
                                    } else {
                                        if (!usahaCategories.contains(newCategoryName)) {
                                            usahaCategories.add(newCategoryName)
                                        }
                                    }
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
                                totalBalance -= amount
                                val catType = when (categoryName) {
                                    "Transport" -> DashboardCategoryType.TRANSPORT
                                    "Belanja" -> DashboardCategoryType.SHOPPING
                                    else -> DashboardCategoryType.FOOD
                                }
                                val formattedAmount = NumberFormat.getInstance(Locale("id", "ID")).format(amount)
                                dashboardTransactions.add(
                                    0,
                                    DashboardTransactionData(
                                        title = title,
                                        timeInfo = "Baru saja",
                                        amountText = "-Rp $formattedAmount",
                                        isIncome = false,
                                        categoryType = catType
                                    )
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
                        ChatbotContainerScreen(
                            totalBalance = totalBalance,
                            totalUsahaProfit = 1345540L,
                            isCoobyPro = isCoobyPro,
                            freeQuestionCount = freeQuestionCount,
                            onUpdateCoobyPro = { isCoobyPro = it },
                            onUpdateFreeCount = { freeQuestionCount = it },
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
                            onUpdateProfile = { name, uname, nick, mail, newUri ->
                                fullName = name
                                username = uname
                                nickname = nick
                                userEmail = mail
                                profileImageUri = newUri
                            },
                            onLogout = { currentScreen = Screen.Login },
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
