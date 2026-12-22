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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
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

private fun money(value: Double): String {
    return String.format(Locale.US, "%,.4f", value)
}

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
                    "Simulated purchase: " + money(spend) + " USD"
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
                    "Simulated profit: " + money(profit) + " USD"
                )
            )
        }
    }
}

suspend fun fetchPrices(): List<CryptoCoin> =
    withContext(Dispatchers.IO) {

        val ids = listOf(
            "bitcoin",
            "ethereum",
            "solana",
            "ripple",
            "dogecoin"
        )

        val address =
            "https://api.coingecko.com/api/v3/simple/price" +
            "?ids=${ids.joinToString(",")}" +
            "&vs_currencies=usd" +
            "&include_24hr_change=true"

        val connection =
            URL(address).openConnection() as HttpURLConnection

        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        try {
            val response = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            val json = JSONObject(response)

            val names = listOf(
                Triple("bitcoin", "Bitcoin", "BTC"),
                Triple("ethereum", "Ethereum", "ETH"),
                Triple("solana", "Solana", "SOL"),
                Triple("ripple", "XRP", "XRP"),
                Triple("dogecoin", "Dogecoin", "DOGE")
            )

            names.map { (id, name, symbol) ->
                val data = json.getJSONObject(id)

                CryptoCoin(
                    id = id,
                    name = name,
                    symbol = symbol,
                    price = data.getDouble("usd"),
                    change = data.optDouble(
                        "usd_24h_change",
                        0.0
                    )
                )
            }
        } finally {
            connection.disconnect()
        }
    }
    
      private val CryptoProColors = darkColorScheme(
    primary = Color(0xFF00E5A0),
    onPrimary = Color(0xFF002A1E),
    secondary = Color(0xFF80CBC4),
    background = Color(0xFF080D12),
    surface = Color(0xFF121B24),
    surfaceVariant = Color(0xFF1C2933),
    onBackground = Color(0xFFF0F5F4),
    onSurface = Color(0xFFF0F5F4),
    error = Color(0xFFFF6B6B)
)

      private val CryptoProTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 14.sp
    )
)
                      
             class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CryptoBotProScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CryptoBotProScreen() {

    val bot = remember { PaperBot() }

        val context = androidx.compose.ui.platform.LocalContext.current

    val backgroundPrefs = remember {
        context.getSharedPreferences(
            "crypto_settings",
            android.content.Context.MODE_PRIVATE
        )
    }

    var backgroundEnabled by remember {
        mutableStateOf(
            backgroundPrefs.getBoolean("enabled", false)
        )
    }

    var batteryMode by remember {
        mutableStateOf(
            BatteryMode.valueOf(
                backgroundPrefs.getString("mode", "BALANCED")
                    ?: "BALANCED"
            )
        )
    }

    var wifiOnly by remember {
        mutableStateOf(
            backgroundPrefs.getBoolean("wifi_only", false)
        )
    }

    var running by remember {
        mutableStateOf(false)
    }

    var coins by remember {
        mutableStateOf<List<CryptoCoin>>(emptyList())
    }

    var status by remember {
        mutableStateOf("Connecting...")
    }

    val favourites = remember {
        mutableStateListOf("bitcoin", "ethereum")
    }

    val history = remember {
        mutableStateListOf<Double>()
    }

    LaunchedEffect(Unit) {
        while (true) {
            try {
                val latest = fetchPrices()

                coins = latest
                status = "Market connected"

                val bitcoin = latest.firstOrNull {
                    it.id == "bitcoin"
                }

                if (bitcoin != null) {
                    history.add(bitcoin.price)

                    if (history.size > 30) {
                        history.removeAt(0)
                    }
                }

            } catch (e: Exception) {
                status = "Market unavailable. Retrying..."
            }

            delay(60000)
        }
    }

    LaunchedEffect(running) {
        while (running) {
            delay(1500)
            bot.tick()
        }
    }

   MaterialTheme(
    colorScheme = CryptoProColors,
    typography = CryptoProTypography
) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "CryptoBotAI Pro",
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                "Live Markets + Paper Trading",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                )
            }
        ) { padding ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                item {
                    Text(
                        "Live Crypto Market",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        status,
                        style = MaterialTheme.typography.bodySmall
                    )

                    Text(
                        "Prices supplied by CoinGecko",
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                if (coins.isEmpty()) {
                    item {
                        Text("Waiting for market prices...")
                    }
                }

                items(coins, key = { it.id }) { coin ->
                    Card {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    coin.name,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(coin.symbol)
                            }

                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    "$" + priceText(coin.price),
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    String.format(
                                        Locale.US,
                                        "%+.2f%%",
                                        coin.change
                                    ),
                                    color = if (coin.change >= 0)
                                        Color.Green
                                    else
                                        Color.Red
                                )
                            }

                            TextButton(
                                onClick = {
                                    if (favourites.contains(coin.id)) {
                                        favourites.remove(coin.id)
                                    } else {
                                        favourites.add(coin.id)
                                    }
                                }
                            ) {
                                Text(
                                    if (favourites.contains(coin.id))
                                        "★"
                                    else
                                        "☆"
                                )
                            }
                        }
                    }
                }

                                item {
                    Text(
                        "My Watchlist",
                        style = MaterialTheme.typography.titleMedium
                    )

                    val selected = coins.filter {
                        favourites.contains(it.id)
                    }

                    if (selected.isEmpty()) {
                        Text("Tap a star to add a coin.")
                    } else {
                        Text(
                            selected.joinToString(" • ") {
                                it.symbol
                            }
                        )
                    }
                }

                item {
                    Text(
                        "Bitcoin Price History",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Card {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            if (history.size < 2) {
                                Text(
                                    "Chart appears after two updates."
                                )
                            } else {
                                PriceChart(history.toList())
                            }

                            Text(
                                "Samples collected while the app is open.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                                item {
                    HorizontalDivider()

                    Text(
                        "Background Monitoring",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Card {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Enable background monitoring",
                                    modifier = Modifier.weight(1f)
                                )

                                Switch(
                                    checked = backgroundEnabled,
                                    onCheckedChange = { enabled ->
                                        backgroundEnabled = enabled

                                        backgroundPrefs.edit()
                                            .putBoolean("enabled", enabled)
                                            .apply()

                                        if (enabled) {
                                            CryptoBackgroundScheduler.start(
                                                context,
                                                batteryMode,
                                                wifiOnly
                                            )
                                        } else {
                                            CryptoBackgroundScheduler.stop(context)
                                        }
                                    }
                                )
                            }

                            Text(
                                "Battery-saving mode",
                                fontWeight = FontWeight.Bold
                            )

                            BatteryMode.entries.forEach { mode ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = batteryMode == mode,
                                        onClick = {
                                            batteryMode = mode

                                            backgroundPrefs.edit()
                                                .putString("mode", mode.name)
                                                .apply()

                                            if (backgroundEnabled) {
                                                CryptoBackgroundScheduler.start(
                                                    context,
                                                    batteryMode,
                                                    wifiOnly
                                                )
                                            }
                                        }
                                    )

                                    Text(
                                        "${mode.name} - ${mode.intervalMinutes} minutes"
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Wi-Fi only",
                                    modifier = Modifier.weight(1f)
                                )

                                Switch(
                                    checked = wifiOnly,
                                    onCheckedChange = { enabled ->
                                        wifiOnly = enabled

                                        backgroundPrefs.edit()
                                            .putBoolean("wifi_only", enabled)
                                            .apply()

                                        if (backgroundEnabled) {
                                            CryptoBackgroundScheduler.start(
                                                context,
                                                batteryMode,
                                                wifiOnly
                                            )
                                        }
                                    }
                                )
                            }

                            Text(
                                "Background updates may be delayed " +
                                "by Android to conserve battery.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }

                item {
                    HorizontalDivider()

                    Text(
                        "Paper Trading Bot",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "SIMULATION ONLY - NO REAL ORDERS",
                        color = MaterialTheme.colorScheme.tertiary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (running) "Running" else "Stopped",
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                running = !running
                            }
                        ) {
                            Text(
                                if (running) "Stop" else "Start"
                            )
                        }
                    }
                }

                item {
                    Text(
                        "Simulated Portfolio",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        MetricCard(
                            "Cash",
                            "$" + money(bot.cash),
                            Modifier.weight(1f)
                        )

                        MetricCard(
                            "Position",
                            money(bot.quantity),
                            Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(8.dp))

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        MetricCard(
                            "Realised P/L",
                            "$" + money(bot.realizedProfit),
                            Modifier.weight(1f)
                        )

                        MetricCard(
                            "Cycles",
                            bot.cycles.toString(),
                            Modifier.weight(1f)
                        )
                    }
                }

                                item {
                    Text(
                        "Paper Trade History",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (bot.history.isEmpty()) {
                    item {
                        Text("No simulated trades yet.")
                    }
                } else {
                    items(bot.history.take(20)) { trade ->
                        Card {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp)
                            ) {
                                Text(
                                    trade.action,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(trade.note)

                                Text(
                                    "$" + money(trade.price)
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        "Market prices are informational. " +
                        "The paper bot uses simulated prices, " +
                        "not live exchange execution. " +
                        "No AI predictions or real trades are enabled.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun PriceChart(prices: List<Double>) {

    val lineColor = MaterialTheme.colorScheme.primary

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        if (prices.size < 2) return@Canvas

        val minimum = prices.minOrNull() ?: return@Canvas
        val maximum = prices.maxOrNull() ?: return@Canvas

        val range = (maximum - minimum)
            .coerceAtLeast(0.000001)

        val points = prices.mapIndexed { index, value ->
            Offset(
                x = size.width * index / (prices.size - 1),
                y = size.height *
                    (1f - ((value - minimum) / range).toFloat())
            )
        }

        for (i in 0 until points.lastIndex) {
            drawLine(
                color = lineColor,
                start = points[i],
                end = points[i + 1],
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier) {
        Column(
            Modifier.padding(12.dp)
        ) {
            Text(
                label,
                style = MaterialTheme.typography.labelSmall
            )

            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
