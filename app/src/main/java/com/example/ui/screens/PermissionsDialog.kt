package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MetallicButton
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText

@Composable
fun PermissionsDialog(
    onGrantPermissions: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { /* Require action */ },
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.hyper_ao_crest),
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(1.dp, GoldBright), CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Bienvenido a Hyper A&O",
                        color = GoldBright,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "Permisos de Seguridad Requeridos",
                        color = SilverPrimary,
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            Column {
                Text(
                    text = "Para activar el escudo de protección y las capacidades de auditoría de Géminis IA, la aplicación necesita los siguientes accesos:",
                    color = SilverText,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
                Spacer(modifier = Modifier.height(14.dp))

                PermissionRowItem(
                    icon = Icons.Default.Notifications,
                    title = "Notificaciones de Seguridad",
                    desc = "Alertas inmediatas sobre posibles riesgos, desvíos o interferencias."
                )
                Spacer(modifier = Modifier.height(10.dp))
                PermissionRowItem(
                    icon = Icons.Default.PhotoLibrary,
                    title = "Imágenes y Multimedia",
                    desc = "Permite enviar capturas de pantalla y fotos para análisis con Géminis IA."
                )
                Spacer(modifier = Modifier.height(10.dp))
                PermissionRowItem(
                    icon = Icons.Default.Fingerprint,
                    title = "Protección Biométrica",
                    desc = "Bloqueo de seguridad con huella o PIN para la bóveda secreta."
                )
            }
        },
        confirmButton = {
            MetallicButton(
                onClick = onGrantPermissions,
                text = "Conceder y Continuar",
                icon = Icons.Default.Shield,
                isGold = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        containerColor = ObsidianCard,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun PermissionRowItem(icon: ImageVector, title: String, desc: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldBright,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, color = SilverBright, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(text = desc, color = SilverPrimary, fontSize = 10.sp, lineHeight = 14.sp)
            }
        }
    }
}
