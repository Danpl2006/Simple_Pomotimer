package com.example.pomotimer.ui.timer

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.pomotimer.timer.TimerEngine

class TimerViewModel(application: Application) : AndroidViewModel(application) {
    init { TimerEngine.init(application) }

    val workMinutes get() = TimerEngine.workMinutes
    val breakMinutes get() = TimerEngine.breakMinutes
    val cyclesTarget get() = TimerEngine.cyclesTarget
    val timeLeftSeconds get() = TimerEngine.timeLeftSeconds
    val isRunning get() = TimerEngine.isRunning
    val isWorkPhase get() = TimerEngine.isWorkPhase
    val cyclesCompleted get() = TimerEngine.cyclesCompleted

    fun toggle() { TimerEngine.toggle() }
    fun reset() = TimerEngine.reset()
    fun saveSettings(work: Int, rest: Int, cycles: Int) =
        TimerEngine.saveSettings(work, rest, cycles)
}

