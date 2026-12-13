<p align="center">
  <img src="docs/assets/hero.svg" width="100%" alt="StockinBoscu"/>
</p>

# StockinBoscu

### Sistem Kasir Pintar (POS), Manajemen Stok & Asisten AI Bisnis UMKM Berbasis Computer Vision

<p align="center">
  <img src="https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=24&duration=3000&pause=1000&color=0A9B54&center=true&vCenter=true&width=750&lines=Pemindai+Kamera+AI+Utama+untuk+UMKM;Smart+Point+of+Sale+%26+Manajemen+Stok;Deteksi+Objek+Produk+Otomatis+Real-Time;StockinBoscu+AI+Co-Pilot+Bisnis" alt="Typing SVG" />
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Fitur_Utama-AI_Camera_Scan-0A9B54?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Database-Room%20%7C%20Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" />
  <img src="https://img.shields.io/badge/Status-Aktif-blue?style=for-the-badge" />
</p>

<p align="center">
  <b>StockinBoscu</b> adalah aplikasi Android Native cerdas berbasis <b>Kamera AI (Computer Vision)</b> yang dirancang untuk mempercepat transaksi kasir dan pengelolaan stok barang UMKM. Pengguna cukup mengarahkan kamera ke produk, dan sistem AI akan langsung mengenali serta memproses barang secara otomatis.
</p>

<p align="center">
  <img src="docs/assets/flow.svg" width="100%" alt="Alur pemindaian"/>
</p>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Daftar Isi

<p align="center">
  <a href="#tentang-proyek"><kbd> <br> Tentang Proyek <br> </kbd></a>
  <a href="#mengapa-stockinboscu-berbeda"><kbd> <br> Mengapa StockinBoscu Berbeda <br> </kbd></a>
  <a href="#tampilan-aplikasi-screenshots"><kbd> <br> Tampilan Aplikasi (Screenshots) <br> </kbd></a>
  <a href="#fitur-fitur-utama"><kbd> <br> Fitur-Fitur Utama <br> </kbd></a>
  <a href="#arsitektur-sistem"><kbd> <br> Arsitektur Sistem <br> </kbd></a>
  <a href="#teknologi-yang-digunakan"><kbd> <br> Teknologi yang Digunakan <br> </kbd></a>
  <a href="#struktur-folder-proyek"><kbd> <br> Struktur Folder Proyek <br> </kbd></a>
  <a href="#instalasi--pengaturan"><kbd> <br> Instalasi & Pengaturan <br> </kbd></a>
  <a href="#keamanan--api-key"><kbd> <br> Keamanan & API Key <br> </kbd></a>
  <a href="#pengembangan-masa-depan"><kbd> <br> Pengembangan Masa Depan <br> </kbd></a>
</p>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Tentang Proyek

**StockinBoscu** (`com.pnm.stockinboscu`) memelopori penggunaan **Pemindai Kamera AI (Computer Vision)** sebagai metode utama identifikasi produk untuk kasir dan manajemen stok toko ritel/kelontong UMKM.

Dibandingkan aplikasi kasir konvensional yang mengandalkan pengetikan manual atau pencarian barcode satu per satu, StockinBoscu memprioritaskan **Kamera AI Objek Deteksi**. Cukup arahkan kamera HP ke barang di meja kasir, sistem AI akan langsung mengenali produk, mencocokkannya dengan katalog toko via *Smart 1-Tap AI Linker*, dan memasukkannya ke keranjang belanja dalam hitungan detik.

### Tujuan Utama Proyek

<table>
  <tr>
    <td width="50%" valign="top"><b>Mempercepat Kasir</b><br/>Menggunakan Kamera AI sebagai metode pemindaian utama untuk mengurangi antrean di toko.</td>
    <td width="50%" valign="top"><b>Meningkatkan Efisiensi</b><br/>Mengeliminasi pencarian manual dan pengetikan nama produk yang memakan waktu.</td>
  </tr>
  <tr>
    <td valign="top"><b>Manajemen Stok Otomatis</b><br/>Memotong stok di database secara real-time dan memberikan notifikasi stok menipis (&lt;= 5 unit).</td>
    <td valign="top"><b>Asisten AI Bisnis</b><br/>Memberikan rekomendasi promo, analisis omzet, dan laporan bisnis via AI Chatbot Co-Pilot.</td>
  </tr>
</table>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Mengapa StockinBoscu Berbeda?

