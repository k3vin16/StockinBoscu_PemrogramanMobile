package com.pnm.stockinboscu.ui

import android.content.res.ColorStateList
import android.graphics.BitmapFactory
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.pnm.stockinboscu.R
import java.io.File
import java.text.NumberFormat
import java.util.Locale

class KeranjangAdapter(
    private var cartItemList: List<CartItem>,
    private val onPlusClick: (CartItem) -> Unit,
    private val onMinusClick: (CartItem) -> Unit,
    private val onDeleteClick: (CartItem) -> Unit,
    private val onQtyClick: (CartItem) -> Unit
) : RecyclerView.Adapter<KeranjangAdapter.KeranjangViewHolder>() {

    class KeranjangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProduk: ImageView = itemView.findViewById(R.id.imgProdukKeranjang)
        val tvNamaProduk: TextView = itemView.findViewById(R.id.tvNamaProdukKeranjang)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHargaKeranjang)
        val tvQty: TextView = itemView.findViewById(R.id.tvQtyKeranjang)
        val btnMinus: TextView = itemView.findViewById(R.id.btnMinus)
        val btnPlus: TextView = itemView.findViewById(R.id.btnPlus)
        val btnHapus: TextView = itemView.findViewById(R.id.btnHapusKeranjang)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KeranjangViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_keranjang, parent, false)
        return KeranjangViewHolder(view)
    }

    override fun onBindViewHolder(holder: KeranjangViewHolder, position: Int) {
        val cartItem = cartItemList[position]
        val product = cartItem.product

        // Mengatur Gambar Produk
        if (!product.fotoUri.isNullOrEmpty()) {
            val fileFoto = File(product.fotoUri)
            if (fileFoto.exists()) {
                val bitmap = BitmapFactory.decodeFile(fileFoto.absolutePath)
                holder.imgProduk.setImageBitmap(bitmap)
                holder.imgProduk.setPadding(0, 0, 0, 0)
                holder.imgProduk.scaleType = ImageView.ScaleType.CENTER_CROP
                holder.imgProduk.imageTintList = null
            } else {
                holder.imgProduk.setImageResource(R.drawable.ic_launcher_foreground)
                holder.imgProduk.setPadding(12, 12, 12, 12)
                holder.imgProduk.imageTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
            }
        } else {
            holder.imgProduk.setImageResource(R.drawable.ic_launcher_foreground)
            holder.imgProduk.setPadding(12, 12, 12, 12)
            holder.imgProduk.imageTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
        }

        holder.tvNamaProduk.text = product.namaProduk

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val subtotal = product.hargaJual * cartItem.qty
        holder.tvHarga.text = formatRupiah.format(subtotal).replace("Rp", "Rp ")

        holder.tvQty.text = cartItem.qty.toString()

        holder.tvQty.setOnClickListener { onQtyClick(cartItem) }
        holder.btnPlus.setOnClickListener { onPlusClick(cartItem) }
        holder.btnMinus.setOnClickListener { onMinusClick(cartItem) }
        holder.btnHapus.setOnClickListener { onDeleteClick(cartItem) }
    }

    override fun getItemCount(): Int = cartItemList.size

    fun updateData(newList: List<CartItem>) {
        cartItemList = newList
        notifyDataSetChanged()
    }
}