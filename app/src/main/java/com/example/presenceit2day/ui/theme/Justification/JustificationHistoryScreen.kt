package com.example.presenceit2day.ui.theme.Justification

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.presenceit2day.Logique.Justification
import com.example.presenceit2day.Viewmodel.JustificationViewModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JustificationHistoryScreen(navController: NavController) {
    // États pour la liste des justifications
    var justificationsList by remember { mutableStateOf<List<Justification>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var currentUserId by remember { mutableStateOf<String?>(null) }
    var showStatistics by remember { mutableStateOf(false) } // Nouvel état pour afficher les statistiques

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var listenerRegistration: ListenerRegistration? by remember { mutableStateOf(null) }

    // Injection du ViewModel
    val justificationViewModel = JustificationViewModel()

    // Fonction pour charger les justifications PERSONNELLES
    fun loadUserJustifications() {
        coroutineScope.launch {
            try {
                isLoading = true

                // Récupérer l'utilisateur courant
                val auth = FirebaseAuth.getInstance()
                val currentUser = auth.currentUser

                if (currentUser == null) {
                    Toast.makeText(context, "❌ Vous devez être connecté", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                    return@launch
                }

                currentUserId = currentUser.uid // Stocker l'ID utilisateur

                Log.d("JustificationHistory", "Chargement des justifications pour l'utilisateur: ${currentUser.uid}")

                // CORRECTION ICI: Utiliser getUserJustifications au lieu de getAllJustifications
                val userJustifications = justificationViewModel.getUserJustifications(currentUser.uid)
                justificationsList = userJustifications

                Log.d("JustificationHistory", "Justifications chargées: ${userJustifications.size}")

                // Écouteur en temps réel POUR L'UTILISATEUR CONNECTÉ SEULEMENT
                val db = FirebaseFirestore.getInstance()
                listenerRegistration?.remove()
                listenerRegistration = db.collection("justifications")
                    .whereEqualTo("userId", currentUser.uid) // CORRECTION ICI: Filtrer par userId
                    .orderBy("submittedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e("JustificationHistory", "Erreur écouteur: ${error.message}")
                            return@addSnapshotListener
                        }

                        if (snapshot != null) {
                            val updatedJustifications = mutableListOf<Justification>()
                            for (document in snapshot.documents) {
                                try {
                                    val justification = Justification(
                                        id = document.id,
                                        type = document.getString("type") ?: "",
                                        title = document.getString("title") ?: "",
                                        description = document.getString("description") ?: "",
                                        date = document.getString("date") ?: "",
                                        startTime = document.getString("startTime") ?: "",
                                        endDate = document.getString("endDate") ?: "",
                                        status = document.getString("status") ?: "pending",
                                        userId = document.getString("userId") ?: "",
                                        userName = document.getString("userName") ?: "",
                                        userEmail = document.getString("userEmail") ?: "",
                                        submittedAt = document.getTimestamp("submittedAt"),
                                        reviewedBy = document.getString("reviewedBy") ?: "",
                                        reviewedAt = document.getTimestamp("reviewedAt"),
                                        responseNote = document.getString("responseNote") ?: ""
                                    )
                                    updatedJustifications.add(justification)
                                } catch (e: Exception) {
                                    Log.e("JustificationHistory", "Erreur conversion document ${document.id}: ${e.message}")
                                }
                            }

                            justificationsList = updatedJustifications
                            Log.d("JustificationHistory", "Mise à jour en temps réel: ${updatedJustifications.size} justifications")
                        }
                    }

                if (userJustifications.isEmpty()) {
                    Toast.makeText(context, "📭 Vous n'avez soumis aucune justification", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "✅ ${userJustifications.size} justification(s) trouvée(s)", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.e("JustificationHistory", "Erreur chargement justifications: ${e.message}")
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // Charger les justifications au démarrage
    LaunchedEffect(Unit) {
        loadUserJustifications() // Nom changé pour refléter la fonction
    }

    // Nettoyer l'écouteur
    DisposableEffect(Unit) {
        onDispose {
            listenerRegistration?.remove()
            Log.d("JustificationHistory", "Écouteur nettoyé")
        }
    }

    // Filtrer les justifications (déjà personnelles)
    val filteredJustifications = justificationsList.filter { justification ->
        val matchesSearch = searchQuery.isEmpty() ||
                justification.title.contains(searchQuery, ignoreCase = true) ||
                justification.description.contains(searchQuery, ignoreCase = true) ||
                justification.type.contains(searchQuery, ignoreCase = true) ||
                justification.date.contains(searchQuery, ignoreCase = true)

        val matchesStatus = selectedStatus == null ||
                justification.status.equals(selectedStatus, ignoreCase = true)

        val matchesType = selectedType == null ||
                justification.type.equals(selectedType, ignoreCase = true)

        matchesSearch && matchesStatus && matchesType
    }

    // Calculer les statistiques
    val pendingCount = justificationsList.count { it.status == "pending" }
    val approvedCount = justificationsList.count { it.status == "approved" }
    val rejectedCount = justificationsList.count { it.status == "rejected" }
    val totalCount = justificationsList.size

    // Types disponibles pour le filtre
    val availableTypes = remember(justificationsList) {
        justificationsList.map { it.type }.distinct().sorted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "📜 Mes Justifications",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // Remplacer l'icône de recherche par celle de statistiques
                    IconButton(
                        onClick = { showStatistics = !showStatistics },
                        enabled = !isLoading && justificationsList.isNotEmpty()
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Close else Icons.Default.Insights,
                            contentDescription = if (showStatistics) "Fermer statistiques" else "Voir statistiques",
                            tint = if (isLoading) Color.Gray else Color(0xFF058851)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("justification_screen")
                },
                containerColor = Color(0xFF058851)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nouvelle justification")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // Afficher les statistiques si l'utilisateur a cliqué sur l'icône
            // Afficher les statistiques si l'utilisateur a cliqué sur l'icône
            if (showStatistics && justificationsList.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(120.dp), // Hauteur réduite
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF058851) // Couleur modifiée
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp), // Padding réduit
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // En-tête compact
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Insights,
                                    contentDescription = "Statistiques",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp) // Taille réduite
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "📊 Statistiques",
                                    color = Color.White,
                                    fontSize = 15.sp, // Police plus petite
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = { showStatistics = false },
                                modifier = Modifier.size(22.dp) // Bouton plus petit
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Fermer",
                                    tint = Color.White
                                )
                            }
                        }

                        // Toutes les statistiques sur une seule ligne
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatisticsItem(label = "Total", value = totalCount, color = Color(0xFF3498DB))
                            StatisticsItem(label = "En attente", value = pendingCount, color = Color(0xFFFF9800))
                            StatisticsItem(label = "Approuvées", value = approvedCount, color = Color(0xFF4CAF50))
                            StatisticsItem(label = "Rejetées", value = rejectedCount, color = Color(0xFFF44336))
                        }
                    }
                }
            }

            // Barre de recherche
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Rechercher par type, date...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Rechercher")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" }
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Effacer")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
            }

            // Section des filtres (tous sur une seule ligne)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Filtres :",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF666666),
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Tous les filtres sur une seule ligne avec scroll horizontal
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Filtre "Tout"
                        FilterChip(
                            selected = selectedStatus == null && selectedType == null,
                            onClick = {
                                selectedStatus = null
                                selectedType = null
                                searchQuery = ""
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.AllInclusive,
                                        contentDescription = "Tout",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tout", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        // Filtres par statut
                        FilterChip(
                            selected = selectedStatus == "pending",
                            onClick = {
                                selectedStatus = if (selectedStatus == "pending") null else "pending"
                                selectedType = null
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = "En attente",
                                        tint = Color(0xFFFF9800),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("En attente", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedStatus == "approved",
                            onClick = {
                                selectedStatus = if (selectedStatus == "approved") null else "approved"
                                selectedType = null
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Approuvé",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Approuvé", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedStatus == "rejected",
                            onClick = {
                                selectedStatus = if (selectedStatus == "rejected") null else "rejected"
                                selectedType = null
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = "Rejeté",
                                        tint = Color(0xFFF44336),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Rejeté", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        // Filtres par type
                        availableTypes.forEach { type ->
                            FilterChip(
                                selected = selectedType == type,
                                onClick = {
                                    selectedType = if (selectedType == type) null else type
                                    selectedStatus = null
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (type) {
                                                "Retard" -> Icons.Default.Schedule
                                                "Absence" -> Icons.Default.Warning
                                                else -> Icons.Default.Info
                                            },
                                            contentDescription = type,
                                            tint = when (type) {
                                                "Retard" -> Color(0xFFFF9800)
                                                "Absence" -> Color(0xFFF44336)
                                                else -> Color(0xFF2196F3)
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(type, fontSize = 12.sp)
                                    }
                                },
                                modifier = Modifier.height(32.dp)
                            )
                        }
                    }

                    // Afficher les filtres appliqués
                    if (selectedStatus != null || selectedType != null || searchQuery.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE8F5E9)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Filtres actifs:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    )

                                    val filters = mutableListOf<String>()
                                    if (selectedStatus != null) {
                                        filters.add("Statut: ${when (selectedStatus) {
                                            "pending" -> "En attente"
                                            "approved" -> "Approuvé"
                                            "rejected" -> "Rejeté"
                                            else -> selectedStatus
                                        }}")
                                    }
                                    if (selectedType != null) filters.add("Type: $selectedType")
                                    if (searchQuery.isNotEmpty()) filters.add("Recherche: \"$searchQuery\"")

                                    if (filters.isNotEmpty()) {
                                        Text(
                                            text = filters.joinToString(", "),
                                            fontSize = 10.sp,
                                            color = Color(0xFF4CAF50),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = {
                                        selectedStatus = null
                                        selectedType = null
                                        searchQuery = ""
                                    }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Clear,
                                            contentDescription = "Effacer",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Effacer",
                                            fontSize = 11.sp,
                                            color = Color(0xFFF44336)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Indicateur des résultats
            if (filteredJustifications.isNotEmpty() && (selectedStatus != null || selectedType != null || searchQuery.isNotEmpty())) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE3F2FD)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FilterList,
                                contentDescription = "Filtres",
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${filteredJustifications.size} justification(s) trouvée(s)",
                                fontSize = 13.sp,
                                color = Color(0xFF1976D2),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "Total: $totalCount",
                            fontSize = 12.sp,
                            color = Color(0xFF2196F3)
                        )
                    }
                }
            }

            // Liste des justifications
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF058851))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chargement de vos justifications...",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else if (filteredJustifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Aucune justification",
                            tint = Color.Gray,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedStatus != null || selectedType != null)
                                "Aucune justification ne correspond à vos critères"
                            else
                                "Vous n'avez soumis aucune justification",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Utilisez le formulaire pour soumettre votre première justification",
                            fontSize = 14.sp,
                            color = Color.LightGray
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = {
                                navController.navigate("justification_screen")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF058851)
                            )
                        ) {
                            Text("Soumettre une justification")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(filteredJustifications) { justification ->
                        JustificationHistoryCard(
                            justification = justification,
                            onClick = {
                                navController.navigate("justification_details/${justification.id}")
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsItem(label: String, value: Int, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontSize = 20.sp, // Taille réduite
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp
        )
        Text(
            text = label,
            color = color.copy(alpha = 0.9f),
            fontSize = 10.sp, // Police plus petite
            fontWeight = FontWeight.Medium,
            lineHeight = 10.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
@Composable
fun JustificationHistoryCard(
    justification: Justification,
    onClick: () -> Unit
) {
    // Fonction locale pour formater le timestamp
    fun formatTimestamp(timestamp: Timestamp): String {
        return try {
            val date = timestamp.toDate()
            val sdf = SimpleDateFormat("dd/MM/yyyy à HH:mm", Locale.getDefault())
            sdf.format(date)
        } catch (e: Exception) {
            "Date inconnue"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // En-tête
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = justification.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Type et Date
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = when (justification.type) {
                                        "Retard" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                        "Absence" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                        else -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = justification.type,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = when (justification.type) {
                                    "Retard" -> Color(0xFFFF9800)
                                    "Absence" -> Color(0xFFF44336)
                                    else -> Color(0xFF2196F3)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = justification.date,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        if (justification.type == "Retard" && justification.startTime.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "à ${justification.startTime}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }

                        if (justification.type == "Absence" && justification.endDate.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "→ ${justification.endDate}",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                // Statut
                Box(
                    modifier = Modifier
                        .background(
                            color = when (justification.status) {
                                "approved" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                "rejected" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                else -> Color(0xFFFF9800).copy(alpha = 0.1f)
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (justification.status) {
                                "approved" -> Icons.Default.CheckCircle
                                "rejected" -> Icons.Default.Cancel
                                else -> Icons.Default.Schedule
                            },
                            contentDescription = null,
                            tint = when (justification.status) {
                                "approved" -> Color(0xFF4CAF50)
                                "rejected" -> Color(0xFFF44336)
                                else -> Color(0xFFFF9800)
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (justification.status) {
                                "approved" -> "Approuvé"
                                "rejected" -> "Rejeté"
                                else -> "En attente"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = when (justification.status) {
                                "approved" -> Color(0xFF4CAF50)
                                "rejected" -> Color(0xFFF44336)
                                else -> Color(0xFFFF9800)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Description (tronquée)
            if (justification.description.isNotEmpty()) {
                Text(
                    text = justification.description.take(150) +
                            if (justification.description.length > 150) "..." else "",
                    fontSize = 14.sp,
                    color = Color(0xFF555555),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Informations supplémentaires
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Date de soumission
                justification.submittedAt?.let { timestamp ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = "Date de soumission",
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatTimestamp(timestamp),
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Notes de réponse (si disponible)
                if (justification.responseNote.isNotEmpty() && justification.status != "pending") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Comment,
                            contentDescription = "Réponse",
                            tint = Color(0xFF666666),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Réponse reçue",
                            fontSize = 11.sp,
                            color = Color(0xFF666666),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bouton Voir les détails
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF058851)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Voir les détails")
            }
        }
    }
}