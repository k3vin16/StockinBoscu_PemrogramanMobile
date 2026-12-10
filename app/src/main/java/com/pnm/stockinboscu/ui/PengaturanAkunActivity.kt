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
import com.pnm.stockinboscu.data.UserEntity
import kotlinx.coroutines.launch

class PengaturanAkunActivity : AppCompatActivity() {

    private var currentUserEntity: UserEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_akun)
        supportActionBar?.hide()

        val btnBackPengaturan = findViewById<ImageView>(R.id.btnBackPengaturan)
        val etNamaToko = findViewById<TextInputEditText>(R.id.etNamaToko)
        val etNamaPemilik = findViewById<TextInputEditText>(R.id.etNamaPemilik)
        val etEmailAkun = findViewById<TextInputEditText>(R.id.etEmailAkun)
        val etPasswordAkun = findViewById<TextInputEditText>(R.id.etPasswordAkun)
        val btnSimpanPerubahan = findViewById<MaterialButton>(R.id.btnSimpanPerubahan)

        btnBackPengaturan.setOnClickListener {
            finish()
        }

        val userPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""
        val prefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)

        // 1. Ambil data akun yang terdaftar dari Database Room & SharedPreferences
        val database = AppDatabase.getDatabase(this)
        lifecycleScope.launch {
            if (currentUsername.isNotEmpty()) {
                currentUserEntity = database.userDao().getUserByUsername(currentUsername)
            }

            val usernameCapital = if (currentUsername.isNotEmpty()) {
                currentUsername.replaceFirstChar { it.uppercase() }
            } else {
                "Pemilik Toko"
            }

            val namaTokoDefault = prefs.getString("NAMA_TOKO_$currentUsername", "Toko $usernameCapital")
            val namaPemilikDefault = prefs.getString("NAMA_PEMILIK_$currentUsername", currentUserEntity?.username ?: usernameCapital)
            val emailDefault = prefs.getString("EMAIL_AKUN_$currentUsername", currentUserEntity?.phone ?: "081234567890")
            val passwordDefault = currentUserEntity?.password ?: prefs.getString("PASSWORD_AKUN_$currentUsername", "password123")

            etNamaToko.setText(namaTokoDefault)
            etNamaPemilik.setText(namaPemilikDefault)
            etEmailAkun.setText(emailDefault)
            etPasswordAkun.setText(passwordDefault)
        }

        // 2. Validasi dan Simpan Perubahan
        btnSimpanPerubahan.setOnClickListener {
            val namaTokoBaru = etNamaToko.text.toString().trim()
            val namaPemilikBaru = etNamaPemilik.text.toString().trim()
            val emailBaru = etEmailAkun.text.toString().trim()
            val passwordBaru = etPasswordAkun.text.toString().trim()

            if (namaTokoBaru.isEmpty() || namaPemilikBaru.isEmpty() || emailBaru.isEmpty() || passwordBaru.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi, boscu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (passwordBaru.length < 6) {
                etPasswordAkun.error = "Password minimal 6 karakter"
                etPasswordAkun.requestFocus()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                // Simpan permanen ke SharedPreferences khusus user
                prefs.edit().apply {
                    putString("NAMA_TOKO_$currentUsername", namaTokoBaru)
                    putString("NAMA_PEMILIK_$currentUsername", namaPemilikBaru)
                    putString("EMAIL_AKUN_$currentUsername", emailBaru)
                    putString("PASSWORD_AKUN_$currentUsername", passwordBaru)
                    apply()
                }

                // Update data user di Database Room
                currentUserEntity?.let { user ->
                    val updatedUser = user.copy(
                        password = passwordBaru,
                        phone = emailBaru
                    )
                    database.userDao().updateUser(updatedUser)
                }

                Toast.makeText(this@PengaturanAkunActivity, "Perubahan akun berhasil disimpan!", Toast.LENGTH_SHORT).show()
                finish() // Kembali ke ProfilActivity
            }
        }
    }
}