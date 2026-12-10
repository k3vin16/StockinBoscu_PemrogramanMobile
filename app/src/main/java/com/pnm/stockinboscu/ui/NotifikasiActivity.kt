package com.pnm.stockinboscu.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import kotlinx.coroutines.launch

class NotifikasiActivity : AppCompatActivity() {

    private lateinit var rvNotifikasi: RecyclerView
    private lateinit var notifikasiAdapter: NotifikasiAdapter
    private lateinit var layoutEmpty: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifikasi)
        supportActionBar?.hide()

        val btnBack = findViewById<ImageView>(R.id.btnBackNotifikasi)
        val btnTandaiDibaca = findViewById<TextView>(R.id.btnTandaiDibaca)
        rvNotifikasi = findViewById(R.id.rvNotifikasi)
        layoutEmpty = findViewById(R.id.layoutEmptyNotifikasi)

        rvNotifikasi.layoutManager = LinearLayoutManager(this)
        notifikasiAdapter = NotifikasiAdapter(emptyList())
        rvNotifikasi.adapter = notifikasiAdapter

        btnBack.setOnClickListener { finish() }

        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        btnTandaiDibaca.setOnClickListener {
            lifecycleScope.launch {
                val db = AppDatabase.getDatabase(this@NotifikasiActivity)
                db.notifikasiDao().tandaiSemuaDibaca(currentUsername)
                Toast.makeText(this@NotifikasiActivity, "Semua notifikasi ditandai dibaca", Toast.LENGTH_SHORT).show()
                loadNotifikasi(currentUsername)
            }
        }

        loadNotifikasi(currentUsername)
    }

    private fun loadNotifikasi(username: String) {
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@NotifikasiActivity)
            val list = db.notifikasiDao().getAllNotifikasi(username)

            if (list.isEmpty()) {
                layoutEmpty.visibility = View.VISIBLE
                rvNotifikasi.visibility = View.GONE
            } else {
                layoutEmpty.visibility = View.GONE
                rvNotifikasi.visibility = View.VISIBLE
                notifikasiAdapter.updateData(list)
            }
        }
    }
}