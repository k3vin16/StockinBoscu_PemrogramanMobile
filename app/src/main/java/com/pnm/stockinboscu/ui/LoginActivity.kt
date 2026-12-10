package com.pnm.stockinboscu.ui

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.pnm.stockinboscu.MainActivity
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    // Variabel penghitung batas salah password
    private var loginAttempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val tvDaftar = findViewById<TextView>(R.id.tvDaftar) // Sesuaikan ID-nya
        tvDaftar.paintFlags = tvDaftar.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val tilUsername = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.tilUsername)


        // Inisialisasi Database
        val database = AppDatabase.getDatabase(this)
        val userDao = database.userDao()

        // 1. Logika Tombol Masuk (Terhubung Database)
        btnLogin.setOnClickListener {
            val inputUsername = etUsername.text.toString().trim()
            val inputPassword = etPassword.text.toString().trim()

            // 1st Validasi: Jika form kosong
            if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
                Toast.makeText(this, "Harap isi username dan password!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2nd Validasi: Cek panjang karakter password (Minimal 8)
            if (inputPassword.length < 8) {
                etPassword.error = "Password minimal 8 karakter ya, boscu!"
                etPassword.requestFocus() // Otomatis mengarahkan kursor merah ke kolom ini
                return@setOnClickListener
            }

            // 3rd Validasi: Jika sudah terblokir (salah 3 kali)
            if (loginAttempts >= 3) {
                Toast.makeText(this, "Akun terkunci! Dialihkan ke halaman OTP...", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@LoginActivity, OtpActivity::class.java))
                return@setOnClickListener
            }

            // Eksekusi Pengecekan Database di Background
            lifecycleScope.launch {
                val user = userDao.getUserByUsername(inputUsername)

                if (user == null) {
                    // Skenario: Username tidak ditemukan di database
                    etUsername.error = "Username belum terdaftar, silahkan lakukan Pendaftaran Akun terlebih dahulu"
                    etUsername.requestFocus()
                } else {
                    tilUsername.error = null
                    tilUsername.isErrorEnabled = false

                    // Skenario: Username ada, sekarang cek password
                    if (user.password == inputPassword) {
                        // Simpan Session User
                        getSharedPreferences("USER_PREFS", MODE_PRIVATE).edit().putString("LOGGED_IN_USER", user.username).apply()

                        // Jika Password Benar
                        Toast.makeText(this@LoginActivity, "Login Berhasil, Halo ${user.username}!", Toast.LENGTH_SHORT).show()

                        // Reset percobaan gagal
                        loginAttempts = 0

                        // Pindah ke Beranda / Dasbor
                        val intent = Intent(this@LoginActivity, MainActivity::class.java)
                        startActivity(intent)
                        finish()
                    } else {
                        // Jika Password Salah
                        loginAttempts++
                        val sisaPercobaan = 3 - loginAttempts

                        if (loginAttempts >= 3) {
                            Toast.makeText(this@LoginActivity, "Kesempatan habis. Silakan reset password via OTP.", Toast.LENGTH_LONG).show()
                            startActivity(Intent(this@LoginActivity, OtpActivity::class.java))
                        } else {
                            // Tampilkan peringatan salah password dan sisa percobaan
                            etPassword.error = "Password salah! Sisa percobaan: $sisaPercobaan"
                            etPassword.setText("") // Kosongkan kolom password
                            etPassword.requestFocus()
                        }
                    }
                }
            }
        }

        // 2. Logika Navigasi Pindah ke Halaman Daftar
        tvDaftar.setOnClickListener {
            val intentRegister = Intent(this@LoginActivity, RegisterActivity::class.java)
            startActivity(intentRegister)
        }
    }
}