package com.example.lelesmart.utils

import com.example.lelesmart.BuildConfig
import com.example.lelesmart.model.ChatMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Klien sederhana ke Anthropic Messages API (atau ke server proxy milikmu). */
object AiClient {
    private const val MODEL = "claude-sonnet-5-5"

    fun apiKeyBelumDiatur(): Boolean =
        BuildConfig.AI_API_KEY.isBlank() && BuildConfig.AI_BASE_URL.contains("anthropic.com")

    suspend fun kirim(system: String, riwayat: List<ChatMessage>): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val msgs = JSONArray()
                riwayat.forEach {
                    msgs.put(JSONObject()
                        .put("role", if (it.dariUser) "user" else "assistant")
                        .put("content", it.teks))
                }
                val body = JSONObject()
                    .put("model", MODEL)
                    .put("max_tokens", 1000)
                    .put("system", system)
                    .put("messages", msgs)

                val conn = (URL(BuildConfig.AI_BASE_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 60_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("anthropic-version", "2023-06-01")
                    if (BuildConfig.AI_API_KEY.isNotBlank()) setRequestProperty("x-api-key", BuildConfig.AI_API_KEY)
                }
                conn.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }

                val kode = conn.responseCode
                val stream = if (kode in 200..299) conn.inputStream else conn.errorStream
                val resp = stream.bufferedReader().use { it.readText() }
                if (kode !in 200..299) error("HTTP $kode")

                val arr = JSONObject(resp).getJSONArray("content")
                buildString {
                    for (i in 0 until arr.length()) {
                        val blok = arr.getJSONObject(i)
                        if (blok.optString("type") == "text") append(blok.getString("text"))
                    }
                }.trim()
            }
        }
}
