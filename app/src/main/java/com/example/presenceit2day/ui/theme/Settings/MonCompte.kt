// Fichier: CompteManagerScreen.kt
package com.example.presenceit2day.ui.theme.Settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.presenceit2day.R
import com.google.firebase.auth.FirebaseAuth
import com.it2day.presenceapp.navigation.Routes

// ---------------------------
// Couleurs par section (Manager)
// ---------------------------
private val ManagerGestionColor = Color(0xFF2196F3) // Bleu pour Gestion
private val ManagerPresenceColor = Color(0xFF058851) // Vert pour Présence
private val ManagerSupportColor = Color(0xFF29B6F6) // Bleu ciel pour Support
private val ManagerAccountColor = Color(0xFFFF9800) // Orange pour Compte
private val ManagerLogoutColor = Color(0xFFE53935)   // Rouge pour Déconnexion




// ---------------------------
// Écran Compte PDG/DG
// ---------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompteManagerScreen(
    navController: NavController,
    userName: String = "PDG Admin",
    userRole: String = "PDG"
) {
    var showLogoutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mon compte (Manager)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        },
        containerColor = Color.White
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Carte Profil Manager
            ManagerProfileCard(
                name = userName,
                role = userRole
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Section Gestion
            ManagerSectionCard(
                title = "Gestion",
                navController = navController,
                items = listOf(
                    ManagerMenuItem(
                        label = "Gérer les utilisateurs",
                        icon = Icons.Default.People,
                        color = ManagerGestionColor,
                        onClick = { navController.navigate("users_list") }
                    ),
                    ManagerMenuItem(
                        label = "Gérer les justifications",
                        icon = Icons.Default.Assignment,
                        color = ManagerGestionColor,
                        onClick = { navController.navigate("message") }
                    ),
                    ManagerMenuItem(
                        label = "Gérer les visiteurs",
                        icon = Icons.Default.People,
                        color = ManagerGestionColor,
                        onClick = { navController.navigate("visit_history") }
                    ),

                    ManagerMenuItem(
                        label = "Suivi des présences",
                        icon = Icons.Default.History,
                        color = ManagerGestionColor,
                        onClick = { navController.navigate("attendance_tracking") }
                    )
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section Support Manager
            ManagerSectionCard(
                title = "Support & Aide",
                navController = navController,
                items = listOf(

                    // Dans DashboardScreen.kt, dans la section Manager
                    ManagerMenuItem(
                        label = "informations du systeme",
                        icon = Icons.Default.Support,
                        color = ManagerPresenceColor,
                        onClick = { navController.navigate(Routes.SYSTEM_INFO) }
                    ),
                    ManagerMenuItem(
                        label = "Paramètres système",
                        icon = Icons.Default.Settings,
                        color = ManagerPresenceColor,
                        onClick = { navController.navigate("system_settings") }
                    )
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section Compte Manager
            ManagerSectionCard(
                title = "Compte",
                navController = navController,
                items = listOf(
                    ManagerMenuItem(
                        label = "Changer le mot de passe",
                        icon = Icons.Default.Lock,
                        color = ManagerAccountColor,
                        onClick = { navController.navigate("change_password") }
                    ),
                    ManagerMenuItem(
                        label = "Déconnexion",
                        icon = Icons.Default.Logout,
                        color = ManagerLogoutColor,
                        onClick = { showLogoutDialog = true } // Ouvrir le dialogue au lieu de naviguer directement
                    )
                )
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Ajoutez ce dialogue dans votre Scaffold
            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    title = { Text("Confirmer la déconnexion") },
                    text = { Text("Êtes-vous sûr de vouloir vous déconnecter ?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                showLogoutDialog = false
                                FirebaseAuth.getInstance().signOut()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFD32F2F)
                            )
                        ) {
                            Text("Déconnexion")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) {
                            Text("Annuler", color = Color(0xFF058851))
                        }
                    }
                )
            }
        }
    }
}

// ---------------------------
// Structure de données ManagerMenuItem
// ---------------------------
data class ManagerMenuItem(
    val label: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

// ---------------------------
// Carte Profil Manager
// ---------------------------
@Composable
fun ManagerProfileCard(name: String, role: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logos),
                contentDescription = "Photo Profil",
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.Black
                )
                Text(
                    text = role,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(
                Icons.Default.Edit,
                contentDescription = "Modifier",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ---------------------------
// Carte Section Manager
// ---------------------------
@Composable
fun ManagerSectionCard(
    title: String,
    navController: NavController,
    items: List<ManagerMenuItem>
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = Color.Gray,
        modifier = Modifier.padding(bottom = 8.dp)
    )

    Card(
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(vertical = 4.dp)) {
            items.forEachIndexed { index, item ->
                ManagerServiceItem(
                    label = item.label,
                    icon = item.icon,
                    iconTint = item.color,
                    onClick = item.onClick
                )

                if (index < items.size - 1) {
                    Divider(
                        color = Color.LightGray.copy(alpha = 0.5f),
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        }
    }
}

// ---------------------------
// Élément de service cliquable Manager
// ---------------------------
@Composable
fun ManagerServiceItem(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconTint.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp),
                tint = iconTint
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
            color = Color.Black
        )

        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = "Suivant",
            tint = Color.Gray,
            modifier = Modifier.size(20.dp)
        )
    }
}