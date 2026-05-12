package com.example.moodarchive.ui.screens.create

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.moodarchive.data.local.db.entity.MediaType
import com.example.moodarchive.data.model.Emotion
import com.example.moodarchive.ui.components.AudioRecorder
import com.example.moodarchive.ui.components.EmotionPicker
import org.koin.androidx.compose.getViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateEntryScreen(
    onNavigateBack: () -> Unit,
    viewModel: CreateEntryViewModel = getViewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var selectedEmotion by remember { mutableStateOf(Emotion.NEUTRAL) }
    var showEmotionPicker by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var photoFile by remember { mutableStateOf<File?>(null) }
    var selectedDate by remember { mutableStateOf(Date()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val mediaEntities by viewModel.mediaEntities.collectAsState()
    val dateFormat = remember { SimpleDateFormat("dd MMMM yyyy", Locale("ru")) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoFile != null && photoFile!!.exists()) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile!!)
            viewModel.addPhoto(uri)
        }
    }

    val fileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri -> uri?.let { viewModel.addFile(it) } }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
            file.parentFile?.mkdirs(); file.createNewFile(); photoFile = file
            cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Новая запись") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Назад")
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.saveEntry(title, text, selectedEmotion, selectedDate.time)
                        onNavigateBack()
                    }) { Text("Сохранить") }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ДАТА
            OutlinedCard(modifier = Modifier.fillMaxWidth(), onClick = { showDatePicker = true }) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CalendarToday, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Дата", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(dateFormat.format(selectedDate), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            // ЭМОЦИЯ
            OutlinedCard(modifier = Modifier.fillMaxWidth(), onClick = { showEmotionPicker = true }) {
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedEmotion.emoji, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.width(12.dp))
                    Text(selectedEmotion.label, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, null, tint = MaterialTheme.colorScheme.primary)
                }
            }

            // ЗАГОЛОВОК
            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 50) title = it },
                label = { Text("Заголовок") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                supportingText = { Text("${title.length}/50") }
            )

            // ТЕКСТ
            OutlinedTextField(
                value = text,
                onValueChange = { if (it.length <= 3000) text = it },
                label = { Text("Ваши мысли...") },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                maxLines = 6,
                supportingText = { Text("${text.length}/3000") }
            )

            // КНОПКИ
            Text("Добавить вложение", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    else {
                        val f = File(context.cacheDir, "photo_${System.currentTimeMillis()}.jpg")
                        f.parentFile?.mkdirs(); f.createNewFile(); photoFile = f
                        cameraLauncher.launch(FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f))
                    }
                }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.CameraAlt, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp))
                }
                FilledTonalButton(onClick = { fileLauncher.launch("image/*") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.Image, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp))
                }
                FilledTonalButton(onClick = { isRecording = !isRecording }, modifier = Modifier.weight(1f)) {
                    Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                }
                FilledTonalButton(onClick = { fileLauncher.launch("*/*") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AttachFile, null, Modifier.size(18.dp)); Spacer(Modifier.width(4.dp))
                }
            }

            if (isRecording) {
                AudioRecorder(onRecordingComplete = { viewModel.addAudio(it); isRecording = false })
            }

            // ПРОСМОТР ВЛОЖЕНИЙ
            if (mediaEntities.isNotEmpty()) {
                HorizontalDivider()
                Text("Вложения (${mediaEntities.size})", style = MaterialTheme.typography.titleSmall)
                mediaEntities.forEach { media ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        when (media.type) {
                            MediaType.PHOTO -> {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Image, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(media.fileName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { viewModel.removeMedia(media.id) }, Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Close, "Удалить", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    // ПРЕВЬЮ ФОТО
                                    AsyncImage(
                                        model = File(media.localPath),
                                        contentDescription = "Фото",
                                        modifier = Modifier.fillMaxWidth().height(200.dp).padding(top = 4.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                            MediaType.AUDIO -> {
                                var isPlayingAudio by remember { mutableStateOf(false) }
                                var mp by remember { mutableStateOf<MediaPlayer?>(null) }
                                var dur by remember { mutableIntStateOf(0) }

                                LaunchedEffect(media.localPath) {
                                    try {
                                        mp?.release()
                                        val p = MediaPlayer().apply { setDataSource(media.localPath); prepare(); dur = duration; setOnCompletionListener { isPlayingAudio = false } }
                                        mp = p
                                    } catch (e: Exception) { e.printStackTrace() }
                                }
                                DisposableEffect(Unit) { onDispose { mp?.release() } }

                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FilledIconButton(onClick = {
                                        if (isPlayingAudio) { mp?.pause(); isPlayingAudio = false }
                                        else { mp?.start(); isPlayingAudio = true }
                                    }, Modifier.size(40.dp)) {
                                        Icon(if (isPlayingAudio) Icons.Default.Pause else Icons.Default.PlayArrow, if (isPlayingAudio) "Пауза" else "Играть")
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(media.fileName, style = MaterialTheme.typography.bodySmall)
                                        Text(if (isPlayingAudio) "Воспроизведение..." else "${dur / 60000}:${(dur % 60000) / 1000}".padStart(2, '0'), style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { viewModel.removeMedia(media.id) }, Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Close, "Удалить", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            else -> {
                                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.InsertDriveFile, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(media.fileName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { viewModel.removeMedia(media.id) }, Modifier.size(32.dp)) {
                                        Icon(Icons.Default.Close, "Удалить", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showEmotionPicker) EmotionPicker(selectedEmotion = selectedEmotion, onEmotionSelected = { selectedEmotion = it; showEmotionPicker = false }, onDismiss = { showEmotionPicker = false })
    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = selectedDate.time, yearRange = 1950..Calendar.getInstance().get(Calendar.YEAR))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { state.selectedDateMillis?.let { if (it <= System.currentTimeMillis()) selectedDate = Date(it) else Toast.makeText(context, "Нельзя в будущее", Toast.LENGTH_SHORT).show() }; showDatePicker = false }) { Text("OK") } },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Отмена") } }
        ) { DatePicker(state = state) }
    }
}