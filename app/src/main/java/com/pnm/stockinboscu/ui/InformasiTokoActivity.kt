package com.pnm.stockinboscu.ui

import android.content.Context
import android.os.Bundle
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import kotlinx.coroutines.launch

class InformasiTokoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_informasi_toko)
        supportActionBar?.hide()

        val btnBackInformasiToko = findViewById<ImageView>(R.id.btnBackInformasiToko)
        val etNamaTokoInfo = findViewById<TextInputEditText>(R.id.etNamaTokoInfo)
        val etAlamatTokoInfo = findViewById<TextInputEditText>(R.id.etAlamatTokoInfo)
        val etNoTelpInfo = findViewById<TextInputEditText>(R.id.etNoTelpInfo)
        val etJamOperasionalInfo = findViewById<TextInputEditText>(R.id.etJamOperasionalInfo)
        val etKategoriInfo = findViewById<TextInputEditText>(R.id.etKategoriInfo)
        val btnSimpanInformasiToko = findViewById<MaterialButton>(R.id.btnSimpanInformasiToko)

        btnBackInformasiToko.setOnClickListener {
            finish()
        }

        val userPrefs = getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE)
        val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""
        val prefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)

        // 1. Muat data akun dan toko dari Room & SharedPreferences
        val database = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            val user = if (currentUsername.isNotEmpty()) database.userDao().getUserByUsername(currentUsername) else null
            val registeredPhone = user?.phone ?: "081234567890"

            val usernameCapital = if (currentUsername.isNotEmpty()) currentUsername.replaceFirstChar { it.uppercase() } else "Sejahtera"
            val namaTokoDefault = prefs.getString("NAMA_TOKO_$currentUsername", "Toko $usernameCapital")
            val alamatDefault = prefs.getString("ALAMAT_TOKO_$currentUsername", "Jl. Raya Merdeka No. 123")
            val noTelpDefault = prefs.getString("NO_TELP_TOKO_$currentUsername", registeredPhone)
            val jamOpDefault = prefs.getString("JAM_OPERASIONAL_$currentUsername", "08:00 - 21:00 WIB")
            val kategoriDefault = prefs.getString("KATEGORI_TOKO_$currentUsername", "Sembako & Kelontong")

            etNamaTokoInfo.setText(namaTokoDefault)
            etAlamatTokoInfo.setText(alamatDefault)
            etNoTelpInfo.setText(noTelpDefault)
            etJamOperasionalInfo.setText(jamOpDefault)
            etKategoriInfo.setText(kategoriDefault)
        }

        // 2. Simpan perubahan ke SharedPreferences terhubung username
        btnSimpanInformasiToko.setOnClickListener {
            val namaToko = etNamaTokoInfo.text.toString().trim()
            val alamatToko = etAlamatTokoInfo.text.toString().trim()
            val noTelp = etNoTelpInfo.text.toString().trim()
            val jamOp = etJamOperasionalInfo.text.toString().trim()
            val kategori = etKategoriInfo.text.toString().trim()

            if (namaToko.isEmpty() || alamatToko.isEmpty()) {
                Toast.makeText(this, "Nama dan alamat toko wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            prefs.edit().apply {
                putString("NAMA_TOKO_$currentUsername", namaToko)
                putString("ALAMAT_TOKO_$currentUsername", alamatToko)
                putString("NO_TELP_TOKO_$currentUsername", noTelp)
                putString("JAM_OPERASIONAL_$currentUsername", jamOp)
                putString("KATEGORI_TOKO_$currentUsername", kategori)
                apply()
            }

            Toast.makeText(this, "Informasi toko berhasil disimpan!", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}