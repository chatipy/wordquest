package com.siteliv.gamewordquest.data

import com.siteliv.gamewordquest.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object GeminiHintService {

    suspend fun getHint(
        letters: List<String>,
        solvedWords: List<String>,
        targetWords: List<String>
    ): String? {
        val missingWords = targetWords.filter { it !in solvedWords }
        if (missingWords.isEmpty()) return null

        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "your_api_key_here") {
            val clueWord = missingWords.first()
            return "Hint: Try a ${clueWord.length}-letter word starting with '${clueWord.first()}'!"
        }

        return withContext(Dispatchers.IO) {
            try {
                val prompt = """
                    The player is playing a word connect game.
                    Available letters: ${letters.joinToString(", ")}.
                    Target words to find: ${targetWords.joinToString(", ")}.
                    Already found: ${solvedWords.joinToString(", ")}.
                    Give a cryptic hint for one of the missing words without revealing the word itself.
                    Keep it very short (under 10 words).
                """.trimIndent()

                val endpoint = URL(
                    "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"
                )
                val connection = (endpoint.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 8000
                    readTimeout = 8000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json")
                }

                val payload = JSONObject().apply {
                    put(
                        "contents",
                        JSONArray().put(
                            JSONObject().put(
                                "parts",
                                JSONArray().put(JSONObject().put("text", prompt))
                            )
                        )
                    )
                }

                connection.outputStream.use { os ->
                    os.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                if (connection.responseCode in 200..299) {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(body)
                    val text = json.optJSONArray("candidates")
                        ?.optJSONObject(0)
                        ?.optJSONObject("content")
                        ?.optJSONArray("parts")
                        ?.optJSONObject(0)
                        ?.optString("text")
                        ?.trim()
                    if (!text.isNullOrBlank()) {
                        return@withContext text
                    }
                }
                val clueWord = missingWords.first()
                "Hint: Try a ${clueWord.length}-letter word starting with '${clueWord.first()}'!"
            } catch (_: Exception) {
                val clueWord = missingWords.first()
                "Hint: Try a ${clueWord.length}-letter word starting with '${clueWord.first()}'!"
            }
        }
    }
}
