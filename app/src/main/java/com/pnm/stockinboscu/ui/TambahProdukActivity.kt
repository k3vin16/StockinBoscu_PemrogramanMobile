package com.pnm.stockinboscu.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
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
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ProductEntity
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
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

    private var fotoUri: Uri? = null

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
            Toast.makeText(this, "Izin kamera diperlukan untuk scan barcode!", Toast.LENGTH_SHORT).show()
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

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnSimpanProduk = findViewById<MaterialButton>(R.id.btnSimpanProduk)
        val cardTambahFoto = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardTambahFoto)

        cameraExecutor = Executors.newSingleThreadExecutor()

        btnBack.setOnClickListener { finish() }

        cardTambahFoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        btnSimpanProduk.setOnClickListener {
            simpanKeDatabase()
        }

        if (allPermissionsGranted()) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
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
                            runOnUiThread {
                                if (etBarcode.text.toString() != nilaiBarcode) {
                                    etBarcode.setText(nilaiBarcode)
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

    // Fungsi untuk menggandakan foto dari galeri ke memori internal aplikasi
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
        val barcode = etBarcode.text.toString().trim()
        val nama = etNamaProduk.text.toString().trim()
        val hargaBeliStr = etHargaBeli.text.toString().trim()
        val hargaJualStr = etHargaJual.text.toString().trim()
        val stokStr = etStokAwal.text.toString().trim()

        if (barcode.isEmpty() || nama.isEmpty() || hargaBeliStr.isEmpty() || hargaJualStr.isEmpty() || stokStr.isEmpty()) {
            Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
            return
        }

        val hargaBeli = hargaBeliStr.toIntOrNull() ?: 0
        val hargaJual = hargaJualStr.toIntOrNull() ?: 0
        val stok = stokStr.toIntOrNull() ?: 0

        // Salin foto ke internal sebelum menyimpan ke Room
        var pathFotoInternal: String? = null
        fotoUri?.let { uri ->
            pathFotoInternal = simpanFotoKeInternal(uri)
        }

        val prefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = prefs.getString("LOGGED_IN_USER", "") ?: ""

        val productDao = AppDatabase.getDatabase(this).productDao()

        lifecycleScope.launch {
            val existingProduct = productDao.getProductByBarcode(barcode, currentUsername)

            if (existingProduct != null) {
                etBarcode.error = "Barcode ini sudah terdaftar!"
                etBarcode.requestFocus()
            } else {
                val produkBaru = ProductEntity(
                    username = currentUsername,
                    barcode = barcode,
                    namaProduk = nama,
                    hargaBeli = hargaBeli,
                    hargaJual = hargaJual,
                    stok = stok,
                    fotoUri = pathFotoInternal // Menyimpan jalur internal yang aman
                )
                productDao.insertProduct(produkBaru)

                // Kirim Notifikasi Produk Baru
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

    private fun allPermissionsGranted() = ContextCompat.checkSelfPermission(
        this, Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}