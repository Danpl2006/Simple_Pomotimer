package com.example.pomotimer.ui.timer

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit

@Composable
fun TimerScreen(viewModel: TimerViewModel) {
    val timeLeftSeconds = viewModel.timeLeftSeconds
    val isRunning = viewModel.isRunning
    val isWorkPhase = viewModel.isWorkPhase
    val cyclesCompleted = viewModel.cyclesCompleted
    val cyclesTarget = viewModel.cyclesTarget

    // Форматирование времени (секунды -> MM:SS)

fun formatTime(seconds: Int): String {
    val minutes = TimeUnit.SECONDS.toMinutes(seconds.toLong())
    val secs = seconds - TimeUnit.MINUTES.toSeconds(minutes)
    return String.format("%02d:%02d", minutes, secs)
}

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Фаза работа/перерыв
        Text(
            text = if (isWorkPhase) "🍅 РАБОТА" else "☕ ПЕРЕРЫВ",
            fontSize = 20.sp,
            color = if (isWorkPhase) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Таймер (крупный текст)
        Text(
            text = formatTime(timeLeftSeconds),
            fontSize = 68.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Кнопки управления
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { viewModel.toggle() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (isRunning) "Пауза" else "Начать")
            }

            // Кнопка сброса (показывается только когда таймер не запущен)
            if (!isRunning) {
                OutlinedButton(
                    onClick = { viewModel.reset() }
                ) {
                    Text("Сброс")
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Циклы
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Text(
                text = "Циклов пройдено: $cyclesCompleted из $cyclesTarget",
                modifier = Modifier.padding(16.dp),
                fontSize = 16.sp
            )
        }
    }
}
