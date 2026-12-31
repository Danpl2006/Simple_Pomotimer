package com.example.pomotimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import com.example.pomotimer.ui.PomodoroApp

class MainActivity : ComponentActivity() {
    // Переопрделение метода род. класса на то что данные входящие могут быть пустыми
    override fun onCreate(savedInstanceState: Bundle?) {

        // Вызов род. метода для правильной инициализации Activity
        super.onCreate(savedInstanceState)

        // Метод, который устанавливает Compose-интерфейс для этой Activity
        setContent {
            // Установка цветовой темной темы
            MaterialTheme(
                colorScheme = darkColorScheme()
            ) {
                PomodoroApp()
            }
        }
    }
}
