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

    var fecha by remember { mutableStateOf(fechaActual) }
    var sistolica by remember { mutableStateOf("") }
    var diastolica by remember { mutableStateOf("") }
    var azucar by remember { mutableStateOf("") }
    var oxigenacion by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        SaludTextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = "Fecha y hora",
            keyboardType = KeyboardType.Text
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            SaludTextField(
                value = sistolica,
                onValueChange = { sistolica = it },
                label = "Presión Sistólica",
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(10.dp))
            SaludTextField(
                value = diastolica,
                onValueChange = { diastolica = it },
                label = "Presión Diastólica",
                modifier = Modifier.weight(1f)
            )
        }

        SaludTextField(
            value = azucar,
            onValueChange = { azucar = it },
            label = "Azúcar en sangre (mg/dL)",
            keyboardType = KeyboardType.Decimal
        )

        SaludTextField(
            value = oxigenacion,
            onValueChange = { oxigenacion = it },
            label = "Oxigenación en sangre (% SpO2)"
        )

        SaludTextField(
            value = notas,
            onValueChange = { notas = it },
            label = "Notas adicionales (opcional)",
            keyboardType = KeyboardType.Text
        )

        if (errorMsg.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = errorMsg, color = Color.Red, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                val sisInt = sistolica.toIntOrNull()
                val diaInt = diastolica.toIntOrNull()
                val azucarFloat = azucar.toFloatOrNull()
                val oxiInt = oxigenacion.toIntOrNull()

                if (sisInt == null || diaInt == null || azucarFloat == null || oxiInt == null) {
                    errorMsg = "Por favor ingresa valores numéricos válidos en todos los campos de salud."
                } else {
                    saludVM.addRegistro(
                        SaludRegistro(
                            fecha = fecha.ifBlank { fechaActual },
                            presionSistolica = sisInt,
                            presionDiastolica = diaInt,
                            azucarSangre = azucarFloat,
                            oxigenacion = oxiInt,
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
