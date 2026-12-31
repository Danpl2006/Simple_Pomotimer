package com.example.pomotimer.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.pomotimer.ui.settings.SettingsScreen
import com.example.pomotimer.ui.timer.TimerScreen

// Аннотация для компилятора
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroApp() {

    // Переменная хранит номер текущей вкладки
    var selectedTab by remember { mutableStateOf(0) }
    // Настройки здесь, чтобы делиться между экранами
    var workMinutes by remember { mutableStateOf(25) }
    var breakMinutes by remember { mutableStateOf(5) }
    var cyclesTarget by remember { mutableStateOf(4) }

    //  Готовая структура экрана
    Scaffold(
        // Нижняя панель
        bottomBar = {
            NavigationBar {
                // Кнопка таймера
                NavigationBarItem(
                    // Иконка пункта
                    icon = { Icon(Icons.Default.Timer, contentDescription = null) },
                    // Текст под иконкой
                    label = { Text("Таймер") },
                    // Подсвечивать ли пункт как активный
                    selected = selectedTab == 0,
                    // Что делать при нажатии
                    onClick = { selectedTab = 0 }
                )
                // Кнопка настроек
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Настройки") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
            }
        }
        // paddingValues - отступы, которые Scaffold передаёт, чтобы контент не залезал под bottomBar
    ) { paddingValues ->
        // Применение отступов к контейнеру
        Box(modifier = Modifier.padding(paddingValues)) {
            // Выбор экрана по номеру вкладки
            when (selectedTab) {
                0 -> TimerScreen(
                    workMinutes = workMinutes,
                    breakMinutes = breakMinutes,
                    cyclesTarget = cyclesTarget
                )
                1 -> SettingsScreen(
                    workMinutes = workMinutes,
                    breakMinutes = breakMinutes,
                    cyclesTarget = cyclesTarget,
                    onWorkMinutesChange = { workMinutes = it },
                    onBreakMinutesChange = { breakMinutes = it },
                    onCyclesTargetChange = { cyclesTarget = it } )
            }
            }
        }
    }
