package com.pnm.stockinboscu.ui

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.pnm.stockinboscu.MainActivity
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.network.FonnteApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OtpActivity : AppCompatActivity() {

    private var generatedOtp: String = "" // Menyimpan OTP acak
    private val fonnteApi = FonnteApiService.create()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp)
        supportActionBar?.hide()

        val btnVerifyOtp = findViewById<MaterialButton>(R.id.btnVerifyOtp)
        val btnSendOtp = findViewById<MaterialButton>(R.id.btnSendOtp)
        val tvBackToLogin = findViewById<TextView>(R.id.tvBackToLogin)
        val etOtpCode = findViewById<TextInputEditText>(R.id.etOtpCode)
        val etOtpPhone = findViewById<TextInputEditText>(R.id.etOtpPhone)

        // Logika Klik Kirim OTP ke WA
        btnSendOtp.setOnClickListener {
            val phone = etOtpPhone.text.toString().trim()
            if (phone.isEmpty()) {
                Toast.makeText(this, "Masukkan nomor telepon dulu woik!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Acak 6 digit angka
            generatedOtp = (100000..999999).random().toString()
            val message = "Halo Boscu! Kode OTP StockinBoscu Anda adalah: *$generatedOtp*. Jangan berikan kode ini kepada siapapun."

            Toast.makeText(this, "Memproses pengiriman OTP...", Toast.LENGTH_SHORT).show()

            // Eksekusi API di Background
            lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val response = fonnteApi.sendWhatsApp(target = phone, message = message)
                    withContext(Dispatchers.Main) {
                        if (response.isSuccessful && response.body()?.status == true) {
                            Toast.makeText(this@OtpActivity, "OTP berhasil dikirim ke WA!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(this@OtpActivity, "Gagal kirim. Cek koneksi atau Token API.", Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(this@OtpActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        // Logika Klik Verifikasi
        btnVerifyOtp.setOnClickListener {
            val otpInput = etOtpCode.text.toString()

            if (otpInput.length != 6) {
                Toast.makeText(this, "Masukkan 6 digit OTP yang valid", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Validasi kecocokan OTP
            if (otpInput == generatedOtp) {
                Toast.makeText(this, "Verifikasi Berhasil! Selamat datang.", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finishAffinity()
            } else {
                Toast.makeText(this, "Kode OTP salah!", Toast.LENGTH_SHORT).show()
            }
        }

        tvBackToLogin.setOnClickListener {
            finish()
        }
    }
}