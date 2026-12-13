package com.pnm.stockinboscu.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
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
import com.pnm.stockinboscu.utils.ProductObjectDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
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

    private lateinit var chipModeScanAi: MaterialButton
    private lateinit var chipModeScanBarcode: MaterialButton
    private lateinit var tvModeScanLabel: TextView

    private var objectDetector: ProductObjectDetector? = null
    private var scanMode: String = "DUAL" // "DUAL", "AI", "BARCODE"
    private var isProcessingAi: Boolean = false // Pengunci agar tidak menumpuk panggilan
    private var lastScanTime = 0L // Cooldown scan
    private var lastScannedCode: String? = null // Kode/label barang terakhir yang discan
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

        chipModeScanAi = findViewById(R.id.chipModeScanAi)
        chipModeScanBarcode = findViewById(R.id.chipModeScanBarcode)
        tvModeScanLabel = findViewById(R.id.tvModeScanLabel)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnHapusSemua = findViewById<TextView>(R.id.btnHapusSemua)
        val btnLanjutPembayaran = findViewById<MaterialButton>(R.id.btnLanjutPembayaran)

        cameraExecutor = Executors.newSingleThreadExecutor()
        objectDetector = ProductObjectDetector(this)

        setupModeSwitchers()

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

    private fun setupModeSwitchers() {
        chipModeScanAi.setOnClickListener {
            if (scanMode == "AI") {
                scanMode = "DUAL"
                chipModeScanAi.setBackgroundColor(Color.parseColor("#0A2A1B"))
                chipModeScanAi.setTextColor(Color.parseColor("#FFFFFF"))
                chipModeScanBarcode.setBackgroundColor(Color.parseColor("#FFFFFF"))
                chipModeScanBarcode.setTextColor(Color.parseColor("#0A2A1B"))
                tvModeScanLabel.text = "Deteksi Otomatis AI & Barcode Aktif..."
            } else {
                scanMode = "AI"
                chipModeScanAi.setBackgroundColor(Color.parseColor("#0A2A1B"))
                chipModeScanAi.setTextColor(Color.parseColor("#FFFFFF"))
                chipModeScanBarcode.setBackgroundColor(Color.parseColor("#FFFFFF"))
                chipModeScanBarcode.setTextColor(Color.parseColor("#0A2A1B"))
                tvModeScanLabel.text = "Fokus Deteksi Produk AI..."
            }
        }

        chipModeScanBarcode.setOnClickListener {
            if (scanMode == "BARCODE") {
                scanMode = "DUAL"
                chipModeScanBarcode.setBackgroundColor(Color.parseColor("#FFFFFF"))
                chipModeScanBarcode.setTextColor(Color.parseColor("#0A2A1B"))
                chipModeScanAi.setBackgroundColor(Color.parseColor("#0A2A1B"))
                chipModeScanAi.setTextColor(Color.parseColor("#FFFFFF"))
                tvModeScanLabel.text = "Deteksi Otomatis AI & Barcode Aktif..."
            } else {
                scanMode = "BARCODE"
                chipModeScanBarcode.setBackgroundColor(Color.parseColor("#0A2A1B"))
                chipModeScanBarcode.setTextColor(Color.parseColor("#FFFFFF"))
                chipModeScanAi.setBackgroundColor(Color.parseColor("#FFFFFF"))
                chipModeScanAi.setTextColor(Color.parseColor("#0A2A1B"))
                tvModeScanLabel.text = "Fokus Pemindai Barcode..."
            }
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
        if (isProcessingAi) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image

        if (scanMode == "BARCODE") {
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
                    .addOnCompleteListener { imageProxy.close() }
            } else {
                imageProxy.close()
            }
            return
        }

        // Mode DUAL atau AI: Deteksi Barcode & AI Object secara Simultans
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    var barcodeFound = false
                    for (barcode in barcodes) {
                        barcode.rawValue?.let { nilaiBarcode ->
                            if (nilaiBarcode.isNotEmpty()) {
                                barcodeFound = true
                                validasiBarcode(nilaiBarcode)
                            }
                        }
                    }

                    // Jika barcode fisik tidak terbaca di frame ini, jalankan pemindai objek AI!
                    if (!barcodeFound && (scanMode == "DUAL" || scanMode == "AI")) {
                        val bitmap = imageProxyToBitmap(imageProxy)
                        if (bitmap != null) {
                            val detection = objectDetector?.detectObject(bitmap, minConfidence = 0.35f)
                            if (detection != null) {
                                val detectedLabel = detection.label
                                val waktuSekarang = System.currentTimeMillis()
                                val isSameItem = (detectedLabel == lastScannedCode)

                                if (!isSameItem || (waktuSekarang - lastScanTime >= 1200)) {
                                    lastScanTime = waktuSekarang
                                    lastScannedCode = detectedLabel
                                    isProcessingAi = true
                                    val confPercent = (detection.confidence * 100).toInt()
                                    runOnUiThread {
                                        tvModeScanLabel.text = "AI: $detectedLabel ($confPercent%)"
                                    }
                                    prosesAiDetection(detectedLabel)
                                }
                            } else {
                                val waktuSekarang = System.currentTimeMillis()
                                if (waktuSekarang - lastScanTime > 1500) {
                                    lastScannedCode = null
                                }
                                runOnUiThread {
                                    tvModeScanLabel.text = "Deteksi Otomatis AI & Barcode Aktif..."
                                }
                            }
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

    private fun prosesAiDetection(label: String) {
        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val storePrefs = getSharedPreferences("StockinBoscuPrefs", MODE_PRIVATE)
        val mappedName = storePrefs.getString("AI_MAP_${currentUsername}_${label}", "") ?: ""
        val targetQuery = if (mappedName.isNotEmpty()) mappedName else label

        val productDao = AppDatabase.getDatabase(this).productDao()

        lifecycleScope.launch(Dispatchers.IO) {
            var product = productDao.getProductByNameOrBarcode("%$targetQuery%", targetQuery, currentUsername)

            if (product == null) {
                val allProds = productDao.getAllProducts(currentUsername)
                if (allProds.isNotEmpty()) {
                    product = allProds.find { p ->
                        p.namaProduk.contains(targetQuery, ignoreCase = true) ||
                        targetQuery.contains(p.namaProduk, ignoreCase = true) ||
                        p.barcode.equals(targetQuery, ignoreCase = true)
                    }

                    // Auto-link jika toko baru punya 1 produk
                    if (product == null && allProds.size == 1) {
                        product = allProds[0]
                        storePrefs.edit().putString("AI_MAP_${currentUsername}_${label}", product.namaProduk).apply()
                    }
                }
            }

            withContext(Dispatchers.Main) {
                isProcessingAi = false
                if (product != null) {
                    val existingItem = keranjangMap[product.barcode]
                    if (existingItem != null) {
                        if (existingItem.qty < product.stok) {
                            existingItem.qty += 1
                            updateUIKeranjang()
                            Toast.makeText(this@TransaksiActivity, "+1 ${product.namaProduk}!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this@TransaksiActivity, "Stok ${product.namaProduk} maksimal di keranjang", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        keranjangMap[product.barcode] = CartItem(product, 1)
                        updateUIKeranjang()
                        Toast.makeText(this@TransaksiActivity, "${product.namaProduk} ditambahkan!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    val allProds = withContext(Dispatchers.IO) { productDao.getAllProducts(currentUsername) }
                    if (allProds.isNotEmpty()) {
                        showQuickAiLinkerDialog(label, allProds, currentUsername)
                    } else {
                        Toast.makeText(this@TransaksiActivity, "AI mendeteksi objek ($label). Belum ada produk di toko.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showQuickAiLinkerDialog(label: String, allProds: List<ProductEntity>, username: String) {
        val prodNames = allProds.map { "${it.namaProduk} (Stok: ${it.stok})" }.toTypedArray()

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("AI Mendeteksi Objek (#$label)")
            .setMessage("Pilih produk yang sesuai di toko Anda untuk menghubungkan AI:")
            .setCancelable(true)
            .setOnDismissListener {
                isProcessingAi = false
            }
            .setItems(prodNames) { dialog, which ->
                val selectedProduct = allProds[which]
                val storePrefs = getSharedPreferences("StockinBoscuPrefs", MODE_PRIVATE)
                storePrefs.edit().putString("AI_MAP_${username}_${label}", selectedProduct.namaProduk).apply()

                val existingItem = keranjangMap[selectedProduct.barcode]
                if (existingItem != null) {
                    if (existingItem.qty < selectedProduct.stok) {
                        existingItem.qty += 1
                        updateUIKeranjang()
                    }
                } else {
                    keranjangMap[selectedProduct.barcode] = CartItem(selectedProduct, 1)
                    updateUIKeranjang()
                }
                Toast.makeText(this, "AI berhasil dihubungkan ke ${selectedProduct.namaProduk}!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun imageProxyToBitmap(imageProxy: androidx.camera.core.ImageProxy): Bitmap? {
        return try {
            val bitmap = imageProxy.toBitmap()
            val matrix = android.graphics.Matrix().apply {
                postRotate(imageProxy.imageInfo.rotationDegrees.toFloat())
            }
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            null
        }
    }

    private fun validasiBarcode(barcode: String) {
        val waktuSekarang = System.currentTimeMillis()
        val isSameItem = (barcode == lastScannedCode)
        if (isSameItem && (waktuSekarang - lastScanTime < 1200)) return
        
        lastScanTime = waktuSekarang
        lastScannedCode = barcode

        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val productDao = AppDatabase.getDatabase(this).productDao()

        lifecycleScope.launch {
            val product = productDao.getProductByBarcode(barcode, currentUsername)

            runOnUiThread {
                if (product != null) {
                    val existingItem = keranjangMap[barcode]
                    if (existingItem != null) {
                        if (existingItem.qty < product.stok) {
                            existingItem.qty += 1
                            updateUIKeranjang()
                            Toast.makeText(this@TransaksiActivity, "+1 ${product.namaProduk}!", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        keranjangMap[barcode] = CartItem(product, 1)
                        updateUIKeranjang()
                        Toast.makeText(this@TransaksiActivity, "${product.namaProduk} ditambahkan!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@TransaksiActivity, "Barcode: $barcode (Belum terdaftar)", Toast.LENGTH_SHORT).show()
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
        objectDetector?.close()
        cameraExecutor.shutdown()
    }
}