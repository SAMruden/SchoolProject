package com.example.presenceit2day.ui.theme.Justification

import android.util.Log
import androidx.compose.foundation.clickable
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
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextAlign
import com.example.presenceit2day.Viewmodel.JustificationViewModel
import kotlinx.coroutines.tasks.await
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JustificationApprovalScreen(navController: NavController) {
    var justifications by remember { mutableStateOf<List<Justification>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var userRole by remember { mutableStateOf<String?>(null) }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var selectedJustification by remember { mutableStateOf<Justification?>(null) }
    var dialogAction by remember { mutableStateOf("") }
    var responseNote by remember { mutableStateOf("") }
    var showStatistics by remember { mutableStateOf(false) } // Nouvel état pour statistiques
    var userName by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val justificationService = remember { JustificationViewModel() }
    var listenerRegistration: ListenerRegistration? by remember { mutableStateOf(null) }

    // Fonction pour charger TOUTES les justifications
    fun loadAllJustifications() {
        coroutineScope.launch {
            try {
                isLoading = true

                // 1. Vérifier si l'utilisateur est PDG ou DG
                val auth = FirebaseAuth.getInstance()
                val currentUser = auth.currentUser

                if (currentUser != null) {
                    val db = FirebaseFirestore.getInstance()
                    val userDoc = db.collection("users")
                        .document(currentUser.uid)
                        .get()
                        .await()

                    if (userDoc.exists()) {
                        val role = userDoc.getString("role") ?: ""
                        userRole = role

                        // Récupérer le nom de l'utilisateur
                        val firstName = userDoc.getString("firstName") ?: ""
                        val lastName = userDoc.getString("lastName") ?: ""
                        userName = "$firstName $lastName".trim()

                        // 2. Si l'utilisateur est PDG ou DG, charger TOUTES les justifications
                        if (role == "PDG" || role == "DG" || role == "Employe") {
                            // Construire la requête selon le filtre
                            val baseQuery = db.collection("justifications")

                            // Ajouter le filtre de statut si sélectionné
                            val query = if (selectedStatus != null) {
                                baseQuery.whereEqualTo("status", selectedStatus)
                            } else {
                                baseQuery
                            }.orderBy("submittedAt", com.google.firebase.firestore.Query.Direction.DESCENDING)

                            val snapshot = query.get().await()

                            justifications = snapshot.documents.mapNotNull { doc ->
                                try {
                                    Justification(
                                        id = doc.id,
                                        userId = doc.getString("userId") ?: "",
                                        userName = doc.getString("userName") ?: "",
                                        userEmail = doc.getString("userEmail") ?: "",
                                        type = doc.getString("type") ?: "",
                                        title = doc.getString("title") ?: "",
                                        description = doc.getString("description") ?: "",
                                        date = doc.getString("date") ?: "",
                                        startTime = doc.getString("startTime") ?: "",
                                        endDate = doc.getString("endDate") ?: "",
                                        status = doc.getString("status") ?: "pending",
                                        submittedAt = doc.getTimestamp("submittedAt"),
                                        reviewedAt = doc.getTimestamp("reviewedAt"),
                                        responseNote = doc.getString("responseNote") ?: "",
                                        reviewedBy = doc.getString("reviewedBy") ?: ""
                                    )
                                } catch (e: Exception) {
                                    Log.e("JustificationApproval", "Erreur conversion document ${doc.id}: ${e.message}")
                                    null
                                }
                            }

                            Log.d("JustificationApproval", "Justifications chargées: ${justifications.size}")

                            // Écouteur en temps réel pour les mises à jour
                            listenerRegistration?.remove()
                            listenerRegistration = query.addSnapshotListener { snapshot, error ->
                                if (error != null) {
                                    Log.e("JustificationApproval", "Erreur écouteur: ${error.message}")
                                    return@addSnapshotListener
                                }

                                if (snapshot != null) {
                                    val updatedJustifications = snapshot.documents.mapNotNull { doc ->
                                        try {
                                            Justification(
                                                id = doc.id,
                                                userId = doc.getString("userId") ?: "",
                                                userName = doc.getString("userName") ?: "",
                                                userEmail = doc.getString("userEmail") ?: "",
                                                type = doc.getString("type") ?: "",
                                                title = doc.getString("title") ?: "",
                                                description = doc.getString("description") ?: "",
                                                date = doc.getString("date") ?: "",
                                                startTime = doc.getString("startTime") ?: "",
                                                endDate = doc.getString("endDate") ?: "",
                                                status = doc.getString("status") ?: "pending",
                                                submittedAt = doc.getTimestamp("submittedAt"),
                                                reviewedAt = doc.getTimestamp("reviewedAt"),
                                                responseNote = doc.getString("responseNote") ?: "",
                                                reviewedBy = doc.getString("reviewedBy") ?: ""
                                            )
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }
                                    justifications = updatedJustifications
                                    Log.d("JustificationApproval", "Mise à jour en temps réel: ${updatedJustifications.size} justifications")
                                }
                            }
                        }
                    }
                }

            } catch (e: Exception) {
                Log.e("JustificationApproval", "Erreur chargement justifications: ${e.message}")
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    // Fonction pour approuver une justification
    fun approveJustification(justificationId: String, note: String = "") {
        coroutineScope.launch {
            try {
                val auth = FirebaseAuth.getInstance()
                val currentUser = auth.currentUser

                if (currentUser == null) {
                    Toast.makeText(context, "❌ Vous devez être connecté", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Récupérer le nom du reviewer
                val db = FirebaseFirestore.getInstance()
                val userDoc = db.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()

                val reviewerName = if (userDoc.exists()) {
                    val firstName = userDoc.getString("firstName") ?: ""
                    val lastName = userDoc.getString("lastName") ?: ""
                    "$firstName $lastName"
                } else {
                    ""
                }

                // Utilisation du service updateJustificationStatus
                val result = justificationService.updateJustificationStatus(
                    justificationId = justificationId,
                    status = "approved",
                    reviewerId = currentUser.uid,
                    reviewerName = reviewerName,
                    note = note
                )

                if (result.isSuccess) {
                    Toast.makeText(context, "✅ Justification approuvée", Toast.LENGTH_SHORT).show()
                    showDialog = false
                    responseNote = ""
                    // Recharger les justifications pour voir le changement
                    loadAllJustifications()
                } else {
                    Toast.makeText(context, "❌ Erreur: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.e("JustificationApproval", "Erreur approuver justification: ${e.message}")
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fonction pour rejeter une justification
    fun rejectJustification(justificationId: String, note: String = "") {
        coroutineScope.launch {
            try {
                val auth = FirebaseAuth.getInstance()
                val currentUser = auth.currentUser

                if (currentUser == null) {
                    Toast.makeText(context, "❌ Vous devez être connecté", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                // Récupérer le nom du reviewer
                val db = FirebaseFirestore.getInstance()
                val userDoc = db.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()

                val reviewerName = if (userDoc.exists()) {
                    val firstName = userDoc.getString("firstName") ?: ""
                    val lastName = userDoc.getString("lastName") ?: ""
                    "$firstName $lastName"
                } else {
                    ""
                }

                // Utilisation du service updateJustificationStatus
                val result = justificationService.updateJustificationStatus(
                    justificationId = justificationId,
                    status = "rejected",
                    reviewerId = currentUser.uid,
                    reviewerName = reviewerName,
                    note = note
                )

                if (result.isSuccess) {
                    Toast.makeText(context, "❌ Justification rejetée", Toast.LENGTH_SHORT).show()
                    showDialog = false
                    responseNote = ""
                    // Recharger les justifications pour voir le changement
                    loadAllJustifications()
                } else {
                    Toast.makeText(context, "❌ Erreur: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                Log.e("JustificationApproval", "Erreur rejeter justification: ${e.message}")
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fonction pour ouvrir le dialogue d'approbation/rejet
    fun openDialog(justification: Justification, action: String) {
        selectedJustification = justification
        dialogAction = action
        responseNote = ""
        showDialog = true
    }

    // Fonction pour confirmer l'action
    fun confirmAction() {
        selectedJustification?.let { justification ->
            when (dialogAction) {
                "approve" -> approveJustification(justification.id, responseNote)
                "reject" -> rejectJustification(justification.id, responseNote)
            }
        }
    }

    // Charger les justifications au démarrage et quand le filtre change
    LaunchedEffect(selectedStatus, selectedType) {
        loadAllJustifications()
    }

    // Nettoyer l'écouteur
    DisposableEffect(Unit) {
        onDispose {
            listenerRegistration?.remove()
        }
    }

    // CORRECTION DU FILTRAGE : les filtres statut et type fonctionnent ensemble maintenant
    val filteredJustifications = justifications.filter { justification ->
        val matchesSearch = searchQuery.isEmpty() ||
                justification.title.contains(searchQuery, ignoreCase = true) ||
                justification.userName.contains(searchQuery, ignoreCase = true) ||
                justification.description.contains(searchQuery, ignoreCase = true) ||
                justification.type.contains(searchQuery, ignoreCase = true) ||
                justification.date.contains(searchQuery, ignoreCase = true) ||
                justification.userEmail.contains(searchQuery, ignoreCase = true)

        val matchesStatus = selectedStatus == null ||
                justification.status.equals(selectedStatus, ignoreCase = true)

        val matchesType = selectedType == null ||
                justification.type.equals(selectedType, ignoreCase = true)

        matchesSearch && matchesStatus && matchesType  // ET logique entre tous les filtres
    }

    // Calculer les statistiques
    val pendingCount = justifications.count { it.status == "pending" }
    val approvedCount = justifications.count { it.status == "approved" }
    val rejectedCount = justifications.count { it.status == "rejected" }
    val totalCount = justifications.size

    // Types disponibles pour le filtre
    val availableTypes = remember(justifications) {
        justifications.map { it.type }.distinct().sorted()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("📋 Gestion des Justifications", fontSize = 18.sp)
                        if (userName.isNotEmpty() && userRole != null) {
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
                    // Remplacer l'icône de refresh par celle de statistiques
                    IconButton(
                        onClick = { showStatistics = !showStatistics },
                        enabled = !isLoading && justifications.isNotEmpty()
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Close else Icons.Default.Insights,
                            contentDescription = if (showStatistics) "Fermer statistiques" else "Voir statistiques",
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
            // Afficher les statistiques si l'utilisateur a cliqué sur l'icône
            if (showStatistics && justifications.isNotEmpty()) {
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
                    label = { Text("Rechercher par titre, nom, type, date...") },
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

            // Section des filtres (tous sur une seule ligne avec scroll)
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
                                // Ne pas réinitialiser selectedType ici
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
                                // Ne pas réinitialiser selectedType ici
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
                                // Ne pas réinitialiser selectedType ici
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
                                    // Ne pas réinitialiser selectedStatus ici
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

            // Contenu principal
            if (userRole != "PDG" && userRole != "DG" && userRole != "Employe") {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = "Accès refusé",
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Accès réservé",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Cette fonctionnalité est réservée aux PDG, DG et Employés autorisés",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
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
                        Text(
                            text = "Chargement des justifications...",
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
                            Icons.Default.Description,
                            contentDescription = "Aucune justification",
                            tint = Color.Gray,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedStatus != null || selectedType != null)
                                "Aucune justification ne correspond à vos critères"
                            else
                                "Aucune justification enregistrée",
                            fontSize = 16.sp,
                            color = Color.Gray
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Les utilisateurs peuvent soumettre des justifications via l'application",
                            fontSize = 14.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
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
                        JustificationManagerCard(
                            justification = justification,
                            onApprove = { openDialog(justification, "approve") },
                            onReject = { openDialog(justification, "reject") },
                            onViewDetails = {
                                navController.navigate("justification_details/${justification.id}")
                            },
                            userRole = userRole ?: ""
                        )
                    }
                }
            }
        }
    }

    // Dialogue pour l'approbation/rejet
    if (showDialog && selectedJustification != null) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                responseNote = ""
            },
            title = {
                Text(
                    text = if (dialogAction == "approve") "Approuver la justification" else "Rejeter la justification",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    selectedJustification?.let { justification ->
                        Text("Titre: ${justification.title}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("De: ${justification.userName}")
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Type: ${justification.type}")
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = responseNote,
                            onValueChange = { responseNote = it },
                            label = { Text("Note de réponse (optionnelle)") },
                            modifier = Modifier.fillMaxWidth(),
                            maxLines = 3,
                            placeholder = { Text("Ex: Justification acceptée, merci pour votre transparence") }
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { confirmAction() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (dialogAction == "approve") Color(0xFF4CAF50) else Color(0xFFF44336)
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(if (dialogAction == "approve") "CONFIRMER L'APPROBATION" else "CONFIRMER LE REJET")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDialog = false
                        responseNote = ""
                    }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun JustificationManagerCard(
    justification: Justification,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onViewDetails: () -> Unit,
    userRole: String = ""
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Ligne 1: Titre + Type + Statut
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Colonne gauche: Titre + Type
                Column(
                    modifier = Modifier.weight(2f)
                ) {
                    // Titre
                    Text(
                        text = justification.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Type (Retard/Absence)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (justification.type) {
                                "Retard" -> Icons.Default.Schedule
                                "Absence" -> Icons.Default.Warning
                                else -> Icons.Default.Info
                            },
                            contentDescription = "Type",
                            tint = when (justification.type) {
                                "Retard" -> Color(0xFFFF9800)
                                "Absence" -> Color(0xFFF44336)
                                else -> Color(0xFF2196F3)
                            },
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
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
                }

                // Badge statut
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
                        .padding(horizontal = 10.dp, vertical = 4.dp)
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
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (justification.status) {
                                "approved" -> "Approuvé"
                                "rejected" -> "Rejeté"
                                else -> "En attente"
                            },
                            fontSize = 11.sp,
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

            Spacer(modifier = Modifier.height(8.dp))

            // Ligne 2: Nom et Prénom
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Utilisateur",
                    tint = Color(0xFF058851),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = justification.userName,
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ligne 3: Date de soumission avec formatTimestamp
            justification.submittedAt?.let { timestamp ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = "Date de soumission",
                        tint = Color(0xFF666666),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Soumise le: ${formatTimestamp(timestamp)}",
                        fontSize = 13.sp,
                        color = Color(0xFF666666)
                    )
                }
            }

            // Ligne 4: Date et Heure spécifiques (uniquement pour Retard/Absence)
//            if (justification.type == "Retard" && justification.startTime.isNotEmpty()) {
//                Spacer(modifier = Modifier.height(8.dp))
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        Icons.Default.AccessTime,
//                        contentDescription = "Heure de retard",
//                        tint = Color(0xFFFF9800),
//                        modifier = Modifier.size(14.dp)
//                    )
//                    Spacer(modifier = Modifier.width(6.dp))
//                    Text(
//                        text = "Retard à: ${justification.startTime}",
//                        fontSize = 13.sp,
//                        color = Color(0xFFFF9800),
//                        fontWeight = FontWeight.Medium
//                    )
//                }
//            } else if (justification.type == "Absence" && justification.endDate.isNotEmpty()) {
//                Spacer(modifier = Modifier.height(8.dp))
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//                    Icon(
//                        Icons.Default.DateRange,
//                        contentDescription = "Période d'absence",
//                        tint = Color(0xFFF44336),
//                        modifier = Modifier.size(14.dp)
//                    )
//                    Spacer(modifier = Modifier.width(6.dp))
//                    Text(
//                        text = "Du ${justification.date} au ${justification.endDate}",
//                        fontSize = 13.sp,
//                        color = Color(0xFFF44336),
//                        fontWeight = FontWeight.Medium
//                    )
//                }
//            }

            Spacer(modifier = Modifier.height(12.dp))

            // Ligne 5: Actions
            Column {
                // Boutons d'approbation/rejet (seulement pour les justifications en attente)
                if (justification.status == "pending") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Bouton Approuver
                        Button(
                            onClick = onApprove,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = "Approuver",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Approuver", fontSize = 12.sp)
                            }
                        }

                        // Bouton Rejeter
                        Button(
                            onClick = onReject,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF44336)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Rejeter",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Rejeter", fontSize = 12.sp)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Bouton Détails (toujours visible)
                Button(
                    onClick = onViewDetails,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF058851)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Visibility,
                            contentDescription = "Détails",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Voir les détails", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

// Fonction utilitaire pour formater le timestamp
fun formatTimestamp(timestamp: com.google.firebase.Timestamp): String {
    return try {
        val date = timestamp.toDate()
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy à HH:mm", java.util.Locale.getDefault())
        sdf.format(date)
    } catch (e: Exception) {
        "Date inconnue"
    }
}