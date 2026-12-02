package com.example.appsalud.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.appsalud.ViewModel.SaludViewModel
import com.example.appsalud.views.AddView
import com.example.appsalud.views.EditView
import com.example.appsalud.views.HomeView
import com.example.appsalud.views.OnboardingView
import com.example.appsalud.views.RegistrosView
import com.example.appsalud.views.SplashView

@Composable
fun NavManager(saludVM: SaludViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "Splash") {
        composable("Splash") {
            SplashView(navController)
        }
        composable("Onboarding") {
            OnboardingView(navController)
        }
        composable("Home") {
            HomeView(navController, saludVM)
        }
        composable("Registros") {
            RegistrosView(navController, saludVM)
        }
        composable("Add") {
            AddView(navController, saludVM)
        }
        composable(
            route = "Edit/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getLong("id") ?: 0L
            EditView(navController, saludVM, id)
        }
    }
}
