package com.example.cryptobotai

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.ListenableWorker.Result
import kotlinx.coroutines.CancellationException

class CryptoBackgroundWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val prices = fetchPrices()

            val bitcoin = prices.firstOrNull {
                it.id == "bitcoin"
            } ?: return Result.retry()

            val preferences = applicationContext
                .getSharedPreferences(
                    "crypto_background",
                    Context.MODE_PRIVATE
                )

            preferences.edit()
                .putFloat(
                    "last_bitcoin_price",
                    bitcoin.price.toFloat()
                )
                .putLong(
                    "last_update",
                    System.currentTimeMillis()
                )
                .apply()

            Result.success()

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
