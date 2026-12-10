package com.pnm.stockinboscu.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.pnm.stockinboscu.MainActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.button.MaterialButton
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ProductEntity
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

// Struktur data sementara untuk menyimpan barang di keranjang
data class CartItem(val product: ProductEntity, var qty: Int)

class TransaksiActivity : AppCompatActivity() {

    private lateinit var viewFinder: PreviewView
    private lateinit var cameraExecutor: ExecutorService

    // Komponen UI Keranjang
    private lateinit var rvKeranjang: RecyclerView
    private lateinit var keranjangAdapter: KeranjangAdapter
    private lateinit var tvTotalItemLabel: TextView
    private lateinit var tvTotalHargaKeranjang: TextView

    // Logika Kasir
    private var lastScanTime = 0L // Cooldown scan
    private val keranjangMap = mutableMapOf<String, CartItem>() // Key: Barcode, Value: Data Produk + Qty

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(this, "Izin kamera ditolak!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaksi)
        supportActionBar?.hide()

        setupBottomNavigation()

        viewFinder = findViewById(R.id.viewFinder)
        rvKeranjang = findViewById(R.id.rvKeranjang)
        tvTotalItemLabel = findViewById(R.id.tvTotalItemLabel)
        tvTotalHargaKeranjang = findViewById(R.id.tvTotalHargaKeranjang)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHapusSemua = findViewById<TextView>(R.id.btnHapusSemua)
        val btnLanjutPembayaran = findViewById<MaterialButton>(R.id.btnLanjutPembayaran)

        cameraExecutor = Executors.newSingleThreadExecutor()

        // Setup RecyclerView & Adapter Keranjang
        keranjangAdapter = KeranjangAdapter(
            cartItemList = keranjangMap.values.toList(),
            onPlusClick = { cartItem ->
                if (cartItem.qty < cartItem.product.stok) {
                    cartItem.qty += 1
                    updateUIKeranjang(true)
                } else {
                    Toast.makeText(this, "Stok tidak mencukupi (Stok: ${cartItem.product.stok})", Toast.LENGTH_SHORT).show()
                }
            },
            onMinusClick = { cartItem ->
                if (cartItem.qty > 1) {
                    cartItem.qty -= 1
                } else {
                    keranjangMap.remove(cartItem.product.barcode)
                    Toast.makeText(this, "${cartItem.product.namaProduk} dihapus dari keranjang", Toast.LENGTH_SHORT).show()
                }
                updateUIKeranjang(true)
            },
            onDeleteClick = { cartItem ->
                keranjangMap.remove(cartItem.product.barcode)
                updateUIKeranjang(true)
                Toast.makeText(this, "${cartItem.product.namaProduk} dihapus dari keranjang", Toast.LENGTH_SHORT).show()
            },
            onQtyClick = { cartItem ->
                showQtyDialog(cartItem)
            }
        )

        rvKeranjang.layoutManager = LinearLayoutManager(this)
        rvKeranjang.adapter = keranjangAdapter

        val navigateToMain = {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        btnBack.setOnClickListener { navigateToMain() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToMain()
            }
        })

        btnHapusSemua.setOnClickListener {
            if (keranjangMap.isNotEmpty()) {
                keranjangMap.clear()
                updateUIKeranjang()
                Toast.makeText(this, "Keranjang dikosongkan", Toast.LENGTH_SHORT).show()
            }
        }

