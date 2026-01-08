package com.example.presenceit2day.ui.theme.ListeUtilisateur

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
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
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersListScreen(navController: NavController) {
    // États pour la liste des utilisateurs
    var usersList by remember { mutableStateOf<List<SystemUser>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRoleFilter by remember { mutableStateOf<String?>(null) }
    var showStatistics by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var listenerRegistration: ListenerRegistration? by remember { mutableStateOf(null) }

    // Calculer les statistiques
    val totalCount = usersList.size
    val pdgCount = usersList.count { it.role == "PDG" }
    val employeeCount = usersList.count { it.role == "Employe" }
    val internCount = usersList.count { it.role == "Stagiaire" }
    val visitorCount = usersList.count { it.role == "Visiteur" }
    val activeCount = usersList.count { it.isActive }

    // Définir la fonction loadUsers DANS le scope du composable
    fun loadUsers() {
        coroutineScope.launch {
            try {
                isLoading = true

                val db = FirebaseFirestore.getInstance()
                val snapshot = db.collection("users").get().await()

                val users = mutableListOf<SystemUser>()
                for (document in snapshot.documents) {
                    val user = SystemUser(
                        id = document.id,
                        firstName = document.getString("firstName") ?: "",
                        lastName = document.getString("lastName") ?: "",
                        email = document.getString("email") ?: "",
                        role = document.getString("role") ?: "Utilisateur",
                        phone = document.getString("phone") ?: "",
                        isActive = document.getBoolean("isActive") ?: true,
                        createdAt = document.getTimestamp("createdAt")?.toDate().toString()
                    )
                    users.add(user)
                }

                // Trier par nom
                users.sortBy { it.lastName }

                usersList = users
                Log.d("UsersListScreen", "Utilisateurs chargés: ${users.size}")

                // Écouter les changements en temps réel
                listenerRegistration?.remove()
                listenerRegistration = db.collection("users")
                    .addSnapshotListener { snapshot, error ->
                        if (error != null) {
                            Log.e("UsersListScreen", "Erreur écouteur: ${error.message}")
                            return@addSnapshotListener
                        }

                        if (snapshot != null) {
                            val updatedUsers = mutableListOf<SystemUser>()
                            for (document in snapshot.documents) {
                                val user = SystemUser(
                                    id = document.id,
                                    firstName = document.getString("firstName") ?: "",
                                    lastName = document.getString("lastName") ?: "",
                                    email = document.getString("email") ?: "",
                                    role = document.getString("role") ?: "Utilisateur",
                                    phone = document.getString("phone") ?: "",
                                    isActive = document.getBoolean("isActive") ?: true,
                                    createdAt = document.getTimestamp("createdAt")?.toDate().toString()
                                )
                                updatedUsers.add(user)
                            }

                            updatedUsers.sortBy { it.lastName }
                            usersList = updatedUsers
                        }
                    }

            } catch (e: Exception) {
                Log.e("UsersListScreen", "Erreur chargement utilisateurs: ${e.message}")
                Toast.makeText(context, "Erreur de chargement", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    // Charger les utilisateurs au démarrage
    LaunchedEffect(Unit) {
        loadUsers()
    }

    // Nettoyer l'écouteur quand le composable est détruit
    DisposableEffect(Unit) {
        onDispose {
            listenerRegistration?.remove()
        }
    }

    // Filtrer les utilisateurs selon la recherche et le filtre de rôle
    val filteredUsers = usersList.filter { user ->
        val matchesSearch = searchQuery.isEmpty() ||
                user.firstName.contains(searchQuery, ignoreCase = true) ||
                user.lastName.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true)

        val matchesRole = selectedRoleFilter == null ||
                user.role.equals(selectedRoleFilter, ignoreCase = true)

        matchesSearch && matchesRole
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Liste des Utilisateurs",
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
                        enabled = usersList.isNotEmpty()
                    ) {
                        Icon(
                            if (showStatistics) Icons.Default.Close else Icons.Default.Insights,
                            contentDescription = if (showStatistics) "Fermer statistiques" else "Voir statistiques",
                            tint = if (usersList.isEmpty()) Color.Gray else Color(0xFF058851)
                        )
                    }

                    // Icône de rafraîchissement
                    IconButton(
                        onClick = { loadUsers() },
                        enabled = !isLoading
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Rafraîchir",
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
            // Afficher les statistiques
            if (showStatistics && usersList.isNotEmpty()) {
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
                            StatisticsItem(label = "PDG", value = pdgCount, color = Color(0xFFFF9800))
                            StatisticsItem(label = "Employés", value = employeeCount, color = Color(0xFF2196F3))
                            StatisticsItem(label = "Actifs", value = activeCount, color = Color(0xFF4CAF50))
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
                    label = { Text("Rechercher par nom, email...") },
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
                            selected = selectedRoleFilter == null,
                            onClick = { selectedRoleFilter = null },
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

                        // Filtres par rôle
                        FilterChip(
                            selected = selectedRoleFilter == "PDG",
                            onClick = {
                                selectedRoleFilter = if (selectedRoleFilter == "PDG") null else "PDG"
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "PDG",
                                        tint = Color(0xFFFF9800),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDG", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedRoleFilter == "Employe",
                            onClick = {
                                selectedRoleFilter = if (selectedRoleFilter == "Employe") null else "Employe"
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Work,
                                        contentDescription = "Employé",
                                        tint = Color(0xFF2196F3),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Employés", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedRoleFilter == "Stagiaire",
                            onClick = {
                                selectedRoleFilter = if (selectedRoleFilter == "Stagiaire") null else "Stagiaire"
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.School,
                                        contentDescription = "Stagiaire",
                                        tint = Color(0xFF4CAF50),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Stagiaires", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )

                        FilterChip(
                            selected = selectedRoleFilter == "Visiteur",
                            onClick = {
                                selectedRoleFilter = if (selectedRoleFilter == "Visiteur") null else "Visiteur"
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Person,
                                        contentDescription = "Visiteur",
                                        tint = Color(0xFF9C27B0),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Visiteurs", fontSize = 12.sp)
                                }
                            },
                            modifier = Modifier.height(32.dp)
                        )
                    }

                    // Afficher les filtres appliqués
                    if (selectedRoleFilter != null || searchQuery.isNotEmpty()) {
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
                                    if (selectedRoleFilter != null) {
                                        filters.add("Rôle: ${when (selectedRoleFilter) {
                                            "PDG" -> "PDG"
                                            "Employe" -> "Employé"
                                            "Stagiaire" -> "Stagiaire"
                                            "Visiteur" -> "Visiteur"
                                            else -> selectedRoleFilter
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
                                        selectedRoleFilter = null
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
            if (filteredUsers.isNotEmpty() && (selectedRoleFilter != null || searchQuery.isNotEmpty())) {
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
                                text = "${filteredUsers.size} utilisateur(s) trouvé(s)",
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

            // Gestion des différents états
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF058851))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Chargement des utilisateurs...",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            } else if (filteredUsers.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Icon(
                            Icons.Default.PersonOff,
                            contentDescription = "Aucun utilisateur",
                            tint = Color.Gray,
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || selectedRoleFilter != null)
                                "Aucun utilisateur ne correspond à vos critères"
                            else
                                "Aucun utilisateur enregistré",
                            fontSize = 16.sp,
                            color = Color.Gray,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Les utilisateurs apparaîtront ici une fois enregistrés",
                            fontSize = 14.sp,
                            color = Color.LightGray
                        )
                    }
                }
            } else {
                // Liste des utilisateurs
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(filteredUsers) { user ->
                        UserCard(
                            user = user,
                            onClick = {
                                navController.navigate("user_details/${user.id}")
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
fun UserCard(user: SystemUser, onClick: () -> Unit) {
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
                        text = "${user.firstName} ${user.lastName}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Email
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Email,
                            contentDescription = "Email",
                            tint = Color.Gray,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = user.email,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Statut
                Box(
                    modifier = Modifier
                        .background(
                            color = if (user.isActive) Color(0xFF4CAF50).copy(alpha = 0.1f)
                            else Color(0xFFF44336).copy(alpha = 0.1f),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (user.isActive) Icons.Default.CheckCircle
                            else Icons.Default.Block,
                            contentDescription = null,
                            tint = if (user.isActive) Color(0xFF4CAF50)
                            else Color(0xFFF44336),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (user.isActive) "Actif" else "Inactif",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (user.isActive) Color(0xFF4CAF50)
                            else Color(0xFFF44336)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Informations supplémentaires
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rôle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        Icons.Default.Work,
                        contentDescription = "Rôle",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(
                            text = "Rôle:",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    color = when (user.role) {
                                        "PDG" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                        "Employe" -> Color(0xFF2196F3).copy(alpha = 0.1f)
                                        "Stagiaire" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                        "Visiteur" -> Color(0xFF9C27B0).copy(alpha = 0.1f)
                                        else -> Color(0xFF607D8B).copy(alpha = 0.1f)
                                    },
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = when (user.role) {
                                    "PDG" -> "PDG"
                                    "Employe" -> "Employé"
                                    "Stagiaire" -> "Stagiaire"
                                    "Visiteur" -> "Visiteur"
                                    else -> user.role
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = when (user.role) {
                                    "PDG" -> Color(0xFFFF9800)
                                    "Employe" -> Color(0xFF2196F3)
                                    "Stagiaire" -> Color(0xFF4CAF50)
                                    "Visiteur" -> Color(0xFF9C27B0)
                                    else -> Color(0xFF607D8B)
                                }
                            )
                        }
                    }
                }

                // Téléphone si disponible
                if (user.phone.isNotEmpty()) {
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "Téléphone:",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = user.phone,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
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