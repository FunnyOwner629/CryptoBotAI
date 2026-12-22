package com.example.cryptobotai

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

enum class BatteryMode(
    val intervalMinutes: Long
) {
    ECO(60),
    BALANCED(30),
    ACTIVE(1)
}

object CryptoBackgroundScheduler {

    private const val WORK_NAME = "crypto_market_monitor"

    fun start(
        context: Context,
        mode: BatteryMode,
        wifiOnly: Boolean = false
    ) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (wifiOnly)
                    NetworkType.UNMETERED
                else
                    NetworkType.CONNECTED
            )
            .setRequiresBatteryNotLow(true)
            .build()

        val request =
            PeriodicWorkRequestBuilder<CryptoBackgroundWorker>(
                mode.intervalMinutes,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                request
            )
    }

    fun stop(context: Context) {
        WorkManager.getInstance(context)
            .cancelUniqueWork(WORK_NAME)
    }
}
