package s3592561.healthsymptomchecker.harsha.appscreens


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class BmiUnits { Metric, Imperial }

private data class BmiResult(
    val value: Double,
    val category: String,
    val description: String,
    val color: Color,
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun BmiCalculatorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var units by remember { mutableStateOf(BmiUnits.Metric) }
    var heightCm by remember { mutableStateOf("") }
    var weightKg by remember { mutableStateOf("") }
    var heightFeet by remember { mutableStateOf("") }
    var heightInches by remember { mutableStateOf("") }
    var weightPounds by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<BmiResult?>(null) }
    var validation by remember { mutableStateOf("") }

    val heightMeters = if (units == BmiUnits.Metric) {
        heightCm.toDoubleOrNull()?.div(100.0)
    } else {
        val feet = heightFeet.toDoubleOrNull() ?: 0.0
        val inches = heightInches.toDoubleOrNull() ?: 0.0
        ((feet * 12.0 + inches) * 0.0254).takeIf { it > 0 }
    }
    val weight = if (units == BmiUnits.Metric) {
        weightKg.toDoubleOrNull()
    } else {
        weightPounds.toDoubleOrNull()?.times(0.45359237)
    }

    Scaffold(
        modifier = modifier,
        containerColor = HealthBackground,
        topBar = {
            TopAppBar(
                title = { Text("BMI calculator", color = DarkText, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = DarkText)
                    }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Understand your BMI", color = DarkText, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                Text("A quick adult screening estimate using your height and weight.", color = GrayText, fontSize = 14.sp)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                FilterChip(selected = units == BmiUnits.Metric, onClick = { units = BmiUnits.Metric; result = null }, label = { Text("Metric") })
                FilterChip(selected = units == BmiUnits.Imperial, onClick = { units = BmiUnits.Imperial; result = null }, label = { Text("Imperial") })
                Spacer(Modifier.weight(1f))
                Text("Units", color = GrayText, fontSize = 12.sp)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(22.dp),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Straighten, contentDescription = null, tint = HealthGreen)
                        Text("Your measurements", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    }
                    if (units == BmiUnits.Metric) {
                        OutlinedTextField(
                            value = heightCm,
                            onValueChange = { heightCm = it.decimalInput(); result = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Height (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            leadingIcon = { Icon(Icons.Default.Straighten, contentDescription = null) },
                        )
                        OutlinedTextField(
                            value = weightKg,
                            onValueChange = { weightKg = it.decimalInput(); result = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Weight (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            leadingIcon = { Icon(Icons.Default.MonitorWeight, contentDescription = null) },
                        )
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = heightFeet,
                                onValueChange = { heightFeet = it.decimalInput(); result = null },
                                modifier = Modifier.weight(1f),
                                label = { Text("Height (ft)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                            )
                            OutlinedTextField(
                                value = heightInches,
                                onValueChange = { heightInches = it.decimalInput(); result = null },
                                modifier = Modifier.weight(1f),
                                label = { Text("Height (in)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                shape = RoundedCornerShape(14.dp),
                            )
                        }
                        OutlinedTextField(
                            value = weightPounds,
                            onValueChange = { weightPounds = it.decimalInput(); result = null },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Weight (lb)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            leadingIcon = { Icon(Icons.Default.MonitorWeight, contentDescription = null) },
                        )
                    }
                    if (validation.isNotBlank()) {
                        Text(validation, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                    androidx.compose.material3.Button(
                        onClick = {
                            if (heightMeters == null || weight == null || heightMeters <= 0 || weight <= 0) {
                                validation = "Enter a valid height and weight to calculate BMI."
                                result = null
                            } else {
                                val bmi = weight / (heightMeters * heightMeters)
                                result = bmi.toBmiResult()
                                validation = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Text("Calculate BMI", fontWeight = FontWeight.Bold)
                    }
                }
            }

            result?.let { bmiResult ->
                BmiResultCard(
                    result = bmiResult,
                    heightMeters = heightMeters ?: 0.0,
                    displayUnits = units,
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightGreen),
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = HealthGreen)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Use this as a guide", color = DarkText, fontWeight = FontWeight.Bold)
                        Text(
                            "BMI is a screening measure, not a diagnosis. This calculator uses standard adult categories and is intended for adults aged 20 or older. It is not designed for pregnancy or for children and teens, whose BMI is interpreted differently. Thresholds may also vary across populations. Consider discussing your result with a health professional.",
                            color = DarkText,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BmiResultCard(result: BmiResult, heightMeters: Double, displayUnits: BmiUnits) {
    val minHealthyKg = 18.5 * heightMeters * heightMeters
    val maxHealthyKg = 24.9 * heightMeters * heightMeters
    val healthyRange = if (displayUnits == BmiUnits.Metric) {
        "${minHealthyKg.oneDecimal()}–${maxHealthyKg.oneDecimal()} kg"
    } else {
        "${(minHealthyKg / 0.45359237).oneDecimal()}–${(maxHealthyKg / 0.45359237).oneDecimal()} lb"
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("YOUR RESULT", color = GrayText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Text(result.value.oneDecimal(), color = result.color, fontSize = 46.sp, fontWeight = FontWeight.Bold)
            Text(result.category, color = DarkText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(result.description, color = GrayText, fontSize = 13.sp)
            BmiGauge(value = result.value)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Underweight", color = GrayText, fontSize = 10.sp)
                Text("Healthy", color = HealthGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("Overweight", color = GrayText, fontSize = 10.sp)
                Text("High", color = GrayText, fontSize = 10.sp)
            }
            Spacer(Modifier.height(2.dp))
            Text("Estimated healthy-weight range at this height", color = GrayText, fontSize = 12.sp)
            Text(healthyRange, color = DarkText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BmiGauge(value: Double) {
    val segments = listOf(
        Color(0xFFE9A36A),
        Color(0xFF35A981),
        Color(0xFFF1BF55),
        Color(0xFFE98670),
    )
    Canvas(Modifier.fillMaxWidth().height(150.dp)) {
        val strokeWidth = 18.dp.toPx()
        val radius = minOf(size.width * 0.39f, size.height * 0.62f)
        val arcSize = Size(radius * 2, radius * 2)
        val centerY = size.height - radius / 2
        val topLeft = Offset((size.width - arcSize.width) / 2, centerY - radius)
        val totalSweep = 240f
        var angle = 150f
        val ranges = listOf(3.5f, 6.5f, 5f, 10f)
        ranges.forEachIndexed { index, span ->
            val sweep = totalSweep * span / 25f
            drawArc(segments[index], angle, sweep - 2f, false, topLeft, arcSize, style = Stroke(strokeWidth, cap = StrokeCap.Round))
            angle += sweep
        }
        val normalized = ((value.toFloat() - 15f) / 25f).coerceIn(0f, 1f)
        val markerAngle = (150.0 + 240.0 * normalized) * PI / 180.0
        val centerX = size.width / 2
        val markerRadius = radius - strokeWidth / 2
        val marker = Offset(centerX + cos(markerAngle).toFloat() * markerRadius, centerY + sin(markerAngle).toFloat() * markerRadius)
        drawCircle(Color.White, radius = 9.dp.toPx(), center = marker)
        drawCircle(resultColor(value), radius = 6.dp.toPx(), center = marker)
    }
}

private fun Double.toBmiResult(): BmiResult = when {
    this < 18.5 -> BmiResult(this, "Below healthy range", "Below 18.5", Color(0xFFE09A63))
    this < 25.0 -> BmiResult(this, "Healthy weight range", "18.5 to less than 25", HealthGreen)
    this < 30.0 -> BmiResult(this, "Above healthy range", "25 to less than 30", Color(0xFFD39A37))
    this < 35.0 -> BmiResult(this, "Obesity · Class 1", "30 to less than 35", Color(0xFFE27E63))
    this < 40.0 -> BmiResult(this, "Obesity · Class 2", "35 to less than 40", Color(0xFFE27E63))
    else -> BmiResult(this, "Obesity · Class 3", "40 or higher", Color(0xFFD95F58))
}

private fun resultColor(value: Double): Color = value.toBmiResult().color

private fun String.decimalInput(): String {
    val filtered = filter { it.isDigit() || it == '.' }
    val firstDot = filtered.indexOf('.')
    return if (firstDot < 0) filtered else filtered.substring(0, firstDot + 1) + filtered.substring(firstDot + 1).replace(".", "")
}

private fun Double.oneDecimal(): String = String.format(java.util.Locale.getDefault(), "%.1f", this)
