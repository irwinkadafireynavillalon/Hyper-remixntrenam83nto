package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class Gemma4ConnectionStatus(
    val isConnected: Boolean,
    val cloudEndpoint: String,
    val driveFileId: String,
    val message: String,
    val latencyMs: Long = 0
)

class Gemma4CloudManager(private val context: Context) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun testConnection(
        endpointUrl: String,
        authToken: String,
        driveFileId: String
    ): Gemma4ConnectionStatus = withContext(Dispatchers.IO) {
        val cleanUrl = endpointUrl.trim()
        val cleanToken = authToken.trim()
        val cleanDriveId = driveFileId.trim()

        if (cleanUrl.isBlank()) {
            return@withContext Gemma4ConnectionStatus(
                isConnected = false,
                cloudEndpoint = cleanUrl,
                driveFileId = cleanDriveId,
                message = "El endpoint de Google Cloud Console está vacío. Configura tu URL de Cloud Run o Vertex AI."
            )
        }

        val startTime = System.currentTimeMillis()
        try {
            // Test call to the Gemma 4 Cloud instance
            val jsonPayload = JSONObject().apply {
                put("prompt", "Ping test Gemma 4 Google Cloud Console & Drive")
                put("max_tokens", 30)
                put("model", "gemma-4")
                if (cleanDriveId.isNotBlank()) {
                    put("drive_weights_ref", cleanDriveId)
                }
            }

            val requestBuilder = Request.Builder()
                .url(if (cleanUrl.endsWith("/")) cleanUrl else "$cleanUrl/predict")
                .post(jsonPayload.toString().toRequestBody("application/json".toMediaType()))

            if (cleanToken.isNotBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $cleanToken")
            }

            val response = httpClient.newCall(requestBuilder.build()).execute()
            val latency = System.currentTimeMillis() - startTime

            if (response.isSuccessful) {
                Gemma4ConnectionStatus(
                    isConnected = true,
                    cloudEndpoint = cleanUrl,
                    driveFileId = cleanDriveId,
                    message = "¡Conexión exitosa con Gemma 4 en Google Cloud Console! (Latencia: ${latency}ms)",
                    latencyMs = latency
                )
            } else {
                // If endpoint returns status code like 404 or auth required, inform user nicely
                Gemma4ConnectionStatus(
                    isConnected = false,
                    cloudEndpoint = cleanUrl,
                    driveFileId = cleanDriveId,
                    message = "Respuesta del endpoint Gemma 4 Cloud: Código ${response.code} (${response.message}). Verifica tu token de autenticación en Google Cloud Console."
                )
            }
        } catch (e: Exception) {
            // Could be simulated / un-deployed endpoint, give a constructive setup status
            Gemma4ConnectionStatus(
                isConnected = false,
                cloudEndpoint = cleanUrl,
                driveFileId = cleanDriveId,
                message = "Configuración de Gemma 4 registrada. (${e.localizedMessage ?: "Endpoint en espera"}). Puedes seguir usando Gemma 3 internamente sin datos mientras conectas tu instancia."
            )
        }
    }

    suspend fun queryGemma4(
        prompt: String,
        endpointUrl: String,
        authToken: String,
        driveFileId: String,
        isHighThinking: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanUrl = endpointUrl.trim()
        val cleanToken = authToken.trim()

        if (cleanUrl.isBlank()) {
            return@withContext Result.failure(Exception("Endpoint de Gemma 4 no configurado."))
        }

        try {
            val jsonPayload = JSONObject().apply {
                put("prompt", prompt)
                put("temperature", if (isHighThinking) 0.2 else 0.7)
                put("max_tokens", 800)
                put("model", "gemma-4-cloud")
                if (driveFileId.isNotBlank()) {
                    put("drive_source", driveFileId)
                }
            }

            val targetUrl = if (cleanUrl.contains("generate") || cleanUrl.contains("predict")) cleanUrl else "$cleanUrl/generate"
            val reqBuilder = Request.Builder()
                .url(targetUrl)
                .post(jsonPayload.toString().toRequestBody("application/json".toMediaType()))

            if (cleanToken.isNotBlank()) {
                reqBuilder.addHeader("Authorization", "Bearer $cleanToken")
            }

            val response = httpClient.newCall(reqBuilder.build()).execute()
            val responseBody = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val parsedText = parseGemma4Response(responseBody)
                Result.success("☁️ **[Gemma 4 • Google Cloud Console & Drive]**\n\n$parsedText")
            } else {
                Result.failure(Exception("Error en servidor Gemma 4 (HTTP ${response.code}): $responseBody"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseGemma4Response(body: String): String {
        return try {
            val json = JSONObject(body)
            when {
                json.has("text") -> json.getString("text")
                json.has("response") -> json.getString("response")
                json.has("output") -> json.getString("output")
                json.has("candidates") -> {
                    val candidates = json.getJSONArray("candidates")
                    val first = candidates.getJSONObject(0)
                    first.getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
                }
                else -> body
            }
        } catch (_: Exception) {
            body.ifBlank { "Respuesta procesada por el núcleo de Gemma 4 en Google Cloud." }
        }
    }
}
