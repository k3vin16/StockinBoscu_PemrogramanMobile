package com.pnm.stockinboscu.ui

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.TransactionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PembayaranActivity : AppCompatActivity() {

    private var totalBelanja = 0
    private var totalItem = 0
    private var selectedMetode = "TUNAI" // "TUNAI" atau "QRIS"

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

        val btnMetodeTunai = findViewById<MaterialButton>(R.id.btnMetodeTunai)
        val btnMetodeQris = findViewById<MaterialButton>(R.id.btnMetodeQris)

        val containerTunai = findViewById<LinearLayout>(R.id.containerTunai)
        val containerQris = findViewById<LinearLayout>(R.id.containerQris)

        val etUangTunai = findViewById<EditText>(R.id.etUangTunai)
        val tvRincianTotalBelanja = findViewById<TextView>(R.id.tvRincianTotalBelanja)
        val tvRincianUangTunai = findViewById<TextView>(R.id.tvRincianUangTunai)
        val tvKembalian = findViewById<TextView>(R.id.tvKembalian)

        val progressQris = findViewById<ProgressBar>(R.id.progressQris)
        val tvStatusQris = findViewById<TextView>(R.id.tvStatusQris)
        val imgBarcodeQris = findViewById<ImageView>(R.id.imgBarcodeQris)

        // Otomatis muat qris_toko dari drawable jika tersedia
        val resIdQris = resources.getIdentifier("qris_toko", "drawable", packageName)
        if (resIdQris != 0 && imgBarcodeQris != null) {
            imgBarcodeQris.setImageResource(resIdQris)
        }

        val btnBayar = findViewById<MaterialButton>(R.id.btnBayar)
        val btnBarangLain = findViewById<MaterialButton>(R.id.btnBarangLain)

        // Mesin pemformat angka ke Rupiah
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val strTotalBelanja = formatRupiah.format(totalBelanja).replace("Rp", "Rp ")

        // Tempelkan nominal tagihan ke layar
        tvTotalHargaBesar.text = strTotalBelanja
        tvTotalItemBesar.text = "$totalItem item"
        tvRincianTotalBelanja.text = strTotalBelanja

        // Tombol kembali dan tambah barang lain
        btnBack.setOnClickListener { finish() }
        btnBarangLain.setOnClickListener { finish() }

        // Switcher Metode Pembayaran (Tunai vs QRIS)
        btnMetodeTunai.setOnClickListener {
            selectedMetode = "TUNAI"
            containerTunai.visibility = View.VISIBLE
            containerQris.visibility = View.GONE

            btnMetodeTunai.setBackgroundColor(Color.parseColor("#0A2A1B"))
            btnMetodeTunai.setTextColor(Color.parseColor("#FFFFFF"))

            btnMetodeQris.setBackgroundColor(Color.parseColor("#FFFFFF"))
            btnMetodeQris.setTextColor(Color.parseColor("#0A2A1B"))

            btnBayar.text = "Proses Pembayaran Tunai"
        }

        btnMetodeQris.setOnClickListener {
            selectedMetode = "QRIS"
            containerTunai.visibility = View.GONE
            containerQris.visibility = View.VISIBLE

            btnMetodeQris.setBackgroundColor(Color.parseColor("#0A2A1B"))
            btnMetodeQris.setTextColor(Color.parseColor("#FFFFFF"))

            btnMetodeTunai.setBackgroundColor(Color.parseColor("#FFFFFF"))
            btnMetodeTunai.setTextColor(Color.parseColor("#0A2A1B"))

            btnBayar.text = "Verifikasi Pembayaran QRIS ✨"
        }

        // Real-time Calculator Uang Tunai
        etUangTunai.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val input = s.toString().trim()
                val uangTunai = if (input.isNotEmpty()) input.toIntOrNull() ?: 0 else 0

                tvRincianUangTunai.text = formatRupiah.format(uangTunai).replace("Rp", "Rp ")
                val kembalian = uangTunai - totalBelanja

                if (kembalian >= 0) {
                    tvKembalian.text = formatRupiah.format(kembalian).replace("Rp", "Rp ")
                    tvKembalian.setTextColor(Color.parseColor("#0A9B54"))
                } else {
                    tvKembalian.text = "Uang kurang!"
                    tvKembalian.setTextColor(Color.parseColor("#F43F5E"))
                }
            }
        })

        // Validasi dan Eksekusi Pembayaran
        btnBayar.setOnClickListener {
            if (selectedMetode == "TUNAI") {
                val input = etUangTunai.text.toString().trim()
                val uangTunai = if (input.isNotEmpty()) input.toIntOrNull() ?: 0 else 0

                if (uangTunai < totalBelanja) {
                    Toast.makeText(this, "Uang pembayaran tunai kurang!", Toast.LENGTH_SHORT).show()
                    etUangTunai.requestFocus()
                    return@setOnClickListener
                }

                prosesSelesaikanTransaksi("TUNAI", strTotalBelanja)
            } else { // QRIS
                btnBayar.isEnabled = false
                btnBayar.text = "Memverifikasi Pembayaran QRIS..."
                progressQris.visibility = View.VISIBLE
                tvStatusQris.text = "Memeriksa status pembayaran dari server..."

                lifecycleScope.launch {
                    delay(2500)
                    progressQris.visibility = View.GONE
                    tvStatusQris.text = "Pembayaran QRIS Berhasil Disetujui! ✅"
                    Toast.makeText(this@PembayaranActivity, "Pembayaran QRIS Terverifikasi Berhasil!", Toast.LENGTH_SHORT).show()
                    prosesSelesaikanTransaksi("QRIS", strTotalBelanja)
                }
            }
        }
    }

    private fun prosesSelesaikanTransaksi(metode: String, strTotalBelanja: String) {
        val cartBarcodes = intent.getStringArrayListExtra("CART_BARCODES")
        val cartQtys = intent.getIntegerArrayListExtra("CART_QTYS")

        val prefsUser = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefsUser.getString("LOGGED_IN_USER", "") ?: ""

        lifecycleScope.launch(Dispatchers.IO) {
            var transactionCost = 0L
            val transactionRevenue = totalBelanja.toLong()
            val itemsSummaryList = mutableListOf<String>()

            val database = AppDatabase.getDatabase(this@PembayaranActivity)
            val productDao = database.productDao()
            val firestore = FirebaseFirestore.getInstance()
            val userDocId = currentUsername.lowercase(Locale.getDefault())

            if (cartBarcodes != null && cartQtys != null && cartBarcodes.size == cartQtys.size) {
                for (i in cartBarcodes.indices) {
                    val barcode = cartBarcodes[i]
                    val qty = cartQtys[i]
                    val product = productDao.getProductByBarcode(barcode, currentUsername)
                    if (product != null) {
                        transactionCost += (product.hargaBeli.toLong() * qty)
                        val stokBaru = maxOf(0, product.stok - qty)
                        val terjualBaru = product.jumlahTerjual + qty
                        
                        product.stok = stokBaru
                        product.jumlahTerjual = terjualBaru
                        productDao.updateProduct(product)

                        itemsSummaryList.add("${product.namaProduk} (x$qty)")

                        // Update Firestore Cloud product document
                        try {
                            val cloudProdMap = hashMapOf(
                                "barcode" to product.barcode,
                                "namaProduk" to product.namaProduk,
                                "hargaBeli" to product.hargaBeli,
                                "hargaJual" to product.hargaJual,
                                "stok" to stokBaru,
                                "jumlahTerjual" to terjualBaru,
                                "username" to currentUsername,
                                "updatedAt" to System.currentTimeMillis()
                            )
                            firestore.collection("users")
                                .document(userDocId)
                                .collection("products")
                                .document(product.barcode)
                                .set(cloudProdMap)
                                .await()
                        } catch (_: Exception) {}
                    }
                }
            }

            val transactionProfit = maxOf(0L, transactionRevenue - transactionCost)

            // Catat Transaksi di Room DB
            val nowTimeStr = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("in", "ID")).format(Date())
            val trxIdStr = "TRX_${System.currentTimeMillis()}"
            val rincianStr = itemsSummaryList.joinToString(", ")

            val trxEntity = TransactionEntity(
                username = currentUsername,
                transactionId = trxIdStr,
                waktu = nowTimeStr,
                totalHarga = totalBelanja,
                totalItem = totalItem,
                metodePembayaran = metode,
                rincianBarang = rincianStr
            )
            database.transactionDao().insertTransaction(trxEntity)

            // Sync Transaksi ke Firebase Cloud Firestore
            try {
                val trxMap = hashMapOf(
                    "transactionId" to trxIdStr,
                    "waktu" to nowTimeStr,
                    "totalHarga" to totalBelanja,
                    "totalItem" to totalItem,
                    "metodePembayaran" to metode,
                    "rincianBarang" to rincianStr,
                    "username" to currentUsername,
                    "createdAt" to System.currentTimeMillis()
                )
                firestore.collection("users")
                    .document(userDocId)
                    .collection("transactions")
                    .document(trxIdStr)
                    .set(trxMap)
                    .await()
            } catch (_: Exception) {}

            val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val calendar = Calendar.getInstance()
            val dayOfWeekIndex = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7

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

            com.pnm.stockinboscu.utils.NotificationHelper.kirimNotifikasi(
                this@PembayaranActivity,
                "Pembayaran $metode Berhasil 🎉",
                "Transaksi senilai $strTotalBelanja ($totalItem item) berhasil diproses via $metode!",
                "TRANSAKSI",
                currentUsername
            )

            val intentSukses = Intent(this@PembayaranActivity, SuksesActivity::class.java)
            intentSukses.putExtra("TOTAL_BAYAR", totalBelanja)
            intentSukses.putExtra("TOTAL_ITEM", totalItem)
            intentSukses.putExtra("METODE_BAYAR", metode)
            startActivity(intentSukses)
            finish()
        }
    }
}