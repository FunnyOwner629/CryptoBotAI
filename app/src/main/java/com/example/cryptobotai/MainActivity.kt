package com.example.cryptobotai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.random.Random

data class CryptoCoin(
    val id: String,
    val name: String,
    val symbol: String,
    val price: Double,
    val change: Double
)

data class Trade(
    val action: String,
    val price: Double,
    val note: String
)

private fun money(value: Double): String =
    String.format(Locale.US, "%,.4f", value)

private fun priceText(value: Double): String {
    return if (value < 1.0) {
        String.format(Locale.US, "%,.6f", value)
    } else {
        String.format(Locale.US, "%,.2f", value)
    }
}

class PaperBot {
    var cash by mutableDoubleStateOf(1.0)
    var quantity by mutableDoubleStateOf(0.0)
    var entry by mutableDoubleStateOf(0.0)
    var realizedProfit by mutableDoubleStateOf(0.0)
    var currentPrice by mutableDoubleStateOf(0.50)
    var cycles by mutableIntStateOf(0)

    val history = mutableStateListOf<Trade>()

    fun tick() {
        currentPrice = (
            currentPrice *
                (1.0 + Random.nextDouble(-0.0015, 0.0018))
            ).coerceAtLeast(0.01)

        if (quantity == 0.0 && cash >= 0.10) {
            val spend = cash
            quantity = spend / currentPrice
            entry = currentPrice
            cash = 0.0

            history.add(
                0,
                Trade(
                    "PAPER BUY",
                    currentPrice,
                    "Simulated purchase: $${money(spend)}"
                )
            )
        } else if (
            quantity > 0.0 &&
            currentPrice >= entry + 0.01
        ) {
            val proceeds = quantity * currentPrice
            val basis = quantity * entry
            val profit = proceeds - basis

            realizedProfit += profit
            cash = basis
            quantity = 0.0
            cycles++

            history.add(
                0,
                Trade(
                    "PAPER SELL",
                    currentPrice,
                    "Simulated 
