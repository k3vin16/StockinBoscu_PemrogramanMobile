package com.pnm.stockinboscu.ui

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.pnm.stockinboscu.MainActivity
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ProductEntity
import com.pnm.stockinboscu.data.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

class LoginActivity : AppCompatActivity() {

    private var loginAttempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        supportActionBar?.hide()

        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)
        val tvDaftar = findViewById<TextView>(R.id.tvDaftar)
        tvDaftar.paintFlags = tvDaftar.paintFlags or Paint.UNDERLINE_TEXT_FLAG
        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val tilUsername = findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.tilUsername)

        val database = AppDatabase.getDatabase(this)
        val userDao = database.userDao()
        val productDao = database.productDao()

        btnLogin.setOnClickListener {
            val inputUsername = etUsername.text.toString().trim()
            val inputPassword = etPassword.text.toString().trim()

            if (inputUsername.isEmpty() || inputPassword.isEmpty()) {
                Toast.makeText(this, "Harap isi username dan password!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (inputPassword.length < 8) {
                etPassword.error = "Password minimal 8 karakter ya, boscu!"
                etPassword.requestFocus()
                return@setOnClickListener
            }

            if (loginAttempts >= 3) {
                Toast.makeText(this, "Akun terkunci! Dialihkan ke halaman OTP...", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@LoginActivity, OtpActivity::class.java))
                return@setOnClickListener
            }

            btnLogin.isEnabled = false

            lifecycleScope.launch(Dispatchers.IO) {
                val docIdLower = inputUsername.lowercase(Locale.getDefault())

                // 1. Cek di Room DB Lokal HP ini
                var user = userDao.getUserByUsername(inputUsername)
                if (user == null && docIdLower != inputUsername) {
                    user = userDao.getUserByUsername(docIdLower)
                }

                var cloudFetchError: String? = null

                // 2. Jika tidak ditemukan di lokal (misal login di HP baru), cek ke Firebase Firestore Cloud
                if (user == null) {
                    val firestore = FirebaseFirestore.getInstance()
                    try {
                        var doc = firestore.collection("users").document(docIdLower).get().await()

                        if (!doc.exists() && docIdLower != inputUsername) {
                            doc = firestore.collection("users").document(inputUsername).get().await()
                        }

                        if (doc.exists()) {
                            val fetchedUsername = doc.getString("username") ?: inputUsername
                            val fetchedPhone = doc.getString("phone") ?: ""
                            val fetchedPassword = doc.getString("password") ?: ""
                            val newUser = UserEntity(username = fetchedUsername, phone = fetchedPhone, password = fetchedPassword)
                            userDao.insertUser(newUser)
                            user = newUser
                        } else {
                            val querySnap = firestore.collection("users")
                                .whereEqualTo("username_lower", docIdLower)
                                .get().await()

                            if (!querySnap.isEmpty) {
                                val firstDoc = querySnap.documents.first()
                                val fetchedUsername = firstDoc.getString("username") ?: inputUsername
                                val fetchedPhone = firstDoc.getString("phone") ?: ""
                                val fetchedPassword = firstDoc.getString("password") ?: ""
                                val newUser = UserEntity(username = fetchedUsername, phone = fetchedPhone, password = fetchedPassword)
                                userDao.insertUser(newUser)
                                user = newUser
                            }
                        }

                        // 3. Jika pengguna berhasil diunduh dari Cloud, unduh pula katalog produk milik toko dari sub-koleksi
                        if (user != null) {
                            try {
                                val targetDocId = user.username.lowercase(Locale.getDefault())
                                val productsSnap = firestore.collection("users")
                                    .document(targetDocId)
                                    .collection("products")
                                    .get().await()

                                for (pDoc in productsSnap.documents) {
                                    val bCode = pDoc.getString("barcode") ?: pDoc.id
                                    val pName = pDoc.getString("namaProduk") ?: ""
                                    val hBeli = pDoc.getLong("hargaBeli")?.toInt() ?: 0
                                    val hJual = pDoc.getLong("hargaJual")?.toInt() ?: 0
                                    val pStok = pDoc.getLong("stok")?.toInt() ?: 0

                                    val existingProd = productDao.getProductByBarcode(bCode, user.username)
                                    if (existingProd == null) {
                                        val cloudProd = ProductEntity(
                                            username = user.username,
                                            barcode = bCode,
                                            namaProduk = pName,
                                            hargaBeli = hBeli,
                                            hargaJual = hJual,
                                            stok = pStok,
                                            isSynced = true
                                        )
                                        productDao.insertProduct(cloudProd)
                                    }
                                }
                            } catch (_: Exception) {}
                        }

                    } catch (e: Exception) {
                        Log.e("LoginActivity", "Cloud User Fetch Error", e)
                        cloudFetchError = e.localizedMessage ?: "Koneksi cloud bermasalah"
                    }
                }

                withContext(Dispatchers.Main) {
                    btnLogin.isEnabled = true
                    if (user == null) {
                        if (cloudFetchError != null) {
                            Toast.makeText(this@LoginActivity, "Gagal terhubung ke cloud server. Pastikan internet aktif saat login di HP baru.", Toast.LENGTH_LONG).show()
                        }
                        etUsername.error = "Username belum terdaftar, silakan lakukan Pendaftaran Akun terlebih dahulu"
                        etUsername.requestFocus()
                    } else {
                        tilUsername.error = null
                        tilUsername.isErrorEnabled = false

                        if (user.password == inputPassword) {
                            getSharedPreferences("USER_PREFS", MODE_PRIVATE).edit().putString("LOGGED_IN_USER", user.username).apply()

                            Toast.makeText(this@LoginActivity, "Login Berhasil, Halo ${user.username}!", Toast.LENGTH_SHORT).show()
                            loginAttempts = 0

                            val intent = Intent(this@LoginActivity, MainActivity::class.java)
                            startActivity(intent)
                            finish()
                        } else {
                            loginAttempts++
                            val sisaPercobaan = 3 - loginAttempts

                            if (loginAttempts >= 3) {
                                Toast.makeText(this@LoginActivity, "Kesempatan habis. Silakan reset password via OTP.", Toast.LENGTH_LONG).show()
                                startActivity(Intent(this@LoginActivity, OtpActivity::class.java))
                            } else {
                                etPassword.error = "Password salah! Sisa percobaan: $sisaPercobaan"
                                etPassword.setText("")
                                etPassword.requestFocus()
                            }
                        }
                    }
                }
            }
        }

        tvDaftar.setOnClickListener {
            val intentRegister = Intent(this@LoginActivity, RegisterActivity::class.java)
            startActivity(intentRegister)
        }
    }
}