# 🌿 StockinBoscu

\<p align="center">
&#x20; \<img src="[https://readme-typing-svg.demolab.com?font=Fira+Code&weight=600&size=24&duration=3000&pause=1000&color=0A9B54&center=true&vCenter=true&width=700&lines=Smart+POS+for+Modern+UMKM;AI-Powered+Inventory+Management;Computer+Vision+Meets+Business+Intelligence](https://readme-typing-svg.demolab.com?font=Fira+Code\&weight=600\&size=24\&duration=3000\&pause=1000\&color=0A9B54\&center=true\&vCenter=true\&width=700\&lines=Smart+POS+for+Modern+UMKM;AI-Powered+Inventory+Management;Computer+Vision+Meets+Business+Intelligence)" alt="Typing SVG" />
\</p>

\<p align="center">
&#x20; \<b>Smart Point of Sale & AI-Powered Inventory Management\</b>
&#x20; \<br>
&#x20; Digitalisasi operasional UMKM melalui integrasi Point of Sale, Computer Vision, dan Generative AI.
\</p>

\<p align="center">
&#x20; \<img src="[https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge\&logo=android\&logoColor=white)" />
&#x20; \<img src="[https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white](https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge\&logo=kotlin\&logoColor=white)" />
&#x20; \<img src="[https://img.shields.io/badge/Architecture-MVVM-0A9B54?style=for-the-badge](https://img.shields.io/badge/Architecture-MVVM-0A9B54?style=for-the-badge)" />
&#x20; \<img src="[https://img.shields.io/badge/AI-YOLOv8%20%7C%20Gemini-4285F4?style=for-the-badge](https://img.shields.io/badge/AI-YOLOv8%20%7C%20Gemini-4285F4?style=for-the-badge)" />
&#x20; \<img src="[https://img.shields.io/badge/Database-Room%20%7C%20Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black](https://img.shields.io/badge/Database-Room%20%7C%20Firebase-FFCA28?style=for-the-badge\&logo=firebase\&logoColor=black)" />
\</p>

\<p align="center">
&#x20; \<img src="[https://img.shields.io/badge/Computer%20Vision-On--Device%20AI-0A9B54?style=flat-square](https://img.shields.io/badge/Computer%20Vision-On--Device%20AI-0A9B54?style=flat-square)" />
&#x20; \<img src="[https://img.shields.io/badge/Offline--First-Enabled-0A9B54?style=flat-square](https://img.shields.io/badge/Offline--First-Enabled-0A9B54?style=flat-square)" />
&#x20; \<img src="[https://img.shields.io/badge/Business%20Intelligence-AI%20Powered-0A9B54?style=flat-square](https://img.shields.io/badge/Business%20Intelligence-AI%20Powered-0A9B54?style=flat-square)" />
\</p>

---

## 📌 Table of Contents

