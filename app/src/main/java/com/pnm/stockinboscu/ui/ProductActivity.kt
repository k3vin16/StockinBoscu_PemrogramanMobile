package com.pnm.stockinboscu.ui

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.pnm.stockinboscu.MainActivity
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ProductEntity
import kotlinx.coroutines.launch

class ProdukActivity : AppCompatActivity() {

    private lateinit var rvProduk: RecyclerView
    private lateinit var productAdapter: ProductAdapter
    private var fullProductList: List<ProductEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_produk)
        supportActionBar?.hide()

        setupBottomNavigation()

        rvProduk = findViewById(R.id.rvProduk)
        val btnTambahProduk = findViewById<MaterialButton>(R.id.btnTambahProduk)
        val btnUpdateStok = findViewById<MaterialButton>(R.id.btnUpdateStok)
        val etCariProduk = findViewById<EditText>(R.id.etCariProduk)
        val btnBackProduk = findViewById<ImageView>(R.id.btnBackProduk)
        btnBackProduk.setOnClickListener {
            finish()
        }

        // Setup RecyclerView & Adapter
        rvProduk.layoutManager = LinearLayoutManager(this)
        productAdapter = ProductAdapter(emptyList()) // Awalnya kosong
        rvProduk.adapter = productAdapter

        // Tombol Navigasi
        btnTambahProduk.setOnClickListener {
            startActivity(Intent(this, TambahProdukActivity::class.java))
        }

        btnUpdateStok.setOnClickListener {
            startActivity(Intent(this, UpdateStokActivity::class.java))
        }

        // Pencarian Produk Real-Time
        etCariProduk?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val query = s?.toString()?.trim()?.lowercase() ?: ""
                if (query.isEmpty()) {
                    productAdapter.updateData(fullProductList)
                } else {
                    val filtered = fullProductList.filter {
                        it.namaProduk.lowercase().contains(query) || it.barcode.lowercase().contains(query)
                    }
                    productAdapter.updateData(filtered)
                }
            }
        })
    }

    // Gunakan onResume agar data selalu ter-refresh saat kembali dari halaman Tambah/Update
    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav?.menu?.findItem(R.id.nav_produk)?.isChecked = true
        loadDataProduk()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView) ?: return
        bottomNav.menu.findItem(R.id.nav_produk)?.isChecked = true

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_beranda -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_transaksi -> {
                    val intent = Intent(this, TransaksiActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_produk -> true
                R.id.nav_profil -> {
                    val intent = Intent(this, ProfilActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                else -> false
            }
        }
    }

    private fun loadDataProduk() {
        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val database = AppDatabase.getDatabase(this)
        val productDao = database.productDao()

        lifecycleScope.launch {
            // Tarik semua produk milik user yang sedang login dari database
            fullProductList = productDao.getAllProducts(currentUsername)

            // Masukkan data ke Adapter agar muncul di UI
            productAdapter.updateData(fullProductList)
        }
    }
}