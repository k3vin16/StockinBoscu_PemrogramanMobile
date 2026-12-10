package com.pnm.stockinboscu.ui

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.pnm.stockinboscu.R

class SinkronisasiGagalActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sinkronisasi_gagal)
        supportActionBar?.hide()

        val btnBack = findViewById<ImageView>(R.id.btnBackSinkronGagal)
        val tvDetailError = findViewById<TextView>(R.id.tvDetailErrorServer)
        val btnCobaLagi = findViewById<MaterialButton>(R.id.btnCobaLagiSinkron)
        val btnKembali = findViewById<MaterialButton>(R.id.btnKembaliSinkron)

        val pesanError = intent.getStringExtra("PESAN_ERROR")
        if (!pesanError.isNullOrEmpty()) {
            tvDetailError.text = "Error: $pesanError"
        }

        btnBack.setOnClickListener { finish() }
        btnKembali.setOnClickListener { finish() }

        // Coba lagi akan menutup halaman ini dan balik ke layar Sinkronisasi Data
        btnCobaLagi.setOnClickListener { finish() }
    }
}