package com.example.pomotimer.ui.settings

import com.example.pomotimer.timer.TimerEngine
import com.example.pomotimer.data.LocaleHelper
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import android.app.Activity
import androidx.compose.ui.res.stringResource
import com.example.pomotimer.R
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.graphics.Color
import com.example.pomotimer.ui.theme.AppGreen
import com.example.pomotimer.ui.theme.AppGray

@Composable
fun SettingsScreen(
    workMinutes: Int,
    breakMinutes: Int,
    cyclesTarget: Int,
    onSave: (Int, Int, Int) -> Unit
) {
    var workTimeStr by rememberSaveable { mutableStateOf("") }
    var breakTimeStr by rememberSaveable { mutableStateOf("") }
    var cyclesStr by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        NumberField(workTimeStr, { workTimeStr = it }, stringResource(R.string.field_work), 1..180)
        NumberField(breakTimeStr, { breakTimeStr = it }, stringResource(R.string.field_break), 1..60)
        NumberField(cyclesStr, { cyclesStr = it }, stringResource(R.string.field_cycles), 1..20)

        LanguageSwitch()

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                // Пустое поле = оставить текущее значение
                onSave(
                    workTimeStr.toIntOrNull() ?: workMinutes,
                    breakTimeStr.toIntOrNull() ?: breakMinutes,
                    cyclesStr.toIntOrNull() ?: cyclesTarget
                )
                workTimeStr = ""
                breakTimeStr = ""
                cyclesStr = ""
            },
            enabled = isValid(workTimeStr, 1..180) &&
                    isValid(breakTimeStr, 1..60) &&
                    isValid(cyclesStr, 1..20),
            colors = ButtonDefaults.buttonColors(containerColor = AppGreen, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Text(stringResource(R.string.save))
        }

        Button(
            onClick = {
                workTimeStr = ""
                breakTimeStr = ""
                cyclesStr = ""
                onSave(25, 5, 4)
            },
            colors = ButtonDefaults.buttonColors(containerColor = AppGray, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().height(64.dp)
        ) {
            Text(stringResource(R.string.defaults))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.authors), fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.author1), modifier = Modifier.padding(top = 8.dp))
                Text(stringResource(R.string.author2))
            }
        }
    }
}
private fun isValid(text: String, range: IntRange) =
    text.isEmpty() || text.toIntOrNull() in range

@Composable
private fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    range: IntRange
) {
    OutlinedTextField(
        value = value,
        // Пропускаем только цифры, не больше трёх
        onValueChange = { text -> onValueChange(text.filter { it in '0'..'9' }.take(3)) },
        label = { Text(label) },
        isError = !isValid(value, range),
        supportingText = { Text(stringResource(R.string.range, range.first, range.last)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun LanguageSwitch() {
    val context = LocalContext.current
    val current = LocaleHelper.language(context)

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("ru" to "Русский", "en" to "English").forEach { (code, name) ->
            Button(
                onClick = {
                    if (code != current) {
                        LocaleHelper.setLanguage(context, code)
                        TimerEngine.onChange?.invoke() // обновить уведомление
                        (context as? Activity)?.recreate()
                    }
                },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (code == current) Color(0xFF734E4E) else Color(0xFF2E2A2A),
                    contentColor = Color.White
                ),
                modifier = Modifier.weight(1f).height(56.dp)
            ) {
                Text(name, fontSize = 18.sp)
            }
        }
    }
}
