package com.example.presenceit2day.ui.theme.Presence

import androidx.compose.foundation.background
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

val PrimaryGreen = Color(0xFF058851)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresenceHistoryScreen(navController: NavController) {
    val presenceViewModel: PresenceViewModel = viewModel()
    val presenceRecords by presenceViewModel.presenceRecords.collectAsState()
    val isLoading by presenceViewModel.isLoading.collectAsState()
    val context = LocalContext.current

    val currentUser = FirebaseAuth.getInstance().currentUser
    var userName by remember { mutableStateOf("") }
    var userFirstName by remember { mutableStateOf("") }
    var userLastName by remember { mutableStateOf("") }
    var userRole by remember { mutableStateOf("") }

    // États pour les filtres
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDateFilter by remember { mutableStateOf<String?>(null) }

    // Supprimer les doublons basés sur l'ID et le timestamp
    val uniquePresenceRecords = remember(presenceRecords) {
        presenceRecords.distinctBy { it.id }.sortedByDescending { it.timestamp }
    }

    // Statuts disponibles pour le filtre
    val statusTypes = remember(uniquePresenceRecords) {
        uniquePresenceRecords.map { it.status }.distinct().sorted()
    }

    // Dates disponibles pour la recherche
    val availableDates = remember(uniquePresenceRecords) {
        uniquePresenceRecords.map { it.date }.distinct().sortedDescending()
    }

    // Filtrer les enregistrements selon les filtres appliqués
    val filteredRecords = remember(uniquePresenceRecords, selectedStatus, searchQuery, selectedDateFilter) {
        uniquePresenceRecords.filter { record ->
            val matchesStatus = selectedStatus == null || record.status == selectedStatus
            val matchesSearch = searchQuery.isEmpty() ||
                    record.scanType.contains(searchQuery, ignoreCase = true) ||
                    record.notes.contains(searchQuery, ignoreCase = true) ||
                    record.date.contains(searchQuery, ignoreCase = true)
            val matchesDateFilter = selectedDateFilter == null || record.date == selectedDateFilter

            matchesStatus && matchesSearch && matchesDateFilter
        }
    }

    // Grouper par date pour l'affichage
    val recordsByDate = remember(filteredRecords) {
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

    // États pour l'affichage des statistiques
    var showStatistics by remember { mutableStateOf(false) }

    // Statistiques personnelles (basées sur les enregistrements uniques)
    val statistics = remember(uniquePresenceRecords) {
        val totalRecords = uniquePresenceRecords.size
        val presentCount = uniquePresenceRecords.count { it.status == "Présent" }
        val lateCount = uniquePresenceRecords.count { it.status == "Retard" }
        val absentCount = uniquePresenceRecords.count { it.status.contains("Absent") }
        val exitCount = uniquePresenceRecords.count { it.status == "Sortie normale" }

        mapOf(
            "Total" to totalRecords,
            "Présent" to presentCount,
            "Retard" to lateCount,
            "Absent" to absentCount,
            "Sortie" to exitCount
        )
    }

    // Charger les présences au démarrage avec suppression des doublons
    LaunchedEffect(Unit) {
        if (currentUser != null) {
            // Récupérer les infos utilisateur
            try {
                val db = FirebaseFirestore.getInstance()
                val userDoc = db.collection("users").document(currentUser.uid).get().await()

                if (userDoc.exists()) {
                    userFirstName = userDoc.getString("firstName") ?: ""
                    userLastName = userDoc.getString("lastName") ?: ""
                    userName = "$userFirstName $userLastName".trim()
                    if (userName.isEmpty()) {
                        userName = currentUser.email?.substringBefore("@") ?: "Utilisateur"
                    }
                    userRole = userDoc.getString("role") ?: "Employé"

                    // Charger uniquement les présences de l'utilisateur connecté
                    presenceViewModel.loadPresenceRecords(currentUser.uid)
                }
            } catch (e: Exception) {
                // Ignorer l'erreur
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("📋 Historique des Présences", fontSize = 18.sp)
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
                    // Remplacer l'icône d'actualisation par celle de statistiques
                    IconButton(
                        onClick = { showStatistics = !showStatistics },
                        enabled = !isLoading && uniquePresenceRecords.isNotEmpty()
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Close else Icons.Default.Insights,
                            contentDescription = if (showStatistics) "Fermer statistiques" else "Voir statistiques",
                            tint = if (isLoading) Color.Gray else PrimaryGreen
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
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = PrimaryGreen)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Chargement de vos présences...", color = Color.Gray)
                    }
                }
            } else if (uniquePresenceRecords.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Aucun historique",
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
                            text = "Scannez un QR code pour enregistrer votre première présence",
                            fontSize = 14.sp,
                            color = Color.LightGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = {
                                navController.navigate("qrScanner/Entrée")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PrimaryGreen
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.width(200.dp)
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scanner")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Scanner un QR Code")
                        }
                    }
                }
            } else {
                // Afficher les statistiques si l'utilisateur a cliqué sur l'icône
                if (showStatistics) {
                    StatisticsSectionPersonal(
                        statistics = statistics,
                        onClose = { showStatistics = false }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Section des filtres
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
                        // Barre de recherche améliorée avec date
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Rechercher par type, notes, date...") },
                            modifier = Modifier.fillMaxWidth(),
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

                        Spacer(modifier = Modifier.height(12.dp))

                        // Filtres en ligne horizontale
                        Text(
                            text = "Filtrer par :",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF666666),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Row avec scroll horizontal pour les filtres
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Filtre "Tous les statuts"
                            FilterChip(
                                selected = selectedStatus == null && selectedDateFilter == null,
                                onClick = {
                                    selectedStatus = null
                                    selectedDateFilter = null
                                },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.AllInclusive,
                                            contentDescription = "Tous",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tout", fontSize = 12.sp)
                                    }
                                },
                                modifier = Modifier.height(32.dp)
                            )

                            // Filtres par statut
                            statusTypes.forEach { status ->
                                FilterChip(
                                    selected = selectedStatus == status,
                                    onClick = {
                                        selectedStatus = if (selectedStatus == status) null else status
                                        selectedDateFilter = null
                                    },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = when (status) {
                                                    "Présent" -> Icons.Default.CheckCircle
                                                    "Retard" -> Icons.Default.Schedule
                                                    "Sortie normale" -> Icons.Default.ExitToApp
                                                    "Absent non justifié" -> Icons.Default.Warning
                                                    else -> Icons.Default.Info
                                                },
                                                contentDescription = status,
                                                tint = when (status) {
                                                    "Présent" -> Color(0xFF4CAF50)
                                                    "Retard" -> Color(0xFFFF9800)
                                                    "Sortie normale" -> Color(0xFF2196F3)
                                                    "Absent non justifié" -> Color(0xFFF44336)
                                                    else -> Color.Gray
                                                },
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(status, fontSize = 12.sp)
                                        }
                                    },
                                    modifier = Modifier.height(32.dp)
                                )
                            }

                            // Filtres par date (uniquement les 3 dates les plus récentes)
                            availableDates.take(3).forEach { date ->
                                FilterChip(
                                    selected = selectedDateFilter == date,
                                    onClick = {
                                        selectedDateFilter = if (selectedDateFilter == date) null else date
                                        selectedStatus = null
                                    },
                                    label = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                Icons.Default.CalendarToday,
                                                contentDescription = date,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(date, fontSize = 12.sp)
                                        }
                                    },
                                    modifier = Modifier.height(32.dp)
                                )
                            }
                        }
                    }
                }

                // Info des filtres appliqués
                if (selectedStatus != null || selectedDateFilter != null || searchQuery.isNotEmpty()) {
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
                                if (selectedStatus != null) filters.add("Statut: $selectedStatus")
                                if (selectedDateFilter != null) filters.add("Date: $selectedDateFilter")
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

                            TextButton(
                                onClick = {
                                    selectedStatus = null
                                    selectedDateFilter = null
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

                // Indicateur des données personnelles
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE3F2FD)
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Utilisateur",
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                if (userFirstName.isNotEmpty() && userLastName.isNotEmpty()) {
                                    Text(
                                        text = "$userFirstName $userLastName",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1976D2)
                                    )
                                    Text(
                                        text = "Rôle: $userRole",
                                        fontSize = 12.sp,
                                        color = Color(0xFF2196F3)
                                    )
                                } else {
                                    Text(
                                        text = "Vos présences personnelles",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1976D2)
                                    )
                                    Text(
                                        text = "Seulement vos scans sont affichés",
                                        fontSize = 12.sp,
                                        color = Color(0xFF2196F3)
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${uniquePresenceRecords.size} scan(s) unique(s)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1976D2)
                            )
                            Text(
                                text = "${filteredRecords.size} filtré(s)",
                                fontSize = 11.sp,
                                color = Color(0xFF2196F3)
                            )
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
                                DateHeaderPersonal(date = date, count = records.size)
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
                                PresenceRecordCardPersonal(
                                    record = record,
                                    userFirstName = userFirstName,
                                    userLastName = userLastName
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Espacement entre les dates
                            item {
                                Spacer(modifier = Modifier.height(16.dp))
                            }
                        }

                        // Total des résultats
                        item {
                            Text(
                                text = "${filteredRecords.size} présence(s) unique(s) trouvée(s)",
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
fun StatisticsSectionPersonal(statistics: Map<String, Int>, onClose: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryGreen // ✅ CORRECTION: Utilisation de PrimaryGreen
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Insights,
                        contentDescription = "Statistiques",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "📊 Vos Statistiques",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Bouton pour fermer les statistiques
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Fermer",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Grille de statistiques
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Première ligne : Total et Présent
                Column(modifier = Modifier.weight(1f)) {
                    StatisticsItemPersonal(label = "Total", value = statistics["Total"] ?: 0, color = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    StatisticsItemPersonal(label = "Présent", value = statistics["Présent"] ?: 0, color = Color(0xFFE0F7FA))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Deuxième ligne : Retard et Absent et Sortie
                Column(modifier = Modifier.weight(1f)) {
                    StatisticsItemPersonal(label = "Retard", value = statistics["Retard"] ?: 0, color = Color(0xFFFFF8E1))
                }
                Column(modifier = Modifier.weight(1f)) {
                    StatisticsItemPersonal(label = "Absent", value = statistics["Absent"] ?: 0, color = Color(0xFFFCE4EC))
                }
                Column(modifier = Modifier.weight(1f)) {
                    StatisticsItemPersonal(label = "Sortie", value = statistics["Sortie"] ?: 0, color = Color(0xFFE8EAF6))
                }
            }
        }
    }
}

@Composable
fun StatisticsItemPersonal(label: String, value: Int, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(vertical = 4.dp)
    ) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            color = color,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun DateHeaderPersonal(date: String, count: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryGreen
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
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$count présence(s)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PresenceRecordCardPersonal(record: PresenceRecord, userFirstName: String, userLastName: String) {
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
            // En-tête avec nom et prénom
            if (userFirstName.isNotEmpty() && userLastName.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Personne",
                            tint = Color(0xFF2C3E50),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$userFirstName $userLastName",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2C3E50)
                        )
                    }

                    // Date de la présence
                    Text(
                        text = record.date,
                        fontSize = 12.sp,
                        color = Color(0xFF666666)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Divider(color = Color.Gray.copy(alpha = 0.1f), thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Première ligne: Type de scan + Heure
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = record.scanType,
                            fontSize = 16.sp,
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

                // Badge de statut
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

            // Notes si présentes
            if (record.notes.isNotEmpty() && record.notes != "Scannage normal") {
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
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Timestamp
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

                // Indicateur personnel
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = "Votre scan",
                        tint = Color(0xFF2C3E50),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Votre scan",
                        fontSize = 9.sp,
                        color = Color(0xFF2C3E50),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

fun formatTimestamp(date: Date): String {
    return SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(date)
}