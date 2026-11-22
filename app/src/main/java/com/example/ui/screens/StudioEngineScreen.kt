package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AutoCorrectionReport
import com.example.data.StudioEngineManager
import com.example.data.StudioFeatureItem
import com.example.data.UiCustomizationConfig
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainerDark
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianDark
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import kotlinx.coroutines.launch

@Composable
fun StudioEngineScreen(
    studioManager: StudioEngineManager,
    onConsultGeminiForCustomization: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "⚡ Autocorrección",
        "🎨 Editor Interfaz",
        "🧩 Inyector Funciones",
        "💻 Terminal Studio",
        "💡 Sugerencias"
    )

    // State for Auto-Correction
    var isRunningCorrection by remember { mutableStateOf(false) }
    var correctionReport by remember { mutableStateOf<AutoCorrectionReport?>(null) }

    // State for Features
    var featuresList by remember { mutableStateOf(studioManager.getAvailableFeatures()) }

    // State for UI Config
    var uiConfig by remember { mutableStateOf(studioManager.getUiConfig()) }

    // State for Studio Terminal
    var terminalInput by remember { mutableStateOf("") }
    val terminalLogs = remember {
        mutableStateListOf(
            "Hyper Studio Engine v2.0 inicializado.",
            "Conexión con Android Studio & Google AI Studio sincronizada.",
            "Escribe 'help' o una instrucción técnica para modificar la aplicación."
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Studio Engine Header Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            shape = RoundedCornerShape(14.dp),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary.copy(alpha = 0.2f))
                            .border(1.dp, GoldBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Handyman,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "HYPER STUDIO & AUTOCORRECCIÓN",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Motor de edición, auto-reparación y extensiones",
                            color = SilverPrimary,
                            fontSize = 11.sp
                        )
                    }
                }
                MetallicBadge(text = "STUDIO ACTIVO", isGold = true)
            }
        }

        // Navigation Tabs
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ObsidianDark,
            contentColor = GoldBright,
            edgePadding = 12.dp,
            divider = { HorizontalDivider(color = GoldBorder.copy(alpha = 0.3f)) }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            color = if (selectedTab == index) GoldBright else SilverPrimary,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                )
            }
        }

        // Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                0 -> AutoCorrectionTab(
                    isRunning = isRunningCorrection,
                    report = correctionReport,
                    onRunCorrection = {
                        scope.launch {
                            isRunningCorrection = true
                            val rep = studioManager.runAutoCorrection()
                            isRunningCorrection = false
                            correctionReport = rep
                            Toast.makeText(context, "Autocorrección ejecutada con éxito", Toast.LENGTH_SHORT).show()
                        }
                    }
                )
                1 -> UiEditorTab(
                    config = uiConfig,
                    onConfigChanged = { newConfig ->
                        uiConfig = newConfig
                        studioManager.saveUiConfig(newConfig)
                        Toast.makeText(context, "Configuración de interfaz actualizada", Toast.LENGTH_SHORT).show()
                    },
                    onConsultAi = {
                        onConsultGeminiForCustomization("Por favor analiza la interfaz de Hyper A&O y genera una propuesta de estilo y disposición de componentes de alta fidelidad.")
                    }
                )
                2 -> FeatureInjectorTab(
                    features = featuresList,
                    onToggleFeature = { featureId, enabled ->
                        studioManager.setFeatureEnabled(featureId, enabled)
                        featuresList = studioManager.getAvailableFeatures()
                        Toast.makeText(context, "Módulo ${if (enabled) "activado" else "desactivado"}", Toast.LENGTH_SHORT).show()
                    },
                    onAskAiForFeature = { featName ->
                        onConsultGeminiForCustomization("Explícame la arquitectura técnica y cómo implementar mejoras en el módulo: $featName")
                    }
                )
                3 -> StudioTerminalTab(
                    logs = terminalLogs,
                    input = terminalInput,
                    onInputChange = { terminalInput = it },
                    onSendCommand = { cmd ->
                        if (cmd.isNotBlank()) {
                            terminalLogs.add("> $cmd")
                            val response = studioManager.executeTerminalCommand(cmd)
                            terminalLogs.add(response)
                            terminalInput = ""
                        }
                    },
                    onClear = { terminalLogs.clear() }
                )
                4 -> SuggestionsTab(
                    suggestions = studioManager.getSuggestedImprovements(),
                    onApplySuggestion = { sug ->
                        onConsultGeminiForCustomization("Quiero aplicar la siguiente mejora en Hyper A&O sin sacrificar funciones: $sug")
                    }
                )
            }
        }
    }
}

@Composable
fun AutoCorrectionTab(
    isRunning: Boolean,
    report: AutoCorrectionReport?,
    onRunCorrection: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Autocorrección y Auto-Sanación",
                                color = GoldBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                        if (isRunning) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = GoldBright,
                                strokeWidth = 2.dp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "El motor de auto-reparación analiza en tiempo real la integridad de buffers, servicios huérfanos, túneles DNS, sockets y formateo de API para corregir anomalías sin reiniciar la app.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    MetallicButton(
                        onClick = onRunCorrection,
                        text = if (isRunning) "Ejecutando Autocorrección..." else "Ejecutar Autocorrección de Errores",
                        icon = Icons.Default.Refresh,
                        isGold = true,
                        enabled = !isRunning,
                        modifier = Modifier.fillMaxWidth().testTag("btn_run_autocorrection")
                    )
                }
            }
        }

        if (report != null) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF142416),
                    border = BorderStroke(1.dp, Color(0xFF4CAF50))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF81C784),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Diagnóstico y Reparación Completados",
                                color = Color(0xFFE8F5E9),
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = report.systemStatusSummary,
                            color = Color(0xFFC8E6C9),
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Componentes validados: ${report.totalFixed}/${report.totalIssuesFound} • Memoria buffer reestructurada: ${report.memoryFreedBytes / 1024} KB",
                            color = Color(0xFFA5D6A7),
                            fontSize = 11.sp
                        )
                    }
                }
            }

            items(report.items, key = { it.id }) { item ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.component,
                                color = SilverBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = item.detail,
                                color = SilverPrimary,
                                fontSize = 11.sp
                            )
                        }
                        MetallicBadge(text = "OK", isGold = true)
                    }
                }
            }
        }
    }
}

