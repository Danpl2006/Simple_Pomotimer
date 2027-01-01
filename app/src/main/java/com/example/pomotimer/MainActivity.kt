package com.example.pomotimer

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import com.example.pomotimer.ui.PomodoroApp
import androidx.compose.ui.graphics.Color
import com.example.pomotimer.ui.theme.*
import android.content.Context
import com.example.pomotimer.data.LocaleHelper

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleHelper.wrap(newBase))
    }
    // Переопрделение метода род. класса на то что данные входящие могут быть пустыми
    override fun onCreate(savedInstanceState: Bundle?) {

        // Вызов род. метода для правильной инициализации Activity
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }

        // Метод, который устанавливает Compose-интерфейс для этой Activity
        setContent {
            // Установка цветовой темной темы
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = AppGreenLight,
                    secondary = Color.LightGray,
                    secondaryContainer = AppGreen,
                    onSecondaryContainer = Color.White,
                    error = AppRed
                )
            ) {
                PomodoroApp()
            }
        }
    }
}
