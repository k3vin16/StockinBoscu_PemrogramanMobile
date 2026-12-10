package com.pnm.stockinboscu.ui

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.DecelerateInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.HtmlCompat
import com.pnm.stockinboscu.R

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        supportActionBar?.hide()

        val imgLogoKeranjang = findViewById<ImageView>(R.id.imgLogoKeranjang)
        val tvJudulAplikasi = findViewById<TextView>(R.id.tvJudulAplikasi)
        val tvSubtitleAplikasi = findViewById<TextView>(R.id.tvSubtitleAplikasi)

        // Stockin BOLD, Boscu ITALIC, tanpa spasi
        val judulHtml = "<b>Stockin</b><i>Boscu</i>"
        tvJudulAplikasi.text = HtmlCompat.fromHtml(judulHtml, HtmlCompat.FROM_HTML_MODE_LEGACY)

        // Posisi awal teks disembunyikan dan diturunkan ke bawah sedikit
        tvJudulAplikasi.alpha = 0f
        tvJudulAplikasi.translationY = 50f
        tvSubtitleAplikasi.alpha = 0f
        tvSubtitleAplikasi.translationY = 50f

        val screenWidth = resources.displayMetrics.widthPixels.toFloat()
        imgLogoKeranjang.translationX = -screenWidth
        imgLogoKeranjang.rotation = -15f

        imgLogoKeranjang.animate()
            .translationX(0f)
            .rotation(0f)
            .setDuration(1000)
            .setInterpolator(DecelerateInterpolator(1.2f))
            .withEndAction {
                // Teks meluncur naik perlahan, subtitle menyusul 150ms kemudian
                tvJudulAplikasi.animate().alpha(1f).translationY(0f).setDuration(500).start()
                tvSubtitleAplikasi.animate().alpha(1f).translationY(0f).setDuration(500).setStartDelay(150).start()
            }
            .start()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }, 3000)
    }
}