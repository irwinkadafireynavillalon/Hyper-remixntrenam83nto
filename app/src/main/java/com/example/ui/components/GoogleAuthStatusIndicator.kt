package com.example.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GoogleDriveManager
import com.example.data.SecurityPreferences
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
import com.example.ui.theme.TranslucentGold
import kotlinx.coroutines.launch

/**
 * Reusable Status Indicator component that displays:
 * 1. Current Google Account authentication & OAuth sync state.
 * 2. Dedicated quick-action button for "Backup APK to Drive".
 * 3. Immediate feedback and direct navigation to Account management dialog.
 */
@Composable
fun GoogleAuthStatusIndicator(
    preferences: SecurityPreferences,
    modifier: Modifier = Modifier,
    onOpenAccountDialog: () -> Unit,
    onBackupCompleted: (() -> Unit)? = null,
    compact: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val driveManager = remember { GoogleDriveManager(context) }

    val isGoogleLinked = preferences.isGoogleAccountLinked
    val googleEmail = preferences.googleAccountEmail
    val hasApiKey = preferences.customGeminiApiKey.isNotBlank()

    var isBackingUp by remember { mutableStateOf(false) }
    var lastBackupStatus by remember { mutableStateOf<String?>(null) }

    fun triggerQuickDriveBackup() {
        if (isBackingUp) return
        isBackingUp = true
        scope.launch {
            try {
                Toast.makeText(context, "Iniciando respaldo de APK a Google Drive...", Toast.LENGTH_SHORT).show()
                val result = driveManager.saveAndShareApkToGoogleDrive(
                    targetPackage = context.packageName,
                    customName = "Hyper_A_O_Suite_Security.apk"
                )
                if (result.isSuccess) {
                    lastBackupStatus = "¡APK respaldado con éxito en Google Drive!"
                    Toast.makeText(context, "✅ APK de Hyper A&O guardado en Google Drive", Toast.LENGTH_LONG).show()
                    onBackupCompleted?.invoke()
                } else {
                    val err = result.exceptionOrNull()?.message ?: "Error desconocido"
                    lastBackupStatus = "Error en respaldo: $err"
                    Toast.makeText(context, "⚠️ Error al respaldar en Drive: $err", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                lastBackupStatus = "Excepción: ${e.message}"
                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isBackingUp = false
            }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("google_auth_status_indicator"),
        shape = RoundedCornerShape(14.dp),
        color = if (isGoogleLinked) ObsidianCard else ObsidianCard.copy(alpha = 0.95f),
        border = BorderStroke(
            1.dp,
            if (isGoogleLinked) GoldBorder.copy(alpha = 0.7f) else SilverBorder.copy(alpha = 0.4f)
        ),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            if (isGoogleLinked) GoldPrimary.copy(alpha = 0.08f) else SilverPrimary.copy(alpha = 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // Header Row: User Identity & Connection Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAccountDialog() },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Avatar / Icon
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isGoogleLinked) Brush.linearGradient(listOf(GoldBright, GoldDark))
                                else Brush.linearGradient(listOf(SilverBright, SilverBorder))
                            )
                            .border(1.dp, if (isGoogleLinked) GoldBright else SilverBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isGoogleLinked && googleEmail.isNotBlank()) {
                            Text(
                                text = googleEmail.first().uppercase(),
                                color = ObsidianDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Google Account",
                                tint = ObsidianDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isGoogleLinked) "Cuenta Google Activa" else "Cuenta Google Desconectada",
                                color = if (isGoogleLinked) GoldBright else SilverBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            if (isGoogleLinked) {
                                Icon(
                                    imageVector = Icons.Default.CloudDone,
                                    contentDescription = "Cloud Sincronizado",
                                    tint = GoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isGoogleLinked && googleEmail.isNotBlank()) googleEmail else "Toca para vincular y sincronizar Drive / IA",
                            color = if (isGoogleLinked) SilverBright else SilverText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Authentication Status Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (isGoogleLinked) TranslucentGold else SilverBorder.copy(alpha = 0.2f))
                        .border(
                            BorderStroke(1.dp, if (isGoogleLinked) GoldBorder else SilverBorder.copy(alpha = 0.5f)),
                            RoundedCornerShape(50)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = if (isGoogleLinked) "Autenticado" else "Sin Vincular",
                        color = if (isGoogleLinked) GoldBright else SilverBright,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!compact) {
                Spacer(modifier = Modifier.height(8.dp))

                // Feature details / Subtext row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = null,
                            tint = GoldPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (preferences.aiEngineMode) {
                                "GEMMA3_OFFLINE" -> "IA: Gemma 3 On-Device (500 MB Sin Datos)"
                                "GEMMA4_CLOUD_DRIVE" -> "IA: Gemma 4 (Cloud Console & Drive)"
                                else -> "IA: Llaves de Configuración"
                            },
                            color = GoldBright,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Drive: drive.file",
                            color = GoldText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick-Action Button: "Backup APK to Drive"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { triggerQuickDriveBackup() },
                    enabled = !isBackingUp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        disabledContainerColor = Color.DarkGray
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .testTag("quick_backup_drive_button")
                        .background(
                            Brush.horizontalGradient(
                                if (isGoogleLinked) listOf(GoldBright, GoldPrimary, GoldDark)
                                else listOf(SilverBright, SilverPrimary, SilverBorder)
                            ),
                            RoundedCornerShape(10.dp)
                        )
                ) {
                    if (isBackingUp) {
                        CircularProgressIndicator(
                            color = ObsidianDark,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Respaldando APK...",
                            color = ObsidianDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = "Backup APK",
                            tint = ObsidianDark,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Respaldar APK a Drive",
                            color = ObsidianDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }

                // Quick Action to open Google Drive App or Account Dialog
                OutlinedButton(
                    onClick = {
                        driveManager.openGoogleDriveAppOrWeb()
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, GoldBorder),
                    modifier = Modifier
                        .height(38.dp)
                        .testTag("open_drive_quick_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = "Abrir Drive",
                        tint = GoldBright,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Drive",
                        color = GoldBright,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }

            AnimatedVisibility(
                visible = lastBackupStatus != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                lastBackupStatus?.let { status ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = status,
                        color = if (status.startsWith("¡") || status.startsWith("✅")) GoldBright else SilverBright,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    )
                }
            }
        }
    }
}
