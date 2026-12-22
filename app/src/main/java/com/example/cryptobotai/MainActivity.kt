package com.example.cryptobotai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.random.Random

data class Trade(val action: String, val price: Double, val note: String)

class PaperBot {
    var cash = 1.00
    var quantity = 0.0
    var entry = 0.0
    var realizedProfit = 0.0
    var currentPrice = 0.50
    var cycles = 0
    val history = mutableListOf<Trade>()

    fun tick() {
        // Simulated market movement only. No exchange connection or real orders.
        currentPrice = (currentPrice * (1.0 + Random.nextDouble(-0.0015, 0.0018)))
            .coerceAtLeast(0.01)
        if (quantity == 0.0 && cash >= 0.10) {
            val spend = cash
            quantity = spend / currentPrice
            entry = currentPrice
            cash = 0.0
            history.add(0, Trade("PAPER BUY", currentPrice, "Used simulated \$${money(spend)}"))
        } else if (quantity > 0.0 && currentPrice >= entry + 0.01) {
            val proceeds = quantity * currentPrice
            val basis = quantity * entry
            val profit = proceeds - basis
            realizedProfit += profit
            cash = proceeds - profit // recycle original simulated principal
            quantity = 0.0
            cycles++
            history.add(0, Trade("PAPER SELL", currentPrice,
                "Profit \$${money(profit)} • principal recycled"))
        }
    }
}

private fun money(v: Double) = "%,.4f".format(v)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CryptoBotScreen() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoBotScreen() {
    val bot = remember { PaperBot() }
    var running by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(running) {
        while (running) {
            delay(1500)
            bot.tick()
            refresh++
        }
    }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(title = {
                    Column {
                        Text("CryptoBot AI", fontWeight = FontWeight.Bold)
                        Text("Penny Trader • PAPER MODE", style = MaterialTheme.typography.labelSmall)
                    }
                })
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(Modifier.padding(16.dp)) {
                            Text("SIMULATED TRADING ONLY", color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Bold)
                            Text("No real money, exchange accounts, or withdrawals are connected.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item {
                    Text("Bot status", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (running) "Running simulation" else "Stopped",
                            modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold)
                        Button(onClick = { running = !running }) {
                            Icon(if (running) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (running) "Stop" else "Start")
                        }
                    }
                }
                item {
                    Text("Portfolio", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard("Simulated cash", "\$${money(bot.cash)}", Modifier.weight(1f))
                        MetricCard("Open position", money(bot.quantity), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricCard("Realized P/L", "\$${money(bot.realizedProfit)}", Modifier.weight(1f))
                        MetricCard("Completed cycles", bot.cycles.toString(), Modifier.weight(1f))
                    }
                }
                item {
                    Text("Strategy settings", style = MaterialTheme.typography.titleMedium)
                    Card {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SettingLine("Starting simulated principal", "\$1.00")
                            SettingLine("Sell trigger", "+\$0.01 per coin")
                            SettingLine("After sale", "Recycle principal; record profit")
                            SettingLine("Trading cadence", "Every 1.5 seconds (simulation)")
                            SettingLine("Exchange fees", "Not modeled in this demo")
                        }
                    }
                }
                item { Text("Latest activity", style = MaterialTheme.typography.titleMedium) }
                if (bot.history.isEmpty()) {
                    item { Text("No trades yet. Start the paper bot to generate simulated trades.") }
                } else {
                    items(bot.history.take(20)) { trade ->
                        Card {
                            Row(Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(trade.action, fontWeight = FontWeight.Bold)
                                    Text(trade.note, style = MaterialTheme.typography.bodySmall)
                                }
                                Text("\$${money(trade.price)}")
                            }
                        }
                    }
                }
                item {
                    Text("Important: this is a starter paper-trading demo, not an AI predictor or live trading product. The displayed market is randomly simulated. Live exchange trading, secure API-key storage, fee-aware execution, withdrawal controls, and compliance checks must be implemented and tested before real funds are used.",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SettingLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
