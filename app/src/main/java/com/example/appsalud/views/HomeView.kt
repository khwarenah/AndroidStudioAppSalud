package com.example.appsalud.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.atom.saludapp.ui.theme.*
import com.example.appsalud.Components.FloatButton
import com.example.appsalud.Components.MainTitle
import com.example.appsalud.Components.MetricAverageCard
import com.example.appsalud.ViewModel.SaludViewModel
import com.example.appsalud.ui.theme.AmberWarning
import com.example.appsalud.ui.theme.BlueClinical
import com.example.appsalud.ui.theme.CoralAlert
import com.example.appsalud.ui.theme.EmeraldAccent
import com.example.appsalud.ui.theme.TealPrimary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeView(navController: NavController, saludVM: SaludViewModel) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { MainTitle(title = "SaludTrack - Dashboard") },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatButton {
                navController.navigate("Add")
            }
        }
    ) { paddingValues ->
        ContentHomeView(paddingValues, navController, saludVM)
    }
}

@Composable
fun ContentHomeView(
    paddingValues: PaddingValues,
    navController: NavController,
    saludVM: SaludViewModel
) {
    val promedios by saludVM.promedios.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Resumen General",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Promedios calculados de tus registros",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${promedios.totalRegistros}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Registros",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        val azucarStr = if (promedios.totalRegistros > 0) {
            String.format(Locale.getDefault(), "%.1f", promedios.promedioAzucar)
        } else "--"
        val (azucarStatus, azucarColor) = when {
            promedios.totalRegistros == 0 -> "Sin datos" to Color.Gray
            promedios.promedioAzucar in 70f..110f -> "Normal" to EmeraldAccent
            promedios.promedioAzucar in 110.1f..140f -> "Precaución" to AmberWarning
            else -> "Atención" to CoralAlert
        }
        MetricAverageCard(
            title = "Promedio Azúcar en Sangre",
            value = azucarStr,
            unit = "mg/dL",
            statusText = azucarStatus,
            statusColor = azucarColor,
            icon = Icons.Default.Bloodtype,
            accentColor = CoralAlert
        )

        val presionStr = if (promedios.totalRegistros > 0) {
            "${promedios.promedioSistolica}/${promedios.promedioDiastolica}"
        } else "--/--"
        val (presionStatus, presionColor) = when {
            promedios.totalRegistros == 0 -> "Sin datos" to Color.Gray
            promedios.promedioSistolica in 90..125 && promedios.promedioDiastolica in 60..85 -> "Normal" to EmeraldAccent
            promedios.promedioSistolica in 126..139 -> "Elevada" to AmberWarning
            else -> "Atención" to CoralAlert
        }
        MetricAverageCard(
            title = "Promedio Presión Arterial",
            value = presionStr,
            unit = "mmHg",
            statusText = presionStatus,
            statusColor = presionColor,
            icon = Icons.Default.Favorite,
            accentColor = TealPrimary
        )

        val oxigenoStr = if (promedios.totalRegistros > 0) {
            "${promedios.promedioOxigenacion}"
        } else "--"
        val (oxigenoStatus, oxigenoColor) = when {
            promedios.totalRegistros == 0 -> "Sin datos" to Color.Gray
            promedios.promedioOxigenacion >= 95 -> "Óptima" to EmeraldAccent
            promedios.promedioOxigenacion in 90..94 -> "Baja" to AmberWarning
            else -> "Crítica" to CoralAlert
        }
        MetricAverageCard(
            title = "Promedio Oxigenación",
            value = oxigenoStr,
            unit = "% SpO2",
            statusText = oxigenoStatus,
            statusColor = oxigenoColor,
            icon = Icons.Default.Air,
            accentColor = BlueClinical
        )

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { navController.navigate("Registros") },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
        ) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = null,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Ver Historial de Registros",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
