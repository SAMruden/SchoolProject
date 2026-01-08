package com.example.presenceit2day.ui.theme.SuiviPresences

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presenceit2day.Viewmodel.PresenceViewModel
import com.example.presenceit2day.Logique.PresenceRecord
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PDGPresenceTrackingScreen(navController: NavController) {
    val presenceViewModel: PresenceViewModel = viewModel()
    val allPresenceRecords by presenceViewModel.allPresenceRecords.collectAsState()
    val isLoading by presenceViewModel.isLoading.collectAsState()
    val context = LocalContext.current

    val currentUser = FirebaseAuth.getInstance().currentUser
    var userName by remember { mutableStateOf("") }
    var userRole by remember { mutableStateOf("") }
    var isAuthorized by remember { mutableStateOf(false) }

    // Filtres
    var selectedDate by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedUserType by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    // État pour afficher/masquer les statistiques
    var showStatistics by remember { mutableStateOf(false) }

    // Dates disponibles pour le filtre
    val availableDates = remember(allPresenceRecords) {
        allPresenceRecords.map { it.date }.distinct().sortedDescending()
    }

    // Types d'utilisateurs fixes pour le filtre
    val fixedUserTypes = listOf("Employé", "Stagiaire", "Visiteur")

    // Statuts fixes pour le filtre
    val fixedStatusTypes = listOf("Présent", "Retard", "Sortie")

    // Group by date pour une meilleure organisation
    val recordsByDate = remember(allPresenceRecords, selectedDate, selectedStatus, selectedUserType, searchQuery) {
        val filteredRecords = allPresenceRecords.filter { record ->
            val matchesDate = selectedDate.isEmpty() || record.date == selectedDate
            val matchesStatus = selectedStatus == null || record.status == selectedStatus
            val matchesUserType = selectedUserType == null || record.userRole == selectedUserType
            val matchesSearch = searchQuery.isEmpty() ||
                    record.userName.contains(searchQuery, ignoreCase = true) ||
                    record.userRole.contains(searchQuery, ignoreCase = true) ||
                    record.scanType.contains(searchQuery, ignoreCase = true)

            matchesDate && matchesStatus && matchesUserType && matchesSearch
        }

        filteredRecords.groupBy { it.date }
            .toList()
            .sortedByDescending { (date, _) ->
                try {
                    SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).parse(date)?.time ?: 0L
                } catch (e: Exception) {
                    0L
                }
            }
    }

    // Statistiques
    val statistics = remember(allPresenceRecords) {
        val totalUsers = allPresenceRecords.map { it.userId }.distinct().size
        val totalRecords = allPresenceRecords.size
        val presentCount = allPresenceRecords.count { it.status == "Présent" }
        val lateCount = allPresenceRecords.count { it.status == "Retard" }
        val absentCount = allPresenceRecords.count { it.status.contains("Absent") }

        mapOf(
            "Utilisateurs" to totalUsers,
            "Total" to totalRecords,
            "Présent" to presentCount,
            "Retard" to lateCount,
            "Absent" to absentCount
        )
    }

    // Charger toutes les présences au démarrage
    LaunchedEffect(Unit) {
        if (currentUser != null) {
            // Récupérer les infos utilisateur
            val db = FirebaseFirestore.getInstance()
            val userDoc = db.collection("users").document(currentUser.uid).get().await()

            if (userDoc.exists()) {
                val firstName = userDoc.getString("firstName") ?: ""
                val lastName = userDoc.getString("lastName") ?: ""
                userName = "$firstName $lastName".trim()
                if (userName.isEmpty()) {
                    userName = currentUser.email?.substringBefore("@") ?: "Utilisateur"
                }
                userRole = userDoc.getString("role") ?: "Employé"

                Log.d("PDGPresenceTracking", "Rôle utilisateur: $userRole")

                // Vérifier si l'utilisateur est autorisé (PDG ou Administrateur)
                isAuthorized = userRole == "PDG" || userRole == "Administrateur"

                if (isAuthorized) {
                    // Charger toutes les présences
                    presenceViewModel.loadAllPresenceRecords()
                    Log.d("PDGPresenceTracking", "Autorisé - Chargement des présences")
                } else {
                    // Rediriger vers l'historique normal si pas autorisé
                    Log.d("PDGPresenceTracking", "Non autorisé - Redirection")
                    navController.popBackStack()
                    navController.navigate("presence_history")
                }
            } else {
                Log.d("PDGPresenceTracking", "Document utilisateur non trouvé")
                navController.popBackStack()
            }
        } else {
            Log.d("PDGPresenceTracking", "Utilisateur non connecté")
            navController.popBackStack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("👑 Suivi des Présences PDG", fontSize = 18.sp)
                        if (userName.isNotEmpty()) {
                            Text(
                                text = "$userName • $userRole",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // Remplace l'icône d'actualisation par l'icône de filtre
                    IconButton(
                        onClick = { showStatistics = !showStatistics },
                        enabled = !isLoading
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Insights else Icons.Default.FilterAlt,
                            contentDescription = if (showStatistics) "Statistiques" else "Filtrer",
                            tint = if (isLoading) Color.Gray else Color(0xFF058851)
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
            if (!isAuthorized) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF058851))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Vérification des autorisations...", color = Color.Gray)
                    }
                }
            } else if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF058851))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Chargement des présences...", color = Color.Gray)
                    }
                }
            } else if (allPresenceRecords.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = "Aucune présence",
                            tint = Color.Gray,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            text = "Aucune présence enregistrée",
                            fontSize = 20.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Attendez que les utilisateurs enregistrent leur présence",
                            fontSize = 14.sp,
                            color = Color.LightGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                // Afficher les statistiques seulement si showStatistics est true
                if (showStatistics) {
                    StatisticsSectionPDG(statistics = statistics)
                }

                // Section des filtres unifiés
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        // Barre de recherche
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Rechercher par nom, rôle...") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(Icons.Default.Search, contentDescription = "Rechercher")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Titre unifié pour tous les filtres
                        Text(
                            text = "Filtrer par :",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Ligne unique avec tous les filtres
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Filtre "Toutes dates"
                            FilterChip(
                                selected = selectedDate.isEmpty(),
                                onClick = { selectedDate = "" },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.DateRange,
                                            contentDescription = "Toutes dates",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Toutes", fontSize = 11.sp)
                                    }
                                },
                                modifier = Modifier.height(32.dp)
                            )

                            // Filtres par date
                            availableDates.take(3).forEach { date ->
                                FilterChip(
                                    selected = selectedDate == date,
                                    onClick = { selectedDate = if (selectedDate == date) "" else date },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.CalendarToday,
                                                contentDescription = date,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(date, fontSize = 11.sp)
                                        }
                                    },
                                    modifier = Modifier.height(32.dp)
                                )
                            }

                            // Filtre "Tous statuts"
                            FilterChip(
                                selected = selectedStatus == null,
                                onClick = { selectedStatus = null },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.AllInclusive,
                                            contentDescription = "Tous statuts",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tous", fontSize = 11.sp)
                                    }
                                },
                                modifier = Modifier.height(32.dp)
                            )

                            // Filtres par statut
                            fixedStatusTypes.forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = { selectedStatus = if (selectedStatus == status) null else status },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = when (status) {
                                                    "Présent" -> Icons.Default.CheckCircle
                                                    "Retard" -> Icons.Default.Schedule
                                                    "Sortie" -> Icons.Default.ExitToApp
                                                    else -> Icons.Default.Info
                                                },
                                                contentDescription = status,
                                                tint = when (status) {
                                                    "Présent" -> Color(0xFF4CAF50)
                                                    "Retard" -> Color(0xFFFF9800)
                                                    "Sortie" -> Color(0xFF2196F3)
                                                    else -> Color.Gray
                                                },
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(status, fontSize = 11.sp)
                                        }
                                    },
                                    modifier = Modifier.height(32.dp)
                                )
                            }

                            // Filtre "Tous les rôles"
                            FilterChip(
                                selected = selectedUserType == null,
                                onClick = { selectedUserType = null },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Group,
                                            contentDescription = "Tous les rôles",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tous", fontSize = 11.sp)
                                    }
                                },
                                modifier = Modifier.height(32.dp)
                            )

                            // Filtres par type d'utilisateur
                            fixedUserTypes.forEach { type ->
                                FilterChip(
                                    selected = selectedUserType == type,
                                    onClick = { selectedUserType = if (selectedUserType == type) null else type },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = when (type) {
                                                    "Employé" -> Icons.Default.Person
                                                    "Stagiaire" -> Icons.Default.School
                                                    "Visiteur" -> Icons.Default.PersonOutline
                                                    else -> Icons.Default.Person
                                                },
                                                contentDescription = type,
                                                tint = when (type) {
                                                    "Employé" -> Color(0xFF4CAF50)
                                                    "Stagiaire" -> Color(0xFF2196F3)
                                                    "Visiteur" -> Color(0xFFFF9800)
                                                    else -> Color.Gray
                                                },
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(type, fontSize = 11.sp)
                                        }
                                    },
                                    modifier = Modifier.height(32.dp)
                                )
                            }
                        }
                    }
                }

                // Info des filtres appliqués
                if (selectedDate.isNotEmpty() || selectedStatus != null || selectedUserType != null || searchQuery.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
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
                                    text = "Filtres appliqués:",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF2E7D32)
                                )

                                val filters = mutableListOf<String>()
                                if (selectedDate.isNotEmpty()) filters.add("Date: $selectedDate")
                                if (selectedStatus != null) filters.add("Statut: $selectedStatus")
                                if (selectedUserType != null) filters.add("Rôle: $selectedUserType")
                                if (searchQuery.isNotEmpty()) filters.add("Recherche: \"$searchQuery\"")

                                if (filters.isNotEmpty()) {
                                    Text(
                                        text = filters.joinToString(", "),
                                        fontSize = 10.sp,
                                        color = Color(0xFF4CAF50),
                                        maxLines = 1,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Row {
                                // Bouton Actualiser pour recharger les données
                                TextButton(
                                    onClick = {
                                        presenceViewModel.loadAllPresenceRecords()
                                    },
                                    modifier = Modifier.padding(end = 4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Refresh,
                                            contentDescription = "Actualiser",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Actualiser",
                                            fontSize = 11.sp,
                                            color = Color(0xFF2196F3)
                                        )
                                    }
                                }

                                // Bouton Effacer
                                TextButton(
                                    onClick = {
                                        selectedDate = ""
                                        selectedStatus = null
                                        selectedUserType = null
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

                // Liste des présences groupées par date
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    if (recordsByDate.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.SearchOff,
                                        contentDescription = "Aucun résultat",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(60.dp)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = "Aucune présence correspondant aux filtres",
                                        fontSize = 16.sp,
                                        color = Color.Gray
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Modifiez vos critères de recherche",
                                        fontSize = 14.sp,
                                        color = Color.LightGray
                                    )
                                }
                            }
                        }
                    } else {
                        // Pour chaque date
                        recordsByDate.forEach { (date, records) ->
                            // En-tête de la date
                            item {
                                DateHeaderPDG(date = date, count = records.size)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Trier les records par heure (plus tôt en premier)
                            val sortedRecords = records.sortedBy { record ->
                                try {
                                    SimpleDateFormat("HH:mm", Locale.getDefault()).parse(record.scanTime)?.time ?: 0L
                                } catch (e: Exception) {
                                    0L
                                }
                            }

                            // Items pour chaque présence
                            items(sortedRecords) { record ->
                                PresenceRecordCardPDG(record = record)
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Espacement entre les dates
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        // Total des résultats
                        item {
                            val totalFiltered = recordsByDate.sumOf { it.second.size }
                            Text(
                                text = "$totalFiltered présence(s) trouvée(s)",
                                fontSize = 12.sp,
                                color = Color.Gray,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(32.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatisticsSectionPDG(statistics: Map<String, Int>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF058851)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📊 Statistiques Globales PDG",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Icon(
                    Icons.Default.BarChart,
                    contentDescription = "Statistiques",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                statistics.forEach { (label, value) ->
                    StatisticItemPDG(label = label, value = value)
                }
            }
        }
    }
}

@Composable
fun StatisticItemPDG(label: String, value: Int) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = Color.White.copy(alpha = 0.9f),
            fontSize = 10.sp
        )
    }
}

