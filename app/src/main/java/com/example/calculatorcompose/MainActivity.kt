package com.example.calculatorcompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CalculatorScreen()
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var input by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf<String?>(null) }
    var firstNumber by remember { mutableStateOf<Double?>(null) }

    fun stripTrailingZero(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Display
        Text(
            text = if (input.isEmpty()) "0" else input,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            textAlign = TextAlign.End
        )

        // Buttons
        val buttons = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("0", ".", "=", "+")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { symbol ->
                    CalcButton(
                        text = symbol,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                    ) {
                        when (symbol) {
                            in "0".."9" -> input =
                                if (input == "0") symbol else input + symbol

                            "." -> if (!input.contains(".")) {
                                input = if (input.isEmpty()) "0." else input + "."
                            }

                            in listOf("+", "-", "*", "/") -> {
                                if (input.isNotEmpty()) {
                                    firstNumber = input.toDoubleOrNull()
                                    operator = symbol
                                    input = ""
                                } else if (firstNumber != null) {
                                    operator = symbol
                                }
                            }

                            "=" -> {
                                val second = input.toDoubleOrNull()
                                if (firstNumber != null && operator != null && second != null) {
                                    val result = when (operator) {
                                        "+" -> firstNumber!! + second
                                        "-" -> firstNumber!! - second
                                        "*" -> firstNumber!! * second
                                        "/" -> if (second == 0.0) Double.NaN else firstNumber!! / second
                                        else -> second
                                    }
                                    input = if (result.isNaN()) "Error" else stripTrailingZero(result)
                                    operator = null
                                    firstNumber = null
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clear button
        Button(
            onClick = {
                input = ""
                operator = null
                firstNumber = null
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Clear")
        }
    }
}

@Composable
fun CalcButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .padding(4.dp)
            .clickable { onClick() },
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}
