package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    isBiometricLockEnabled: Boolean,
    onToggleBiometricLock: (Boolean) -> Unit,
    isFloatingAiEnabled: Boolean,
    onToggleFloatingAi: (Boolean) -> Unit,
    apiKey: String,
    onSaveApiKey: (String) -> Unit,
    preferences: SecurityPreferences,
    onOpenGoogleAccountDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var keyInput by remember { mutableStateOf(apiKey) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            MetallicCard(isGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AJUSTES DE HYPER A&O",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }

        // Appearance: Dark / Light Mode
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Modo de Visualización",
                                color = SilverBright,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (isDarkMode) "Tema Oscuro Obsidiana & Oro" else "Tema Claro Platino & Oro",
                                color = SilverPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = isDarkMode,
                        onCheckedChange = onToggleDarkMode,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GoldBright,
                            checkedTrackColor = GoldDark,
                            uncheckedThumbColor = SilverPrimary,
                            uncheckedTrackColor = ObsidianCard
                        ),
                        modifier = Modifier.testTag("dark_mode_switch")
                    )
                }
            }
        }

        // Security: Screen Lock (Fingerprint / Pattern / PIN)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Bloqueo Biométrico / PIN",
                                color = SilverBright,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Exigir huella, detector facial o PIN para acceder a Hyper A&O y desinstalar",
                                color = SilverPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = isBiometricLockEnabled,
                        onCheckedChange = onToggleBiometricLock,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GoldBright,
                            checkedTrackColor = GoldDark,
                            uncheckedThumbColor = SilverPrimary,
                            uncheckedTrackColor = ObsidianCard
                        ),
                        modifier = Modifier.testTag("biometric_switch")
                    )
                }
            }
        }

        // Floating AI Overlay toggle
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureInPicture,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Botón Flotante de IA",
                                color = SilverBright,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Acceso rápido persistente para invocar a Géminis IA desde cualquier pantalla",
                                color = SilverPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Switch(
                        checked = isFloatingAiEnabled,
                        onCheckedChange = onToggleFloatingAi,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GoldBright,
                            checkedTrackColor = GoldDark,
                            uncheckedThumbColor = SilverPrimary,
                            uncheckedTrackColor = ObsidianCard
                        ),
                        modifier = Modifier.testTag("floating_ai_switch")
                    )
                }
            }
        }

        // Intelligence Artificial: Gemma 4 & Gemma 3 On-Device Section
        item {
            var activeMode by remember { mutableStateOf(preferences.aiEngineMode) }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, GoldBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Motor de IA (Gemma 4 & 3)",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = when (activeMode) {
                                        "GEMMA3_OFFLINE" -> "Gemma 3 On-Device (500 MB Sin Datos)"
                                        "GEMMA4_CLOUD_DRIVE" -> "Gemma 4 (Google Cloud & Drive)"
                                        else -> "Llaves de Configuración Personalizada"
                                    },
                                    color = SilverPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        MetallicBadge(
                            text = if (activeMode == "GEMMA3_OFFLINE") "SIN DATOS" else "ACTIVO",
                            isGold = true
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "La aplicación funciona de dos maneras principales: con tus llaves de configuración personalizadas, con Gemma 4 alojada en Google Cloud Console & Drive, o con Gemma 3 internamente (500 MB) que no consume datos móviles.",
                        color = SilverText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mode Selector Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    activeMode = "GEMMA3_OFFLINE"
                                    preferences.aiEngineMode = "GEMMA3_OFFLINE"
                                    Toast.makeText(context, "Modo: Gemma 3 On-Device (500 MB)", Toast.LENGTH_SHORT).show()
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (activeMode == "GEMMA3_OFFLINE") GoldDark.copy(alpha = 0.5f) else ObsidianDark,
                            border = BorderStroke(1.dp, if (activeMode == "GEMMA3_OFFLINE") GoldBorder else SilverBorder.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Gemma 3", color = if (activeMode == "GEMMA3_OFFLINE") GoldBright else SilverBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("500MB Offline", color = SilverPrimary, fontSize = 9.sp)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    activeMode = "GEMMA4_CLOUD_DRIVE"
                                    preferences.aiEngineMode = "GEMMA4_CLOUD_DRIVE"
                                    Toast.makeText(context, "Modo: Gemma 4 Cloud & Drive", Toast.LENGTH_SHORT).show()
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (activeMode == "GEMMA4_CLOUD_DRIVE") GoldDark.copy(alpha = 0.5f) else ObsidianDark,
                            border = BorderStroke(1.dp, if (activeMode == "GEMMA4_CLOUD_DRIVE") GoldBorder else SilverBorder.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Gemma 4", color = if (activeMode == "GEMMA4_CLOUD_DRIVE") GoldBright else SilverBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Cloud & Drive", color = SilverPrimary, fontSize = 9.sp)
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    activeMode = "CUSTOM_CONFIG_KEY"
                                    preferences.aiEngineMode = "CUSTOM_CONFIG_KEY"
                                    Toast.makeText(context, "Modo: Llaves Personalizadas", Toast.LENGTH_SHORT).show()
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (activeMode == "CUSTOM_CONFIG_KEY") GoldDark.copy(alpha = 0.5f) else ObsidianDark,
                            border = BorderStroke(1.dp, if (activeMode == "CUSTOM_CONFIG_KEY") GoldBorder else SilverBorder.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Llaves", color = if (activeMode == "CUSTOM_CONFIG_KEY") GoldBright else SilverBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Configuración", color = SilverPrimary, fontSize = 9.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    MetallicButton(
                        onClick = onOpenGoogleAccountDialog,
                        text = "Configurar Gemma 4, Drive y Llaves",
                        icon = Icons.Default.Settings,
                        isGold = true,
                        modifier = Modifier.fillMaxWidth().testTag("manage_google_account_btn")
                    )
                }
            }
        }

        // Custom Configuration Key Card
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Llaves de Configuración Personalizada",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Agrega tus llaves de configuración y endpoints privados. La aplicación se comunicará directamente sin restricciones de claves de terceros:",
                        color = SilverText,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = keyInput,
                        onValueChange = { keyInput = it },
                        placeholder = { Text("Pega tu llave o token de configuración...", color = SilverPrimary) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("api_key_input"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBorder,
                            unfocusedBorderColor = SilverBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetallicButton(
                            onClick = onOpenGoogleAccountDialog,
                            text = "Panel Completo",
                            icon = Icons.Default.Launch,
                            isGold = false,
                            modifier = Modifier.weight(1f)
                        )

                        MetallicButton(
                            onClick = {
                                preferences.customConfigKey = keyInput.trim()
                                preferences.customGeminiApiKey = keyInput.trim()
                                onSaveApiKey(keyInput.trim())
                                Toast.makeText(context, "Llave de configuración guardada", Toast.LENGTH_SHORT).show()
                            },
                            text = "Guardar Llave",
                            icon = Icons.Default.Save,
                            isGold = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // AI Support Programs (Error correction, updates, continuous improvement & adaptive learning)
        item {
            var autoFix by remember { mutableStateOf(preferences.isAiSupportAutoCorrectionEnabled) }
            var autoUpd by remember { mutableStateOf(preferences.isAiSupportAutoUpdatesEnabled) }
            var autoLrn by remember { mutableStateOf(preferences.isAiSupportAdaptiveLearningEnabled) }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "PROGRAMAS DE APOYO DE LA IA",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Módulos activos para corregir errores, auto-actualizarse, mejorar y aprendizaje adaptativo continuo.",
                        color = SilverPrimary,
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Autocorrección de Errores", color = SilverBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Reparación proactiva de caché y conexiones", color = SilverPrimary, fontSize = 10.sp)
                        }
                        Switch(
                            checked = autoFix,
                            onCheckedChange = {
                                autoFix = it
                                preferences.isAiSupportAutoCorrectionEnabled = it
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = GoldDark)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SilverBorder.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Auto-Actualización y Parches", color = SilverBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Comprueba mejoras y nuevas versiones", color = SilverPrimary, fontSize = 10.sp)
                        }
                        Switch(
                            checked = autoUpd,
                            onCheckedChange = {
                                autoUpd = it
                                preferences.isAiSupportAutoUpdatesEnabled = it
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = GoldDark)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = SilverBorder.copy(alpha = 0.3f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Aprendizaje Adaptativo & Mejora", color = SilverBright, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Optimización según tus diagnósticos de seguridad", color = SilverPrimary, fontSize = 10.sp)
                        }
                        Switch(
                            checked = autoLrn,
                            onCheckedChange = {
                                autoLrn = it
                                preferences.isAiSupportAdaptiveLearningEnabled = it
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = GoldBright, checkedTrackColor = GoldDark)
                        )
                    }
                }
            }
        }

        // App Information & Version
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Hyper A&O Suite v1.0",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Firma Criptográfica: Alfa & Omega • Diseñado con Jetpack Compose",
                        color = SilverPrimary,
                        fontSize = 10.sp
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
