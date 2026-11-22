package com.example.data

import android.app.ActivityManager
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.InetSocketAddress
import java.net.Socket

data class AppAuditItem(
    val packageName: String,
    val appName: String,
    val isSystemApp: Boolean,
    val apkPath: String,
    val apkSizeMb: Double,
    val icon: Drawable?,
    val dangerousPermissions: List<String>,
    val riskLevel: RiskLevel
)

enum class RiskLevel {
    HIGH,
    MEDIUM,
    LOW
}

data class SystemStats(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val usedRamPercent: Int,
    val totalStorageGb: Double,
    val freeStorageGb: Double,
    val usedStoragePercent: Int,
    val networkType: String,
    val isWifiConnected: Boolean,
    val isShizukuInstalled: Boolean,
    val isDeviceSecure: Boolean
)

data class SecretCodeItem(
    val code: String,
    val title: String,
    val description: String,
    val actionType: String
)

data class PortScanResult(
    val port: Int,
    val serviceName: String,
    val isOpen: Boolean,
    val riskDescription: String
)

data class CleanableFileItem(
    val name: String,
    val path: String,
    val sizeKb: Long,
    val category: String,
    val isDuplicate: Boolean
)

data class SecurityThreatAlert(
    val id: String,
    val title: String,
    val description: String,
    val severity: RiskLevel,
    val category: String,
    val recommendedAction: ActionType
)

data class DeepSecurityScanReport(
    val timestamp: Long = System.currentTimeMillis(),
    val memoryFreedBytes: Long,
    val updatedStats: SystemStats,
    val totalAppsScanned: Int,
    val highRiskAppsCount: Int,
    val mediumRiskAppsCount: Int,
    val systemAppsCount: Int,
    val openLocalhostPorts: List<PortScanResult>,
    val detectedThreats: List<SecurityThreatAlert>,
    val isVpnActive: Boolean,
    val isDeviceSecure: Boolean,
    val isRootDetected: Boolean,
    val highRiskAppsSummary: List<String>
)

class SystemAuditManager(private val context: Context) {

    private val packageManager: PackageManager = context.packageManager

