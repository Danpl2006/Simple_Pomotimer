package com.example.pomotimer.timer

import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.PowerManager
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.example.pomotimer.R
import com.example.pomotimer.data.SettingsRepository
import com.example.pomotimer.data.TimerSettings
import kotlinx.coroutines.*

// Один на всё приложение, поэтому живёт дольше экрана
object TimerEngine {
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
    var hasSession = false   // таймер запущен или на паузе
        private set

    var onChange: (() -> Unit)? = null   // сообщает сервису об изменениях

    private lateinit var app: Context
    private lateinit var repository: SettingsRepository
    private lateinit var wakeLock: PowerManager.WakeLock
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var job: Job? = null
    private var phaseEndMillis = 0L

    val millisLeft: Long
        get() = if (isRunning) (phaseEndMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0)
        else timeLeftSeconds * 1000L

    fun init(context: Context) {
        if (::app.isInitialized) return
        app = context.applicationContext
        repository = SettingsRepository(app)
        wakeLock = (app.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Pomotimer:timer")
            .apply { setReferenceCounted(false) }
        scope.launch {
            val saved = repository.load()
            workMinutes = saved.work
            breakMinutes = saved.rest
            cyclesTarget = saved.cycles
            if (!hasSession) resetState()
        }
    }

    fun toggle() = if (isRunning) pause() else start()

    fun reset() {
        job?.cancel()
        releaseWakeLock()
        resetState()
        onChange?.invoke()
    }

    fun saveSettings(work: Int, rest: Int, cycles: Int) {
        val changed = work != workMinutes || rest != breakMinutes || cycles != cyclesTarget
        workMinutes = work
        breakMinutes = rest
        cyclesTarget = cycles
        if (changed && !isRunning) reset()
        scope.launch { repository.save(TimerSettings(work, rest, cycles)) }
    }

    private fun start() {
        isRunning = true
        hasSession = true
        startPhaseClock()
        ContextCompat.startForegroundService(app, Intent(app, TimerService::class.java))
        job = scope.launch {
            while (isRunning) {
                val left = millisLeft
                if (left > 0) {
                    timeLeftSeconds = ((left + 999) / 1000).toInt()
                    delay(200)
                } else {
                    nextPhase()
                    if (isRunning) startPhaseClock()
                    onChange?.invoke()
                }
            }
        }
        onChange?.invoke()
    }

    private fun pause() {
        timeLeftSeconds = ((millisLeft + 999) / 1000).toInt()
        isRunning = false
        job?.cancel()
        releaseWakeLock()
        onChange?.invoke()
    }

    private fun startPhaseClock() {
        val duration = timeLeftSeconds * 1000L
        phaseEndMillis = SystemClock.elapsedRealtime() + duration
        wakeLock.acquire(duration + 5000)
    }

    private fun releaseWakeLock() {
        if (wakeLock.isHeld) wakeLock.release()
    }

    private fun resetState() {
        isRunning = false
        hasSession = false
        isWorkPhase = true
        cyclesCompleted = 0
        timeLeftSeconds = workMinutes * 60
    }

    private fun nextPhase() {
        playSound()
        if (isWorkPhase) {
            isWorkPhase = false
            timeLeftSeconds = breakMinutes * 60
        } else if (cyclesCompleted + 1 >= cyclesTarget) {
            resetState()
        } else {
            cyclesCompleted++
            isWorkPhase = true
            timeLeftSeconds = workMinutes * 60
        }
    }

    private fun playSound() {
        try {
            val player = MediaPlayer.create(app, R.raw.ding)
            player.setOnCompletionListener { it.release() }
            player.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

