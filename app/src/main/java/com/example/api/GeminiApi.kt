package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class InlineData(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = null,
    val responseMimeType: String? = null,
    val thinkingConfig: ThinkingConfig? = null
)

@JsonClass(generateAdapter = true)
data class ThinkingConfig(
    val thinkingLevel: String // e.g. "HIGH"
)

enum class ThinkingLevel {
    OFF, LOW, MEDIUM, HIGH
}

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.1-pro-preview:generateContent")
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
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

object GeminiApiHelper {
    suspend fun callGemini(
        prompt: String,
        systemInstruction: String = "You are an elite royal stylist and clothing designer for TIRUMALA, a ultra-luxury Indian and global fashion brand.",
        imageBase64: String? = null,
        mimeType: String = "image/jpeg",
        thinkingLevel: ThinkingLevel = ThinkingLevel.HIGH
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Fashion Assistant Offline: To experience TIRUMALA's real-time AI styling, please configure your actual GEMINI_API_KEY in the Secrets panel in AI Studio.\n\nSimulated Assistant Guide:\nTIRUMALA represents classic elegance. Based on your inputs, a Royal Gold Saree or a custom tailored Deep Maroon Bandhgala would elevate your look. Royal Gold complements warm, golden skin tones while Deep Maroon defines structural, athletic statures."
        }

        val parts = mutableListOf<Part>()
        if (imageBase64 != null) {
            val finalImageBase64 = if (imageBase64 == "MOCK_BASE_64_DRESS_PHOTO") {
                "/9j/4AAQSkZJRgABAQEASABIAAD/2wBDAP//////////////////////////////////////////////////////////////////////////////////////wgALCAABAAEBAREA/8QAFBABAAAAAAAAAAAAAAAAAAAAAP/aAAgBAQABPxA="
            } else {
                imageBase64
            }
            parts.add(Part(inlineData = InlineData(mimeType, finalImageBase64)))
        }
        parts.add(Part(text = prompt))

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = parts)),
            generationConfig = GenerationConfig(
                temperature = 0.5f,
                thinkingConfig = ThinkingConfig(thinkingLevel = thinkingLevel.name)
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Oops! TIRUMALA's stylist could not formulate a recommendation. Please refine your inputs."
        } catch (e: Exception) {
            "Authentication/Network Error: Could not connect to TIRUMALA's virtual showroom center. Check your internet connection or API key validation. Error detail: ${e.localizedMessage}"
        }
    }
}
