package com.example.desafiocoinvert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                CoinvertApp()
            }
        }
    }
}

data class CurrencyOption(
    val code: String,
    val name: String,
    val symbol: String
)

@Composable
fun CoinvertApp() {
    val currencies = listOf(
        CurrencyOption("BRL", "Real", "🇧🇷"),
        CurrencyOption("USD", "Dólar", "🇺🇸"),
        CurrencyOption("EUR", "Euro", "🇪🇺"),
        CurrencyOption("GBP", "Libra", "🇬🇧"),
        CurrencyOption("BTC", "Bitcoin", "₿")
    )

    var valorTexto by remember { mutableStateOf("") }
    var moedaBase by remember { mutableStateOf(currencies.first()) }
    var cotacoes by remember { mutableStateOf<Map<String, CurrencyResponse>>(emptyMap()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }

    fun carregarCotacoes() {
        carregando = true
        erro = null
    }

    LaunchedEffect(carregando) {
        if (carregando) {
            try {
                cotacoes = RetrofitClient.api.getCurrencies()
                erro = null
            } catch (e: Exception) {
                erro = "Não foi possível carregar as cotações."
            } finally {
                carregando = false
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0B0017)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "Coinvert",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Conversor de moedas com cotações em tempo real.",
                color = Color(0xFFB9AFC8),
                fontSize = 16.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF21112F)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Moeda base",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currencies.take(3).forEach { currency ->
                            CurrencyChip(
                                currency = currency,
                                selected = moedaBase.code == currency.code,
                                onClick = { moedaBase = currency },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currencies.drop(3).forEach { currency ->
                            CurrencyChip(
                                currency = currency,
                                selected = moedaBase.code == currency.code,
                                onClick = { moedaBase = currency },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            OutlinedTextField(
                value = valorTexto,
                onValueChange = { novoValor ->
                    valorTexto = novoValor.filter {
                        it.isDigit() || it == ',' || it == '.'
                    }
                },
                label = {
                    Text(
                        text = "Valor em ${moedaBase.name}",
                        color = Color(0xFFB9AFC8)
                    )
                },
                placeholder = {
                    Text(
                        text = "Ex: 1000",
                        color = Color(0xFF7E6A92)
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(
                    color = Color.White,
                    fontSize = 20.sp
                ),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color(0xFF9E7BFF),
                    unfocusedIndicatorColor = Color(0xFF7E6A92),
                    cursorColor = Color(0xFF9E7BFF)
                )
            )

            when {
                carregando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF9E7BFF)
                        )
                    }
                }

                erro != null -> {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFF2A1238)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = erro ?: "",
                                color = Color.White,
                                fontSize = 16.sp
                            )

                            Button(
                                onClick = { carregarCotacoes() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF9E7BFF)
                                )
                            ) {
                                Text("Tentar novamente")
                            }
                        }
                    }
                }

                else -> {
                    val valorBase = valorTexto
                        .replace(",", ".")
                        .toDoubleOrNull() ?: 0.0

                    val taxasEmBrl = mapOf(
                        "BRL" to 1.0,
                        "USD" to (cotacoes["USDBRL"]?.bid?.toDoubleOrNull() ?: 0.0),
                        "EUR" to (cotacoes["EURBRL"]?.bid?.toDoubleOrNull() ?: 0.0),
                        "GBP" to (cotacoes["GBPBRL"]?.bid?.toDoubleOrNull() ?: 0.0),
                        "BTC" to (cotacoes["BTCBRL"]?.bid?.toDoubleOrNull() ?: 0.0)
                    )

                    val taxaBase = taxasEmBrl[moedaBase.code] ?: 0.0
                    val valorEmBrl = valorBase * taxaBase

                    Text(
                        text = "Convertendo de ${moedaBase.symbol} ${moedaBase.name}",
                        color = Color(0xFFB9AFC8),
                        fontSize = 15.sp
                    )

                    currencies
                        .filter { it.code != moedaBase.code }
                        .forEach { destino ->
                            val taxaDestino = taxasEmBrl[destino.code] ?: 0.0
                            val resultado = if (taxaDestino > 0) valorEmBrl / taxaDestino else 0.0

                            CurrencyResultCard(
                                currency = destino,
                                value = resultado,
                                quote = taxaDestino
                            )
                        }

                    Button(
                        onClick = { carregarCotacoes() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9E7BFF)
                        )
                    ) {
                        Text("Atualizar cotações")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun CurrencyChip(
    currency: CurrencyOption,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) Color(0xFF9E7BFF) else Color(0xFF2A1238)
    val borderColor = if (selected) Color(0xFFBFA3FF) else Color(0xFF3C2550)

    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(50)
            )
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(50)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${currency.symbol} ${currency.code}",
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun CurrencyResultCard(
    currency: CurrencyOption,
    value: Double,
    quote: Double
) {
    val formatoReal = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    val resultado = if (currency.code == "BTC") {
        String.format(Locale.US, "%.8f", value)
    } else {
        String.format(Locale.US, "%.2f", value)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF21112F)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${currency.symbol} ${currency.name}",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = currency.code,
                    color = Color(0xFFBFA3FF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF3C2550))
            )

            Text(
                text = "$resultado ${currency.code}",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Cotação em BRL: ${formatoReal.format(quote)}",
                color = Color(0xFFB9AFC8),
                fontSize = 14.sp
            )
        }
    }
}