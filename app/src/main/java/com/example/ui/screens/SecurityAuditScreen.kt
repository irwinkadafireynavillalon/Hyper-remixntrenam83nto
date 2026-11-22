package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneForwarded
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppAuditItem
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
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import com.example.ui.theme.TranslucentGold

@Composable
fun SecurityAuditScreen(
    apps: List<AppAuditItem>,
    isScanning: Boolean,
    onRefreshScan: () -> Unit,
    onOpenAppDetails: (String) -> Unit,
    onRequestUninstall: (String) -> Unit,
    onDialMmiCheck: () -> Unit,
    onConsultGemini: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilterTab by remember { mutableStateOf(0) }

    val filteredApps = remember(apps, selectedFilterTab) {
        when (selectedFilterTab) {
            1 -> apps.filter { it.riskLevel == RiskLevel.HIGH }
            2 -> apps.filter { it.riskLevel == RiskLevel.MEDIUM }
            3 -> apps.filter { it.isSystemApp }
            else -> apps
        }
    }

    val highRiskCount = remember(apps) { apps.count { it.riskLevel == RiskLevel.HIGH } }
    val mediumRiskCount = remember(apps) { apps.count { it.riskLevel == RiskLevel.MEDIUM } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Security Posture Header Banner
            MetallicCard(isGold = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ESCUDO HYPER A&O",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Auditoría de Vulnerabilidades y Permisos",
                                    color = SilverPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(
                            onClick = onRefreshScan,
                            modifier = Modifier.testTag("refresh_scan_btn")
                        ) {
                            if (isScanning) {
                                CircularProgressIndicator(
                                    color = GoldBright,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Volver a escanear",
                                    tint = GoldBright
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Metrics row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusMetricCard(
                            label = "Riesgo Alto",
                            value = "$highRiskCount apps",
                            color = if (highRiskCount > 0) CrimsonAlert else EmeraldGuard,
                            modifier = Modifier.weight(1f)
                        )
                        StatusMetricCard(
                            label = "Riesgo Medio",
                            value = "$mediumRiskCount apps",
                            color = if (mediumRiskCount > 0) AmberWarning else EmeraldGuard,
                            modifier = Modifier.weight(1f)
                        )
                        StatusMetricCard(
                            label = "Total Apps",
                            value = "${apps.size}",
                            color = GoldBright,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    MetallicButton(
                        onClick = {
                            onConsultGemini("Por favor realiza un análisis completo de las aplicaciones detectadas con riesgo alto en mi dispositivo, mitigación de SIM Swapping y permisos peligrosos de SMS y micrófono.")
                        },
                        text = "Consultar Estrategia con Géminis IA",
                        icon = Icons.Default.Psychology,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Telecom & Protocol Vulnerability Shield Section
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SimCard,
                            contentDescription = null,
                            tint = SilverBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Protección Telecom (SIM Swapping & MMI)",
                            color = SilverBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Verifica activamente si tu línea tiene desvíos no autorizados por códigos USSD/MMI configurados por malware o atacantes.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetallicOutlinedButton(
                            onClick = onDialMmiCheck,
                            text = "Chequeo Desvíos (*#21#)",
                            icon = Icons.Default.PhoneForwarded,
                            isGold = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // App Permission Auditor Filter Tabs
        item {
            TabRow(
                selectedTabIndex = selectedFilterTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = GoldBright,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedFilterTab]),
                        color = GoldBright
                    )
                }
            ) {
                Tab(
                    selected = selectedFilterTab == 0,
                    onClick = { selectedFilterTab = 0 },
                    text = { Text("Todas (${apps.size})", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedFilterTab == 1,
                    onClick = { selectedFilterTab = 1 },
                    text = { Text("Riesgo Alto ($highRiskCount)", fontSize = 12.sp, color = CrimsonAlert) }
                )
                Tab(
                    selected = selectedFilterTab == 2,
                    onClick = { selectedFilterTab = 2 },
                    text = { Text("Riesgo Medio ($mediumRiskCount)", fontSize = 12.sp, color = AmberWarning) }
                )
            }
        }

        // App List
        if (filteredApps.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isScanning) "Analizando aplicaciones del sistema..." else "No se encontraron aplicaciones en esta categoría.",
                        color = SilverPrimary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            items(filteredApps, key = { it.packageName }) { app ->
                AppAuditCard(
                    app = app,
                    onOpenDetails = { onOpenAppDetails(app.packageName) },
                    onUninstall = { onRequestUninstall(app.packageName) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun StatusMetricCard(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = SilverPrimary, fontSize = 10.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, color = color, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AppAuditCard(
    app: AppAuditItem,
    onOpenDetails: () -> Unit,
    onUninstall: () -> Unit
) {
    val riskColor = when (app.riskLevel) {
        RiskLevel.HIGH -> CrimsonAlert
        RiskLevel.MEDIUM -> AmberWarning
        RiskLevel.LOW -> EmeraldGuard
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp)),
        color = ObsidianCard,
        border = BorderStroke(1.dp, riskColor.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Risk Badge Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(riskColor.copy(alpha = 0.2f))
                        .border(BorderStroke(1.dp, riskColor), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (app.riskLevel == RiskLevel.HIGH) Icons.Default.Warning else Icons.Default.GppGood,
                        contentDescription = null,
                        tint = riskColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        color = SilverBright,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${app.packageName} • ${app.apkSizeMb} MB",
                        color = SilverPrimary,
                        fontSize = 10.sp
                    )
                }

                MetallicBadge(
                    text = when (app.riskLevel) {
                        RiskLevel.HIGH -> "RIESGO ALTO"
                        RiskLevel.MEDIUM -> "RIESGO MEDIO"
                        RiskLevel.LOW -> "ESTABLE"
                    },
                    isGold = app.riskLevel != RiskLevel.HIGH
                )
            }

            if (app.dangerousPermissions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(app.dangerousPermissions) { perm ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Black.copy(alpha = 0.4f))
                                .border(BorderStroke(0.8.dp, riskColor.copy(alpha = 0.6f)), RoundedCornerShape(6.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = perm,
                                color = riskColor,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                MetallicOutlinedButton(
                    onClick = onOpenDetails,
                    text = "Ajustes / Permisos",
                    icon = Icons.Default.Info,
                    isGold = false
                )
                Spacer(modifier = Modifier.width(8.dp))
                MetallicOutlinedButton(
                    onClick = onUninstall,
                    text = "Desinstalar",
                    icon = Icons.Default.Delete,
                    isGold = true
                )
            }
        }
    }
}
