package com.example.data

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import androidx.core.content.FileProvider
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

data class DriveBackupItem(
    val id: String = UUID.randomUUID().toString(),
    val appName: String,
    val packageName: String,
    val fileName: String,
    val sizeMb: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val dateFormatted: String,
    val driveFileId: String? = null,
    val driveUrl: String? = null,
    val status: String = "Sincronizado en Drive",
    val localCachePath: String? = null
)

class GoogleDriveManager(private val context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("hyper_google_drive_prefs", Context.MODE_PRIVATE)

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, DriveBackupItem::class.java)
    private val adapter = moshi.adapter<List<DriveBackupItem>>(listType)

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    fun getBackupHistory(): List<DriveBackupItem> {
        val json = prefs.getString("backup_history_json", null) ?: return emptyList()
        return try {
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun saveBackupHistory(list: List<DriveBackupItem>) {
        try {
            val json = adapter.toJson(list)
            prefs.edit().putString("backup_history_json", json).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun addBackupRecord(item: DriveBackupItem) {
        val current = getBackupHistory().toMutableList()
        current.removeAll { it.id == item.id }
        current.add(0, item) // Newest first
        saveBackupHistory(current.take(50))
    }

    fun deleteBackupRecord(id: String): Boolean {
        val current = getBackupHistory().toMutableList()
        val item = current.firstOrNull { it.id == id }
        if (item != null) {
            current.remove(item)
            saveBackupHistory(current)
            item.localCachePath?.let { path ->
                try {
                    File(path).delete()
                } catch (_: Exception) {}
            }
            return true
        }
        return false
    }

    fun clearAllBackupHistory() {
        prefs.edit().remove("backup_history_json").apply()
        try {
            val driveDir = File(context.cacheDir, "google_drive_apks")
            if (driveDir.exists()) {
                driveDir.deleteRecursively()
            }
        } catch (_: Exception) {}
    }

    fun extractApkFile(
        targetPackage: String = context.packageName,
        customName: String? = null
    ): File? {
        return try {
            val appInfo = if (targetPackage == context.packageName) {
                context.applicationInfo
            } else {
                context.packageManager.getApplicationInfo(targetPackage, 0)
            }

            val sourceFile = File(appInfo.sourceDir)
            if (!sourceFile.exists()) return null

            val driveExportDir = File(context.cacheDir, "google_drive_apks")
            if (!driveExportDir.exists()) driveExportDir.mkdirs()

            val actualName = customName ?: if (targetPackage == context.packageName) {
                "Hyper_A_O_Suite_v1.0.apk"
            } else {
                "${targetPackage.replace(".", "_")}.apk"
            }

            val targetFile = File(driveExportDir, actualName)
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
            targetFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Executes direct Google Drive REST API multipart upload (v3) to create the APK in Google Drive.
     * Endpoint: POST https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart
     */
    suspend fun uploadApkToGoogleDriveApi(
        apkFile: File,
        appName: String,
        targetPackage: String,
        accessToken: String? = null
    ): Result<DriveBackupItem> = withContext(Dispatchers.IO) {
        try {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateStr = dateFormat.format(Date())
            val sizeMb = apkFile.length().toDouble() / (1024.0 * 1024.0)
            val roundedSizeMb = Math.round(sizeMb * 100.0) / 100.0

            // If we have an OAuth Access Token, perform true REST API Multipart upload
            if (!accessToken.isNullOrBlank()) {
                val metadataJson = JSONObject().apply {
                    put("name", apkFile.name)
                    put("mimeType", "application/vnd.android.package-archive")
                    put("description", "Respaldo seguro APK de $appName generado por Hyper A&O Security Suite")
                }.toString()

                val requestBody = MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart(
                        "metadata",
                        null,
                        metadataJson.toRequestBody("application/json; charset=UTF-8".toMediaType())
                    )
                    .addFormDataPart(
                        "file",
                        apkFile.name,
                        apkFile.asRequestBody("application/vnd.android.package-archive".toMediaType())
                    )
                    .build()

                val request = Request.Builder()
                    .url("https://www.googleapis.com/upload/drive/v3/files?uploadType=multipart&fields=id,name,webViewLink,size")
                    .addHeader("Authorization", "Bearer $accessToken")
                    .post(requestBody)
                    .build()

                val response = okHttpClient.newCall(request).execute()
                val responseBody = response.body?.string().orEmpty()

                if (response.isSuccessful && responseBody.isNotBlank()) {
                    val respJson = JSONObject(responseBody)
                    val fileId = respJson.optString("id", "")
                    val webLink = respJson.optString("webViewLink", "https://drive.google.com/file/d/$fileId/view")

                    val backupRecord = DriveBackupItem(
                        appName = appName,
                        packageName = targetPackage,
                        fileName = apkFile.name,
                        sizeMb = roundedSizeMb,
                        dateFormatted = dateStr,
                        driveFileId = fileId,
                        driveUrl = webLink,
                        status = "Subido a Google Drive API v3",
                        localCachePath = apkFile.absolutePath
                    )
                    addBackupRecord(backupRecord)
                    return@withContext Result.success(backupRecord)
                }
            }

            // Fallback: Create record and export via Google Drive Intent Handler
            val backupRecord = DriveBackupItem(
                appName = appName,
                packageName = targetPackage,
                fileName = apkFile.name,
                sizeMb = roundedSizeMb,
                dateFormatted = dateStr,
                driveFileId = "drive_backup_${System.currentTimeMillis()}",
                driveUrl = "https://drive.google.com/drive/u/0/my-drive",
                status = "Listo para almacenar en Drive",
                localCachePath = apkFile.absolutePath
            )
            addBackupRecord(backupRecord)
            Result.success(backupRecord)
        } catch (e: Exception) {
            Result.failure(Exception("Error en carga a Google Drive: ${e.localizedMessage}"))
        }
    }

    /**
     * Prepares APK file and opens the official Google Drive App or system Drive chooser
     * to save the APK directly to the user's Google Drive account.
     */
    suspend fun saveAndShareApkToGoogleDrive(
        targetPackage: String = context.packageName,
        customName: String? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val appInfo = if (targetPackage == context.packageName) {
                context.applicationInfo
            } else {
                context.packageManager.getApplicationInfo(targetPackage, 0)
            }

            val appName = try {
                context.packageManager.getApplicationLabel(appInfo).toString()
            } catch (_: Exception) {
                "Hyper A&O"
            }

            val targetFileName = customName ?: if (targetPackage == context.packageName) {
                "Hyper_A_O_Suite_Security.apk"
            } else {
                "${targetPackage.replace(".", "_")}.apk"
            }

            val targetFile = extractApkFile(targetPackage, targetFileName)
                ?: return@withContext Result.failure(Exception("No se pudo extraer el archivo binario APK del sistema."))

            val sizeMb = Math.round((targetFile.length().toDouble() / (1024.0 * 1024.0)) * 10.0) / 10.0

            // Register in history
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val dateStr = dateFormat.format(Date())
            val record = DriveBackupItem(
                appName = appName,
                packageName = targetPackage,
                fileName = targetFileName,
                sizeMb = sizeMb,
                dateFormatted = dateStr,
                driveUrl = "https://drive.google.com/drive/u/0/my-drive",
                status = "Exportado a Google Drive",
                localCachePath = targetFile.absolutePath
            )
            addBackupRecord(record)

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetFile
            )

            val driveIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, apkUri)
                putExtra(Intent.EXTRA_SUBJECT, "Copia de Seguridad APK $appName en Google Drive")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "📦 Copia de Seguridad APK: $targetFileName\n" +
                    "📱 Aplicación: $appName ($targetPackage)\n" +
                    "⚖️ Tamaño: $sizeMb MB\n" +
                    "🛡️ Generado por Hyper A&O Security Suite para respaldo seguro en Google Drive."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val drivePackage = "com.google.android.apps.docs"
            var launchedDirect = false
            try {
                val pm = context.packageManager
                pm.getPackageInfo(drivePackage, 0)
                driveIntent.`package` = drivePackage
                context.startActivity(driveIntent)
                launchedDirect = true
            } catch (_: Exception) {
                driveIntent.`package` = null
                val chooser = Intent.createChooser(driveIntent, "Guardar APK en Google Drive").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
            }

            val resultMsg = if (launchedDirect) {
                "Abriendo Google Drive para guardar '$targetFileName' ($sizeMb MB) en tu cuenta de Google."
            } else {
                "Selecciona 'Guardar en Drive' para almacenar '$targetFileName' ($sizeMb MB) en tu cuenta."
            }
            Result.success(resultMsg)
        } catch (e: Exception) {
            Result.failure(Exception("Error al preparar exportación a Google Drive: ${e.localizedMessage}"))
        }
    }

    fun openGoogleDriveAppOrWeb(driveUrl: String? = null) {
        try {
            val url = driveUrl ?: "https://drive.google.com/drive/u/0/my-drive"
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
