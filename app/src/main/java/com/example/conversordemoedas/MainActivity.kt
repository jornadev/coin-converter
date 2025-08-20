package com.example.conversordemoedas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.conversordemoedas.ui.theme.ConversorDeMoedasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ConversorDeMoedasTheme {
                ConversorScreen()
            }
        }
    }
}

@Composable
fun ConversorScreen() {
    var valorEntrada by remember { mutableStateOf("") }
    var moedaOrigem by remember { mutableStateOf("BRL") }
    var moedaDestino by remember { mutableStateOf("USD") }
    var resultado by remember { mutableStateOf("") }

    val taxasCambio = mapOf(
        "BRL" to 1.0,
        "USD" to 0.20,
        "EUR" to 0.18,
        "ARS" to 36.5
    )

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Conversor de Moedas", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = valorEntrada,
            onValueChange = { valorEntrada = it },
            label = { Text("Valor") },
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DropdownMenuCurrency(
                label = "De:",
                selected = moedaOrigem,
                onSelected = { moedaOrigem = it }
            )
            DropdownMenuCurrency(
                label = "Para:",
                selected = moedaDestino,
                onSelected = { moedaDestino = it }
            )
        }

        Button(onClick = {
            val valor = valorEntrada.toDoubleOrNull()
            if (valor != null) {
                val taxaOrigem = taxasCambio[moedaOrigem] ?: 1.0
                val taxaDestino = taxasCambio[moedaDestino] ?: 1.0
                val valorEmBRL = valor / taxaOrigem
                val convertido = valorEmBRL * taxaDestino
                resultado = "%.2f %s = %.2f %s".format(valor, moedaOrigem, convertido, moedaDestino)
            } else {
                resultado = "Digite um valor válido."
            }
        }) {
            Text("Converter")
        }

        if (resultado.isNotEmpty()) {
            Text(resultado, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun DropdownMenuCurrency(
    label: String,
    selected: String,
    onSelected: (String) -> Unit
) {
    val moedas = listOf("BRL", "USD", "EUR", "ARS")
    var expanded by remember { mutableStateOf(false) }

    Column {
        Text(label)
        Box {
            OutlinedButton(onClick = { expanded = true }) {
                Text(selected)
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                moedas.forEach { moeda ->
                    DropdownMenuItem(
                        text = { Text(moeda) },
                        onClick = {
                            onSelected(moeda)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ConversorPreview() {
    ConversorDeMoedasTheme {
        ConversorScreen()
    }
}
