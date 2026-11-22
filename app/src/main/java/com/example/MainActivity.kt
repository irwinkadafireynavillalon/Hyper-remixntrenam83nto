package com.example

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Divider
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ActionType
import com.example.data.AppAuditItem
import com.example.data.ChatHistoryRepository
import com.example.data.ChatMessage
import com.example.data.ElevatedAccessManager
import com.example.data.GeminiService
import com.example.data.GoogleDriveManager
import com.example.data.MessageSender
import com.example.data.QuickAction
import com.example.data.SecurityPreferences
import com.example.data.StudioEngineManager
import com.example.data.SystemAuditManager
import com.example.services.HyperProtectionService
import com.example.services.HyperVpnService
import com.example.ui.components.HyperLogoHeader
import com.example.ui.components.MetallicBadge
import com.example.ui.screens.ChatScreen
import com.example.ui.screens.GoogleAccountDialog
import com.example.ui.screens.HardwarePrivacyScreen
import com.example.ui.screens.HelpScreen
import com.example.ui.screens.ImageStudioDialog
import com.example.ui.screens.LiveVoiceConversationDialog
import com.example.ui.screens.LocalhostCleanerScreen
import com.example.ui.screens.LockScreen
import com.example.ui.screens.NetworkPrivacyScreen
import com.example.ui.screens.PermissionsDialog
import com.example.ui.screens.SecretMenuScreen
import com.example.ui.screens.SecurityAuditScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioEngineScreen
import com.example.ui.screens.SystemApkScreen
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.HyperAOTheme
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import kotlinx.coroutines.launch

