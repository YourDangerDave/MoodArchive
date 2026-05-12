package com.example.moodarchive.ui.screens.statistics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.getViewModel
import com.example.moodarchive.data.model.Emotion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    onNavigateBack: () -> Unit,
    viewModel: StatisticsViewModel = getViewModel()
) {
    val emotionStats by viewModel.emotionStats.collectAsState()
    val totalEntries by viewModel.totalEntries.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Статистика эмоций") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Назад")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (totalEntries == 0) {
            Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📊", style = MaterialTheme.typography.displayLarge)
                    Spacer(Modifier.height(16.dp))
                    Text("Недостаточно данных", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("Создайте записи для отображения статистики", style = MaterialTheme.typography.bodyMedium)
                }
            }
        } else {
            Column(Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Всего записей: $totalEntries", style = MaterialTheme.typography.headlineSmall)

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Распределение эмоций", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(16.dp))

                        val maxCount = emotionStats.values.maxOrNull() ?: 1

                        emotionStats.entries.sortedByDescending { it.value }.forEach { (emotion, count) ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(emotion.emoji, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.width(8.dp))
                                Text(emotion.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(110.dp))
                                Spacer(Modifier.width(10.dp))

                                Box(Modifier.weight(1f).height(20.dp).background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)) {
                                    Box(Modifier.fillMaxHeight().fillMaxWidth(count.toFloat() / maxCount.toFloat()).clip(MaterialTheme.shapes.small).background(emotion.color))
                                }

                                Spacer(Modifier.width(8.dp))
                                Text("$count", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(30.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}