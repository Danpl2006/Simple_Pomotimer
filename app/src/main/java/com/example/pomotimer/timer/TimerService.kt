package com.example.pomotimer.timer

import com.example.pomotimer.data.LocaleHelper
import com.example.pomotimer.R
import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.pomotimer.MainActivity

class TimerService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        TimerEngine.init(this)
        TimerEngine.onChange = ::render
        when (intent?.action) {
            "toggle" -> TimerEngine.toggle()
            "reset" -> TimerEngine.reset()
        }
        render()
        return START_NOT_STICKY
    }

    private fun render() {
        val type = if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0
        ServiceCompat.startForeground(this, 1, buildNotification(), type)
        if (!TimerEngine.hasSession) {
            TimerEngine.onChange = null
            ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun buildNotification(): Notification {
        val res = LocaleHelper.wrap(this)
        if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("timer", res.getString(R.string.notif_channel), NotificationManager.IMPORTANCE_LOW)
            )
        }
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE
        )
        val running = TimerEngine.isRunning
        val builder = NotificationCompat.Builder(this, "timer")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(res.getString(if (TimerEngine.isWorkPhase) R.string.notif_work else R.string.notif_break))
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .addAction(0, res.getString(if (running) R.string.pause else R.string.resume), action("toggle", 1))
            .addAction(0, res.getString(R.string.reset), action("reset", 2))

        if (running) {
            // Отсчёт в шторке рисует сама система
            builder.setWhen(System.currentTimeMillis() + TimerEngine.millisLeft)
                .setShowWhen(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
        } else {
            val s = TimerEngine.timeLeftSeconds
            builder.setShowWhen(false)
                .setContentText(res.getString(R.string.notif_paused, "%02d:%02d".format(s / 60, s % 60)))
        }
        return builder.build()
    }

    private fun action(name: String, code: Int) = PendingIntent.getService(
        this, code,
        Intent(this, TimerService::class.java).setAction(name),
        PendingIntent.FLAG_IMMUTABLE
    )
}
