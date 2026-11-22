package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SystemStats
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.MetallicOutlinedButton
import com.example.ui.theme.EmeraldGuard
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
fun NetworkPrivacyScreen(
    stats: SystemStats,
    isLocalVpnRunning: Boolean,
    onToggleLocalVpn: () -> Unit,
    onOpenPrivateDns: () -> Unit,
    onOpenVpnSettings: () -> Unit,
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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.2f))
                                .border(BorderStroke(1.dp, GoldBright), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (stats.isWifiConnected) Icons.Default.Wifi else Icons.Default.Lan,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "MONITOR DE RED Y TELEMETRÍA",
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Conexión activa: ${stats.networkType}",
                                color = SilverPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, SilverBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "Tipo Conexión", color = SilverPrimary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = if (stats.isWifiConnected) "Wi-Fi Seguro" else "Red Móvil", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, SilverBorder)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "Túnel VPN AdGuard", color = SilverPrimary, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(text = if (isLocalVpnRunning) "ACTIVO" else "DETENIDO", color = if (isLocalVpnRunning) EmeraldGuard else SilverPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Built-in Local VPN Service Toggle Card
        item {
            MetallicCard(isGold = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.VpnLock,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Servicio VPN AdGuard Integrado",
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        MetallicBadge(
                            text = if (isLocalVpnRunning) "PROTEGIDO" else "INACTIVO",
                            isGold = isLocalVpnRunning
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Activa el túnel local de Hyper A&O que fuerza todo el tráfico DNS del dispositivo hacia AdGuard DoT (94.140.14.14 / 94.140.15.15) bloqueando anuncios y rastreo invasivo directamente.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    MetallicButton(
                        onClick = onToggleLocalVpn,
                        text = if (isLocalVpnRunning) "Detener VPN AdGuard" else "Iniciar VPN AdGuard Local",
                        icon = Icons.Default.PowerSettingsNew,
                        isGold = !isLocalVpnRunning,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // AdGuard Private DNS Hostname Section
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
                                imageVector = Icons.Default.Dns,
                                contentDescription = null,
                                tint = SilverBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "DNS Privado AdGuard (DoT)",
                                color = SilverBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        MetallicBadge(text = "SIN VPN", isGold = false)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Configuración alternativa nativa sin crear túnel VPN: asigna el nombre de host oficial en los ajustes del sistema Android.",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(text = "Host DNS Privado:", color = SilverPrimary, fontSize = 10.sp)
                                Text(
                                    text = "dns.adguard-dns.com",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            IconButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("DNS AdGuard", "dns.adguard-dns.com")
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copiado: dns.adguard-dns.com", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.testTag("copy_adguard_dns_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Copiar DNS",
                                    tint = GoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicOutlinedButton(
                        onClick = onOpenPrivateDns,
                        text = "Abrir Ajustes de Red / DNS Privado",
                        icon = Icons.Default.Security,
                        isGold = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // WebRTC & Wi-Fi Router Security Checklist
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Router,
                            contentDescription = null,
                            tint = SilverBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Blindaje WebRTC & Router Wi-Fi",
                            color = SilverBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ProtocolCheckItem(
                        title = "Fuga WebRTC (WebRTC Leak)",
                        desc = "Asegúrate de tener deshabilitado STUN/ICE en navegadores web para evitar que los sitios descubran tu IP local interna."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProtocolCheckItem(
                        title = "Dirección MAC Aleatoria",
                        desc = "Verifica en Ajustes Wi-Fi que la opción 'Usar MAC aleatoria' esté activada para impedir rastreo físico."
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProtocolCheckItem(
                        title = "Seguridad del Módem / Router",
                        desc = "Cambia la contraseña por defecto del router, desactiva la administración remota WAN y apaga WPS."
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun ProtocolCheckItem(title: String, desc: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(text = "• $title", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = desc, color = SilverText, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
