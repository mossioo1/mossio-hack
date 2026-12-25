package com.mossio.ai.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class ApiTurn(val role: String, val text: String)

object ApiClient {
    // Public HTTPS endpoint. Gemini credentials remain on the Cloudflare Worker.
    private const val BASE_URL = "https://mossio-ai-api.nazgolfarokhi2.workers.dev/"
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun sendMessage(message: String, history: List<ApiTurn>): String =
        withContext(Dispatchers.IO) {
            val turns = JSONArray()
            history.takeLast(20).forEach {
                turns.put(JSONObject().put("role", it.role).put("text", it.text))
            }
            val json = JSONObject().put("message", message).put("history", turns).toString()
            val body = json.toRequestBody("application/json; charset=utf-8".toMediaType())
            val request = Request.Builder().url("${BASE_URL}chat").post(body).build()
            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val detail = runCatching { JSONObject(raw).optString("detail") }.getOrNull()
                    throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "Server error: ${response.code}")
                }
                JSONObject(raw).optString("reply").takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Empty response from server")
            }
        }
}
