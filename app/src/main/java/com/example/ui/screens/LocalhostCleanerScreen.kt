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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.data.CleanableFileItem
import com.example.data.PortScanResult
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.EmeraldGuard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import kotlinx.coroutines.launch

@Composable
fun LocalhostCleanerScreen(
    onScanPorts: suspend () -> List<PortScanResult>,
    onScanCleanableFiles: () -> List<CleanableFileItem>,
    onDeleteFile: (String) -> Boolean,
    onConsultGemini: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(0) }
    var portsList by remember { mutableStateOf<List<PortScanResult>>(emptyList()) }
    var isScanningPorts by remember { mutableStateOf(false) }

    var cleanableFiles by remember { mutableStateOf<List<CleanableFileItem>>(emptyList()) }

    fun refreshPortScan() {
        scope.launch {
            isScanningPorts = true
            portsList = onScanPorts()
            isScanningPorts = false
        }
    }

    fun refreshFileList() {
        cleanableFiles = onScanCleanableFiles()
    }

    LaunchedEffect(Unit) {
        refreshPortScan()
        refreshFileList()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // Header
            MetallicCard(isGold = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lan,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "LOCALHOST Y LIMPIEZA RESIDUAL",
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                if (selectedTab == 0) refreshPortScan()
                                else refreshFileList()
                            },
                            modifier = Modifier.testTag("refresh_localhost_cleaner_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Refrescar",
                                tint = GoldBright
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Inspección de sockets internos (127.0.0.1) para neutralizar servicios maliciosos y purga de archivos duplicados o temporales del almacenamiento.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    MetallicButton(
                        onClick = {
                            onConsultGemini("Por favor asesórame sobre los puertos abiertos detectados en Localhost 127.0.0.1 y las mejores prácticas para eliminar archivos duplicados y temporales del sistema.")
                        },
                        text = "Consultar con Géminis IA",
                        icon = Icons.Default.Psychology,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Tabs
        item {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = GoldBright,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = GoldBright
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Puertos Localhost (${portsList.size})", fontSize = 12.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Archivos Residuales (${cleanableFiles.size})", fontSize = 12.sp) }
                )
            }
        }

        if (selectedTab == 0) {
            // Ports
            if (isScanningPorts) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(color = GoldBright, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Escaneando sockets 127.0.0.1...", color = SilverText, fontSize = 13.sp)
                        }
                    }
                }
            } else {
                items(portsList) { portItem ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, if (portItem.isOpen) CrimsonAlert else SilverBorder.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (portItem.isOpen) CrimsonAlert.copy(alpha = 0.2f) else EmeraldGuard.copy(alpha = 0.15f))
                                    .border(BorderStroke(1.dp, if (portItem.isOpen) CrimsonAlert else EmeraldGuard), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${portItem.port}",
                                    color = if (portItem.isOpen) CrimsonAlert else EmeraldGuard,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = portItem.serviceName,
                                    color = SilverBright,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = portItem.riskDescription,
                                    color = SilverPrimary,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            MetallicBadge(
                                text = if (portItem.isOpen) "ABIERTO" else "CERRADO",
                                isGold = !portItem.isOpen
                            )
                        }
                    }
                }
            }
        } else {
            // Cleanable files
            if (cleanableFiles.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se encontraron archivos residuales o duplicados en el almacenamiento de la app.",
                            color = SilverPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(cleanableFiles) { fileItem ->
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
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = fileItem.name,
                                    color = SilverBright,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${fileItem.category} • ${fileItem.sizeKb} KB",
                                    color = SilverPrimary,
                                    fontSize = 11.sp
                                )
                            }
                            IconButton(
                                onClick = {
                                    val deleted = onDeleteFile(fileItem.path)
                                    if (deleted) {
                                        refreshFileList()
                                        Toast.makeText(context, "Archivo eliminado", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar",
                                    tint = CrimsonAlert
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
