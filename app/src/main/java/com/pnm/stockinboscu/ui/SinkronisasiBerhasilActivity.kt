package com.pnm.stockinboscu.ui

import android.os.Bundle
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.pnm.stockinboscu.R

class SinkronisasiBerhasilActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sinkronisasi_berhasil)
        supportActionBar?.hide()

        val cardIcon = findViewById<MaterialCardView>(R.id.cardIconSinkronSukses)
        val tvTotalTransaksi = findViewById<TextView>(R.id.tvSinkronTotalTransaksi)
        val tvTotalProduk = findViewById<TextView>(R.id.tvSinkronTotalProduk)
        val tvWaktu = findViewById<TextView>(R.id.tvSinkronWaktu)
        val btnSelesai = findViewById<MaterialButton>(R.id.btnSelesaiSinkron)

        // Tangkap data dari Intent
        tvTotalTransaksi.text = intent.getIntExtra("TOTAL_TRANSAKSI", 0).toString()
        tvTotalProduk.text = intent.getIntExtra("TOTAL_PRODUK", 0).toString()
        tvWaktu.text = intent.getStringExtra("WAKTU_SINKRON") ?: "-"

        // Animasi centang membal
        cardIcon.scaleX = 0f
        cardIcon.scaleY = 0f
        cardIcon.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(500)
            .setInterpolator(OvershootInterpolator(1.5f))
            .start()

        btnSelesai.setOnClickListener {
            finish()
        }
    }
}