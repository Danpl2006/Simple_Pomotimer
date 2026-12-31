package com.example.pomotimer.ui.timer

import android.media.MediaPlayer
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.delay

@Composable
fun TimerScreen(
    workMinutes: Int,
    breakMinutes: Int,
    cyclesTarget: Int
) {
    val context = LocalContext.current

    // Состояние таймера
    var timeLeftSeconds by remember { mutableStateOf(workMinutes * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var isWorkPhase by remember { mutableStateOf(true) }  // true = работа, false = перерыв
    var cyclesCompleted by remember { mutableStateOf(0) }

    // Воспроизведение звука
    fun playSound() {
        try {
            val mediaPlayer = MediaPlayer.create(context, android.provider.Settings.System.DEFAULT_NOTIFICATION_URI)
            mediaPlayer.start()
            mediaPlayer.setOnCompletionListener { mp -> mp.release() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Логика таймера

    LaunchedEffect(isRunning, timeLeftSeconds) {
        if (isRunning && timeLeftSeconds > 0) {
            delay(1000)
            timeLeftSeconds--
        } else if (isRunning && timeLeftSeconds == 0) {
            playSound()  // звук при завершении фазы

            if (isWorkPhase) {
                // Работа закончилась -> идём на перерыв (цикл не увеличиваем)
                timeLeftSeconds = breakMinutes * 60
                isWorkPhase = false
                isRunning = true
            } else {
                // Перерыв закончился -> завершён полный цикл
                val newCycles = cyclesCompleted + 1

                if (newCycles >= cyclesTarget) {
                    // Все циклы выполнены -> сброс
                    timeLeftSeconds = workMinutes * 60
                    isWorkPhase = true
                    cyclesCompleted = 0
                    isRunning = false
                } else {
                    // Начинаем новый рабочий цикл
                    timeLeftSeconds = workMinutes * 60
                    isWorkPhase = true
                    cyclesCompleted = newCycles
                    isRunning = true
                }
            }
        }
    }

    // Сброс таймера при изменении настроек
    LaunchedEffect(workMinutes, breakMinutes, cyclesTarget) {
        if (!isRunning) {
            timeLeftSeconds = workMinutes * 60
            isWorkPhase = true
            cyclesCompleted = 0
        }
    }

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
                onClick = { isRunning = !isRunning },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(if (isRunning) "Пауза" else "Начать")
            }

            // Кнопка сброса (показывается только когда таймер не запущен)
            if (!isRunning) {
                OutlinedButton(
                    onClick = {
                        timeLeftSeconds = workMinutes * 60
                        isWorkPhase = true
                        cyclesCompleted = 0
                    }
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
