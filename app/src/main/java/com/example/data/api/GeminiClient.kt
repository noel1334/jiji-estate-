package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val mediaType = "application/json; charset=utf-8".toMediaType()

    // Data classes for request/response serialization
    data class ContentPart(val text: String)
    data class Content(val parts: List<ContentPart>)
    data class GenerateRequest(val contents: List<Content>)
    
    data class CandidatePart(val text: String?)
    data class CandidateContent(val parts: List<CandidatePart>?)
    data class Candidate(val content: CandidateContent?)
    data class GenerateResponse(val candidates: List<Candidate>?)

    suspend fun getPropertyRecommendations(propertiesListStr: String, userPreference: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is not set. Using fallback recommendations.")
            return@withContext getFallbackRecommendations(userPreference)
        }

        val prompt = """
            You are Jiji Estate's Smart Real Estate AI.
            Based on the following available properties, recommend the top 2 matching properties for a user with the preference: "$userPreference".
            
            Available Properties:
            $propertiesListStr
            
            Return raw output in a clear, highly conversational and friendly manner. Include the exact reason why the matching properties are suitable. Keep it to 3 concise, readable paragraphs, using bold names.
        """.trimIndent()

        try {
            val jsonAdapter = moshi.adapter(GenerateRequest::class.java)
            val requestBodyObj = GenerateRequest(
                contents = listOf(
                    Content(parts = listOf(ContentPart(text = prompt)))
                )
            )
            val jsonRequest = jsonAdapter.toJson(requestBodyObj)

            val url = "$BASE_URL/$MODEL:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(jsonRequest.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "API Call failed with status code ${response.code}")
                    return@withContext getFallbackRecommendations(userPreference)
                }

                val responseBodyStr = response.body?.string() ?: return@withContext "Could not fetch recommendations."
                val responseAdapter = moshi.adapter(GenerateResponse::class.java)
                val responseObj = responseAdapter.fromJson(responseBodyStr)
                
                val textResponse = responseObj?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!textResponse.isNullOrEmpty()) {
                    return@withContext textResponse
                } else {
                    return@withContext getFallbackRecommendations(userPreference)
                }
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network exception calling Gemini API", e)
            return@withContext getFallbackRecommendations(userPreference)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected exception calling Gemini API", e)
            return@withContext getFallbackRecommendations(userPreference)
        }
    }

    suspend fun generatePropertyDescription(title: String, type: String, bedrooms: Int, location: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "Beautiful and spacious $bedrooms bedroom $type located in the serene surroundings of $location. Crafted with premium finishes and generous ventilation, this property is perfect for comfort and luxury living."
        }

        val prompt = """
            Write a highly appealing, professional, and convincing marketing description for a real estate listing.
            Title: $title
            Property Type: $type
            Bedrooms: $bedrooms
            Location: $location
            Keep it to exactly 3 sentences, vibrant, enticing, and professional.
        """.trimIndent()

        try {
            val jsonAdapter = moshi.adapter(GenerateRequest::class.java)
            val requestBodyObj = GenerateRequest(
                contents = listOf(
                    Content(parts = listOf(ContentPart(text = prompt)))
                )
            )
            val jsonRequest = jsonAdapter.toJson(requestBodyObj)

            val url = "$BASE_URL/$MODEL:generateContent?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(jsonRequest.toRequestBody(mediaType))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext "An outstanding $bedrooms bedroom $type in $location offers wonderful visual styling, spacious layouts, and convenient proximity to transport hubs. Perfect for raising a family or as a stellar investment opportunity with high rental yield."
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseAdapter = moshi.adapter(GenerateResponse::class.java)
                val responseObj = responseAdapter.fromJson(responseBodyStr)
                
                val textResponse = responseObj?.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!textResponse.isNullOrEmpty()) {
                    return@withContext textResponse
                } else {
                    return@withContext "An outstanding $bedrooms bedroom $type in $location offers wonderful visual styling, spacious layouts, and convenient proximity to transport hubs. Perfect for family living or high-return investment."
                }
            }
        } catch (e: Exception) {
            return@withContext "An outstanding $bedrooms bedroom $type in $location offers wonderful visual styling, spacious layouts, and convenient proximity to transport hubs. Perfect for family living or high-return investment."
        }
    }

    private fun getFallbackRecommendations(userPreference: String): String {
        return """
            🏠 **Smart AI Recommendations** (Offline Mode)
            
            Based on your interest in **"$userPreference"**, here are top matches from our curated selection:
            
            1. **Oceanview Luxury Villa** in Lekki, Lagos. This property matches your search because of its high-end secure estate setting and premium quality builds. It features pristine automated security and private access.
            
            2. **Cozy Modern Duplex** in Ikeja, Lagos. Extremely accessible and ideal if you are looking for closeness to commercial centers, hospitals, and elite educational centers. Excellent high-speed fiber internet is pre-installed.
        """.trimIndent()
    }
}
