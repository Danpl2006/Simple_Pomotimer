package com.example.pomotimer.ui

import androidx.compose.ui.res.stringResource
import com.example.pomotimer.R
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pomotimer.ui.timer.TimerViewModel
import com.example.pomotimer.ui.settings.SettingsScreen
import com.example.pomotimer.ui.timer.TimerScreen

// Аннотация для компилятора
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroApp() {

    // Переменная хранит номер текущей вкладки
    var selectedTab by rememberSaveable { mutableStateOf(0) }
    val viewModel: TimerViewModel = viewModel()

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
                    label = { Text(stringResource(R.string.tab_timer)) },
                    // Подсвечивать ли пункт как активный
                    selected = selectedTab == 0,
                    // Что делать при нажатии
                    onClick = { selectedTab = 0 }
                )
                // Кнопка настроек
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                    label = { Text(stringResource(R.string.tab_settings)) },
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
                0 -> TimerScreen(viewModel)
                1 -> SettingsScreen(
                    workMinutes = viewModel.workMinutes,
                    breakMinutes = viewModel.breakMinutes,
                    cyclesTarget = viewModel.cyclesTarget,
                    onSave = viewModel::saveSettings
                )
            }
        }
    }
}