- [About StockinBoscu](#-about-stockinboscu)
- [Application Preview](#-application-preview)
- [Key Features](#-key-features)
- [System Architecture](#-system-architecture)
- [Technology Stack](#-technology-stack)
- [Project Structure](#-project-structure)
- [Installation Guide](#-installation-guide)
- [Security & Data Management](#-security--data-management)
- [Project Vision](#-project-vision)

---

## 📖 About StockinBoscu

**StockinBoscu** (`com.pnm.stockinboscu`) merupakan aplikasi kasir (*Point of Sale*), manajemen inventaris stok, dan asisten analisis bisnis cerdas berbasis **Android Native** yang dirancang untuk membantu mempercepat digitalisasi operasional Usaha Mikro, Kecil, dan Menengah (UMKM).

Aplikasi ini mengintegrasikan teknologi pengelolaan bisnis konvensional dengan kecerdasan buatan (*Artificial Intelligence*) untuk menciptakan pengalaman operasional toko yang lebih praktis, efisien, dan terorganisir.

Tidak hanya berfungsi sebagai aplikasi kasir, StockinBoscu juga menghadirkan teknologi pemindaian produk menggunakan kamera, pencatatan keuntungan otomatis, pemantauan stok, hingga asisten AI yang mampu memberikan rekomendasi berdasarkan data operasional toko secara langsung.

### ✨ What Makes It Smart?

| Technology               | Description                                                       |
| ------------------------ | ----------------------------------------------------------------- |
| 👁️ AI Computer Vision   | Mengenali produk berdasarkan bentuk fisiknya menggunakan YOLOv8.  |
| 📷 Barcode Scanner       | Membaca barcode produk menggunakan Google ML Kit.                 |
| 🛒 Smart POS             | Memproses transaksi dan menghitung pembayaran secara otomatis.    |
| 📊 Business Analytics    | Menampilkan grafik penjualan dan informasi keuntungan toko.       |
| 🤖 AI Business Co-Pilot  | Memberikan analisis dan rekomendasi bisnis berdasarkan data toko. |
| ☁️ Cloud Synchronization | Mendukung pencadangan dan sinkronisasi data lintas perangkat.     |

---

## 📱 Application Preview

Berikut merupakan bagian dokumentasi visual untuk memperlihatkan antarmuka dan cara kerja fitur utama StockinBoscu.

> **Catatan:** Masukkan screenshot dan GIF asli aplikasi ke direktori `docs/` sesuai nama file berikut agar seluruh preview tampil di GitHub.

### 🏠 Smart Dashboard

Pusat informasi bisnis yang menampilkan performa penjualan, grafik omzet, ringkasan keuangan, dan kondisi inventaris.

\<p align="center">
&#x20; \<img src="docs/screenshots/dashboard.png" width="280" alt="StockinBoscu Dashboard"/>
\</p>

\<p align="center">
&#x20; \<sub>Dashboard — Sales Overview & Business Analytics\</sub>
\</p>

### 📸 AI Product Scanner

Identifikasi produk secara langsung menggunakan kamera dengan teknologi YOLOv8 Computer Vision dan Google ML Kit Barcode Scanner.

\<p align="center">
&#x20; \<img src="docs/animations/ai-scanner.gif" width="280" alt="StockinBoscu AI Scanner Demo"/>
\</p>

\<p align="center">
&#x20; \<sub>AI Scanner — Real-Time Product Detection\</sub>
\</p>

### 🛒 Live Point of Sale

Pengelolaan keranjang belanja secara real-time, pengaturan kuantitas, kalkulasi total belanja, dan proses pembayaran.

\<p align="center">
&#x20; \<img src="docs/animations/pos-checkout.gif" width="280" alt="StockinBoscu POS Demo"/>
\</p>

\<p align="center">
&#x20; \<sub>Live POS — Shopping Cart & Checkout Process\</sub>
\</p>

### 🤖 AI Business Co-Pilot

Asisten bisnis cerdas yang memanfaatkan data aktual toko untuk memberikan informasi dan rekomendasi operasional.

\<p align="center">
&#x20; \<img src="docs/screenshots/ai-chat.png" width="280" alt="StockinBoscu AI Co-Pilot"/>
\</p>

\<p align="center">
&#x20; \<sub>AI Co-Pilot — Context-Aware Business Intelligence\</sub>
\</p>

### 💳 Payment Interface

Antarmuka pembayaran yang mendukung transaksi tunai dan QRIS.

\<p align="center">
&#x20; \<img src="docs/screenshots/payment.png" width="280" alt="StockinBoscu Payment Interface"/>
\</p>

\<p align="center">
&#x20; \<sub>Payment — Cash & QRIS\</sub>
\</p>

---

## 🚀 Key Features

### 01. 📸 Dual Camera Scanner — AI & Barcode

StockinBoscu menghadirkan dua metode pemindaian produk dalam satu sistem kamera untuk memberikan fleksibilitas dalam proses identifikasi barang.

**AI Object Detection (YOLOv8)**

- Menggunakan model kustom `model_produk.tflite`.
- Berjalan langsung di perangkat (*on-device inference*) menggunakan LiteRT / TensorFlow Lite.
- Menggunakan resolusi input model sebesar `320 × 320`.
- Mengenali bentuk fisik produk tanpa memerlukan barcode.
- Dilengkapi fitur **Smart 1-Tap AI Linker** untuk menghubungkan hasil deteksi dengan katalog produk.

**Barcode Scanner (Google ML Kit)**

- Membaca kode batang dengan kecepatan tinggi.
- Mendukung pemindaian secara offline.
- Menggunakan Google ML Kit Barcode Scanning versi `17.2.0`.

**Scanner Freeze**

Aliran kamera dapat dihentikan sementara ketika pengguna melakukan penyuntingan stok atau harga. Dengan demikian, proses identifikasi produk tidak mengganggu aktivitas pengelolaan barang.

### 02. 🛒 Live Point of Sale (POS)

Sistem kasir dirancang untuk mempermudah proses transaksi dengan pengelolaan keranjang belanja secara real-time.

**Shopping Cart Management**

- Menambahkan produk ke keranjang.
- Mengurangi atau menambah kuantitas barang.
- Menghapus produk dari keranjang.
- Menginput jumlah barang secara manual.
- Memperbarui total belanja secara otomatis.

**Cash Payment**

- Kalkulasi total pembayaran otomatis.
- Perhitungan uang kembalian secara langsung.
- Indikator visual untuk menunjukkan selisih nominal pembayaran.

**QRIS Payment**

- Menampilkan kode QRIS terintegrasi.
- Menyediakan indikator verifikasi status transaksi.

### 03. 🤖 StockinBoscu AI Co-Pilot

Salah satu fitur unggulan StockinBoscu adalah asisten bisnis berbasis Generative AI yang dirancang untuk membantu pemilik UMKM memahami kondisi operasional tokonya.

Berbeda dengan chatbot biasa, AI Co-Pilot memanfaatkan data aktual dari database lokal sebagai konteks percakapan.

**Context-Aware Business Intelligence**

Sistem mengambil informasi katalog produk, kondisi stok, dan omzet harian dari Room Database untuk memberikan konteks kepada model AI.

**Dual LLM Engine**

Didukung oleh dua layanan Generative AI:

| AI Engine      | Model / Layanan           |
| -------------- | ------------------------- |
| Groq Cloud API | `llama-3.3-70b-versatile` |
| Google Gemini  | Generative AI SDK `0.9.0` |

**Business-Focused AI Guardrails**

AI difokuskan pada kebutuhan operasional toko, seperti:

- Analisis kondisi stok barang.
- Rekomendasi restock produk.
- Analisis performa penjualan.
- Strategi peningkatan penjualan.
- Rekomendasi pengelolaan inventaris.

### 04. 📊 Smart Dashboard & Financial Analytics

Dashboard menjadi pusat pemantauan kondisi bisnis melalui informasi penjualan dan inventaris yang disajikan secara visual.

**Interactive Sales Chart**

Menggunakan MPAndroidChart `v3.1.0` untuk menampilkan tren penjualan dengan beberapa pilihan periode:

- Harian.
- Mingguan.
- Bulanan.
- Tahunan.

**AI Business Insight**

Menyajikan informasi yang membantu pengguna memahami performa bisnis dan mengambil keputusan operasional.

**Automatic Stock Alert**

Sistem mendeteksi produk dengan jumlah stok menipis menggunakan ketentuan:

```kotlin
stock <= 5
```

Informasi ini dapat digunakan sebagai pengingat untuk melakukan restock sebelum produk habis.

### 05. ☁️ Offline-First & Cloud Synchronization

StockinBoscu menggunakan pendekatan *offline-first* agar operasional aplikasi tetap dapat berjalan dengan mengandalkan penyimpanan lokal.

**Local Database**

- Room Database berbasis SQLite.
- Menyimpan informasi produk dan transaksi secara lokal.
- Mendukung akses data tanpa ketergantungan langsung pada koneksi internet.

**Cloud Backup & Synchronization**

- Menggunakan Firebase Cloud Firestore.
- Mendukung pencadangan dan sinkronisasi data lintas perangkat.
- Menggunakan mekanisme autentikasi lokal dan cloud.

---

## 🏗️ System Architecture

StockinBoscu menerapkan pendekatan **Layered Architecture dengan pola MVVM (Model-View-ViewModel)** untuk memisahkan tanggung jawab antarlapisan aplikasi.

Arsitektur ini dikombinasikan dengan pendekatan *offline-first* menggunakan Room Database sebagai penyimpanan utama dan Firebase Cloud Firestore sebagai layanan sinkronisasi cadangan.

### Architecture Overview

```mermaid
flowchart TB

    subgraph PRESENTATION["🎨 1. PRESENTATION LAYER"]
        direction TB
        UI1["MainActivity<br/>Dashboard & Sales Chart"]
        UI2["TransaksiActivity<br/>Live POS & Shopping Cart"]
        UI3["ProductActivity<br/>Product Catalog"]
        UI4["AiChatActivity<br/>AI Business Co-Pilot"]
        UI5["PembayaranActivity<br/>Cash & QRIS"]
        UI6["LoginActivity & RegisterActivity"]
    end

    subgraph CAMERA["📷 2. CAMERA & AI ENGINE"]
        direction TB
        HW1["CameraX<br/>Live Image Analysis"]
        HW2["Google ML Kit<br/>Barcode Scanner"]
        HW3["LiteRT / TensorFlow Lite<br/>YOLOv8 Object Detector 320x320"]
        HW4["Smart 1-Tap AI Linker<br/>AI Product Mapping"]
    end

    subgraph STORAGE["💾 3. DATA & STORAGE LAYER"]
        direction TB
        DB1[("Room Database<br/>SQLite Local")]
        DB2["SharedPreferences<br/>Session & Preferences"]
        DB3[("Firebase Cloud Firestore<br/>Multi-Device Sync")]
    end

    subgraph CLOUD["☁️ 4. EXTERNAL CLOUD AI"]
        direction TB
        AI1["Groq Cloud API<br/>Llama 3.3 70B"]
        AI2["Google Gemini AI SDK<br/>Gemini Model"]
    end

    HW1 --> HW2
    HW1 --> HW3
    HW3 --> HW4

    HW2 --> UI2
    HW2 --> UI3
    HW4 --> UI2
    HW4 --> UI3

    UI1 <--> DB1
    UI1 <--> DB2
    UI2 <--> DB1
    UI2 <--> DB2
    UI3 <--> DB1
    UI5 <--> DB1
    UI5 <--> DB2
    UI6 <--> DB2

    UI4 <--> AI1
    UI4 <--> AI2
    UI4 <--> DB1

    DB1 <--> DB3

    classDef presentation fill:#E5F5EC,stroke:#0A9B54,color:#0A2A1B,stroke-width:1.5px;
    classDef camera fill:#E5F0FF,stroke:#2878C8,color:#12375B,stroke-width:1.5px;
    classDef storage fill:#FFF4D9,stroke:#D69A22,color:#553C0C,stroke-width:1.5px;
    classDef cloud fill:#F0E8FF,stroke:#8456C7,color:#38205C,stroke-width:1.5px;

    class UI1,UI2,UI3,UI4,UI5,UI6 presentation;
    class HW1,HW2,HW3,HW4 camera;
    class DB1,DB2,DB3 storage;
    class AI1,AI2 cloud;
```

### Architecture Components

| Layer              | Components              | Responsibilities                                                           |
| ------------------ | ----------------------- | -------------------------------------------------------------------------- |
| Presentation Layer | Android Activities      | Mengelola tampilan dashboard, kasir, katalog, pembayaran, dan AI Co-Pilot. |
| Camera & AI Engine | CameraX, ML Kit, LiteRT | Menangani input kamera, pembacaan barcode, dan deteksi objek.              |
| Data & Storage     | Room, SharedPreferences | Menyimpan data lokal, sesi pengguna, dan preferensi aplikasi.              |
| Cloud Intelligence | Groq, Gemini            | Memproses permintaan AI dan menghasilkan analisis bisnis.                  |
| Cloud Backend      | Firebase Firestore      | Mendukung pencadangan dan sinkronisasi data.                               |

### Data Flow Overview

**1. Product Scanning**

CameraX menangkap gambar dari kamera, kemudian input diproses oleh ML Kit untuk pembacaan barcode atau YOLOv8 untuk mengenali bentuk fisik produk. Hasil deteksi dapat diteruskan ke Smart 1-Tap AI Linker untuk dicocokkan dengan katalog produk.

**2. Transaction Processing**

Pengguna memilih produk melalui katalog atau scanner, kemudian sistem mengelola keranjang belanja dan memproses pembayaran. Informasi transaksi disimpan melalui database lokal.

**3. AI Business Analysis**

AI Co-Pilot mengambil konteks data operasional dari Room Database, kemudian mengirimkan permintaan ke layanan Groq atau Gemini untuk menghasilkan analisis dan rekomendasi.

**4. Cloud Synchronization**

Room Database menjadi penyimpanan lokal utama, sedangkan Firebase Cloud Firestore digunakan untuk mendukung sinkronisasi dan pencadangan data.

> Diagram ini merupakan gambaran arsitektur konseptual berdasarkan komponen proyek. Implementasi autentikasi, ViewModel, Repository, dan mekanisme sinkronisasi mengikuti struktur source code aktual.

---

## 🧰 Technology Stack

Berikut teknologi dan pustaka utama yang digunakan dalam pengembangan StockinBoscu.

### Programming & Android Platform

| Technology      | Version / Description |
| --------------- | --------------------- |
| Kotlin          | `2.1.20`              |
| JVM Target      | `11`                  |
| Compile SDK     | `37`                  |
| Target SDK      | `35`                  |
| Minimum SDK     | `24`                  |
| Android Support | Android 7.0 – 15      |

### Camera & Artificial Intelligence

| Technology            | Version / Description                    |
| --------------------- | ---------------------------------------- |
| AndroidX CameraX      | `1.3.1` (Core, Camera2, Lifecycle, View) |
| Google AI Edge LiteRT | `1.0.1`                                  |
| YOLOv8                | Custom TFLite Model, Input `320x320`     |
| Google ML Kit Barcode | `17.2.0`                                 |
| Groq Cloud API        | Llama 3.3 70B                            |
| Google Gemini SDK     | `0.9.0`                                  |

### Database & Backend

| Technology               | Version / Description         |
| ------------------------ | ----------------------------- |
| AndroidX Room            | `2.8.5`                       |
| SQLite                   | Local Database                |
| KSP                      | Room Compiler                 |
| Firebase Cloud Firestore | `27.2.0`                      |
| SharedPreferences        | Session & Preferences Storage |

### Supporting Libraries & UI

| Technology     | Version / Description  |
| -------------- | ---------------------- |
| MPAndroidChart | `3.1.0`                |
| Retrofit2      | `2.9.0`                |
| Gson Converter | `2.9.0`                |
| Design System  | Modern Emerald Palette |

### 🎨 Design System

StockinBoscu menggunakan identitas visual Modern Emerald yang menggabungkan nuansa hijau alami dengan tampilan antarmuka modern.

| Color              | Hex Code  | Usage                              |
| ------------------ | --------- | ---------------------------------- |
| 🟢 Primary Emerald | `#0A9B54` | Warna utama dan elemen interaktif. |
| 🌲 Dark Green      | `#0A2A1B` | Elemen gelap dan identitas visual. |
| 🍃 Light Surface   | `#EFF5F1` | Latar belakang dan permukaan UI.   |

---

## 📁 Project Structure

Berikut gambaran struktur direktori utama StockinBoscu:

```text
StockinBoscu/
│
├── app/
│   │
│   ├── src/main/
│   │   │
│   │   ├── assets/
│   │   │   ├── model_produk.tflite
│   │   │   └── labels.txt
│   │   │
│   │   ├── java/com/pnm/stockinboscu/
│   │   │   │
│   │   │   ├── data/
│   │   │   │   └── Room Database, DAO, Entity
│   │   │   │
│   │   │   ├── network/
│   │   │   │   └── External API Services
│   │   │   │
│   │   │   ├── ui/
│   │   │   │   └── Activity, Adapter, UI Helpers
│   │   │   │
│   │   │   └── utils/
│   │   │       ├── ProductObjectDetector
│   │   │       └── Notification Scheduler
│   │   │
│   │   └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── docs/
│   ├── screenshots/
│   │   ├── dashboard.png
│   │   ├── product-catalog.png
│   │   ├── ai-chat.png
│   │   └── payment.png
│   │
│   └── animations/
│       ├── ai-scanner.gif
│       └── pos-checkout.gif
│
├── local.properties
├── build.gradle.kts
└── README.md
```

### Directory Description

| Directory / File      | Description                                                                  |
| --------------------- | ---------------------------------------------------------------------------- |
| `assets/`             | Menyimpan model YOLOv8 dan daftar label produk.                              |
| `data/`               | Berisi Room Database, DAO, dan Entity seperti Product, User, dan Notifikasi. |
| `network/`            | Mengelola komunikasi dengan layanan API eksternal.                           |
| `ui/`                 | Menyimpan Activity, Adapter, dan komponen antarmuka pengguna.                |
| `utils/`              | Berisi helper deteksi objek LiteRT dan penjadwalan notifikasi.               |
| `docs/`               | Menyimpan screenshot dan GIF dokumentasi aplikasi.                           |
| `AndroidManifest.xml` | Konfigurasi komponen aplikasi dan permission Android.                        |
| `local.properties`    | Konfigurasi SDK dan penyimpanan API Key lokal.                               |

---

## ⚙️ Installation Guide

Ikuti tahapan berikut untuk menjalankan StockinBoscu di lingkungan pengembangan lokal.

### 1. Development Requirements

Pastikan perangkat dan lingkungan pengembangan telah memenuhi kebutuhan berikut:

- **Android Studio:** Ladybug, Meerkat, atau versi lebih baru.
- **JDK:** Versi 11 atau lebih tinggi.
- **Android Device:** Minimal Android 7.0 (API 24).
- **USB Debugging:** Aktif untuk pengujian pada perangkat fisik.
- **Camera:** Diperlukan untuk pengujian pemindaian produk secara real-time.

### 2. Clone Repository

Buka terminal dan jalankan perintah berikut:

```bash
git clone https://github.com/username-anda/StockinBoscu.git

cd StockinBoscu
```

> Ganti `username-anda` dengan username GitHub pemilik repository.

### 3. Configure API Keys

Buka atau buat file `local.properties` pada direktori utama proyek.

Tambahkan konfigurasi berikut:

```properties
sdk.dir=C\:\\Users\\Username\\AppData\\Local\\Android\\Sdk

GROK_API_KEY=masukkan_api_key_groq_anda_di_sini
GEMINI_API_KEY=masukkan_api_key_gemini_anda_di_sini
```

**🔐 Security Notes**

- Jangan membagikan API Key kepada pihak lain.
- File `local.properties` harus dikecualikan melalui `.gitignore`.
- Kredensial disuntikkan ke dalam `BuildConfig` ketika proses kompilasi Gradle berlangsung.
- Pastikan nama variabel API Key sesuai dengan konfigurasi yang digunakan dalam project Gradle dan source code.

### 4. Build & Run Application

Setelah konfigurasi selesai, ikuti langkah berikut:

1. Buka proyek StockinBoscu menggunakan Android Studio.
2. Tunggu hingga proses **Gradle Sync** selesai.
3. Hubungkan perangkat Android menggunakan kabel USB.
4. Pastikan USB Debugging telah aktif.
5. Pilih perangkat pada daftar target deployment.
6. Klik tombol **Run** untuk menjalankan aplikasi.

**Build via Terminal**

Untuk membangun aplikasi dalam mode Debug, gunakan perintah:

Linux / macOS:

```bash
./gradlew assembleDebug
```

Windows:

```bash
gradlew.bat assembleDebug
```

Jika proses build berhasil, file APK Debug akan tersedia di:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🔒 Security & Data Management

StockinBoscu memperhatikan pengelolaan data dan kredensial layanan eksternal melalui beberapa pendekatan:

- API Key disimpan dalam konfigurasi lokal dan tidak dimasukkan ke repository Git.
- Room Database digunakan untuk penyimpanan data operasional secara lokal.
- Firebase Firestore digunakan untuk mendukung pencadangan dan sinkronisasi data.
- Pemisahan komponen aplikasi membantu menjaga struktur kode tetap terorganisir.

**Important Security Note**

Penyimpanan API Key di `local.properties` melindungi kredensial dari publikasi tidak sengaja ke Git, tetapi tidak otomatis mengamankan API Key apabila dimasukkan ke dalam APK yang didistribusikan.

Untuk penggunaan produksi, pertimbangkan penggunaan backend sebagai perantara permintaan layanan AI agar kredensial tidak diekspos langsung di aplikasi Android.

---

## 🌱 Project Vision

StockinBoscu dikembangkan dengan tujuan membantu UMKM beradaptasi dengan perkembangan teknologi digital melalui pengelolaan bisnis yang lebih terstruktur dan cerdas.

Dengan menggabungkan teknologi Point of Sale, Computer Vision, Machine Learning, dan Generative AI, aplikasi ini diharapkan dapat membantu pemilik usaha mengurangi pekerjaan administratif, memantau kondisi bisnis, serta mengambil keputusan berdasarkan informasi yang lebih akurat.

**From Traditional Store Management to Smart Business Intelligence.**

---

\<p align="center">   \<img src="[https://img.shields.io/badge/Powered%20By-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white](https://img.shields.io/badge/Powered%20By-Kotlin-7F52FF?style=for-the-badge\&logo=kotlin\&logoColor=white)" />   \<img src="[https://img.shields.io/badge/Driven%20By-Artificial%20Intelligence-0A9B54?style=for-the-badge](https://img.shields.io/badge/Driven%20By-Artificial%20Intelligence-0A9B54?style=for-the-badge)" /> \</p>

\<h3 align="center">🌿 StockinBoscu\</h3>

\<p align="center">   \<b>Manage Smarter. Sell Better. Grow Faster.\</b>   \<br>   \<sub>Smart Business Management for Modern UMKM\</sub> \</p>
