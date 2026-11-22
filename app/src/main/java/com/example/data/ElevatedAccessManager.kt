package com.example.data

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

data class DuplicateMediaItem(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val mediaType: String,
    val duplicateGroup: String
)

class ElevatedAccessManager(private val context: Context) {

    fun isRootAvailable(): Boolean {
        val paths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/su",
            "/system/bin/.ext/.su",
            "/system/usr/we-need-root/su-backup"
        )
        return paths.any { File(it).exists() }
    }

    suspend fun executeCommand(cmd: String, asRoot: Boolean = false): String = withContext(Dispatchers.IO) {
        try {
            val shell = if (asRoot && isRootAvailable()) "su" else "sh"
            val process = Runtime.getRuntime().exec(shell)
            process.outputStream.use { os ->
                os.write("$cmd\nexit\n".toByteArray())
                os.flush()
            }
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = StringBuilder()
            var line: String?
            while (reader.readLine().also { line = it } != null) {
                output.append(line).append("\n")
            }
            process.waitFor()
            output.toString().trim()
        } catch (e: Exception) {
            "Error al ejecutar: ${e.message}"
        }
    }

    suspend fun freezeApp(packageName: String): Boolean = withContext(Dispatchers.IO) {
        val res = executeCommand("pm disable-user --user 0 $packageName", asRoot = true)
        res.contains("new state") || res.contains("disabled")
    }

    suspend fun unfreezeApp(packageName: String): Boolean = withContext(Dispatchers.IO) {
        val res = executeCommand("pm enable $packageName", asRoot = true)
        res.contains("new state") || res.contains("enabled")
    }

    suspend fun scanDuplicateMedia(): List<DuplicateMediaItem> = withContext(Dispatchers.IO) {
        val list = mutableListOf<DuplicateMediaItem>()
        val sizeMap = mutableMapOf<Long, MutableList<File>>()

        val dirsToScan = listOf(
            context.cacheDir,
            context.filesDir,
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        )

        for (dir in dirsToScan) {
            if (dir != null && dir.exists()) {
                dir.walkTopDown().maxDepth(3).filter { it.isFile && it.length() > 1024 }.forEach { file ->
                    val files = sizeMap.getOrPut(file.length()) { mutableListOf() }
                    files.add(file)
                }
            }
        }

        for ((size, files) in sizeMap) {
            if (files.size > 1) {
                val groupKey = "DUP_${size}_${files.first().name.take(6)}"
                for (file in files) {
                    val type = when {
                        file.name.endsWith(".jpg", true) || file.name.endsWith(".png", true) -> "Imagen"
                        file.name.endsWith(".mp4", true) || file.name.endsWith(".mkv", true) -> "Video"
                        file.name.endsWith(".mp3", true) || file.name.endsWith(".wav", true) -> "Audio"
                        file.name.endsWith(".apk", true) -> "APK"
                        else -> "Archivo"
                    }
                    list.add(
                        DuplicateMediaItem(
                            name = file.name,
                            path = file.absolutePath,
                            sizeBytes = file.length(),
                            mediaType = type,
                            duplicateGroup = groupKey
                        )
                    )
                }
            }
        }

        list.sortedByDescending { it.sizeBytes }
    }

    fun deleteFile(path: String): Boolean {
        return try {
            val f = File(path)
            f.exists() && f.delete()
        } catch (_: Exception) {
            false
        }
    }
}
