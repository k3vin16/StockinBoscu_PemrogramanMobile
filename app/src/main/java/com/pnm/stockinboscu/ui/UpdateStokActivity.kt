package com.pnm.stockinboscu.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ProductEntity
import com.pnm.stockinboscu.utils.ProductObjectDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class UpdateStokActivity : AppCompatActivity() {
    private lateinit var viewFinder: PreviewView
    private lateinit var cameraExecutor: ExecutorService

    private lateinit var cardDetailProduk: MaterialCardView
    private lateinit var btnUpdateStok: MaterialButton
    
    private lateinit var tvNamaProduk: TextView
    private lateinit var tvStokSaatIni: TextView
    private lateinit var imgProduk: ImageView
    private lateinit var cardGantiFotoUpdate: MaterialCardView

    private lateinit var chipModeScanAi: MaterialButton
    private lateinit var chipModeScanBarcode: MaterialButton
    private lateinit var tvModeScanLabel: TextView
    
    private lateinit var etHargaBeliUpdate: TextInputEditText
    private lateinit var etHargaJualUpdate: TextInputEditText
    private lateinit var etJumlahTambahan: TextInputEditText

    private var objectDetector: ProductObjectDetector? = null
    private var scanMode: String = "DUAL" // "DUAL", "AI", "BARCODE"
    private var hasScannedCurrentObject: Boolean = false // Pengunci Anti-Spam Single-Shot per objek
    private var scannedProduct: ProductEntity? = null
    private var selectedFotoPath: String? = null

    private val selectPhotoLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedPath = copyUriToInternalStorage(it)
            if (savedPath != null) {
                selectedFotoPath = savedPath
                imgProduk.setImageDrawable(null)
                imgProduk.imageTintList = null
                imgProduk.colorFilter = null
                imgProduk.setPadding(0, 0, 0, 0)
                imgProduk.scaleType = ImageView.ScaleType.CENTER_CROP
                imgProduk.setImageURI(Uri.fromFile(File(savedPath)))
                Toast.makeText(this, "Foto produk berhasil dipilih", Toast.LENGTH_SHORT).show()
            }
        }
    }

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
        setContentView(R.layout.activity_update_stok)
        supportActionBar?.hide()

        viewFinder = findViewById(R.id.viewFinder)
        cameraExecutor = Executors.newSingleThreadExecutor()
        objectDetector = ProductObjectDetector(this)

        cardDetailProduk = findViewById(R.id.cardDetailProduk)
        btnUpdateStok = findViewById(R.id.btnUpdateStok)
        cardGantiFotoUpdate = findViewById(R.id.cardGantiFotoUpdate)

        chipModeScanAi = findViewById(R.id.chipModeScanAi)
        chipModeScanBarcode = findViewById(R.id.chipModeScanBarcode)
        tvModeScanLabel = findViewById(R.id.tvModeScanLabel)
        
        tvNamaProduk = findViewById(R.id.tvNamaProduk)
        tvStokSaatIni = findViewById(R.id.tvStokSaatIni)
        imgProduk = findViewById(R.id.imgProduk)
        
        etHargaBeliUpdate = findViewById(R.id.etHargaBeliUpdate)
        etHargaJualUpdate = findViewById(R.id.etHargaJualUpdate)
        etJumlahTambahan = findViewById(R.id.etJumlahTambahan)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener { finish() }

        val openPhotoPicker = {
            selectPhotoLauncher.launch("image/*")
        }

        cardGantiFotoUpdate.setOnClickListener { openPhotoPicker() }
        imgProduk.setOnClickListener { openPhotoPicker() }

        btnUpdateStok.setOnClickListener {
            simpanUpdateStok()
        }

        setupModeSwitchers()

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
        if (scannedProduct != null) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image

        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            val scanner = BarcodeScanning.getClient()

            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    var itemFound = false

                    // 1. Cek Pemindai Barcode Fisik
                    if (scanMode == "DUAL" || scanMode == "BARCODE") {
                        for (barcode in barcodes) {
                            barcode.rawValue?.let { nilaiBarcode ->
                                if (nilaiBarcode.isNotEmpty()) {
                                    itemFound = true
                                    if (!hasScannedCurrentObject) {
                                        hasScannedCurrentObject = true
                                        validasiBarcode(nilaiBarcode)
                                    }
                                }
                            }
                        }
                    }

                    // 2. Jika Barcode tidak terbaca di frame & Mode DUAL/AI aktif, Cek AI Object Detector
                    if (!itemFound && (scanMode == "DUAL" || scanMode == "AI")) {
                        val bitmap = imageProxyToBitmap(imageProxy)
                        if (bitmap != null) {
                            val detection = objectDetector?.detectObject(bitmap, minConfidence = 0.55f)
                            if (detection != null) {
                                itemFound = true
                                if (!hasScannedCurrentObject) {
                                    hasScannedCurrentObject = true
                                    val confPercent = (detection.confidence * 100).toInt()
                                    runOnUiThread {
                                        tvModeScanLabel.text = "AI: ${detection.label} ($confPercent%)"
                                    }
                                    prosesAiDetection(detection.label)
                                }
                            }
                        }
                    }

                    // 3. KAMERA BERSIH / TIDAK ADA OBJEK DI FRAME: Reset Pengunci Anti-Spam!
                    if (!itemFound) {
                        hasScannedCurrentObject = false
                        runOnUiThread {
                            tvModeScanLabel.text = "Arahkan kamera ke produk/barcode..."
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
                if (product != null) {
                    scannedProduct = product
                    selectedFotoPath = product.fotoUri

                    tvNamaProduk.text = product.namaProduk
                    tvStokSaatIni.text = product.stok.toString()
                    etHargaBeliUpdate.setText(product.hargaBeli.toString())
                    etHargaJualUpdate.setText(product.hargaJual.toString())
                    etJumlahTambahan.setText("0")

                    if (product.fotoUri != null && File(product.fotoUri).exists()) {
                        imgProduk.setImageDrawable(null)
                        imgProduk.imageTintList = null
                        imgProduk.colorFilter = null
                        imgProduk.setPadding(0, 0, 0, 0)
                        imgProduk.scaleType = ImageView.ScaleType.CENTER_CROP
                        imgProduk.setImageURI(Uri.fromFile(File(product.fotoUri)))
                    } else {
                        imgProduk.setImageResource(R.drawable.ic_add_photo)
                    }

                    tampilkanDetail()
                    Toast.makeText(this@UpdateStokActivity, "AI Mendeteksi: ${product.namaProduk}", Toast.LENGTH_SHORT).show()
                } else {
                    val allProds = withContext(Dispatchers.IO) { productDao.getAllProducts(currentUsername) }
                    if (allProds.isNotEmpty()) {
                        showQuickAiLinkerDialog(label, allProds, currentUsername)
                    } else {
                        Toast.makeText(this@UpdateStokActivity, "AI Mendeteksi: $label (Belum terdaftar di toko)", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun showQuickAiLinkerDialog(label: String, allProds: List<ProductEntity>, username: String) {
        val prodNames = allProds.map { "${it.namaProduk} (Stok: ${it.stok})" }.toTypedArray()

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("AI Mendeteksi Objek (#$label)")
            .setMessage("Pilih produk di toko Anda untuk dihubungkan ke AI:")
            .setCancelable(true)
            .setItems(prodNames) { dialog, which ->
                val selectedProduct = allProds[which]
                val storePrefs = getSharedPreferences("StockinBoscuPrefs", MODE_PRIVATE)
                storePrefs.edit().putString("AI_MAP_${username}_${label}", selectedProduct.namaProduk).apply()

                scannedProduct = selectedProduct
                selectedFotoPath = selectedProduct.fotoUri

                tvNamaProduk.text = selectedProduct.namaProduk
                tvStokSaatIni.text = selectedProduct.stok.toString()
                etHargaBeliUpdate.setText(selectedProduct.hargaBeli.toString())
                etHargaJualUpdate.setText(selectedProduct.hargaJual.toString())
                etJumlahTambahan.setText("0")

                if (selectedProduct.fotoUri != null && File(selectedProduct.fotoUri).exists()) {
                    imgProduk.setImageDrawable(null)
                    imgProduk.imageTintList = null
                    imgProduk.colorFilter = null
                    imgProduk.setPadding(0, 0, 0, 0)
                    imgProduk.scaleType = ImageView.ScaleType.CENTER_CROP
                    imgProduk.setImageURI(Uri.fromFile(File(selectedProduct.fotoUri)))
                } else {
                    imgProduk.setImageResource(R.drawable.ic_add_photo)
                }

                tampilkanDetail()
                Toast.makeText(this, "Berhasil dihubungkan ke ${selectedProduct.namaProduk}!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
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
        if (scannedProduct != null) return

        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val database = AppDatabase.getDatabase(this)
        val productDao = database.productDao()

        lifecycleScope.launch {
            val product = productDao.getProductByBarcode(barcode, currentUsername)
            if (product != null) {
                scannedProduct = product
                selectedFotoPath = product.fotoUri
                
                tvNamaProduk.text = product.namaProduk
                tvStokSaatIni.text = product.stok.toString()
                etHargaBeliUpdate.setText(product.hargaBeli.toString())
                etHargaJualUpdate.setText(product.hargaJual.toString())
                etJumlahTambahan.setText("0")
                
                if (product.fotoUri != null && File(product.fotoUri).exists()) {
                    imgProduk.setImageDrawable(null)
                    imgProduk.imageTintList = null
                    imgProduk.colorFilter = null
                    imgProduk.setPadding(0, 0, 0, 0)
                    imgProduk.scaleType = ImageView.ScaleType.CENTER_CROP
                    imgProduk.setImageURI(Uri.fromFile(File(product.fotoUri)))
                } else {
                    imgProduk.setImageResource(R.drawable.ic_add_photo)
                }

                tampilkanDetail()
            } else {
                sembunyikanDetail()
                Toast.makeText(this@UpdateStokActivity, "Produk belum terdaftar di toko Anda!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun tampilkanDetail() {
        cardDetailProduk.visibility = View.VISIBLE
    }

    private fun sembunyikanDetail() {
        scannedProduct = null
        selectedFotoPath = null
        hasScannedCurrentObject = false
        cardDetailProduk.visibility = View.GONE
        etHargaBeliUpdate.setText("")
        etHargaJualUpdate.setText("")
        etJumlahTambahan.setText("")
    }

    private fun simpanUpdateStok() {
        val product = scannedProduct ?: return

        val hargaBeliStr = etHargaBeliUpdate.text.toString().trim()
        val hargaJualStr = etHargaJualUpdate.text.toString().trim()
        val tambahanStr = etJumlahTambahan.text.toString().trim()

        if (hargaBeliStr.isEmpty() || hargaJualStr.isEmpty()) {
            Toast.makeText(this, "Harga beli dan harga jual wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val hargaBeliInt = hargaBeliStr.toIntOrNull() ?: product.hargaBeli
        val hargaJualInt = hargaJualStr.toIntOrNull() ?: product.hargaJual
        val tambahan = tambahanStr.toIntOrNull() ?: 0

        if (hargaBeliInt <= 0 || hargaJualInt <= 0) {
            Toast.makeText(this, "Harga harus lebih dari 0", Toast.LENGTH_SHORT).show()
            return
        }

        if (tambahan < 0) {
            Toast.makeText(this, "Jumlah tambahan stok tidak boleh negatif", Toast.LENGTH_SHORT).show()
            return
        }

        val stokBaru = product.stok + tambahan
        val updatedProduct = product.copy(
            hargaBeli = hargaBeliInt,
            hargaJual = hargaJualInt,
            stok = stokBaru,
            fotoUri = selectedFotoPath ?: product.fotoUri
        )

        lifecycleScope.launch {
            val database = AppDatabase.getDatabase(this@UpdateStokActivity)
            database.productDao().updateProduct(updatedProduct)

            val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
            val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

            val notifPesan = if (tambahan > 0) {
                "Data ${product.namaProduk} diperbarui (+ $tambahan stok, total: $stokBaru pcs)."
            } else {
                "Data ${product.namaProduk} (foto & harga) berhasil diperbarui."
            }

            com.pnm.stockinboscu.utils.NotificationHelper.kirimNotifikasi(
                this@UpdateStokActivity,
                "Produk Diperbarui 🔄",
                notifPesan,
                "STOK",
                currentUsername
            )

            Toast.makeText(this@UpdateStokActivity, "Data produk berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            sembunyikanDetail()
            finish()
        }
    }

    private fun copyUriToInternalStorage(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val fileName = "PRODUCT_${System.currentTimeMillis()}.jpg"
            val file = File(filesDir, fileName)
            file.outputStream().use { outputStream ->
                inputStream.copyTo(outputStream)
            }
            file.absolutePath
        } catch (_: Exception) {
            null
        }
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