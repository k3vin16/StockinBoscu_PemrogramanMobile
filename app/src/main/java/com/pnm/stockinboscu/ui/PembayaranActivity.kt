package com.pnm.stockinboscu.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PembayaranActivity : AppCompatActivity() {

    private var totalBelanja = 0
    private var totalItem = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pembayaran)
        supportActionBar?.hide()

        // Menangkap data tagihan yang dilempar dari TransaksiActivity
        totalBelanja = intent.getIntExtra("TOTAL_BELANJA", 0)
        totalItem = intent.getIntExtra("TOTAL_ITEM", 0)

        val btnBack = findViewById<ImageView>(R.id.btnBackPembayaran)
        val tvTotalHargaBesar = findViewById<TextView>(R.id.tvTotalHargaBesar)
        val tvTotalItemBesar = findViewById<TextView>(R.id.tvTotalItemBesar)

        val etUangTunai = findViewById<EditText>(R.id.etUangTunai)
        val tvRincianTotalBelanja = findViewById<TextView>(R.id.tvRincianTotalBelanja)
        val tvRincianUangTunai = findViewById<TextView>(R.id.tvRincianUangTunai)
        val tvKembalian = findViewById<TextView>(R.id.tvKembalian)

        val btnBayar = findViewById<MaterialButton>(R.id.btnBayar)
        val btnBarangLain = findViewById<MaterialButton>(R.id.btnBarangLain)

        // Mesin pemformat angka ke Rupiah
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val strTotalBelanja = formatRupiah.format(totalBelanja).replace("Rp", "Rp ")

        // Tempelkan nominal tagihan ke layar
        tvTotalHargaBesar.text = strTotalBelanja
        tvTotalItemBesar.text = "$totalItem item"
        tvRincianTotalBelanja.text = strTotalBelanja

        // Tombol kembali dan tambah barang lain (fungsinya sama-sama balik ke halaman sebelumnya)
        btnBack.setOnClickListener { finish() }
        btnBarangLain.setOnClickListener { finish() }

        // Sensor pengetikan pintar (Real-time Calculator)
        etUangTunai.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val input = s.toString().trim()
                val uangTunai = if (input.isNotEmpty()) input.toIntOrNull() ?: 0 else 0

                // Render nominal uang tunai ke format Rupiah
                tvRincianUangTunai.text = formatRupiah.format(uangTunai).replace("Rp", "Rp ")

                // Logika kalkulasi kembalian
                val kembalian = uangTunai - totalBelanja

                if (kembalian >= 0) {
                    tvKembalian.text = formatRupiah.format(kembalian).replace("Rp", "Rp ")
                    tvKembalian.setTextColor(Color.parseColor("#0A9B54")) // Hijau (Aman)
                } else {
                    tvKembalian.text = "Uang kurang!"
                    tvKembalian.setTextColor(Color.parseColor("#F43F5E")) // Merah (Kurang)
                }
            }
        })

        // Validasi pamungkas saat tombol Bayar ditekan
        btnBayar.setOnClickListener {
            val input = etUangTunai.text.toString().trim()
            val uangTunai = if (input.isNotEmpty()) input.toIntOrNull() ?: 0 else 0

            if (uangTunai < totalBelanja) {
                Toast.makeText(this, "Uang pembayaran masih kurang, boscu!", Toast.LENGTH_SHORT).show()
                etUangTunai.requestFocus()
            } else {
                val cartBarcodes = intent.getStringArrayListExtra("CART_BARCODES")
                val cartQtys = intent.getIntegerArrayListExtra("CART_QTYS")

                val prefsUser = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
                val currentUsername = prefsUser.getString("LOGGED_IN_USER", "") ?: ""

                lifecycleScope.launch {
                    var transactionCost = 0L
                    val transactionRevenue = totalBelanja.toLong()

                    // Reduce product stock in Room Database & Calculate transaction cost
                    if (cartBarcodes != null && cartQtys != null && cartBarcodes.size == cartQtys.size) {
                        val database = AppDatabase.getDatabase(this@PembayaranActivity)
                        val productDao = database.productDao()

                        for (i in cartBarcodes.indices) {
                            val barcode = cartBarcodes[i]
                            val qty = cartQtys[i]
                            val product = productDao.getProductByBarcode(barcode, currentUsername)
                            if (product != null) {
                                transactionCost += (product.hargaBeli.toLong() * qty)
                                val stokBaru = maxOf(0, product.stok - qty)
                                product.stok = stokBaru
                                productDao.updateProduct(product)
                            }
                        }
                    }

                    val transactionProfit = maxOf(0L, transactionRevenue - transactionCost)

                    // Catat transaksi live & profit kumulatif per akun ke SharedPreferences
                    val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                    val calendar = Calendar.getInstance()
                    val dayOfWeekIndex = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Mon=0..Sun=6

                    val prefs = getSharedPreferences("TRANSACTIONS_PREFS_$currentUsername", MODE_PRIVATE)
                    val currentTodaySales = prefs.getInt("SALES_$todayKey", 0)
                    val currentTodayCount = prefs.getInt("COUNT_$todayKey", 0)
                    val currentDaySales = prefs.getInt("DAY_SALES_$dayOfWeekIndex", 0)

                    val allTimeSales = prefs.getLong("ALL_TIME_SALES", 0L)
                    val allTimeProfit = prefs.getLong("ALL_TIME_PROFIT", 0L)
                    val allTimeCount = prefs.getInt("ALL_TIME_COUNT", 0)

                    prefs.edit()
                        .putInt("SALES_$todayKey", currentTodaySales + totalBelanja)
                        .putInt("COUNT_$todayKey", currentTodayCount + 1)
                        .putInt("DAY_SALES_$dayOfWeekIndex", currentDaySales + totalBelanja)
                        .putLong("ALL_TIME_SALES", allTimeSales + transactionRevenue)
                        .putLong("ALL_TIME_PROFIT", allTimeProfit + transactionProfit)
                        .putInt("ALL_TIME_COUNT", allTimeCount + 1)
                        .apply()

                    // Kirim Notifikasi Transaksi
                    com.pnm.stockinboscu.utils.NotificationHelper.kirimNotifikasi(
                        this@PembayaranActivity,
                        "Transaksi Berhasil 🎉",
                        "Transaksi senilai $strTotalBelanja ($totalItem item) berhasil diproses!",
                        "TRANSAKSI",
                        currentUsername
                    )

                    val intentSukses = Intent(this@PembayaranActivity, SuksesActivity::class.java)
                    intentSukses.putExtra("TOTAL_BAYAR", totalBelanja)
                    intentSukses.putExtra("TOTAL_ITEM", totalItem)
                    startActivity(intentSukses)
                    finish()
                }
            }
        }
    }
}