package com.example.presenceit2day.ui.theme.Justification

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.util.Log
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.presenceit2day.Logique.Justification
import com.example.presenceit2day.Logique.SystemUser
import com.example.presenceit2day.Viewmodel.JustificationViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

private val MainColor = Color(0xFF058851)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JustificationScreen(navController: NavController) {
    var justificationType by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var startTime by remember { mutableStateOf("") }
    var endDate by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val titleFocus = remember { FocusRequester() }
    var titleFocused by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Menu déroulant pour Historique
    var expanded by remember { mutableStateOf(false) }

    // Injection du service
    val justificationService: JustificationViewModel  = JustificationViewModel()

    // Variables pour stocker les justifications (exemple d'utilisation)
    var allJustifications by remember { mutableStateOf<List<Justification>>(emptyList()) }
    var pendingJustifications by remember { mutableStateOf<List<Justification>>(emptyList()) }

    // Exemple d'utilisation des fonctions getAllJustifications et getJustificationsByStatus
    fun loadJustificationsExamples() {
        coroutineScope.launch {
            try {
                // Exemple 1: Récupérer toutes les justifications
                val allJustificationsResult = justificationService.getAllJustifications()
                allJustifications = allJustificationsResult
                Log.d("JustificationScreen", "Toutes les justifications chargées: ${allJustifications.size}")

                // Exemple 2: Récupérer seulement les justifications en attente
                val pendingResult = justificationService.getJustificationsByStatus("pending")
                pendingJustifications = pendingResult
                Log.d("JustificationScreen", "Justifications en attente: ${pendingJustifications.size}")

                // Exemple 3: Récupérer les justifications approuvées
                val approvedResult = justificationService.getJustificationsByStatus("approved")
                Log.d("JustificationScreen", "Justifications approuvées: ${approvedResult.size}")

                // Exemple 4: Récupérer les justifications rejetées
                val rejectedResult = justificationService.getJustificationsByStatus("rejected")
                Log.d("JustificationScreen", "Justifications rejetées: ${rejectedResult.size}")

            } catch (e: Exception) {
                Log.e("JustificationScreen", "Erreur lors du chargement des justifications: ${e.message}")
            }
        }
    }

    // Fonction pour récupérer l'utilisateur connecté depuis Firebase
    suspend fun getCurrentUserFromFirebase(): SystemUser? {
        return try {
            val auth = FirebaseAuth.getInstance()
            val currentFirebaseUser = auth.currentUser

            if (currentFirebaseUser == null) {
                Toast.makeText(context, "❌ Vous devez être connecté", Toast.LENGTH_SHORT).show()
                return null
            }

            val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            val userDoc = db.collection("users")
                .document(currentFirebaseUser.uid)
                .get()
                .await()

            if (userDoc.exists()) {
                val isActive = userDoc.getBoolean("isActive") ?: true

                if (!isActive) {
                    Toast.makeText(context, "❌ Votre compte est désactivé", Toast.LENGTH_SHORT).show()
                    return null
                }

                SystemUser(
                    id = userDoc.id,
                    userId = userDoc.getString("userId") ?: userDoc.id,
                    firstName = userDoc.getString("firstName") ?: "",
                    lastName = userDoc.getString("lastName") ?: "",
                    email = userDoc.getString("email") ?: currentFirebaseUser.email ?: "",
                    phone = userDoc.getString("phone") ?: "",
                    gender = userDoc.getString("gender") ?: "",
                    birthDate = userDoc.getString("birthDate") ?: "",
                    identityType = userDoc.getString("identityType") ?: "",
                    province = userDoc.getString("province") ?: "",
                    commune = userDoc.getString("commune") ?: "",
                    zone = userDoc.getString("zone") ?: "",
                    colline = userDoc.getString("colline") ?: "",
                    role = userDoc.getString("role") ?: "Utilisateur",
                    createdAt = "",
                    isActive = isActive
                )
            } else {
                Toast.makeText(context, "❌ Profil utilisateur non trouvé", Toast.LENGTH_SHORT).show()
                null
            }

        } catch (e: Exception) {
            Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            null
        }
    }

    // Fonction pour soumettre la justification - UTILISE LE SERVICE
    fun submitJustification() {
        if (title.isBlank() || description.isBlank() || date.isBlank()) {
            showError = true
            Toast.makeText(context, "⚠️ Merci de remplir tous les champs requis", Toast.LENGTH_SHORT).show()
            return
        }

        if (justificationType == "Retard" && startTime.isBlank()) {
            Toast.makeText(context, "⚠️ Veuillez sélectionner l'heure d'arrivée", Toast.LENGTH_SHORT).show()
            return
        }

        if (justificationType == "Absence" && endDate.isBlank()) {
            Toast.makeText(context, "⚠️ Veuillez sélectionner la date de fin", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading = true

        coroutineScope.launch {
            try {
                android.util.Log.d("JustificationScreen", "Début de la soumission...")

                // 1. Récupérer l'utilisateur courant
                val currentUser = getCurrentUserFromFirebase()

                if (currentUser == null) {
                    isLoading = false
                    return@launch
                }

                android.util.Log.d("JustificationScreen", "Utilisateur récupéré: ${currentUser.firstName} ${currentUser.lastName}")

                // 2. Créer l'objet Justification
                val justification = Justification(
                    type = justificationType ?: "",
                    title = title,
                    description = description,
                    date = date,
                    startTime = if (justificationType == "Retard") startTime else "",
                    endDate = if (justificationType == "Absence") endDate else "",
                    status = "pending"
                    // Les champs userId, userName, userEmail seront ajoutés par le service
                )

                // 3. Utiliser le service pour soumettre
                android.util.Log.d("JustificationScreen", "Appel du service de soumission...")
                val result = justificationService.submitJustification(justification, currentUser)

                if (result.isSuccess) {
                    // 4. Réinitialiser le formulaire
                    title = ""
                    description = ""
                    date = ""
                    startTime = ""
                    endDate = ""
                    justificationType = null
                    showError = false

                    Toast.makeText(context, "✅ ${result.getOrNull()}", Toast.LENGTH_LONG).show()
                    android.util.Log.d("JustificationScreen", "Justification soumise avec succès!")

                    // Optionnel: Recharger les justifications après soumission
                    // loadJustificationsExamples()
                } else {
                    Toast.makeText(context, "❌ Erreur: ${result.exceptionOrNull()?.message}", Toast.LENGTH_LONG).show()
                    android.util.Log.e("JustificationScreen", "Erreur: ${result.exceptionOrNull()?.message}")
                }

            } catch (e: Exception) {
                android.util.Log.e("JustificationScreen", "❌ Erreur lors de la soumission: ${e.message}")
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }

    // Charger les justifications au démarrage (optionnel)
    LaunchedEffect(Unit) {
        // Exemple: Charger les justifications au démarrage de l'écran
        loadJustificationsExamples()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Justification de présence") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    Box {
                        IconButton(
                            onClick = { expanded = true }
                        ) {
                            Icon(
                                Icons.Default.History,
                                contentDescription = "Historique"
                            )
                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Historique des justifications") },
                                onClick = {
                                    expanded = false
                                    navController.navigate("justification_history")
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White
                )
            )
        }
    ) { padding ->
        AnimatedVisibility(
            visible = true,
            enter = fadeIn(tween(800)) + slideInVertically(
                initialOffsetY = { it / 3 },
                animationSpec = tween(800)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Text(
                        text = "Expliquez votre situation en toute transparence 🌿",
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MainColor,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Votre justification permet une meilleure compréhension et un traitement rapide de votre présence.",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = "Quel est le motif de votre justification ?",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        JustificationChoice(
                            label = "Retard",
                            selected = justificationType == "Retard"
                        ) { justificationType = "Retard" }

                        JustificationChoice(
                            label = "Absence",
                            selected = justificationType == "Absence"
                        ) { justificationType = "Absence" }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // FORMULAIRE ANIMÉ
                AnimatedVisibility(
                    visible = justificationType != null,
                    enter = fadeIn(tween(600)) + slideInVertically(
                        initialOffsetY = { it / 4 },
                        animationSpec = tween(600)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxWidth()
                    ) {
                        // Champ Titre
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Titre / Objet du motif") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(titleFocus)
                                .onFocusChanged { titleFocused = it.isFocused },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Title,
                                    null,
                                    tint = if (titleFocused) MainColor else Color.Gray
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainColor,
                                unfocusedBorderColor = Color.Gray
                            ),
                            isError = showError && title.isBlank(),
                            enabled = !isLoading
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // DatePicker amélioré - non saisissable manuellement
                        DatePickerField(
                            value = date,
                            label = if (justificationType == "Retard")
                                "Date du retard *"
                            else
                                "Date de début d'absence *",
                            isError = showError && date.isBlank(),
                            enabled = !isLoading
                        ) { selectedDate ->
                            date = selectedDate
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (justificationType == "Absence") {
                            DatePickerField(
                                value = endDate,
                                label = "Date de fin d'absence *",
                                isError = showError && endDate.isBlank(),
                                enabled = !isLoading
                            ) { selectedDate ->
                                endDate = selectedDate
                            }
                        } else {
                            TimePickerField(
                                value = startTime,
                                label = "Heure d'arrivée *",
                                isError = showError && startTime.isBlank(),
                                enabled = !isLoading
                            ) { selectedTime ->
                                startTime = selectedTime
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Description
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("Description détaillée") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainColor,
                                unfocusedBorderColor = Color.Gray
                            ),
                            isError = showError && description.isBlank(),
                            enabled = !isLoading
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Bouton de soumission
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MainColor),
                            onClick = {
                                android.util.Log.d("JustificationScreen", "Bouton cliqué")
                                submitJustification()
                            },
                            enabled = !isLoading && justificationType != null
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Soumission en cours...")
                            } else {
                                Text("Soumettre la justification")
                            }
                        }

                        if (showError && (title.isBlank() || description.isBlank() || date.isBlank())) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "⚠️ Merci de remplir tous les champs requis.",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(0.6f))
            }
        }
    }
}

@Composable
private fun JustificationChoice(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.selectable(selected = selected, onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = if (selected) MainColor else Color.LightGray.copy(alpha = 0.3f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            color = if (selected) Color.White else Color.Black
        )
    }
}

// DatePickerField amélioré - non saisissable manuellement
@Composable
fun DatePickerField(
    value: String,
    label: String,
    isError: Boolean = false,
    enabled: Boolean = true,
    onDateSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val dialog = DatePickerDialog(
        context,
        { _, y, m, d ->
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            calendar.set(y, m, d)
            onDateSelected(sdf.format(calendar.time))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Utiliser un TextField décoratif qui n'est pas éditable
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {}, // Ne fait rien - non éditable
            label = { Text(label) },
            readOnly = true,
            enabled = enabled,
            leadingIcon = {
                Icon(Icons.Default.CalendarToday, null, tint = MainColor)
            },
            modifier = Modifier
                .fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else MainColor,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                disabledBorderColor = Color.LightGray,
                disabledLabelColor = Color.Gray,
                disabledTextColor = Color.Gray
            ),
            isError = isError,
            supportingText = {
                if (isError && value.isBlank()) {
                    Text("Ce champ est requis")
                }
            }
        )

        // Overlay clickable qui couvre tout le champ
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { dialog.show() }
                    .alpha(0f) // Invisible mais clickable
            )
        }
    }
}

// TimePickerField amélioré - non saisissable manuellement
@Composable
fun TimePickerField(
    value: String,
    label: String,
    isError: Boolean = false,
    enabled: Boolean = true,
    onTimeSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val dialog = TimePickerDialog(
        context,
        { _, h, m ->
            onTimeSelected(String.format("%02d:%02d", h, m))
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {}, // Ne fait rien - non éditable
            label = { Text(label) },
            readOnly = true,
            enabled = enabled,
            leadingIcon = {
                Icon(Icons.Default.AccessTime, null, tint = MainColor)
            },
            modifier = Modifier
                .fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else MainColor,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                disabledBorderColor = Color.LightGray,
                disabledLabelColor = Color.Gray,
                disabledTextColor = Color.Gray
            ),
            isError = isError,
            supportingText = {
                if (isError && value.isBlank()) {
                    Text("Ce champ est requis")
                }
            }
        )

        // Overlay clickable qui couvre tout le champ
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { dialog.show() }
                    .alpha(0f) // Invisible mais clickable
            )
        }
    }
}