StockinBoscu menjadikan **Pemindai Kamera AI** sebagai fitur unggulan nomor 1.

| Fitur / Teknologi | Fungsi & Implementasi Utama | Keunggulan Utama |
| :--- | :--- | :--- |
| **Kamera AI Scan Barang (Fitur Utama)** | YOLOv8 / TensorFlow Lite (`model_produk.tflite`) | Deteksi barang instan via kamera tanpa perlu mencari garis barcode |
| **Smart 1-Tap AI Linker** | Pemetaan Otomatis Objek AI ➔ Katalog Toko | Menghubungkan hasil deteksi AI ke data barang toko secara permanen |
| **Scan Barcode (Fallback)** | Google ML Kit Barcode Scanning | Mode cadangan jika kode barcode fisik ingin digunakan |
| **Pembayaran Multi-Metode** | Tunai (Kalkulator Kembalian) & QRIS | Verifikasi pembayaran QRIS otomatis real-time |
| **StockinBoscu AI Co-Pilot** | Groq (Llama 3.3 70B) & Google Gemini AI | Asisten bisnis yang memahami data stok & omzet toko Anda |
| **Sinkronisasi Lintas HP** | Firebase Cloud Firestore + Room DB | Login di HP mana pun, akun & katalog produk otomatis terunduh |

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Tampilan Aplikasi (Screenshots)

> **Tips:** Anda dapat menyimpan foto *screenshot* aplikasi Anda ke dalam folder `docs/screenshots/` di GitHub agar otomatis tampil di sini.

<p align="center">
  <img src="docs/screenshots/dashboard1.png" width="45%" alt="Dashboard Utama"/>
  <img src="docs/screenshots/dashboard2.png" width="45%" alt="Grafik Penjualan &amp; AI Insight"/>
</p>

<p align="center">
  <img src="docs/screenshots/ai-scanner.png" width="45%" alt="Kamera AI Scan Barang"/>
  <img src="docs/screenshots/pos-checkout.png" width="45%" alt="Transaksi Kasir"/>
</p>

<p align="center">
  <img src="docs/screenshots/ai-chat.png" width="45%" alt="Asisten AI Chatbot"/>
  <img src="docs/screenshots/payment.png" width="45%" alt="Layar Pembayaran &amp; QRIS"/>
</p>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Fitur-Fitur Utama

<details open>
<summary><b>01. Pemindai Kamera AI Utama (YOLOv8 Computer Vision)</b></summary>
<br/>

Fitur utama yang menjadikan proses transaksi dan manajemen produk sangat cepat:

- **Model AI YOLOv8 On-Device**: Menggunakan model kustom `model_produk.tflite` (Input `320 × 320`) yang berjalan cepat di perangkat secara offline.
- **Smart 1-Tap AI Linker**: Secara otomatis menghubungkan hasil deteksi objek AI (`AI_MAP_`) dengan nama dan harga produk asli di katalog toko Anda.
- **Deteksi Kamera Live Responsif**: Mengenali produk dari bodi kamera secara real-time dengan batas kecocokan fleksibel (`35% - 70% confidence`).
- **Mode Barcode Fallback**: Menyediakan tombol switch cepat ke Mode Barcode (Google ML Kit) sebagai cadangan jika diperlukan.

</details>

<details>
<summary><b>02. Transaksi Kasir Pintar (Smart POS)</b></summary>
<br/>

- Keranjang belanja real-time dengan pengontrol kuantitas (+, -, hapus, edit manual).
- Pemindaian produk instan tanpa jeda untuk barang berbeda.
- Pembayaran **Tunai**: Kalkulator kembalian otomatis real-time.
- Pembayaran **QRIS**: Bingkai kode QRIS resmi dengan indikator verifikasi pembayaran otomatis real-time.

</details>

<details>
<summary><b>03. StockinBoscu AI Chatbot (Business Co-Pilot)</b></summary>
<br/>

Asisten AI interaktif yang membantu pemilik toko menganalisis operasional:

- Menggunakan **Groq Cloud AI (Llama 3.3 70B)** & **Google Gemini AI SDK**.
- Mengolah data produk, stok menipis, omzet harian, dan profit kumulatif dari Room DB.
- **Guardrail Ketat**: Khusus menjawab pertanyaan toko & bisnis, menolak pertanyaan di luar topik toko secara sopan, serta balasan bersih tanpa emoji/markdown `*` mentah.
- Quick Suggestion Chips: `Stok Menipis`, `Omzet Hari Ini`, `Saran Bisnis`, `Produk Terlaris`.

