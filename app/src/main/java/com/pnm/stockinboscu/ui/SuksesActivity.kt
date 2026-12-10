package com.pnm.stockinboscu.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.pnm.stockinboscu.MainActivity
import com.pnm.stockinboscu.R
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SuksesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sukses)
        supportActionBar?.hide()

        // 1. Ambil Komponen UI
        val cardCheckAnim = findViewById<MaterialCardView>(R.id.cardCheckAnim)
        val tvJudulBerhasil = findViewById<TextView>(R.id.tvJudulBerhasil)
        val cardRincianStruk = findViewById<MaterialCardView>(R.id.cardRincianStruk)

        val tvNoTransaksi = findViewById<TextView>(R.id.tvNoTransaksi)
        val tvTanggalTransaksi = findViewById<TextView>(R.id.tvTanggalTransaksi)
        val tvTotalItemSukses = findViewById<TextView>(R.id.tvTotalItemSukses)
        val tvTotalBayarSukses = findViewById<TextView>(R.id.tvTotalBayarSukses)

        val btnCetakStruk = findViewById<MaterialButton>(R.id.btnCetakStruk)
        val btnKembaliBeranda = findViewById<MaterialButton>(R.id.btnKembaliBeranda)

        // 2. Setup Data dari Intent & Waktu Aktual
        val totalBayar = intent.getIntExtra("TOTAL_BAYAR", 0)
        val totalItem = intent.getIntExtra("TOTAL_ITEM", 0)

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val formatTanggal = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("in", "ID"))

        tvNoTransaksi.text = "#TRX${System.currentTimeMillis().toString().takeLast(6)}" // Generate No unik
        tvTanggalTransaksi.text = formatTanggal.format(Date())
        tvTotalItemSukses.text = "$totalItem item"
        tvTotalBayarSukses.text = formatRupiah.format(totalBayar).replace("Rp", "Rp ")

        // ==========================================
        // 3. LOGIKA ANIMASI MEMBAL (BOUNCE & FADE IN)
        // ==========================================

        // A. Set kondisi awal (sembunyikan elemen)
        cardCheckAnim.scaleX = 0f
        cardCheckAnim.scaleY = 0f

        tvJudulBerhasil.alpha = 0f
        tvJudulBerhasil.translationY = 50f

        cardRincianStruk.alpha = 0f
        cardRincianStruk.translationY = 100f

        // B. Eksekusi Animasi Ikon Centang (Efek Membal/Overshoot)
        cardCheckAnim.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(600)
            .setInterpolator(OvershootInterpolator(1.5f)) // Angka 1.5 bikin membalnya kerasa
            .start()

        // C. Eksekusi Animasi Teks Judul (Muncul & Naik)
        tvJudulBerhasil.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(300) // Delay sedikit setelah centang
            .start()

        // D. Eksekusi Animasi Kartu Struk (Menyusul perlahan)
        cardRincianStruk.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(500)
            .setStartDelay(500)
            .start()

        // ==========================================
        // 4. LOGIKA TOMBOL
        // ==========================================
        btnCetakStruk.setOnClickListener {
            // TODO: Integrasi Printer Bluetooth Thermal
            Toast.makeText(this, "Menyambungkan ke Printer...", Toast.LENGTH_SHORT).show()
        }

        btnKembaliBeranda.setOnClickListener {
            // Hancurkan semua halaman kasir dan balik bersih ke MainActivity
            val intent = Intent(this, MainActivity::class.java) // Ganti sesuai nama halaman Utamamu
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }
}