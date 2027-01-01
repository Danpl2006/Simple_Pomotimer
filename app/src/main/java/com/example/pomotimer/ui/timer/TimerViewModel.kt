package com.example.pomotimer.ui.timer

import android.app.Application
import android.media.MediaPlayer
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.pomotimer.data.SettingsRepository
import com.example.pomotimer.data.TimerSettings
import com.example.pomotimer.R

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    var workMinutes by mutableStateOf(25)
        private set
    var breakMinutes by mutableStateOf(5)
        private set
    var cyclesTarget by mutableStateOf(4)
        private set

    var timeLeftSeconds by mutableStateOf(25 * 60)
        private set
    var isRunning by mutableStateOf(false)
        private set
    var isWorkPhase by mutableStateOf(true)
        private set
    var cyclesCompleted by mutableStateOf(0)
        private set

    private var timerJob: Job? = null

    private val repository = SettingsRepository(application)

    // Загружаем сохранённые настройки при запуске
    init {
        viewModelScope.launch {
            val saved = repository.load()
            workMinutes = saved.work
            breakMinutes = saved.rest
            cyclesTarget = saved.cycles
            if (!isRunning) reset()
        }
    }

    fun toggle() {
        isRunning = !isRunning
        timerJob?.cancel()
        if (isRunning) {
            timerJob = viewModelScope.launch {
                while (isRunning) {
                    if (timeLeftSeconds > 0) {
                        delay(1000)
                        timeLeftSeconds--
                    } else {
                        nextPhase()
                    }
                }
            }
        }
    }

    fun reset() {
        timeLeftSeconds = workMinutes * 60
        isWorkPhase = true
        cyclesCompleted = 0
    }

    fun saveSettings(work: Int, rest: Int, cycles: Int) {
        val changed = work != workMinutes || rest != breakMinutes || cycles != cyclesTarget
        workMinutes = work
        breakMinutes = rest
        cyclesTarget = cycles
        if (changed && !isRunning) reset()
        viewModelScope.launch {
            repository.save(TimerSettings(work, rest, cycles))
        }
    }

    private fun nextPhase() {
        playSound()
        if (isWorkPhase) {
            timeLeftSeconds = breakMinutes * 60
            isWorkPhase = false
        } else if (cyclesCompleted + 1 >= cyclesTarget) {
            reset()
            isRunning = false
        } else {
            cyclesCompleted++
            timeLeftSeconds = workMinutes * 60
            isWorkPhase = true
        }
    }

    private fun playSound() {
        try {
            val player = MediaPlayer.create(getApplication<Application>(), R.raw.ding)
            player.setOnCompletionListener { it.release() }
            player.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

