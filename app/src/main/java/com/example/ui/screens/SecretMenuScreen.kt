package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SecretCodeItem
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.MetallicOutlinedButton
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText

@Composable
fun SecretMenuScreen(
    isUnlocked: Boolean,
    masterCode: String,
    secretCodes: List<SecretCodeItem>,
    onUnlockWithCode: (String) -> Boolean,
    onRequestBiometricUnlock: () -> Unit,
    onDialSecretCode: (String) -> Unit,
    onEmergencyKillSwitch: () -> Unit,
    onChangeMasterCode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var inputCode by remember { mutableStateOf("") }
    var codeError by remember { mutableStateOf(false) }
    var showKillSwitchDialog by remember { mutableStateOf(false) }
    var showChangeCodeDialog by remember { mutableStateOf(false) }
    var newMasterCodeInput by remember { mutableStateOf("") }

    if (!isUnlocked) {
        // Locked Gate Screen
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            MetallicCard(isGold = true) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.2f))
                            .border(BorderStroke(1.5.dp, GoldBright), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "BÓVEDA SECRETA HYPER A&O",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Introduce el código secreto maestro (por defecto: *#007#*) o autentícate con tus credenciales biométricas.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = inputCode,
                        onValueChange = {
                            inputCode = it
                            codeError = false
                        },
                        placeholder = { Text("*#007#*", color = SilverPrimary) },
                        isError = codeError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("secret_code_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBorder,
                            unfocusedBorderColor = SilverBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        singleLine = true
                    )

                    if (codeError) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Código incorrecto. Vuelve a intentarlo.",
                            color = CrimsonAlert,
                            fontSize = 11.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    MetallicButton(
                        onClick = {
                            val success = onUnlockWithCode(inputCode)
                            if (!success) {
                                codeError = true
                                Toast.makeText(context, "Código secreto inválido", Toast.LENGTH_SHORT).show()
                            }
                        },
                        text = "Desbloquear Bóveda",
                        icon = Icons.Default.LockOpen,
                        isGold = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicOutlinedButton(
                        onClick = onRequestBiometricUnlock,
                        text = "Usar Huella / PIN del Dispositivo",
                        icon = Icons.Default.Fingerprint,
                        isGold = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    } else {
        // Unlocked Secret Menu
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                // Banner
                MetallicCard(isGold = true) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Bóveda Maestra Desbloqueada",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                            MetallicBadge(text = "NIVEL ALPHA", isGold = true)
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Acceso a diagnósticos profundos de radio y telefonía celular (códigos MMI/USSD) y kill-switch de emergencia.",
                            color = SilverText,
                            fontSize = 12.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetallicOutlinedButton(
                                onClick = { showChangeCodeDialog = true },
                                text = "Cambiar Código Secreto",
                                icon = Icons.Default.Key,
                                isGold = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Emergency Kill Switch
            item {
                MetallicCard(isGold = false) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = CrimsonAlert,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Kill-Switch de Emergencia",
                                color = CrimsonAlert,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Elimina de forma irreversible todo el historial de chat con Géminis IA, archivos APK temporales extraídos y vacía la memoria caché de la aplicación en caso de riesgo de incautación o auditoría no deseada.",
                            color = SilverText,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = { showKillSwitchDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("emergency_kill_switch_btn")
                        ) {
                            Text(
                                text = "Ejecutar Purga de Emergencia",
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // MMI Codes List
            item {
                Text(
                    text = "Códigos de Ingeniería y Diagnóstico Celular:",
                    color = GoldBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            items(secretCodes) { item ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = item.code,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = item.title,
                                    color = SilverBright,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.description,
                                color = SilverText,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = { onDialSecretCode(item.code) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.2f))
                                .border(BorderStroke(1.dp, GoldBorder), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Marcar código",
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Kill switch confirm dialog
    if (showKillSwitchDialog) {
        AlertDialog(
            onDismissRequest = { showKillSwitchDialog = false },
            title = {
                Text(text = "Confirmar Purga de Emergencia", color = CrimsonAlert, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "¿Estás completamente seguro de purgar todos los datos de Hyper A&O? Se eliminarán conversaciones, archivos en caché y registros de seguridad inmediatamente.",
                    color = SilverText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEmergencyKillSwitch()
                        showKillSwitchDialog = false
                        Toast.makeText(context, "Purga completada con éxito", Toast.LENGTH_LONG).show()
                    }
                ) {
                    Text("PURGAR TODO", color = CrimsonAlert, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showKillSwitchDialog = false }) {
                    Text("Cancelar", color = SilverPrimary)
                }
            },
            containerColor = ObsidianCard,
            shape = RoundedCornerShape(16.dp)
        )
    }

    // Change master code dialog
    if (showChangeCodeDialog) {
        AlertDialog(
            onDismissRequest = { showChangeCodeDialog = false },
            title = {
                Text(text = "Modificar Código Secreto Maestro", color = GoldBright, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "Introduce el nuevo código secreto para acceder a la bóveda:",
                        color = SilverText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newMasterCodeInput,
                        onValueChange = { newMasterCodeInput = it },
                        placeholder = { Text("*#123#*", color = SilverPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newMasterCodeInput.isNotBlank()) {
                            onChangeMasterCode(newMasterCodeInput)
                            showChangeCodeDialog = false
                            Toast.makeText(context, "Código secreto actualizado", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Guardar", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangeCodeDialog = false }) {
                    Text("Cancelar", color = SilverPrimary)
                }
            },
            containerColor = ObsidianCard,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
