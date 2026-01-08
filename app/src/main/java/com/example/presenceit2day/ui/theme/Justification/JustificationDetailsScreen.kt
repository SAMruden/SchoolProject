package com.example.presenceit2day.ui.theme.Justification

import android.util.Log
import android.widget.Toast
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JustificationDetailsScreen(navController: NavController, justificationId: String?) {
    var justification by remember { mutableStateOf<Justification?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) } // AJOUTÉ: Variable error manquante
    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var responseNote by remember { mutableStateOf("") }
    var userRole by remember { mutableStateOf<String?>(null) }
    var isLoadingUserRole by remember { mutableStateOf(true) }

    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val justificationService = JustificationViewModel()
    val db = FirebaseFirestore.getInstance()

    // Récupérer l'utilisateur courant
    val currentUser = FirebaseAuth.getInstance().currentUser

    // Fonction pour charger le rôle de l'utilisateur
    fun loadUserRole() {
        if (currentUser == null) {
            userRole = null
            isLoadingUserRole = false
            return
        }

        coroutineScope.launch {
            try {
                val userDoc = db.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()

                if (userDoc.exists()) {
                    userRole = userDoc.getString("role")
                    Log.d("JustificationDetails", "Rôle utilisateur: $userRole")
                } else {
                    userRole = null
                }
            } catch (e: Exception) {
                Log.e("JustificationDetails", "Erreur chargement rôle: ${e.message}")
                error = "Erreur lors du chargement du rôle: ${e.message}"
                userRole = null
            } finally {
                isLoadingUserRole = false
            }
        }
    }

    // Vérifier si l'utilisateur peut gérer les justifications
    val canManageJustifications = remember(userRole) {
        // Seuls PDG et DG peuvent approuver/rejeter
        userRole == "PDG" || userRole == "DG"
    }

    // 🔥 NOUVELLE FONCTION: Stocker la réponse de justification dans Firebase
    fun storeJustificationResponse(
        justificationId: String,
        justification: Justification,
        action: String, // "approved" ou "rejected"
        reviewerId: String,
        reviewerName: String,
        reviewerRole: String,
        note: String
    ) {
        coroutineScope.launch {
            try {
                // Récupérer les informations de l'utilisateur qui a envoyé la justification
                val userDoc = db.collection("users")
                    .document(justification.userId)
                    .get()
                    .await()

                val senderName = if (userDoc.exists()) {
                    "${userDoc.getString("firstName") ?: ""} ${userDoc.getString("lastName") ?: ""}".trim()
                } else {
                    "Utilisateur inconnu"
                }

                val senderRole = userDoc.getString("role") ?: "Utilisateur"
                val senderEmail = userDoc.getString("email") ?: ""

                // 🔥 CORRECTION: Utiliser le type au lieu de category
                // 🔥 CORRECTION: Utiliser reviewerNote au lieu de note
                val responseData = hashMapOf(
                    "justificationId" to justificationId,
                    "justificationTitle" to justification.title,
                    "justificationDescription" to justification.description,
                    "justificationDate" to justification.date,
                    "justificationType" to justification.type, // 🔥 CORRECTION: type au lieu de category
                    "justificationStatus" to action,

                    // Informations sur l'utilisateur qui a envoyé
                    "senderUserId" to justification.userId,
                    "senderName" to senderName,
                    "senderRole" to senderRole,
                    "senderEmail" to senderEmail, // 🔥 CORRECTION

                    // Informations sur le PDG/DG qui répond
                    "reviewerId" to reviewerId,
                    "reviewerName" to reviewerName,
                    "reviewerRole" to reviewerRole,
                    "reviewerEmail" to (currentUser?.email ?: ""), // 🔥 CORRECTION

                    // Détails de la réponse
                    "reviewerNote" to note, // 🔥 CORRECTION: reviewerNote au lieu de responseNote
                    "responseDate" to Timestamp.now(),
                    "createdAt" to Timestamp.now() // 🔥 CORRECTION
                )

                // Stocker dans la collection "justification_responses"
                db.collection("justification_responses")
                    .add(responseData)
                    .addOnSuccessListener { documentReference ->
                        Log.d("JustificationDetails", "✅ Réponse stockée avec succès: ${documentReference.id}")
                        Log.d("JustificationDetails", "📋 Justification ID: $justificationId")
                        Log.d("JustificationDetails", "👤 Envoyeur: $senderName ($senderRole)")
                        Log.d("JustificationDetails", "👑 Répondeur: $reviewerName ($reviewerRole)")
                        Log.d("JustificationDetails", "📝 Action: $action")
                    }
                    .addOnFailureListener { e ->
                        Log.e("JustificationDetails", "❌ Erreur stockage réponse: ${e.message}")
                    }

            } catch (e: Exception) {
                Log.e("JustificationDetails", "❌ Erreur stockage réponse: ${e.message}")
            }
        }
    }

    // 🔥 CORRECTION CRITIQUE: Fonction pour créer une notification POUR un utilisateur spécifique
    fun createNotificationForUser(
        targetUserId: String,  // ID de l'utilisateur qui doit recevoir la notification
        title: String,
        message: String,
        type: String,
        justificationId: String
    ) {
        coroutineScope.launch {
            try {
                val currentUser = FirebaseAuth.getInstance().currentUser
                val currentUserId = currentUser?.uid ?: ""

                // 🔥 IMPORTANT: La notification est créée avec l'ID du PDG/DG comme userId
                // MAIS elle contient targetUserId pour indiquer à qui elle est destinée
                val notificationData = hashMapOf(
                    "userId" to currentUserId,  // ID du PDG/DG qui crée
                    "title" to title,
                    "message" to message,
                    "type" to type,
                    "justificationId" to justificationId,
                    "read" to false,  // 🔥 Champ correct: "read" pas "isRead"
                    "createdAt" to Timestamp.now(),
                    "priority" to "normal",
                    // 🔥 AJOUT CRITIQUE: Ces champs permettent aux employés de voir la notification
                    "targetUserIds" to listOf(targetUserId),  // 🔥 L'employé/stagiaire/visiteur cible
                    "targetRoles" to listOf("employee", "stagiaire", "visitor")  // 🔥 Rôles cibles
                )

                db.collection("notifications")
                    .add(notificationData)
                    .addOnSuccessListener { documentReference ->
                        Log.d("JustificationDetails", "✅ Notification créée avec succès: ${documentReference.id}")
                        Log.d("JustificationDetails", "📨 Pour l'utilisateur: $targetUserId")
                        Log.d("JustificationDetails", "👤 Créée par (userId): $currentUserId")
                        Log.d("JustificationDetails", "🎯 targetUserIds: $targetUserId")
                    }
                    .addOnFailureListener { e ->
                        Log.e("JustificationDetails", "❌ Erreur création notification: ${e.message}")
                    }
            } catch (e: Exception) {
                Log.e("JustificationDetails", "❌ Erreur création notification: ${e.message}")
            }
        }
    }

    // Fonction pour charger les détails
    fun loadJustificationDetails() {
        if (justificationId == null) {
            error = "ID de justification invalide"
            Toast.makeText(context, "ID de justification invalide", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
            return
        }

        coroutineScope.launch {
            try {
                isLoading = true
                error = null

                // Utiliser le ViewModel pour récupérer la justification
                val fetchedJustification = justificationService.getJustificationById(justificationId)

                if (fetchedJustification != null) {
                    justification = fetchedJustification
                    Log.d("JustificationDetails", "Justification chargée: ${fetchedJustification.title}")
                    Log.d("JustificationDetails", "Propriétaire (userId): ${fetchedJustification.userId}")
                } else {
                    error = "Justification non trouvée"
                    Toast.makeText(context, "Justification non trouvée", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }

            } catch (e: Exception) {
                error = "Erreur lors du chargement: ${e.message}"
                Log.e("JustificationDetails", "Erreur: ${e.message}")
                Toast.makeText(context, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                isLoading = false
            }
        }
    }

    // Fonction pour approuver une justification
    fun approveJustification() {
        if (justificationId == null || currentUser == null || justification == null || userRole == null) return

        // Vérifier à nouveau les permissions
        if (!canManageJustifications) {
            error = "Action non autorisée: vous n'avez pas les permissions nécessaires"
            Toast.makeText(context, "❌ Action non autorisée", Toast.LENGTH_SHORT).show()
            return
        }

        coroutineScope.launch {
            try {
                error = null
                val result = justificationService.updateJustificationStatus(
                    justificationId = justificationId,
                    status = "approved",
                    reviewerId = currentUser.uid,
                    reviewerName = currentUser.email ?: "Manager",
                    note = responseNote
                )

                if (result.isSuccess) {
                    Toast.makeText(context, "✅ Justification approuvée", Toast.LENGTH_LONG).show()

                    // 🔥 1. STOCKER LA RÉPONSE DANS FIREBASE
                    storeJustificationResponse(
                        justificationId = justificationId,
                        justification = justification!!,
                        action = "approved",
                        reviewerId = currentUser.uid,
                        reviewerName = currentUser.email ?: "Manager",
                        reviewerRole = userRole!!,
                        note = responseNote
                    )

                    // 🔥 2. CRÉER UNE NOTIFICATION POUR L'UTILISATEUR CONCERNÉ
                    val justification = justification!!
                    createNotificationForUser(
                        targetUserId = justification.userId,  // 🔥 ID de l'employé/stagiaire/visiteur propriétaire
                        title = "Justification approuvée ✅",
                        message = "Votre justification \"${justification.title}\" a été approuvée par ${currentUser.email ?: "le manager"}. ${if (responseNote.isNotEmpty()) "Note: $responseNote" else "Aucune note fournie"}",
                        type = "justification",
                        justificationId = justificationId
                    )

                    Log.d("JustificationDetails", "🔔 Notification d'approbation créée pour: ${justification.userId}")

                    loadJustificationDetails() // Recharger les détails
                    showApproveDialog = false
                    responseNote = ""
                } else {
                    error = "Erreur lors de l'approbation: ${result.exceptionOrNull()?.message}"
                    Toast.makeText(context, "❌ Erreur: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                error = "Erreur: ${e.message}"
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Fonction pour rejeter une justification
    fun rejectJustification() {
        if (justificationId == null || currentUser == null || justification == null || userRole == null) return

        // Vérifier à nouveau les permissions
        if (!canManageJustifications) {
            error = "Action non autorisée: vous n'avez pas les permissions nécessaires"
            Toast.makeText(context, "❌ Action non autorisée", Toast.LENGTH_SHORT).show()
            return
        }

        coroutineScope.launch {
            try {
                error = null
                val result = justificationService.updateJustificationStatus(
                    justificationId = justificationId,
                    status = "rejected",
                    reviewerId = currentUser.uid,
                    reviewerName = currentUser.email ?: "Manager",
                    note = responseNote
                )

                if (result.isSuccess) {
                    Toast.makeText(context, "✅ Justification rejetée", Toast.LENGTH_LONG).show()

                    // 🔥 1. STOCKER LA RÉPONSE DANS FIREBASE
                    storeJustificationResponse(
                        justificationId = justificationId,
                        justification = justification!!,
                        action = "rejected",
                        reviewerId = currentUser.uid,
                        reviewerName = currentUser.email ?: "Manager",
                        reviewerRole = userRole!!,
                        note = responseNote
                    )

                    // 🔥 2. CRÉER UNE NOTIFICATION POUR L'UTILISATEUR CONCERNÉ
                    val justification = justification!!
                    createNotificationForUser(
                        targetUserId = justification.userId,  // 🔥 ID de l'employé/stagiaire/visiteur propriétaire
                        title = "Justification rejetée ❌",
                        message = "Votre justification \"${justification.title}\" a été rejetée par ${currentUser.email ?: "le manager"}. ${if (responseNote.isNotEmpty()) "Motif: $responseNote" else "Motif non spécifié"}",
                        type = "justification",
                        justificationId = justificationId
                    )

                    Log.d("JustificationDetails", "🔔 Notification de rejet créée pour: ${justification.userId}")

                    loadJustificationDetails() // Recharger les détails
                    showRejectDialog = false
                    responseNote = ""
                } else {
                    error = "Erreur lors du rejet: ${result.exceptionOrNull()?.message}"
                    Toast.makeText(context, "❌ Erreur: ${result.exceptionOrNull()?.message}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                error = "Erreur: ${e.message}"
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Charger les détails et le rôle au démarrage
    LaunchedEffect(justificationId) {
        loadUserRole()
        loadJustificationDetails()
    }

    // Dialog pour approuver
    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            title = { Text("Approuver la justification") },
            text = {
                Column {
                    Text("Voulez-vous approuver cette justification ?", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("L'utilisateur sera notifié de cette décision.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = responseNote,
                        onValueChange = { responseNote = it },
                        label = { Text("Note optionnelle") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    // 🔥 Information sur la notification
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFE3F2FD).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = "Notification",
                                tint = Color(0xFF2196F3),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Une notification sera envoyée à l'utilisateur",
                                fontSize = 12.sp,
                                color = Color(0xFF2196F3)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { approveJustification() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Approuver et notifier")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Dialog pour rejeter
    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text("Rejeter la justification") },
            text = {
                Column {
                    Text("Voulez-vous rejeter cette justification ?", fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("L'utilisateur sera notifié de cette décision.", fontSize = 12.sp, color = Color.Gray)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = responseNote,
                        onValueChange = { responseNote = it },
                        label = { Text("Motif du rejet") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )

                    // 🔥 Information sur la notification
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFFCE4EC).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.NotificationsActive,
                                contentDescription = "Notification",
                                tint = Color(0xFFF44336),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Une notification sera envoyée à l'utilisateur",
                                fontSize = 12.sp,
                                color = Color(0xFFF44336)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { rejectJustification() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF44336))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Close, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rejeter et notifier")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détails de la justification") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    if (justification?.status == "pending" && canManageJustifications) {
                        IconButton(
                            onClick = { showApproveDialog = true }
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Approuver")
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
            if (isLoading || isLoadingUserRole) {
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
                            text = error ?: "Erreur inconnue", // CORRIGÉ: Utilisation de la variable error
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
                            onClick = {
                                loadUserRole()
                                loadJustificationDetails()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF058851)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Réessayer")
                        }
                    }
                }
            } else if (justification != null) {
                // Afficher les détails de la justification
                JustificationDetailsContent(
                    justification = justification!!,
                    navController = navController,
                    userRole = userRole,
                    canManageJustifications = canManageJustifications,
                    onApprove = { showApproveDialog = true },
                    onReject = { showRejectDialog = true },
                    onRefresh = {
                        loadUserRole()
                        loadJustificationDetails()
                    }
                )
            } else {
                // Justification non trouvée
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
                            "Justification non trouvée ou ID invalide",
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
fun JustificationDetailsContent(
    justification: Justification,
    navController: NavController,
    userRole: String?,
    canManageJustifications: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onRefresh: () -> Unit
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
                // Icône/avatar
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF058851).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Assignment,
                        contentDescription = "Justification",
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF058851)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Titre de la justification
                Text(
                    text = justification.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Badge de statut
                Box(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = when (justification.status) {
                                    "pending" -> Color(0xFFFF9800).copy(alpha = 0.1f)
                                    "approved" -> Color(0xFF4CAF50).copy(alpha = 0.1f)
                                    "rejected" -> Color(0xFFF44336).copy(alpha = 0.1f)
                                    else -> Color.Gray.copy(alpha = 0.1f)
                                },
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (justification.status) {
                                    "pending" -> Icons.Default.HourglassEmpty
                                    "approved" -> Icons.Default.CheckCircle
                                    "rejected" -> Icons.Default.Cancel
                                    else -> Icons.Default.Info
                                },
                                contentDescription = null,
                                tint = when (justification.status) {
                                    "pending" -> Color(0xFFFF9800)
                                    "approved" -> Color(0xFF4CAF50)
                                    "rejected" -> Color(0xFFF44336)
                                    else -> Color.Gray
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when (justification.status) {
                                    "pending" -> "EN ATTENTE"
                                    "approved" -> "APPROUVÉE"
                                    "rejected" -> "REJETÉE"
                                    else -> "STATUT INCONNU"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = when (justification.status) {
                                    "pending" -> Color(0xFFFF9800)
                                    "approved" -> Color(0xFF4CAF50)
                                    "rejected" -> Color(0xFFF44336)
                                    else -> Color.Gray
                                }
                            )
                        }
                    }
                }
            }
        }

        // Informations générales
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
                        contentDescription = "Informations générales",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Informations Générales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    icon = Icons.Default.Description,
                    label = "Description",
                    value = justification.description.ifEmpty { "Non spécifié" }
                )

                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )

                InfoRow(
                    icon = Icons.Default.Category,
                    label = "Type",
                    value = justification.type.ifEmpty { "Non spécifié" }
                )

                Divider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = Color.LightGray.copy(alpha = 0.3f)
                )

                InfoRow(
                    icon = Icons.Default.CalendarToday,
                    label = "Date de justification",
                    value = justification.date.ifEmpty { "Non spécifié" }
                )

                if (justification.startTime.isNotEmpty()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.AccessTime,
                        label = "Heure de début",
                        value = justification.startTime
                    )
                }

                if (justification.endDate.isNotEmpty()) {
                    Divider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = Color.LightGray.copy(alpha = 0.3f)
                    )
                    InfoRow(
                        icon = Icons.Default.CalendarToday,
                        label = "Date de fin",
                        value = justification.endDate
                    )
                }
            }
        }

        // Informations de soumission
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
                        contentDescription = "Informations de soumission",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Soumission",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                InfoRow(
                    icon = Icons.Default.Schedule,
                    label = "Date de soumission",
                    value = if (justification.submittedAt != null) {
                        formatTimestamp(justification.submittedAt)
                    } else {
                        "Non disponible"
                    }
                )
            }
        }

        // Informations de révision (si disponible)
        if (justification.reviewedAt != null || justification.reviewerName.isNotEmpty()) {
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
                            Icons.Default.Verified,
                            contentDescription = "Révision",
                            tint = Color(0xFF058851),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Révision",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (justification.reviewerName.isNotEmpty()) {
                        InfoRow(
                            icon = Icons.Default.Person,
                            label = "Réviseur",
                            value = justification.reviewerName
                        )
                        Divider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color.LightGray.copy(alpha = 0.3f)
                        )
                    }

                    if (justification.reviewedAt != null) {
                        InfoRow(
                            icon = Icons.Default.Schedule,
                            label = "Date de révision",
                            value = formatTimestamp(justification.reviewedAt)
                        )
                        Divider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color.LightGray.copy(alpha = 0.3f)
                        )
                    }

                    if (justification.responseNote.isNotEmpty()) {
                        InfoRow(
                            icon = Icons.Default.Note,
                            label = "Note du réviseur",
                            value = justification.responseNote
                        )
                    }
                }
            }
        }

        // Badge du rôle de l'utilisateur courant
        if (userRole != null) {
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
                        Icons.Default.Person,
                        contentDescription = "Rôle",
                        tint = Color(0xFF058851),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Votre rôle",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                        Text(
                            text = when (userRole) {
                                "PDG" -> "👑 PDG"
                                "DG" -> "🎩 DG"
                                "employee" -> "👨‍💼 Employé"
                                "stagiaire" -> "🎓 Stagiaire"
                                "visitor" -> "👤 Visiteur"
                                else -> "👤 $userRole"
                            },
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF333333)
                        )
                    }
                }
            }
        }

        // Boutons d'action
        if (justification.status == "pending" && canManageJustifications) {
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
                        // Bouton Approuver
                        Button(
                            onClick = onApprove,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50)
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Approuver",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Bouton Rejeter
                        OutlinedButton(
                            onClick = onReject,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFF44336),
                                containerColor = Color.Transparent
                            ),
                            border = ButtonDefaults.outlinedButtonBorder.copy(
                                width = 1.dp
                            ),
                            shape = RoundedCornerShape(8.dp)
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
                                    "Rejeter",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        // Message d'information si en attente et non autorisé
        if (justification.status == "pending" && !canManageJustifications) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = "Information",
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "En attente de décision",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFF9800)
                        )
                        Text(
                            text = "Seuls PDG et DG peuvent approuver ou rejeter cette justification",
                            fontSize = 12.sp,
                            color = Color(0xFFFF9800).copy(alpha = 0.8f)
                        )
                    }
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

// Fonction utilitaire pour formater les timestamps
fun formatTimestamp(timestamp: com.google.firebase.Timestamp?, pattern: String = "dd/MM/yyyy HH:mm"): String {
    return try {
        if (timestamp != null) {
            val date = timestamp.toDate()
            val sdf = SimpleDateFormat(pattern, Locale.FRENCH)
            sdf.format(date)
        } else {
            "Non disponible"
        }
    } catch (e: Exception) {
        "Erreur de date"
    }
}