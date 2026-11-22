package com.example.ui.screens

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.GeminiService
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

@Composable
fun ImageStudioDialog(
    geminiService: GeminiService,
    initialBaseImageBase64: String? = null,
    onSendImageToChat: (prompt: String, imageBase64: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTabIndex by remember { mutableIntStateOf(if (initialBaseImageBase64 != null) 1 else 0) }

    // Creation tab state
    var createPrompt by remember { mutableStateOf("") }
    var selectedAspectRatio by remember { mutableStateOf("1:1") }

    // Edit tab state
    var editPrompt by remember { mutableStateOf("") }
    var baseImageBase64 by remember { mutableStateOf(initialBaseImageBase64) }
    var baseImageBitmap by remember {
        mutableStateOf(
            initialBaseImageBase64?.let {
                try {
                    val dec = Base64.decode(it, Base64.NO_WRAP)
                    BitmapFactory.decodeByteArray(dec, 0, dec.size)
                } catch (_: Exception) {
                    null
                }
            }
        )
    }

    // Result state
    var isGenerating by remember { mutableStateOf(false) }
    var generatedImageBase64 by remember { mutableStateOf<String?>(null) }
    var generatedImageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var generatedImageDescription by remember { mutableStateOf("") }

    // Image Picker for Edit Mode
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
                bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
                val bytes = stream.toByteArray()
                baseImageBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                baseImageBitmap = bitmap
                selectedTabIndex = 1
            } catch (e: Exception) {
                Toast.makeText(context, "Error al cargar imagen: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun executeGeneration(isEdit: Boolean) {
        val prompt = if (isEdit) editPrompt.trim() else createPrompt.trim()
        if (prompt.isBlank()) {
            Toast.makeText(context, "Por favor introduce una descripción para la imagen", Toast.LENGTH_SHORT).show()
            return
        }

        if (isEdit && baseImageBase64.isNullOrBlank()) {
            Toast.makeText(context, "Selecciona una imagen base para editar", Toast.LENGTH_SHORT).show()
            return
        }

        isGenerating = true
        scope.launch {
            val result = geminiService.generateOrEditImage(
                prompt = prompt,
                baseImageBase64 = if (isEdit) baseImageBase64 else null,
                aspectRatio = selectedAspectRatio,
                imageSize = "1K"
            )

            result.onSuccess { imgRes ->
                isGenerating = false
                generatedImageBase64 = imgRes.imageBase64
                generatedImageDescription = imgRes.description
                try {
                    val dec = Base64.decode(imgRes.imageBase64, Base64.NO_WRAP)
                    generatedImageBitmap = BitmapFactory.decodeByteArray(dec, 0, dec.size)
                } catch (_: Exception) {}
            }.onFailure { err ->
                isGenerating = false
                Toast.makeText(context, "Error al generar imagen: ${err.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun saveImageToGallery(bitmap: Bitmap) {
        scope.launch(Dispatchers.IO) {
            try {
                val filename = "HyperAO_Gemini_${System.currentTimeMillis()}.jpg"
                var fos: OutputStream? = null

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val contentValues = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/HyperAO")
                    }
                    val imageUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                    fos = imageUri?.let { context.contentResolver.openOutputStream(it) }
                } else {
                    val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                    val hyperDir = File(imagesDir, "HyperAO").apply { mkdirs() }
                    val imageFile = File(hyperDir, filename)
                    fos = FileOutputStream(imageFile)
                }

                fos?.use {
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "¡Imagen guardada en Galería / Fotos!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error al guardar imagen: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun shareImage(bitmap: Bitmap) {
        scope.launch(Dispatchers.IO) {
            try {
                val cachePath = File(context.cacheDir, "images").apply { mkdirs() }
                val file = File(cachePath, "hyper_ao_share.jpg")
                val stream = FileOutputStream(file)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, stream)
                stream.close()

                val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                withContext(Dispatchers.Main) {
                    context.startActivity(Intent.createChooser(shareIntent, "Compartir Arte de Géminis IA"))
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error al compartir: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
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
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        MetallicBadge(text = "CREAR Y EDITAR", isGold = true)
                        Spacer(modifier = Modifier.width(6.dp))
                        MetallicBadge(text = "gemini-3.1-flash-image-preview", isGold = false)
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar", tint = GoldBright)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Estudio de Imágenes IA",
                    color = GoldBright,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Genera y edita imágenes de alta fidelidad con prompts de texto mediante gemini-3.1-flash-image-preview",
                    color = SilverText,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp, bottom = 12.dp)
                )

                // Tabs: Crear vs Editar
                TabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = ObsidianCard,
                    contentColor = GoldBright,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = GoldBright
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = {
                            Text(
                                text = "✨ Crear Nueva Imagen",
                                fontWeight = if (selectedTabIndex == 0) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp,
                                color = if (selectedTabIndex == 0) GoldBright else SilverPrimary
                            )
                        }
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = {
                            Text(
                                text = "🎨 Editar Imagen",
                                fontWeight = if (selectedTabIndex == 1) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp,
                                color = if (selectedTabIndex == 1) GoldBright else SilverPrimary
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                if (selectedTabIndex == 0) {
                    // TAB 0: CREAR
                    Text(
                        text = "Descripción del prompt para crear:",
                        color = GoldText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = createPrompt,
                        onValueChange = { createPrompt = it },
                        placeholder = {
                            Text(
                                text = "Ejemplo: Escudo protector Hyper A&O en oro brillante con circuitos cibernéticos plateados y fondo oscuro...",
                                color = SilverPrimary.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_image_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBright,
                            unfocusedBorderColor = GoldBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard
                        ),
                        minLines = 3,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Suggestion prompt chips
                    Text(text = "Sugerencias rápidas de diseño:", color = SilverPrimary, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val suggestions = listOf(
                            "🛡️ Cyber Shield Hyper Oro y Plata",
                            "🐉 Dragón de Ciberseguridad Neón",
                            "🔒 Bóveda Acorazada en Obsidian",
                            "🌐 Matriz Cuántica Anti-Malware"
                        )
                        items(suggestions) { s ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(ObsidianCard)
                                    .border(BorderStroke(1.dp, GoldBorder), RoundedCornerShape(16.dp))
                                    .clickable {
                                        createPrompt = when (s) {
                                            "🛡️ Cyber Shield Hyper Oro y Plata" -> "Emblema heráldico de ciberseguridad Hyper A&O en metal oro 24k pulido y platino cepillado, con circuitos integrados luminosos y fondo obsidian oscuro de alta definición."
                                            "🐉 Dragón de Ciberseguridad Neón" -> "Dragón cibernético centinela con escamas doradas y ojos de luz plateada protegiendo un núcleo de datos cuántico."
                                            "🔒 Bóveda Acorazada en Obsidian" -> "Bóveda acorazada futurista ultra-segura con engranajes dorados, iluminación plateada y blindaje anti-hackeo."
                                            else -> "Matriz de red cuántica holográfica con escudos protectores de firewall en degradado oro brillante y plata estelar."
                                        }
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(text = s, color = GoldBright, fontSize = 11.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Aspect ratio selector
                    Text(text = "Proporción de aspecto (Aspect Ratio):", color = SilverText, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("1:1" to "Cuadrado", "16:9" to "Panorámico", "9:16" to "Vertical").forEach { (ratio, label) ->
                            val isSelected = selectedAspectRatio == ratio
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) GoldDark.copy(alpha = 0.5f) else ObsidianCard)
                                    .border(
                                        BorderStroke(1.dp, if (isSelected) GoldBright else SilverBorder),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { selectedAspectRatio = ratio }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "$ratio ($label)",
                                    color = if (isSelected) GoldBright else SilverPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { executeGeneration(isEdit = false) },
                        enabled = !isGenerating && createPrompt.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_image_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = ObsidianDark, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Generando con gemini-3.1-flash...", color = ObsidianDark, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = ObsidianDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Crear Imagen con Géminis IA", color = ObsidianDark, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // TAB 1: EDITAR
                    Text(
                        text = "1. Selecciona o carga la imagen base a editar:",
                        color = GoldText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (baseImageBitmap != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianCard)
                                .border(BorderStroke(1.dp, GoldBorder), RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            Image(
                                bitmap = baseImageBitmap!!.asImageBitmap(),
                                contentDescription = "Imagen base para edición",
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Imagen cargada para editar", color = GoldBright, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Se enviará como referencia a Gemini", color = SilverText, fontSize = 11.sp)
                            }
                            IconButton(onClick = { photoPickerLauncher.launch("image/*") }) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = "Cambiar", tint = GoldBright)
                            }
                        }
                    } else {
                        Button(
                            onClick = { photoPickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SilverContainerDark),
                            border = BorderStroke(1.dp, SilverBorder)
                        ) {
                            Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = null, tint = SilverBright)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Elegir Imagen desde Galería", color = SilverBright)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "2. Instrucciones de edición para el prompt:",
                        color = GoldText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    OutlinedTextField(
                        value = editPrompt,
                        onValueChange = { editPrompt = it },
                        placeholder = {
                            Text(
                                text = "Ejemplo: Añade un halo metálico dorado alrededor del escudo y cambia la iluminación a estilo ciberpunk...",
                                color = SilverPrimary.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_image_prompt_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldBright,
                            unfocusedBorderColor = GoldBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = ObsidianCard,
                            unfocusedContainerColor = ObsidianCard
                        ),
                        minLines = 3,
                        maxLines = 5
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = { executeGeneration(isEdit = true) },
                        enabled = !isGenerating && editPrompt.isNotBlank() && baseImageBase64 != null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("edit_image_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(color = ObsidianDark, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Editando con gemini-3.1-flash...", color = ObsidianDark, fontWeight = FontWeight.Bold)
                        } else {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = ObsidianDark, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Editar Imagen con Géminis IA", color = ObsidianDark, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // RESULT DISPLAY SECTION
                if (generatedImageBitmap != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp)),
                        color = ObsidianCard,
                        border = BorderStroke(1.5.dp, GoldBright)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Resultado Generado",
                                    color = GoldBright,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                MetallicBadge(text = "gemini-3.1-flash", isGold = true)
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Image(
                                bitmap = generatedImageBitmap!!.asImageBitmap(),
                                contentDescription = "Imagen generada por Gemini",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(BorderStroke(1.dp, SilverBorder), RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = generatedImageDescription,
                                color = SilverBright,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Action buttons: Save, Share, Send to Chat, Re-edit
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Save
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { saveImageToGallery(generatedImageBitmap!!) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SilverContainerDark,
                                    border = BorderStroke(1.dp, SilverBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Download, contentDescription = null, tint = SilverBright, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Guardar", color = SilverBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Share
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { shareImage(generatedImageBitmap!!) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SilverContainerDark,
                                    border = BorderStroke(1.dp, SilverBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = SilverBright, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Compartir", color = SilverBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Send to chat
                                Surface(
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .clickable {
                                            if (generatedImageBase64 != null) {
                                                val p = if (selectedTabIndex == 1) editPrompt else createPrompt
                                                onSendImageToChat(p.ifBlank { "Imagen generada con Géminis IA" }, generatedImageBase64!!)
                                                onDismiss()
                                            }
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = GoldDark.copy(alpha = 0.5f),
                                    border = BorderStroke(1.dp, GoldBright)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.AutoMirrored.Filled.Chat, contentDescription = null, tint = GoldBright, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(text = "Al Chat", color = GoldBright, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
