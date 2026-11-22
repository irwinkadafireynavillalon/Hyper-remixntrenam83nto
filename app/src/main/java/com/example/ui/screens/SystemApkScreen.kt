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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.AppAuditItem
import com.example.data.DuplicateMediaItem
import com.example.data.GoogleDriveManager
import com.example.data.SecurityPreferences
import com.example.data.SystemStats
import com.example.ui.components.GoogleAuthStatusIndicator
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.MetallicOutlinedButton
import com.example.ui.theme.CrimsonAlert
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
import kotlinx.coroutines.launch

@Composable
fun SystemApkScreen(
    apps: List<AppAuditItem>,
    stats: SystemStats,
    isRootAvailable: Boolean,
    onShareApk: (AppAuditItem) -> Unit,
    onFreezeApp: suspend (String) -> Boolean,
    onScanDuplicates: suspend () -> List<DuplicateMediaItem>,
    onDeleteFile: (String) -> Boolean,
    onOpenDeveloperOptions: () -> Unit,
    onOpenWirelessDebugging: () -> Unit,
    onLaunchShizuku: () -> Unit,
    onClearCache: () -> Unit,
    preferences: SecurityPreferences? = null,
    onOpenGoogleAccountDialog: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val driveManager = remember { GoogleDriveManager(context) }

    var selectedTab by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    var duplicatesList by remember { mutableStateOf<List<DuplicateMediaItem>>(emptyList()) }
    var isScanningDuplicates by remember { mutableStateOf(false) }

    var driveBackups by remember { mutableStateOf(driveManager.getBackupHistory()) }
    var isBackingUpDrive by remember { mutableStateOf(false) }

    fun refreshDuplicates() {
        scope.launch {
            isScanningDuplicates = true
            duplicatesList = onScanDuplicates()
            isScanningDuplicates = false
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) {
            driveBackups = driveManager.getBackupHistory()
        } else if (selectedTab == 2) {
            refreshDuplicates()
        }
    }

    val filteredApps = remember(apps, searchQuery) {
        if (searchQuery.isBlank()) apps
        else apps.filter {
            it.appName.contains(searchQuery, ignoreCase = true) ||
            it.packageName.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(6.dp))
            // System Memory & Storage Dashboard
            MetallicCard(isGold = true) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Memory,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Memoria RAM y Almacenamiento",
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        IconButton(
                            onClick = onClearCache,
                            modifier = Modifier.testTag("clean_cache_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CleaningServices,
                                contentDescription = "Limpiar caché",
                                tint = GoldBright
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "RAM Utilizada: ${stats.usedRamPercent}% (${stats.totalRamMb - stats.availableRamMb} MB / ${stats.totalRamMb} MB)",
                        color = SilverText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { stats.usedRamPercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = GoldBright,
                        trackColor = ObsidianCard
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Almacenamiento: ${stats.usedStoragePercent}% (${String.format(java.util.Locale.US, "%.1f", stats.totalStorageGb - stats.freeStorageGb)} GB / ${stats.totalStorageGb} GB)",
                        color = SilverText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { stats.usedStoragePercent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = SilverBright,
                        trackColor = ObsidianCard
                    )
                }
            }
        }

        // Shizuku & Root Privileged Access Card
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
                                imageVector = Icons.Default.Terminal,
                                contentDescription = null,
                                tint = SilverBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Nivel de Privilegios del Sistema",
                                color = SilverBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        Row {
                            MetallicBadge(
                                text = if (stats.isShizukuInstalled) "SHIZUKU" else "SIN SHIZUKU",
                                isGold = stats.isShizukuInstalled
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            MetallicBadge(
                                text = if (isRootAvailable) "ROOT" else "NO-ROOT",
                                isGold = isRootAvailable
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Hyper A&O gestiona comandos elevados a través de ADB inalámbrico, la API privilegiada de Shizuku o acceso Root nativo para administrar aplicaciones del sistema.",
                        color = SilverText,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetallicButton(
                            onClick = onLaunchShizuku,
                            text = if (stats.isShizukuInstalled) "Abrir Shizuku" else "Obtener Shizuku",
                            icon = Icons.Default.Terminal,
                            isGold = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MetallicOutlinedButton(
                            onClick = onOpenWirelessDebugging,
                            text = "Depuración Inalámbrica",
                            icon = Icons.Default.WifiTethering,
                            isGold = false,
                            modifier = Modifier.weight(1f)
                        )
                        MetallicOutlinedButton(
                            onClick = onOpenDeveloperOptions,
                            text = "Opciones Desarrollador",
                            icon = Icons.Default.DeveloperMode,
                            isGold = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Tab selection: Apps & APKs vs Google Drive Backups vs Duplicate Media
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
                    text = { Text("Gestor APK (${apps.size})", fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Google Drive (${driveBackups.size})", fontSize = 11.sp) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Duplicados (${duplicatesList.size})", fontSize = 11.sp) }
                )
            }
        }

        if (selectedTab == 0) {
            // Card: Export Hyper A&O to Google Drive
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, GoldBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Guardar Hyper A&O en Google Drive",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Exportar paquete .apk a tu unidad de Google Drive",
                                    color = SilverPrimary,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        MetallicButton(
                            onClick = {
                                scope.launch {
                                    val result = driveManager.saveAndShareApkToGoogleDrive()
                                    driveBackups = driveManager.getBackupHistory()
                                    result.fold(
                                        onSuccess = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() },
                                        onFailure = { err -> Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show() }
                                    )
                                }
                            },
                            text = "A Drive",
                            icon = Icons.Default.CloudUpload,
                            isGold = true
                        )
                    }
                }
            }

            // Search Bar for APKs
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(text = "Buscar app para extraer APK, respaldar o congelar...", color = SilverPrimary, fontSize = 13.sp)
                    },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = GoldBright)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_apk_field"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBorder,
                        unfocusedBorderColor = SilverBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    singleLine = true
                )
            }

            // List of Apps with Share APK, Google Drive and Freeze options
            items(filteredApps, key = { it.packageName }) { app ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp)),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary.copy(alpha = 0.15f))
                                .border(BorderStroke(1.dp, GoldBorder), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = GoldBright,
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
                                fontSize = 11.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                scope.launch {
                                    val success = onFreezeApp(app.packageName)
                                    if (success) {
                                        Toast.makeText(context, "App congelada vía root/pm", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Requiere Shizuku o Root para congelar", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AcUnit,
                                contentDescription = "Congelar app",
                                tint = SilverBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                scope.launch {
                                    val result = driveManager.saveAndShareApkToGoogleDrive(
                                        targetPackage = app.packageName,
                                        customName = "${app.appName.replace(" ", "_")}_${app.packageName}.apk"
                                    )
                                    driveBackups = driveManager.getBackupHistory()
                                    result.fold(
                                        onSuccess = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() },
                                        onFailure = { err -> Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show() }
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = "Guardar en Google Drive",
                                tint = GoldBright,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(2.dp))

                        MetallicButton(
                            onClick = { onShareApk(app) },
                            text = "Compartir",
                            icon = Icons.Default.Share,
                            isGold = true,
                            testTag = "share_apk_${app.packageName}"
                        )
                    }
                }
            }
        } else if (selectedTab == 1) {
            // Google Account Status & Quick Backup Indicator
            if (preferences != null) {
                item {
                    GoogleAuthStatusIndicator(
                        preferences = preferences,
                        onOpenAccountDialog = { onOpenGoogleAccountDialog?.invoke() },
                        onBackupCompleted = { driveBackups = driveManager.getBackupHistory() },
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }

            // Google Drive Backup Management Tab
            item {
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
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Almacenamiento en Google Drive",
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                            MetallicBadge(text = "API v3 REST", isGold = true)
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Respaldos binarios .apk sincronizados con tu almacenamiento de Google Drive. Puedes restaurar, compartir o gestionar tus ejecutables almacenados de forma segura.",
                            color = SilverText,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetallicButton(
                                onClick = {
                                    scope.launch {
                                        isBackingUpDrive = true
                                        val result = driveManager.saveAndShareApkToGoogleDrive()
                                        driveBackups = driveManager.getBackupHistory()
                                        isBackingUpDrive = false
                                        result.fold(
                                            onSuccess = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() },
                                            onFailure = { err -> Toast.makeText(context, err.message, Toast.LENGTH_SHORT).show() }
                                        )
                                    }
                                },
                                text = if (isBackingUpDrive) "Respaldando..." else "Respaldar Hyper A&O",
                                icon = Icons.Default.CloudUpload,
                                isGold = true,
                                enabled = !isBackingUpDrive,
                                modifier = Modifier.weight(1f)
                            )

                            MetallicButton(
                                onClick = {
                                    driveManager.openGoogleDriveAppOrWeb()
                                },
                                text = "Abrir Drive",
                                icon = Icons.Default.Launch,
                                isGold = false,
                                modifier = Modifier.weight(0.7f)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Archivos APK en Google Drive (${driveBackups.size}):",
                        color = GoldBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (driveBackups.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                driveManager.clearAllBackupHistory()
                                driveBackups = emptyList()
                                Toast.makeText(context, "Historial de respaldos limpiado", Toast.LENGTH_SHORT).show()
                            }
                        ) {
                            Icon(imageVector = Icons.Default.Delete, contentDescription = "Limpiar historial", tint = SilverPrimary)
                        }
                    }
                }
            }

            if (driveBackups.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = null,
                                tint = SilverPrimary,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Aún no has respaldado archivos APK en Google Drive.\nToca 'Respaldar Hyper A&O' o sube cualquier app instalada.",
                                color = SilverPrimary,
                                fontSize = 12.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(driveBackups, key = { it.id }) { item ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp)),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f))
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
                                    .background(GoldPrimary.copy(alpha = 0.2f))
                                    .border(1.dp, GoldBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.appName,
                                    color = SilverBright,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${item.fileName} • ${item.sizeMb} MB",
                                    color = GoldBright,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = "${item.dateFormatted} • ${item.status}",
                                    color = SilverPrimary,
                                    fontSize = 10.sp
                                )
                            }

                            IconButton(
                                onClick = {
                                    driveManager.openGoogleDriveAppOrWeb(item.driveUrl)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Launch,
                                    contentDescription = "Ver en Drive",
                                    tint = GoldBright,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    driveManager.deleteBackupRecord(item.id)
                                    driveBackups = driveManager.getBackupHistory()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar de lista",
                                    tint = CrimsonAlert,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Duplicate Media items
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Archivos duplicados encontrados:",
                        color = GoldBright,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(onClick = { refreshDuplicates() }) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "Recargar", tint = GoldBright)
                    }
                }
            }

            if (isScanningDuplicates) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = GoldBright)
                    }
                }
            } else if (duplicatesList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No se detectaron archivos duplicados en los directorios examinados.",
                            color = SilverPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                items(duplicatesList) { dup ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp)),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dup.name,
                                    color = SilverBright,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${dup.mediaType} • ${(dup.sizeBytes / 1024)} KB • ${dup.duplicateGroup}",
                                    color = SilverPrimary,
                                    fontSize = 10.sp
                                )
                            }
                            IconButton(
                                onClick = {
                                    val ok = onDeleteFile(dup.path)
                                    if (ok) {
                                        refreshDuplicates()
                                        Toast.makeText(context, "Archivo duplicado eliminado", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Eliminar duplicado",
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
