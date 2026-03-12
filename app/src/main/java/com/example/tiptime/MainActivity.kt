/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.tiptime

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiptime.ui.theme.TipTimeTheme
import java.math.BigDecimal
import java.math.MathContext
import java.text.NumberFormat

class ButtonConfig(val color: Color, val content: String, val onClick: () -> Unit){
}
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            TipTimeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    TipTimeLayout()
                }
            }
        }
    }
}

fun eval(expr: String): Double {
    if (expr.isEmpty()) return 0.0
    val replaced = expr.replace("x", "*")
    val tokens = Regex("(?<=[+\\-*/%])|(?=[+\\-*/%])")
        .split(replaced)
        .filter { it.isNotEmpty() }

    val stack = mutableListOf<Double>()
    var op = '+'

    for (t in tokens) {
        when (t) {
            "+", "-", "*", "/", "%" -> op = t[0]
            else -> {
                val num = t.toDouble()
                when (op) {
                    '+' -> stack.add(num)
                    '-' -> stack.add(-num)
                    '*' -> stack[stack.lastIndex] *= num
                    '/' -> stack[stack.lastIndex] /= num
                    '%' -> stack[stack.lastIndex] %= num
                }
            }
        }
    }
    return stack.sum()
}

fun formatResult(value: Double): String {
    if (value.isNaN() || value.isInfinite()) return "Error"
    val rounded = BigDecimal(value).round(MathContext(10)).toDouble()
    return if (rounded == kotlin.math.floor(rounded) && !rounded.isInfinite()) {
        rounded.toLong().toString()
    } else {
        BigDecimal.valueOf(rounded).stripTrailingZeros().toPlainString()
    }
}

fun calculateTip(amount: Double, tipPercent: Double, roundUp: Boolean): String {
    var tip = tipPercent / 100.0 * amount
    if (roundUp) tip = kotlin.math.ceil(tip)
    return NumberFormat.getCurrencyInstance().format(tip)
}
@Composable
fun TipTimeLayout() {
    var expression by remember { mutableStateOf("") }
    var memory by remember { mutableStateOf(0.0) }
    var memoryActive by remember { mutableStateOf(false) }

    val resultText = if (expression.isEmpty()) "0"
    else try { formatResult(eval(expression)) } catch (e: Exception) { "Error" }

    val allButtons = listOf(
        // Memory row
        ButtonConfig(Color(0xFFE6EBEE), "MC", {
            memory = 0.0
            memoryActive = false
        }),
        ButtonConfig(Color(0xFFE6EBEE), "MR", {
            if (memoryActive) {
                expression = formatResult(memory)
            }
        }),
        ButtonConfig(Color(0xFFE6EBEE), "M+", {
            val res = try { eval(expression) } catch (e: Exception) { 0.0 }
            memory += res
            memoryActive = true
        }),
        ButtonConfig(Color(0xFFE6EBEE), "M-", {
            val res = try { eval(expression) } catch (e: Exception) { 0.0 }
            memory -= res
            memoryActive = true
        }),

        ButtonConfig(Color(0xFFE8B5BE), "C", { expression = "" }),
        ButtonConfig(Color(0xFFE6EBEE), "del", { if (expression.isNotEmpty()) expression = expression.dropLast(1) }),
        ButtonConfig(Color(0xFFE6EBEE), "%", { expression += "%" }),
        ButtonConfig(Color(0xFFC8922E), "/", { expression += "/" }),

        ButtonConfig(Color(0xFFE6EBEE), "7", { expression += "7" }),
        ButtonConfig(Color(0xFFE6EBEE), "8", { expression += "8" }),
        ButtonConfig(Color(0xFFE6EBEE), "9", { expression += "9" }),
        ButtonConfig(Color(0xFFC8922E), "x", { expression += "x" }),

        ButtonConfig(Color(0xFFE6EBEE), "4", { expression += "4" }),
        ButtonConfig(Color(0xFFE6EBEE), "5", { expression += "5" }),
        ButtonConfig(Color(0xFFE6EBEE), "6", { expression += "6" }),
        ButtonConfig(Color(0xFFC8922E), "-", { expression += "-" }),

        ButtonConfig(Color(0xFFE6EBEE), "1", { expression += "1" }),
        ButtonConfig(Color(0xFFE6EBEE), "2", { expression += "2" }),
        ButtonConfig(Color(0xFFE6EBEE), "3", { expression += "3" }),
        ButtonConfig(Color(0xFFC8922E), "+", { expression += "+" }),

        ButtonConfig(Color(0xFFE6EBEE), "00", { expression += "00" }),
        ButtonConfig(Color(0xFFE6EBEE), "0", { expression += "0" }),
        ButtonConfig(Color(0xFFE6EBEE), ".", { expression += "." }),
        ButtonConfig(Color(0xFF5BB882), "=", {
            expression = try { formatResult(eval(expression)) } catch (e: Exception) { "Error" }
        })
    )
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Column(
            modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.End).padding(16.dp),

            horizontalAlignment = Alignment.End,
        ) {
            if (memoryActive) {
                Text(
                    fontSize = 14.sp,
                    color = Color(0xFFC8922E),
                    text = "M = ${formatResult(memory)}"
                )
            }
            Text(
                fontSize = 36.sp,
                color = Color.Gray,
                text = expression.ifEmpty { "0" }
            )
            Text(
                fontSize = 48.sp,
                text = resultText
            )
        }
        CalculatorButton(modifier = Modifier, allButtons)

    }
}
@Composable
fun CalculatorButton(modifier: Modifier, buttons: List<ButtonConfig>){
    LazyVerticalGrid(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(buttons) { button ->
            Button(
                content = { Text(
                    text = button.content,
                    fontSize = 24.sp
                ) },
                onClick = button.onClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = button.color,
                    contentColor = Color.Black
                ),
                shape = CircleShape,
                modifier = Modifier.size(90.dp)

            )
        }
    }
}

@Preview(
    name = "1181dp x 234dp",
    showBackground = true,
    widthDp = 1181,
    heightDp = 234
)
@Preview(showBackground = true)
@Composable
fun TipTimeLayoutPreview() {
    TipTimeTheme {
        TipTimeLayout()
    }
}

