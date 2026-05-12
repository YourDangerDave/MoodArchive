package com.example.moodarchive.ui.screens.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moodarchive.data.local.db.entity.EntryEntity
import com.example.moodarchive.data.model.Emotion
import org.koin.androidx.compose.getViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onNavigateToDetail: (String) -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CalendarViewModel = getViewModel()
) {
    val currentMonth by viewModel.currentMonth.collectAsState()
    val entriesByDate by viewModel.entriesByDate.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val dayEntries by viewModel.dayEntries.collectAsState()
    val monthFormat = remember { SimpleDateFormat("LLLL yyyy", Locale("ru")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Календарь") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.previousMonth() }) { Icon(Icons.Default.ChevronLeft, "Пред.") }
                Text(monthFormat.format(currentMonth).replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }, style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = { viewModel.nextMonth() }) { Icon(Icons.Default.ChevronRight, "След.") }
            }

            Spacer(Modifier.height(16.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                listOf("Пн","Вт","Ср","Чт","Пт","Сб","Вс").forEach { day ->
                    Text(day, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(8.dp))

            val days = viewModel.getDaysInMonth(currentMonth)
            val firstDow = viewModel.getFirstDayOfWeek(currentMonth)

            LazyVerticalGrid(columns = GridCells.Fixed(7), modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items((1 until firstDow).toList()) { Box(Modifier.size(40.dp)) }
                items(days) { day ->
                    val key = viewModel.getDateKey(currentMonth, day)
                    val list = entriesByDate[key] ?: emptyList()
                    val emotion = list.firstOrNull()?.emotion

                    Box(
                        Modifier.size(40.dp).clip(MaterialTheme.shapes.small)
                            .background(
                                when {
                                    key == selectedDate -> MaterialTheme.colorScheme.primaryContainer
                                    emotion != null -> emotion.color.copy(alpha = 0.3f)
                                    else -> androidx.compose.ui.graphics.Color.Transparent
                                }
                            )
                            .clickable { viewModel.selectDate(key) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(day.toString(), style = MaterialTheme.typography.bodyMedium)
                            if (emotion != null) {
                                Box(Modifier.size(6.dp).clip(MaterialTheme.shapes.extraLarge).background(emotion.color))
                            }
                        }
                    }
                }
            }

            if (selectedDate.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))

                if (dayEntries.isEmpty()) {
                    Text("Нет записей за этот день", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(8.dp))
                } else {
                    dayEntries.forEach { entry ->
                        Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onNavigateToDetail(entry.id) }) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(entry.emotion.emoji, style = MaterialTheme.typography.headlineSmall)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(entry.title.ifEmpty { entry.text.take(50) }, style = MaterialTheme.typography.bodyMedium)
                                    Text(SimpleDateFormat("HH:mm", Locale("ru")).format(Date(entry.createdAt)), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}