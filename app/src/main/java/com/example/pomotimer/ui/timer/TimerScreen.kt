package com.example.pomotimer.ui.timer

import androidx.compose.ui.res.stringResource
import com.example.pomotimer.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pomotimer.ui.theme.AppGreen
import com.example.pomotimer.ui.theme.AppGreenLight
import com.example.pomotimer.ui.theme.AppRed

private data class Preset(val name: Int, val work: Int, val rest: Int, val cycles: Int)

private val presets = listOf(
    Preset(R.string.preset_short, 15, 3, 2),
    Preset(R.string.preset_standard, 25, 5, 4),
    Preset(R.string.preset_long, 45, 15, 3),
    Preset(R.string.preset_focus, 50, 10, 2)
)

@Composable
fun TimerScreen(viewModel: TimerViewModel) {
    val isRunning = viewModel.isRunning
    var presetsOpen by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(if (viewModel.isWorkPhase) R.string.phase_work else R.string.phase_break),
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = String.format(
                "%02d:%02d",
                viewModel.timeLeftSeconds / 60,
                viewModel.timeLeftSeconds % 60
            ),
            fontSize = 88.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            BigButton(
                text = stringResource(if (isRunning) R.string.pause else R.string.start),
                color = if (isRunning) AppRed else AppGreen,
                onClick = { viewModel.toggle() },
                modifier = Modifier.weight(1f)
            )
            if (!isRunning) {
                BigButton(
                    text = stringResource(R.string.reset),
                    color = AppRed,
                    onClick = { viewModel.reset() },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(R.string.cycles_done, viewModel.cyclesCompleted, viewModel.cyclesTarget),
            fontSize = 18.sp
        )

        if (!isRunning) {
            Spacer(Modifier.height(16.dp))

            TextButton(onClick = { presetsOpen = !presetsOpen }) {
                Text(
                    text = (if (presetsOpen) "▲  " else "▼  ") + stringResource(R.string.modes),
                    fontSize = 18.sp,
                    color = Color.White
                )
            }

            if (presetsOpen) {
                presets.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { preset ->
                            PresetTile(
                                preset = preset,
                                selected = preset.work == viewModel.workMinutes &&
                                        preset.rest == viewModel.breakMinutes &&
                                        preset.cycles == viewModel.cyclesTarget,
                                onClick = {
                                    viewModel.saveSettings(preset.work, preset.rest, preset.cycles)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BigButton(text: String, color: Color, onClick: () -> Unit, modifier: Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(32.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White)
    ) {
        Text(text, fontSize = 26.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PresetTile(preset: Preset, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    OutlinedCard(
        onClick = onClick,
        modifier = modifier.heightIn(min = 110.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) AppGreenLight else Color.Gray
        ),
        colors = CardDefaults.outlinedCardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(stringResource(preset.name), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.tile_work, preset.work), fontSize = 14.sp)
            Text(stringResource(R.string.tile_break, preset.rest), fontSize = 14.sp)
            Text(stringResource(R.string.tile_cycles, preset.cycles), fontSize = 12.sp, color = Color.Gray)
        }
    }
}
