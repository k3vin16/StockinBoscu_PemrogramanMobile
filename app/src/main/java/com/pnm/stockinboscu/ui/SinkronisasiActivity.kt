package com.pnm.stockinboscu.ui

import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SinkronisasiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sinkronisasi)
        supportActionBar?.hide()

        val btnBackSinkron = findViewById<ImageView>(R.id.btnBackSinkron)
        val tvTerakhirSinkron = findViewById<TextView>(R.id.tvTerakhirSinkron)
        val btnSinkronSekarang = findViewById<MaterialButton>(R.id.btnSinkronSekarang)
        val btnLihatLogSinkron = findViewById<MaterialButton>(R.id.btnLihatLogSinkron)

        val prefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)
        tvTerakhirSinkron.text = prefs.getString("LAST_SYNC", "Belum pernah sinkron")

        btnBackSinkron.setOnClickListener { finish() }

        btnSinkronSekarang.setOnClickListener {
            // 1. Cek Koneksi Internet
            val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            if (cm.activeNetwork == null) {
                val intentGagal = Intent(this, SinkronisasiGagalActivity::class.java).apply {
                    putExtra("PESAN_ERROR", "Tidak dapat terhubung ke server. Periksa koneksi internet Anda.")
                }
                startActivity(intentGagal)
                return@setOnClickListener
            }

            btnSinkronSekarang.isEnabled = false
            btnSinkronSekarang.text = "Menyinkronkan..."

            // 2. Proses Upload dari Room ke Firebase Firestore
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val userPrefs = getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE)
                    val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""

                    val dbRoom = AppDatabase.getDatabase(this@SinkronisasiActivity)
                    val firestore = FirebaseFirestore.getInstance()
                    val namaToko = prefs.getString("NAMA_TOKO", "Toko_Default") ?: "Toko_Default"

                    // Ambil semua data produk dari Room
                    val daftarProduk = dbRoom.productDao().getAllProductsSync(currentUsername)

                    // Kirim data produk ke koleksi "produk" di Firestore
                    for (produk in daftarProduk) {
                        val dataProduk = hashMapOf(
                            "barcode" to produk.barcode,
                            "namaProduk" to produk.namaProduk,
                            "hargaJual" to produk.hargaJual,
                            "stok" to produk.stok,
                            "toko" to namaToko,
                            "username" to currentUsername
                        )
                        // Gunakan barcode sebagai ID dokumen agar tidak duplikat saat disinkron ulang
                        firestore.collection("produk")
                            .document("${namaToko}_${produk.barcode}")
                            .set(dataProduk)
                            .await()
                    }

                    val waktuSekarang = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("in", "ID")).format(Date())
                    prefs.edit().putString("LAST_SYNC", waktuSekarang).apply()

                    withContext(Dispatchers.Main) {
                        tvTerakhirSinkron.text = waktuSekarang
                        btnSinkronSekarang.isEnabled = true
                        btnSinkronSekarang.text = "Sinkronisasi Sekarang"

                        // Arahkan ke halaman Sinkronisasi Berhasil
                        val intentSukses = Intent(this@SinkronisasiActivity, SinkronisasiBerhasilActivity::class.java).apply {
                            putExtra("TOTAL_TRANSAKSI", 0)
                            putExtra("TOTAL_PRODUK", daftarProduk.size)
                            putExtra("WAKTU_SINKRON", waktuSekarang)
                        }
                        startActivity(intentSukses)
                    }

                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        btnSinkronSekarang.isEnabled = true
                        btnSinkronSekarang.text = "Sinkronisasi Sekarang"

                        // Arahkan ke halaman Sinkronisasi Gagal jika server menolak / timeout
                        val intentGagal = Intent(this@SinkronisasiActivity, SinkronisasiGagalActivity::class.java).apply {
                            putExtra("PESAN_ERROR", e.localizedMessage ?: "Gagal mengirim data ke Firebase.")
                        }
                        startActivity(intentGagal)
                    }
                }
            }
        }

        btnLihatLogSinkron.setOnClickListener {
            val terakhir = tvTerakhirSinkron.text
            AlertDialog.Builder(this)
                .setTitle("Log Sinkronisasi")
                .setMessage("• Cloud Provider: Google Firebase\n• Database: Cloud Firestore\n• Status: Siap Sinkron\n• Terakhir Sinkron: $terakhir")
                .setPositiveButton("Tutup", null)
                .show()
        }
    }
}