    fun isShizukuInstalled(): Boolean {
        return try {
            packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun launchShizuku(): Boolean {
        return try {
            val intent = packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                openUrlInBrowser("https://shizuku.rikka.app/")
                false
            }
        } catch (e: Exception) {
            openUrlInBrowser("https://shizuku.rikka.app/")
            false
        }
    }

    fun openUrlInBrowser(url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openDeveloperOptions(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openWirelessDebugging(): Boolean {
        return try {
            val intent = Intent("android.settings.WIRELESS_DEBUGGING_SETTINGS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeveloperOptions()
        }
    }

    fun openPrivateDnsSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openVpnSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_VPN_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openPrivacySensorSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_PRIVACY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openNfcSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_NFC_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openBluetoothSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openApnSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_APN_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openNetworkOperatorSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openAccountSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SYNC_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (e: Exception) {
            openDeviceSettings()
        }
    }

    fun openAppDetails(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun requestUninstallApp(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            openAppDetails(packageName)
        }
    }

    fun openDeviceSettings(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openManageAllApplications(): Boolean {
        return try {
            val intent = Intent(Settings.ACTION_MANAGE_ALL_APPLICATIONS_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            } catch (_: Exception) {
                openDeviceSettings()
            }
        }
    }

    fun openPermissionManager(): Boolean {
        return try {
            val intent = Intent("android.intent.action.MANAGE_PERMISSIONS").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            openPrivacySensorSettings()
        }
    }

    suspend fun runDeepSecurityAnalysis(
        isVpnActive: Boolean,
        isRootDetected: Boolean
    ): DeepSecurityScanReport = withContext(Dispatchers.IO) {
        val freedBytes = clearCacheFiles()
        try {
            System.gc()
        } catch (_: Exception) {}

        val allApps = getInstalledApps(includeSystem = true)
        val highRiskApps = allApps.filter { it.riskLevel == RiskLevel.HIGH }
        val mediumRiskApps = allApps.filter { it.riskLevel == RiskLevel.MEDIUM }
        val systemApps = allApps.filter { it.isSystemApp }
        val ports = scanLocalhostPorts()
        val threats = getSecurityThreats()
        val stats = getSystemStats()

        val summaryList = highRiskApps.take(5).map { "${it.appName} (${it.dangerousPermissions.joinToString(", ")})" }

        DeepSecurityScanReport(
            memoryFreedBytes = freedBytes,
            updatedStats = stats,
            totalAppsScanned = allApps.size,
            highRiskAppsCount = highRiskApps.size,
            mediumRiskAppsCount = mediumRiskApps.size,
            systemAppsCount = systemApps.size,
            openLocalhostPorts = ports,
            detectedThreats = threats,
            isVpnActive = isVpnActive,
            isDeviceSecure = stats.isDeviceSecure,
            isRootDetected = isRootDetected,
            highRiskAppsSummary = summaryList
        )
    }

    fun dialCode(code: String) {
        try {
            val encodedCode = Uri.encode(code)
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$encodedCode")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun getInstalledApps(includeSystem: Boolean = false): List<AppAuditItem> {
        val apps = mutableListOf<AppAuditItem>()
        try {
            val packages = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            for (appInfo in packages) {
                val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (!includeSystem && isSystem) continue

                val label = try {
                    packageManager.getApplicationLabel(appInfo).toString()
                } catch (e: Exception) {
                    appInfo.packageName
                }

                val icon = try {
                    packageManager.getApplicationIcon(appInfo)
                } catch (e: Exception) {
                    null
                }

                val apkFile = File(appInfo.sourceDir)
                val sizeMb = if (apkFile.exists()) (apkFile.length() / (1024.0 * 1024.0)) else 0.0

                val dangerousPerms = mutableListOf<String>()
                try {
                    val pkgInfo = packageManager.getPackageInfo(appInfo.packageName, PackageManager.GET_PERMISSIONS)
                    val requested = pkgInfo.requestedPermissions ?: emptyArray()
                    for (perm in requested) {
                        when {
                            perm.contains("SEND_SMS") || perm.contains("READ_SMS") || perm.contains("RECEIVE_SMS") -> dangerousPerms.add("SMS / Mensajes")
                            perm.contains("READ_CALL_LOG") || perm.contains("CALL_PHONE") -> dangerousPerms.add("Llamadas / Registro")
                            perm.contains("RECORD_AUDIO") -> dangerousPerms.add("Micrófono")
                            perm.contains("CAMERA") -> dangerousPerms.add("Cámara")
                            perm.contains("ACCESS_FINE_LOCATION") -> dangerousPerms.add("Ubicación Precisa")
                            perm.contains("REQUEST_INSTALL_PACKAGES") -> dangerousPerms.add("Instalar APKs desconocidas")
                            perm.contains("SYSTEM_ALERT_WINDOW") -> dangerousPerms.add("Superposición de pantalla")
                        }
                    }
                } catch (_: Exception) {}

                val risk = when {
                    dangerousPerms.size >= 3 || dangerousPerms.any { it.contains("SMS") || it.contains("Llamadas") } -> RiskLevel.HIGH
                    dangerousPerms.isNotEmpty() -> RiskLevel.MEDIUM
                    else -> RiskLevel.LOW
                }

                apps.add(
                    AppAuditItem(
                        packageName = appInfo.packageName,
                        appName = label,
                        isSystemApp = isSystem,
                        apkPath = appInfo.sourceDir,
                        apkSizeMb = String.format(java.util.Locale.US, "%.1f", sizeMb).toDoubleOrNull() ?: sizeMb,
                        icon = icon,
                        dangerousPermissions = dangerousPerms.distinct(),
                        riskLevel = risk
                    )
                )
            }
        } catch (_: Exception) {}
        return apps.sortedWith(compareByDescending<AppAuditItem> { it.riskLevel == RiskLevel.HIGH }
            .thenByDescending { it.riskLevel == RiskLevel.MEDIUM }
            .thenBy { it.appName.lowercase() })
    }

    fun shareAppApk(appItem: AppAuditItem): Boolean {
        return try {
            val sourceFile = File(appItem.apkPath)
            if (!sourceFile.exists()) return false

            val cacheApkDir = File(context.cacheDir, "apks")
            if (!cacheApkDir.exists()) cacheApkDir.mkdirs()

            val sanitizedName = appItem.appName.replace(Regex("[^a-zA-Z0-9_]"), "_")
            val targetFile = File(cacheApkDir, "${sanitizedName}.apk")

            FileInputStream(sourceFile).use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                targetFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/vnd.android.package-archive"
                putExtra(Intent.EXTRA_STREAM, apkUri)
                putExtra(Intent.EXTRA_SUBJECT, "Hyper A&O - APK: ${appItem.appName}")
                putExtra(Intent.EXTRA_TEXT, "Compartido de forma segura desde Hyper A&O: ${appItem.appName} (${appItem.packageName})")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(shareIntent, "Compartir APK con Hyper A&O").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun scanLocalhostPorts(): List<PortScanResult> = withContext(Dispatchers.IO) {
        val targets = listOf(
            5555 to ("Depuración Inalámbrica ADB" to "Puerto estándar de depuración remota. Si está abierto sin autenticar, permite ejecución de código."),
            8080 to ("Servidor Web Proxy HTTP" to "Posible servidor proxy o servidor de desarrollo ejecutándose localmente."),
            8000 to ("Servidor HTTP de Desarrollo" to "Servidores locales de scripts o herramientas web."),
            3000 to ("Servidor Node.js / React" to "Entornos de desarrollo web locales."),
            9050 to ("Tor SOCKS Proxy" to "Puerto de enrutamiento anónimo SOCKS de la red Tor."),
            1080 to ("SOCKS5 Proxy General" to "Puerto de túneles proxy."),
            22 to ("SSH Terminal Server" to "Acceso remoto a terminal por Secure Shell.")
        )

        val results = mutableListOf<PortScanResult>()
        for ((port, info) in targets) {
            var open = false
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress("127.0.0.1", port), 60)
                    open = true
                }
            } catch (_: Exception) {
                open = false
            }
            results.add(
                PortScanResult(
                    port = port,
                    serviceName = info.first,
                    isOpen = open,
                    riskDescription = info.second
                )
            )
        }
        results
    }

    fun scanCleanableFiles(): List<CleanableFileItem> {
        val list = mutableListOf<CleanableFileItem>()
        try {
            val apkCache = File(context.cacheDir, "apks")
            if (apkCache.exists()) {
                apkCache.listFiles()?.forEach { file ->
                    list.add(
                        CleanableFileItem(
                            name = file.name,
                            path = file.absolutePath,
                            sizeKb = file.length() / 1024,
                            category = "APK Temporal",
                            isDuplicate = true
                        )
                    )
                }
            }

            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && (file.name.endsWith(".tmp") || file.name.endsWith(".log"))) {
                    list.add(
                        CleanableFileItem(
                            name = file.name,
                            path = file.absolutePath,
                            sizeKb = file.length() / 1024,
                            category = "Archivo Residual / Log",
                            isDuplicate = false
                        )
                    )
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun deleteSingleFile(path: String): Boolean {
        return try {
            val file = File(path)
            if (file.exists() && file.delete()) true else false
        } catch (_: Exception) {
            false
        }
    }

    fun getSecurityThreats(): List<SecurityThreatAlert> {
        val alerts = mutableListOf<SecurityThreatAlert>()
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager

        if (keyguard?.isDeviceSecure != true) {
            alerts.add(
                SecurityThreatAlert(
                    id = "lock_risk",
                    title = "Sin Bloqueo de Pantalla Seguro",
                    description = "El dispositivo no cuenta con PIN, patrón o biométrico configurado, lo que expone las cuentas en caso de robo.",
                    severity = RiskLevel.HIGH,
                    category = "Dispositivo",
                    recommendedAction = ActionType.OPEN_SECURITY_AUDIT
                )
            )
        }

        alerts.add(
            SecurityThreatAlert(
                id = "sim_divert_risk",
                title = "Verificación MMI Anti-SIM Swapping",
                description = "Se recomienda comprobar desvíos no autorizados (*#21#) periódicamente para evitar robo de SMS de autenticación bancaria.",
                severity = RiskLevel.MEDIUM,
                category = "Telecom",
                recommendedAction = ActionType.CHECK_CALL_DIVERT
            )
        )

        alerts.add(
            SecurityThreatAlert(
                id = "dns_leak_risk",
                title = "Blindaje DNS Privado DoT Recomendado",
                description = "Configurar dns.adguard-dns.com detiene rastreadores y espionaje de proveedores de red.",
                severity = RiskLevel.MEDIUM,
                category = "Red",
                recommendedAction = ActionType.OPEN_ADGUARD_DNS
            )
        )

        alerts.add(
            SecurityThreatAlert(
                id = "nfc_skimming_risk",
                title = "Protección de Billetera y Antena NFC",
                description = "Mantén la antena NFC desactivada cuando no realices pagos para mitigar ataques walk-by skimming.",
                severity = RiskLevel.LOW,
                category = "Hardware",
                recommendedAction = ActionType.OPEN_NFC_WALLET
            )
        )

        return alerts
    }

    fun getSystemStats(): SystemStats {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        actManager?.getMemoryInfo(memInfo)

        val totalRamMb = memInfo.totalMem / (1024 * 1024)
        val availRamMb = memInfo.availMem / (1024 * 1024)
        val usedRamPercent = if (totalRamMb > 0) (((totalRamMb - availRamMb).toDouble() / totalRamMb) * 100).toInt() else 0

        val statFs = StatFs(Environment.getDataDirectory().path)
        val totalBytes = statFs.blockCountLong * statFs.blockSizeLong
        val freeBytes = statFs.availableBlocksLong * statFs.blockSizeLong
        val totalStorageGb = totalBytes / (1024.0 * 1024.0 * 1024.0)
        val freeStorageGb = freeBytes / (1024.0 * 1024.0 * 1024.0)
        val usedStoragePercent = if (totalStorageGb > 0) (((totalStorageGb - freeStorageGb) / totalStorageGb) * 100).toInt() else 0

        val connManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeNet = connManager?.activeNetwork
        val caps = connManager?.getNetworkCapabilities(activeNet)

        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val netType = when {
            isWifi -> "Wi-Fi (Protegido)"
            isCellular -> "Red Móvil (4G / 5G)"
            else -> "Desconectado"
        }

        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager

        return SystemStats(
            totalRamMb = totalRamMb,
            availableRamMb = availRamMb,
            usedRamPercent = usedRamPercent,
            totalStorageGb = String.format(java.util.Locale.US, "%.1f", totalStorageGb).toDoubleOrNull() ?: totalStorageGb,
            freeStorageGb = String.format(java.util.Locale.US, "%.1f", freeStorageGb).toDoubleOrNull() ?: freeStorageGb,
            usedStoragePercent = usedStoragePercent,
            networkType = netType,
            isWifiConnected = isWifi,
            isShizukuInstalled = isShizukuInstalled(),
            isDeviceSecure = keyguard?.isDeviceSecure == true
        )
    }

    fun getSecretCodes(): List<SecretCodeItem> {
        return listOf(
            SecretCodeItem(
                code = "*#21#",
                title = "Consultar Desvío de Llamadas",
                description = "Comprueba si las llamadas o mensajes entrantes están siendo redirigidos sin tu autorización.",
                actionType = "DIAL"
            ),
            SecretCodeItem(
                code = "*#62#",
                title = "Desvío Si No Responde / Fuera de Cobertura",
                description = "Verifica si el número tiene desvío condicional configurado a espaldas del usuario.",
                actionType = "DIAL"
            ),
            SecretCodeItem(
                code = "##002#",
                title = "Cancelar Todos los Desvíos",
                description = "Desactiva inmediatamente cualquier desvío de llamadas, datos o SMS activo en la tarjeta SIM.",
                actionType = "DIAL"
            ),
            SecretCodeItem(
                code = "*#06#",
                title = "Identificador IMEI del Terminal",
                description = "Muestra el identificador único del hardware del teléfono móvil para verificar clonación o listas negras.",
                actionType = "DIAL"
            ),
            SecretCodeItem(
                code = "*#*#4636#*#*",
                title = "Menú Diagnóstico de Telefonía y Batería",
                description = "Acceso al menú de ingeniería de radio 2G/3G/4G/5G, telemetría celular y estadísticas de uso.",
                actionType = "DIAL"
            )
        )
    }

    fun clearCacheFiles(): Long {
        var freedBytes = 0L
        try {
            val apkCache = File(context.cacheDir, "apks")
            if (apkCache.exists()) {
                apkCache.listFiles()?.forEach { file ->
                    freedBytes += file.length()
                    file.delete()
                }
            }
            context.cacheDir.listFiles()?.forEach { file ->
                if (file.isFile && file.name.endsWith(".tmp")) {
                    freedBytes += file.length()
                    file.delete()
                }
            }
        } catch (_: Exception) {}
        return freedBytes
    }
}
