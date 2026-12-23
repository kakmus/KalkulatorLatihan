package com.example.kalkulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@Composable
fun CalculatorScreen() {
    var display by remember { mutableStateOf("0") }
    var storedValue by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetNext by remember { mutableStateOf(false) }

    fun formatNumber(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        val symbols = DecimalFormatSymbols(Locale.US)
        val df = DecimalFormat("0.########", symbols)
        return df.format(value)
    }

    fun compute(a: Double, b: Double, op: String): Double = when (op) {
        "+" -> a + b
        "-" -> a - b
        "×" -> a * b
        "÷" -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun onDigit(digit: String) {
        if (display == "Error" || resetNext) {
            display = if (digit == ".") "0." else digit
            resetNext = false
            return
        }
        if (digit == "." && display.contains(".")) return
        display = if (display == "0" && digit != ".") digit else display + digit
    }

    fun onOperator(op: String) {
        val current = display.toDoubleOrNull() ?: return
        if (storedValue == null) {
            storedValue = current
        } else if (!resetNext && pendingOp != null) {
            val result = compute(storedValue!!, current, pendingOp!!)
            display = formatNumber(result)
            storedValue = result.takeIf { !it.isNaN() }
        }
        pendingOp = op
        resetNext = true
    }

    fun onEquals() {
        val current = display.toDoubleOrNull() ?: return
        val prev = storedValue
        val op = pendingOp
        if (prev != null && op != null) {
            val result = compute(prev, current, op)
            display = formatNumber(result)
            storedValue = null
            pendingOp = null
            resetNext = true
        }
    }

    fun onClear() {
        display = "0"
        storedValue = null
        pendingOp = null
        resetNext = false
    }

    fun onBackspace() {
        if (display == "Error" || resetNext) {
            onClear()
            return
        }
        display = if (display.length > 1) display.dropLast(1) else "0"
    }

    val rows = listOf(
        listOf("C", "⌫", "÷"),
        listOf("7", "8", "9", "×"),
        listOf("4", "5", "6", "-"),
        listOf("1", "2", "3", "+"),
        listOf("0", ".", "=")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = pendingOp?.let { "${formatNumber(storedValue ?: 0.0)} $it" } ?: "",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = display,
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { label ->
                    val isOp = label in listOf("÷", "×", "-", "+", "=")
                    Button(
                        onClick = {
                            when (label) {
                                "C" -> onClear()
                                "⌫" -> onBackspace()
                                "=" -> onEquals()
                                "+", "-", "×", "÷" -> onOperator(label)
                                else -> onDigit(label)
                            }
                        },
                        modifier = Modifier
                            .weight(if (label == "0") 2f else 1f)
                            .height(64.dp),
                        colors = if (isOp) {
                            ButtonDefaults.buttonColors()
                        } else {
                            ButtonDefaults.filledTonalButtonColors()
                        }
                    ) {
                        Text(label, fontSize = 22.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}