</details>

<details>
<summary><b>04. Dashboard Analisis & Grafik Penjualan</b></summary>
<br/>

- Visualisasi grafik area omzet penjualan (**MPAndroidChart**) dengan 4 filter periode (*Harian, Mingguan, Bulanan, Tahunan*).
- Progress bar pencapaian target harian dan skor kesehatan inventaris toko.

</details>

<details>
<summary><b>05. Manajemen Produk & Edit Stok</b></summary>
<br/>

- Tambah produk baru dengan foto galeri, harga beli/jual, dan stok awal.
- Pembaru produk serbaguna di `UpdateStokActivity` (edit foto, harga beli, harga jual, dan stok) dilengkapi penguncian kamera otomatis saat edit.

</details>

<details>
<summary><b>06. Sinkronisasi Cloud & Login Multi-Device</b></summary>
<br/>

- Penyimpanan lokal cepat via **Room Database** (SQLite).
- Sinkronisasi cloud via **Firebase Cloud Firestore**.
- **Login Multi-Device**: Mendaftar di HP A, lalu login di HP B ➔ Akun dan seluruh katalog produk toko otomatis terunduh dan siap digunakan!

</details>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Arsitektur Sistem

```mermaid
flowchart TB
    USER([Pemilik Toko / Kasir])

    subgraph PRESENTATION["Presentation Layer (UI Material3)"]
        MAIN["MainActivity / Dashboard"]
        POS["TransaksiActivity - Kasir"]
        PRODUCT["ProductActivity & Tambah/UpdateStok"]
        CHAT["AiChatActivity - StockinBoscu AI"]
        PAYMENT["PembayaranActivity"]
    end

    subgraph CAMERA["Camera & AI Engine Layer"]
        CAM["CameraX Live Stream"]
        YOLO["YOLOv8 TensorFlow Lite (model_produk.tflite)"]
        BARCODE["Google ML Kit Barcode Scanner"]
        LINKER["Smart 1-Tap AI Linker"]
    end

    subgraph DATA["Data & Storage Layer"]
        ROOM[("Room Database (SQLite Local)")]
        PREF["SharedPreferences"]
        FIREBASE[("Firebase Cloud Firestore")]
    end

    subgraph CLOUD_AI["Cloud AI Services"]
        GROQ["Groq Cloud API (Llama 3.3 70B)"]
        GEMINI["Google Gemini AI SDK"]
    end

    USER --> MAIN
    USER --> POS
    USER --> PRODUCT
    USER --> CHAT

    POS --> CAM
    PRODUCT --> CAM
    CAM --> YOLO
    CAM --> BARCODE
    YOLO --> LINKER
    BARCODE --> LINKER
    LINKER --> ROOM

    MAIN <--> ROOM
    POS <--> ROOM
    PRODUCT <--> ROOM
    
    CHAT <--> ROOM
    CHAT <--> GROQ
    CHAT <--> GEMINI

    ROOM <--> FIREBASE

    classDef default fill:#06281A,stroke:#2FE08A,color:#ffffff
```

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Teknologi yang Digunakan

<details open>
<summary><b>Core Development</b></summary>
<br/>

- **Bahasa & Platform**: Kotlin 2.1.20 / Android Native
- **Android SDK**: Compile SDK 37, Target SDK 35, Min SDK 24 (Android 7.0+)
- **Arsitektur**: Layered MVVM with Kotlin Coroutines (`Dispatchers.IO` & `Dispatchers.Main`)

</details>

<details>
<summary><b>Kamera & AI Computer Vision</b></summary>
<br/>

- **CameraX 1.3.1**: Core, Camera2, Lifecycle, View
- **AI Object Detection Utama**: LiteRT / TensorFlow Lite 2.14.0 (`model_produk.tflite` & `labels.txt`)
- **Barcode Scanner Fallback**: Google ML Kit Barcode Scanning 17.2.0

</details>

<details>
<summary><b>Database & Cloud</b></summary>
<br/>

- **Local DB**: Room Database 2.8.5 (SQLite ORM)
- **Cloud DB**: Firebase Cloud Firestore 27.2.0 (Multi-Device User & Product Sync)
- **Preferences**: SharedPreferences (`USER_PREFS`, `StockinBoscuPrefs`, `TRANSACTIONS_PREFS_$user`)

</details>

<details>
<summary><b>AI Chatbot & Networking</b></summary>
<br/>