@Composable
fun UiEditorTab(
    config: UiCustomizationConfig,
    onConfigChanged: (UiCustomizationConfig) -> Unit,
    onConsultAi: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.ColorLens,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Personalización de Interfaz en Vivo",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Edita la paleta metálica, efectos visuales y visibilidad de los módulos en el menú de Hyper A&O sin necesidad de recompilar.",
                        color = SilverText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Módulos Visibles en la Aplicación",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    UiToggleRow(
                        title = "Módulo Hardware y Sensores",
                        subtitle = "Control de cámara, micrófono y antenas",
                        checked = config.showHardwareModule,
                        onCheckedChange = { onConfigChanged(config.copy(showHardwareModule = it)) }
                    )
                    HorizontalDivider(color = SilverBorder.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 8.dp))

                    UiToggleRow(
                        title = "Módulo Localhost y Limpieza",
                        subtitle = "Escaneo de puertos y duplicados",
                        checked = config.showLocalhostModule,
                        onCheckedChange = { onConfigChanged(config.copy(showLocalhostModule = it)) }
                    )
                    HorizontalDivider(color = SilverBorder.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 8.dp))

                    UiToggleRow(
                        title = "Módulo Gestor de APKs",
                        subtitle = "Extracción y compartición segura",
                        checked = config.showApkModule,
                        onCheckedChange = { onConfigChanged(config.copy(showApkModule = it)) }
                    )
                    HorizontalDivider(color = SilverBorder.copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 8.dp))

                    UiToggleRow(
                        title = "Acceso a Menú Secreto",
                        subtitle = "Bóveda cifrada (*#007#*)",
                        checked = config.showSecretMenu,
                        onCheckedChange = { onConfigChanged(config.copy(showSecretMenu = it)) }
                    )
                }
            }
        }

        item {
            MetallicButton(
                onClick = onConsultAi,
                text = "Consultar a Géminis IA para Mejorar la Interfaz",
                icon = Icons.Default.AutoAwesome,
                isGold = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun UiToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, color = SilverBright, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(text = subtitle, color = SilverPrimary, fontSize = 11.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = GoldBright,
                checkedTrackColor = GoldDark,
                uncheckedThumbColor = SilverPrimary,
                uncheckedTrackColor = ObsidianCard
            )
        )
    }
}

@Composable
fun FeatureInjectorTab(
    features: List<StudioFeatureItem>,
    onToggleFeature: (String, Boolean) -> Unit,
    onAskAiForFeature: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            MetallicCard(isGold = true) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Extension,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Inyector de Funciones y Centinelas",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Activa módulos de ciberseguridad defensiva y protocolos de detección avanzada en tiempo real.",
                        color = SilverText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        items(features, key = { it.id }) { feat ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, if (feat.isEnabled) GoldBorder else SilverBorder.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = feat.name,
                                color = if (feat.isEnabled) GoldBright else SilverBright,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Categoría: ${feat.category}",
                                color = GoldDark,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Switch(
                            checked = feat.isEnabled,
                            onCheckedChange = { onToggleFeature(feat.id, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GoldBright,
                                checkedTrackColor = GoldDark,
                                uncheckedThumbColor = SilverPrimary,
                                uncheckedTrackColor = ObsidianCard
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = feat.description,
                        color = SilverText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onAskAiForFeature(feat.name) },
                            color = GoldDark.copy(alpha = 0.3f),
                            border = BorderStroke(1.dp, GoldBorder)
                        ) {
                            Text(
                                text = "Analizar con Géminis IA",
                                color = GoldBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudioTerminalTab(
    logs: List<String>,
    input: String,
    onInputChange: (String) -> Unit,
    onSendCommand: (String) -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp)
    ) {
        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0D0D12),
            border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f))
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(logs) { log ->
                    Text(
                        text = log,
                        color = if (log.startsWith(">")) GoldBright else if (log.startsWith("⚡") || log.startsWith("🎨")) Color(0xFF81D4FA) else SilverBright,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                placeholder = { Text("Escribe 'help' o comando...", color = SilverPrimary, fontSize = 11.sp) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("terminal_input"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldBorder,
                    unfocusedBorderColor = SilverBorder,
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = { onSendCommand(input) },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GoldDark)
                    .border(1.dp, GoldBright, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar comando",
                    tint = GoldBright,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SuggestionsTab(
    suggestions: List<String>,
    onApplySuggestion: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            MetallicCard(isGold = true) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sugerencias de Mejora Continua",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Propuestas de enriquecimiento técnico y seguridad para optimizar sin reducir funciones ni comprometer la suite.",
                        color = SilverText,
                        fontSize = 11.sp
                    )
                }
            }
        }

        items(suggestions) { sug ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onApplySuggestion(sug) },
                shape = RoundedCornerShape(10.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.7f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = sug,
                        color = SilverBright,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
