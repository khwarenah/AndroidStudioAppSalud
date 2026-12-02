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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditView(navController: NavController, saludVM: SaludViewModel, id: Long) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { MainTitle(title = "Editar Registro") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                navigationIcon = {
                    MainIconButton { navController.popBackStack() }
                }
            )
        }
    ) { paddingValues ->
        ContentEditView(paddingValues, navController, saludVM, id)
    }
}

@Composable
fun ContentEditView(
    paddingValues: PaddingValues,
    navController: NavController,
    saludVM: SaludViewModel,
    id: Long
) {
    val registro by saludVM.getRegistroById(id).collectAsState(initial = null)

    var fecha by remember { mutableStateOf("") }
    var sistolica by remember { mutableStateOf("") }
    var diastolica by remember { mutableStateOf("") }
    var azucar by remember { mutableStateOf("") }
    var oxigenacion by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(registro) {
        if (registro != null && !loaded) {
            val r = registro!!
            fecha = r.fecha
            sistolica = r.presionSistolica.toString()
            diastolica = r.presionDiastolica.toString()
            azucar = r.azucarSangre.toString()
            oxigenacion = r.oxigenacion.toString()
            notas = r.notas
            loaded = true
        }
    }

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
                    errorMsg = "Por favor ingresa valores numéricos válidos."
                } else {
                    saludVM.updateRegistro(
                        SaludRegistro(
                            id = id,
                            fecha = fecha,
                            presionSistolica = sisInt,
                            presionDiastolica = diaInt,
                            azucarSangre = azucarFloat,
                            oxigenacion = oxiInt,
                            notas = notas.trim(),
                            timestamp = registro?.timestamp ?: System.currentTimeMillis()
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
            Text(text = "Actualizar Registro", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
