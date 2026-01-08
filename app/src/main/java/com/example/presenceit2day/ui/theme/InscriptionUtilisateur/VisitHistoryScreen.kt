package com.example.presenceit2day.ui.theme.InscriptionUtilisateur

import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.presenceit2day.Viewmodel.AuthViewModel
import com.example.presenceit2day.Viewmodel.VisitState
import com.it2day.presenceapp.navigation.Routes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitHistoryScreen(
    navController: NavController
) {
    val authViewModel: AuthViewModel = viewModel()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<String?>(null) }
    var showStatistics by remember { mutableStateOf(false) }

    // Charger les données au démarrage
    LaunchedEffect(Unit) {
        authViewModel.fetchAllVisits()
    }

    // Observer l'état des visites
    val visitState by authViewModel.visitState.collectAsState()

    // Récupérer les visites filtrées
    val filteredVisits = authViewModel.filteredVisits.value

    // Calculer les statistiques
    val totalCount = filteredVisits.size
    val enterCount = filteredVisits.count { it.status == "ENTER" }
    val exitCount = filteredVisits.count { it.status == "EXIT" }
    val completedCount = filteredVisits.count { it.status == "COMPLETED" }
    val cancelledCount = filteredVisits.count { it.status == "CANCELLED" }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Historique des Visites",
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
                        enabled = filteredVisits.isNotEmpty()
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Close else Icons.Default.Insights,
                            contentDescription = if (showStatistics) "Fermer statistiques" else "Voir statistiques",
                            tint = if (filteredVisits.isEmpty()) Color.Gray else Color(0xFF058851)
                        )
                    }

                    // Icône de rafraîchissement
                    IconButton(
                        onClick = { authViewModel.fetchAllVisits() },
                        enabled = visitState !is VisitState.Loading
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Rafraîchir",
                            tint = Color(0xFF058851)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate("visitor_verification")
                },
                containerColor = Color(0xFF058851)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nouvelle visite")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5))
        ) {
            // Afficher les statistiques
            if (showStatistics && filteredVisits.isNotEmpty()) {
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
                            StatisticsItem(label = "En cours", value = enterCount, color = Color(0xFF4CAF50))
                            StatisticsItem(label = "Sorties", value = exitCount, color = Color(0xFF2196F3))
                            StatisticsItem(label = "Annulées", value = cancelledCount, color = Color(0xFFF44336))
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
                    onValueChange = {
                        searchQuery = it
                        authViewModel.searchVisits(it)
                    },
                    label = { Text("Rechercher par nom, email, téléphone...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Rechercher")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    authViewModel.searchVisits("")
                                }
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
                            selected = selectedFilter == null,
                            onClick = {
                                selectedFilter = null
                                authViewModel.filterByStatus("all")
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
                            selected = selectedFilter == "enter",
                            onClick = {
                                selectedFilter = if (selectedFilter == "enter") null else "enter"
                                authViewModel.filterByStatus(selectedFilter ?: "all")
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Login,
                                        contentDescription = "En cours",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("En cours", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedFilter == "exit",
                            onClick = {
                                selectedFilter = if (selectedFilter == "exit") null else "exit"
                                authViewModel.filterByStatus(selectedFilter ?: "all")
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Logout,
                                        contentDescription = "Sorties",
                                        tint = Color(0xFF2196F3),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sorties", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedFilter == "completed",
                            onClick = {
                                selectedFilter = if (selectedFilter == "completed") null else "completed"
                                authViewModel.filterByStatus(selectedFilter ?: "all")
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Done,
                                        contentDescription = "Complétées",
                                        tint = Color(0xFF9C27B0),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Complétées", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedFilter == "cancelled",
                            onClick = {
                                selectedFilter = if (selectedFilter == "cancelled") null else "cancelled"
                                authViewModel.filterByStatus(selectedFilter ?: "all")
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Cancel,
                                        contentDescription = "Annulées",
                                        tint = Color(0xFFF44336),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Annulées", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )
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
                                        filters.add("Statut: ${when (selectedFilter) {
                                            "enter" -> "En cours"
                                            "exit" -> "Sorties"
                                            "completed" -> "Complétées"
                                            "cancelled" -> "Annulées"
                                            else -> selectedFilter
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

                                TextButton(
                                    onClick = {
                                        selectedFilter = null
                                        searchQuery = ""
                                        authViewModel.searchVisits("")
                                        authViewModel.filterByStatus("all")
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
            if (filteredVisits.isNotEmpty() && (selectedFilter != null || searchQuery.isNotEmpty())) {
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
                                text = "${filteredVisits.size} visite(s) trouvée(s)",
                                fontSize = 13.sp,
                                color = Color(0xFF1976D2),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        Text(
                            text = "Total: ${authViewModel.getVisitStatistics()["total"]}",
                            fontSize = 12.sp,
                            color = Color(0xFF2196F3)
                        )
                    }
                }
            }

            // Gestion des différents états
            when (visitState) {
                is VisitState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFF058851))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Chargement des visites...",
                                fontSize = 14.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }

                is VisitState.Error -> {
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
                                text = (visitState as VisitState.Error).message,
                                fontSize = 16.sp,
                                color = Color.Gray,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = { authViewModel.fetchAllVisits() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF058851)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Réessayer")
                            }
                        }
                    }
                }

                is VisitState.Success -> {
                    if (filteredVisits.isEmpty()) {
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
                                    contentDescription = "Aucune visite",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(80.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (searchQuery.isNotEmpty() || selectedFilter != null)
                                        "Aucune visite ne correspond à vos critères"
                                    else
                                        "Aucune visite enregistrée",
                                    fontSize = 16.sp,
                                    color = Color.Gray
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Utilisez le formulaire pour enregistrer une nouvelle visite",
                                    fontSize = 14.sp,
                                    color = Color.LightGray
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Button(
                                    onClick = {
                                        navController.navigate("visitor_verification")
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF058851)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Enregistrer une visite")
                                }
                            }
                        }
                    } else {
                        // Liste des visites
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(vertical = 16.dp)
                        ) {
                            items(filteredVisits) { visit ->
                                VisitCard(
                                    visit = visit,
                                    onClick = {
                                        if (visit.id.isNotBlank()) {
                                            navController.navigate(Routes.visitDetails(visit.id))
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                else -> {}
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

// Carte pour une visite (style amélioré)
@Composable
fun VisitCard(
    visit: com.example.presenceit2day.Viewmodel.Visit,
    onClick: () -> Unit
) {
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
                        text = visit.getDisplayName(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Email et téléphone
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = "Email",
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = visit.getDisplayEmail(),
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (visit.userPhone.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Phone,
                                contentDescription = "Téléphone",
                                tint = Color.Gray,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = visit.userPhone,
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
                            color = when (visit.status) {
                                "ENTER" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                "EXIT" -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                "COMPLETED" -> Color(0xFF9C27B0).copy(alpha = 0.1f)
                                "CANCELLED" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                else -> Color.Gray.copy(alpha = 0.1f)
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when (visit.status) {
                                "ENTER" -> Icons.Default.Login
                                "EXIT" -> Icons.Default.Logout
                                "COMPLETED" -> Icons.Default.Done
                                "CANCELLED" -> Icons.Default.Cancel
                                else -> Icons.Default.Info
                            },
                            contentDescription = null,
                            tint = when (visit.status) {
                                "ENTER" -> Color(0xFF4CAF50)
                                "EXIT" -> Color(0xFF2196F3)
                                "COMPLETED" -> Color(0xFF9C27B0)
                                "CANCELLED" -> Color(0xFFF44336)
                                else -> Color.Gray
                            },
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (visit.status) {
                                "ENTER" -> "En cours"
                                "EXIT" -> "Terminée"
                                "COMPLETED" -> "Complète"
                                "CANCELLED" -> "Annulée"
                                else -> "Inconnu"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = when (visit.status) {
                                "ENTER" -> Color(0xFF4CAF50)
                                "EXIT" -> Color(0xFF2196F3)
                                "COMPLETED" -> Color(0xFF9C27B0)
                                "CANCELLED" -> Color(0xFFF44336)
                                else -> Color.Gray
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Informations temporelles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Heure d'arrivée
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = "Arrivée",
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Arrivée:",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = visit.formatCheckInTime(),
                            fontSize = 12.sp,
                            color = Color(0xFF333333),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Durée
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "Durée:",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = visit.getDuration(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (visit.status) {
                            "ENTER" -> Color(0xFF4CAF50)
                            "EXIT" -> Color(0xFF2196F3)
                            "CANCELLED" -> Color(0xFFF44336)
                            else -> Color.Gray
                        }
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