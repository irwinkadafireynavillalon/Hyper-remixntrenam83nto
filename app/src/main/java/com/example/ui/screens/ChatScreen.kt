package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.ActionType
import com.example.data.ChatMessage
import com.example.data.GeminiService
import com.example.data.MessageSender
import com.example.data.SecurityPreferences
import com.example.ui.components.GoogleAuthStatusIndicator
import com.example.ui.components.MetallicBadge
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
import com.example.ui.theme.SilverContainerDark
import com.example.ui.theme.SilverPrimary
import com.example.ui.theme.SilverText
import com.example.ui.theme.TranslucentGold
import java.io.ByteArrayOutputStream

@Composable
fun ChatScreen(
    messages: List<ChatMessage>,
    isLoading: Boolean,
    onSendMessage: (String, String?, String?, String, Boolean) -> Unit,
    onClearChat: () -> Unit,
    onTriggerAction: (ActionType) -> Unit,
    preferences: SecurityPreferences,
    onOpenGoogleAccountDialog: () -> Unit,
    geminiService: GeminiService? = null,
    onOpenVoiceDialog: (() -> Unit)? = null,
    onOpenImageStudio: ((String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val actualGeminiService = remember(geminiService, preferences.customGeminiApiKey, preferences.aiEngineMode) {
        geminiService ?: GeminiService(
            context = context,
            getApiKey = { preferences.customGeminiApiKey },
            preferences = preferences
        )
    }

    var showVoiceDialog by remember { mutableStateOf(false) }
    var showImageStudioDialog by remember { mutableStateOf(false) }
    var imageStudioBaseImage by remember { mutableStateOf<String?>(null) }

    var inputText by remember { mutableStateOf("") }
    var selectedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var selectedImageBase64 by remember { mutableStateOf<String?>(null) }
    var selectedVideoUri by remember { mutableStateOf<String?>(null) }
    var showClearDialog by remember { mutableStateOf(false) }

    val activeEngineMode = preferences.aiEngineMode
    var selectedModel by remember(activeEngineMode) {
        mutableStateOf(
            when (activeEngineMode) {
                "GEMMA3_OFFLINE" -> "gemma-3-ondevice"
                "GEMMA4_CLOUD_DRIVE" -> "gemma-4-cloud"
                else -> "custom-config-key"
            }
        )
    }
    var isHighThinking by remember { mutableStateOf(false) }

    fun handleTriggerAction(action: ActionType) {
        when (action) {
            ActionType.OPEN_VOICE_CONVERSATION -> {
                if (onOpenVoiceDialog != null) onOpenVoiceDialog() else showVoiceDialog = true
            }
            ActionType.OPEN_IMAGE_STUDIO -> {
                if (onOpenImageStudio != null) onOpenImageStudio(selectedImageBase64) else {
                    imageStudioBaseImage = selectedImageBase64
                    showImageStudioDialog = true
                }
            }
            else -> onTriggerAction(action)
        }
    }

    // Media picker launcher (Images)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    val source = ImageDecoder.createSource(context.contentResolver, uri)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                } else {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
                }

                val stream = ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.JPEG, 75, stream)
                val bytes = stream.toByteArray()
                selectedImageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                selectedImageBitmap = bitmap
            } catch (e: Exception) {
                Toast.makeText(context, "Error al procesar imagen: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Video picker launcher
    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedVideoUri = uri.toString()
            Toast.makeText(context, "Video seleccionado para análisis", Toast.LENGTH_SHORT).show()
        }
    }

    val isImeVisible = WindowInsets.isImeVisible

    LaunchedEffect(messages.size, isImeVisible) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.hyper_ao_crest),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(340.dp)
                .align(Alignment.Center)
                .alpha(0.06f)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Google Account Status Indicator & Quick-Action Backup APK to Drive (Hidden when typing)
            AnimatedVisibility(visible = !isImeVisible) {
                GoogleAuthStatusIndicator(
                    preferences = preferences,
                    onOpenAccountDialog = onOpenGoogleAccountDialog,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                    compact = true
                )
            }

            // Control bar: Model & Thinking mode status
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 3.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xB8141A26),
                border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenGoogleAccountDialog() }
                    ) {
                        Icon(
                            imageVector = when (preferences.aiEngineMode) {
                                "GEMMA3_OFFLINE" -> Icons.Default.AutoAwesome
                                "GEMMA4_CLOUD_DRIVE" -> Icons.Default.AutoAwesome
                                else -> Icons.Default.AutoAwesome
                            },
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (preferences.aiEngineMode) {
                                "GEMMA3_OFFLINE" -> if (isHighThinking) "Gemma 3 (500MB • Reflexión)" else "Gemma 3 (500MB Sin Datos)"
                                "GEMMA4_CLOUD_DRIVE" -> if (isHighThinking) "Gemma 4 (Cloud • Reflexión)" else "Gemma 4 (Cloud & Drive)"
                                else -> "Llaves Personalizadas"
                            },
                            color = GoldBright,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Pensamiento",
                            color = if (isHighThinking) GoldBright else SilverPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = isHighThinking,
                            onCheckedChange = { isHighThinking = it },
                            modifier = Modifier
                                .size(width = 38.dp, height = 24.dp)
                                .testTag("thinking_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GoldBright,
                                checkedTrackColor = GoldDark,
                                uncheckedThumbColor = SilverPrimary,
                                uncheckedTrackColor = ObsidianCard
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier
                                .size(28.dp)
                                .testTag("clear_chat_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Limpiar chat",
                                tint = SilverPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Message thread
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatBubbleItem(
                        message = msg,
                        onCopyText = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("Hyper A&O IA", msg.text)
                            clipboard.setPrimaryClip(clip)
                            Toast.makeText(context, "Texto copiado al portapapeles", Toast.LENGTH_SHORT).show()
                        },
                        onActionClicked = { action -> handleTriggerAction(action) },
                        onOpenGoogleAccount = onOpenGoogleAccountDialog,
                        onEditImage = { imgBase64 ->
                            imageStudioBaseImage = imgBase64
                            showImageStudioDialog = true
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(TranslucentGold)
                                    .border(BorderStroke(1.dp, GoldBorder), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        color = GoldBright,
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isHighThinking) "Géminis IA razonando con alta reflexión..." else "Géminis IA analizando...",
                                        color = GoldText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick suggestion chips (Hidden when typing)
            AnimatedVisibility(visible = !isImeVisible) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val suggestions = listOf(
                        "🎙️ Voz en Vivo" to ActionType.OPEN_VOICE_CONVERSATION,
                        "🎨 Crear / Editar Imagen" to ActionType.OPEN_IMAGE_STUDIO,
                        "💻 Hyper Studio & Código" to ActionType.OPEN_STUDIO_ENGINE,
                        "⚡ Autocorregir y Reparar" to ActionType.RUN_AUTO_CORRECTION,
                        "🛡️ Análisis Profundo" to ActionType.DEEP_FORCED_SECURITY_SCAN,
                        "🛡️ Auditar Permisos" to ActionType.OPEN_SECURITY_AUDIT,
                        "⚙️ Permisos del Sistema" to ActionType.MANAGE_APP_PERMISSIONS,
                        "🌐 Configurar DNS AdGuard" to ActionType.OPEN_ADGUARD_DNS,
                        "⚡ Vincular Shizuku / ADB" to ActionType.OPEN_SHIZUKU,
                        "📦 Extraer APK a Drive" to ActionType.SAVE_APK_GOOGLE_DRIVE,
                        "🔍 Escanear Localhost" to ActionType.SCAN_LOCALHOST_PORTS,
                        "💳 Blindar Billetera NFC" to ActionType.OPEN_NFC_WALLET,
                        "🔒 Bloquear Sensores" to ActionType.OPEN_PRIVACY_SENSORS,
                        "🧹 Limpiar Duplicados" to ActionType.SCAN_DUPLICATES,
                        "📞 Desvío MMI (*#21#)" to ActionType.CHECK_CALL_DIVERT,
                        "🗝️ Bóveda y Menú Secreto" to ActionType.OPEN_SECRET_VAULT
                    )

                    items(suggestions) { (title, action) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xA618202E))
                                .border(BorderStroke(1.dp, GoldBorder.copy(alpha = 0.5f)), RoundedCornerShape(12.dp))
                                .clickable {
                                    if (action == ActionType.OPEN_VOICE_CONVERSATION || action == ActionType.OPEN_IMAGE_STUDIO) {
                                        handleTriggerAction(action)
                                    } else {
                                        onSendMessage(
                                            "Ejecutar diagnóstico y asistencia para: $title",
                                            null,
                                            null,
                                            if (isHighThinking) "gemma-reflection" else selectedModel,
                                            isHighThinking
                                        )
                                        handleTriggerAction(action)
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = title,
                                color = GoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Image attachment preview
            AnimatedVisibility(visible = selectedImageBitmap != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    selectedImageBitmap?.let { bmp ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianCard)
                                .border(BorderStroke(1.dp, GoldBorder), RoundedCornerShape(10.dp))
                                .padding(6.dp)
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Imagen adjunta",
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Imagen adjunta para análisis con Géminis IA",
                                color = SilverText,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = {
                                selectedImageBitmap = null
                                selectedImageBase64 = null
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Quitar imagen",
                                    tint = GoldBright,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Video attachment preview
            AnimatedVisibility(visible = selectedVideoUri != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianCard)
                            .border(BorderStroke(1.dp, GoldBorder), RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Video adjunto para análisis multimodal",
                            color = SilverText,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { selectedVideoUri = null }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Quitar video",
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Bottom Input Bar - Compact, sleek & clear gold/silver
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xD8121724),
                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Attachment button (compact)
                    IconButton(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("attach_image_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = "Adjuntar imagen",
                            tint = GoldBright,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Image Studio button (compact)
                    IconButton(
                        onClick = {
                            imageStudioBaseImage = selectedImageBase64
                            showImageStudioDialog = true
                        },
                        modifier = Modifier
                            .size(30.dp)
                            .testTag("open_image_studio_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Estudio visual IA",
                            tint = GoldBright,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = "Escribe un mensaje o diagnóstico...",
                                color = SilverPrimary.copy(alpha = 0.65f),
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = SilverBright,
                            unfocusedTextColor = SilverBright
                        ),
                        maxLines = 3
                    )

                    // Live Voice button (compact)
                    IconButton(
                        onClick = {
                            if (onOpenVoiceDialog != null) onOpenVoiceDialog() else showVoiceDialog = true
                        },
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(GoldDark.copy(alpha = 0.35f), CircleShape)
                            .border(BorderStroke(1.dp, GoldBorder), CircleShape)
                            .testTag("open_voice_conversation_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Voz en vivo",
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Send button (compact & radiant)
                    IconButton(
                        onClick = {
                            if (inputText.isNotBlank() || selectedImageBase64 != null || selectedVideoUri != null) {
                                val text = inputText.trim()
                                val img = selectedImageBase64
                                val vid = selectedVideoUri
                                inputText = ""
                                selectedImageBitmap = null
                                selectedImageBase64 = null
                                selectedVideoUri = null
                                onSendMessage(
                                    text.ifBlank { "Analiza este archivo multimedia adjunto detalladamente." },
                                    img,
                                    vid,
                                    if (isHighThinking) "gemma-reflection" else selectedModel,
                                    isHighThinking
                                )
                            }
                        },
                        enabled = !isLoading && (inputText.isNotBlank() || selectedImageBase64 != null || selectedVideoUri != null),
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (!isLoading && (inputText.isNotBlank() || selectedImageBase64 != null || selectedVideoUri != null))
                                    Brush.horizontalGradient(listOf(GoldBright, GoldPrimary))
                                else
                                    Brush.horizontalGradient(listOf(SilverPrimary.copy(alpha = 0.35f), SilverBorder.copy(alpha = 0.25f))),
                                CircleShape
                            )
                            .testTag("send_msg_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Enviar mensaje",
                            tint = ObsidianDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = {
                Text(text = "Limpiar Historial de Chat", color = GoldBright, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    text = "¿Deseas borrar los mensajes de la conversación actual? Esta acción no se puede deshacer.",
                    color = SilverText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearChat()
                        showClearDialog = false
                    }
                ) {
                    Text("Borrar Todo", color = GoldBright, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancelar", color = SilverPrimary)
                }
            },
            containerColor = ObsidianCard,
            shape = RoundedCornerShape(16.dp)
        )
    }

    if (showVoiceDialog) {
        LiveVoiceConversationDialog(
            geminiService = actualGeminiService,
            chatHistory = messages,
            onAddVoiceTurn = { userText, replyText, action ->
                onSendMessage(userText, null, null, "gemini-3.8-live", false)
                action?.let { handleTriggerAction(it) }
            },
            onDismiss = { showVoiceDialog = false }
        )
    }

    if (showImageStudioDialog) {
        ImageStudioDialog(
            geminiService = actualGeminiService,
            initialBaseImageBase64 = imageStudioBaseImage,
            onSendImageToChat = { prompt, imgBase64 ->
                onSendMessage(prompt, imgBase64, null, "gemini-3.1-flash-image-preview", false)
            },
            onDismiss = {
                showImageStudioDialog = false
                imageStudioBaseImage = null
            }
        )
    }
}

@Composable
fun ChatBubbleItem(
    message: ChatMessage,
    onCopyText: () -> Unit,
    onActionClicked: (ActionType) -> Unit,
    onOpenGoogleAccount: () -> Unit,
    onEditImage: ((String) -> Unit)? = null
) {
    val isUser = message.sender == MessageSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            if (!isUser) {
                MetallicBadge(text = "GÉMINIS IA", isGold = true)
                if (message.isHighThinking) {
                    Spacer(modifier = Modifier.width(6.dp))
                    MetallicBadge(text = "ALTA REFLEXIÓN", isGold = false)
                }
                if (message.autoExecutedAction != null) {
                    Spacer(modifier = Modifier.width(6.dp))
                    MetallicBadge(text = "ACCIÓN EJECUTADA", isGold = true)
                }
            } else {
                MetallicBadge(text = "USUARIO", isGold = false)
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                ),
            color = if (isUser) SilverContainerDark else GoldContainerDark,
            border = BorderStroke(1.dp, if (isUser) SilverBorder else GoldBorder)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Attached image thumbnail
                if (!message.imageBase64.isNullOrBlank()) {
                    val bitmap = remember(message.imageBase64) {
                        try {
                            val decoded = Base64.decode(message.imageBase64, Base64.NO_WRAP)
                            android.graphics.BitmapFactory.decodeByteArray(decoded, 0, decoded.size)
                        } catch (_: Exception) {
                            null
                        }
                    }
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Imagen analizada",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        if (onEditImage != null && message.imageBase64 != null) {
                            Surface(
                                modifier = Modifier
                                    .clickable { onEditImage(message.imageBase64) },
                                shape = RoundedCornerShape(8.dp),
                                color = GoldDark.copy(alpha = 0.45f),
                                border = BorderStroke(1.dp, GoldBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Editar con Géminis IA (gemini-3.1-flash)",
                                        color = GoldBright,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                // Attached video badge
                if (!message.videoUri.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp)),
                        color = Color.Black.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayCircleOutline,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Video Analizado por Géminis IA",
                                color = GoldBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Message Text
                Text(
                    text = message.text,
                    color = if (isUser) SilverBright else GoldText,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                // Quick Account Action Button if message mentions account or authentication issue
                if (!isUser && (message.text.contains("Cuenta") || message.text.contains("Clave") || message.text.contains("Autenticación") || message.text.contains("contingencia"))) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenGoogleAccount() },
                        shape = RoundedCornerShape(8.dp),
                        color = GoldDark.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, GoldBright)
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Configuración de Motores de IA (Gemma 4 & 3)",
                                color = GoldBright,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Quick Actions if present in message
                if (message.quickActions.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        message.quickActions.forEach { qa ->
                            Surface(
                                modifier = Modifier.clickable { onActionClicked(qa.actionType) },
                                shape = RoundedCornerShape(8.dp),
                                color = ObsidianDark,
                                border = BorderStroke(1.dp, GoldBorder.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = qa.title,
                                    color = GoldBright,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCopyText,
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copiar texto",
                            tint = if (isUser) SilverPrimary else GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
