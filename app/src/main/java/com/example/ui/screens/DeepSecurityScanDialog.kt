package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AppRegistration
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.PhoneForwarded
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeepSecurityScanReport
import com.example.data.RiskLevel
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.MetallicOutlinedButton
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldGuard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import com.example.ui.theme.TranslucentGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeepSecurityScanDialog(
    isOpen: Boolean,
    isScanning: Boolean,
    report: DeepSecurityScanReport?,
    onDismiss: () -> Unit,
    onRerunScan: () -> Unit,
    onOpenSystemPermissions: () -> Unit,
    onOpenAllApplications: () -> Unit,
    onToggleVpn: () -> Unit,
    onDialSimDivertCheck: () -> Unit,
    onOpenDetailedAudit: () -> Unit,
    onConsultGemini: (String) -> Unit
) {
    if (!isOpen) return

    BasicAlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("deep_scan_dialog")
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ObsidianDark,
            border = BorderStroke(1.5.dp, GoldBorder),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(TranslucentGold)
                                .border(BorderStroke(1.dp, GoldBright), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ANÁLISIS PROFUNDO Y FORZOSO",
                                color = GoldBright,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Auditoría perimetral del dispositivo",
                                color = SilverPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = SilverPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (isScanning) {
                    // Scanning State
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(
                                color = GoldBright,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Text(
                                text = "Ejecutando barrido forzoso de seguridad...",
                                color = GoldText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Purgando memoria caché • Analizando permisos críticos\nVerificando puertos de rastreo (127.0.0.1) • Auditoría DoT",
                                color = SilverText,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }
                } else if (report != null) {
                    // Results View

                    // 1. Memory Optimization Summary Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Memory,
                                        contentDescription = null,
                                        tint = EmeraldGuard,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "MEMORIA PURGADA Y OPTIMIZADA",
                                        color = EmeraldGuard,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                MetallicBadge(
                                    text = if (report.memoryFreedBytes > 0) "+${report.memoryFreedBytes / 1024} KB liberados" else "Optimizado",
                                    isGold = true
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "RAM en uso: ${report.updatedStats.usedRamPercent}% (${report.updatedStats.availableRamMb} MB libres de ${report.updatedStats.totalRamMb} MB). Almacenamiento libre: ${report.updatedStats.freeStorageGb} GB.",
                                color = SilverText,
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 2. Apps & Permissions Breakdown
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, SilverBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.AppRegistration,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "AUDITORÍA DE PERMISOS",
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Text(
                                    text = "${report.totalAppsScanned} Apps Auditadas",
                                    color = SilverPrimary,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MetallicBadge(
                                    text = "${report.highRiskAppsCount} Alto Riesgo",
                                    isGold = false
                                )
                                MetallicBadge(
                                    text = "${report.mediumRiskAppsCount} Riesgo Medio",
                                    isGold = true
                                )
                                MetallicBadge(
                                    text = "${report.systemAppsCount} Sistema",
                                    isGold = false
                                )
                            }

                            if (report.highRiskAppsSummary.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Apps con permisos críticos detectados:",
                                    color = AmberWarning,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                report.highRiskAppsSummary.forEach { summary ->
                                    Text(
                                        text = "• $summary",
                                        color = SilverText,
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Permissions shortcuts
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetallicOutlinedButton(
                                    onClick = onOpenSystemPermissions,
                                    text = "Permisos Sistema",
                                    isGold = true,
                                    modifier = Modifier.weight(1f)
                                )
                                MetallicOutlinedButton(
                                    onClick = onOpenAllApplications,
                                    text = "Gestionar Apps",
                                    isGold = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3. Tracking, Vulnerabilities & Network Status
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, SilverBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = SilverBright,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "VULNERABILIDADES Y RASTREO",
                                    color = SilverBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            val openPorts = report.openLocalhostPorts.filter { it.isOpen }
                            val portStatusText = if (openPorts.isNotEmpty()) {
                                "⚠️ ${openPorts.size} puertos abiertos en 127.0.0.1 (${openPorts.joinToString { it.port.toString() }})"
                            } else {
                                "🛡️ Localhost (127.0.0.1) hermético: Sin puertos espía abiertos"
                            }
                            Text(
                                text = portStatusText,
                                color = if (openPorts.isNotEmpty()) CrimsonAlert else EmeraldGuard,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (report.isVpnActive) "🌐 Túnel VPN AdGuard DNS activo (DoT encriptado)" else "⚠️ DNS sin encriptar: Riesgo de telemetría y rastreo de ISP",
                                color = if (report.isVpnActive) EmeraldGuard else AmberWarning,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (report.isDeviceSecure) "🔒 Bloqueo de pantalla configurado (PIN / Biometría)" else "⚠️ Sin bloqueo de pantalla seguro: Riesgo de acceso físico",
                                color = if (report.isDeviceSecure) EmeraldGuard else CrimsonAlert,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = if (report.isRootDetected) "⚡ Dispositivo Rooteado: Acceso administrativo presente" else "🛡️ Entorno con aislamiento de fábrica seguro",
                                color = if (report.isRootDetected) AmberWarning else SilverText,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetallicOutlinedButton(
                                    onClick = onDialSimDivertCheck,
                                    text = "Desvío SIM (*#21#)",
                                    isGold = true,
                                    icon = Icons.Default.PhoneForwarded,
                                    modifier = Modifier.weight(1f)
                                )
                                MetallicOutlinedButton(
                                    onClick = onToggleVpn,
                                    text = if (report.isVpnActive) "Detener VPN" else "Activar VPN",
                                    isGold = false,
                                    icon = Icons.Default.VpnLock,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Action Buttons: Gemini Consultation & Re-scan
                    MetallicButton(
                        onClick = {
                            val prompt = "Ejecuté un Análisis Profundo y Forzoso de Seguridad en Hyper A&O con los siguientes resultados:\n" +
                                    "- Memoria: ${report.updatedStats.usedRamPercent}% usada (${report.updatedStats.availableRamMb} MB libres). Purgados ${report.memoryFreedBytes / 1024} KB.\n" +
                                    "- Aplicaciones: ${report.totalAppsScanned} analizadas (${report.highRiskAppsCount} de Alto Riesgo, ${report.mediumRiskAppsCount} de Riesgo Medio).\n" +
                                    "- Puertos Localhost: ${report.openLocalhostPorts.count { it.isOpen }} abiertos.\n" +
                                    "- VPN AdGuard: ${if (report.isVpnActive) "Activa" else "Inactiva"}.\n" +
                                    "- Bloqueo seguro: ${if (report.isDeviceSecure) "Configurado" else "No configurado"}.\n" +
                                    "- Root: ${if (report.isRootDetected) "Detectado" else "No detectado"}.\n" +
                                    "¿Qué vulnerabilidades o riesgos potenciales de espionaje o rastreo detectas y qué medidas debo tomar?"
                            onConsultGemini(prompt)
                            onDismiss()
                        },
                        text = "Consultar Informe con Géminis IA",
                        icon = Icons.Default.Psychology,
                        isGold = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("consult_gemini_report_btn")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetallicOutlinedButton(
                            onClick = onOpenDetailedAudit,
                            text = "Auditor Completo",
                            isGold = false,
                            modifier = Modifier.weight(1f)
                        )
                        MetallicOutlinedButton(
                            onClick = onRerunScan,
                            text = "Repetir Barrido",
                            icon = Icons.Default.Refresh,
                            isGold = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
