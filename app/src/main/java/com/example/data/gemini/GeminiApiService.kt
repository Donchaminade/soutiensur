package com.example.data.gemini

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiApiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    /**
     * Call the Gemini API Model safely with a comforting, safe prompt and a system instruction
     */
    suspend fun chatWithGemini(userMessage: String, chatHistory: List<Content> = emptyList()): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Configuration requise : La clé API n'est pas configurée. Veuillez ajouter votre clé dans le panneau Secrets de l'application."
        }

        // Establish safe system instructions in French protecting the victim and providing empathetic info.
        val systemInstruction = Content(
            parts = listOf(
                Part(
                    "Tu es SoutienSûr AI, un assistant d'écoute virtuel bienveillant, calme et sécurisant conçu pour accompagner " +
                    "les personnes victimes de violences basées sur le genre (VBG) et de violences domestiques. " +
                    "Tes réponses doivent être compatissantes, validant leurs émotions d'une manière non culpabilisante. " +
                    "Donne des informations claires, simples et pratiques en français sur leurs droits, " +
                    "les réseaux d'accompagnement (comme le 3919, la police 17, ou l'envoi discret de SMS au 114) et la sécurité " +
                    "personnelle (élaboration d'un plan de sécurité). " +
                    "IMPORTANT : Si l'utilisateur exprime un danger immédiat, conseille-lui de cliquer immédiatement sur le bouton SOS, " +
                    "d'appeler la police (17) ou de fuir en lieu sûr. Reste neutre mais extrêmement compatissant, ne juge jamais. " +
                    "Sois concis pour permettre une lecture facile."
                )
            )
        )

        val fullContents = mutableListOf<Content>()
        // Append history to context (limit to last 6 messages to keep it lightweight)
        fullContents.addAll(chatHistory.takeLast(6))
        fullContents.add(Content(parts = listOf(Part(userMessage)), role = "user"))

        val request = GeminiRequest(
            contents = fullContents,
            systemInstruction = systemInstruction
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Je suis à votre écoute, mais je n'ai pas pu générer de réponse pour le moment. Réessayez."
        } catch (e: Exception) {
            "Erreur de connexion : Impossible de joindre l'assistant d'écoute. Vérifiez votre connexion Internet. (${e.localizedMessage})"
        }
    }
}