        btnLanjutPembayaran.setOnClickListener {
            if (keranjangMap.isEmpty()) {
                Toast.makeText(this, "Keranjang masih kosong, boscu!", Toast.LENGTH_SHORT).show()
            } else {
                var totalItem = 0
                var totalHarga = 0
                val cartBarcodes = ArrayList<String>()
                val cartQtys = ArrayList<Int>()

                for (item in keranjangMap.values) {
                    totalItem += item.qty
                    totalHarga += (item.product.hargaJual * item.qty)
                    cartBarcodes.add(item.product.barcode)
                    cartQtys.add(item.qty)
                }

                val intent = Intent(this, PembayaranActivity::class.java).apply {
                    putExtra("TOTAL_BELANJA", totalHarga)
                    putExtra("TOTAL_ITEM", totalItem)
                    putStringArrayListExtra("CART_BARCODES", cartBarcodes)
                    putIntegerArrayListExtra("CART_QTYS", cartQtys)
                }
                startActivity(intent)
            }
        }

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav?.menu?.findItem(R.id.nav_transaksi)?.isChecked = true
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView) ?: return
        bottomNav.menu.findItem(R.id.nav_transaksi)?.isChecked = true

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
                R.id.nav_transaksi -> true
                R.id.nav_produk -> {
                    val intent = Intent(this, ProdukActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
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

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(viewFinder.surfaceProvider)
            }

            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor) { imageProxy ->
                        processImageProxy(imageProxy)
                    }
                }

            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageAnalyzer
                )
            } catch (exc: Exception) {
                Toast.makeText(this, "Gagal menyalakan kamera", Toast.LENGTH_SHORT).show()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
    private fun processImageProxy(imageProxy: androidx.camera.core.ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    for (barcode in barcodes) {
                        barcode.rawValue?.let { nilaiBarcode ->
                            validasiBarcode(nilaiBarcode)
                        }
                    }
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    private fun validasiBarcode(barcode: String) {
        val waktuSekarang = System.currentTimeMillis()
        if (waktuSekarang - lastScanTime < 1500) return
        lastScanTime = waktuSekarang

        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val productDao = AppDatabase.getDatabase(this).productDao()

        lifecycleScope.launch {
            val product = productDao.getProductByBarcode(barcode, currentUsername)

            runOnUiThread {
                if (product != null) {
                    val existingItem = keranjangMap[barcode]
                    if (existingItem != null) {
                        Toast.makeText(
                            this@TransaksiActivity,
                            "Barang sudah tersedia di keranjang. Silakan tambahkan jumlah (quantity) barang melalui halaman keranjang.",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        keranjangMap[barcode] = CartItem(product, 1)
                        updateUIKeranjang()
                        Toast.makeText(this@TransaksiActivity, "${product.namaProduk} ditambahkan!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@TransaksiActivity, "Produk belum terdaftar di database", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showQtyDialog(cartItem: CartItem) {
        val builder = com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
        builder.setTitle("Ubah Kuantitas")
        builder.setMessage("${cartItem.product.namaProduk}\n(Stok Tersedia: ${cartItem.product.stok})")

        val input = android.widget.EditText(this)
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.setText(cartItem.qty.toString())
        input.selectAll()
        input.setPadding(50, 30, 50, 30)

        builder.setView(input)

        builder.setPositiveButton("Simpan") { dialog, _ ->
            val typedStr = input.text.toString().trim()
            val typedQty = typedStr.toIntOrNull() ?: cartItem.qty

            if (typedQty > cartItem.product.stok) {
                cartItem.qty = cartItem.product.stok
                Toast.makeText(this, "Jumlah melebihi stok. Disetel ke stok maksimal (${cartItem.product.stok})", Toast.LENGTH_SHORT).show()
            } else if (typedQty < 1) {
                cartItem.qty = 1
                Toast.makeText(this, "Kuantitas minimal adalah 1", Toast.LENGTH_SHORT).show()
            } else {
                cartItem.qty = typedQty
            }
            updateUIKeranjang(true)
            dialog.dismiss()
        }

        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }

        val alertDialog = builder.create()
        alertDialog.show()
    }

    // Fungsi untuk menghitung ulang Subtotal dan Jumlah Item
    private fun updateUIKeranjang(refreshAdapter: Boolean = true) {
        val cartList = keranjangMap.values.toList()
        if (refreshAdapter) {
            keranjangAdapter.updateData(cartList)
        }

        var totalItem = 0
        var totalHarga = 0

        for (item in cartList) {
            totalItem += item.qty
            totalHarga += (item.product.hargaJual * item.qty)
        }

        tvTotalItemLabel.text = "$totalItem item"

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        tvTotalHargaKeranjang.text = formatRupiah.format(totalHarga).replace("Rp", "Rp ")
    }

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}