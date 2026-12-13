package com.pnm.stockinboscu.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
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
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.firestore.FirebaseFirestore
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
import java.io.FileOutputStream
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class TambahProdukActivity : AppCompatActivity() {

    private lateinit var viewFinder: PreviewView
    private lateinit var cameraExecutor: ExecutorService

    private lateinit var etBarcode: TextInputEditText
    private lateinit var etNamaProduk: TextInputEditText
    private lateinit var etHargaBeli: TextInputEditText
    private lateinit var etHargaJual: TextInputEditText
    private lateinit var etStokAwal: TextInputEditText

    private lateinit var chipModeScanAi: MaterialButton
    private lateinit var chipModeScanBarcode: MaterialButton
    private lateinit var tvModeScanLabel: TextView

    private var objectDetector: ProductObjectDetector? = null
    private var scanMode: String = "DUAL" // "DUAL", "AI", "BARCODE"
    private var fotoUri: Uri? = null
    private var lastAiDetectTime = 0L
    private var detectedAiLabel: String? = null

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoUri = uri
            val imgPreviewFoto = findViewById<ImageView>(R.id.imgPreviewFoto)
            imgPreviewFoto.setImageDrawable(null)
            imgPreviewFoto.imageTintList = null
            imgPreviewFoto.clearColorFilter()
            imgPreviewFoto.setPadding(0, 0, 0, 0)
            imgPreviewFoto.scaleType = ImageView.ScaleType.CENTER_CROP
            imgPreviewFoto.setImageURI(uri)
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            startCamera()
        } else {
            Toast.makeText(this, "Izin kamera diperlukan untuk scan!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tambah_produk)
        supportActionBar?.hide()

        viewFinder = findViewById(R.id.viewFinder)
        etBarcode = findViewById(R.id.etBarcode)
        etNamaProduk = findViewById(R.id.etNamaProduk)
        etHargaBeli = findViewById(R.id.etHargaBeli)
        etHargaJual = findViewById(R.id.etHargaJual)
        etStokAwal = findViewById(R.id.etStokAwal)

        chipModeScanAi = findViewById(R.id.chipModeScanAi)
        chipModeScanBarcode = findViewById(R.id.chipModeScanBarcode)
        tvModeScanLabel = findViewById(R.id.tvModeScanLabel)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnSimpanProduk = findViewById<MaterialButton>(R.id.btnSimpanProduk)
        val cardTambahFoto = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardTambahFoto)

        cameraExecutor = Executors.newSingleThreadExecutor()
        objectDetector = ProductObjectDetector(this)

        btnBack.setOnClickListener { finish() }

        cardTambahFoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnSimpanProduk.setOnClickListener {
            simpanKeDatabase()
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
        val mediaImage = imageProxy.image

        if (scanMode == "BARCODE") {
            if (mediaImage != null) {
                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                val scanner = BarcodeScanning.getClient()
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        for (barcode in barcodes) {
                            barcode.rawValue?.let { nilaiBarcode ->
                                runOnUiThread {
                                    if (etBarcode.text.toString() != nilaiBarcode) {
                                        etBarcode.setText(nilaiBarcode)
                                        Toast.makeText(this, "Barcode Terbaca: $nilaiBarcode", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    }
                    .addOnCompleteListener { imageProxy.close() }
            } else {
                imageProxy.close()
            }
            return
        }

        // Mode DUAL atau AI: Jalankan Barcode & AI Object Detector secara Simultans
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
                                runOnUiThread {
                                    if (etBarcode.text.toString() != nilaiBarcode) {
                                        etBarcode.setText(nilaiBarcode)
                                        Toast.makeText(this, "Barcode Terbaca: $nilaiBarcode", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    }

                    // Jika barcode fisik tidak terbaca, jalankan pemindai objek AI!
                    if (!barcodeFound && (scanMode == "DUAL" || scanMode == "AI")) {
                        val waktuSekarang = System.currentTimeMillis()
                        if (waktuSekarang - lastAiDetectTime >= 1200) {
                            val bitmap = imageProxyToBitmap(imageProxy)
                            if (bitmap != null) {
                                val detection = objectDetector?.detectObject(bitmap, minConfidence = 0.35f)
                                if (detection != null) {
                                    lastAiDetectTime = waktuSekarang
                                    detectedAiLabel = detection.label
                                    val confPercent = (detection.confidence * 100).toInt()
                                    runOnUiThread {
                                        if (etNamaProduk.text.isNull_or_empty() || etNamaProduk.text.toString() == detection.label) {
                                            etNamaProduk.setText(detection.label)
                                            tvModeScanLabel.text = "AI: ${detection.label} ($confPercent%)"
                                            Toast.makeText(this, "AI Mendeteksi: ${detection.label}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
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

    private fun CharSequence?.isNull_or_empty(): Boolean = this == null || this.isEmpty()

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

    private fun simpanFotoKeInternal(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(filesDir, "PRODUK_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.copyTo(outputStream)
            inputStream?.close()
            outputStream.close()
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    private fun simpanKeDatabase() {
        var barcodeInput = etBarcode.text.toString().trim()
        val nama = etNamaProduk.text.toString().trim()
        val hargaBeliStr = etHargaBeli.text.toString().trim()
        val hargaJualStr = etHargaJual.text.toString().trim()
        val stokStr = etStokAwal.text.toString().trim()

        if (nama.isEmpty() || hargaBeliStr.isEmpty() || hargaJualStr.isEmpty() || stokStr.isEmpty()) {
            Toast.makeText(this, "Nama, harga, dan stok wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        if (barcodeInput.isEmpty()) {
            barcodeInput = "BC_${System.currentTimeMillis()}"
        }

        val hargaBeli = hargaBeliStr.toIntOrNull() ?: 0
        val hargaJual = hargaJualStr.toIntOrNull() ?: 0
        val stok = stokStr.toIntOrNull() ?: 0

        var pathFotoInternal: String? = null
        fotoUri?.let { uri ->
            pathFotoInternal = simpanFotoKeInternal(uri)
        }

        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val productDao = AppDatabase.getDatabase(this).productDao()

        lifecycleScope.launch(Dispatchers.IO) {
            val existingProduct = productDao.getProductByBarcode(barcodeInput, currentUsername)

            if (existingProduct != null) {
                withContext(Dispatchers.Main) {
                    etBarcode.error = "Barcode ini sudah terdaftar untuk '${existingProduct.namaProduk}'!"
                    etBarcode.requestFocus()
                }
            } else {
                val produkBaru = ProductEntity(
                    username = currentUsername,
                    barcode = barcodeInput,
                    namaProduk = nama,
                    hargaBeli = hargaBeli,
                    hargaJual = hargaJual,
                    stok = stok,
                    fotoUri = pathFotoInternal
                )
                productDao.insertProduct(produkBaru)

                val rawAiLabel = detectedAiLabel
                if (!rawAiLabel.isNullOrEmpty()) {
                    val storePrefs = getSharedPreferences("StockinBoscuPrefs", MODE_PRIVATE)
                    storePrefs.edit().putString("AI_MAP_${currentUsername}_${rawAiLabel}", nama).apply()
                }

                try {
                    val firestore = FirebaseFirestore.getInstance()
                    val userDocId = currentUsername.lowercase(Locale.getDefault())
                    val cloudProdMap = hashMapOf(
                        "barcode" to barcodeInput,
                        "namaProduk" to nama,
                        "hargaBeli" to hargaBeli,
                        "hargaJual" to hargaJual,
                        "stok" to stok,
                        "username" to currentUsername,
                        "updatedAt" to System.currentTimeMillis()
                    )
                    firestore.collection("users")
                        .document(userDocId)
                        .collection("products")
                        .document(barcodeInput)
                        .set(cloudProdMap)
                        .await()
                } catch (_: Exception) {}

                withContext(Dispatchers.Main) {
                    com.pnm.stockinboscu.utils.NotificationHelper.kirimNotifikasi(
                        this@TambahProdukActivity,
                        "Produk Baru Ditambahkan 📦",
                        "$nama berhasil ditambahkan dengan stok awal $stok unit.",
                        "PRODUK",
                        currentUsername
                    )

                    Toast.makeText(this@TambahProdukActivity, "Barang berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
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