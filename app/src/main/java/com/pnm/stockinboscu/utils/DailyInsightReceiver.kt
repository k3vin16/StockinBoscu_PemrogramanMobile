package com.pnm.stockinboscu.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.pnm.stockinboscu.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DailyInsightReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Re-schedule alarm untuk jam 00:00 WIB berikutnya
        DailyInsightScheduler.scheduleDailyInsight(context)

        val prefsUser = context.getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE)
        val username = prefsUser.getString("LOGGED_IN_USER", "") ?: ""

        if (username.isNotEmpty()) {
            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getDatabase(context)
                val allProducts = db.productDao().getAllProducts(username)
                val lowStockProducts = db.productDao().getLowStockProducts(username)

                val pesan = if (allProducts.isEmpty()) {
                    "Laporan Harian (00:00 WIB): Toko Anda belum memiliki produk terdaftar. Yuk tambahkan produk baru!"
                } else if (lowStockProducts.isNotEmpty()) {
                    "Laporan Harian (00:00 WIB): Ada ${lowStockProducts.size} produk stok menipis (${lowStockProducts.first().namaProduk} sisa ${lowStockProducts.first().stok} buah). Segera lakukan restock!"
                } else {
                    "Laporan Harian (00:00 WIB): Seluruh ${allProducts.size} produk toko Anda dalam kondisi stok aman dan siap diperjualbelikan!"
                }

                NotificationHelper.kirimNotifikasi(
                    context,
                    "Insight Harian StockinBoscu 💡",
                    pesan,
                    "INSIGHT",
                    username
                )
            }
        }
    }
}