// Fichier: EmployeeNotificationsScreen.kt
package com.example.presenceit2day.ui.theme.Accueil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log
import com.example.presenceit2day.Logique.JustificationResponse
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeeNotificationsScreen(navController: NavController) {
    // 🔥 ÉTATS POUR LES DONNÉES FIREBASE
    var justificationResponses by remember { mutableStateOf<List<JustificationResponse>>(emptyList()) }
    var isLoadingResponses by remember { mutableStateOf(false) }

    // 🔥 Filtres améliorés
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showStatistics by remember { mutableStateOf(false) }

    // 🔥 Récupérer l'ID de l'utilisateur courant depuis Firebase
    val currentUserId = remember {
        FirebaseAuth.getInstance().currentUser?.uid ?: ""
    }

    val currentUserEmail = remember {
        FirebaseAuth.getInstance().currentUser?.email ?: ""
    }

    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val coroutineScope = rememberCoroutineScope()

    // 🔥 FONCTION: Charger les données Firebase (justification_responses)
    fun loadJustificationResponses() {
        if (currentUserId.isEmpty()) {
            Toast.makeText(context, "Utilisateur non connecté", Toast.LENGTH_SHORT).show()
            return
        }

        coroutineScope.launch {
            try {
                isLoadingResponses = true
                Log.d("FirebaseData", "Début du chargement des données pour userId: $currentUserId")

                // 🔥 CHARGER LES DONNÉES DEPUIS LA COLLECTION "justification_responses"
                val snapshot = db.collection("justification_responses")
                    .whereEqualTo("senderUserId", currentUserId)
                    .orderBy("responseDate", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val responsesList = mutableListOf<JustificationResponse>()

                Log.d("FirebaseData", "Nombre de documents trouvés: ${snapshot.documents.size}")

                for (document in snapshot.documents) {
                    try {
                        val data = document.data

                        Log.d("FirebaseData", "Document ID: ${document.id}")

                        val response = JustificationResponse(
                            id = document.id,
                            justificationId = data?.get("justificationId") as? String ?: "",
                            justificationTitle = data?.get("justificationTitle") as? String ?: "",
                            justificationDescription = data?.get("justificationDescription") as? String ?: "",
                            justificationDate = data?.get("justificationDate") as? String ?: "",
                            justificationType = data?.get("justificationType") as? String ?: "",
                            justificationStatus = data?.get("justificationStatus") as? String ?: "",

                            senderUserId = data?.get("senderUserId") as? String ?: "",
                            senderName = data?.get("senderName") as? String ?: "",
                            senderRole = data?.get("senderRole") as? String ?: "",
                            senderEmail = data?.get("senderEmail") as? String ?: "",

                            reviewerId = data?.get("reviewerId") as? String ?: "",
                            reviewerName = data?.get("reviewerName") as? String ?: "",
                            reviewerRole = data?.get("reviewerRole") as? String ?: "",
                            reviewerEmail = data?.get("reviewerEmail") as? String ?: "",

                            reviewerNote = data?.get("reviewerNote") as? String ?: "",
                            responseDate = data?.get("responseDate") as? com.google.firebase.Timestamp,
                            createdAt = data?.get("createdAt") as? com.google.firebase.Timestamp
                        )

                        responsesList.add(response)

                    } catch (e: Exception) {
                        Log.e("FirebaseData", "❌ Erreur parsing document ${document.id}: ${e.message}")
                        e.printStackTrace()
                    }
                }

                justificationResponses = responsesList
                Log.d("FirebaseData", "✅ Total réponses chargées: ${responsesList.size}")

                if (responsesList.isNotEmpty()) {
                    Toast.makeText(context, "${responsesList.size} réponse(s) chargée(s)", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.e("FirebaseData", "❌ Erreur chargement: ${e.message}")
                e.printStackTrace()
                Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isLoadingResponses = false
            }
        }
    }

    // 🔥 CHARGER automatiquement les données au démarrage
    LaunchedEffect(Unit) {
        if (currentUserId.isNotEmpty()) {
            loadJustificationResponses()
        } else {
            Toast.makeText(context, "Veuillez vous connecter", Toast.LENGTH_SHORT).show()
        }
    }

    // Fonction pour formater la date timestamp
    fun formatDate(timestamp: com.google.firebase.Timestamp?): String {
        return try {
            if (timestamp != null) {
                val date = timestamp.toDate()
                val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                sdf.format(date)
            } else {
                "Date inconnue"
            }
        } catch (e: Exception) {
            "Date inconnue"
        }
    }

    // 🔥 Fonction pour formater la date string (ex: "04/01/2026")
    fun formatDateString(dateString: String?): String {
        return if (dateString.isNullOrEmpty()) {
            "Date inconnue"
        } else {
            try {
                if (dateString.matches(Regex("\\d{2}/\\d{2}/\\d{4}"))) {
                    return dateString
                }
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val date = inputFormat.parse(dateString)
                outputFormat.format(date)
            } catch (e: Exception) {
                dateString
            }
        }
    }

    // 🔥 Types disponibles pour le filtre
    val availableTypes = remember(justificationResponses) {
        justificationResponses.map { it.justificationType }.distinct().sorted()
    }

    // 🔥 Filtrer les réponses Firebase
    val filteredResponses = remember(justificationResponses, selectedStatus, selectedType, searchQuery) {
        justificationResponses.filter { response ->
            // Filtrer par statut
            val matchesStatus = selectedStatus == null ||
                    response.justificationStatus.equals(selectedStatus, ignoreCase = true)

            // Filtrer par type
            val matchesType = selectedType == null ||
                    response.justificationType.equals(selectedType, ignoreCase = true)

            // Filtrer par recherche
            val matchesSearch = searchQuery.isEmpty() ||
                    response.justificationTitle.contains(searchQuery, ignoreCase = true) ||
                    response.justificationDescription.contains(searchQuery, ignoreCase = true) ||
                    response.justificationType.contains(searchQuery, ignoreCase = true) ||
                    response.reviewerNote.contains(searchQuery, ignoreCase = true) ||
                    response.reviewerName.contains(searchQuery, ignoreCase = true) ||
                    response.justificationStatus.contains(searchQuery, ignoreCase = true)

            matchesStatus && matchesType && matchesSearch
        }
    }

    // 🔥 Statistiques (pour le badge et les indicateurs)
    val totalResponses = filteredResponses.size
    val approvedResponses = filteredResponses.count { it.justificationStatus == "approved" }
    val rejectedResponses = filteredResponses.count { it.justificationStatus == "rejected" }
    val pendingResponses = totalResponses - approvedResponses - rejectedResponses

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mes Réponses",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // Icône de statistiques
                    IconButton(
                        onClick = { showStatistics = !showStatistics },
                        enabled = justificationResponses.isNotEmpty()
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Close else Icons.Default.Insights,
                            contentDescription = if (showStatistics) "Fermer statistiques" else "Voir statistiques",
                            tint = if (justificationResponses.isEmpty()) Color.Gray else Color(0xFF058851)
                        )
                    }

                    // Icône de rafraîchissement
                    IconButton(
                        onClick = { loadJustificationResponses() },
                        enabled = !isLoadingResponses
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Rafraîchir",
                            tint = if (isLoadingResponses) Color.Gray else Color(0xFF058851)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // Afficher les statistiques
            if (showStatistics && justificationResponses.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(120.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF058851)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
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
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "📊 Statistiques",
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            IconButton(
                                onClick = { showStatistics = false },
                                modifier = Modifier.size(22.dp)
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
                            StatisticsItem(label = "Total", value = totalResponses, color = Color(0xFF3498DB))
                            StatisticsItem(label = "En attente", value = pendingResponses, color = Color(0xFFFF9800))
                            StatisticsItem(label = "Approuvées", value = approvedResponses, color = Color(0xFF4CAF50))
                            StatisticsItem(label = "Rejetées", value = rejectedResponses, color = Color(0xFFF44336))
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
                    label = { Text("Rechercher par titre, type, statut...") },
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

            // Section des filtres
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
            if (filteredResponses.isNotEmpty() && (selectedStatus != null || selectedType != null || searchQuery.isNotEmpty())) {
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
                                text = "${filteredResponses.size} réponse(s) trouvée(s)",
                                fontSize = 13.sp,
                                color = Color(0xFF1976D2),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "Total: ${justificationResponses.size}",
                            fontSize = 12.sp,
                            color = Color(0xFF2196F3)
                        )
                    }
                }
            }

            // Gestion des différents états
            if (isLoadingResponses) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF058851))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chargement de vos réponses...",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else if (filteredResponses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            Icons.Default.Assignment,
                            contentDescription = "Aucune réponse",
                            tint = Color.Gray,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedStatus != null || selectedType != null)
                                "Aucune réponse ne correspond à vos critères"
                            else
                                "Aucune réponse de justification",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Vos réponses de justification apparaîtront ici",
                            fontSize = 14.sp,
                            color = Color.LightGray
                        )
                    }
                }
            } else {
                // Liste des réponses
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(filteredResponses) { response ->
                        UserResponseCard(
                            response = response,
                            onClick = {
                                if (response.justificationId.isNotEmpty()) {
                                    navController.navigate("justification_details/${response.justificationId}")
                                } else {
                                    Toast.makeText(context, "Détails non disponibles", Toast.LENGTH_SHORT).show()
                                }
                            },
                            formatDate = { timestamp -> formatDate(timestamp) },
                            formatDateString = { dateString -> formatDateString(dateString) }
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun UserResponseCard(
    response: JustificationResponse,
    onClick: () -> Unit,
    formatDate: (com.google.firebase.Timestamp?) -> String,
    formatDateString: (String?) -> String
) {
    // 🔥 DÉTERMINER LE STATUT
    val status = response.justificationStatus
    val statusColor = when (status.lowercase()) {
        "approved" -> Color(0xFF4CAF50)
        "rejected" -> Color(0xFFF44336)
        else -> Color(0xFFFF9800)
    }

    val statusIcon = when (status.lowercase()) {
        "approved" -> Icons.Default.CheckCircle
        "rejected" -> Icons.Default.Cancel
        else -> Icons.Default.Schedule
    }

    val statusText = when (status.lowercase()) {
        "approved" -> "Approuvé"
        "rejected" -> "Rejeté"
        else -> "En attente"
    }

    // 🔥 FORMATER LA DATE DE RÉPONSE
    val responseDateFormatted = if (response.responseDate != null) {
        formatDate(response.responseDate)
    } else if (response.createdAt != null) {
        formatDate(response.createdAt)
    } else {
        "Date inconnue"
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
                        text = response.justificationTitle.ifEmpty { "Sans titre" },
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
                                    color = when (response.justificationType) {
                                        "Retard" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                        "Absence" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                        else -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = response.justificationType.ifEmpty { "Non spécifié" },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = when (response.justificationType) {
                                    "Retard" -> Color(0xFFFF9800)
                                    "Absence" -> Color(0xFFF44336)
                                    else -> Color(0xFF2196F3)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = formatDateString(response.justificationDate),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                // Statut
                Box(
                    modifier = Modifier
                        .background(
                            color = statusColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = statusText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = statusColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Description (tronquée)
            if (response.justificationDescription.isNotEmpty()) {
                Text(
                    text = response.justificationDescription.take(150) +
                            if (response.justificationDescription.length > 150) "..." else "",
                    fontSize = 14.sp,
                    color = Color(0xFF555555),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // 🔥 Note du réviseur (si disponible)
            if (response.reviewerNote.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Comment,
                                contentDescription = "Note",
                                tint = Color(0xFF757575),
                                modifier = Modifier.size(14.dp)
                            )
                            
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = response.reviewerNote,
                            fontSize = 13.sp,
                            color = Color(0xFF333333)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Informations supplémentaires
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rôle et réviseur
                Column(modifier = Modifier.weight(1f)) {
                    // Rôle du réviseur
                    if (response.reviewerRole.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Work,
                                contentDescription = "Rôle",
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = response.reviewerRole,
                                fontSize = 11.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }

                    // Nom du réviseur
                    if (response.reviewerName.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Réviseur",
                                tint = Color(0xFF666666),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = response.reviewerName,
                                fontSize = 11.sp,
                                color = Color(0xFF666666),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Date de réponse
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = "Date réponse",
                        tint = Color(0xFF666666),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = responseDateFormatted,
                        fontSize = 11.sp,
                        color = Color(0xFF666666)
                    )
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