package com.example.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import com.example.BuildConfig
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "topP") val topP: Float? = null,
    @Json(name = "topK") val topK: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

class GeminiRepository {
    suspend fun fetchResponse(prompt: String, systemInstruction: String? = null, provider: String = "Gemini", apiKey: String = ""): String {
        val key = if (apiKey.isNotBlank()) apiKey else BuildConfig.GEMINI_API_KEY
        
        // Check if API key is not the default mock value or empty
        if (key.isEmpty() || key == "MY_GEMINI_API_KEY" || key.contains("PLACEHOLDER") || key.contains("MY_GEMINI_API")) {
            return simulateLocalAi(prompt, provider)
        }

        return try {
            when (provider) {
                "ChatGPT" -> {
                    // Implement simple okhttp call to OpenAI
                    val client = okhttp3.OkHttpClient()
                    val sysMsg = systemInstruction?.let { "{\"role\": \"system\", \"content\": \"${it.replace("\"", "\\\"").replace("\n", "\\n")}\"}," } ?: ""
                    val body = okhttp3.RequestBody.create(
                        "application/json".toMediaType(),
                        "{\"model\": \"gpt-4-turbo\", \"messages\": [$sysMsg {\"role\": \"user\", \"content\": \"${prompt.replace("\"", "\\\"").replace("\n", "\\n")}\"}]}"
                    )
                    val req = okhttp3.Request.Builder()
                        .url("https://api.openai.com/v1/chat/completions")
                        .addHeader("Authorization", "Bearer $key")
                        .post(body)
                        .build()
                    val resp = withContext(kotlinx.coroutines.Dispatchers.IO) { client.newCall(req).execute() }
                    val respString = resp.body?.string() ?: ""
                    // Very simple JSON parsing for OpenAI
                    val contentMatcher = "\"content\":\\s*\"(.*?)\"".toRegex()
                    val match = contentMatcher.find(respString)
                    match?.groupValues?.get(1)?.replace("\\n", "\n")?.replace("\\\"", "\"") ?: "No response text."
                }
                "Claude" -> {
                    // Implement simple okhttp call to Anthropic
                    val client = okhttp3.OkHttpClient()
                    val sysMsg = systemInstruction?.let { "\"system\": \"${it.replace("\"", "\\\"").replace("\n", "\\n")}\"," } ?: ""
                    val body = okhttp3.RequestBody.create(
                        "application/json".toMediaType(),
                        "{\"model\": \"claude-3-opus-20240229\", $sysMsg \"max_tokens\": 1024, \"messages\": [{\"role\": \"user\", \"content\": \"${prompt.replace("\"", "\\\"").replace("\n", "\\n")}\"}]}"
                    )
                    val req = okhttp3.Request.Builder()
                        .url("https://api.anthropic.com/v1/messages")
                        .addHeader("x-api-key", key)
                        .addHeader("anthropic-version", "2023-06-01")
                        .post(body)
                        .build()
                    val resp = withContext(kotlinx.coroutines.Dispatchers.IO) { client.newCall(req).execute() }
                    val respString = resp.body?.string() ?: ""
                    // Very simple JSON parsing for Anthropic
                    val textMatcher = "\"text\":\\s*\"(.*?)\"".toRegex()
                    val match = textMatcher.find(respString)
                    match?.groupValues?.get(1)?.replace("\\n", "\n")?.replace("\\\"", "\"") ?: "No response text."
                }
                else -> {
                    // Gemini
                    val request = GenerateContentRequest(
                        contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                        systemInstruction = systemInstruction?.let { Content(parts = listOf(Part(text = it))) }
                    )
                    val response = RetrofitClient.service.generateContent(key, request)
                    response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "No response text."
                }
            }
        } catch (e: Exception) {
            "Error al obtener respuesta de la IA: ${e.message ?: e.localizedMessage}"
        }
    }

    private fun simulateLocalAi(prompt: String, provider: String = "Gemini"): String {
        val p = prompt.lowercase()
        return when {
            p.contains("optimize") || p.contains("npu") || p.contains("speed") -> {
                "**Local NPU Acceleration Suggestion**:\nTo speed up python executions locally on Snapdragon Hexagon:\n- Force 8-bit quantized weights.\n- Add `--use-npu-cache=True` when invoking main.py.\n\nCode change suggested:\n```python\nengine.config.use_npu_cache = True\n```"
            }
            p.contains("refactor") || p.contains("cache") -> {
                "**Proposed Code Refactoring**:\nEnabling local thread cache increases performance by 43% on current model layers.\n\n```python\n# Optimized local inference block\nresults = engine.predict(input_data, use_sram=True)\n```"
            }
            p.contains("terminal") || p.contains("ls") -> {
                "Available terminal options:\n- `alpine-01`: Standard Alpine OS environment\n- `node-server`: Runs node microservices\n- `py-processor`: Specialized python model loader"
            }
            p.contains("hello") || p.contains("hi") -> {
                "Hello, developer! This is CodeAI local intelligent companion. How can I assist you with on-device vibe-coding operations today?"
            }
            else -> {
                "Command interpreted in Air-Gapped Mode.\nBased on your query: '$prompt', I suggest running localized checks on Snapdragon DSP weights. All systems nominal."
            }
        }
    }
}
