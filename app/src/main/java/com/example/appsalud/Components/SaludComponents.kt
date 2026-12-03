package com.example.appsalud.Components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appsalud.ViewModel.SaludPromedios
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun MainTitle(title: String) {
    Text(
        text = title,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )
}

@Composable
fun MainIconButton(icon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(imageVector = icon, contentDescription = null, tint = Color.White)
    }
}

@Composable
fun FloatButton(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = Color.White
    ) {
        Icon(imageVector = Icons.Default.Add, contentDescription = "Agregar")
    }
}

@Composable
fun SaludTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Number,
    isError: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        isError = isError,
        supportingText = if (isError && errorMessage != null) {
            { Text(text = errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
        } else {
            null
        },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SaludDateTimePickerField(
    value: String,
    onDateTimeSelected: (String) -> Unit,
    label: String = "Fecha y hora",
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedYear by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(Calendar.getInstance().get(Calendar.DAY_OF_MONTH)) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { showDatePicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "Seleccionar fecha y hora"
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showDatePicker = true }
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = millis
                            }
                            selectedYear = utcCal.get(Calendar.YEAR)
                            selectedMonth = utcCal.get(Calendar.MONTH)
                            selectedDay = utcCal.get(Calendar.DAY_OF_MONTH)
                        }
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) {
                    Text("Siguiente", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val now = Calendar.getInstance()
        val timePickerState = rememberTimePickerState(
            initialHour = now.get(Calendar.HOUR_OF_DAY),
            initialMinute = now.get(Calendar.MINUTE),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatted = String.format(
                            Locale.getDefault(),
                            "%02d/%02d/%04d %02d:%02d",
                            selectedDay,
                            selectedMonth + 1,
                            selectedYear,
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        onDateTimeSelected(formatted)
                        showTimePicker = false
                    }
                ) {
                    Text("Aceptar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar")
                }
            },
            title = { Text("Selecciona la hora", fontWeight = FontWeight.Bold) },
            text = { TimePicker(state = timePickerState) }
        )
    }
}

@Composable
fun MetricAverageCard(
    title: String,
    value: String,
    unit: String,
    statusText: String,
    statusColor: Color,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = value,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = unit,
                        fontSize = 13.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            Text(
                text = statusText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )
        }
    }
}

private data class ComparisonMetric(
    val label: String,
    val userValue: Float,
    val userDisplay: String,
    val healthyTarget: Float,
    val healthyDisplay: String,
    val maxScale: Float,
    val userBarColor: Color
)

@Composable
fun SaludComparisonChartCard(
    promedios: SaludPromedios,
    normalColor: Color,
    warningColor: Color,
    alertColor: Color,
    referenceColor: Color,
    modifier: Modifier = Modifier
) {
    var showLegendDialog by remember { mutableStateOf(false) }

    val azucarColor = when {
        promedios.promedioAzucar in 70f..110f -> normalColor
        promedios.promedioAzucar in 110.1f..140f -> warningColor
        else -> alertColor
    }
    val sistolicaColor = when {
        promedios.promedioSistolica in 90..125 -> normalColor
        promedios.promedioSistolica in 126..139 -> warningColor
        else -> alertColor
    }
    val diastolicaColor = when {
        promedios.promedioDiastolica in 60..85 -> normalColor
        promedios.promedioDiastolica in 86..89 -> warningColor
        else -> alertColor
    }
    val oxigenoColor = when {
        promedios.promedioOxigenacion >= 95 -> normalColor
        promedios.promedioOxigenacion in 90..94 -> warningColor
        else -> alertColor
    }

    val metrics = listOf(
        ComparisonMetric(
            label = "Azúcar (mg/dL)",
            userValue = promedios.promedioAzucar,
            userDisplay = String.format(Locale.getDefault(), "%.1f", promedios.promedioAzucar),
            healthyTarget = 95f,
            healthyDisplay = "70-110",
            maxScale = 250f,
            userBarColor = azucarColor
        ),
        ComparisonMetric(
            label = "Presión Sistólica (mmHg)",
            userValue = promedios.promedioSistolica.toFloat(),
            userDisplay = "${promedios.promedioSistolica}",
            healthyTarget = 120f,
            healthyDisplay = "90-125",
            maxScale = 200f,
            userBarColor = sistolicaColor
        ),
        ComparisonMetric(
            label = "Presión Diastólica (mmHg)",
            userValue = promedios.promedioDiastolica.toFloat(),
            userDisplay = "${promedios.promedioDiastolica}",
            healthyTarget = 80f,
            healthyDisplay = "60-85",
            maxScale = 130f,
            userBarColor = diastolicaColor
        ),
        ComparisonMetric(
            label = "Oxigenación (% SpO2)",
            userValue = promedios.promedioOxigenacion.toFloat(),
            userDisplay = "${promedios.promedioOxigenacion}%",
            healthyTarget = 98f,
            healthyDisplay = "95-100%",
            maxScale = 100f,
            userBarColor = oxigenoColor
        )
    )

    if (showLegendDialog) {
        AlertDialog(
            onDismissRequest = { showLegendDialog = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "Significado de los colores",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ColorGuideItem(
                        color = normalColor,
                        title = "Normal / Óptimo",
                        description = "Tu promedio se encuentra dentro del rango saludable."
                    )
                    ColorGuideItem(
                        color = warningColor,
                        title = "Precaución / Elevado",
                        description = "Ligeramente fuera del rango ideal; requiere seguimiento."
                    )
                    ColorGuideItem(
                        color = alertColor,
                        title = "Alerta",
                        description = "Valor fuera de rango; consulta con un profesional de salud."
                    )
                    ColorGuideItem(
                        color = referenceColor.copy(alpha = 0.75f),
                        title = "Referencia ideal",
                        description = "Barra inferior que marca el objetivo médico saludable."
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showLegendDialog = false }) {
                    Text(
                        text = "Entendido",
                        fontWeight = FontWeight.Bold,
                        color = referenceColor
                    )
                }
            }
        )
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Comparativa vs. Referencia Sana",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { showLegendDialog = true },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Significado de colores",
                        tint = Color.Gray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            metrics.forEach { item ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = item.label,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tú: ${item.userDisplay} | Ref: ${item.healthyDisplay}",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    ComparisonBar(
                        value = item.userValue,
                        maxValue = item.maxScale,
                        barColor = item.userBarColor
                    )

                    ComparisonBar(
                        value = item.healthyTarget,
                        maxValue = item.maxScale,
                        barColor = referenceColor.copy(alpha = 0.75f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorGuideItem(color: Color, title: String, description: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(12.dp)
                .background(color = color, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun ComparisonBar(
    value: Float,
    maxValue: Float,
    barColor: Color
) {
    val fraction = (value / maxValue).coerceIn(0.03f, 1f)
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
    ) {
        drawRoundRect(
            color = Color(0xFFECEFF1),
            size = size,
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )

        drawRoundRect(
            color = barColor,
            size = Size(width = size.width * fraction, height = size.height),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
        )
    }
}