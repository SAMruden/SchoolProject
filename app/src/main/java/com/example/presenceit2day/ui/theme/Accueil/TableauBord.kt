    package com.example.presenceit2day.ui.theme.Accueil
    
    import android.content.Intent
    import android.net.Uri
    import android.os.Build
    import android.util.Log
    import android.widget.Toast
    import androidx.annotation.RequiresApi
    import androidx.compose.foundation.Image
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.*
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.LazyRow
    import androidx.compose.foundation.lazy.grid.GridCells
    import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
    import androidx.compose.foundation.lazy.grid.items
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.lazy.rememberLazyListState
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.*
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.graphics.vector.ImageVector
    import androidx.compose.ui.layout.ContentScale
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.res.painterResource
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.text.style.TextOverflow
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.navigation.NavController
    import androidx.navigation.compose.currentBackStackEntryAsState
    import coil.compose.AsyncImage
    import com.example.presenceit2day.ui.theme.Presence.QrActionDialog
    import java.text.SimpleDateFormat
    import java.util.*
    import kotlinx.coroutines.delay
    import kotlinx.coroutines.launch
    import kotlin.time.Duration.Companion.seconds
    
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.firestore.FirebaseFirestore
    import kotlinx.coroutines.tasks.await
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.example.presenceit2day.Viewmodel.AuthViewModel
    import com.example.presenceit2day.Viewmodel.UserViewModel
    import com.it2day.presenceapp.navigation.Routes
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.material3.CardDefaults
    import androidx.compose.runtime.remember
    
    // -------------------------
    // NAVIGATION & BOTTOM BAR
    // -------------------------
    data class NavItem(val route: String, val label: String, val icon: ImageVector, val badgeCount: Int = 0)
    
    @Composable
    fun getBottomNavItems(
        unreadMessages: Int = 0,
        unreadNotifications: Int = 0
    ): List<NavItem> {
        return listOf(
            NavItem("dashboard", "Accueil", Icons.Filled.Home),
            NavItem("message", "Message", Icons.Filled.MailOutline, unreadMessages),
            NavItem("notification", "Notification", Icons.Filled.Notifications, unreadNotifications),
            NavItem("compte", "Compte", Icons.Filled.Person)
        )
    }
    const val HOME_ROUTE = "accueil"
    
    // -------------------------
    // NEWS DATA
    // -------------------------
    data class NewsArticle(
        val id: Int,
        val title: String,
        val source: String,
        val timeAgo: String,
        val images: List<String>,
        val linkUrl: String
    )
    
    val mockNewsFeed = listOf(
        NewsArticle(
            id = 1,
            title = "B.I.G RESIDENCE : Pendant votre séjour ...",
            source = "B.I.G Residence. Burundi",
            timeAgo = "1 jour",
            linkUrl = "https://benresidencehotel.apartments/",
            images = listOf("https://benresidencehotel.apartments/wp-content/uploads/2023/07/DSC_2850-1024x683.jpg")
        ),
        NewsArticle(
            id = 2,
            title = "Annonce It2Day : Nous vous invitons ...",
            source = "It2Day Solutions. Burundi",
            timeAgo = "1 jour",
            linkUrl = "https://it2dayconsulting.com/",
            images = listOf("https://i0.wp.com/it2dayconsulting.com/wp-content/uploads/2023/09/cropped-cropped-Logo-it2day-1.webp?fit=300%2C218&ssl=1")
        ),
        NewsArticle(
            id = 1,
            title = "B.I.G RESIDENCE : Pendant votre séjour ...",
            source = "B.I.G Residence. Burundi",
            timeAgo = "1 jour",
            linkUrl = "https://benresidencehotel.apartments/",
            images = listOf("https://benresidencehotel.apartments/wp-content/uploads/2023/07/DSC_2850-1024x683.jpg")
        )
    )
    
    // -------------------------
    // UTILS
    // -------------------------
    fun openWebPage(context: android.content.Context, url: String) {
        val webpage: Uri = Uri.parse(url)
        val intent = Intent(Intent.ACTION_VIEW, webpage)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }
    
    // -------------------------
    // BOTTOM BAR - VERSION CORRIGÉE AVEC BADGES
    // -------------------------
    @Composable
    fun DashboardBottomBar(
        navController: NavController,
        userRole: String,
        userName: String,
        unreadMessages: Int = 0,
        unreadNotifications: Int = 0,
        isLoading: Boolean = false
    ) {
        val items = getBottomNavItems(unreadMessages, unreadNotifications)
    
        NavigationBar(containerColor = Color.White) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route
    
            items.forEach { navItem ->
                NavigationBarItem(
                    selected = currentRoute == navItem.route,
                    onClick = {
                        if (currentRoute != navItem.route) {
                            when (navItem.route) {
                                "dashboard" -> {
                                    // Pour revenir au dashboard avec les paramètres actuels
                                    navController.navigate("dashboard/$userRole") {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                "notification" -> {
                                    // 🔥 CORRECTION CRITIQUE: Navigation différente selon le rôle
                                    if (userRole == "PDG" || userRole == "DG") {
                                        // PDG et DG vont vers l'écran NotificationsScreen
                                        navController.navigate("notification") {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    } else {
                                        // Employés, stagiaires, visiteurs vont vers EmployeeNotificationsScreen
                                        navController.navigate("employee_notifications") {
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                }
                                "compte" -> {
                                    // Construire la route avec les infos utilisateur
                                    val route = Routes.compteWithUserInfo(userRole, userName)
                                    navController.navigate(route) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                                else -> {
                                    // Navigation normale pour les autres onglets
                                    navController.navigate(navItem.route) {
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        }
                    },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (navItem.badgeCount > 0) {
                                    Badge {
                                        Text(
                                            text = if (navItem.badgeCount > 9) "9+" else navItem.badgeCount.toString(),
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(navItem.icon, contentDescription = navItem.label)
                        }
                    },
                    label = { Text(navItem.label) },
                    enabled = !isLoading || navItem.route != "compte"
                )
            }
        }
    }
    
    // =====================================
    
    @RequiresApi(Build.VERSION_CODES.O)
    @Composable
    fun DashboardScreen(navController: NavController, userRole: String) {
        // ✅ AJOUT: Récupération des ViewModels
        val authViewModel: AuthViewModel = viewModel()
        val userViewModel: UserViewModel = viewModel()
    
        // ✅ États pour les informations utilisateur
        var userName by remember { mutableStateOf("") }
        var userRoleFromFirebase by remember { mutableStateOf("Utilisateur") }
        var isLoading by remember { mutableStateOf(true) }
        var showWelcomeMessage by remember { mutableStateOf(false) }
        var unreadMessagesCount by remember { mutableStateOf(0) }
        var unreadNotificationsCount by remember { mutableStateOf(0) }
    
        // ✅ Récupérer l'utilisateur courant depuis le ViewModel
        val currentUserState by userViewModel.currentUser.collectAsState()
    
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
    
        // 🔥 CORRECTION dans la fonction loadUnreadCounts() (vers la ligne 85-120)

        // ... (tout le code précédent reste inchangé jusqu'à la ligne 85-120)

        // ✅ CORRECTION COMPLÈTE de la fonction loadUnreadCounts()
        suspend fun loadUnreadCounts() {
            try {
                val currentUser = FirebaseAuth.getInstance().currentUser
                if (currentUser != null) {
                    val db = FirebaseFirestore.getInstance()
                    val userId = currentUser.uid

                    // 🔥 CORRECTION IMPORTANTE: Récupérer le rôle pour filtrer correctement
                    var userRoleForFilter = userRoleFromFirebase
                    if (userRoleForFilter == "Utilisateur") {
                        // Récupérer le rôle depuis Firestore si nécessaire
                        val userDoc = db.collection("users").document(userId).get().await()
                        userRoleForFilter = userDoc.getString("role") ?: "Utilisateur"
                    }

                    // 🔥 LOGIQUE CORRECTE POUR LES NOTIFICATIONS
                    if (userRoleForFilter == "PDG" || userRoleForFilter == "DG") {
                        // PDG et DG voient TOUTES les notifications non lues
                        val notificationsQuery = db.collection("notifications")
                            .whereEqualTo("read", false)

                        val notificationsSnapshot = notificationsQuery.get().await()
                        unreadNotificationsCount = notificationsSnapshot.size()
                    } else {
                        // 🔥 CORRECTION: Employés/stagiaires/visiteurs voient les notifications où:
                        // 1. Ils sont dans targetUserIds (créées par PDG/DG pour eux)
                        // 2. Ou leur ID est le userId de la notification

                        // Récupérer toutes les notifications non lues
                        val allUnreadQuery = db.collection("notifications")
                            .whereEqualTo("read", false)
                            .get()
                            .await()

                        // Filtrer localement
                        val filteredDocs = allUnreadQuery.documents.filter { document ->
                            val data = document.data
                            val targetUserIds = (data?.get("targetUserIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList()
                            val notificationUserId = data?.get("userId") as? String ?: ""

                            targetUserIds.contains(userId) || notificationUserId == userId
                        }

                        // 🔥 CORRECTION: Assigner le nombre de documents filtrés
                        unreadNotificationsCount = filteredDocs.size
                    }

                    // Récupérer les messages non lus (logique inchangée)
                    val messagesSnapshot = db.collection("messages")
                        .whereEqualTo("receiverId", userId)
                        .whereEqualTo("isRead", false)
                        .get()
                        .await()
                    unreadMessagesCount = messagesSnapshot.size()

                    Log.d("DashboardScreen", "Rôle: $userRoleFromFirebase - Notifications non lues: $unreadNotificationsCount, Messages non lus: $unreadMessagesCount")
                }
            } catch (e: Exception) {
                Log.e("DashboardScreen", "Erreur chargement des compteurs: ${e.message}")
            }
        }
    
        // ✅ AJOUT: Récupérer les informations de l'utilisateur au démarrage
        LaunchedEffect(Unit) {
            try {
                isLoading = true
    
                // Charger l'utilisateur depuis Firestore
                userViewModel.loadCurrentUser()
    
                // Utiliser le rôle passé en paramètre d'abord
                userRoleFromFirebase = userRole
    
                // Récupérer l'utilisateur Firebase actuel
                val currentUser = FirebaseAuth.getInstance().currentUser
    
                if (currentUser != null) {
                    // Si nous avons déjà les données dans le ViewModel, les utiliser
                    if (currentUserState != null) {
                        userName = "${currentUserState?.firstName ?: ""} ${currentUserState?.lastName ?: ""}".trim()
                        if (userName.isEmpty()) {
                            userName = currentUser.email?.substringBefore("@") ?: "Utilisateur"
                        }
    
                        // Si le rôle du paramètre est "Utilisateur", utiliser celui de Firestore
                        if (userRole == "Utilisateur") {
                            userRoleFromFirebase = currentUserState?.role ?: "Utilisateur"
                        }
    
                        // Formater le rôle pour l'affichage
                        userRoleFromFirebase = when (userRoleFromFirebase) {
                            "PDG" -> "PDG"
                            "DG" -> "Directeur Général"
                            "Employe" -> "Employé"
                            "Stagiaire" -> "Stagiaire"
                            "Visiteur" -> "Visiteur"
                            else -> "Utilisateur"
                        }
                    } else {
                        // Sinon, récupérer directement depuis Firestore
                        val userId = currentUser.uid
                        val db = FirebaseFirestore.getInstance()
                        val userDoc = db.collection("users").document(userId).get().await()
    
                        if (userDoc.exists()) {
                            // Récupérer le nom et le rôle
                            val firstName = userDoc.getString("firstName") ?: ""
                            val lastName = userDoc.getString("lastName") ?: ""
                            val role = userDoc.getString("role") ?: "Utilisateur"
    
                            userName = "$firstName $lastName".trim()
                            if (userName.isEmpty()) {
                                userName = currentUser.email?.substringBefore("@") ?: "Utilisateur"
                            }
    
                            // Si le rôle du paramètre est "Utilisateur" (valeur par défaut), utiliser celui de Firestore
                            if (userRole == "Utilisateur") {
                                userRoleFromFirebase = when (role) {
                                    "PDG" -> "PDG"
                                    "DG" -> "Directeur Général"
                                    "Employe" -> "Employé"
                                    "Stagiaire" -> "Stagiaire"
                                    "Visiteur" -> "Visiteur"
                                    else -> "Utilisateur"
                                }
                            }
                        } else {
                            userName = currentUser.email?.substringBefore("@") ?: "Utilisateur"
                            Log.w("DashboardScreen", "Document utilisateur non trouvé dans Firestore")
                        }
                    }
    
                    // Charger les compteurs de notifications et messages
                    loadUnreadCounts()
    
                    // Afficher le message de bienvenue
                    showWelcomeMessage = true
    
                    // Toast de bienvenue
                    Toast.makeText(
                        context,
                        "👋 Bienvenue $userName ! ($userRoleFromFirebase)",
                        Toast.LENGTH_LONG
                    ).show()
    
                    Log.d("DashboardScreen", "Utilisateur connecté: $userName ($userRoleFromFirebase)")
    
                } else {
                    Log.w("DashboardScreen", "Aucun utilisateur Firebase connecté")
                    // Rediriger vers le login si pas d'utilisateur
                    navController.navigate("login") {
                        popUpTo(0)
                    }
                }
    
            } catch (e: Exception) {
                Log.e("DashboardScreen", "Erreur récupération utilisateur: ${e.message}")
                userName = "Utilisateur"
            } finally {
                isLoading = false
            }
        }
    
        // Actualiser périodiquement les compteurs
        LaunchedEffect(Unit) {
            while (true) {
                delay(30000) // Actualiser toutes les 30 secondes
                if (!isLoading) {
                    loadUnreadCounts()
                }
            }
        }
    
        // ✅ CORRECTION: Utiliser currentBackStackEntryAsState dans un contexte @Composable
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute by remember(navBackStackEntry) {
            derivedStateOf { navBackStackEntry?.destination?.route }
        }
    
        // Actualiser le compteur quand on revient de l'écran des notifications
        LaunchedEffect(currentRoute) {
            // Si on revient de l'écran des notifications, recharger les compteurs
            if (currentRoute == "dashboard/$userRoleFromFirebase") {
                loadUnreadCounts()
            }
        }
    
        Scaffold(
            topBar = {
                // ✅ AJOUT: Passage du nom d'utilisateur au TopBar
                DashboardTopBar(
                    navController,
                    userName = userName,
                    userRole = userRoleFromFirebase
                )
            },
            bottomBar = {
                DashboardBottomBar(
                    navController = navController,
                    userRole = userRoleFromFirebase,
                    userName = userName,
                    unreadMessages = unreadMessagesCount,
                    unreadNotifications = unreadNotificationsCount,
                    isLoading = isLoading
                )
            },
            containerColor = Color.White
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    // ✅ Section vide - supprimé le message "Bonjour, $userName !"
                    Spacer(modifier = Modifier.height(8.dp))
                }
    
                item { DashboardCardGrid(navController) }
    
                item {
                    Text(
                        "📰 Fil d'Actualités",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    NewsCarousel(articles = mockNewsFeed)
                }
    
                item { CalendarFull() }
                item { Spacer(modifier = Modifier.height(16.dp)) }
    
                // ✅ AJOUT: Section informations compte (optionnel)
                item {
                    if (!isLoading && userName.isNotEmpty()) {
                        Column {
                            Divider(color = Color(0xFFE0E0E0), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Information du système",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.Black
                            )
                            Spacer(modifier = Modifier.height(8.dp))
    
                            // Carte d'information du système
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8F9FA)),
                                shape = RoundedCornerShape(12.dp),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    // Icône et titre
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Business,
                                            contentDescription = "Système",
                                            tint = Color(0xFF058851),
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Nos services",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF058851)
                                        )
                                    }
    
                                    // Avantages du système
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FeatureItem(
                                            icon = Icons.Default.QrCodeScanner,
                                            text = "Scan QR rapide et sécurisé"
                                        )
                                        FeatureItem(
                                            icon = Icons.Default.Verified,
                                            text = "Validation automatique des présences"
                                        )
                                        FeatureItem(
                                            icon = Icons.Default.History,
                                            text = "Historique complet et organisé"
                                        )
                                        FeatureItem(
                                            icon = Icons.Default.Security,
                                            text = "Données protégées et confidentielles"
                                        )
                                    }
    
                                    // Message final
                                    Text(
                                        text = "Simplifiez votre gestion quotidienne avec une solution intuitive " +
                                                "et efficace, conçue pour optimiser votre temps et votre organisation.",
                                        fontSize = 13.sp,
                                        color = Color(0xFF666666),
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                        lineHeight = 18.sp,
                                        modifier = Modifier
                                            .padding(top = 8.dp)
                                            .background(Color(0xFFE8F5E9).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                            .padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
    
            // ✅ AJOUT: Indicateur de chargement (optionnel)
            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFF058851))
                }
            }
        }
    }
    
    // ✅ Composant FeatureItem
    @Composable
    fun FeatureItem(icon: ImageVector, text: String) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF058851),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                fontSize = 14.sp,
                color = Color(0xFF444444)
            )
        }
    }
    
    // ✅ AJOUT: Composant pour afficher une ligne d'information
    @Composable
    fun InfoRow(label: String, value: String) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$label:",
                fontSize = 14.sp,
                color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color.Black,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
    
    // ✅ AJOUT: Fonction pour récupérer les données utilisateur (version alternative)
    private suspend fun fetchUserData(): Pair<String, String> {
        return try {
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser == null) {
                return Pair("Utilisateur", "Invité")
            }
    
            val db = FirebaseFirestore.getInstance()
            val userDoc = db.collection("users").document(currentUser.uid).get().await()
    
            if (userDoc.exists()) {
                val firstName = userDoc.getString("firstName") ?: ""
                val lastName = userDoc.getString("lastName") ?: ""
                val role = userDoc.getString("role") ?: "Utilisateur"
    
                val fullName = "$firstName $lastName".trim()
                val displayName = if (fullName.isEmpty()) {
                    currentUser.email?.substringBefore("@") ?: "Utilisateur"
                } else {
                    fullName
                }
    
                val displayRole = when (role) {
                    "PDG" -> "PDG"
                    "DG" -> "Directeur Général"
                    "Employe" -> "Employé"
                    "Stagiaire" -> "Stagiaire"
                    "Visiteur" -> "Visiteur"
                    else -> "Utilisateur"
                }
    
                Pair(displayName, displayRole)
            } else {
                Pair(
                    currentUser.email?.substringBefore("@") ?: "Utilisateur",
                    "Utilisateur"
                )
            }
        } catch (e: Exception) {
            Log.e("DashboardScreen", "Erreur fetchUserData: ${e.message}")
            Pair("Utilisateur", "Utilisateur")
        }
    }
    
    // -------------------------
    // DASHBOARD CARD GRID
    // -------------------------
    @Composable
    fun DashboardCardGrid(navController: NavController) {
        var showDialog by remember { mutableStateOf(false) }
    
        val features = listOf(
            Triple("Scanner QR Code", Icons.Filled.QrCodeScanner) {
                showDialog = true
            },
            Triple("Historique", Icons.Filled.History) {
                // ✅ CORRECTION : Navigation vers l'historique des présences
                navController.navigate("presence_history")
            },
            Triple("Justification", Icons.Filled.NoAccounts) {
                navController.navigate("justification_screen")
            },
            Triple("Présence Visiteur", Icons.Filled.People) {
                navController.navigate("visitor_verification")
            }
        )
    
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DashboardCard(
                    title = features[0].first,
                    icon = features[0].second,
                    onClick = features[0].third,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                DashboardCard(
                    title = features[1].first,
                    icon = features[1].second,
                    onClick = features[1].third,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
            }
    
            Spacer(modifier = Modifier.height(16.dp))
    
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DashboardCard(
                    title = features[2].first,
                    icon = features[2].second,
                    onClick = features[2].third,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                DashboardCard(
                    title = features[3].first,
                    icon = features[3].second,
                    onClick = features[3].third,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 8.dp)
                )
            }
        }
    
        if (showDialog) {
            QrActionDialog(
                onDismiss = { showDialog = false },
                onChoice = { choice ->
                    showDialog = false
                    // ✅ CORRECTION : Utilisation de la constante Routes
                    navController.navigate(Routes.qrScanner(choice)) {
                        launchSingleTop = true
                    }
                }
            )
        }
    }
    // -------------------------
    // DASHBOARD CARD
    // -------------------------
    @Composable
    fun DashboardCard(title: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
        Card(
            modifier = modifier
                .height(150.dp)
                .aspectRatio(1f)
                .clickable { onClick() },
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F0F0))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFF058851), modifier = Modifier.size(40.dp))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF058851)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(title, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
    
    // -------------------------
    // NEWS CAROUSEL
    // -------------------------
    @Composable
    fun NewsCarousel(articles: List<NewsArticle>) {
        val listState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
    
        LaunchedEffect(key1 = articles) {
            if (articles.size > 1) {
                while (true) {
                    delay(7.seconds)
                    val nextIndex = (listState.firstVisibleItemIndex + 1).let { if (it < articles.size) it else 0 }
                    coroutineScope.launch { listState.animateScrollToItem(nextIndex) }
                }
            }
        }
    
        LazyRow(
            state = listState,
            modifier = Modifier.fillMaxWidth().height(250.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(articles) { article ->
                Card(
                    modifier = Modifier.width(300.dp).fillMaxHeight().clickable {
                        if (article.linkUrl.isNotEmpty()) {
                            openWebPage(context, article.linkUrl)
                        } else {
                            Toast.makeText(context, "Lien non disponible", Toast.LENGTH_SHORT).show()
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                                .background(Color.LightGray)
                        ) {
                            AsyncImage(
                                model = article.images.firstOrNull(),
                                contentDescription = article.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                article.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Launch, contentDescription = "Source", tint = Color(0xFFE57373), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(article.source, fontSize = 11.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("• ${article.timeAgo}", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
    
    // -------------------------
    // DASHBOARD TOP BAR - VERSION CORRIGÉE AVEC LOGO IT2DAY ET BADGES
    // -------------------------
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun DashboardTopBar(
        navController: NavController,
        userName: String,
        userRole: String
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        "Tableau de Bord",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                    if (userName.isNotEmpty()) {
                        Text(
                            text = "$userName • $userRole",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
            },
    
            actions = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(4.dp)
                ) {
                    Image(
                        painter = painterResource(id = com.example.presenceit2day.R.drawable.logos),
                        contentDescription = "Photo Profil",
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                    )
                }
    
                Spacer(modifier = Modifier.width(8.dp))
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )
        HorizontalDivider()
    }
    
    // -------------------------
    // CALENDAR
    // -------------------------
    @Composable
    fun CalendarFull() {
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        val monthName = SimpleDateFormat("MMMM yyyy", Locale.FRANCE).format(calendar.time)
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val days = (1..daysInMonth).toList()
    
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("📅 $monthName", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))
                LazyVerticalGrid(columns = GridCells.Fixed(7), userScrollEnabled = false, modifier = Modifier.fillMaxWidth().height(300.dp)) {
                    items(days) { day ->
                        val isToday = day == currentDay
                        Box(
                            modifier = Modifier
                                .padding(2.dp)
                                .size(40.dp)
                                .background(if (isToday) Color(0xFF058851) else Color.White, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                day.toString(),
                                color = if (isToday) Color.White else Color.Black,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }