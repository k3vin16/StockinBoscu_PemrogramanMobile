package com.pnm.stockinboscu.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.NotifikasiEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NotifikasiAdapter(
    private var listNotifikasi: List<NotifikasiEntity>
) : RecyclerView.Adapter<NotifikasiAdapter.NotifikasiViewHolder>() {

    class NotifikasiViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgIcon: ImageView = itemView.findViewById(R.id.imgIconNotifikasi)
        val tvJudul: TextView = itemView.findViewById(R.id.tvJudulNotifikasi)
        val tvPesan: TextView = itemView.findViewById(R.id.tvPesanNotifikasi)
        val tvWaktu: TextView = itemView.findViewById(R.id.tvWaktuNotifikasi)
        val dotUnread: View = itemView.findViewById(R.id.dotUnread)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotifikasiViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_notifikasi, parent, false)
        return NotifikasiViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotifikasiViewHolder, position: Int) {
        val item = listNotifikasi[position]

        holder.tvJudul.text = item.judul
        holder.tvPesan.text = item.pesan

        val formatTanggal = SimpleDateFormat("dd MMM, HH:mm", Locale("in", "ID"))
        holder.tvWaktu.text = formatTanggal.format(Date(item.waktu))

        holder.dotUnread.visibility = if (item.isRead) View.GONE else View.VISIBLE

        val emeraldColor = ColorStateList.valueOf(Color.parseColor("#0A9B54"))
        val redColor = ColorStateList.valueOf(Color.parseColor("#EF4444"))

        when (item.kategori) {
            "TRANSAKSI" -> {
                holder.imgIcon.setImageResource(R.drawable.ic_logo)
                holder.imgIcon.imageTintList = emeraldColor
            }
            "PRODUK" -> {
                holder.imgIcon.setImageResource(R.drawable.ic_inventory_2)
                holder.imgIcon.imageTintList = emeraldColor
            }
            "STOK" -> {
                holder.imgIcon.setImageResource(R.drawable.ic_warning_amber)
                holder.imgIcon.imageTintList = redColor
            }
            "INSIGHT" -> {
                holder.imgIcon.setImageResource(R.drawable.ic_lightbulb)
                holder.imgIcon.imageTintList = emeraldColor
            }
            else -> {
                holder.imgIcon.setImageResource(R.drawable.ic_notifications)
                holder.imgIcon.imageTintList = emeraldColor
            }
        }
    }

    override fun getItemCount(): Int = listNotifikasi.size

    fun updateData(newList: List<NotifikasiEntity>) {
        listNotifikasi = newList
        notifyDataSetChanged()
    }
}
