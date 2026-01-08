// Fichier: NotificationsScreen.kt
package com.example.presenceit2day.ui.theme.Accueil

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import com.example.presenceit2day.Logique.Notification
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import java.text.SimpleDateFormat
import java.util.*

// ✅ IMPORT: Utilisez viewModel() standard (pas hiltViewModel)
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presenceit2day.Viewmodel.NotificationViewModel
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {
    // ✅ CORRECT: Utilisation de viewModel() standard sans Hilt
    val notificationViewModel: NotificationViewModel = viewModel()

    // Collecter les états du ViewModel
    val notifications by notificationViewModel.notifications.collectAsState()
    val isLoading by notificationViewModel.isLoading.collectAsState()
    val userRole by notificationViewModel.userRole.collectAsState()
    val userId by notificationViewModel.userId.collectAsState()
    var showStatistics by remember { mutableStateOf(false) } // État pour afficher/masquer les statistiques

    // États pour les filtres
    var selectedFilter by remember { mutableStateOf<String?>(null) } // "unread", "read", "mine", "all"
    var searchQuery by remember { mutableStateOf("") }

    val context = LocalContext.current

    // 🔥 MODIFICATION: Charger les notifications selon le rôle
    LaunchedEffect(userRole, userId) {
        if (userRole != null && userId != null) {
            if (userRole == "PDG" || userRole == "DG") {
                // PDG et DG voient TOUTES les notifications
                notificationViewModel.loadAllNotifications()
                Log.d("NotificationsScreen", "Chargement TOUTES les notifications pour $userRole")
            } else {
                // Autres rôles ne voient que LEURS notifications
                notificationViewModel.loadNotificationsForCurrentUser()
                Log.d("NotificationsScreen", "Chargement notifications PERSONNELLES pour $userRole ($userId)")
            }
        }
    }

    // Fonction pour formater la date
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

    // Fonction pour obtenir le texte du rôle
    fun getRoleDisplayText(role: String?): String {
        return when (role) {
            "PDG" -> "PDG"
            "DG" -> "Directeur Général"
            "employee" -> "Employé"
            "stagiaire" -> "Stagiaire"
            "visitor" -> "Visiteur"
            else -> role ?: "Utilisateur"
        }
    }

    // Fonction pour obtenir la couleur du rôle
    fun getRoleColor(role: String?): Color {
        return when (role) {
            "PDG" -> Color(0xFFD32F2F) // Rouge foncé
            "DG" -> Color(0xFF1976D2) // Bleu
            "employee" -> Color(0xFF388E3C) // Vert
            "stagiaire" -> Color(0xFFF57C00) // Orange
            "visitor" -> Color(0xFF7B1FA2) // Violet
            else -> Color(0xFF3498DB) // Bleu pour Utilisateur
        }
    }

    // 🔥 MODIFICATION: Filtrer les notifications selon l'accès AVEC RÔLE
    // 🔥 NOUVEAU: Les PDG/DG ne voient PAS les notifications "justification approuvée/rejetée"
    val filteredNotifications = remember(notifications, userRole, userId, selectedFilter, searchQuery) {
        notifications.filter { notification ->
            // 🔥 MODIFICATION: Filtrer selon le rôle
            val shouldShowNotification = when {
                userRole == "PDG" || userRole == "DG" -> {
                    // PDG et DG voient tout SAUF les notifications de type "justification approuvée/rejetée"
                    val isApprovalNotification = notification.title.contains("Justification approuvée", ignoreCase = true) ||
                            notification.title.contains("Justification rejetée", ignoreCase = true) ||
                            notification.message.contains("approuvée", ignoreCase = true) ||
                            notification.message.contains("rejetée", ignoreCase = true)

                    !isApprovalNotification // PDG/DG ne voient PAS les notifications d'approbation
                }
                else -> {
                    // Autres rôles ne voient que LEURS notifications
                    notification.userId == userId
                }
            }

            if (!shouldShowNotification) return@filter false

            // Filtrer par recherche
            val matchesSearch = searchQuery.isEmpty() ||
                    notification.title.contains(searchQuery, ignoreCase = true) ||
                    notification.message.contains(searchQuery, ignoreCase = true) ||
                    notification.type.contains(searchQuery, ignoreCase = true)

            // Filtrer par statut
            val matchesFilter = when (selectedFilter) {
                "unread" -> !notification.isRead
                "read" -> notification.isRead
                "mine" -> notification.userId == userId
                else -> true // "all" ou null
            }

            matchesSearch && matchesFilter
        }
    }

    // 🔥 MODIFICATION: Calculer les statistiques selon le rôle
    // Pour PDG/DG: compter toutes les notifications SAUF celles d'approbation
    // Pour autres: compter seulement leurs notifications
    val (totalCount, unreadCount, readCount, mineCount) = remember(notifications, userRole, userId) {
        val filteredForStats = notifications.filter { notification ->
            when {
                userRole == "PDG" || userRole == "DG" -> {
                    // Exclure les notifications d'approbation pour PDG/DG
                    val isApprovalNotification = notification.title.contains("Justification approuvée", ignoreCase = true) ||
                            notification.title.contains("Justification rejetée", ignoreCase = true)
                    !isApprovalNotification
                }
                else -> notification.userId == userId
            }
        }

        val total = filteredForStats.size
        val unread = filteredForStats.count { !it.isRead }
        val read = filteredForStats.count { it.isRead }
        val mine = filteredForStats.count { it.userId == userId }

        Triple4(total, unread, read, mine)
    }

    // Types disponibles pour le filtre (exclure certains types pour PDG/DG)
    val availableTypes = remember(notifications, userRole) {
        val allTypes = notifications.map { it.type }.distinct().sorted()

        if (userRole == "PDG" || userRole == "DG") {
            // PDG/DG ne voient pas les types liés aux justifications traitées
            allTypes.filter {
                !it.contains("approuvé", ignoreCase = true) &&
                        !it.contains("rejeté", ignoreCase = true)
            }
        } else {
            allTypes
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔔 Notifications", fontSize = 18.sp)
                            // 🔥 MODIFICATION: Afficher badge selon rôle
                            if (userRole == "PDG" || userRole == "DG") {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color(0xFFD32F2F), CircleShape)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = when (userRole) {
                                            "PDG" -> "PDG"
                                            "DG" -> "DG"
                                            else -> ""
                                        },
                                        fontSize = 10.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        userRole?.let { role ->
                            val displayText = getRoleDisplayText(role)
                            if (displayText.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Rôle: $displayText",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                    // Afficher l'info sur les permissions
                                    if (userRole == "PDG" || userRole == "DG") {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "• Voir tout (sans les approbations)",
                                            fontSize = 10.sp,
                                            color = Color(0xFF4CAF50),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        // Revenir en arrière
                        navController.popBackStack()
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // Remplacer les boutons par icône de statistiques
                    IconButton(
                        onClick = { showStatistics = !showStatistics },
                        enabled = !isLoading && notifications.isNotEmpty()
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
            // 🔥 MODIFICATION: Afficher message pour PDG/DG
            if ((userRole == "PDG" || userRole == "DG") && !isLoading) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (userRole == "PDG") Color(0xFFD32F2F).copy(alpha = 0.1f)
                        else Color(0xFF1976D2).copy(alpha = 0.1f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (userRole == "PDG") Icons.Default.Verified else Icons.Default.Security,
                            contentDescription = "Autorisation",
                            tint = if (userRole == "PDG") Color(0xFFD32F2F) else Color(0xFF1976D2),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (userRole == "PDG") "PDG - Notifications importantes" else "DG - Notifications importantes",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (userRole == "PDG") Color(0xFFD32F2F) else Color(0xFF1976D2)
                            )
                            Text(
                                text = "Vous voyez toutes les notifications SAUF les réponses aux justifications (seulement pour les concernés)",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                }
            }

            // Afficher les statistiques si l'utilisateur a cliqué sur l'icône
            if (showStatistics && notifications.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .height(140.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = when (userRole) {
                            "PDG" -> Color(0xFFD32F2F)
                            "DG" -> Color(0xFF1976D2)
                            else -> Color(0xFF058851)
                        }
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

                        // 🔥 MODIFICATION: Statistiques selon rôle
                        if (userRole == "PDG" || userRole == "DG") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatisticsItem(label = "Total", value = totalCount, color = Color(0xFF2C3E50))
                                StatisticsItem(label = "Non lues", value = unreadCount, color = Color(0xFFFF9800))
                                StatisticsItem(label = "Lues", value = readCount, color = Color(0xFF4CAF50))
                                StatisticsItem(label = "Vos", value = mineCount, color = Color(0xFF9C27B0))
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatisticsItem(label = "Total", value = totalCount, color = Color(0xFF2C3E50))
                                StatisticsItem(label = "Non lues", value = unreadCount, color = Color(0xFFFF9800))
                                StatisticsItem(label = "Lues", value = readCount, color = Color(0xFF4CAF50))
                            }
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
                    label = { Text("Rechercher par titre, type...") },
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
                            selected = selectedFilter == null,
                            onClick = { selectedFilter = null },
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

                        // Filtre "Non lues"
                        FilterChip(
                            selected = selectedFilter == "unread",
                            onClick = { selectedFilter = if (selectedFilter == "unread") null else "unread" },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = "Non lues",
                                        tint = Color(0xFFFF9800),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Non lues", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        // Filtre "Lues"
                        FilterChip(
                            selected = selectedFilter == "read",
                            onClick = { selectedFilter = if (selectedFilter == "read") null else "read" },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.DoneAll,
                                        contentDescription = "Lues",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Lues", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        // 🔥 MODIFICATION: Afficher "Mes notifications" seulement pour PDG/DG ou si l'utilisateur en a
                        if (userRole == "PDG" || userRole == "DG" || mineCount > 0) {
                            FilterChip(
                                selected = selectedFilter == "mine",
                                onClick = { selectedFilter = if (selectedFilter == "mine") null else "mine" },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Person,
                                            contentDescription = "Mes notifications",
                                            tint = Color(0xFF9C27B0),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Mes", fontSize = 12.sp)
                                    }
                                },
                                modifier = Modifier.height(32.dp)
                            )
                        }

                        // Filtres par type
                        availableTypes.forEach { type ->
                            FilterChip(
                                selected = selectedFilter == type,
                                onClick = { selectedFilter = if (selectedFilter == type) null else type },
                                label = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = when (type) {
                                                "justification" -> Icons.Default.Assignment
                                                "presence" -> Icons.Default.CheckCircle
                                                "warning" -> Icons.Default.Warning
                                                "info" -> Icons.Default.Info
                                                "visitor" -> Icons.Default.Person
                                                else -> Icons.Default.Notifications
                                            },
                                            contentDescription = type,
                                            tint = when (type) {
                                                "justification" -> Color(0xFF9C27B0)
                                                "presence" -> Color(0xFF4CAF50)
                                                "warning" -> Color(0xFFFF9800)
                                                "info" -> Color(0xFF2196F3)
                                                "visitor" -> Color(0xFF7B1FA2)
                                                else -> Color(0xFF757575)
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
                    if (selectedFilter != null || searchQuery.isNotEmpty()) {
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
                                    if (selectedFilter != null) {
                                        filters.add("Filtre: ${when (selectedFilter) {
                                            "unread" -> "Non lues"
                                            "read" -> "Lues"
                                            "mine" -> "Mes notifications"
                                            else -> selectedFilter ?: ""
                                        }}")
                                    }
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

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Bouton "Marquer tout comme lu"
                                    if (selectedFilter == "unread" || searchQuery.isNotEmpty()) {
                                        TextButton(
                                            onClick = {
                                                if (userRole == "PDG" || userRole == "DG") {
                                                    // PDG/DG peuvent tout marquer comme lu
                                                    notificationViewModel.markAllNotificationsAsRead()
                                                } else {
                                                    // Autres rôles marquent seulement leurs notifications
                                                    notificationViewModel.markUserNotificationsAsRead(userId ?: "")
                                                }
                                            }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Default.DoneAll,
                                                    contentDescription = "Tout marquer comme lu",
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Tout lire",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF2196F3)
                                                )
                                            }
                                        }
                                    }

                                    // Bouton "Effacer"
                                    TextButton(
                                        onClick = {
                                            selectedFilter = null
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
            }

            // Indicateur des résultats
            if (filteredNotifications.isNotEmpty() && (selectedFilter != null || searchQuery.isNotEmpty())) {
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
                                text = "${filteredNotifications.size} notification(s) trouvée(s)",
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

            // Liste des notifications
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF058851))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chargement des notifications...",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else if (filteredNotifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.NotificationsOff,
                            contentDescription = "Aucune notification",
                            tint = Color.Gray,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedFilter != null)
                                "Aucune notification ne correspond à vos critères"
                            else
                                "Aucune notification",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = when {
                                searchQuery.isNotEmpty() -> "Essayez avec d'autres mots-clés"
                                selectedFilter != null -> "Modifiez vos filtres pour voir plus de résultats"
                                else -> when (userRole) {
                                    "PDG", "DG" -> "Les nouvelles justifications à traiter apparaîtront ici"
                                    "employee" -> "Vous serez notifié de vos activités et justifications"
                                    "stagiaire" -> "Suivez ici vos notifications de stage"
                                    "visitor" -> "Notifications de vos visites"
                                    else -> "Vous serez notifié des nouvelles activités"
                                }
                            },
                            fontSize = 14.sp,
                            color = Color.LightGray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                if (userRole == "PDG" || userRole == "DG") {
                                    notificationViewModel.loadAllNotifications()
                                } else {
                                    notificationViewModel.loadNotificationsForCurrentUser()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF058851)
                            )
                        ) {
                            Text("Actualiser")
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
                    items(filteredNotifications) { notification ->
                        NotificationCard(
                            notification = notification,
                            userRole = userRole,
                            currentUserId = userId,
                            onClick = {
                                // Marquer comme lu seulement si c'est non lu
                                if (!notification.isRead) {
                                    notificationViewModel.markNotificationAsRead(notification.id)
                                    Log.d("NotificationsScreen", "Notification ${notification.id} marquée comme lue")
                                }

                                // Gérer la navigation selon le type et le rôle
                                when {
                                    notification.justificationId.isNotEmpty() -> {
                                        // Vérifier l'accès avant de naviguer
                                        val hasAccess = userRole == "PDG" ||
                                                userRole == "DG" ||
                                                notification.userId == userId

                                        if (hasAccess) {
                                            navController.navigate("justification_details/${notification.justificationId}")
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Accès non autorisé à cette justification",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                    notification.type == "presence" -> {
                                        Toast.makeText(
                                            context,
                                            "Notification de présence",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    else -> {
                                        Toast.makeText(
                                            context,
                                            "Notification: ${notification.title}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            formatDate = { timestamp ->
                                formatDate(timestamp)
                            }
                        )
                    }

                    // Total des résultats
                    item {
                        Text(
                            text = "${filteredNotifications.size} notification(s)",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// 🔥 AJOUT: Classe utilitaire pour retourner 4 valeurs
data class Triple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun StatisticsItem(label: String, value: Int, color: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Text(
            text = value.toString(),
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 20.sp
        )
        Text(
            text = label,
            color = color.copy(alpha = 0.9f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            lineHeight = 10.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

@Composable
fun NotificationCard(
    notification: Notification,
    userRole: String?,
    currentUserId: String?,
    onClick: () -> Unit,
    formatDate: (com.google.firebase.Timestamp?) -> String
) {
    // Vérifier si c'est la notification de l'utilisateur courant
    val isUserNotification = notification.userId == currentUserId

    // Couleur de la carte selon le rôle et le type
    val cardColor = remember(notification, userRole, isUserNotification) {
        when {
            !notification.isRead -> when {
                userRole == "PDG" -> Color(0xFFFFEBEE) // Rouge très clair
                userRole == "DG" -> Color(0xFFE3F2FD) // Bleu très clair
                isUserNotification -> Color(0xFFE8F5E9) // Vert très clair (votre notification)
                else -> Color(0xFFF5F5F5) // Gris clair (notification d'autres)
            }
            else -> Color.White
        }
    }

    // Couleur de bordure pour PDG/DG
    val borderColor = if (userRole == "PDG" || userRole == "DG") {
        when (notification.priority ?: "normal") {
            "high" -> Color.Red
            "medium" -> Color.Yellow
            else -> null
        }
    } else {
        null
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (borderColor != null) {
                    Modifier.border(
                        width = 2.dp,
                        color = borderColor,
                        shape = RoundedCornerShape(12.dp)
                    )
                } else {
                    Modifier
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (!notification.isRead) 4.dp else 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Ligne 1: Titre + Statut + Type
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Titre
                Text(
                    text = notification.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(2f)
                )

                // Badge statut (lu/non lu)
                Box(
                    modifier = Modifier
                        .background(
                            color = if (!notification.isRead) Color(0xFFFF9800).copy(alpha = 0.1f)
                            else Color(0xFF4CAF50).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!notification.isRead) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(Color(0xFFFF9800), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = if (!notification.isRead) "Nouveau" else "Lu",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (!notification.isRead) Color(0xFFFF9800) else Color(0xFF4CAF50)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ligne 2: Message
            Text(
                text = notification.message,
                fontSize = 14.sp,
                color = Color(0xFF555555),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ligne 3: Informations supplémentaires
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Type et date
                Column {
                    // Type
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (notification.type) {
                                "justification" -> Icons.Default.Assignment
                                "presence" -> Icons.Default.CheckCircle
                                "warning" -> Icons.Default.Warning
                                "info" -> Icons.Default.Info
                                "visitor" -> Icons.Default.Person
                                else -> Icons.Default.Notifications
                            },
                            contentDescription = notification.type,
                            tint = when (notification.type) {
                                "justification" -> Color(0xFF9C27B0)
                                "presence" -> Color(0xFF4CAF50)
                                "warning" -> Color(0xFFFF9800)
                                "info" -> Color(0xFF2196F3)
                                "visitor" -> Color(0xFF7B1FA2)
                                else -> Color(0xFF757575)
                            },
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = notification.type,
                            fontSize = 11.sp,
                            color = Color(0xFF666666)
                        )
                    }

                    // Date
                    notification.createdAt?.let {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(
                                Icons.Default.Schedule,
                                contentDescription = "Date",
                                tint = Color(0xFF999999),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatDate(it),
                                fontSize = 10.sp,
                                color = Color(0xFF999999)
                            )
                        }
                    }
                }

                // 🔥 MODIFICATION: Indicateur d'appartenance selon rôle
                if (userRole == "PDG" || userRole == "DG") {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isUserNotification)
                                    Color(0xFF4CAF50).copy(alpha = 0.1f)
                                else
                                    Color(0xFF3498DB).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Appartenance",
                                tint = if (isUserNotification) Color(0xFF4CAF50) else Color(0xFF3498DB),
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isUserNotification) "VOUS" else "AUTRE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUserNotification) Color(0xFF4CAF50) else Color(0xFF3498DB)
                            )
                        }
                    }
                } else if (isUserNotification) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = Color(0xFF4CAF50).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Votre notification",
                                tint = Color(0xFF4CAF50),
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "VOUS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF4CAF50)
                            )
                        }
                    }
                }
            }

            // Bouton d'action (si applicable)
            if (notification.type == "justification" && notification.justificationId.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                // Vérifier si l'utilisateur a accès
                val hasAccess = userRole == "PDG" ||
                        userRole == "DG" ||
                        isUserNotification

                Button(
                    onClick = onClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            !hasAccess -> Color(0xFFBDBDBD)
                            userRole == "PDG" -> Color(0xFFD32F2F)
                            userRole == "DG" -> Color(0xFF1976D2)
                            isUserNotification -> Color(0xFF4CAF50)
                            else -> Color(0xFF058851)
                        }
                    ),
                    shape = RoundedCornerShape(8.dp),
                    enabled = hasAccess
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Default.Visibility,
                            contentDescription = "Voir",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                !hasAccess -> "Accès restreint"
                                userRole == "PDG" -> "Examiner (PDG)"
                                userRole == "DG" -> "Examiner (DG)"
                                isUserNotification -> "Voir ma justification"
                                else -> "Voir la justification"
                            },
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}