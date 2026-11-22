package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.MetallicButton
import com.example.ui.components.MetallicCard
import com.example.ui.components.MetallicOutlinedButton
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SilverBorder
import com.example.ui.theme.SilverBright
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText

@Composable
fun LockScreen(
    onAuthenticateBiometrics: () -> Unit,
    onVerifyMasterCode: (String) -> Boolean,
    onUnlocked: () -> Unit
) {
    var inputCode by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        MetallicCard(isGold = true) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hyper_ao_crest),
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(2.dp, GoldBright), CircleShape)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "HYPER A&Ω BLOQUEADO",
                    color = GoldBright,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    letterSpacing = 1.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Se requiere verificación biométrica (huella, patrón, PIN o código maestro) para acceder al sistema.",
                    color = SilverText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                MetallicButton(
                    onClick = onAuthenticateBiometrics,
                    text = "Desbloquear con Huella / PIN",
                    icon = Icons.Default.Fingerprint,
                    isGold = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "O ingresa código de seguridad:",
                    color = SilverPrimary,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = inputCode,
                    onValueChange = {
                        inputCode = it
                        hasError = false
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    placeholder = { Text("Código maestro", color = SilverPrimary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldBorder,
                        unfocusedBorderColor = SilverBorder,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                    )
                )

                if (hasError) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Código incorrecto", color = CrimsonAlert, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                MetallicOutlinedButton(
                    onClick = {
                        if (onVerifyMasterCode(inputCode)) {
                            onUnlocked()
                        } else {
                            hasError = true
                        }
                    },
                    text = "Verificar Código",
                    icon = Icons.Default.Lock,
                    isGold = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
