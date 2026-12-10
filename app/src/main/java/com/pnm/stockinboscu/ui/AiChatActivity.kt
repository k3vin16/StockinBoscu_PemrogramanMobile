package com.pnm.stockinboscu.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.ai.client.generativeai.GenerativeModel
import com.google.android.material.button.MaterialButton
import com.pnm.stockinboscu.R
import com.pnm.stockinboscu.data.AppDatabase
import com.pnm.stockinboscu.data.ChatMessage
import com.pnm.stockinboscu.data.ProductEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

class AiChatActivity : AppCompatActivity() {

    private lateinit var rvChatMessages: RecyclerView
    private lateinit var etChatMessage: EditText
    private lateinit var btnSendMessage: View
    private lateinit var chatAdapter: ChatAdapter

    private val messagesList = mutableListOf<ChatMessage>()
    private var currentUsername: String = ""
    private var namaToko: String = ""
    private var namaPemilik: String = ""

    private var cachedProductsList: List<ProductEntity> = emptyList()
    private var cachedTodaySales: Long = 0L
    private var cachedAllTimeSales: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_chat)
        supportActionBar?.hide()

        rvChatMessages = findViewById(R.id.rvChatMessages)
        etChatMessage = findViewById(R.id.etChatMessage)
        btnSendMessage = findViewById(R.id.btnSendMessage)

        val btnBackAiChat = findViewById<ImageView>(R.id.btnBackAiChat)
        btnBackAiChat.setOnClickListener { finish() }

        setupRecyclerView()
        setupQuickChips()

        val userPrefs = getSharedPreferences("USER_PREFS", Context.MODE_PRIVATE)
        currentUsername = userPrefs.getString("LOGGED_IN_USER", "") ?: ""

        val storePrefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)
        namaToko = storePrefs.getString("NAMA_TOKO_$currentUsername", "Toko Sumber Berkah") ?: "Toko Sumber Berkah"
        namaPemilik = storePrefs.getString("NAMA_PEMILIK_$currentUsername", "Pemilik Toko") ?: "Pemilik Toko"

        messagesList.add(
            ChatMessage(
                message = "Halo $namaPemilik! Saya StockinBoscu AI untuk $namaToko. Saya siap membantu Anda mengolah data stok, omzet toko, dan memberikan saran bisnis. Ada yang ingin Anda tanyakan seputar toko Anda?",
                isUser = false
            )
        )
        chatAdapter.notifyDataSetChanged()

        loadStoreContextData()

        btnSendMessage.setOnClickListener {
            val query = etChatMessage.text.toString().trim()
            if (query.isNotEmpty()) {
                sendMessageToAi(query)
                etChatMessage.setText("")
            }
        }
    }

    private fun setupRecyclerView() {
        chatAdapter = ChatAdapter(messagesList)
        val layoutManager = LinearLayoutManager(this)
        layoutManager.stackFromEnd = true
        rvChatMessages.layoutManager = layoutManager
        rvChatMessages.adapter = chatAdapter
    }

    private fun setupQuickChips() {
        val chipStokMenipis = findViewById<MaterialButton>(R.id.chipStokMenipis)
        val chipOmzetHariIni = findViewById<MaterialButton>(R.id.chipOmzetHariIni)
        val chipSaranBisnis = findViewById<MaterialButton>(R.id.chipSaranBisnis)
        val chipProdukTerlaris = findViewById<MaterialButton>(R.id.chipProdukTerlaris)

        chipStokMenipis.setOnClickListener {
            sendMessageToAi("Cek produk yang stoknya menipis saat ini")
        }

        chipOmzetHariIni.setOnClickListener {
            sendMessageToAi("Berapa omzet dan total penjualan toko hari ini?")
        }

        chipSaranBisnis.setOnClickListener {
            sendMessageToAi("Berikan saran bisnis dan rekomendasi promo untuk toko saya")
        }

        chipProdukTerlaris.setOnClickListener {
            sendMessageToAi("Produk apa saja yang ada di toko saya beserta status stoknya?")
        }
    }

    private fun loadStoreContextData() {
        lifecycleScope.launch(Dispatchers.IO) {
            val db = AppDatabase.getDatabase(this@AiChatActivity)
            cachedProductsList = db.productDao().getAllProductsSync(currentUsername)

            val transPrefs = getSharedPreferences("TRANSACTIONS_PREFS_$currentUsername", Context.MODE_PRIVATE)
            cachedTodaySales = transPrefs.getLong("DAY_SALES_TODAY", 0L)
            cachedAllTimeSales = transPrefs.getLong("ALL_TIME_SALES", 0L)
        }
    }

    private fun sendMessageToAi(userText: String) {
        chatAdapter.addMessage(ChatMessage(message = userText, isUser = true))
        rvChatMessages.smoothScrollToPosition(messagesList.size - 1)

        chatAdapter.addMessage(ChatMessage(message = "StockinBoscu AI sedang mengetik...", isUser = false, isLoading = true))
        rvChatMessages.smoothScrollToPosition(messagesList.size - 1)

        lifecycleScope.launch(Dispatchers.IO) {
            val replyText = generateAiResponse(userText)
            val cleanedReply = cleanResponseText(replyText)
            withContext(Dispatchers.Main) {
                chatAdapter.updateLastAiMessage(cleanedReply)
                rvChatMessages.smoothScrollToPosition(messagesList.size - 1)
            }
        }
    }

    private suspend fun generateAiResponse(prompt: String): String {
        val storePrefs = getSharedPreferences("StockinBoscuPrefs", Context.MODE_PRIVATE)
        val savedGrokKey = storePrefs.getString("GROK_API_KEY", "") ?: ""
        val grokApiKey = if (savedGrokKey.isNotEmpty()) savedGrokKey else com.pnm.stockinboscu.BuildConfig.GROK_API_KEY

        val lowStockProducts = cachedProductsList.filter { it.stok <= 5 }
        val productSummary = if (cachedProductsList.isNotEmpty()) {
            cachedProductsList.joinToString("\n") {
                "- ${it.namaProduk} (Barcode: ${it.barcode}, Stok: ${it.stok} pcs, Harga Beli: ${formatRupiah(it.hargaBeli.toLong())}, Harga Jual: ${formatRupiah(it.hargaJual.toLong())})"
            }
        } else {
            "Belum ada produk yang terdaftar di database toko."
        }

        val systemPrompt = """
            Kamu adalah StockinBoscu AI, sebuah Asisten Kasir & Toko Cerdas KHUSUS untuk aplikasi StockinBoscu.
            
            Informasi Toko Pengguna Saat Ini:
            - Nama Toko: $namaToko
            - Nama Pemilik: $namaPemilik
            - Total Jenis Produk Terdaftar: ${cachedProductsList.size} item
            - Total Omzet Hari Ini: ${formatRupiah(cachedTodaySales)}
            - Total Omzet Kumulatif: ${formatRupiah(cachedAllTimeSales)}
            
            Daftar Produk & Stok Toko Riil:
            $productSummary
            
            ATURAN BATASAN DAN FORMAT BALASAN (SANGAT PENTING):
            1. HANYA JAWAB pertanyaan yang berkaitan dengan toko, produk, stok barang, omset/omzet, laporan penjualan, harga, kasir, dan rekomendasi strategi bisnis toko.
            2. JIKA pengguna bertanya hal DI LUAR TOKO (seperti penemu listrik, sejarah, sains, artis, politik, cuaca, atau pengetahuan umum di luar toko), KAMU WAJIB MENOLAKNYA dengan sopan menggunakan kalimat:
               "Maaf, sebagai Asisten StockinBoscu AI saya hanya dapat membantu pertanyaan seputar toko, stok barang, omzet penjualan, dan strategi bisnis Anda."
            3. DILARANG MENGGUNAKAN SIMBOL BINTANG ATAU MARKDOWN (* atau **) dalam teks balasan. Gunakan teks biasa yang rapi dengan nomor atau poin strip (-).
            4. DILARANG MENGGUNAKAN EMOJI ATAU EMOTE APAPUN dalam seluruh balasan. Cukup teks bersih tanpa simbol emoji.
        """.trimIndent()

        // 1. Cek integrasi Groq / Grok API jika Key tersedia
        if (grokApiKey.isNotEmpty()) {
            val (success, cloudAiResponse) = callGroqOrGrokApi(grokApiKey, systemPrompt, prompt)
            if (success) {
                return cloudAiResponse
            } else {
                Log.e("AiChatActivity", "Groq API Error: $cloudAiResponse")
            }
        }

        // 2. Cek Google Gemini API jika Key tersedia
        val savedGeminiKey = storePrefs.getString("GEMINI_API_KEY", "") ?: ""
        val activeGeminiKey = if (savedGeminiKey.isNotEmpty()) savedGeminiKey else if (com.pnm.stockinboscu.BuildConfig.GEMINI_API_KEY.isNotEmpty()) com.pnm.stockinboscu.BuildConfig.GEMINI_API_KEY else getString(R.string.google_api_key)

        if (activeGeminiKey.isNotEmpty() && activeGeminiKey.startsWith("AIza")) {
            try {
                val generativeModel = GenerativeModel(
                    modelName = "gemini-1.5-flash",
                    apiKey = activeGeminiKey
                )
                val fullPrompt = "$systemPrompt\n\nPertanyaan Pengguna: \"$prompt\""
                val response = generativeModel.generateContent(fullPrompt)
                val responseText = response.text
                if (!responseText.isNullOrEmpty()) {
                    return responseText
                }
            } catch (e: Exception) {
                Log.e("AiChatActivity", "Gemini API Error", e)
            }
        }

        // 3. Fallback Smart Rule Engine apabila Offline / API Key belum diisi
        return generateFallbackSmartResponse(prompt, lowStockProducts)
    }

    private fun callGroqOrGrokApi(apiKey: String, systemPrompt: String, userMessage: String): Pair<Boolean, String> {
        return try {
            val isGroqKey = apiKey.startsWith("gsk_")
            val targetUrl = if (isGroqKey) {
                "https://api.groq.com/openai/v1/chat/completions"
            } else {
                "https://api.x.ai/v1/chat/completions"
            }

            val targetModel = if (isGroqKey) "llama-3.3-70b-versatile" else "grok-beta"

            val url = URL(targetUrl)
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.connectTimeout = 12000
            conn.readTimeout = 20000
            conn.doOutput = true

            val jsonBody = JSONObject().apply {
                put("model", targetModel)
                val messages = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userMessage)
                    })
                }
                put("messages", messages)
                put("temperature", 0.7)
            }

            conn.outputStream.use { os ->
                val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                os.write(input, 0, input.size)
            }

            val responseCode = conn.responseCode
            if (responseCode == 200) {
                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                val responseJson = JSONObject(responseText)
                val choices = responseJson.getJSONArray("choices")
                if (choices.length() > 0) {
                    val messageObj = choices.getJSONObject(0).getJSONObject("message")
                    Pair(true, messageObj.getString("content"))
                } else Pair(false, "Respon dari server AI kosong.")
            } else {
                val errorStreamText = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                Log.e("AiChatActivity", "API Error HTTP $responseCode: $errorStreamText")
                if (isGroqKey && (responseCode == 400 || responseCode == 404)) {
                    return callGroqFallback(apiKey, systemPrompt, userMessage)
                }
                Pair(false, "HTTP Error $responseCode: $errorStreamText")
            }
        } catch (e: Exception) {
            Log.e("AiChatActivity", "Exception calling AI API", e)
            Pair(false, "Koneksi gagal: ${e.localizedMessage}")
        }
    }

    private fun callGroqFallback(apiKey: String, systemPrompt: String, userMessage: String): Pair<Boolean, String> {
        return try {
            val url = URL("https://api.groq.com/openai/v1/chat/completions")
            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "POST"
            conn.setRequestProperty("Content-Type", "application/json")
            conn.setRequestProperty("Authorization", "Bearer $apiKey")
            conn.connectTimeout = 12000
            conn.readTimeout = 20000
            conn.doOutput = true

            val jsonBody = JSONObject().apply {
                put("model", "llama-3.1-8b-instant")
                val messages = JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "system")
                        put("content", systemPrompt)
                    })
                    put(JSONObject().apply {
                        put("role", "user")
                        put("content", userMessage)
                    })
                }
                put("messages", messages)
                put("temperature", 0.7)
            }

            conn.outputStream.use { os ->
                val input = jsonBody.toString().toByteArray(Charsets.UTF_8)
                os.write(input, 0, input.size)
            }

            if (conn.responseCode == 200) {
                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                val responseJson = JSONObject(responseText)
                val choices = responseJson.getJSONArray("choices")
                if (choices.length() > 0) {
                    val messageObj = choices.getJSONObject(0).getJSONObject("message")
                    Pair(true, messageObj.getString("content"))
                } else Pair(false, "Respon dari server AI kosong.")
            } else {
                val errorStreamText = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                Pair(false, "HTTP Error ${conn.responseCode}: $errorStreamText")
            }
        } catch (e: Exception) {
            Pair(false, "Koneksi gagal: ${e.localizedMessage}")
        }
    }

    private fun generateFallbackSmartResponse(prompt: String, lowStock: List<ProductEntity>): String {
        val lowerPrompt = prompt.lowercase(Locale.getDefault())

        return when {
            // Sapaan / Perkenalan
            lowerPrompt.contains("halo") || lowerPrompt.contains("hai") || lowerPrompt.contains("siapa kamu") || lowerPrompt.contains("apa kabar") -> {
                "Halo $namaPemilik! Saya StockinBoscu AI, asisten pintar untuk $namaToko. Saya siap membantu Anda mengecek stok barang, menganalisis omzet penjualan, dan memberikan saran bisnis. Ada yang ingin Anda tanyakan seputar toko Anda?"
            }
            // Stok / Restock
            lowerPrompt.contains("stok") || lowerPrompt.contains("menipis") || lowerPrompt.contains("habis") || lowerPrompt.contains("sisa") -> {
                if (lowStock.isNotEmpty()) {
                    val listStr = lowStock.joinToString("\n") { "- ${it.namaProduk} (Sisa ${it.stok} pcs)" }
                    "Pemberitahuan: Terdapat ${lowStock.size} produk dengan stok menipis (di bawah 5 pcs):\n\n$listStr\n\nDisarankan segera melakukan restock ke supplier agar transaksi toko tetap lancar."
                } else {
                    "Seluruh stok produk di $namaToko dalam kondisi aman. Total terdapat ${cachedProductsList.size} item terdaftar."
                }
            }
            // Omzet / Omset / Penjualan / Laporan / Barang Jual
            lowerPrompt.contains("omzet") || lowerPrompt.contains("omset") || lowerPrompt.contains("penjualan") || lowerPrompt.contains("laporan") || lowerPrompt.contains("keuntungan") || lowerPrompt.contains("profit") || lowerPrompt.contains("naikkan") || lowerPrompt.contains("jual") -> {
                "Analisis Penjualan dan Rekomendasi Produk Naikkan Omset $namaToko:\n\n" +
                "- Penjualan Hari Ini: ${formatRupiah(cachedTodaySales)}\n" +
                "- Total Omzet Kumulatif: ${formatRupiah(cachedAllTimeSales)}\n" +
                "- Total Jenis Produk: ${cachedProductsList.size} item\n\n" +
                "Rekomendasi Produk untuk Meningkatkan Omset:\n" +
                "1. Sembako dan Kebutuhan Harian: Beras, minyak goreng, gula pasir, dan mi instan (produk rotasi cepat/fast-moving).\n" +
                "2. Minuman Siap Minum dan Kopi: Air mineral kemasan, kopi saset, dan es krim di area kasir.\n" +
                "3. Promo Bundling: Kombinasikan produk terlaris dengan produk margin tinggi."
            }
            // Promo / Saran Bisnis
            lowerPrompt.contains("saran") || lowerPrompt.contains("promo") || lowerPrompt.contains("rekomendasi") || lowerPrompt.contains("strategi") -> {
                "Saran Strategi Bisnis untuk $namaToko:\n1. Buat paket bundling produk terlaris dengan produk yang kurang diminati.\n2. Pastikan produk stok menipis segera diisi ulang sebelum akhir pekan.\n3. Berikan diskon khusus untuk pembelian jumlah banyak."
            }
            // Pertanyaan di luar topik toko -> TOLAK SOPAN
            else -> {
                "Maaf, sebagai Asisten StockinBoscu AI saya hanya dapat membantu pertanyaan seputar toko, stok barang, omzet penjualan, dan strategi bisnis Anda."
            }
        }
    }

    private fun cleanResponseText(rawText: String): String {
        return rawText
            .replace("**", "")
            .replace("*", "")
            .replace("`", "")
            .replace("#", "")
            // Hapus emoji/emoticons
            .replace(Regex("[\\uD83C-\\uDBFF\\uDC00-\\uDFFF\\u2600-\\u27BF\\uFE0F\\uD83D\\uD83E]"), "")
            .replace(Regex("[\\r\\n]{3,}"), "\n\n")
            .trim()
    }

    private fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
            maximumFractionDigits = 0
        }
        return formatter.format(amount).replace("Rp", "Rp ")
    }
}