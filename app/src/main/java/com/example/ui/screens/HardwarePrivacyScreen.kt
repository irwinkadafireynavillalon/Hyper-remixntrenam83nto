package com.example.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.MetallicOutlinedButton
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText

@Composable
fun HardwarePrivacyScreen(
    onOpenNfcWallet: () -> Unit,
    onOpenPrivacySensors: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenApnSettings: () -> Unit,
    onOpenNetworkOperator: () -> Unit,
    onOpenAccounts: () -> Unit,
    onConsultGemini: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            MetallicCard(isGold = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "BLINDAJE DE HARDWARE Y SENSORES",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Control perimetral sobre antenas inalámbricas (NFC, Bluetooth), sensores físicos de captura (cámara, micrófono) y parámetros de la red telefónica (APN, 2G/3G/4G/5G).",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Billetera & NFC Protection
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CreditCard,
                                contentDescription = null,
                                tint = SilverBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Protección de Billetera & NFC",
                                color = SilverBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        MetallicBadge(text = "ANTI-SKIMMING", isGold = true)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "La tecnología contactless de pagos puede ser vulnerada mediante lectores NFC cercanos (walk-by skimming). Desactiva el NFC cuando no realices compras activas.",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicButton(
                        onClick = onOpenNfcWallet,
                        text = "Ajustes de NFC y Billetera",
                        icon = Icons.Default.Nfc,
                        isGold = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Camera & Microphone Hardware Sensor Kill-Switch
        item {
            MetallicCard(isGold = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideocamOff,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Bloqueo de Cámara y Micrófonos",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "En Android 12+ puedes desactivar a nivel global el sensor de cámara y micrófono para neutralizar cualquier intento de espionaje o escucha en segundo plano.",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicOutlinedButton(
                        onClick = onOpenPrivacySensors,
                        text = "Abrir Panel de Privacidad de Sensores",
                        icon = Icons.Default.MicOff,
                        isGold = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Bluetooth Shield
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = null,
                            tint = SilverBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Conexiones Bluetooth y Dispositivos Vinculados",
                            color = SilverBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "El Bluetooth no cifrado o con visibilidad permanente expone el dispositivo a ataques BlueBorne y spoofing de accesorios.",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicOutlinedButton(
                        onClick = onOpenBluetooth,
                        text = "Administrar Dispositivos Bluetooth",
                        icon = Icons.Default.Bluetooth,
                        isGold = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // APN, 2G/3G/4G/5G Network Operator Controls
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CellTower,
                            contentDescription = null,
                            tint = SilverBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Red Telefónica (APN y 2G / 3G / 4G / 5G)",
                            color = SilverBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Para defenderte de falsas estaciones base (IMSI Catchers / Stingrays), es recomendable deshabilitar la conectividad 2G insegura en operadores que lo admitan.",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetallicOutlinedButton(
                            onClick = onOpenApnSettings,
                            text = "Puntos de Acceso APN",
                            isGold = false,
                            modifier = Modifier.weight(1f)
                        )
                        MetallicOutlinedButton(
                            onClick = onOpenNetworkOperator,
                            text = "Operadores / 4G / 5G",
                            isGold = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Accounts & Sync
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = null,
                            tint = SilverBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Cuentas y Credenciales Sincronizadas",
                            color = SilverBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Revisa los servicios que mantienen sesiones activas en tu dispositivo móvil y asegura la autenticación en dos factores (2FA).",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicOutlinedButton(
                        onClick = onOpenAccounts,
                        text = "Gestionar Cuentas del Sistema",
                        icon = Icons.Default.AccountCircle,
                        isGold = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
