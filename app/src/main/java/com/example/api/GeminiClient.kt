package com.example.api

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun getMirrorAdvice(osType: String, activeMirrors: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "⚠️ کلید API هوش مصنوعی (GEMINI_API_KEY) یافت نشد یا مقداردهی نشده است. لطفا کلید را از طریق پنل Secrets در AI Studio تنظیم کنید.\n\nبدون کلید هم می‌توانید از پینگ‌های واقعی دستگاه برای پیدا کردن بهترین میرور استفاده نمایید!"
        }

        val systemInstruction = """
            You are a cyber security expert elite network defense operator. Your mission is to assist advanced Linux developers (Ubuntu, Debian, Kali Linux) in Iran to bypass heavy internet filtration, ISP throttling, and intellectual property blockades (sanctions). 
            Generate custom proxy settings, secure DNS lookups, and specialized APT configuration directives.
            Requirements:
            1. Response must be written in Persian, but all terminal commands, configs, and URLs must be perfectly formatted in English code blocks.
            2. Sound highly technical, professional, elite, and serious. No generic text, no cheesy intros. State exactly how to overwrite /etc/apt/sources.list or configure proxychains-ng, secure DNS (Shecan, 403, Electro, Cloudflare), and proxy pass settings.
            3. Provide specific tips for $osType.
            4. Keep it visually stunning and structured like a cyberpunk terminal log.
        """.trimIndent()

        val prompt = """
            کاربر می‌خواهد سریع‌ترین مخازن (Mirrors) را برای سیستم‌عامل $osType پیدا کند. 
            میرورهای فعال و ری‌پاسخ‌های پینگ که به صورت زنده تست شده‌اند به شرح زیر هستند:
            $activeMirrors

            لطفا با مشخصات بالا، به کاربر ترفندهای حرفه‌ای زیر را پیشنهاد بده:
            ۱. نحوه پیکربندی این میرور برتر در فیلترینگ شدید ایران روی سیستم‌عامل $osType
            ۲. کدهای ترمینال برای تغییر `/etc/apt/sources.list`
            ۳. نحوه دور زدن تحریم‌های ریپازیتوری لینوکس با استفاده از ابزارهای DNS معتبر ایرانی (مثل 403.online یا شکن) یا راه‌اندازی پروکسی APT با دستور `Acquire::http::Proxy`
            ۴. توصیه‌های پورت‌های موازی با APT-Fast برای دانلود پرسرعت.
        """.trimIndent()

        // Construct JSON using native JSON classes to avoid serialization bugs
        val root = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", prompt)
                        })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply {
                        put("text", systemInstruction)
                    })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.3)
            })
        }

        val requestBody = root.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val url = "$BASE_URL?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string()
                if (response.isSuccessful && bodyString != null) {
                    val jsonResponse = JSONObject(bodyString)
                    val candidates = jsonResponse.getJSONArray("candidates")
                    if (candidates.length() > 0) {
                        val text = candidates.getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text")
                        return@withContext text
                    }
                    return@withContext "❌ خطا: پاسخی از مدل دریافت نشد."
                } else {
                    Log.e(TAG, "Error Response: $bodyString")
                    val errorObj = bodyString?.let { JSONObject(it) }
                    val message = errorObj?.optJSONObject("error")?.optString("message") ?: "کد خطای سرور: ${response.code}"
                    return@withContext "❌ اتصال به هوش مصنوعی با خطا مواجه شد:\n$message"
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network exception", e)
            return@withContext "⚠️ خطای در برقراری ارتباط شبکه با سرور جمینی. لطفا اتصال اینترنت را چک کنید: ${e.localizedMessage}"
        } catch (e: Exception) {
            Log.e(TAG, "General exception", e)
            return@withContext "⚠️ خطا در پردازش پاسخ جمینی: ${e.localizedMessage}"
        }
    }
}
