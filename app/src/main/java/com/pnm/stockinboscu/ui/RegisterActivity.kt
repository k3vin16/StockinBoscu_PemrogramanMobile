package com.pnm.stockinboscu.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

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

        val database = AppDatabase.getDatabase(this)
        val userDao = database.userDao()

        btnRegister.setOnClickListener {
            val inputUsername = etRegUsername.text.toString().trim()
            val inputPhone = etRegPhone.text.toString().trim()
            val inputPassword = etRegPassword.text.toString().trim()

            if (inputUsername.isEmpty() || inputPhone.isEmpty() || inputPassword.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (inputPassword.length < 8) {
                etRegPassword.error = "Password minimal 8 karakter!"
                etRegPassword.requestFocus()
                return@setOnClickListener
            }

            btnRegister.isEnabled = false

            lifecycleScope.launch(Dispatchers.IO) {
                val docId = inputUsername.lowercase(Locale.getDefault())
                val existingLocal = userDao.getUserByUsername(inputUsername)
                var existingCloud = false

                val firestore = FirebaseFirestore.getInstance()
                try {
                    val doc = firestore.collection("users").document(docId).get().await()
                    if (doc.exists()) {
                        existingCloud = true
                    } else {
                        val querySnap = firestore.collection("users")
                            .whereEqualTo("username_lower", docId)
                            .get().await()
                        if (!querySnap.isEmpty) {
                            existingCloud = true
                        }
                    }
                } catch (_: Exception) {}

                withContext(Dispatchers.Main) {
                    btnRegister.isEnabled = true
                    if (existingLocal != null || existingCloud) {
                        etRegUsername.error = "Username sudah terdaftar, gunakan yang lain!"
                        etRegUsername.requestFocus()
                    } else {
                        val newUser = UserEntity(username = inputUsername, phone = inputPhone, password = inputPassword)
                        
                        lifecycleScope.launch(Dispatchers.IO) {
                            userDao.insertUser(newUser)

                            val userMap = hashMapOf(
                                "username" to inputUsername,
                                "username_lower" to docId,
                                "phone" to inputPhone,
                                "password" to inputPassword,
                                "createdAt" to System.currentTimeMillis()
                            )
                            try {
                                firestore.collection("users").document(docId).set(userMap).await()
                                // Juga simpan dengan Document ID asli case (jika beda)
                                if (docId != inputUsername) {
                                    firestore.collection("users").document(inputUsername).set(userMap).await()
                                }
                            } catch (_: Exception) {}

                            withContext(Dispatchers.Main) {
                                Toast.makeText(this@RegisterActivity, "Pendaftaran berhasil! Silakan Login.", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@RegisterActivity, LoginActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                        }
                    }
                }
            }
        }

        tvLogin.setOnClickListener {
            val intentLogin = Intent(this@RegisterActivity, LoginActivity::class.java)
            startActivity(intentLogin)
            finish()
        }
    }
}