@Composable
fun DateHeaderPDG(date: String, count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF058851)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Date",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "📅 $date",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    // Afficher le jour de la semaine
                    val dayOfWeek = remember(date) {
                        try {
                            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            val dateObj = dateFormat.parse(date)
                            val dayFormat = SimpleDateFormat("EEEE", Locale.FRENCH)
                            dayFormat.format(dateObj ?: Date())
                        } catch (e: Exception) {
                            ""
                        }
                    }

                    if (dayOfWeek.isNotEmpty()) {
                        Text(
                            text = dayOfWeek,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Badge avec le nombre d'enregistrements
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$count",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PresenceRecordCardPDG(record: PresenceRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (record.status) {
                "Présent" -> Color(0xFFE8F5E9)
                "Retard" -> Color(0xFFFFF3E0)
                "Absent non justifié" -> Color(0xFFFFEBEE)
                "Sortie normale" -> Color(0xFFE3F2FD)
                else -> Color(0xFFF5F5F5)
            }
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Première ligne: Utilisateur + Statut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.userName,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )

                    Text(
                        text = record.userRole,
                        fontSize = 12.sp,
                        color = Color(0xFF666666),
                        fontWeight = FontWeight.Medium
                    )
                }

                // Badge de statut PDG
                Box(
                    modifier = Modifier
                        .background(
                            color = when (record.status) {
                                "Présent" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                "Retard" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                "Absent non justifié" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                "Sortie normale" -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                else -> Color.Gray.copy(alpha = 0.1f)
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when (record.status) {
                                "Présent" -> Icons.Default.CheckCircle
                                "Retard" -> Icons.Default.Schedule
                                "Absent non justifié" -> Icons.Default.Warning
                                "Sortie normale" -> Icons.Default.ExitToApp
                                else -> Icons.Default.Info
                            },
                            contentDescription = record.status,
                            tint = when (record.status) {
                                "Présent" -> Color(0xFF4CAF50)
                                "Retard" -> Color(0xFFFF9800)
                                "Absent non justifié" -> Color(0xFFF44336)
                                "Sortie normale" -> Color(0xFF2196F3)
                                else -> Color.Gray
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = record.status,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = when (record.status) {
                                "Présent" -> Color(0xFF4CAF50)
                                "Retard" -> Color(0xFFFF9800)
                                "Absent non justifié" -> Color(0xFFF44336)
                                "Sortie normale" -> Color(0xFF2196F3)
                                else -> Color.Gray
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Deuxième ligne: Détails du scan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    // Type de scan avec icône
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Icon(
                            imageVector = when (record.scanType) {
                                "Entrée" -> Icons.Default.Login
                                "Sortie" -> Icons.Default.Logout
                                else -> Icons.Default.CompareArrows
                            },
                            contentDescription = record.scanType,
                            tint = when (record.scanType) {
                                "Entrée" -> Color(0xFF4CAF50)
                                "Sortie" -> Color(0xFF2196F3)
                                else -> Color.Gray
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = record.scanType,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    }

                    // Heure du scan
                    Text(
                        text = "À ${record.scanTime}",
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    )
                }

                // Badge avec l'ID utilisateur court
                Text(
                    text = "ID: ${record.userId.take(6)}...",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium
                )
            }

            // Notes si présentes
            if (record.notes.isNotEmpty() && record.notes != "Scannage normal") {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFAFAFA)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "Notes",
                            tint = Color(0xFF9E9E9E),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = record.notes,
                            fontSize = 12.sp,
                            color = Color(0xFF666666),
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Timestamp
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Enregistré: ${formatTimestamp(record.timestamp)}",
                    fontSize = 10.sp,
                    color = Color.LightGray
                )

                // Indicateur PDG
                Text(
                    text = "👑 Suivi PDG",
                    fontSize = 9.sp,
                    color = Color(0xFF2C3E50),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

fun formatTimestamp(date: Date): String {
    return SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(date)
}