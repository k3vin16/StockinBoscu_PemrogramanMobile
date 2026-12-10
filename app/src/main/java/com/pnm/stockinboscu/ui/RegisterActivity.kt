package com.pnm.stockinboscu.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.UserEntity
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        supportActionBar?.hide()

        val btnRegister = findViewById<MaterialButton>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)
        val etRegUsername = findViewById<TextInputEditText>(R.id.etRegUsername)
        val etRegPhone = findViewById<TextInputEditText>(R.id.etRegPhone)
        val etRegPassword = findViewById<TextInputEditText>(R.id.etRegPassword)

        // Inisialisasi Database
        val database = AppDatabase.getDatabase(this)
        val userDao = database.userDao()

        // 1. Logika Tombol Daftar
        btnRegister.setOnClickListener {
            val inputUsername = etRegUsername.text.toString().trim()
            val inputPhone = etRegPhone.text.toString().trim()
            val inputPassword = etRegPassword.text.toString().trim()

            // 1st Validasi: Form tidak boleh kosong
            if (inputUsername.isEmpty() || inputPhone.isEmpty() || inputPassword.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi, boscu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 2nd Validasi: Password minimal 8 karakter
            if (inputPassword.length < 8) {
                etRegPassword.error = "Password minimal 8 karakter!"
                etRegPassword.requestFocus()
                return@setOnClickListener
            }

            // Eksekusi Pengecekan dan Insert ke Database di Background
            lifecycleScope.launch {
                // Cek apakah username sudah dipakai
                val existingUser = userDao.getUserByUsername(inputUsername)

                if (existingUser != null) {
                    etRegUsername.error = "Username sudah terdaftar, gunakan yang lain!"
                    etRegUsername.requestFocus()
                } else {
                    // Jika username aman, masukkan ke database
                    val newUser = UserEntity(username = inputUsername, phone = inputPhone, password = inputPassword)
                    userDao.insertUser(newUser)

                    Toast.makeText(this@RegisterActivity, "Pendaftaran berhasil! Silakan Login.", Toast.LENGTH_SHORT).show()

                    // Arahkan kembali ke halaman Login
                    val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                    startActivity(intent)
                    finish()
                }
            }
        }

        // 2. Logika Navigasi Pindah ke Halaman Login (Teks "Sudah punya akun? Masuk")
        tvLogin.setOnClickListener {
            val intentLogin = Intent(this@RegisterActivity, LoginActivity::class.java)
            startActivity(intentLogin)
            finish()
        }
    }
}