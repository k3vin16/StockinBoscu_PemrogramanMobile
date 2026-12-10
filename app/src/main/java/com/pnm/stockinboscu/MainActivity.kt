package com.pnm.stockinboscu

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.ChipGroup
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ProductEntity
import com.pnm.stockinboscu.ui.HomeDashboardHelper
import com.pnm.stockinboscu.ui.NotifikasiActivity
import com.pnm.stockinboscu.ui.ProductAdapter
import com.pnm.stockinboscu.ui.ProdukActivity
import com.pnm.stockinboscu.ui.ProfilActivity
import com.pnm.stockinboscu.ui.TransaksiActivity
import com.pnm.stockinboscu.utils.DailyInsightScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var lineChartPenjualan: LineChart
    private lateinit var swipeRefreshHome: SwipeRefreshLayout
    private lateinit var tvTotalPeriodeGrafik: TextView
    private lateinit var tvBadgeTrenGrafik: TextView

    // Filter Chips & Container Views
    private lateinit var chipFilterSemua: MaterialButton
    private lateinit var chipFilterStokMenipis: MaterialButton
    private lateinit var chipFilterTerlaris: MaterialButton
    private lateinit var layoutDashboardUtama: LinearLayout
    private lateinit var layoutFilterContent: LinearLayout
    private lateinit var tvFilterEmpty: TextView
    private lateinit var rvFilterProduk: RecyclerView
    private lateinit var filterAdapter: ProductAdapter

    private var selectedChartPeriod = "Harian"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        supportActionBar?.hide()

        // Inisialisasi komponen utama
        lineChartPenjualan = findViewById(R.id.lineChartPenjualan)
        swipeRefreshHome = findViewById(R.id.swipeRefreshHome)
        tvTotalPeriodeGrafik = findViewById(R.id.tvTotalPeriodeGrafik)
        tvBadgeTrenGrafik = findViewById(R.id.tvBadgeTrenGrafik)

        // Filter chips & result containers
        chipFilterSemua = findViewById(R.id.chipFilterSemua)
        chipFilterStokMenipis = findViewById(R.id.chipFilterStokMenipis)
        chipFilterTerlaris = findViewById(R.id.chipFilterTerlaris)
        layoutDashboardUtama = findViewById(R.id.layoutDashboardUtama)
        layoutFilterContent = findViewById(R.id.layoutFilterContent)
        tvFilterEmpty = findViewById(R.id.tvFilterEmpty)
        rvFilterProduk = findViewById(R.id.rvFilterProduk)

        // Setup Filter Adapter & RecyclerView
        filterAdapter = ProductAdapter(emptyList())
        rvFilterProduk.layoutManager = LinearLayoutManager(this)
        rvFilterProduk.adapter = filterAdapter

        // Setup navigasi, filter periode grafik, filter chips, dan animasi UI
        setupBottomNavigation()
        setupChartPeriodFilter()
        setupCategoryFilterChips()
        setupHeaderActions()
        setupPullToRefresh()
        triggerDashboardAnimations()

        // Jadwalkan Notifikasi Insight Harian (Setiap 00:00 WIB)
        DailyInsightScheduler.scheduleDailyInsight(this)

        // Minta Izin Notifikasi untuk Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
            }
        }

        // Muat data dashboard dari Room Database & SharedPreferences
        loadDashboardData()
        updateChartData(selectedChartPeriod)
    }

    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav?.menu?.findItem(R.id.nav_beranda)?.isChecked = true

        loadDashboardData()
        updateChartData(selectedChartPeriod)
    }

    private fun triggerDashboardAnimations() {
        val headerBeranda = findViewById<View>(R.id.headerBeranda)
        val cardStatTransaksi = findViewById<MaterialCardView>(R.id.cardStatTransaksi)
        val cardStatProduk = findViewById<MaterialCardView>(R.id.cardStatProduk)
        val badgeNotifikasi = findViewById<View>(R.id.badgeNotifikasi)
        val ivAiSparkle = findViewById<ImageView>(R.id.ivAiSparkle)
        val btnLihatAnalisisLengkap = findViewById<MaterialButton>(R.id.btnLihatAnalisisLengkap)

        HomeDashboardHelper.runEntranceAnimations(headerBeranda, cardStatTransaksi, cardStatProduk)
        HomeDashboardHelper.startAmbientAnimations(badgeNotifikasi, ivAiSparkle)
        HomeDashboardHelper.applyPressScaleEffect(btnLihatAnalisisLengkap)
    }

    private fun setupHeaderActions() {
        val btnNotifikasi = findViewById<View>(R.id.btnNotifikasi)
        btnNotifikasi.setOnClickListener {
            startActivity(Intent(this, NotifikasiActivity::class.java))
        }

        val btnLihatAnalisisLengkap = findViewById<MaterialButton>(R.id.btnLihatAnalisisLengkap)
        btnLihatAnalisisLengkap.setOnClickListener {
            startActivity(Intent(this, com.pnm.stockinboscu.ui.AiChatActivity::class.java))
        }

        val ivAiSparkle = findViewById<ImageView>(R.id.ivAiSparkle)
        ivAiSparkle?.setOnClickListener {
            startActivity(Intent(this, com.pnm.stockinboscu.ui.AiChatActivity::class.java))
        }

        val btnMulaiTransaksiHero = findViewById<MaterialButton>(R.id.btnMulaiTransaksiHero)
        btnMulaiTransaksiHero.setOnClickListener {
            startActivity(Intent(this, TransaksiActivity::class.java))
        }
    }

    private fun showAiInsightBottomSheet() {
        val dialogView = layoutInflater.inflate(R.layout.bottom_sheet_ai_insight, null)
        val dialog = com.google.android.material.bottomsheet.BottomSheetDialog(this)
        dialog.setContentView(dialogView)

        val tvAiHealthScore = dialogView.findViewById<TextView>(R.id.tvAiHealthScore)
        val tvAiModal = dialogView.findViewById<TextView>(R.id.tvAiModal)
        val tvAiProfit = dialogView.findViewById<TextView>(R.id.tvAiProfit)
        val tvAiRecommendations = dialogView.findViewById<TextView>(R.id.tvAiRecommendations)
        val btnCloseAi = dialogView.findViewById<TextView>(R.id.btnCloseAi)
        val btnRefreshAi = dialogView.findViewById<MaterialButton>(R.id.btnRefreshAi)
        val btnResetStats = dialogView.findViewById<MaterialButton>(R.id.btnResetStats)

        val userPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""

        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(this@MainActivity)
            val products = db.productDao().getAllProductsSync(currentUsername)
            val lowStock = products.filter { it.stok <= 5 }

            var totalModal = 0L
            for (p in products) {
                totalModal += (p.hargaBeli.toLong() * p.stok)
            }

            val transPrefs = getSharedPreferences("TRANSACTIONS_PREFS_$currentUsername", MODE_PRIVATE)
            val totalProfit = transPrefs.getLong("ALL_TIME_PROFIT", 0L)

            val healthScore = if (products.isEmpty()) {
                "100% (Sangat Baik)"
            } else {
                val safeRatio = (products.size - lowStock.size).toFloat() / products.size
                val score = (safeRatio * 100).toInt().coerceIn(0, 100)
                "$score% (${if (score >= 80) "Sangat Baik" else if (score >= 50) "Cukup" else "Perlu Restock"})"
            }

            val recText = StringBuilder()
            if (lowStock.isNotEmpty()) {
                recText.append("• Terdapat ${lowStock.size} produk dengan stok menipis (<= 5 pcs).\n")
                recText.append("• Segera isi ulang ${lowStock.first().namaProduk} agar transaksi lancar.")
            } else {
                recText.append("• Seluruh stok produk dalam kondisi aman.\n")
                recText.append("• Pertahankan ketersediaan barang terlaris Anda.")
            }

            withContext(Dispatchers.Main) {
                tvAiHealthScore.text = healthScore
                tvAiModal.text = formatRupiah(totalModal)
                tvAiProfit.text = formatRupiah(totalProfit)
                tvAiRecommendations.text = recText.toString()
            }
        }

        btnCloseAi?.setOnClickListener { dialog.dismiss() }

        btnRefreshAi?.setOnClickListener {
            dialog.dismiss()
            loadDashboardData()
            android.widget.Toast.makeText(this, "Analisis AI Diperbarui!", android.widget.Toast.LENGTH_SHORT).show()
        }

        btnResetStats?.setOnClickListener {
            val prefsTrans = getSharedPreferences("TRANSACTIONS_PREFS_$currentUsername", MODE_PRIVATE)
            prefsTrans.edit().clear().apply()
            dialog.dismiss()
            loadDashboardData()
            updateChartData(selectedChartPeriod)
            android.widget.Toast.makeText(this, "Statistik transaksi di-reset ke 0", android.widget.Toast.LENGTH_SHORT).show()
        }

        dialog.show()
    }

    private fun setupPullToRefresh() {
        swipeRefreshHome.setColorSchemeColors(Color.parseColor("#0A9B54"))
        swipeRefreshHome.setOnRefreshListener {
            loadDashboardData()
            updateChartData(selectedChartPeriod)
            swipeRefreshHome.isRefreshing = false
        }
    }

    private fun setupCategoryFilterChips() {
        chipFilterSemua.setOnClickListener {
            applyFilterChipStyles(chipFilterSemua, chipFilterStokMenipis, chipFilterTerlaris)
            layoutDashboardUtama.visibility = View.VISIBLE
            layoutFilterContent.visibility = View.GONE
        }

        chipFilterStokMenipis.setOnClickListener {
            applyFilterChipStyles(chipFilterStokMenipis, chipFilterSemua, chipFilterTerlaris)
            layoutDashboardUtama.visibility = View.GONE
            layoutFilterContent.visibility = View.VISIBLE
            loadFilteredProducts("STOK_MENIPIS")
        }

        chipFilterTerlaris.setOnClickListener {
            applyFilterChipStyles(chipFilterTerlaris, chipFilterSemua, chipFilterStokMenipis)
            layoutDashboardUtama.visibility = View.GONE
            layoutFilterContent.visibility = View.VISIBLE
            loadFilteredProducts("TERLARIS")
        }
    }

    private fun applyFilterChipStyles(
        activeBtn: MaterialButton,
        inactiveBtn1: MaterialButton,
        inactiveBtn2: MaterialButton
    ) {
        val activeBg = ColorStateList.valueOf(Color.parseColor("#0A2A1B"))
        val inactiveBg = ColorStateList.valueOf(Color.WHITE)

        activeBtn.backgroundTintList = activeBg
        activeBtn.setTextColor(Color.WHITE)
        activeBtn.strokeWidth = 0

        inactiveBtn1.backgroundTintList = inactiveBg
        inactiveBtn1.setTextColor(Color.parseColor("#0A2A1B"))
        inactiveBtn1.strokeWidth = 2
        inactiveBtn1.strokeColor = ColorStateList.valueOf(Color.parseColor("#E5E7EB"))

        inactiveBtn2.backgroundTintList = inactiveBg
        inactiveBtn2.setTextColor(Color.parseColor("#0A2A1B"))
        inactiveBtn2.strokeWidth = 2
        inactiveBtn2.strokeColor = ColorStateList.valueOf(Color.parseColor("#E5E7EB"))
    }

    private fun loadFilteredProducts(filterType: String) {
        val userPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""

        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(this@MainActivity)
            val allProducts = db.productDao().getAllProductsSync(currentUsername)

            val filteredList: List<ProductEntity> = when (filterType) {
                "STOK_MENIPIS" -> allProducts.filter { it.stok <= 5 }
                "TERLARIS" -> allProducts.sortedBy { it.stok } // Urutkan dari stok terendah / paling banyak terjual
                else -> allProducts
            }

            withContext(Dispatchers.Main) {
                if (filterType == "STOK_MENIPIS") {
                    if (filteredList.isEmpty()) {
                        tvFilterEmpty.text = "Tidak ada produk dengan stok menipis"
                        tvFilterEmpty.visibility = View.VISIBLE
                        rvFilterProduk.visibility = View.GONE
                    } else {
                        tvFilterEmpty.visibility = View.GONE
                        rvFilterProduk.visibility = View.VISIBLE
                        filterAdapter.updateData(filteredList)
                    }
                } else if (filterType == "TERLARIS") {
                    if (filteredList.isEmpty()) {
                        tvFilterEmpty.text = "Belum ada data produk terlaris"
                        tvFilterEmpty.visibility = View.VISIBLE
                        rvFilterProduk.visibility = View.GONE
                    } else {
                        tvFilterEmpty.visibility = View.GONE
                        rvFilterProduk.visibility = View.VISIBLE
                        filterAdapter.updateData(filteredList)
                    }
                }
            }
        }
    }

    private fun loadDashboardData() {
        val tvNamaTokoBeranda = findViewById<TextView>(R.id.tvNamaTokoBeranda)
        val tvHaloUser = findViewById<TextView>(R.id.tvHaloUser)
        val tvTotalProduk = findViewById<TextView>(R.id.tvTotalProduk)
        val tvTotalPenjualan = findViewById<TextView>(R.id.tvTotalPenjualan)
        val tvTotalTransaksi = findViewById<TextView>(R.id.tvTotalTransaksi)
        val progressTargetHarian = findViewById<ProgressBar>(R.id.progressTargetHarian)
        val tvPersenTarget = findViewById<TextView>(R.id.tvPersenTarget)

        val tvAiSalesInsight = findViewById<TextView>(R.id.tvAiSalesInsight)
        val tvAiStockAlert = findViewById<TextView>(R.id.tvAiStockAlert)
        val tvAiRecommendation = findViewById<TextView>(R.id.tvAiRecommendation)

        // 1. Ambil nama user & nama toko dinamis dari SharedPreferences
        val prefsUser = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefsUser.getString("LOGGED_IN_USER", "") ?: ""

        val prefsStore = getSharedPreferences("StockinBoscuPrefs", MODE_PRIVATE)
        val namaToko = prefsStore.getString("NAMA_TOKO_$currentUsername", null)
            ?: prefsStore.getString("NAMA_TOKO", "Toko Sumber Berkah") ?: "Toko Sumber Berkah"

        val usernameCapital = if (currentUsername.isNotEmpty()) {
            currentUsername.replaceFirstChar {
                if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
            }
        } else {
            "Pengguna"
        }

        val namaPemilik = prefsStore.getString("NAMA_PEMILIK_$currentUsername", usernameCapital) ?: usernameCapital

        tvHaloUser.text = "Halo, $namaPemilik"
        tvNamaTokoBeranda.text = "StockinBoscu • $namaToko"

        // 2. Muat data riwayat transaksi & stok Room secara asynchronous
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(this@MainActivity)
            val allProducts = db.productDao().getAllProductsSync(currentUsername)
            val totalProdukCount = allProducts.size
            val lowStockProducts = allProducts.filter { it.stok <= 5 }

            // Ambil data transaksi hari ini dari SharedPreferences khusus user
            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val transPrefs = getSharedPreferences("TRANSACTIONS_PREFS_$currentUsername", MODE_PRIVATE)

            val totalPenjualanHariIni = transPrefs.getInt("SALES_$todayKey", 0).toLong()
            val totalTransaksiHariIni = transPrefs.getInt("COUNT_$todayKey", 0)

            val targetHarian = 2000000L
            val persenTarget = if (totalPenjualanHariIni > 0) {
                ((totalPenjualanHariIni.toFloat() / targetHarian) * 100)
                    .toInt()
                    .coerceIn(0, 100)
            } else {
                0
            }

            withContext(Dispatchers.Main) {
                tvTotalProduk.text = totalProdukCount.toString()
                tvTotalTransaksi.text = totalTransaksiHariIni.toString()

                // Animasi Count-Up nominal penjualan
                HomeDashboardHelper.animateSalesCountUp(tvTotalPenjualan, totalPenjualanHariIni)

                // Update Progress Bar Target Harian
                progressTargetHarian.progress = persenTarget
                tvPersenTarget.text = "$persenTarget%"

                // AI Business Insight berdasarkan data riwayat transaksi & stok Room
                if (totalPenjualanHariIni > 0) {
                    tvAiSalesInsight.text =
                        "Penjualan hari ini mencapai ${formatRupiah(totalPenjualanHariIni)} dari $totalTransaksiHariIni transaksi."
                } else {
                    tvAiSalesInsight.text = "Belum ada transaksi penjualan hari ini."
                }

                if (lowStockProducts.isNotEmpty()) {
                    val itemPertama = lowStockProducts.first()
                    tvAiStockAlert.text =
                        "${itemPertama.namaProduk} tersisa ${itemPertama.stok} pcs (${lowStockProducts.size} produk perlu restock)."
                    tvAiRecommendation.text =
                        "Segera lakukan restock untuk ${itemPertama.namaProduk} agar tidak kehabisan stok saat transaksi."
                } else {
                    tvAiStockAlert.text = "Seluruh stok produk dalam kondisi aman (di atas 5 pcs)."
                    tvAiRecommendation.text =
                        "Pertahankan ketersediaan produk terlaris dan pantau tren penjualan harian."
                }
            }
        }
    }

    private fun setupChartPeriodFilter() {
        val chipGroupPeriode = findViewById<ChipGroup>(R.id.chipGroupPeriode)
        chipGroupPeriode.setOnCheckedStateChangeListener { _, checkedIds ->
            val selectedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            when (selectedId) {
                R.id.chipHarian -> {
                    selectedChartPeriod = "Harian"
                    updateChartData("Harian")
                }
                R.id.chipMingguan -> {
                    selectedChartPeriod = "Mingguan"
                    updateChartData("Mingguan")
                }
                R.id.chipBulanan -> {
                    selectedChartPeriod = "Bulanan"
                    updateChartData("Bulanan")
                }
                R.id.chipTahunan -> {
                    selectedChartPeriod = "Tahunan"
                    updateChartData("Tahunan")
                }
            }
        }
    }

    private fun updateChartData(periode: String) {
        val prefsUser = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefsUser.getString("LOGGED_IN_USER", "") ?: ""
        val transPrefs = getSharedPreferences("TRANSACTIONS_PREFS_$currentUsername", MODE_PRIVATE)

        val (entries, labels, totalText, trenText) = when (periode) {
            "Mingguan" -> {
                val allSales = transPrefs.getLong("ALL_TIME_SALES", 0L)
                val mggVal = (allSales / 4).toFloat()
                ChartDataBundle(
                    listOf(
                        Entry(0f, mggVal * 0.7f), Entry(1f, mggVal * 0.9f),
                        Entry(2f, mggVal * 0.8f), Entry(3f, mggVal * 1.1f)
                    ),
                    listOf("Mgg 1", "Mgg 2", "Mgg 3", "Mgg 4"),
                    "Total Periode: ${formatRupiah(allSales)}",
                    if (allSales > 0) "+100%" else "+0%"
                )
            }
            "Bulanan" -> {
                val allSales = transPrefs.getLong("ALL_TIME_SALES", 0L)
                val blnVal = (allSales / 6).toFloat()
                ChartDataBundle(
                    listOf(
                        Entry(0f, blnVal * 0.5f), Entry(1f, blnVal * 0.8f), Entry(2f, blnVal * 0.9f),
                        Entry(3f, blnVal * 1.0f), Entry(4f, blnVal * 1.2f), Entry(5f, blnVal * 1.1f)
                    ),
                    listOf("Jul", "Agu", "Sep", "Okt", "Nov", "Des"),
                    "Total Periode: ${formatRupiah(allSales)}",
                    if (allSales > 0) "+100%" else "+0%"
                )
            }
            "Tahunan" -> {
                val allSales = transPrefs.getLong("ALL_TIME_SALES", 0L)
                ChartDataBundle(
                    listOf(
                        Entry(0f, 0f), Entry(1f, 0f),
                        Entry(2f, 0f), Entry(3f, allSales.toFloat())
                    ),
                    listOf("2023", "2024", "2025", "2026"),
                    "Total Periode: ${formatRupiah(allSales)}",
                    if (allSales > 0) "+100%" else "+0%"
                )
            }
            else -> { // Harian (Default)
                val salesList = (0..6).map { i -> transPrefs.getInt("DAY_SALES_$i", 0).toFloat() }
                val totalSum = salesList.sum().toLong()
                val entries = salesList.mapIndexed { idx, value -> Entry(idx.toFloat(), value) }
                val labels = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

                ChartDataBundle(
                    entries,
                    labels,
                    "Total Periode: ${formatRupiah(totalSum)}",
                    if (totalSum > 0) "+100%" else "+0%"
                )
            }
        }

        tvTotalPeriodeGrafik.text = totalText
        tvBadgeTrenGrafik.text = trenText
        HomeDashboardHelper.setupSmoothAreaChart(this, lineChartPenjualan, entries, labels)
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView) ?: return
        bottomNav.menu.findItem(R.id.nav_beranda)?.isChecked = true

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> true
                R.id.nav_transaksi -> {
                    startActivity(Intent(this, TransaksiActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_produk -> {
                    startActivity(Intent(this, ProdukActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                R.id.nav_profil -> {
                    startActivity(Intent(this, ProfilActivity::class.java))
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    true
                }
                else -> false
            }
        }
    }

    private fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }
        return formatter.format(amount).replace("Rp", "Rp ")
    }

    private data class ChartDataBundle(
        val entries: List<Entry>,
        val labels: List<String>,
        val totalText: String,
        val trenText: String
    )
}
