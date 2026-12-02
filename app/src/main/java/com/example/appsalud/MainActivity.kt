package com.example.appsalud

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.appsalud.ViewModel.SaludViewModel
import com.example.appsalud.navigation.NavManager
import com.example.appsalud.ui.theme.AppSaludTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val saludVM: SaludViewModel by viewModels()
        setContent {
            AppSaludTheme {
                NavManager(saludVM = saludVM)
            }
        }
    }
}
