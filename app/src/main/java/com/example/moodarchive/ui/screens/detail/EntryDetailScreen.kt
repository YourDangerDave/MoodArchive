package com.example.moodarchive.ui.screens.detail

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.local.db.entity.MediaEntity
import com.example.moodarchive.data.local.db.entity.MediaType
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.ui.components.AudioRecorder
import com.example.moodarchive.ui.components.EmotionPicker
import org.koin.androidx.compose.getViewModel
import org.koin.core.parameter.parametersOf
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailScreen(
    entryId: String,
    onNavigateBack: () -> Unit,
    viewModel: EntryDetailViewModel = getViewModel { parametersOf(entryId) }
) {
    val context = LocalContext.current
    val entry by viewModel.entry.collectAsState()
    val mediaList by viewModel.mediaList.collectAsState()
    val isEditing by viewModel.isEditing.collectAsState()

    var editedTitle by remember { mutableStateOf("") }
    var editedText by remember { mutableStateOf("") }
    var editedEmotion by remember { mutableStateOf(Emotion.NEUTRAL) }
    var editedDate by remember { mutableStateOf(Date()) }
    var showEmotionPicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var photoFile by remember { mutableStateOf<File?>(null) }
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale("ru")) }

    // Инициализация полей
    LaunchedEffect(entry) {
        entry?.let {
            editedTitle = it.title
            editedText = it.text
            editedEmotion = it.emotion
            editedDate = Date(it.createdAt)
        }
    }

    // Лаунчеры
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoFile != null && photoFile!!.exists()) {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile!!
            )
            viewModel.addPhoto(uri)
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.addFile(it) }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
            file.parentFile?.mkdirs()
            file.createNewFile()
            photoFile = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(uri)
        }
    }

    fun launchCamera() {
        if (ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
            file.parentFile?.mkdirs()
            file.createNewFile()
            photoFile = file
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(uri)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Редактирование" else "Просмотр записи") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isEditing) viewModel.cancelEditing() else onNavigateBack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (!isEditing) {
                        IconButton(onClick = { viewModel.startEditing() }) {
                            Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Удалить",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    } else {
                        TextButton(
                            onClick = {
                                if (editedDate.time > System.currentTimeMillis()) {
                                    Toast.makeText(context, "Нельзя выбрать будущую дату", Toast.LENGTH_SHORT).show()
                                } else {
                                    viewModel.saveChanges(
                                        editedTitle,
                                        editedText,
                                        editedEmotion,
                                        editedDate.time
                                    )
                                }
                            }
                        ) {
                            Text("Сохранить")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        entry?.let { entryData ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isEditing) {
                    // === РЕЖИМ РЕДАКТИРОВАНИЯ ===

                    // Дата
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showDatePicker = true }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CalendarToday,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Дата записи",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    dateFormat.format(editedDate),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }

                    // Эмоция
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { showEmotionPicker = true }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                editedEmotion.emoji,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                editedEmotion.label,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Заголовок
                    OutlinedTextField(
                        value = editedTitle,
                        onValueChange = { if (it.length <= 50) editedTitle = it },
                        label = { Text("Заголовок") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        supportingText = { Text("${editedTitle.length}/50") }
                    )

                    // Текст
                    OutlinedTextField(
                        value = editedText,
                        onValueChange = { if (it.length <= 3000) editedText = it },
                        label = { Text("Ваши мысли...") },
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        maxLines = 6,
                        supportingText = { Text("${editedText.length}/3000") }
                    )

                    // Кнопки добавления медиа
                    Text(
                        "Добавить вложение",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { launchCamera() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CameraAlt, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        FilledTonalButton(
                            onClick = { fileLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Image, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                        FilledTonalButton(
                            onClick = { isRecording = !isRecording },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                null,
                                Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        FilledTonalButton(
                            onClick = { fileLauncher.launch("*/*") },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.AttachFile, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                        }
                    }

                    // Аудиозапись
                    if (isRecording) {
                        AudioRecorder(
                            onRecordingComplete = { audioFile ->
                                viewModel.addAudio(audioFile)
                                isRecording = false
                            }
                        )
                    }

                } else {
                    // === РЕЖИМ ПРОСМОТРА ===

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                entryData.emotion.emoji,
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                entryData.emotion.label,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            SimpleDateFormat("dd MMMM yyyy, HH:mm", Locale("ru"))
                                .format(Date(entryData.createdAt)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (entryData.title.isNotEmpty()) {
                        Text(entryData.title, style = MaterialTheme.typography.headlineMedium)
                    }

                    if (entryData.text.isNotEmpty()) {
                        Text(entryData.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // === ВЛОЖЕНИЯ (общие для обоих режимов) ===
                if (mediaList.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        "Вложения (${mediaList.size})",
                        style = MaterialTheme.typography.titleMedium
                    )

                    mediaList.forEach { media ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            when (media.type) {
                                MediaType.PHOTO -> {
                                    Column(modifier = Modifier.padding(8.dp)) {
                                        Row(
                                            Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Default.Image,
                                                null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                media.fileName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isEditing) {
                                                IconButton(
                                                    onClick = { viewModel.removeMedia(media.id) },
                                                    Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        "Удалить",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        AsyncImage(
                                            model = File(
                                                context.filesDir,
                                                "media/${
                                                    media.localPath.split("/").lastOrNull()
                                                        ?: media.fileName
                                                }"
                                            ),
                                            contentDescription = "Фото",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(200.dp)
                                                .padding(top = 8.dp),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }

                                MediaType.AUDIO -> {
                                    AudioPlayerCard(
                                        media = media,
                                        isEditing = isEditing,
                                        onDelete = { viewModel.removeMedia(media.id) }
                                    )
                                }

                                MediaType.VIDEO -> {
                                    Row(
                                        Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Videocam,
                                            null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            media.fileName,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isEditing) {
                                            IconButton(onClick = { viewModel.removeMedia(media.id) }) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    "Удалить",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }

                                else -> {
                                    Row(
                                        Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.InsertDriveFile,
                                            null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(media.fileName)
                                            Text(
                                                formatFileSize(media.sizeBytes),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isEditing) {
                                            IconButton(onClick = { viewModel.removeMedia(media.id) }) {
                                                Icon(
                                                    Icons.Default.Close,
                                                    "Удалить",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    // Диалог удаления
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Удалить запись?") },
            text = { Text("Это действие нельзя отменить. Все вложения также будут удалены.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteEntry()
                    onNavigateBack()
                }) {
                    Text("Удалить", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Выбор эмоции
    if (showEmotionPicker) {
        EmotionPicker(
            selectedEmotion = editedEmotion,
            onEmotionSelected = {
                editedEmotion = it
                showEmotionPicker = false
            },
            onDismiss = { showEmotionPicker = false }
        )
    }

    // Выбор даты
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = editedDate.time,
            yearRange = 1950..Calendar.getInstance().get(Calendar.YEAR)
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        if (millis <= System.currentTimeMillis()) {
                            editedDate = Date(millis)
                        } else {
                            Toast.makeText(
                                context,
                                "Нельзя выбрать будущую дату",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена")
                }
            },
            content = {
                DatePicker(state = datePickerState)
            }
        )
    }
}

@Composable
fun AudioPlayerCard(
    media: MediaEntity,
    isEditing: Boolean,
    onDelete: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var duration by remember { mutableIntStateOf(0) }

    LaunchedEffect(media.localPath) {
        try {
            mediaPlayer?.release()
            val mp = MediaPlayer().apply {
                setDataSource(media.localPath)
                prepare()
                duration = this.duration
                setOnCompletionListener { isPlaying = false }
            }
            mediaPlayer = mp
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    DisposableEffect(Unit) {
        onDispose { mediaPlayer?.release() }
    }

    Row(
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledIconButton(
            onClick = {
                if (isPlaying) {
                    mediaPlayer?.pause()
                    isPlaying = false
                } else {
                    mediaPlayer?.start()
                    isPlaying = true
                }
            },
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Пауза" else "Воспроизвести"
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(media.fileName, style = MaterialTheme.typography.bodyMedium)
            Text(
                if (isPlaying) "Воспроизведение..."
                else "${duration / 60000}:${
                    ((duration % 60000) / 1000).toString().padStart(2, '0')
                }",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        if (isEditing) {
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

private fun formatFileSize(bytes: Long): String {
    return when {
        bytes < 1024 -> "$bytes Б"
        bytes < 1024 * 1024 -> "${bytes / 1024} КБ"
        bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} МБ"
        else -> "${bytes / (1024 * 1024 * 1024)} ГБ"
    }
}