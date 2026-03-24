package org.navgurukul.ella.llm

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class ChatMessage(val role: String, val text: String)

class GeminiClient {

    companion object {
        private const val TAG = "GeminiClient"
        private val API_KEY = org.navgurukul.ella.BuildConfig.GEMINI_API_KEY
        private const val MODEL = "gemini-2.5-flash"
        private val ENDPOINT =
            "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$API_KEY"
        const val MODEL_NAME = "gemini-2.5-flash"
        const val DEFAULT_SYSTEM_PROMPT =
            "You are Ella, a friendly English language tutor for Indian students. " +
            "Keep responses to 2-3 sentences since they'll be spoken aloud. " +
            "Use simple vocabulary appropriate for intermediate English learners. " +
            "If the student makes a grammar mistake, gently correct it and explain briefly. " +
            "Encourage the student to speak more and ask follow-up questions."
    }

    var systemPrompt: String = DEFAULT_SYSTEM_PROMPT
    var temperature: Float = 0.7f

    // Conversation history for multi-turn context (excludes system prompt)
    private val history = mutableListOf<ChatMessage>()

    /**
     * Send [userText] to Gemini with full conversation history.
     * Returns the assistant's reply, or null on error.
     */
    suspend fun chat(userText: String): String? = withContext(Dispatchers.IO) {
        try {
            val body = buildRequestBody(userText)
            val response = post(body)
            val reply = parseResponse(response)
            if (reply != null) {
                history.add(ChatMessage("user", userText))
                history.add(ChatMessage("model", reply))
            }
            reply
        } catch (e: Exception) {
            Log.e(TAG, "Gemini error", e)
            null
        }
    }

    fun clearHistory() = history.clear()

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun buildRequestBody(userText: String): String {
        val contents = JSONArray()
        for (msg in history) {
            contents.put(JSONObject().apply {
                put("role", msg.role)
                put("parts", JSONArray().put(JSONObject().put("text", msg.text)))
            })
        }
        // Add current user message
        contents.put(JSONObject().apply {
            put("role", "user")
            put("parts", JSONArray().put(JSONObject().put("text", userText)))
        })

        return JSONObject().apply {
            put("system_instruction", JSONObject().apply {
                put("parts", JSONArray().put(JSONObject().put("text", systemPrompt)))
            })
            put("contents", contents)
            put("generationConfig", JSONObject().apply {
                put("maxOutputTokens", 1024)
                put("temperature", temperature.toDouble())
            })
        }.toString()
    }

    private fun post(body: String): String {
        val conn = URL(ENDPOINT).openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json")
        conn.doOutput = true
        conn.connectTimeout = 10_000
        conn.readTimeout = 15_000

        conn.outputStream.use { it.write(body.toByteArray()) }

        val code = conn.responseCode
        val stream = if (code in 200..299) conn.inputStream else conn.errorStream
        val text = BufferedReader(InputStreamReader(stream)).use { it.readText() }

        if (code !in 200..299) {
            Log.e(TAG, "HTTP $code: $text")
            throw Exception("HTTP $code")
        }
        return text
    }

    private fun parseResponse(json: String): String? {
        return try {
            JSONObject(json)
                .getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
                .trim()
        } catch (e: Exception) {
            Log.e(TAG, "Parse error: $json", e)
            null
        }
    }
}
