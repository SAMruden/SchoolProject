package com.it2day.presenceapp.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.presenceit2day.ui.Accueil.AccueilScreen
import com.example.presenceit2day.ui.theme.Auth.SectionInscriptionScreen
import com.it2day.presenceapp.ui.auth.LoginScreen
import com.example.presenceit2day.ui.theme.InscriptionUtilisateur.AccountCreationScreen
import com.example.presenceit2day.ui.theme.Accueil.DashboardScreen
import com.example.presenceit2day.ui.theme.Accueil.EmployeeNotificationsScreen
import com.example.presenceit2day.ui.theme.Accueil.NotificationsScreen
import com.example.presenceit2day.ui.theme.InscriptionUtilisateur.AccountCreationVisiteur
import com.example.presenceit2day.ui.theme.InscriptionUtilisateur.VisitDetailsScreen
import com.example.presenceit2day.ui.theme.InscriptionUtilisateur.VisitHistoryScreen
import com.example.presenceit2day.ui.theme.InscriptionUtilisateur.VisitorVerificationScreen
import com.example.presenceit2day.ui.theme.Justification.JustificationApprovalScreen
import com.example.presenceit2day.ui.theme.Justification.JustificationDetailsScreen
import com.example.presenceit2day.ui.theme.Justification.JustificationHistoryScreen
import com.example.presenceit2day.ui.theme.Justification.JustificationScreen
import com.example.presenceit2day.ui.theme.ListeUtilisateur.UserDetailsScreen
import com.example.presenceit2day.ui.theme.ListeUtilisateur.UsersListScreen
import com.example.presenceit2day.ui.theme.ListeUtilisateur.EditUserScreen // AJOUTÉ
import com.example.presenceit2day.ui.theme.Presence.QrScannerScreen
import com.example.presenceit2day.ui.theme.Presence.PresenceHistoryScreen
import com.example.presenceit2day.ui.theme.Settings.ChangePasswordScreen.ChangePasswordScreen
import com.example.presenceit2day.ui.theme.Settings.RoleBasedAccountScreen
import com.example.presenceit2day.ui.theme.Settings.SystemInfoScreen.SystemInfoScreen
import com.example.presenceit2day.ui.theme.Settings.SystemSettingsScreen.SystemSettingsScreen
import com.example.presenceit2day.ui.theme.SuiviPresences.PDGPresenceTrackingScreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object Routes {
    const val LOGIN = "login"
    const val ACCUEIL = "accueil"
    const val DASHBOARD = "dashboard/{userRole}"
    const val SECTION_INSCRIPTION = "section_inscription"
    const val ACCOUNT_CREATION = "account_creation/{role}" // CORRIGÉ
    const val COMPTE = "compte/{userRole}/{userName}"

    const val USERS_LIST = "users_list"
    const val USER_DETAILS = "user_details/{userId}"
    const val EDIT_USER = "edit_user/{userId}" // AJOUTÉ

    const val QR_SCANNER = "qrScanner/{type}"
    const val PRESENCE_HISTORY = "presence_history"

    const val ATTENDANCE_TRACKING = "attendance_tracking"

    const val QR_SENT_CONFIRMATION = "qr_sent_confirmation"

    const val VISIT_HISTORY = "visit_history"
    const val VISIT_DETAILS = "visitDetails/{visitId}"
    const val SYSTEM_INFO = "informations_systeme"

    // Fonction pour les détails
    fun visitDetails(visitId: String): String {
        return "visitDetails/$visitId"
    }

    // Fonction pour la création de compte
    fun accountCreation(role: String): String {
        return "account_creation/$role"
    }

    // Fonction pour le dashboard
    fun dashboardWithRole(role: String): String {
        return "dashboard/$role"
    }

    // Fonction pour le compte avec paramètres
    fun compteWithUserInfo(role: String, userName: String): String {
        return "compte/$role/$userName"
    }

    // Fonction pour QR Scanner
    fun qrScanner(type: String): String {
        return "qrScanner/$type"
    }

    // Fonction pour l'édition d'utilisateur (AJOUTÉ)
    fun editUser(userId: String): String {
        return "edit_user/$userId"
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NavGraph(
    navController: NavHostController,
    currentUserRole: String? = null,
    currentUserName: String? = null
) {
    // 🔥 AJOUT: État pour déterminer quel écran de notification afficher
    var userRoleForNotification by remember { mutableStateOf<String?>(null) }
    var isLoadingUserRole by remember { mutableStateOf(true) }

    // 🔥 FONCTION: Récupérer le rôle de l'utilisateur connecté
    suspend fun loadCurrentUserRole(): String? {
        return try {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                val db = FirebaseFirestore.getInstance()
                val userDoc = db.collection("users").document(currentUser.uid).get().await()

                if (userDoc.exists()) {
                    userDoc.getString("role")
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // 🔥 CHARGER LE RÔLE AU DÉMARRAGE
    LaunchedEffect(Unit) {
        userRoleForNotification = loadCurrentUserRole()
        isLoadingUserRole = false
    }

    NavHost(
        navController = navController,
        startDestination = Routes.ACCUEIL
    ) {

        // --- Accueil ---
        composable(Routes.ACCUEIL) {
            AccueilScreen(navController)
        }

        // --- Login ---
        composable(Routes.LOGIN) {
            LoginScreen(
                navController = navController,
                onForgotPasswordClick = {
                    // TODO: Implémenter la réinitialisation du mot de passe
                },
                onNavigateToSelectionInscription = {
                    navController.navigate(Routes.SECTION_INSCRIPTION)
                }
            )
        }

        // --- Section Inscription ---
        composable(Routes.SECTION_INSCRIPTION) {
            SectionInscriptionScreen(navController)
        }

        // --- Account Creation Screen (CORRECTION CRITIQUE) ---
        composable(
            route = Routes.ACCOUNT_CREATION,
            arguments = listOf(navArgument("role") {
                type = NavType.StringType
            })
        ) { backStackEntry ->
            val role = backStackEntry.arguments?.getString("role") ?: "Visiteur"
            AccountCreationScreen(
                navController = navController,
                role = role
            )
        }

        // --- Dashboard ---
        composable(
            route = Routes.DASHBOARD,
            arguments = listOf(navArgument("userRole") {
                type = NavType.StringType
                defaultValue = "Utilisateur"
            })
        ) { backStackEntry ->
            val userRole = backStackEntry.arguments?.getString("userRole") ?: "Utilisateur"
            DashboardScreen(
                navController = navController,
                userRole = userRole
            )
        }

        // --- QR Scanner ---
        composable(
            route = Routes.QR_SCANNER,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "Entrée"
            QrScannerScreen(
                type = type,
                navController = navController,
                onBack = { navController.popBackStack() }
            )
        }

        // --- Historique des Présences ---
        composable(Routes.PRESENCE_HISTORY) {
            PresenceHistoryScreen(navController = navController)
        }

        // --- Compte Utilisateur ---
        composable(
            route = Routes.COMPTE,
            arguments = listOf(
                navArgument("userRole") { type = NavType.StringType },
                navArgument("userName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val userRole = backStackEntry.arguments?.getString("userRole") ?: "Employé"
            val userName = backStackEntry.arguments?.getString("userName") ?: "Utilisateur"

            RoleBasedAccountScreen(
                navController = navController,
                userRole = userRole,
                userName = userName
            )
        }

        // --- Vérification Visiteur ---
        composable("visitor_verification") {
            VisitorVerificationScreen(
                navController = navController,
                onBack = { navController.popBackStack() },
                onVerificationSuccess = {
                    navController.navigate(Routes.QR_SENT_CONFIRMATION)
                }
            )
        }

        // --- Création de compte Visiteur ---
        composable("accountCreationVisiteur") {
            AccountCreationVisiteur(navController)
        }

        // --- Justification ---
        composable("justification_screen") {
            JustificationScreen(navController)
        }

        // --- Historique des justifications ---
        composable("justification_history") {
            JustificationHistoryScreen(navController)
        }

        // --- Détails de justification ---
        composable("justification_details/{justificationId}") { backStackEntry ->
            val justificationId = backStackEntry.arguments?.getString("justificationId")
            JustificationDetailsScreen(navController, justificationId)
        }

        // --- Liste des utilisateurs ---
        composable(Routes.USERS_LIST) {
            UsersListScreen(navController)
        }

        // --- Détails utilisateur ---
        composable(
            route = Routes.USER_DETAILS,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")
            UserDetailsScreen(navController = navController, userId = userId)
        }

        // --- Édition utilisateur (AJOUTÉ) ---
        composable(
            route = Routes.EDIT_USER,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            EditUserScreen(navController = navController, userId = userId)
        }

        // --- Message → JustificationApprovalScreen ---
        composable("message") {
            JustificationApprovalScreen(navController = navController)
        }

        // --- Notification PDG/DG ---
        composable("notification") {  // Pour PDG/DG
            NotificationsScreen(navController = navController)
        }

        // --- Notification Employés/Stagiaires/Visiteurs ---
        composable("employee_notifications") {  // Pour autres rôles
            EmployeeNotificationsScreen(navController = navController)
        }

        // --- QR pour visiteur ---
        composable("visitor_qr/{email}") { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            navController.navigate(Routes.QR_SENT_CONFIRMATION)
        }

        // --- Tracking PDG ---
        composable(Routes.ATTENDANCE_TRACKING) {
            PDGPresenceTrackingScreen(navController = navController)
        }

        // --- Historique des visites ---
        composable(Routes.VISIT_HISTORY) {
            VisitHistoryScreen(navController = navController)
        }

        // --- Détails d'une visite ---
        composable(
            route = Routes.VISIT_DETAILS,
            arguments = listOf(navArgument("visitId") { type = NavType.StringType })
        ) { backStackEntry ->
            val visitId = backStackEntry.arguments?.getString("visitId") ?: ""
            VisitDetailsScreen(
                navController = navController,
                visitId = visitId
            )
        }

        // --- Informations système ---
        composable(Routes.SYSTEM_INFO) {
            SystemInfoScreen(navController = navController)
        }

        // --- Paramètres système ---
        composable("system_settings") {
            SystemSettingsScreen(navController = navController)
        }

        // --- Changement de mot de passe ---
        composable("change_password") {
            ChangePasswordScreen(navController = navController)
        }

        composable(Routes.QR_SENT_CONFIRMATION) {
            LaunchedEffect(Unit) {
                navController.popBackStack()
            }
        }
    }
}