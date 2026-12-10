package com.pnm.stockinboscu.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.card.MaterialCardView
import com.pnm.stockinboscu.MainActivity
import com.pnm.stockinboscu.R
import java.io.File
import java.io.FileOutputStream

class ProfilActivity : AppCompatActivity() {

    private lateinit var imgAvatarToko: ImageView
    private lateinit var tvNamaTokoProfil: TextView
    private lateinit var tvRoleProfil: TextView

    // Launcher untuk memilih foto profil dari galeri
    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val userPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
            val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""
            val savedPath = simpanFotoKeInternal(it)
            if (savedPath != null) {
                val prefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)
                prefs.edit().putString("FOTO_PROFIL_$currentUsername", savedPath).apply()
                tampilkanFotoProfil(savedPath)
                Toast.makeText(this, "Foto profil diperbarui!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Gagal menyimpan foto profil", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        supportActionBar?.hide()

        setupBottomNavigation()

        imgAvatarToko = findViewById(R.id.imgAvatarToko)
        tvNamaTokoProfil = findViewById(R.id.tvNamaTokoProfil)
        tvRoleProfil = findViewById(R.id.tvRoleProfil)

        val btnBackProfil = findViewById<ImageView>(R.id.btnBackProfil)
        val btnGantiFoto = findViewById<MaterialCardView>(R.id.btnGantiFoto)
        val menuInformasiToko = findViewById<MaterialCardView>(R.id.menuInformasiToko)
        val menuPengaturanAkun = findViewById<MaterialCardView>(R.id.menuPengaturanAkun)
        val menuSinkronisasiData = findViewById<MaterialCardView>(R.id.menuSinkronisasiData)
        val menuBantuan = findViewById<MaterialCardView>(R.id.menuBantuan)
        val menuLogout = findViewById<MaterialCardView>(R.id.menuLogout)

        btnBackProfil.setOnClickListener {
            finish()
        }

        // Aksi Ganti Foto Profil
        btnGantiFoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // 1. Menu Informasi Toko
        menuInformasiToko.setOnClickListener {
            startActivity(Intent(this, InformasiTokoActivity::class.java))
        }

        // 2. Menu Pengaturan Akun
        menuPengaturanAkun.setOnClickListener {
            val intent = Intent(this, PengaturanAkunActivity::class.java)
            startActivity(intent)
        }

        // 3. Menu Sinkronisasi Data MySQL
        menuSinkronisasiData.setOnClickListener {
            startActivity(Intent(this, SinkronisasiActivity::class.java))
        }

        // 4. Menu Bantuan & Panduan
        menuBantuan.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Panduan Cepat StockinBoscu")
                .setMessage(
                    "1. Tambah Barang: Masukkan produk beserta barcode di menu Produk.\n" +
                            "2. Kasir / Transaksi: Arahkan kamera ke barcode barang untuk otomatis masuk keranjang.\n" +
                            "3. Update Stok: Gunakan fitur Scan Barcode di menu Update Stok saat kulakan barang baru."
                )
                .setPositiveButton("Mengerti", null)
                .show()
        }

        // 5. Menu Logout dengan Custom Dialog
        menuLogout.setOnClickListener {
            val dialogView = layoutInflater.inflate(R.layout.dialog_logout, null)
            val dialog = AlertDialog.Builder(this)
                .setView(dialogView)
                .setCancelable(true)
                .create()

            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

            dialogView.findViewById<ImageView>(R.id.btnCloseDialogLogout).setOnClickListener {
                dialog.dismiss()
            }
            dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBatalLogout).setOnClickListener {
                dialog.dismiss()
            }
            dialogView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnYaKeluar).setOnClickListener {
                val prefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)
                prefs.edit().putBoolean("IS_LOGGED_IN", false).apply()
                dialog.dismiss()
                Toast.makeText(this, "Berhasil keluar akun", Toast.LENGTH_SHORT).show()
                finishAffinity()
            }

            dialog.show()
        }
    }

    override fun onResume() {
        super.onResume()
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav?.menu?.findItem(R.id.nav_profil)?.isChecked = true
        muatDataProfil()
    }

    private fun setupBottomNavigation() {
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView) ?: return
        bottomNav.menu.findItem(R.id.nav_profil)?.isChecked = true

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
                R.id.nav_produk -> {
                    val intent = Intent(this, ProdukActivity::class.java)
                    startActivity(intent)
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                    finish()
                    true
                }
                R.id.nav_profil -> true
                else -> false
            }
        }
    }

    private fun muatDataProfil() {
        val userPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
        val currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""

        val prefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)

        val usernameCapital = if (currentUsername.isNotEmpty()) {
            currentUsername.replaceFirstChar { it.uppercase() }
        } else {
            "Pemilik Toko"
        }

        val namaToko = prefs.getString("NAMA_TOKO_$currentUsername", null)
            ?: if (currentUsername.isNotEmpty()) "Toko $usernameCapital" else "Toko Sejahtera"

        val namaPemilik = prefs.getString("NAMA_PEMILIK_$currentUsername", null)
            ?: usernameCapital

        val fotoPath = prefs.getString("FOTO_PROFIL_$currentUsername", null)

        tvNamaTokoProfil.text = namaToko
        tvRoleProfil.text = "Pemilik: $namaPemilik"

        if (!fotoPath.isNullOrEmpty()) {
            tampilkanFotoProfil(fotoPath)
        }
    }

    private fun tampilkanFotoProfil(path: String) {
        val file = File(path)
        if (file.exists()) {
            imgAvatarToko.setImageDrawable(null)
            imgAvatarToko.imageTintList = null
            imgAvatarToko.clearColorFilter()
            imgAvatarToko.setPadding(0, 0, 0, 0)
            imgAvatarToko.scaleType = ImageView.ScaleType.CENTER_CROP
            imgAvatarToko.setImageURI(Uri.fromFile(file))
        }
    }

    private fun simpanFotoKeInternal(uri: Uri): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val userPrefs = getSharedPreferences("USER_PREFS", MODE_PRIVATE)
            val currentUsername = userPrefs.getString("LOGGED_IN_USER", "default") ?: "default"
            val fileTujuan = File(filesDir, "avatar_toko_${currentUsername}_${System.currentTimeMillis()}.jpg")
            val outputStream = FileOutputStream(fileTujuan)
            inputStream.copyTo(outputStream)
            inputStream.close()
            outputStream.close()
            fileTujuan.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
