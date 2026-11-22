package com.example.ui.screens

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
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.MetallicBadge
import com.example.ui.components.MetallicCard
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText

@Composable
fun HelpScreen(modifier: Modifier = Modifier) {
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
                            imageVector = Icons.Default.HelpOutline,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GUÍA DE USO HYPER A&O",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Hyper A&O integra un asistente Géminis IA de vanguardia con herramientas reales de seguridad móvil, auditoría de permisos, blindaje DNS AdGuard y gestión de paquetes APK.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Suggestions Card
        item {
            MetallicCard(isGold = false) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sugerencias de Mejora Continua",
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "• Mantén activo el DNS Privado AdGuard (dns.adguard-dns.com) para bloqueo total de rastreadores sin consumo de batería.\n" +
                               "• Ejecuta auditorías periódicas de permisos en 'Auditor de Seguridad' para revocar acceso a SMS y cámara a apps innecesarias.\n" +
                               "• Utiliza la consulta MMI (*#21#) periódicamente para detectar si tu operadora o un tercero activó desvío de llamadas no autorizado.\n" +
                               "• Si requieres alta precisión en respuestas técnicas complejas, activa el interruptor 'Pensamiento' en la pantalla de chat.",
                        color = SilverText,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        // Step by step tutorials
        item {
            TutorialItem(
                stepNumber = "1",
                title = "Vinculación con Shizuku",
                description = "1. Activa Opciones de Desarrollador en tu teléfono (pulsa 7 veces el Número de Compilación en Ajustes > Acerca del teléfono).\n2. En Opciones de Desarrollador, activa 'Depuración por Wi-Fi' (Depuración inalámbrica).\n3. Abre Shizuku y presiona 'Vincular'. Introduce el código de 6 dígitos.\n4. Inicia el servicio Shizuku para otorgar capacidades de administración a nivel sistema."
            )
        }

        item {
            TutorialItem(
                stepNumber = "2",
                title = "Compartir Aplicaciones en APK",
                description = "Ve a la pestaña 'Gestor APK', busca cualquier aplicación instalada en tu terminal y pulsa 'Compartir APK'. El sistema extraerá el archivo limpio directamente desde el almacenamiento y abrirá el menú para enviarlo por Bluetooth, WhatsApp, Telegram, Gmail o Drive."
            )
        }

        item {
            TutorialItem(
                stepNumber = "3",
                title = "Bóveda Secreta (*#007#*)",
                description = "Para acceder a los códigos MMI y funciones de purga de emergencia, ve a 'Menú Secreto' e ingresa tu código de acceso. Puedes cambiar este código en cualquier momento o activar el bloqueo biométrico."
            )
        }

        item {
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun TutorialItem(
    stepNumber: String,
    title: String,
    description: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MetallicBadge(text = "GUÍA $stepNumber", isGold = true)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    color = SilverBright,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                color = SilverText,
                fontSize = 12.sp,
                lineHeight = 17.sp
            )
        }
    }
}
