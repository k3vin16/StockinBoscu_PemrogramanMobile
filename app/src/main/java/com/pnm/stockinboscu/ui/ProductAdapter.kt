package com.pnm.stockinboscu.ui

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.ProductEntity
import java.text.NumberFormat
import java.util.Locale

class ProductAdapter(private var productList: List<ProductEntity>) :
    RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNamaProdukItem: TextView = itemView.findViewById(R.id.tvNamaProdukItem)
        val tvBarcodeItem: TextView = itemView.findViewById(R.id.tvBarcodeItem)
        val tvHargaItem: TextView = itemView.findViewById(R.id.tvHargaItem)
        val tvStokItem: TextView = itemView.findViewById(R.id.tvStokItem)
        val badgeStok: LinearLayout = itemView.findViewById(R.id.badgeStok)
        val dotStok: View = itemView.findViewById(R.id.dotStok)
        val imgProdukItem: android.widget.ImageView = itemView.findViewById(R.id.imgProdukItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_produk, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]

        // Logika Membaca Foto & Mematikan Filter Abu-abu
        if (!product.fotoUri.isNullOrEmpty()) {
            val fileFoto = java.io.File(product.fotoUri)
            if (fileFoto.exists()) {
                // Senjata pamungkas: Paksa baca file jadi gambar
                val bitmap = android.graphics.BitmapFactory.decodeFile(fileFoto.absolutePath)
                holder.imgProdukItem.setImageBitmap(bitmap)

                holder.imgProdukItem.setPadding(0, 0, 0, 0)
                holder.imgProdukItem.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP

                // PENTING: Cabut efek cat abu-abu dari XML agar foto asli terlihat!
                holder.imgProdukItem.imageTintList = null
            } else {
                // Jika file hilang, kembalikan ke robot abu-abu
                holder.imgProdukItem.setImageResource(R.drawable.ic_launcher_foreground)
                holder.imgProdukItem.setPadding(16, 16, 16, 16)
                holder.imgProdukItem.imageTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
            }
        } else {
            // Jika memang tidak ada foto dari awal, pakai robot abu-abu
            holder.imgProdukItem.setImageResource(R.drawable.ic_launcher_foreground)
            holder.imgProdukItem.setPadding(16, 16, 16, 16)
            holder.imgProdukItem.imageTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
        }

        holder.tvNamaProdukItem.text = product.namaProduk
        holder.tvBarcodeItem.text = product.barcode

        // Format harga ke Rupiah
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        holder.tvHargaItem.text = formatRupiah.format(product.hargaJual).replace("Rp", "Rp ")
        holder.tvStokItem.text = "Stok ${product.stok}"

        // Logika Dinamis Warna Badge Stok
        if (product.stok <= 5) {
            holder.badgeStok.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FEF3C7"))
            holder.dotStok.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#D97706"))
            holder.tvStokItem.setTextColor(Color.parseColor("#D97706"))
        } else {
            holder.badgeStok.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#DCFCE7"))
            holder.dotStok.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#16A34A"))
            holder.tvStokItem.setTextColor(Color.parseColor("#16A34A"))
        }
    }

    override fun getItemCount(): Int {
        return productList.size
    }

    fun updateData(newList: List<ProductEntity>) {
        productList = newList
        notifyDataSetChanged()
    }
}