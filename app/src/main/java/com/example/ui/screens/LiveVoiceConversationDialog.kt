package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.ActionType
import com.example.data.ChatMessage
import com.example.data.GeminiService
import com.example.data.MessageSender
import com.example.ui.components.MetallicBadge
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldBright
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
import kotlinx.coroutines.launch
import java.util.Locale

enum class VoiceState {
    IDLE,
    LISTENING,
    PROCESSING,
    SPEAKING
}

@Composable
fun LiveVoiceConversationDialog(
    geminiService: GeminiService,
    chatHistory: List<ChatMessage>,
    onAddVoiceTurn: (userText: String, replyText: String, action: ActionType?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var voiceState by remember { mutableStateOf(VoiceState.IDLE) }
    var currentTranscript by remember { mutableStateOf("") }
    var lastReplyText by remember { mutableStateOf("") }
    var isContinuousMode by remember { mutableStateOf(true) }
    var rmsRmsLevel by remember { mutableFloatStateOf(0f) }

    // Text To Speech
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    var isTtsReady by remember { mutableStateOf(false) }

    // Pulsing circle animation
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(voiceState) {
        if (voiceState == VoiceState.LISTENING || voiceState == VoiceState.SPEAKING) {
            pulseScale.animateTo(
                targetValue = 1.25f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
        } else {
            pulseScale.snapTo(1f)
        }
    }

    // Initialize TTS
    DisposableEffect(Unit) {
        var tts: TextToSpeech? = null
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.forLanguageTag("es-ES")
                isTtsReady = true
            }
        }
        ttsEngine = tts

        onDispose {
            tts?.stop()
            tts?.shutdown()
        }
    }

    // SpeechRecognizer
    var speechRecognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }

    fun speakResponse(text: String, onFinished: () -> Unit = {}) {
        if (ttsEngine != null && isTtsReady) {
            voiceState = VoiceState.SPEAKING
            ttsEngine?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    scope.launch {
                        onFinished()
                    }
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    scope.launch {
                        onFinished()
                    }
                }
            })
            val params = Bundle()
            ttsEngine?.speak(text, TextToSpeech.QUEUE_FLUSH, params, "gemini_voice_utterance")
        } else {
            onFinished()
        }
    }

    fun stopSpeaking() {
        ttsEngine?.stop()
        if (voiceState == VoiceState.SPEAKING) {
            voiceState = VoiceState.IDLE
        }
    }

    fun startListeningInternal() {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Toast.makeText(context, "Reconocimiento de voz no disponible en este dispositivo", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            speechRecognizer = recognizer

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    voiceState = VoiceState.LISTENING
                    currentTranscript = ""
                }

                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    rmsRmsLevel = (rmsdB.coerceIn(0f, 10f) / 10f)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    voiceState = VoiceState.PROCESSING
                }

                override fun onError(error: Int) {
                    rmsRmsLevel = 0f
                    if (voiceState == VoiceState.LISTENING) {
                        voiceState = VoiceState.IDLE
                    }
                }

                override fun onResults(results: Bundle?) {
                    rmsRmsLevel = 0f
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spokenText = matches?.firstOrNull()?.trim() ?: ""

                    if (spokenText.isNotBlank()) {
                        currentTranscript = spokenText
                        voiceState = VoiceState.PROCESSING

                        scope.launch {
                            val result = geminiService.sendVoiceLiveMessage(chatHistory, spokenText)
                            result.onSuccess { voiceRes ->
                                lastReplyText = voiceRes.replyText
                                onAddVoiceTurn(spokenText, voiceRes.replyText, voiceRes.autoAction)
                                speakResponse(voiceRes.replyText) {
                                    if (isContinuousMode) {
                                        startListeningInternal()
                                    } else {
                                        voiceState = VoiceState.IDLE
                                    }
                                }
                            }.onFailure { err ->
                                val fallback = "Disculpa, hubo un retraso de conexión. ¿Puedes repetir tu instrucción?"
                                lastReplyText = fallback
                                speakResponse(fallback) {
                                    voiceState = VoiceState.IDLE
                                }
                            }
                        }
                    } else {
                        voiceState = VoiceState.IDLE
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partialMatches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val partialText = partialMatches?.firstOrNull()
                    if (!partialText.isNullOrBlank()) {
                        currentTranscript = partialText
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            recognizer.startListening(intent)
        } catch (e: Exception) {
            voiceState = VoiceState.IDLE
            Toast.makeText(context, "Error al activar micrófono: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startListeningInternal()
        } else {
            Toast.makeText(context, "Permiso de micrófono requerido para conversación por voz", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestStartListening() {
        stopSpeaking()
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) {
            startListeningInternal()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {}
        voiceState = VoiceState.IDLE
        rmsRmsLevel = 0f
    }

    DisposableEffect(Unit) {
        // Auto-start listening on launch
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            startListeningInternal()
        }

        onDispose {
            try {
                speechRecognizer?.stopListening()
                speechRecognizer?.destroy()
            } catch (_: Exception) {}
        }
    }

    Dialog(
        onDismissRequest = {
            stopSpeaking()
            stopListening()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp)
                .clip(RoundedCornerShape(24.dp)),
            color = ObsidianDark,
            border = BorderStroke(2.dp, GoldBorder),
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MetallicBadge(text = "LIVE AUDIO API", isGold = true)
                        Spacer(modifier = Modifier.width(8.dp))
                        MetallicBadge(text = "gemini-3.8-live", isGold = false)
                    }

                    IconButton(
                        onClick = {
                            stopSpeaking()
                            stopListening()
                            onDismiss()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = GoldBright
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Conversación de Voz en Vivo",
                    color = GoldBright,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Comunicación bidireccional en tiempo real con Géminis IA de baja latencia",
                    color = SilverText,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Pulsing Center Visualizer Circle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(170.dp)
                ) {
                    // Outer pulsating glowing aura
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .scale(pulseScale.value + (rmsRmsLevel * 0.3f))
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        when (voiceState) {
                                            VoiceState.LISTENING -> GoldBright.copy(alpha = 0.45f)
                                            VoiceState.SPEAKING -> SilverBright.copy(alpha = 0.45f)
                                            VoiceState.PROCESSING -> GoldDark.copy(alpha = 0.35f)
                                            VoiceState.IDLE -> Color.Transparent
                                        },
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Secondary metallic ring
                    Box(
                        modifier = Modifier
                            .size(125.dp)
                            .clip(CircleShape)
                            .border(
                                BorderStroke(
                                    2.dp,
                                    if (voiceState == VoiceState.SPEAKING) SilverBorder else GoldBorder
                                ),
                                CircleShape
                            )
                            .background(ObsidianCard)
                    )

                    // Central interactive mic action button
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        when (voiceState) {
                                            VoiceState.LISTENING -> GoldBright
                                            VoiceState.SPEAKING -> SilverBright
                                            VoiceState.PROCESSING -> GoldPrimary
                                            VoiceState.IDLE -> GoldPrimary
                                        },
                                        when (voiceState) {
                                            VoiceState.LISTENING -> GoldDark
                                            VoiceState.SPEAKING -> SilverPrimary
                                            VoiceState.PROCESSING -> ObsidianDark
                                            VoiceState.IDLE -> GoldDark
                                        }
                                    )
                                )
                            )
                            .clickable {
                                when (voiceState) {
                                    VoiceState.LISTENING -> stopListening()
                                    VoiceState.SPEAKING -> stopSpeaking()
                                    VoiceState.PROCESSING -> {}
                                    VoiceState.IDLE -> requestStartListening()
                                }
                            }
                            .testTag("voice_central_mic_button")
                    ) {
                        when (voiceState) {
                            VoiceState.LISTENING -> {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Escuchando",
                                    tint = ObsidianDark,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            VoiceState.SPEAKING -> {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Géminis hablando",
                                    tint = ObsidianDark,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            VoiceState.PROCESSING -> {
                                CircularProgressIndicator(
                                    color = ObsidianDark,
                                    modifier = Modifier.size(36.dp),
                                    strokeWidth = 3.dp
                                )
                            }
                            VoiceState.IDLE -> {
                                Icon(
                                    imageVector = Icons.Default.Mic,
                                    contentDescription = "Toca para hablar",
                                    tint = ObsidianDark,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Voice status label
                val statusText = when (voiceState) {
                    VoiceState.LISTENING -> "🎙️ Te estoy escuchando en vivo... Habla ahora"
                    VoiceState.PROCESSING -> "⚡ Géminis Live procesando tu solicitud..."
                    VoiceState.SPEAKING -> "🔊 Géminis IA respondiendo por voz"
                    VoiceState.IDLE -> "Toca el micrófono para iniciar conversación"
                }

                Text(
                    text = statusText,
                    color = when (voiceState) {
                        VoiceState.LISTENING -> GoldBright
                        VoiceState.SPEAKING -> SilverBright
                        VoiceState.PROCESSING -> GoldText
                        VoiceState.IDLE -> SilverPrimary
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Real-time Transcript Bubble
                if (currentTranscript.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        color = SilverContainerDark,
                        border = BorderStroke(1.dp, SilverBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Tú (Entrada de Voz):",
                                color = SilverPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = currentTranscript,
                                color = SilverBright,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // AI Spoken Response Bubble
                if (lastReplyText.isNotBlank()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp)),
                        color = ObsidianCard,
                        border = BorderStroke(1.dp, GoldBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Géminis IA (gemini-3.8-live):",
                                    color = GoldBright,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                if (voiceState == VoiceState.SPEAKING) {
                                    IconButton(
                                        onClick = { stopSpeaking() },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Stop,
                                            contentDescription = "Detener audio",
                                            tint = GoldBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = lastReplyText,
                                color = GoldText,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // Continuous conversation mode switch
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ObsidianCard,
                    border = BorderStroke(1.dp, SilverBorder.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = null,
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Modo Manos Libres Continuo",
                                color = SilverText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Switch(
                            checked = isContinuousMode,
                            onCheckedChange = { isContinuousMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = GoldBright,
                                checkedTrackColor = GoldDark,
                                uncheckedThumbColor = SilverPrimary,
                                uncheckedTrackColor = ObsidianDark
                            )
                        )
                    }
                }
            }
        }
    }
}