- **Cloud LLM**: Groq Cloud API (`llama-3.3-70b-versatile`)
- **Google Generative AI**: Gemini AI SDK 0.9.0
- **Networking**: Retrofit 2.9.0, Gson 2.9.0, HttpURLConnection

</details>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Struktur Folder Proyek

<details>
<summary><b>Klik untuk membuka struktur folder</b></summary>

```text
StockinBoscu/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── assets/
│   │   │   │   ├── labels.txt                # Label kelas objek AI
│   │   │   │   └── model_produk.tflite       # Model AI YOLOv8 On-Device
│   │   │   │
│   │   │   ├── java/com/pnm/stockinboscu/
│   │   │   │   ├── MainActivity.kt           # Dashboard & Grafik Penjualan
│   │   │   │   ├── data/                     # Room Entities & DAOs
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── ProductEntity.kt
│   │   │   │   │   ├── ProductDao.kt
│   │   │   │   │   ├── UserEntity.kt
│   │   │   │   │   ├── UserDao.kt
│   │   │   │   │   ├── TransactionEntity.kt
│   │   │   │   │   └── TransactionDao.kt
│   │   │   │   ├── ui/                       # Screen Activities & Adapters
│   │   │   │   │   ├── TransaksiActivity.kt  # Kasir Live & Kamera AI
│   │   │   │   │   ├── TambahProdukActivity.kt
│   │   │   │   │   ├── UpdateStokActivity.kt
│   │   │   │   │   ├── AiChatActivity.kt     # StockinBoscu AI Chatbot
│   │   │   │   │   ├── PembayaranActivity.kt # Cash & QRIS Payment
│   │   │   │   │   ├── LoginActivity.kt      # Cloud Multi-Device Login
│   │   │   │   │   └── RegisterActivity.kt
│   │   │   │   └── utils/
│   │   │   │       └── ProductObjectDetector.kt # Engine TFLite YOLOv8
│   │   │   │
│   │   │   ├── res/                          # Layouts, Colors, Drawables
│   │   │   └── AndroidManifest.xml
│   │   │
│   │   └── build.gradle.kts
│   └── google-services.json
├── build.gradle.kts
├── local.properties                          # Penyimpanan API Key Aman (Ignored by Git)
├── .gitignore
└── README.md
```

</details>

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Instalasi & Pengaturan

### Prasyarat
- **Android Studio** (Ladybug / 2024+ disarankan).
- **JDK 11** atau yang lebih baru.
- HP Android fisik (API 24+) dengan izin Kamera aktif.

### Langkah Membuka Proyek
1. Clone repositori ini:
   ```bash
   git clone https://github.com/k3vin16/StockinBoscu_PemrogramanMobile.git
   ```
2. Buka Android Studio ➔ Pilih **Open** ➔ Pilih folder `StockinBoscu`.
3. Tunggu hingga proses **Gradle Sync** selesai.
4. Hubungkan HP Android Anda via USB Debugging.
5. Klik tombol **Run (Shift + F10)**.

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Keamanan & API Key

Aplikasi StockinBoscu menerapkan standar keamanan **Enterprise Security**:

- **Kunci Rahasia API Key**: Kunci API seperti `GROK_API_KEY` disimpan di file `local.properties`:
  ```properties
  GROK_API_KEY=gsk_YOUR_GROQ_API_KEY_HERE
  ```
- **VCS Protection**: File `local.properties` terdaftar di `.gitignore`, dijamin 100% aman dan **TIDAK AKAN PERNAH TER-PUSH** ke repositori publik GitHub.
- **Injeksi `BuildConfig`**: Gradle menyuntikkan nilai dari `local.properties` ke `BuildConfig.GROK_API_KEY` secara otomatis saat kompilasi.

<img src="docs/assets/divider.svg" width="100%" alt=""/>

## Lisensi

Proyek ini dikembangkan untuk tujuan akademis, ujian akhir semester (uas), serta pengembangan solusi digitalisasi UMKM.

<img src="docs/assets/divider.svg" width="100%" alt=""/>

<p align="center">
  <b>StockinBoscu</b><br/>
  Teknologi Kamera AI Pintar untuk Kemudahan Operasional UMKM.<br/><br/>
  <img src="https://img.shields.io/badge/Dibuat_Untuk-UMKM-0A9B54?style=for-the-badge" />
  <img src="https://img.shields.io/badge/Powered_by-YOLOv8_AI-7F52FF?style=for-the-badge" />
</p>