package com.example.presenceit2day.ui.theme.InscriptionUtilisateur

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.presenceit2day.Viewmodel.AuthViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitDetailsScreen(
    navController: NavController,
    visitId: String
) {
    val authViewModel: AuthViewModel = viewModel()

    // Variables locales pour l'état
    var visit by remember { mutableStateOf<com.example.presenceit2day.Viewmodel.Visit?>(null) }
    var isLoading by remember { mutableStateOf(true) } // Commencer en true
    var error by remember { mutableStateOf<String?>(null) }

    val coroutineScope = rememberCoroutineScope()

    // Fonction pour charger les données de la visite
    fun loadVisitData() {
        if (visitId.isNotBlank()) {
            isLoading = true
            error = null
            coroutineScope.launch {
                try {
                    // Réinitialiser la visite avant de recharger
                    visit = null

                    // Utiliser fetchVisitDetails au lieu de fetchVisitById
                    authViewModel.fetchVisitDetails(visitId)

                    // Attendre que les données se chargent
                    kotlinx.coroutines.delay(500)

                    // Observer le StateFlow pour les changements
                    val fetchedVisit = authViewModel.selectedVisit.value

                    if (fetchedVisit != null && fetchedVisit.id.isNotBlank()) {
                        visit = fetchedVisit
                    } else {
                        error = "Visite non trouvée ou ID invalide"
                    }
                } catch (e: Exception) {
                    error = "Erreur lors du chargement: ${e.localizedMessage ?: e.message}"
                    e.printStackTrace()
                } finally {
                    isLoading = false
                }
            }
        } else {
            error = "ID de visite invalide"
            isLoading = false
        }
    }

    // Charger les données de la visite au démarrage
    LaunchedEffect(visitId) {
        if (visitId.isNotBlank()) {
            loadVisitData()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails de la visite") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (visit?.status == "ENTER") {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        authViewModel.checkOutVisitor(
                                            visitId = visitId,
                                            onSuccess = {
                                                // Recharger les données après succès
                                                loadVisitData()
                                            },
                                            onError = { errorMsg ->
                                                error = errorMsg
                                            }
                                        )
                                    } catch (e: Exception) {
                                        error = "Erreur: ${e.localizedMessage}"
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = "Aprouver la sortie")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5)) // Fond gris clair comme référence
        ) {
            if (isLoading) {
                // Écran de chargement complet
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF058851)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Chargement des détails...", color = Color.Gray)
                    }
                }
            } else if (error != null) {
                // Écran d'erreur
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            Icons.Default.ErrorOutline,
                            contentDescription = "Erreur",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = error ?: "Erreur inconnue",
                            fontSize = 18.sp,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { navController.popBackStack() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF058851)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Retour à la liste")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { loadVisitData() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF058851)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Réessayer")
                        }
                    }
                }
            } else if (visit != null) {
                // Afficher les détails de la visite
                VisitDetailsContent(
                    visit = visit!!,
                    navController = navController,
                    onCheckOut = {
                        coroutineScope.launch {
                            try {
                                authViewModel.checkOutVisitor(
                                    visitId = visit!!.id,
                                    onSuccess = { loadVisitData() },
                                    onError = { errorMsg -> error = errorMsg }
                                )
                            } catch (e: Exception) {
                                error = "Erreur: ${e.localizedMessage}"
                            }
                        }
                    },
                    onCancel = {
                        coroutineScope.launch {
                            try {
                                authViewModel.updateVisit(
                                    visitId = visit!!.id,
                                    updates = mapOf("status" to "CANCELLED"),
                                    onSuccess = { loadVisitData() },
                                    onError = { errorMsg -> error = errorMsg }
                                )
                            } catch (e: Exception) {
                                error = "Erreur: ${e.localizedMessage}"
                            }
                        }
                    }
                )
            } else {
                // Visite non trouvée
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            Icons.Default.SearchOff,
                            contentDescription = "Non trouvé",
                            modifier = Modifier.size(64.dp),
                            tint = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Visite non trouvée ou ID invalide",
                            fontSize = 18.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { navController.popBackStack() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF058851)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Retour à la liste")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisitDetailsContent(
    visit: com.example.presenceit2day.Viewmodel.Visit,
    navController: NavController,
    onCheckOut: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .background(Color(0xFFF5F5F5))
    ) {
        // En-tête avec statut
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Photo/avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF058851).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Visiteur",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF058851)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nom du visiteur
                Text(
                    text = visit.getDisplayName(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Badge de statut
                Box(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = when (visit.status) {
                                    "ENTER" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                    "EXIT" -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                    "COMPLETED" -> Color(0xFF9E9E9E).copy(alpha = 0.1f)
                                    "CANCELLED" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                    else -> Color.Gray.copy(alpha = 0.1f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (visit.status) {
                                    "ENTER" -> Icons.Default.CheckCircle
                                    "EXIT" -> Icons.Default.Logout
                                    "COMPLETED" -> Icons.Default.Done
                                    "CANCELLED" -> Icons.Default.Cancel
                                    else -> Icons.Default.Info
                                },
                                contentDescription = null,
                                tint = when (visit.status) {
                                    "ENTER" -> Color(0xFF4CAF50)
                                    "EXIT" -> Color(0xFF2196F3)
                                    "COMPLETED" -> Color(0xFF9E9E9E)
                                    "CANCELLED" -> Color(0xFFF44336)
                                    else -> Color.Gray
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when (visit.status) {
                                    "ENTER" -> "VISITE EN COURS"
                                    "EXIT" -> "VISITE TERMINÉE"
                                    "COMPLETED" -> "VISITE COMPLÈTE"
                                    "CANCELLED" -> "VISITE ANNULÉE"
                                    else -> "STATUT INCONNU"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (visit.status) {
                                    "ENTER" -> Color(0xFF4CAF50)
                                    "EXIT" -> Color(0xFF2196F3)
                                    "COMPLETED" -> Color(0xFF9E9E9E)
                                    "CANCELLED" -> Color(0xFFF44336)
                                    else -> Color.Gray
                                }
                            )
                        }
                    }
                }
            }
        }

        // Informations personnelles
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = "Informations personnelles",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Informations Personnelles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = visit.getDisplayEmail()
                )

                if (visit.userPhone.isNotBlank()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.Phone,
                        label = "Téléphone",
                        value = visit.userPhone
                    )
                }

                if (visit.company.isNotBlank()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.Business,
                        label = "Entreprise",
                        value = visit.company
                    )
                }
            }
        }

        // Détails de la visite
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Détails de la visite",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Détails de la Visite",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    icon = Icons.Default.Description,
                    label = "Motif de visite",
                    value = visit.visitReason.ifEmpty { "Non spécifié" }
                )

                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )

                InfoRow(
                    icon = Icons.Default.ContactPage,
                    label = "Personne à contacter",
                    value = visit.contactPerson.ifEmpty { "Non spécifié" }
                )

                if (visit.visitDate.isNotBlank()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.CalendarToday,
                        label = "Date de visite planifiée",
                        value = visit.visitDate
                    )
                }

                if (visit.hostName.isNotBlank()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.Person,
                        label = "Hôte",
                        value = visit.hostName
                    )
                }

                if (visit.location.isNotBlank()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.LocationOn,
                        label = "Lieu",
                        value = visit.location
                    )
                }

                if (visit.department.isNotBlank()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.Business,
                        label = "Département",
                        value = visit.department
                    )
                }
            }
        }

        // Horaires
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = "Horaires",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Horaires",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    icon = Icons.Default.Login,
                    label = "Heure d'arrivée",
                    value = visit.formatCheckInTime()
                )

                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )

                InfoRow(
                    icon = Icons.Default.Logout,
                    label = "Heure de départ",
                    value = visit.checkOutTime?.let {
                        try {
                            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(it.toDate())
                        } catch (e: Exception) {
                            "Date invalide"
                        }
                    } ?: "En attente"
                )

                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )

                InfoRow(
                    icon = Icons.Default.Timer,
                    label = "Durée",
                    value = visit.getDuration()
                )
            }
        }

        // Notes (si disponibles)
        if (visit.notes.isNotBlank()) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Notes,
                            contentDescription = "Notes",
                            tint = Color(0xFF058851),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Notes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = visit.notes,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = Color(0xFF444444)
                    )
                }
            }
        }

        // Boutons d'action
        if (visit.status == "ENTER") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Bouton Enregistrer la sortie
                        Button(
                            onClick = onCheckOut,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp), // Hauteur augmentée pour plus de rectangle
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            shape = RoundedCornerShape(8.dp) // Coins moins arrondis
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "La sortie",
                                    fontSize = 14.sp, // Texte un peu plus petit
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Bouton Annuler la visite
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp), // Hauteur augmentée pour plus de rectangle
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFF44336),
                                containerColor = Color.Transparent
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                width = 1.dp
                            ),
                            shape = RoundedCornerShape(8.dp) // Coins moins arrondis
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Cancel,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Annuler",
                                    fontSize = 14.sp, // Texte un peu plus petit
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Date de création
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = "Créé le",
                    tint = Color(0xFF058851),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Date de création",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = try {
                            SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.FRANCE).format(visit.createdAt.toDate())
                        } catch (e: Exception) {
                            "Date non disponible"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF333333)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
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
                fontWeight = FontWeight.Medium,
                color = Color(0xFF333333)
            )
        }
    }
}