package com.example.presenceit2day.ui.theme.ListeUtilisateur

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.ui.text.font.FontStyle
import java.text.SimpleDateFormat
import java.util.*

// Déclarez les fonctions en dehors de la fonction composable

// Fonction pour modifier un utilisateur
fun updateUser(
    userId: String,
    updates: Map<String, Any>,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val db = FirebaseFirestore.getInstance()

    db.collection("users").document(userId)
        .update(updates)
        .addOnSuccessListener {
            onSuccess()
        }
        .addOnFailureListener { e ->
            onError("Erreur lors de la mise à jour: ${e.message}")
        }
}

// Fonction pour activer/désactiver un utilisateur
fun toggleUserStatus(
    userId: String,
    currentStatus: Boolean,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val updates = mapOf(
        "isActive" to !currentStatus,
        "updatedAt" to FieldValue.serverTimestamp()
    )

    updateUser(userId, updates, onSuccess, onError)
}

// SystemUser.kt
data class SystemUser(
    val id: String = "",
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "",
    val birthDate: String = "",
    val identityType: String = "",
    val province: String = "",
    val commune: String = "",
    val zone: String = "",
    val colline: String = "",
    val role: String = "",
    val createdAt: String = "",
    val isActive: Boolean = true
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserDetailsScreen(navController: NavController, userId: String?) {
    var user by remember { mutableStateOf<SystemUser?>(null) }
    var isLoading by remember { mutableStateOf(true) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Fonction pour formater la date
    fun formatDate(timestamp: Timestamp): String {
        return try {
            val date = timestamp.toDate()
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRENCH)
            sdf.format(date)
        } catch (e: Exception) {
            "Date non disponible"
        }
    }

    fun formatBirthDate(dateString: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH)
            val date = sdf.parse(dateString)
            val outputSdf = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
            outputSdf.format(date)
        } catch (e: Exception) {
            dateString // Retourne la chaîne originale si le parsing échoue
        }
    }

    // Fonction pour charger les détails utilisateur
    fun loadUserDetails(userId: String) {
        coroutineScope.launch {
            try {
                isLoading = true
                val db = FirebaseFirestore.getInstance()
                val document = db.collection("users").document(userId).get().await()

                if (document.exists()) {
                    val timestamp = document.getTimestamp("createdAt")
                    val createdAtFormatted = if (timestamp != null) {
                        formatDate(timestamp)
                    } else {
                        "Non disponible"
                    }

                    user = SystemUser(
                        id = document.id,
                        userId = document.getString("userId") ?: document.id,
                        firstName = document.getString("firstName") ?: "Non renseigné",
                        lastName = document.getString("lastName") ?: "Non renseigné",
                        email = document.getString("email") ?: "Non renseigné",
                        phone = document.getString("phone") ?: "Non renseigné",
                        gender = document.getString("gender") ?: "Non renseigné",
                        birthDate = formatBirthDate(document.getString("birthDate") ?: ""),
                        identityType = document.getString("identityType") ?: "Non renseigné",
                        province = document.getString("province") ?: "Non renseigné",
                        commune = document.getString("commune") ?: "Non renseigné",
                        zone = document.getString("zone") ?: "Non renseigné",
                        colline = document.getString("colline") ?: "Non renseigné",
                        role = document.getString("role") ?: "Utilisateur",
                        createdAt = createdAtFormatted,
                        isActive = document.getBoolean("isActive") ?: true
                    )
                } else {
                    Toast.makeText(context, "Utilisateur non trouvé", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }

            } catch (e: Exception) {
                Log.e("UserDetailsScreen", "Erreur chargement détails: ${e.message}")
                Toast.makeText(context, "Erreur de chargement", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    // Charger les données au démarrage
    LaunchedEffect(userId) {
        if (userId != null) {
            loadUserDetails(userId)
        } else {
            Toast.makeText(context, "ID utilisateur non valide", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Détails Utilisateur",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF058851))
            }
        } else if (user == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("Utilisateur non trouvé", color = Color.Gray)
            }
        } else {
            val currentUser = user!!

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF5F5F5))
            ) {
                item {
                    // Carte profil
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Avatar avec initiales
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .background(
                                        color = Color(0xFF058851).copy(alpha = 0.1f),
                                        shape = RoundedCornerShape(40.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                val initials = buildString {
                                    if (currentUser.firstName.isNotEmpty() && currentUser.firstName != "Non renseigné")
                                        append(currentUser.firstName.first().uppercase())
                                    if (currentUser.lastName.isNotEmpty() && currentUser.lastName != "Non renseigné")
                                        append(currentUser.lastName.first().uppercase())
                                }.ifEmpty { "?" }

                                Text(
                                    text = initials,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF058851)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "${currentUser.firstName} ${currentUser.lastName}",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // RÔLE ET STATUT SUR LA MÊME LIGNE
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Badge rôle
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = when (currentUser.role) {
                                                "PDG" -> Color(0xFFFF9800)
                                                "Employe" -> Color(0xFF2196F3)
                                                "Stagiaire" -> Color(0xFF4CAF50)
                                                "Visiteur" -> Color(0xFF9C27B0)
                                                else -> Color(0xFF607D8B)
                                            },
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = when (currentUser.role) {
                                            "PDG" -> "PDG"
                                            "Employe" -> "Employé"
                                            "Stagiaire" -> "Stagiaire"
                                            "Visiteur" -> "Visiteur"
                                            else -> currentUser.role
                                        },
                                        color = Color.White,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                // Statut compte
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = if (currentUser.isActive) Color(0xFF4CAF50) else Color(0xFFF44336),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (currentUser.isActive) "✓ Actif" else "✗ Inactif",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    // Section 1: Informations personnelles
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "👤 Informations personnelles",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Genre
                            InfoRow(icon = Icons.Default.Wc, label = "Genre", value = currentUser.gender)

                            // Ligne séparatrice
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.3f),
                                thickness = 1.dp
                            )

                            // Date de naissance
                            InfoRow(icon = Icons.Default.Cake, label = "Date de naissance", value = currentUser.birthDate)

                            // Ligne séparatrice
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.3f),
                                thickness = 1.dp
                            )

                            // Type d'identité
                            InfoRow(icon = Icons.Default.Badge, label = "Type d'identité", value = currentUser.identityType)
                        }
                    }

                    // Section 2: Contact et Localisation combinées
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Titre Contact
                            Text(
                                text = "📞 Contact & Localisation",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )

                            // Email
                            InfoRow(icon = Icons.Default.Email, label = "Email", value = currentUser.email)

                            // Ligne séparatrice
                            Divider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = Color.LightGray.copy(alpha = 0.3f),
                                thickness = 1.dp
                            )

                            // Téléphone
                            InfoRow(icon = Icons.Default.Phone, label = "Téléphone", value = currentUser.phone)

                            // Ligne séparatrice
                            Divider(
                                modifier = Modifier.padding(vertical = 12.dp),
                                color = Color.LightGray.copy(alpha = 0.3f),
                                thickness = 1.dp
                            )

                            // Localisation sous forme de chemin hiérarchique
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.LocationOn,
                                    contentDescription = "Localisation",
                                    tint = Color(0xFF058851),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Localisation",
                                        fontSize = 12.sp,
                                        color = Color.Gray,
                                        modifier = Modifier.padding(bottom = 4.dp)
                                    )

                                    // Affichage hiérarchique de la localisation
                                    Text(
                                        text = buildString {
                                            append(currentUser.province)
                                            if (currentUser.commune.isNotEmpty() && currentUser.commune != "Non renseigné") {
                                                append(" / ${currentUser.commune}")
                                            }
                                            if (currentUser.zone.isNotEmpty() && currentUser.zone != "Non renseigné") {
                                                append(" / ${currentUser.zone}")
                                            }
                                            if (currentUser.colline.isNotEmpty() && currentUser.colline != "Non renseigné") {
                                                append(" / ${currentUser.colline}")
                                            }
                                        }.ifEmpty { "Non renseignée" },
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 22.sp
                                    )
                                }
                            }
                        }
                    }

                    // Section 4: Informations système
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "⚙️ Informations système",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            // Rôle
                            InfoRow(
                                icon = Icons.Default.Business,
                                label = "Rôle",
                                value = when(currentUser.role) {
                                    "PDG" -> "PDG"
                                    "Employe" -> "Employé"
                                    "Stagiaire" -> "Stagiaire"
                                    "Visiteur" -> "Visiteur"
                                    else -> currentUser.role
                                }
                            )

                            // Ligne séparatrice
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.3f),
                                thickness = 1.dp
                            )

                            // Date d'inscription
                            InfoRow(
                                icon = Icons.Default.DateRange,
                                label = "Date d'inscription",
                                value = currentUser.createdAt
                            )

                            // Ligne séparatrice
                            Divider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.LightGray.copy(alpha = 0.3f),
                                thickness = 1.dp
                            )

                            // Statut
                            InfoRow(
                                icon = Icons.Default.Info,
                                label = "Statut",
                                value = if (currentUser.isActive) "Actif" else "Inactif"
                            )
                        }
                    }

                    // Section 5: Actions
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "⚡ Actions",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Button(
                                onClick = {
                                    // Ouvrir l'écran de modification
                                    navController.navigate("edit_user/${currentUser.id}")
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF2196F3)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Modifier", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Modifier l'utilisateur")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    // Basculer le statut actif/inactif
                                    coroutineScope.launch {
                                        try {
                                            toggleUserStatus(
                                                userId = currentUser.id,
                                                currentStatus = currentUser.isActive,
                                                onSuccess = {
                                                    // Mettre à jour l'état local
                                                    user = currentUser.copy(isActive = !currentUser.isActive)

                                                    // Afficher un message
                                                    Toast.makeText(
                                                        context,
                                                        if (currentUser.isActive)
                                                            "✅ Compte désactivé avec succès"
                                                        else
                                                            "✅ Compte activé avec succès",
                                                        Toast.LENGTH_LONG
                                                    ).show()

                                                    // Recharger les données
                                                    loadUserDetails(currentUser.id)
                                                },
                                                onError = { errorMsg ->
                                                    Toast.makeText(context, "❌ $errorMsg", Toast.LENGTH_LONG).show()
                                                }
                                            )
                                        } catch (e: Exception) {
                                            Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_LONG).show()
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (currentUser.isActive) Color(0xFFF44336) else Color(0xFF4CAF50)
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(
                                    if (currentUser.isActive) Icons.Default.Block else Icons.Default.CheckCircle,
                                    contentDescription = "Statut",
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (currentUser.isActive) "Désactiver le compte" else "Activer le compte")
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedButton(
                                onClick = { navController.popBackStack() },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Retour", modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Retour à la liste")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = Color(0xFF058851),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 12.sp,
                color = Color.Gray
            )
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}