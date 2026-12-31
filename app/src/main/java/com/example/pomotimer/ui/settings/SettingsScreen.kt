package com.example.pomotimer.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(
    workMinutes: Int,
    breakMinutes: Int,
    cyclesTarget: Int,
    onSave: (Int, Int, Int) -> Unit
) {
    var workTimeStr by rememberSaveable(workMinutes) { mutableStateOf(workMinutes.toString()) }
    var breakTimeStr by rememberSaveable(breakMinutes) { mutableStateOf(breakMinutes.toString()) }
    var cyclesStr by rememberSaveable(cyclesTarget) { mutableStateOf(cyclesTarget.toString()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Настройки таймера",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = workTimeStr,  // было workTime
            onValueChange = { workTimeStr = it },  // было workTime = it
            label = { Text("Время таймера (мин)") },
            placeholder = { Text("25") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = breakTimeStr,  // было breakTime
            onValueChange = { breakTimeStr = it },  // было breakTime = it
            label = { Text("Время перерыва (мин)") },
            placeholder = { Text("5") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = cyclesStr,  // было cycles
            onValueChange = { cyclesStr = it },  // было cycles = it
            label = { Text("Количество циклов") },
            placeholder = { Text("4") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                onSave(
                    workTimeStr.toIntOrNull() ?: 25,
                    breakTimeStr.toIntOrNull() ?: 5,
                    cyclesStr.toIntOrNull() ?: 4
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Сохранить настройки")
        }

        OutlinedButton(
            onClick = {
                workTimeStr = "25"
                breakTimeStr = "5"
                cyclesStr = "4"
                onSave(25, 5, 4)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Стандартные")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("О программе:", fontWeight = FontWeight.Bold)
                Text("Приложение Pomodoro Timer реализует метод тайм-менеджмента, основанный на чередовании интервалов работы и отдыха.")
                Text("Выполнили: Распопов Д. Ануфриев А.", modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
