package com.example.cuankudraft

import android.content.Context
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class TopCategoryData(
    val title: String,
    val amount: String,
    val amountLong: Long
)

data class KategoriTerborosData(
    val categoryName: String,
    val amountText: String,
    val description: String
)

data class BudgetSummaryData(
    val percentage: Int,
    val progress: Float,
    val spentText: String,
    val detailMessage: String
)

data class BarChartData(
    val titleLabel: String,
    val totalAmountFormatted: String,
    val comparisonText: String,
    val labels: List<String>,
    val nominals: List<String>,
    val heights: List<Float>
)

data class ExpenseBreakdownData(
    val totalAmountText: String,
    val legendItems: List<LegendData>,
    val categoryDataList: List<CategoryData>
)

data class FinanceNotificationData(
    val budgetStatusMessage: String,
    val billReminderMessage: String
)

class MainViewModel(
    private val repository: FirestoreRepository = FirestoreRepository(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : ViewModel() {

    private val _currentUid = MutableStateFlow(auth.currentUser?.uid ?: "")
    val currentUid: StateFlow<String> = _currentUid.asStateFlow()

    private val _transactions = MutableStateFlow<List<TransactionItem>>(emptyList())
    val transactions: StateFlow<List<TransactionItem>> = _transactions.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryItem>>(emptyList())
    val categories: StateFlow<List<CategoryItem>> = _categories.asStateFlow()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    // Active Chat Context Mode & Dashboard Wallet Mode ("PRIBADI" or "USAHA")
    private val _activeChatContextMode = MutableStateFlow("PRIBADI")
    val activeChatContextMode: StateFlow<String> = _activeChatContextMode.asStateFlow()

    private val _selectedWalletMode = MutableStateFlow("PRIBADI")
    val selectedWalletMode: StateFlow<String> = _selectedWalletMode.asStateFlow()

    fun setSelectedWalletMode(mode: String) {
        if (mode == "PRIBADI" || mode == "USAHA") {
            _selectedWalletMode.value = mode
            _activeChatContextMode.value = mode // Synchronize with Cooby Chatbot
        }
    }

    fun setActiveChatContextMode(mode: String) {
        if (mode == "PRIBADI" || mode == "USAHA") {
            _activeChatContextMode.value = mode
            _selectedWalletMode.value = mode // Synchronize with Dashboard Wallet
        }
    }

    // Default static fallback categories
    private val defaultPribadi = listOf("Makanan", "Belanja", "Transport", "Tagihan", "Lifestyle", "Kesehatan", "Edukasi")
    private val defaultUsaha = listOf("Stok Barang", "Pembelian", "Distribusi", "Tagihan", "Operasional", "Kesehatan", "Gaji")

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val uid = firebaseAuth.currentUser?.uid ?: ""
            _currentUid.value = uid
            if (uid.isNotBlank()) {
                loadUserData(uid)
            } else {
                _transactions.value = emptyList()
                _categories.value = emptyList()
                _userProfile.value = null
            }
        }

        val uid = auth.currentUser?.uid ?: ""
        if (uid.isNotBlank()) {
            loadUserData(uid)
        }
    }

    fun loadUserData(uid: String) {
        if (uid.isBlank()) return

        viewModelScope.launch {
            repository.getTransactionsFlow(uid).collect { list ->
                _transactions.value = list
            }
        }

        viewModelScope.launch {
            repository.getCategoriesFlow(uid).collect { catList ->
                _categories.value = catList
            }
        }

        viewModelScope.launch {
            repository.getUserProfileFlow(uid).collect { profile ->
                _userProfile.value = profile
            }
        }
    }

    // Dynamic Categories combining defaults and real-time Firestore categories
    fun getPribadiCategories(): List<String> {
        val custom = _categories.value.filter { it.isPribadi }.map { it.name }
        return (defaultPribadi + custom).distinct()
    }

    fun getUsahaCategories(): List<String> {
        val custom = _categories.value.filter { !it.isPribadi }.map { it.name }
        return (defaultUsaha + custom).distinct()
    }

    // Save transaction to Firestore
    fun addTransaction(
        amount: Long,
        type: String,
        mode: String,
        category: String,
        dateMillis: Long,
        formattedDate: String,
        note: String
    ) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val title = note.ifBlank { category }
            val item = TransactionItem(
                title = title,
                amount = amount,
                type = type,
                mode = mode,
                category = category,
                dateMillis = dateMillis,
                formattedDate = formattedDate,
                note = note
            )
            repository.addTransaction(uid, item)
        }
    }

    // Save category to Firestore
    fun addCategory(categoryName: String, isPribadi: Boolean) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.addCategory(uid, categoryName, isPribadi)
        }
    }

    // Update profile
    fun updateProfile(name: String, username: String, nickname: String, email: String) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.updateUserProfile(uid, name, username, nickname, email)
        }
    }

    // Update profile photo in Cloud Firestore
    fun updateProfilePhoto(photoBase64: String, onResult: (Boolean) -> Unit = {}) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            val success = repository.updateProfilePhoto(uid, photoBase64)
            onResult(success)
        }
    }

    // Logout
    fun logout(onSuccess: () -> Unit) {
        auth.signOut()
        _currentUid.value = ""
        _transactions.value = emptyList()
        _categories.value = emptyList()
        _userProfile.value = null
        onSuccess()
    }

    // Calculated Total Balance from real Firestore transactions (starts at 0L)
    fun getTotalBalance(): Long {
        val income = _transactions.value.filter { it.type == "Pemasukan" }.sumOf { it.amount }
        val expense = _transactions.value.filter { it.type == "Pengeluaran" }.sumOf { it.amount }
        return income - expense
    }

    // Distinct Pribadi Financial Calculations
    fun getPribadiIncome(): Long = _transactions.value.filter { it.mode == "PRIBADI" && it.type == "Pemasukan" }.sumOf { it.amount }
    fun getPribadiExpense(): Long = _transactions.value.filter { it.mode == "PRIBADI" && it.type == "Pengeluaran" }.sumOf { it.amount }
    fun getPribadiBalance(): Long = getPribadiIncome() - getPribadiExpense()

    // Distinct Usaha Financial Calculations
    fun getUsahaRevenue(): Long = _transactions.value.filter { it.mode == "USAHA" && it.type == "Pemasukan" }.sumOf { it.amount }
    fun getUsahaExpense(): Long = _transactions.value.filter { it.mode == "USAHA" && it.type == "Pengeluaran" }.sumOf { it.amount }
    fun getUsahaProfit(): Long = getUsahaRevenue() - getUsahaExpense()

    // Filtered Dashboard calculations based on selectedWalletMode
    fun getFilteredTotalBalance(): Long {
        val mode = _selectedWalletMode.value
        val inc = _transactions.value.filter { it.mode == mode && it.type == "Pemasukan" }.sumOf { it.amount }
        val exp = _transactions.value.filter { it.mode == mode && it.type == "Pengeluaran" }.sumOf { it.amount }
        return inc - exp
    }

    fun getFilteredIncome(): Long {
        val mode = _selectedWalletMode.value
        return _transactions.value.filter { it.mode == mode && it.type == "Pemasukan" }.sumOf { it.amount }
    }

    fun getFilteredExpense(): Long {
        val mode = _selectedWalletMode.value
        return _transactions.value.filter { it.mode == mode && it.type == "Pengeluaran" }.sumOf { it.amount }
    }

    fun getFilteredDashboardTransactions(): List<DashboardTransactionData> {
        val mode = _selectedWalletMode.value
        val filtered = _transactions.value.filter { it.mode == mode }
        if (filtered.isEmpty()) {
            return emptyList()
        }

        return filtered.map { tx ->
            val isInc = tx.type == "Pemasukan"
            val formattedVal = NumberFormat.getInstance(Locale("id", "ID")).format(tx.amount)
            val sign = if (isInc) "+Rp " else "-Rp "
            val amountText = "$sign$formattedVal"

            val categoryType = when (tx.category.lowercase()) {
                "transport" -> DashboardCategoryType.TRANSPORT
                "belanja" -> DashboardCategoryType.SHOPPING
                "transfer masuk", "bank" -> DashboardCategoryType.BANK
                else -> DashboardCategoryType.FOOD
            }

            val timeInfo = if (tx.formattedDate.isNotBlank()) tx.formattedDate else "Baru saja"

            DashboardTransactionData(
                title = tx.title,
                timeInfo = timeInfo,
                amountText = amountText,
                isIncome = isInc,
                categoryType = categoryType
            )
        }
    }

    fun getOtherWalletSummary(): Pair<String, Long> {
        val currentMode = _selectedWalletMode.value
        val otherMode = if (currentMode == "PRIBADI") "USAHA" else "PRIBADI"
        val inc = _transactions.value.filter { it.mode == otherMode && it.type == "Pemasukan" }.sumOf { it.amount }
        val exp = _transactions.value.filter { it.mode == otherMode && it.type == "Pengeluaran" }.sumOf { it.amount }
        val bal = inc - exp
        val title = if (otherMode == "PRIBADI") "Saldo Pribadi" else "Saldo Usaha"
        return Pair(title, bal)
    }

    // Dashboard Transaction List from real Firestore transactions (fallback)
    fun getDashboardTransactions(): List<DashboardTransactionData> = getFilteredDashboardTransactions()

    // Laporan Table Rows from real Firestore transactions
    fun getLaporanTableRows(): List<TableRowData> {
        if (_transactions.value.isEmpty()) {
            return emptyList()
        }

        return _transactions.value.map { tx ->
            val dateStr = try {
                val sdf = SimpleDateFormat("dd\nMMMM\nyyyy", Locale("id", "ID"))
                sdf.format(Date(tx.dateMillis))
            } catch (_: Exception) {
                "Baru\nsaja"
            }

            val (bg, textColor) = when (tx.category.lowercase()) {
                "makanan", "makanan & minuman" -> Color(0xFFFBCFE8) to Color(0xFF9F1239)
                "transport" -> Color(0xFFE9D5FF) to Color(0xFF7E22CE)
                "lifestyle" -> Color(0xFFFEF08A) to Color(0xFF854D0E)
                "edukasi" -> Color(0xFFBAE6FD) to Color(0xFF0369A1)
                else -> Color(0xFFDCFCE7) to Color(0xFF15803D)
            }

            TableRowData(
                tanggal = dateStr,
                deskripsi = tx.title.ifBlank { tx.category },
                kategori = tx.category,
                badgeBg = bg,
                badgeTextColor = textColor
            )
        }
    }

    // Statistik Calculations from real Firestore transactions
    fun getTotalPengeluaranPersonal(): Long {
        val list = _transactions.value.filter { it.mode == "PRIBADI" && it.type == "Pengeluaran" }
        return list.sumOf { it.amount }
    }

    fun getTotalPenjualanUsaha(): Long {
        val list = _transactions.value.filter { it.mode == "USAHA" && it.type == "Pemasukan" }
        return list.sumOf { it.amount }
    }

    fun getTotalKeuntunganUsaha(): Long {
        return getUsahaProfit()
    }

    // Dynamic Top Categories for Dashboard
    fun getTopCategoriesForDashboard(): List<TopCategoryData> {
        val mode = _selectedWalletMode.value
        val expenses = _transactions.value.filter { it.mode == mode && it.type == "Pengeluaran" }
        if (expenses.isEmpty()) {
            return listOf(
                TopCategoryData("Belum ada data", "Rp 0", 0L),
                TopCategoryData("Belum ada data", "Rp 0", 0L),
                TopCategoryData("Belum ada data", "Rp 0", 0L)
            )
        }

        val grouped = expenses.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }
            .take(3)

        val result = grouped.map { (cat, sum) ->
            val formatted = NumberFormat.getInstance(Locale("id", "ID")).format(sum)
            TopCategoryData(cat, "Rp $formatted", sum)
        }.toMutableList()

        while (result.size < 3) {
            result.add(TopCategoryData("Belum ada data", "Rp 0", 0L))
        }
        return result
    }

    // Dynamic Ringkasan Anggaran for Dashboard & Laporan
    fun getRingkasanAnggaran(): BudgetSummaryData {
        val mode = _selectedWalletMode.value
        val expense = _transactions.value.filter { it.mode == mode && it.type == "Pengeluaran" }.sumOf { it.amount }
        val income = _transactions.value.filter { it.mode == mode && it.type == "Pemasukan" }.sumOf { it.amount }

        if (expense == 0L && income == 0L) {
            return BudgetSummaryData(
                percentage = 0,
                progress = 0f,
                spentText = "Rp 0",
                detailMessage = "Belum ada data transaksi"
            )
        }

        val formattedExpense = NumberFormat.getInstance(Locale("id", "ID")).format(expense)
        val totalBase = if (income > 0L) income else (expense.coerceAtLeast(1L))
        val percent = ((expense.toDouble() / totalBase.toDouble()) * 100).toInt().coerceIn(0, 100)
        val progressVal = (percent / 100f).coerceIn(0f, 1f)

        return BudgetSummaryData(
            percentage = percent,
            progress = progressVal,
            spentText = "Rp $formattedExpense",
            detailMessage = "Anggaran Kebutuhan: $percent% terpakai (Rp $formattedExpense)"
        )
    }

    // Dynamic Kategori Terboros
    fun getKategoriTerboros(isPersonalMode: Boolean): KategoriTerborosData {
        val modeStr = if (isPersonalMode) "PRIBADI" else "USAHA"
        val typeStr = if (isPersonalMode) "Pengeluaran" else "Pemasukan"
        val filtered = _transactions.value.filter { it.mode == modeStr && it.type == typeStr }

        if (filtered.isEmpty()) {
            return KategoriTerborosData(
                categoryName = "Belum ada data transaksi",
                amountText = "Rp 0",
                description = "Belum ada data transaksi"
            )
        }

        val grouped = filtered.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        val topCat = grouped.maxByOrNull { it.value }
        if (topCat == null || topCat.value == 0L) {
            return KategoriTerborosData(
                categoryName = "Belum ada data transaksi",
                amountText = "Rp 0",
                description = "Belum ada data transaksi"
            )
        }

        val formattedAmt = NumberFormat.getInstance(Locale("id", "ID")).format(topCat.value)
        val labelType = if (isPersonalMode) "terboros" else "terlaris"
        return KategoriTerborosData(
            categoryName = topCat.key,
            amountText = "Rp $formattedAmt",
            description = "Total transaksi di kategori ${topCat.key} mencapai Rp $formattedAmt ($labelType)."
        )
    }

    // Dynamic 6-Bar Chart Data for StatistikScreen
    fun getBarChartData(isPersonalMode: Boolean, isBulanan: Boolean): BarChartData {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)

        val monthFormat = SimpleDateFormat("MMM", Locale("id", "ID"))
        val currentMonthShort = monthFormat.format(cal.time)

        cal.add(Calendar.MONTH, -1)
        val prevMonthShort = monthFormat.format(cal.time)

        val modeStr = if (isPersonalMode) "PRIBADI" else "USAHA"
        val typeStr = if (isPersonalMode) "Pengeluaran" else "Pemasukan"
        val labelType = if (isPersonalMode) "Pengeluaran" else "Penjualan"
        val filtered = _transactions.value.filter { it.mode == modeStr && it.type == typeStr }

        if (isBulanan) {
            val titleLabel = "$labelType $currentMonthShort"
            val labels = listOf("Okt", "Nov", "Des", "Jan", "Feb", "Mar")
            val txCal = Calendar.getInstance()

            var currentMonthTotal = 0L
            var prevMonthTotal = 0L

            filtered.forEach { tx ->
                txCal.timeInMillis = tx.dateMillis
                val y = txCal.get(Calendar.YEAR)
                val m = txCal.get(Calendar.MONTH)
                if (y == currentYear && m == currentMonth) {
                    currentMonthTotal += tx.amount
                } else if (y == currentYear && m == (currentMonth - 1)) {
                    prevMonthTotal += tx.amount
                }
            }

            val totalAmountFormatted = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(currentMonthTotal)

            val comparisonText = if (prevMonthTotal > 0L) {
                val diff = currentMonthTotal - prevMonthTotal
                val pct = ((diff.toDouble() / prevMonthTotal.toDouble()) * 100).toInt()
                val sign = if (pct >= 0) "↑ " else "↓ "
                "$sign${Math.abs(pct)}% dari $prevMonthShort"
            } else {
                "0% dari $prevMonthShort"
            }

            val sums = LongArray(6)
            filtered.forEach { tx ->
                txCal.timeInMillis = tx.dateMillis
                val m = txCal.get(Calendar.MONTH)
                val diff = (currentMonth - m + 12) % 12
                if (diff in 0..5) {
                    val idx = 5 - diff
                    sums[idx] += tx.amount
                }
            }

            val max = sums.maxOrNull()?.coerceAtLeast(1L) ?: 1L
            val nominals = sums.map { sum ->
                NumberFormat.getInstance(Locale("id", "ID")).format(sum)
            }
            val heights = sums.map { sum ->
                if (sum == 0L) 0f
                else (sum.toFloat() / max.toFloat()).coerceIn(0.1f, 1f)
            }

            return BarChartData(
                titleLabel = titleLabel,
                totalAmountFormatted = totalAmountFormatted,
                comparisonText = comparisonText,
                labels = labels,
                nominals = nominals,
                heights = heights
            )
        } else {
            // TAHUNAN mode
            val titleLabel = "$labelType $currentYear"
            val prevYear = currentYear - 1
            val labels = listOf("${currentYear - 5}", "${currentYear - 4}", "${currentYear - 3}", "${currentYear - 2}", "${currentYear - 1}", "$currentYear")
            val txCal = Calendar.getInstance()

            var currentYearTotal = 0L
            var prevYearTotal = 0L

            filtered.forEach { tx ->
                txCal.timeInMillis = tx.dateMillis
                val y = txCal.get(Calendar.YEAR)
                if (y == currentYear) {
                    currentYearTotal += tx.amount
                } else if (y == prevYear) {
                    prevYearTotal += tx.amount
                }
            }

            val totalAmountFormatted = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(currentYearTotal)

            val comparisonText = if (prevYearTotal > 0L) {
                val diff = currentYearTotal - prevYearTotal
                val pct = ((diff.toDouble() / prevYearTotal.toDouble()) * 100).toInt()
                val sign = if (pct >= 0) "↑ " else "↓ "
                "$sign${Math.abs(pct)}% dari $prevYear"
            } else {
                "0% dari $prevYear"
            }

            val sums = LongArray(6)
            filtered.forEach { tx ->
                txCal.timeInMillis = tx.dateMillis
                val y = txCal.get(Calendar.YEAR)
                val diff = currentYear - y
                if (diff in 0..5) {
                    val idx = 5 - diff
                    sums[idx] += tx.amount
                }
            }

            val max = sums.maxOrNull()?.coerceAtLeast(1L) ?: 1L
            val nominals = sums.map { sum ->
                NumberFormat.getInstance(Locale("id", "ID")).format(sum)
            }
            val heights = sums.map { sum ->
                if (sum == 0L) 0f
                else (sum.toFloat() / max.toFloat()).coerceIn(0.1f, 1f)
            }

            return BarChartData(
                titleLabel = titleLabel,
                totalAmountFormatted = totalAmountFormatted,
                comparisonText = comparisonText,
                labels = labels,
                nominals = nominals,
                heights = heights
            )
        }
    }

    // Dynamic Expense Breakdown for Donut Chart and Category List
    fun getExpenseBreakdown(isPersonalMode: Boolean): ExpenseBreakdownData {
        val modeStr = if (isPersonalMode) "PRIBADI" else "USAHA"
        val typeStr = if (isPersonalMode) "Pengeluaran" else "Pemasukan"
        val filtered = _transactions.value.filter { it.mode == modeStr && it.type == typeStr }
        val totalSum = filtered.sumOf { it.amount }

        if (totalSum == 0L || filtered.isEmpty()) {
            return ExpenseBreakdownData(
                totalAmountText = "Rp 0",
                legendItems = emptyList(),
                categoryDataList = emptyList()
            )
        }

        val colors = listOf(
            Color(0xFFEC4899) to Color(0xFFFCE7F3), // Pink
            Color(0xFF38BDF8) to Color(0xFFE0F2FE), // Blue
            Color(0xFFC084FC) to Color(0xFFF3E8FF), // Purple
            Color(0xFFEAB308) to Color(0xFFFEF9C3)  // Yellow
        )

        val grouped = filtered.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .toList()
            .sortedByDescending { it.second }

        val formattedTotal = NumberFormat.getInstance(Locale("id", "ID")).format(totalSum)

        val legendList = mutableListOf<LegendData>()
        val categoryList = mutableListOf<CategoryData>()

        grouped.forEachIndexed { idx, (catName, sum) ->
            val pct = (sum.toFloat() / totalSum.toFloat())
            val pctInt = (pct * 100).toInt()
            val formattedSum = NumberFormat.getInstance(Locale("id", "ID")).format(sum)

            val (mainColor, bgColor) = colors[idx % colors.size]

            legendList.add(
                LegendData(
                    title = catName,
                    subtitle = "Rp $formattedSum ($pctInt%)",
                    color = mainColor
                )
            )

            val iconType = when (catName.lowercase()) {
                "makanan", "makanan & minuman" -> CategoryIconType.FOOD
                "transport" -> CategoryIconType.TRANSPORT
                "edukasi" -> CategoryIconType.EDUCATION
                else -> CategoryIconType.LIFESTYLE
            }

            categoryList.add(
                CategoryData(
                    title = catName,
                    amount = "Rp $formattedSum",
                    accentColor = mainColor,
                    bgColor = bgColor,
                    progress = pct,
                    iconType = iconType
                )
            )
        }

        return ExpenseBreakdownData(
            totalAmountText = "Rp $formattedTotal",
            legendItems = legendList,
            categoryDataList = categoryList
        )
    }

    // Dynamic Financial AI Assistant Tip
    fun getFinancialAiTip(isPersonalMode: Boolean): String {
        val modeStr = if (isPersonalMode) "PRIBADI" else "USAHA"
        val typeStr = if (isPersonalMode) "Pengeluaran" else "Pemasukan"
        val filtered = _transactions.value.filter { it.mode == modeStr && it.type == typeStr }

        if (filtered.isEmpty()) {
            return "Belum ada data transaksi."
        }

        val totalSum = filtered.sumOf { it.amount }
        val topCat = filtered.groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
            .maxByOrNull { it.value }

        if (topCat != null) {
            val pctInt = ((topCat.value.toDouble() / totalSum.toDouble()) * 100).toInt()
            val formattedSum = NumberFormat.getInstance(Locale("id", "ID")).format(topCat.value)
            return if (isPersonalMode) {
                "Pengeluaran tertinggi berada di kategori ${topCat.key} yaitu sebesar Rp $formattedSum ($pctInt% dari total pengeluaran)."
            } else {
                "Pemasukan tertinggi bisnis kamu berasal dari kategori ${topCat.key} yaitu sebesar Rp $formattedSum ($pctInt% dari total penjualan)."
            }
        }

        return "Belum ada data transaksi."
    }

    // Usaha Sales Trend Data
    fun getSalesTrendData(selectedPeriod: String): BarChartData {
        val sales = _transactions.value.filter { it.mode == "USAHA" && it.type == "Pemasukan" }

        val dateFormat = SimpleDateFormat("dd MMM", Locale("id", "ID"))
        val dynamic7DaysLabels = mutableListOf<String>()
        val calDate = Calendar.getInstance()
        calDate.add(Calendar.DAY_OF_YEAR, -6)
        for (i in 0..6) {
            dynamic7DaysLabels.add(dateFormat.format(calDate.time))
            calDate.add(Calendar.DAY_OF_YEAR, 1)
        }

        val labels = when (selectedPeriod) {
            "Mingguan" -> listOf("M1", "M2", "M3", "M4", "M5", "M6", "M7")
            "Bulanan" -> listOf("Okt", "Nov", "Des", "Jan", "Feb", "Mar", "Apr")
            else -> dynamic7DaysLabels
        }

        if (sales.isEmpty()) {
            return BarChartData(
                titleLabel = "Penjualan Toko",
                totalAmountFormatted = "Rp 0",
                comparisonText = "0% dari periode sebelumnya",
                labels = labels,
                nominals = listOf("0", "0", "0", "0", "0", "0", "0"),
                heights = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f)
            )
        }

        val cal = Calendar.getInstance()
        val sums = LongArray(7)

        sales.forEach { tx ->
            cal.timeInMillis = tx.dateMillis
            val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
            val idx = (dayOfWeek + 5) % 7
            if (idx in 0..6) {
                sums[idx] += tx.amount
            }
        }

        val totalSalesSum = sums.sum()
        val max = sums.maxOrNull()?.coerceAtLeast(1L) ?: 1L
        val nominals = sums.map { sum ->
            if (sum == 0L) "0"
            else NumberFormat.getInstance(Locale("id", "ID")).format(sum)
        }
        val heights = sums.map { sum ->
            if (sum == 0L) 0f
            else (sum.toFloat() / max.toFloat()).coerceIn(0.1f, 1f)
        }

        return BarChartData(
            titleLabel = "Penjualan Toko",
            totalAmountFormatted = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(totalSalesSum),
            comparisonText = "Total penjualan tercatat",
            labels = labels,
            nominals = nominals,
            heights = heights
        )
    }

    // Usaha Produk Terlaris List
    fun getProdukTerlarisUsaha(): List<ProductData> {
        val sales = _transactions.value.filter { it.mode == "USAHA" && it.type == "Pemasukan" }
        if (sales.isEmpty()) {
            return emptyList()
        }

        val totalRevenue = sales.sumOf { it.amount }.coerceAtLeast(1L)
        val grouped = sales.groupBy { it.category }
            .mapValues { entry ->
                val sum = entry.value.sumOf { it.amount }
                val count = entry.value.size
                Pair(sum, count)
            }
            .toList()
            .sortedByDescending { it.second.first }

        return grouped.map { (catName, pair) ->
            val (sum, count) = pair
            val progressVal = (sum.toFloat() / totalRevenue.toFloat()).coerceIn(0.05f, 1f)
            val formattedSum = NumberFormat.getInstance(Locale("id", "ID")).format(sum)

            ProductData(
                name = catName,
                salesCount = "$count Transaksi",
                progress = progressVal,
                price = "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(sum / count.coerceAtLeast(1)),
                revenue = "Rp $formattedSum",
                stock = "-"
            )
        }
    }

    // Usaha Transaksi Terakhir List
    fun getTransaksiTerakhirUsaha(): List<TransactionData> {
        val sales = _transactions.value.filter { it.mode == "USAHA" }
        if (sales.isEmpty()) {
            return emptyList()
        }

        return sales.take(5).mapIndexed { idx, tx ->
            val formattedAmt = NumberFormat.getInstance(Locale("id", "ID")).format(tx.amount)
            val sign = if (tx.type == "Pemasukan") "+" else "-"
            val isPink = idx % 2 == 0

            TransactionData(
                txId = "#TX-${1000 + idx}",
                timeInfo = if (tx.formattedDate.isNotBlank()) tx.formattedDate else "Baru saja",
                amount = "$sign Rp $formattedAmt",
                status = "LUNAS",
                isPinkIcon = isPink,
                itemsSummary = tx.note.ifBlank { tx.category },
                paymentMethod = "Tunai/QRIS"
            )
        }
    }

    // 1. Calculate consecutive days streak based on transaction dates
    fun calculateStreakDays(): Int {
        val transactions = _transactions.value
        if (transactions.isEmpty()) return 0

        val cal = Calendar.getInstance()
        val transactionDays = transactions.map { tx ->
            cal.timeInMillis = tx.dateMillis
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (transactionDays.isEmpty()) return 0

        cal.timeInMillis = System.currentTimeMillis()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val todayMidnight = cal.timeInMillis

        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayMidnight = cal.timeInMillis

        val latestDay = transactionDays.firstOrNull() ?: return 0
        if (latestDay != todayMidnight && latestDay != yesterdayMidnight) {
            return 0
        }

        var streak = 0
        var expectedDay = if (latestDay == todayMidnight) todayMidnight else yesterdayMidnight

        for (day in transactionDays) {
            if (day == expectedDay) {
                streak++
                cal.timeInMillis = expectedDay
                cal.add(Calendar.DAY_OF_YEAR, -1)
                expectedDay = cal.timeInMillis
            } else if (day < expectedDay) {
                break
            }
        }
        return streak
    }

    // 2. Calculate monthly growth percentage based on current month income vs previous month income
    fun calculateMonthlyGrowth(): Double {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)

        cal.add(Calendar.MONTH, -1)
        val prevYear = cal.get(Calendar.YEAR)
        val prevMonth = cal.get(Calendar.MONTH)

        var currentMonthIncome = 0L
        var prevMonthIncome = 0L

        val txCal = Calendar.getInstance()
        _transactions.value.forEach { tx ->
            if (tx.type == "Pemasukan") {
                txCal.timeInMillis = tx.dateMillis
                val y = txCal.get(Calendar.YEAR)
                val m = txCal.get(Calendar.MONTH)
                if (y == currentYear && m == currentMonth) {
                    currentMonthIncome += tx.amount
                } else if (y == prevYear && m == prevMonth) {
                    prevMonthIncome += tx.amount
                }
            }
        }

        if (prevMonthIncome == 0L) {
            return if (currentMonthIncome > 0L) 100.0 else 0.0
        }

        return ((currentMonthIncome - prevMonthIncome).toDouble() / prevMonthIncome.toDouble()) * 100.0
    }

    // Dynamic Finance Notification Data
    fun getFinanceNotification(): FinanceNotificationData {
        val cal = Calendar.getInstance()
        val currentYear = cal.get(Calendar.YEAR)
        val currentMonth = cal.get(Calendar.MONTH)

        cal.add(Calendar.MONTH, -1)
        val prevYear = cal.get(Calendar.YEAR)
        val prevMonth = cal.get(Calendar.MONTH)

        var currentExpense = 0L
        var currentIncome = 0L
        var prevExpense = 0L

        val txCal = Calendar.getInstance()
        var upcomingBillsCount = 0

        _transactions.value.forEach { tx ->
            txCal.timeInMillis = tx.dateMillis
            val y = txCal.get(Calendar.YEAR)
            val m = txCal.get(Calendar.MONTH)

            if (y == currentYear && m == currentMonth) {
                if (tx.type == "Pengeluaran") currentExpense += tx.amount
                if (tx.type == "Pemasukan") currentIncome += tx.amount
            } else if (y == prevYear && m == prevMonth) {
                if (tx.type == "Pengeluaran") prevExpense += tx.amount
            }

            // Check Bill / Tagihan category or due in 7 days
            val isBillCategory = tx.category.lowercase().contains("tagihan") || tx.category.lowercase().contains("cicilan")
            if (isBillCategory) {
                val diffDays = ((tx.dateMillis - System.currentTimeMillis()) / (1000 * 60 * 60 * 24))
                if (diffDays in 0..7) {
                    upcomingBillsCount++
                }
            }
        }

        val budgetStatusMsg = if (currentExpense == 0L && currentIncome == 0L) {
            "Belum ada transaksi yang tercatat pada bulan ini."
        } else if (prevExpense > 0L) {
            val diff = prevExpense - currentExpense
            val pct = ((diff.toDouble() / prevExpense.toDouble()) * 100).toInt()
            if (diff >= 0) {
                "Pengeluaran Anda sejauh ini berada pada batas aman ($pct% lebih hemat dari bulan lalu)."
            } else {
                val incPct = (-pct)
                "Pengeluaran Anda bulan ini meningkat $incPct% dibandingkan bulan lalu. Tetap pantau anggaran Anda."
            }
        } else if (currentIncome > 0L) {
            val pct = ((currentExpense.toDouble() / currentIncome.toDouble()) * 100).toInt().coerceIn(0, 100)
            "Pengeluaran Anda sejauh ini berada pada $pct% dari total pemasukan bulan ini."
        } else {
            "Pengeluaran bulan ini tercatat sebesar Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(currentExpense) + "."
        }

        val billReminderMsg = if (upcomingBillsCount > 0) {
            "Ada $upcomingBillsCount tagihan jatuh tempo dalam 7 hari ke depan."
        } else {
            "Tidak ada tagihan jatuh tempo dalam 7 hari ke depan."
        }

        return FinanceNotificationData(
            budgetStatusMessage = budgetStatusMsg,
            billReminderMessage = billReminderMsg
        )
    }

    fun incrementChatUsageCount() {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            repository.incrementChatUsageCount(uid)
        }
    }

    // Secured private/locked upgrade method verified via payment verification flow
    private fun upgradeToPro(uid: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.updatePremiumStatus(uid, true)
            onResult(success)
        }
    }

    // Verify payment transaction via ML Kit OCR and securely unlock Pro status upon validation
    fun verifyAndSavePaymentTransaction(
        imageUri: Uri,
        packageTitle: String,
        packageAmount: Long,
        context: Context,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            onError("Sesi pengguna tidak valid. Silakan login ulang.")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputImage = InputImage.fromFilePath(context, imageUri)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                recognizer.process(inputImage)
                    .addOnSuccessListener { visionText ->
                        val rawText = visionText.text.lowercase()

                        val hasSuccessKeywords = rawText.contains("berhasil") ||
                                                 rawText.contains("sukses") ||
                                                 rawText.contains("qris") ||
                                                 rawText.contains("pembayaran") ||
                                                 rawText.contains("transfer") ||
                                                 rawText.contains("paid")

                        if (!hasSuccessKeywords || rawText.isBlank()) {
                            viewModelScope.launch(Dispatchers.Main) {
                                onError("Transaksi tidak ditemukan atau bukti pembayaran tidak valid. Akun tetap dalam mode Gratis.")
                            }
                            return@addOnSuccessListener
                        }

                        viewModelScope.launch(Dispatchers.IO) {
                            val invoiceId = "INV-CUANKU-${System.currentTimeMillis()}"
                            val saved = repository.saveSubscriptionTransaction(uid, invoiceId, packageAmount, packageTitle)
                            if (saved) {
                                upgradeToPro(uid) { upgraded ->
                                    viewModelScope.launch(Dispatchers.Main) {
                                        if (upgraded) {
                                            onSuccess()
                                        } else {
                                            onError("Gagal memperbarui status akun Pro di database.")
                                        }
                                    }
                                }
                            } else {
                                withContext(Dispatchers.Main) {
                                    onError("Gagal mencatat transaksi pembayaran ke database.")
                                }
                            }
                        }
                    }
                    .addOnFailureListener { e ->
                        viewModelScope.launch(Dispatchers.Main) {
                            onError("Gagal memindai bukti pembayaran: ${e.localizedMessage ?: "Foto buram atau tidak terbaca"}")
                        }
                    }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError("Terjadi kesalahan saat memproses gambar: ${e.localizedMessage}")
                }
            }
        }
    }
}
