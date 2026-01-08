package com.example.presenceit2day.ui.theme.Settings

import androidx.compose.runtime.Composable
import androidx.navigation.NavController

@Composable
fun RoleBasedAccountScreen(
    navController: NavController,
    userRole: String,
    userName: String
) {
    when (userRole) {
        "PDG", "DG" -> {
            CompteManagerScreen(
                navController = navController,
                userName = userName,
                userRole = userRole
            )
        }
        "Employé", "Stagiaire", "Visiteur", "Employe" -> {
            CompteEmployeScreen(
                navController = navController,
                userName = userName,
                userRole = userRole
            )
        }
        else -> {
            // Par défaut, utiliser l'interface employé
            CompteEmployeScreen(
                navController = navController,
                userName = userName,
                userRole = userRole
            )
        }
    }
}