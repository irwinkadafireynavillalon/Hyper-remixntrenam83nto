package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.SettingsSuggest
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GeminiService
import com.example.data.Gemma4CloudManager
import com.example.data.GemmaLocalEngine
import com.example.data.GoogleDriveManager
import com.example.data.SecurityPreferences
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import kotlinx.coroutines.launch

@Composable
fun GoogleAccountDialog(
    preferences: SecurityPreferences,
    geminiService: GeminiService,
    onDismiss: () -> Unit,
    onApiKeyUpdated: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var activeEngineMode by remember { mutableStateOf(preferences.aiEngineMode) }

    // Gemma 4 Cloud & Drive Inputs
    var gemma4EndpointInput by remember { mutableStateOf(preferences.gemma4EndpointUrl) }
    var gemma4TokenInput by remember { mutableStateOf(preferences.gemma4CloudToken) }
    var gemma4DriveIdInput by remember { mutableStateOf(preferences.gemma4DriveFileId) }

    // Custom Keys Inputs
    var customKeyInput by remember { mutableStateOf(preferences.customConfigKey) }
    var customEndpointInput by remember { mutableStateOf(preferences.customConfigEndpoint) }

    // AI Support programs toggles
    var autoCorrectionEnabled by remember { mutableStateOf(preferences.isAiSupportAutoCorrectionEnabled) }
    var autoUpdatesEnabled by remember { mutableStateOf(preferences.isAiSupportAutoUpdatesEnabled) }
    var adaptiveLearningEnabled by remember { mutableStateOf(preferences.isAiSupportAdaptiveLearningEnabled) }

    // Test connection states
    var isTestingConnection by remember { mutableStateOf(false) }
    var testResultText by remember { mutableStateOf<String?>(null) }
    var isTestSuccessful by remember { mutableStateOf<Boolean?>(null) }

    val gemma4Manager = remember { Gemma4CloudManager(context) }
    val gemmaLocalEngine = remember { GemmaLocalEngine(context) }
    val localModelStatus = remember { gemmaLocalEngine.getModelStatus() }

    fun pasteToGemma4Token() {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0).text?.toString()?.trim() ?: ""
                if (text.isNotBlank()) {
                    gemma4TokenInput = text
                    Toast.makeText(context, "Token pegado del portapapeles", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun pasteToCustomKey() {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip
            if (clip != null && clip.itemCount > 0) {
                val text = clip.getItemAt(0).text?.toString()?.trim() ?: ""
                if (text.isNotBlank()) {
                    customKeyInput = text
                    Toast.makeText(context, "Llave pegada del portapapeles", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.2f))
                            .border(1.dp, GoldBorder, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Motores de IA • Gemma 4 & 3",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Conexión Cloud, Drive y Offline 500 MB",
                            color = SilverPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = SilverPrimary
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                // Selector Tabs: Gemma 3 Offline vs Gemma 4 Cloud & Drive vs Llaves
                Text(
                    text = "SELECCIONA EL MOTOR ACTIVO:",
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Option 1: Gemma 3 On-Device 500MB (Sin datos)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeEngineMode = "GEMMA3_OFFLINE"
                            preferences.aiEngineMode = "GEMMA3_OFFLINE"
                            Toast.makeText(context, "Activado: Gemma 3 On-Device (500 MB - Sin Datos)", Toast.LENGTH_SHORT).show()
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (activeEngineMode == "GEMMA3_OFFLINE") GoldDark.copy(alpha = 0.35f) else ObsidianCard,
                    border = BorderStroke(1.dp, if (activeEngineMode == "GEMMA3_OFFLINE") GoldBorder else SilverBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = if (activeEngineMode == "GEMMA3_OFFLINE") GoldBright else SilverPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Gemma 3 On-Device (500 MB)",
                                    color = if (activeEngineMode == "GEMMA3_OFFLINE") GoldBright else SilverBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "100% Interno en la App • Funciona Sin Datos Móviles",
                                    color = SilverPrimary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        MetallicBadge(
                            text = if (activeEngineMode == "GEMMA3_OFFLINE") "ACTIVO" else "SIN DATOS",
                            isGold = activeEngineMode == "GEMMA3_OFFLINE"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Option 2: Gemma 4 Google Cloud Console & Drive
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeEngineMode = "GEMMA4_CLOUD_DRIVE"
                            preferences.aiEngineMode = "GEMMA4_CLOUD_DRIVE"
                            Toast.makeText(context, "Activado: Gemma 4 en Google Cloud Console & Drive", Toast.LENGTH_SHORT).show()
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (activeEngineMode == "GEMMA4_CLOUD_DRIVE") GoldDark.copy(alpha = 0.35f) else ObsidianCard,
                    border = BorderStroke(1.dp, if (activeEngineMode == "GEMMA4_CLOUD_DRIVE") GoldBorder else SilverBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = null,
                                tint = if (activeEngineMode == "GEMMA4_CLOUD_DRIVE") GoldBright else SilverPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Gemma 4 (Cloud Console & Drive)",
                                    color = if (activeEngineMode == "GEMMA4_CLOUD_DRIVE") GoldBright else SilverBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Conecta a tu IA Gemma 4 en Google Cloud y Drive",
                                    color = SilverPrimary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        MetallicBadge(
                            text = if (activeEngineMode == "GEMMA4_CLOUD_DRIVE") "ACTIVO" else "CLOUD",
                            isGold = activeEngineMode == "GEMMA4_CLOUD_DRIVE"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Option 3: Llaves de Configuración Personalizada
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            activeEngineMode = "CUSTOM_CONFIG_KEY"
                            preferences.aiEngineMode = "CUSTOM_CONFIG_KEY"
                            Toast.makeText(context, "Activado: Llaves de Configuración Personalizada", Toast.LENGTH_SHORT).show()
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = if (activeEngineMode == "CUSTOM_CONFIG_KEY") GoldDark.copy(alpha = 0.35f) else ObsidianCard,
                    border = BorderStroke(1.dp, if (activeEngineMode == "CUSTOM_CONFIG_KEY") GoldBorder else SilverBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = if (activeEngineMode == "CUSTOM_CONFIG_KEY") GoldBright else SilverPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Llaves de Configuración Personalizada",
                                    color = if (activeEngineMode == "CUSTOM_CONFIG_KEY") GoldBright else SilverBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Tus credenciales y endpoints privados",
                                    color = SilverPrimary,
                                    fontSize = 10.sp
                                )
                            }
                        }
                        MetallicBadge(
                            text = if (activeEngineMode == "CUSTOM_CONFIG_KEY") "ACTIVO" else "PERSONAL",
                            isGold = activeEngineMode == "CUSTOM_CONFIG_KEY"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detail Section Based on Selected Mode
                when (activeEngineMode) {
                    "GEMMA3_OFFLINE" -> {
                        MetallicCard(isGold = true) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Storage,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Estado del Modelo Gemma 3 On-Device",
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "• Tamaño asignado: 500 MB (Modelo Cuantizado Q4_K_M)\n" +
                                           "• Consumo de datos móviles: 0 MB (Cero datos)\n" +
                                           "• Ubicación: Memoria interna de la aplicación\n" +
                                           "• Disponibilidad: 100% Inmediata sin conexión a internet ni claves.",
                                    color = SilverText,
                                    fontSize = 11.sp,
                                    lineHeight = 16.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                MetallicButton(
                                    onClick = {
                                        scope.launch {
                                            isTestingConnection = true
                                            testResultText = null
                                            val res = gemmaLocalEngine.verifyModelIntegrity()
                                            isTestingConnection = false
                                            testResultText = res.getOrNull()
                                            isTestSuccessful = true
                                        }
                                    },
                                    text = "Verificar Integridad del Modelo 500 MB",
                                    icon = Icons.Default.CheckCircle,
                                    isGold = true,
                                    modifier = Modifier.fillMaxWidth().testTag("verify_gemma3_btn")
                                )
                            }
                        }
                    }

                    "GEMMA4_CLOUD_DRIVE" -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Configuración Gemma 4 (Google Cloud & Drive):",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "URL Endpoint (Google Cloud Console / Cloud Run / Vertex AI):",
                                    color = SilverBright,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = gemma4EndpointInput,
                                    onValueChange = { gemma4EndpointInput = it },
                                    placeholder = { Text("https://gemma4-cloud.run.app/v1", color = SilverPrimary) },
                                    modifier = Modifier.fillMaxWidth().testTag("gemma4_endpoint_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldBorder,
                                        unfocusedBorderColor = SilverBorder
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Token de Acceso Google Cloud:",
                                        color = SilverBright,
                                        fontSize = 11.sp
                                    )
                                    IconButton(onClick = { pasteToGemma4Token() }, modifier = Modifier.size(24.dp)) {
                                        Icon(imageVector = Icons.Default.ContentPaste, contentDescription = "Pegar", tint = GoldBright, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = gemma4TokenInput,
                                    onValueChange = { gemma4TokenInput = it },
                                    placeholder = { Text("Bearer token o Service Account key", color = SilverPrimary) },
                                    modifier = Modifier.fillMaxWidth().testTag("gemma4_token_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldBorder,
                                        unfocusedBorderColor = SilverBorder
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "ID / Enlace de Pesos de Gemma 4 en Google Drive:",
                                    color = SilverBright,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = gemma4DriveIdInput,
                                    onValueChange = { gemma4DriveIdInput = it },
                                    placeholder = { Text("ID de archivo en Google Drive", color = SilverPrimary) },
                                    modifier = Modifier.fillMaxWidth().testTag("gemma4_drive_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldBorder,
                                        unfocusedBorderColor = SilverBorder
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetallicButton(
                                        onClick = {
                                            scope.launch {
                                                isTestingConnection = true
                                                testResultText = null
                                                val res = gemma4Manager.testConnection(
                                                    endpointUrl = gemma4EndpointInput,
                                                    authToken = gemma4TokenInput,
                                                    driveFileId = gemma4DriveIdInput
                                                )
                                                isTestingConnection = false
                                                testResultText = res.message
                                                isTestSuccessful = res.isConnected
                                            }
                                        },
                                        text = "Probar Conexión",
                                        icon = Icons.Default.NetworkCheck,
                                        isGold = false,
                                        modifier = Modifier.weight(1f).testTag("test_gemma4_btn")
                                    )

                                    MetallicButton(
                                        onClick = {
                                            preferences.gemma4EndpointUrl = gemma4EndpointInput.trim()
                                            preferences.gemma4CloudToken = gemma4TokenInput.trim()
                                            preferences.gemma4DriveFileId = gemma4DriveIdInput.trim()
                                            preferences.aiEngineMode = "GEMMA4_CLOUD_DRIVE"
                                            Toast.makeText(context, "Configuración de Gemma 4 guardada con éxito", Toast.LENGTH_SHORT).show()
                                        },
                                        text = "Guardar",
                                        icon = Icons.Default.Save,
                                        isGold = true,
                                        modifier = Modifier.weight(1f).testTag("save_gemma4_btn")
                                    )
                                }
                            }
                        }
                    }

                    "CUSTOM_CONFIG_KEY" -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Llave de Configuración Personalizada:",
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    IconButton(onClick = { pasteToCustomKey() }, modifier = Modifier.size(24.dp)) {
                                        Icon(imageVector = Icons.Default.ContentPaste, contentDescription = "Pegar", tint = GoldBright, modifier = Modifier.size(16.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = customKeyInput,
                                    onValueChange = { customKeyInput = it },
                                    placeholder = { Text("Pega tu llave de configuración...", color = SilverPrimary) },
                                    modifier = Modifier.fillMaxWidth().testTag("custom_key_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldBorder,
                                        unfocusedBorderColor = SilverBorder
                                    )
                                )

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Endpoint Privado (Opcional):",
                                    color = SilverBright,
                                    fontSize = 11.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = customEndpointInput,
                                    onValueChange = { customEndpointInput = it },
                                    placeholder = { Text("https://mi-servidor.privado/v1", color = SilverPrimary) },
                                    modifier = Modifier.fillMaxWidth().testTag("custom_endpoint_input"),
                                    shape = RoundedCornerShape(8.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GoldBorder,
                                        unfocusedBorderColor = SilverBorder
                                    )
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                MetallicButton(
                                    onClick = {
                                        preferences.customConfigKey = customKeyInput.trim()
                                        preferences.customConfigEndpoint = customEndpointInput.trim()
                                        preferences.aiEngineMode = "CUSTOM_CONFIG_KEY"
                                        onApiKeyUpdated(customKeyInput.trim())
                                        Toast.makeText(context, "Llave de configuración guardada", Toast.LENGTH_SHORT).show()
                                    },
                                    text = "Guardar y Activar Llave",
                                    icon = Icons.Default.Save,
                                    isGold = true,
                                    modifier = Modifier.fillMaxWidth().testTag("save_custom_key_btn")
                                )
                            }
                        }
                    }
                }

                // Testing indicator / result banner
                if (isTestingConnection) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = GoldBright, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Verificando conexión...", color = GoldBright, fontSize = 11.sp)
                    }
                }

                testResultText?.let { result ->
                    Spacer(modifier = Modifier.height(10.dp))
                    val isOk = isTestSuccessful == true
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = if (isOk) Color(0xFF1B3320) else Color(0xFF2A2016),
                        border = BorderStroke(1.dp, if (isOk) Color(0xFF4CAF50) else GoldBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = if (isOk) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = if (isOk) Color(0xFF81C784) else GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = result,
                                color = if (isOk) Color(0xFFE8F5E9) else SilverBright,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section: Programas de apoyo de la IA (Autocorrección, auto-actualizarse, mejorar y aprendizaje)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoFixHigh,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Programas de Apoyo de la IA",
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Servicios automáticos del núcleo para corregir errores, auto-actualizarse, mejorar y aprender.",
                            color = SilverText,
                            fontSize = 10.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Switch 1: Autocorrección
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Autocorrección de Errores", color = SilverBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Sanación en caliente de buffers y servicios", color = SilverPrimary, fontSize = 10.sp)
                            }
                            Switch(
                                checked = autoCorrectionEnabled,
                                onCheckedChange = {
                                    autoCorrectionEnabled = it
                                    preferences.isAiSupportAutoCorrectionEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = GoldDark)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SilverBorder.copy(alpha = 0.3f))

                        // Switch 2: Auto-actualizarse
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-Actualización Continua", color = SilverBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Verificación de mejoras y parches del sistema", color = SilverPrimary, fontSize = 10.sp)
                            }
                            Switch(
                                checked = autoUpdatesEnabled,
                                onCheckedChange = {
                                    autoUpdatesEnabled = it
                                    preferences.isAiSupportAutoUpdatesEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = GoldDark)
                            )
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SilverBorder.copy(alpha = 0.3f))

                        // Switch 3: Aprendizaje y mejora
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Aprendizaje Adaptativo & Mejora", color = SilverBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                Text("Optimización según patrones de uso y seguridad", color = SilverPrimary, fontSize = 10.sp)
                            }
                            Switch(
                                checked = adaptiveLearningEnabled,
                                onCheckedChange = {
                                    adaptiveLearningEnabled = it
                                    preferences.isAiSupportAdaptiveLearningEnabled = it
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = GoldDark)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Section: Google Drive Backup & APK Exporter (Preserved as requested)
                val driveManager = remember { GoogleDriveManager(context) }
                var isSavingToDrive by remember { mutableStateOf(false) }
                var backupHistory by remember { mutableStateOf(driveManager.getBackupHistory()) }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, SilverBorder)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Google Drive & Respaldo APK",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            MetallicBadge(text = "DRIVE API", isGold = true)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Exporta paquetes .APK o sincroniza modelos directamente con Google Drive.",
                            color = SilverText,
                            fontSize = 11.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetallicButton(
                                onClick = {
                                    scope.launch {
                                        isSavingToDrive = true
                                        val result = driveManager.saveAndShareApkToGoogleDrive()
                                        backupHistory = driveManager.getBackupHistory()
                                        isSavingToDrive = false
                                        result.fold(
                                            onSuccess = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() },
                                            onFailure = { err -> Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show() }
                                        )
                                    }
                                },
                                text = if (isSavingToDrive) "Exportando APK..." else "Guardar APK en Drive",
                                icon = Icons.Default.CloudUpload,
                                isGold = true,
                                enabled = !isSavingToDrive,
                                modifier = Modifier.weight(1f).testTag("save_drive_apk_btn")
                            )

                            MetallicButton(
                                onClick = { driveManager.openGoogleDriveAppOrWeb() },
                                text = "Abrir Drive",
                                icon = Icons.Default.Cloud,
                                isGold = false,
                                modifier = Modifier.weight(0.7f).testTag("open_drive_btn")
                            )
                        }

                        if (backupHistory.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            backupHistory.take(2).forEach { item ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = ObsidianDark,
                                    border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(text = item.fileName, color = SilverBright, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                            Text(text = "${item.sizeMb} MB • ${item.dateFormatted}", color = SilverPrimary, fontSize = 9.sp)
                                        }
                                        IconButton(
                                            onClick = {
                                                driveManager.deleteBackupRecord(item.id)
                                                backupHistory = driveManager.getBackupHistory()
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Eliminar", tint = SilverPrimary, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = GoldBright, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = ObsidianDark,
        tonalElevation = 6.dp
    )
}