enum class HyperScreen(val title: String) {
    CHAT("Chatbot Gemma IA (Offline & Cloud)"),
    SECURITY_AUDIT("Auditor de Seguridad"),
    NETWORK_PRIVACY("Redes y VPN AdGuard"),
    HARDWARE_PRIVACY("Hardware, Billetera y Sensores"),
    LOCALHOST_CLEANER("Localhost y Limpieza"),
    SYSTEM_APK("Gestor APK y Sistema"),
    SECRET_MENU("Menú Secreto"),
    STUDIO_ENGINE("Hyper Studio & Autocorrección"),
    HELP("Ayuda e Instrucciones"),
    SETTINGS("Ajustes")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Start continuous background protection service
        try {
            val serviceIntent = Intent(this, HyperProtectionService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } catch (_: Exception) {}

        setContent {
            val context = LocalContext.current
            val preferences = remember { SecurityPreferences(context) }
            var isDarkMode by remember { mutableStateOf(preferences.isDarkMode) }

            HyperAOTheme(darkTheme = isDarkMode) {
                HyperAppContent(
                    preferences = preferences,
                    isDarkMode = isDarkMode,
                    onToggleDarkMode = {
                        isDarkMode = it
                        preferences.isDarkMode = it
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HyperAppContent(
    preferences: SecurityPreferences,
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val auditManager = remember { SystemAuditManager(context) }
    val elevatedManager = remember { ElevatedAccessManager(context) }
    val studioManager = remember { StudioEngineManager(context) }
    val chatRepo = remember { ChatHistoryRepository(context) }
    val driveManager = remember { GoogleDriveManager(context) }
    val geminiService = remember {
        GeminiService(
            context = context,
            getApiKey = { preferences.customGeminiApiKey },
            preferences = preferences
        )
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val screenStack = remember { mutableStateListOf(HyperScreen.CHAT) }
    val currentScreen = screenStack.lastOrNull() ?: HyperScreen.CHAT

    fun navigateTo(screen: HyperScreen) {
        if (currentScreen != screen) {
            screenStack.add(screen)
        }
    }

    fun navigateBack(): Boolean {
        return if (screenStack.size > 1) {
            screenStack.removeAt(screenStack.lastIndex)
            true
        } else {
            false
        }
    }

    BackHandler(enabled = screenStack.size > 1) {
        navigateBack()
    }

    var isAppLocked by remember { mutableStateOf(preferences.isBiometricLockEnabled) }
    var isVaultUnlocked by remember { mutableStateOf(false) }
    var showPermissionsDialog by remember { mutableStateOf(!preferences.isPermissionsGrantedViewed) }
    var showGoogleAccountDialog by remember { mutableStateOf(false) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var showImageStudioDialog by remember { mutableStateOf(false) }
    var imageStudioBaseImage by remember { mutableStateOf<String?>(null) }

    var appsList by remember { mutableStateOf<List<AppAuditItem>>(emptyList()) }
    var systemStats by remember { mutableStateOf(auditManager.getSystemStats()) }
    var isScanningApps by remember { mutableStateOf(false) }
    var isVpnActive by remember { mutableStateOf(HyperVpnService.isVpnActive) }
    var isFloatingActive by remember { mutableStateOf(preferences.isFloatingButtonEnabled) }

    val overlayPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (Settings.canDrawOverlays(context)) {
                context.startService(Intent(context, com.example.services.HyperFloatingService::class.java))
                isFloatingActive = true
                preferences.isFloatingButtonEnabled = true
            } else {
                Toast.makeText(context, "Permiso de superposición denegado", Toast.LENGTH_SHORT).show()
                isFloatingActive = false
                preferences.isFloatingButtonEnabled = false
            }
        }
    }

    fun toggleFloatingService(enabled: Boolean) {
        if (enabled) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(context)) {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:${context.packageName}")
                    )
                    overlayPermissionLauncher.launch(intent)
                } else {
                    context.startService(Intent(context, com.example.services.HyperFloatingService::class.java))
                    isFloatingActive = true
                    preferences.isFloatingButtonEnabled = true
                }
            } else {
                context.startService(Intent(context, com.example.services.HyperFloatingService::class.java))
                isFloatingActive = true
                preferences.isFloatingButtonEnabled = true
            }
        } else {
            context.stopService(Intent(context, com.example.services.HyperFloatingService::class.java))
            isFloatingActive = false
            preferences.isFloatingButtonEnabled = false
        }
    }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val intent = Intent(context, HyperVpnService::class.java).apply {
                action = HyperVpnService.ACTION_START_VPN
            }
            context.startService(intent)
            isVpnActive = true
            Toast.makeText(context, "VPN AdGuard activado con éxito", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleLocalVpn() {
        if (isVpnActive) {
            val intent = Intent(context, HyperVpnService::class.java).apply {
                action = HyperVpnService.ACTION_STOP_VPN
            }
            context.startService(intent)
            isVpnActive = false
            Toast.makeText(context, "VPN AdGuard detenido", Toast.LENGTH_SHORT).show()
        } else {
            val vpnIntent = VpnService.prepare(context)
            if (vpnIntent != null) {
                vpnPermissionLauncher.launch(vpnIntent)
            } else {
                val intent = Intent(context, HyperVpnService::class.java).apply {
                    action = HyperVpnService.ACTION_START_VPN
                }
                context.startService(intent)
                isVpnActive = true
                Toast.makeText(context, "VPN AdGuard iniciado", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun refreshAppsScan() {
        scope.launch {
            isScanningApps = true
            appsList = auditManager.getInstalledApps(includeSystem = false)
            systemStats = auditManager.getSystemStats()
            isScanningApps = false
        }
    }

    LaunchedEffect(Unit) {
        refreshAppsScan()
    }

    fun dispatchAction(action: ActionType) {
        when (action) {
            ActionType.OPEN_SECURITY_AUDIT -> navigateTo(HyperScreen.SECURITY_AUDIT)
            ActionType.OPEN_ADGUARD_DNS -> navigateTo(HyperScreen.NETWORK_PRIVACY)
            ActionType.OPEN_APK_MANAGER -> navigateTo(HyperScreen.SYSTEM_APK)
            ActionType.OPEN_PRIVACY_SENSORS -> auditManager.openPrivacySensorSettings()
            ActionType.OPEN_NFC_WALLET -> auditManager.openNfcSettings()
            ActionType.OPEN_BLUETOOTH -> auditManager.openBluetoothSettings()
            ActionType.OPEN_APN_SETTINGS -> auditManager.openApnSettings()
            ActionType.OPEN_ACCOUNTS -> auditManager.openAccountSettings()
            ActionType.SCAN_LOCALHOST_PORTS -> navigateTo(HyperScreen.LOCALHOST_CLEANER)
            ActionType.SCAN_DUPLICATES -> navigateTo(HyperScreen.LOCALHOST_CLEANER)
            ActionType.OPEN_DEV_OPTIONS -> auditManager.openDeveloperOptions()
            ActionType.OPEN_SHIZUKU -> auditManager.launchShizuku()
            ActionType.OPEN_SECRET_VAULT -> navigateTo(HyperScreen.SECRET_MENU)
            ActionType.OPTIMIZE_MEMORY -> {
                val freed = auditManager.clearCacheFiles()
                systemStats = auditManager.getSystemStats()
                Toast.makeText(context, "Memoria optimizada (${freed / 1024} KB liberados)", Toast.LENGTH_SHORT).show()
            }
            ActionType.CHECK_CALL_DIVERT -> auditManager.dialCode("*#21#")
            ActionType.TOGGLE_DARK_MODE -> onToggleDarkMode(true)
            ActionType.TOGGLE_LIGHT_MODE -> onToggleDarkMode(false)
            ActionType.DEEP_FORCED_SECURITY_SCAN -> navigateTo(HyperScreen.SECURITY_AUDIT)
            ActionType.MANAGE_APP_PERMISSIONS -> auditManager.openAppDetails(context.packageName)
            ActionType.MANAGE_ALL_APPLICATIONS -> auditManager.openManageAllApplications()
            ActionType.OPEN_STUDIO_ENGINE -> navigateTo(HyperScreen.STUDIO_ENGINE)
            ActionType.RUN_AUTO_CORRECTION -> navigateTo(HyperScreen.STUDIO_ENGINE)
            ActionType.MODIFY_APP_UI -> navigateTo(HyperScreen.STUDIO_ENGINE)
            ActionType.ADD_CUSTOM_FEATURE -> navigateTo(HyperScreen.STUDIO_ENGINE)
            ActionType.SAVE_APK_GOOGLE_DRIVE -> {
                scope.launch {
                    val res = driveManager.saveAndShareApkToGoogleDrive()
                    res.fold(
                        onSuccess = { msg ->
                            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                        },
                        onFailure = { err ->
                            Toast.makeText(context, "Google Drive: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
            ActionType.OPEN_IMAGE_STUDIO -> {
                showImageStudioDialog = true
            }
            ActionType.OPEN_VOICE_CONVERSATION -> {
                showVoiceDialog = true
            }
        }
    }

    // Load persisted chat history
    val chatMessages = remember {
        val loaded = chatRepo.loadMessages()
        mutableStateListOf<ChatMessage>().apply {
            if (loaded.isNotEmpty()) {
                addAll(loaded)
            } else {
                add(
                    ChatMessage(
                        sender = MessageSender.GEMINI,
                        text = "🛡️ **Saludos, soy Gemma IA de Hyper A&O.**\n\n" +
                                "Operando con motor **Gemma 3 On-Device (500 MB)** sin consumo de datos móviles, o conectado a **Gemma 4** en Google Cloud Console y Drive:\n" +
                                "• **Motor On-Device 500 MB:** Respuestas y diagnósticos 100% offline sin gastar datos.\n" +
                                "• **Gemma 4 Cloud & Drive:** Vinculación a tu consola de Google Cloud y modelos en Drive.\n" +
                                "• **Programas de Soporte:** Autocorrección de errores, auto-actualizaciones y aprendizaje adaptativo.\n" +
                                "• **Escudo de Permisos:** Auditoría de accesos a SMS, cámara, llamadas y micrófono.\n" +
                                "• **Red y VPN:** Enrutamiento DNS cifrado AdGuard (DoT) y mitigación WebRTC.\n" +
                                "• **Hardware y Billetera:** Control de antena NFC anti-skimming y sensores.\n" +
                                "• **Localhost:** Escaneo de puertos 127.0.0.1 y purga de archivos duplicados.\n" +
                                "• **Gestor de Paquetes:** Extracción y compartición de APKs a Google Drive.\n" +
                                "• **Permisos Elevados:** Vinculación Shizuku / ADB y comandos de sistema.\n\n" +
                                "¿Qué instrucción o diagnóstico deseas ejecutar?",
                        quickActions = listOf(
                            QuickAction("Auditoría", "Escanear permisos", ActionType.OPEN_SECURITY_AUDIT),
                            QuickAction("VPN AdGuard", "Activar túnel", ActionType.OPEN_ADGUARD_DNS),
                            QuickAction("Localhost", "Escanear puertos", ActionType.SCAN_LOCALHOST_PORTS),
                            QuickAction("Billetera NFC", "Blindar NFC", ActionType.OPEN_NFC_WALLET)
                        )
                    )
                )
            }
        }
    }
    var isChatLoading by remember { mutableStateOf(false) }

    fun sendChatMessage(
        text: String,
        imageBase64: String?,
        videoUri: String?,
        model: String,
        isHighThinking: Boolean
    ) {
        val userMsg = ChatMessage(
            sender = MessageSender.USER,
            text = text,
            imageBase64 = imageBase64,
            videoUri = videoUri,
            modelUsed = model,
            isHighThinking = isHighThinking
        )
        chatMessages.add(userMsg)
        chatRepo.saveMessages(chatMessages.toList())

        scope.launch {
            isChatLoading = true
            val result = geminiService.sendMessage(
                history = chatMessages.toList(),
                userPrompt = text,
                imageBase64 = imageBase64,
                videoUri = videoUri,
                model = model,
                isHighThinking = isHighThinking
            )
            isChatLoading = false

            result.fold(
                onSuccess = { res ->
                    val geminiMsg = ChatMessage(
                        sender = MessageSender.GEMINI,
                        text = res.text,
                        imageBase64 = res.generatedImageBase64,
                        modelUsed = model,
                        isHighThinking = isHighThinking,
                        autoExecutedAction = res.autoAction
                    )
                    chatMessages.add(geminiMsg)
                    chatRepo.saveMessages(chatMessages.toList())

                    res.autoAction?.let { action ->
                        dispatchAction(action)
                    }
                },
                onFailure = { error ->
                    val errorMsg = ChatMessage(
                        sender = MessageSender.GEMINI,
                        text = "Error al conectar con Géminis IA: ${error.localizedMessage}",
                        modelUsed = model,
                        isHighThinking = isHighThinking
                    )
                    chatMessages.add(errorMsg)
                    chatRepo.saveMessages(chatMessages.toList())
                }
            )
        }
    }

    val deviceCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            isAppLocked = false
            isVaultUnlocked = true
            Toast.makeText(context, "Autenticación correcta", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestDeviceCredentialAuth() {
        val keyguardManager = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (keyguardManager?.isDeviceSecure == true) {
            val intent = keyguardManager.createConfirmDeviceCredentialIntent(
                "Hyper A&O",
                "Confirma tu identidad para acceder a la suite de seguridad"
            )
            if (intent != null) {
                deviceCredentialLauncher.launch(intent)
                return
            }
        }
        isAppLocked = false
        isVaultUnlocked = true
        Toast.makeText(context, "Acceso concedido.", Toast.LENGTH_SHORT).show()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        preferences.isPermissionsGrantedViewed = true
        showPermissionsDialog = false
        Toast.makeText(context, "Permisos configurados en Hyper A&O", Toast.LENGTH_SHORT).show()
    }

    if (isAppLocked) {
        LockScreen(
            onAuthenticateBiometrics = { requestDeviceCredentialAuth() },
            onVerifyMasterCode = { code ->
                code == preferences.masterSecretCode
            },
            onUnlocked = {
                isAppLocked = false
            }
        )
        return
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = ObsidianCard,
                drawerContentColor = SilverBright,
                modifier = Modifier.width(300.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    HyperLogoHeader(showSubtitle = true)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        MetallicBadge(
                            text = if (elevatedManager.isRootAvailable()) "ROOT DETECTADO" else "MODO SEGURO",
                            isGold = elevatedManager.isRootAvailable()
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        MetallicBadge(
                            text = if (isVpnActive) "VPN ON" else "VPN OFF",
                            isGold = isVpnActive
                        )
                    }
                }
                HorizontalDivider(color = GoldBorder.copy(alpha = 0.4f))
                Spacer(modifier = Modifier.height(8.dp))

                NavigationDrawerItem(
                    label = { Text("💬 Chatbot Géminis IA", color = GoldBright, fontWeight = FontWeight.Bold) },
                    selected = currentScreen == HyperScreen.CHAT,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.CHAT)
                    },
                    colors = NavigationDrawerItemDefaults.colors(selectedContainerColor = GoldPrimary.copy(alpha = 0.2f))
                )
                NavigationDrawerItem(
                    label = { Text("🛡️ Auditor de Seguridad", color = SilverBright) },
                    selected = currentScreen == HyperScreen.SECURITY_AUDIT,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.SECURITY_AUDIT)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("🌐 Redes y VPN AdGuard", color = SilverBright) },
                    selected = currentScreen == HyperScreen.NETWORK_PRIVACY,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.NETWORK_PRIVACY)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("💳 Hardware y Billetera", color = SilverBright) },
                    selected = currentScreen == HyperScreen.HARDWARE_PRIVACY,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.HARDWARE_PRIVACY)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("🔍 Localhost y Duplicados", color = SilverBright) },
                    selected = currentScreen == HyperScreen.LOCALHOST_CLEANER,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.LOCALHOST_CLEANER)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("📦 Gestor APK y Sistema", color = SilverBright) },
                    selected = currentScreen == HyperScreen.SYSTEM_APK,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.SYSTEM_APK)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("🎙️ Voz en Vivo (gemini-3.8-live)", color = GoldBright) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        showVoiceDialog = true
                    }
                )
                NavigationDrawerItem(
                    label = { Text("🎨 Estudio de Imágenes (gemini-3.1-flash)", color = GoldBright) },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        showImageStudioDialog = true
                    }
                )
                NavigationDrawerItem(
                    label = { Text("🗝️ Menú Secreto (*#007#*)", color = GoldBright) },
                    selected = currentScreen == HyperScreen.SECRET_MENU,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.SECRET_MENU)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("💻 Hyper Studio & Autocorrección", color = GoldBright, fontWeight = FontWeight.Bold) },
                    selected = currentScreen == HyperScreen.STUDIO_ENGINE,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.STUDIO_ENGINE)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("📖 Ayuda e Instrucciones", color = SilverBright) },
                    selected = currentScreen == HyperScreen.HELP,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.HELP)
                    }
                )
                NavigationDrawerItem(
                    label = { Text("⚙️ Ajustes", color = SilverBright) },
                    selected = currentScreen == HyperScreen.SETTINGS,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navigateTo(HyperScreen.SETTINGS)
                    }
                )
            }
        }
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        if (dragAmount > 50) {
                            navigateBack()
                        }
                    }
                },
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menú lateral",
                                tint = GoldBright
                            )
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (currentScreen != HyperScreen.CHAT) {
                                IconButton(onClick = { navigateBack() }) {
                                    Icon(
                                        imageVector = Icons.Default.ChevronLeft,
                                        contentDescription = "Regresar",
                                        tint = GoldBright
                                    )
                                }
                            }
                            HyperLogoHeader(showSubtitle = currentScreen == HyperScreen.CHAT)
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showGoogleAccountDialog = true },
                            modifier = Modifier.testTag("top_google_account_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Cuenta y Motores de IA",
                                tint = if (preferences.isGoogleAccountLinked || preferences.aiEngineMode != "CUSTOM_CONFIG_KEY") GoldBright else SilverBright
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = GoldBright
                    )
                )
            },
            contentWindowInsets = WindowInsets.statusBars,
            floatingActionButton = {
                if (currentScreen != HyperScreen.CHAT || preferences.isFloatingButtonEnabled) {
                    FloatingActionButton(
                        onClick = { navigateTo(HyperScreen.CHAT) },
                        containerColor = GoldPrimary,
                        contentColor = ObsidianDark,
                        elevation = FloatingActionButtonDefaults.elevation(3.dp),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(46.dp)
                            .border(BorderStroke(1.2.dp, GoldBright), CircleShape)
                            .testTag("floating_gemini_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = "Abrir Gemma IA",
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hyper_ao_background),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(380.dp)
                        .align(Alignment.Center)
                        .alpha(if (isDarkMode) 0.12f else 0.08f)
                )

                AnimatedContent(
                    targetState = currentScreen,
                    transitionSpec = {
                        (slideInHorizontally { width -> width } + fadeIn())
                            .togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
                    },
                    label = "ScreenTransition"
                ) { screen ->
                    when (screen) {
                        HyperScreen.CHAT -> {
                            ChatScreen(
                                messages = chatMessages,
                                isLoading = isChatLoading,
                                onSendMessage = { text, img, vid, model, thinking ->
                                    sendChatMessage(text, img, vid, model, thinking)
                                },
                                onClearChat = {
                                    chatMessages.clear()
                                    chatRepo.clearMessages()
                                    chatMessages.add(
                                        ChatMessage(
                                            sender = MessageSender.GEMINI,
                                            text = "Historial limpiado. ¿Qué consulta o acción de seguridad deseas ejecutar?"
                                        )
                                    )
                                },
                                onTriggerAction = { action ->
                                    dispatchAction(action)
                                },
                                preferences = preferences,
                                onOpenGoogleAccountDialog = {
                                    showGoogleAccountDialog = true
                                },
                                geminiService = geminiService,
                                onOpenVoiceDialog = { showVoiceDialog = true },
                                onOpenImageStudio = { baseImg ->
                                    imageStudioBaseImage = baseImg
                                    showImageStudioDialog = true
                                }
                            )
                        }

                        HyperScreen.SECURITY_AUDIT -> {
                            SecurityAuditScreen(
                                apps = appsList,
                                isScanning = isScanningApps,
                                onRefreshScan = { refreshAppsScan() },
                                onOpenAppDetails = { pkg -> auditManager.openAppDetails(pkg) },
                                onRequestUninstall = { pkg -> auditManager.requestUninstallApp(pkg) },
                                onDialMmiCheck = { auditManager.dialCode("*#21#") },
                                onConsultGemini = { prompt ->
                                    navigateTo(HyperScreen.CHAT)
                                    sendChatMessage(prompt, null, null, "gemini-3.1-pro-preview", true)
                                }
                            )
                        }

                        HyperScreen.NETWORK_PRIVACY -> {
                            NetworkPrivacyScreen(
                                stats = systemStats,
                                isLocalVpnRunning = isVpnActive,
                                onToggleLocalVpn = { toggleLocalVpn() },
                                onOpenPrivateDns = { auditManager.openPrivateDnsSettings() },
                                onOpenVpnSettings = { auditManager.openVpnSettings() }
                            )
                        }

                        HyperScreen.HARDWARE_PRIVACY -> {
                            HardwarePrivacyScreen(
                                onOpenNfcWallet = { auditManager.openNfcSettings() },
                                onOpenPrivacySensors = { auditManager.openPrivacySensorSettings() },
                                onOpenBluetooth = { auditManager.openBluetoothSettings() },
                                onOpenApnSettings = { auditManager.openApnSettings() },
                                onOpenNetworkOperator = { auditManager.openNetworkOperatorSettings() },
                                onOpenAccounts = { auditManager.openAccountSettings() },
                                onConsultGemini = { prompt ->
                                    navigateTo(HyperScreen.CHAT)
                                    sendChatMessage(prompt, null, null, "gemini-3.1-pro-preview", true)
                                }
                            )
                        }

                        HyperScreen.LOCALHOST_CLEANER -> {
                            LocalhostCleanerScreen(
                                onScanPorts = { auditManager.scanLocalhostPorts() },
                                onScanCleanableFiles = { auditManager.scanCleanableFiles() },
                                onDeleteFile = { path -> auditManager.deleteSingleFile(path) },
                                onConsultGemini = { prompt ->
                                    navigateTo(HyperScreen.CHAT)
                                    sendChatMessage(prompt, null, null, "gemini-3.1-pro-preview", true)
                                }
                            )
                        }

                        HyperScreen.SYSTEM_APK -> {
                            SystemApkScreen(
                                apps = appsList,
                                stats = systemStats,
                                isRootAvailable = elevatedManager.isRootAvailable(),
                                onShareApk = { app -> auditManager.shareAppApk(app) },
                                onFreezeApp = { pkg -> elevatedManager.freezeApp(pkg) },
                                onScanDuplicates = { elevatedManager.scanDuplicateMedia() },
                                onDeleteFile = { path -> elevatedManager.deleteFile(path) },
                                onOpenDeveloperOptions = { auditManager.openDeveloperOptions() },
                                onOpenWirelessDebugging = { auditManager.openWirelessDebugging() },
                                onLaunchShizuku = { auditManager.launchShizuku() },
                                onClearCache = {
                                    val freed = auditManager.clearCacheFiles()
                                    systemStats = auditManager.getSystemStats()
                                    Toast.makeText(context, "Caché de APKs liberada (${freed / (1024 * 1024)} MB)", Toast.LENGTH_SHORT).show()
                                },
                                preferences = preferences,
                                onOpenGoogleAccountDialog = { showGoogleAccountDialog = true }
                            )
                        }

                        HyperScreen.SECRET_MENU -> {
                            SecretMenuScreen(
                                isUnlocked = isVaultUnlocked,
                                masterCode = preferences.masterSecretCode,
                                secretCodes = auditManager.getSecretCodes(),
                                onUnlockWithCode = { code ->
                                    if (code.trim() == preferences.masterSecretCode.trim()) {
                                        isVaultUnlocked = true
                                        true
                                    } else {
                                        false
                                    }
                                },
                                onRequestBiometricUnlock = { requestDeviceCredentialAuth() },
                                onDialSecretCode = { code -> auditManager.dialCode(code) },
                                onEmergencyKillSwitch = {
                                    chatMessages.clear()
                                    chatRepo.clearMessages()
                                    auditManager.clearCacheFiles()
                                    chatMessages.add(
                                        ChatMessage(
                                            sender = MessageSender.GEMINI,
                                            text = "Purga de emergencia completada. Registros eliminados de forma segura."
                                        )
                                    )
                                    navigateTo(HyperScreen.CHAT)
                                },
                                onChangeMasterCode = { newCode ->
                                    preferences.masterSecretCode = newCode
                                }
                            )
                        }

                        HyperScreen.STUDIO_ENGINE -> {
                            StudioEngineScreen(
                                studioManager = studioManager,
                                onConsultGeminiForCustomization = { prompt ->
                                    navigateTo(HyperScreen.CHAT)
                                    sendChatMessage(prompt, null, null, "gemini-3.1-pro-preview", true)
                                }
                            )
                        }

                        HyperScreen.HELP -> {
                            HelpScreen()
                        }

                        HyperScreen.SETTINGS -> {
                            SettingsScreen(
                                isDarkMode = isDarkMode,
                                onToggleDarkMode = onToggleDarkMode,
                                isBiometricLockEnabled = preferences.isBiometricLockEnabled,
                                onToggleBiometricLock = { enabled ->
                                    preferences.isBiometricLockEnabled = enabled
                                },
                                isFloatingAiEnabled = isFloatingActive,
                                onToggleFloatingAi = { enabled ->
                                    toggleFloatingService(enabled)
                                },
                                apiKey = preferences.customGeminiApiKey,
                                onSaveApiKey = { key ->
                                    preferences.customGeminiApiKey = key
                                },
                                preferences = preferences,
                                onOpenGoogleAccountDialog = {
                                    showGoogleAccountDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showGoogleAccountDialog) {
        GoogleAccountDialog(
            preferences = preferences,
            geminiService = geminiService,
            onDismiss = { showGoogleAccountDialog = false },
            onApiKeyUpdated = { newKey ->
                preferences.customGeminiApiKey = newKey
            }
        )
    }

    if (showVoiceDialog) {
        LiveVoiceConversationDialog(
            geminiService = geminiService,
            chatHistory = chatMessages,
            onAddVoiceTurn = { userText, replyText, action ->
                val userMsg = ChatMessage(
                    sender = MessageSender.USER,
                    text = userText,
                    modelUsed = "gemini-3.8-live",
                    isVoice = true
                )
                val geminiMsg = ChatMessage(
                    sender = MessageSender.GEMINI,
                    text = replyText,
                    modelUsed = "gemini-3.8-live",
                    isVoice = true,
                    autoExecutedAction = action
                )
                chatMessages.add(userMsg)
                chatMessages.add(geminiMsg)
                chatRepo.saveMessages(chatMessages.toList())
                action?.let { dispatchAction(it) }
            },
            onDismiss = { showVoiceDialog = false }
        )
    }

    if (showImageStudioDialog) {
        ImageStudioDialog(
            geminiService = geminiService,
            initialBaseImageBase64 = imageStudioBaseImage,
            onSendImageToChat = { prompt, imgBase64 ->
                sendChatMessage(prompt, imgBase64, null, "gemini-3.1-flash-image-preview", false)
            },
            onDismiss = {
                showImageStudioDialog = false
                imageStudioBaseImage = null
            }
        )
    }

    if (showPermissionsDialog) {
        PermissionsDialog(
            onGrantPermissions = {
                val perms = mutableListOf<String>()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    perms.add(android.Manifest.permission.POST_NOTIFICATIONS)
                }
                if (perms.isNotEmpty()) {
                    permissionLauncher.launch(perms.toTypedArray())
                } else {
                    preferences.isPermissionsGrantedViewed = true
                    showPermissionsDialog = false
                }
            }
        )
    }
}
