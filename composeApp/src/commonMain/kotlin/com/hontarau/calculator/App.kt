package com.hontarau.calculator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun App() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            CalcScreen()
        }
    }
}

@Composable
fun CalcScreen() {
    var principal by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("5") }
    var years by remember { mutableStateOf("10") }
    var selectedFreq by remember { mutableStateOf(0) }
    val freqOptions = listOf("Monthly", "Quarterly", "Yearly")
    val freqValues = listOf(12, 4, 1)
    var chartData by remember { mutableStateOf<List<Double>>(emptyList()) }
    var finalAmount by remember { mutableStateOf(0.0) }
    var profit by remember { mutableStateOf(0.0) }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Finance Calculator",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = principal,
            onValueChange = { principal = it },
            label = { Text("Initial amount") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = rate,
            onValueChange = { rate = it },
            label = { Text("Annual rate (%)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = years,
            onValueChange = { years = it },
            label = { Text("Term (years)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        Text("Compounding:", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(4.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            freqOptions.forEachIndexed { i, label ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(i, freqOptions.size),
                    onClick = { selectedFreq = i },
                    selected = selectedFreq == i
                ) {
                    Text(label)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                errorMsg = ""
                val p = principal.toDoubleOrNull()
                val r = rate.toDoubleOrNull()
                val y = years.toIntOrNull()
                if (p == null || p <= 0) { errorMsg = "Invalid initial amount"; return@Button }
                if (r == null || r < 0) { errorMsg = "Invalid rate"; return@Button }
                if (y == null || y <= 0 || y > 100) { errorMsg = "Invalid term"; return@Button }
                val data = calcCompoundInterest(p, r, y, freqValues[selectedFreq])
                chartData = data
                finalAmount = data.last()
                profit = data.last() - p
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate")
        }

        if (errorMsg.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(errorMsg, color = MaterialTheme.colorScheme.error)
        }

        if (chartData.isNotEmpty()) {
            Spacer(Modifier.height(16.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Final amount: ${"%.2f".format(finalAmount)}",
                        style = MaterialTheme.typography.titleMedium)
                    Text("Total profit: ${"%.2f".format(profit)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color(0xFF2E7D32))
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Capital growth chart", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            GrowthChart(chartData, modifier = Modifier.fillMaxWidth().height(250.dp))
        }
    }
}

@Composable
fun GrowthChart(data: List<Double>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val textMeasurer = rememberTextMeasurer()

    Canvas(modifier = modifier) {
        if (data.size < 2) return@Canvas
        val padLeft = 70f
        val padBottom = 40f
        val padTop = 20f
        val padRight = 20f
        val w = size.width - padLeft - padRight
        val h = size.height - padTop - padBottom

        val minVal = data.min()
        val maxVal = data.max()
        val range = if (maxVal - minVal > 0) maxVal - minVal else 1.0

        for (i in 0..4) {
            val y = padTop + h - (h * i / 4f)
            drawLine(gridColor, Offset(padLeft, y), Offset(padLeft + w, y), strokeWidth = 1f)
            val labelVal = minVal + range * i / 4
            val text = "%.0f".format(labelVal)
            val result = textMeasurer.measure(text, TextStyle(fontSize = 10.sp))
            drawText(result, topLeft = Offset(padLeft - result.size.width - 4f, y - result.size.height / 2f))
        }

        val path = Path()
        for (i in data.indices) {
            val x = padLeft + w * i / (data.size - 1).toFloat()
            val y = padTop + h - ((data[i] - minVal) / range * h).toFloat()
            if (i == 0) path.moveTo(x, y)
            else path.lineTo(x, y)
        }
        drawPath(path, lineColor, style = Stroke(width = 3f))

        for (i in data.indices) {
            val x = padLeft + w * i / (data.size - 1).toFloat()
            drawCircle(lineColor, radius = 4f, center = Offset(x, padTop + h - ((data[i] - minVal) / range * h).toFloat()))
        }

        val startLabel = textMeasurer.measure("0", TextStyle(fontSize = 10.sp))
        drawText(startLabel, topLeft = Offset(padLeft, padTop + h + 8f))
        val endLabel = textMeasurer.measure("${data.size - 1}", TextStyle(fontSize = 10.sp))
        drawText(endLabel, topLeft = Offset(padLeft + w - endLabel.size.width, padTop + h + 8f))
    }
}
