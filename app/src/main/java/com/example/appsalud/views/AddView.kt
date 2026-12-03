package com.example.appsalud.views

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.appsalud.Components.MainIconButton
import com.example.appsalud.Components.MainTitle
import com.example.appsalud.Components.SaludDateTimePickerField
import com.example.appsalud.Components.SaludTextField
import com.example.appsalud.ViewModel.SaludViewModel
import com.example.appsalud.model.SaludRegistro
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddView(navController: NavController, saludVM: SaludViewModel) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { MainTitle(title = "Nuevo Registro") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    MainIconButton { navController.popBackStack() }
                }
            )
        }
    ) { paddingValues ->
        ContentAddView(paddingValues, navController, saludVM)
    }
}

@Composable
fun ContentAddView(
    paddingValues: PaddingValues,
    navController: NavController,
    saludVM: SaludViewModel
) {
    val fechaActual = remember {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
    }

    val intRegex = remember { Regex("^\\d{0,3}$") }
    val decimalRegex = remember { Regex("^\\d{0,3}(\\.\\d{0,1})?$") }

    var fecha by remember { mutableStateOf(fechaActual) }
    var sistolica by remember { mutableStateOf("") }
    var diastolica by remember { mutableStateOf("") }
    var azucar by remember { mutableStateOf("") }
    var oxigenacion by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

    var errorSistolica by remember { mutableStateOf<String?>(null) }
    var errorDiastolica by remember { mutableStateOf<String?>(null) }
    var errorAzucar by remember { mutableStateOf<String?>(null) }
    var errorOxigenacion by remember { mutableStateOf<String?>(null) }
    var errorGeneral by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        SaludDateTimePickerField(
            value = fecha,
            onDateTimeSelected = { nuevaFecha ->
                fecha = nuevaFecha
            }
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            SaludTextField(
                value = sistolica,
                onValueChange = {
                    if (intRegex.matches(it)) {
                        sistolica = it
                        errorSistolica = null
                    }
                },
                label = "Presión Sistólica",
                isError = errorSistolica != null,
                errorMessage = errorSistolica,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            SaludTextField(
                value = diastolica,
                onValueChange = {
                    if (intRegex.matches(it)) {
                        diastolica = it
                        errorDiastolica = null
                    }
                },
                label = "Presión Diastólica",
                isError = errorDiastolica != null,
                errorMessage = errorDiastolica,
                modifier = Modifier.weight(1f)
            )
        }

        SaludTextField(
            value = azucar,
            onValueChange = {
                val normalizado = it.replace(',', '.')
                if (decimalRegex.matches(normalizado)) {
                    azucar = normalizado
                    errorAzucar = null
                }
            },
            label = "Azúcar en sangre (mg/dL)",
            keyboardType = KeyboardType.Decimal,
            isError = errorAzucar != null,
            errorMessage = errorAzucar
        )

        SaludTextField(
            value = oxigenacion,
            onValueChange = {
                if (intRegex.matches(it)) {
                    oxigenacion = it
                    errorOxigenacion = null
                }
            },
            label = "Oxigenación en sangre (% SpO2)",
            isError = errorOxigenacion != null,
            errorMessage = errorOxigenacion
        )

        SaludTextField(
            value = notas,
            onValueChange = {
                if (it.length <= 200) notas = it
            },
            label = "Notas adicionales (opcional, máx. 200)",
            keyboardType = KeyboardType.Text
        )

        if (errorGeneral.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorGeneral, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val sisInt = sistolica.toIntOrNull()
                val diaInt = diastolica.toIntOrNull()
                val azucarFloat = azucar.toFloatOrNull()
                val oxiInt = oxigenacion.toIntOrNull()

                errorSistolica = when {
                    sisInt == null -> "Obligatorio"
                    sisInt !in 50..260 -> "Rango: 50 - 260"
                    else -> null
                }
                errorDiastolica = when {
                    diaInt == null -> "Obligatorio"
                    diaInt !in 30..160 -> "Rango: 30 - 160"
                    sisInt != null && diaInt >= sisInt -> "Debe ser menor a sistólica"
                    else -> null
                }
                errorAzucar = when {
                    azucarFloat == null -> "Obligatorio"
                    azucarFloat !in 20f..600f -> "Rango válido: 20 - 600 mg/dL"
                    else -> null
                }
                errorOxigenacion = when {
                    oxiInt == null -> "Obligatorio"
                    oxiInt !in 50..100 -> "Rango válido: 50 - 100%"
                    else -> null
                }

                val hayErrores = listOf(
                    errorSistolica,
                    errorDiastolica,
                    errorAzucar,
                    errorOxigenacion
                ).any { it != null }

                if (hayErrores) {
                    errorGeneral = "Revisa los campos marcados en rojo antes de guardar."
                } else {
                    errorGeneral = ""
                    saludVM.addRegistro(
                        SaludRegistro(
                            fecha = fecha.trim(),
                            presionSistolica = sisInt!!,
                            presionDiastolica = diaInt!!,
                            azucarSangre = azucarFloat!!,
                            oxigenacion = oxiInt!!,
                            notas = notas.trim()
                        )
                    )
                    navController.popBackStack()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(text = "Guardar Registro", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}