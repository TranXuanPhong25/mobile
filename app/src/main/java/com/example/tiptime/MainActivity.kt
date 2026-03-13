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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tiptime.ui.theme.TipTimeTheme
import java.math.BigDecimal
import kotlin.math.abs
import kotlin.math.exp

class ButtonConfig(val color: Color, val content: String, val onClick: () -> Unit) {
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
    var replaced = expr
    if (!expr.last().isDigit()) {
        replaced = expr.dropLast(1)
    }
    if (replaced.first() == '-') {
        replaced = "0$replaced"
    }
    replaced = replaced.replace("x", "*")
    val tokens = Regex("(?<=[-+*/])|(?=[-+*/])")
        .split(replaced)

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

@Composable
fun TipTimeLayout() {
    var expression by remember { mutableStateOf("33333333333") }
    var result = "0"
    if (expression.length == 1 && expression.first() == '-') {
        result = "-";
    } else if (!expression.isEmpty()) {
        val value = eval(expression)
        if (abs(value) > 1e9){
            result = "%.7e".format(value)
        }else{
            result = "%.7f".format(value).trimEnd('0').trimEnd('.').trimEnd(',')
        }

    }
    val calculatorButtons = listOf(
        ButtonConfig(Color(0xFFE8B5BE), "C", { expression = "" }),
        ButtonConfig(
            Color(0xFFE6EBEE),
            "del",
            { if (expression.isNotEmpty()) expression = expression.dropLast(1) }),
        ButtonConfig(
            Color(0xFFE6EBEE),
            "%",
            { expression += if (!expression.isEmpty()) "%" else "" }),
        ButtonConfig(
            Color(0xFFC8922E),
            "/",
            { expression += if (!expression.isEmpty()) "/" else "" }),

        ButtonConfig(Color(0xFFE6EBEE), "7", { expression += "7" }),
        ButtonConfig(Color(0xFFE6EBEE), "8", { expression += "8" }),
        ButtonConfig(Color(0xFFE6EBEE), "9", { expression += "9" }),
        ButtonConfig(
            Color(0xFFC8922E),
            "x",
            { expression += if (!expression.isEmpty()) "x" else "" }),

        ButtonConfig(Color(0xFFE6EBEE), "4", { expression += "4" }),
        ButtonConfig(Color(0xFFE6EBEE), "5", { expression += "5" }),
        ButtonConfig(Color(0xFFE6EBEE), "6", { expression += "6" }),
        ButtonConfig(Color(0xFFC8922E), "-", { expression += "-" }),

        ButtonConfig(Color(0xFFE6EBEE), "1", { expression += "1" }),
        ButtonConfig(Color(0xFFE6EBEE), "2", { expression += "2" }),
        ButtonConfig(Color(0xFFE6EBEE), "3", { expression += "3" }),
        ButtonConfig(
            Color(0xFFC8922E),
            "+",
            { expression += if (!expression.isEmpty()) "+" else "" }),

        ButtonConfig(Color(0xFFE6EBEE), "00", { expression += "00" }),
        ButtonConfig(Color(0xFFE6EBEE), "0", { expression += "0" }),
        ButtonConfig(Color(0xFFE6EBEE), ".", { expression += "." }),
        ButtonConfig(Color(0xFF5BB882), "=", { expression = eval(expression).toString() })
    )
    val scrollState = rememberScrollState()
    LaunchedEffect(expression) {
        scrollState.scrollTo(scrollState.maxValue)
    }
    Column(
        modifier = Modifier
            .statusBarsPadding()
            .safeDrawingPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.weight(1f))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth(Alignment.End)
                .padding(16.dp),

            horizontalAlignment = Alignment.End,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(scrollState),
                contentAlignment = Alignment.CenterEnd


            ) {
                Text(
                    lineHeight = 36.sp,
                    fontSize = 36.sp,
                    color = Color.Gray,
                    text = expression,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Text(
                fontSize = 48.sp,
                lineHeight = 48.sp,

                text = result
            )
        }
        CalculatorButton(modifier = Modifier, calculatorButtons)

    }
}

@Composable
fun CalculatorButton(
    modifier: Modifier = Modifier,
    buttons: List<ButtonConfig>
) {
    LazyVerticalGrid(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        columns = GridCells.Fixed(4),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(buttons) { button ->
            Button(
                onClick = button.onClick,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = button.color,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                Text(
                    text = button.content,
                    fontSize = 24.sp
                )
            }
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

