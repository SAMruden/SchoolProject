package com.example.presenceit2day.ui.theme.InscriptionUtilisateur

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.alpha
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presenceit2day.Viewmodel.AuthViewModel
import com.it2day.presenceapp.navigation.Routes
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

private val MainColor = Color(0xFF058851)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitorVerificationScreen(
    navController: NavController,
    onBack: () -> Unit,
    onVerificationSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isFirstVisit by remember { mutableStateOf<Boolean?>(null) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // États pour les popups
    var showSuccessPopup by remember { mutableStateOf(false) }
    var showSuccessMessage by remember { mutableStateOf("") }

    // États pour les champs de visite
    var visitReason by remember { mutableStateOf("") }
    var contactPerson by remember { mutableStateOf("") }
    var visitDateTime by remember { mutableStateOf("") }

    // Menu dropdown
    var expanded by remember { mutableStateOf(false) }

    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Présence Visiteur") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                                text = { Text("📜 Historique des visites") },
                                onClick = {
                                    expanded = false
                                    navController.navigate(Routes.VISIT_HISTORY)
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
        // Popup de succès
        if (showSuccessPopup) {
            Dialog(
                onDismissRequest = { showSuccessPopup = false }
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = "Succès",
                            modifier = Modifier.size(64.dp),
                            tint = MainColor
                        )

                        Text(
                            text = "Vérification réussie !",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MainColor
                        )

                        Text(
                            text = showSuccessMessage,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = {
                                    showSuccessPopup = false
                                    // Réinitialiser les champs
                                    email = ""
                                    password = ""
                                    visitReason = ""
                                    contactPerson = ""
                                    visitDateTime = ""
                                    isFirstVisit = null
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.Gray
                                )
                            ) {
                                Text("Fermer")
                            }

                            Button(
                                onClick = {
                                    showSuccessPopup = false
                                    navController.navigate(Routes.VISIT_HISTORY)
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MainColor
                                )
                            ) {
                                Text("Voir Historique")
                            }
                        }
                    }
                }
            }
        }

        // Animation d'entrée principale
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
                    // Titre
                    Text(
                        text = "Bienvenue à BIG RESIDENCE",
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        color = MainColor
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Votre présence compte, merci de vous identifier",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Choix première visite (TOUJOURS VISIBLE)
                    Text(
                        text = "Êtes-vous déjà venu ici auparavant ?",
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        VisitorChoice(
                            label = "Oui",
                            selected = isFirstVisit == false,
                            onClick = { isFirstVisit = false }
                        )
                        VisitorChoice(
                            label = "Non",
                            selected = isFirstVisit == true,
                            onClick = { isFirstVisit = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(0.5f))

                // FORMULAIRE POUR VISITEUR EXISTANT
                AnimatedVisibility(
                    visible = isFirstVisit == false,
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
                        // Motif de visite
                        OutlinedTextField(
                            value = visitReason,
                            onValueChange = { visitReason = it },
                            label = { Text("Motif de visite *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MainColor
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainColor,
                                unfocusedBorderColor = Color.Gray
                            ),
                            isError = errorMessage.contains("motif", ignoreCase = true),
                            enabled = !isLoading
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Personne à contacter
                        OutlinedTextField(
                            value = contactPerson,
                            onValueChange = { contactPerson = it },
                            label = { Text("Personne à contacter *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null,
                                    tint = MainColor
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainColor,
                                unfocusedBorderColor = Color.Gray
                            ),
                            isError = errorMessage.contains("personne", ignoreCase = true),
                            enabled = !isLoading
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Date et heure de visite
                        VisitDateTimePickerField(
                            dateTime = visitDateTime,
                            label = "Date et heure de visite *",
                            isError = errorMessage.contains("date", ignoreCase = true),
                            enabled = !isLoading
                        ) { selectedDateTime ->
                            visitDateTime = selectedDateTime
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email *") },
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Email,
                                    contentDescription = null,
                                    tint = MainColor
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainColor,
                                unfocusedBorderColor = Color.Gray
                            ),
                            isError = errorMessage.contains("email", ignoreCase = true),
                            enabled = !isLoading
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Mot de passe
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Mot de passe *") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = MainColor
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MainColor,
                                unfocusedBorderColor = Color.Gray
                            ),
                            isError = errorMessage.contains("mot de passe", ignoreCase = true),
                            enabled = !isLoading
                        )

                        // Message d'erreur
                        if (errorMessage.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.Error,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = errorMessage,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Bouton de vérification
                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MainColor
                            ),
                            onClick = {
                                // Validation
                                errorMessage = when {
                                    visitReason.isBlank() -> "Le motif de visite est requis"
                                    contactPerson.isBlank() -> "La personne à contacter est requise"
                                    visitDateTime.isBlank() -> "La date et heure de visite sont requises"
                                    email.isBlank() -> "L'email est requis"
                                    password.isBlank() -> "Le mot de passe est requis"
                                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                                        "Veuillez entrer un email valide"
                                    password.length < 6 -> "Le mot de passe doit contenir au moins 6 caractères"
                                    else -> ""
                                }

                                if (errorMessage.isEmpty()) {
                                    isLoading = true
                                    errorMessage = ""

                                    // Utiliser la fonction simplifiée
                                    coroutineScope.launch {
                                        try {
                                            authViewModel.verifyVisitorSimple(
                                                email = email,
                                                password = password,
                                                visitReason = visitReason,
                                                contactPerson = contactPerson,
                                                visitDateTime = visitDateTime,
                                                onSuccess = {
                                                    // Succès - Afficher le popup
                                                    showSuccessMessage = "Le visiteur a été vérifié avec succès. Une visite a été enregistrée."
                                                    showSuccessPopup = true
                                                    isLoading = false
                                                },
                                                onError = { error ->
                                                    errorMessage = error
                                                    isLoading = false
                                                }
                                            )
                                        } catch (e: Exception) {
                                            errorMessage = "Erreur: ${e.message}"
                                            isLoading = false
                                        }
                                    }
                                }
                            },
                            enabled = !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Vérification en cours...")
                            } else {
                                Text("Vérifier ma présence")
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Lien pour oubli de mot de passe
                        TextButton(
                            onClick = {
                                // TODO: Implémenter la récupération de mot de passe
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Mot de passe oublié ?")
                        }
                    }
                }

                // SECTION POUR PREMIÈRE VISITE
                AnimatedVisibility(
                    visible = isFirstVisit == true,
                    enter = fadeIn(tween(600)) + slideInVertically(
                        initialOffsetY = { it / 4 },
                        animationSpec = tween(600)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            Icons.Default.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MainColor
                        )

                        Text(
                            text = "Nous sommes ravis de vous accueillir 🌿",
                            color = MainColor,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "Veuillez créer un compte pour faciliter vos prochaines visites.",
                            fontSize = 14.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                navController.navigate("AccountCreationVisiteur")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MainColor
                            )
                        ) {
                            Text("Créer un compte")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Option de retour
                        TextButton(
                            onClick = { isFirstVisit = null },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("J'ai déjà un compte")
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun VisitorChoice(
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

@Composable
fun VisitDateTimePickerField(
    dateTime: String,
    label: String,
    isError: Boolean = false,
    enabled: Boolean = true,
    onDateTimeSelected: (String) -> Unit
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    val dateFormatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)

    val datePicker = DatePickerDialog(
        context,
        { _, year, month, day ->
            val timePicker = TimePickerDialog(
                context,
                { _, hour, minute ->
                    val selectedCalendar = Calendar.getInstance().apply {
                        set(year, month, day, hour, minute)
                    }
                    onDateTimeSelected(dateFormatter.format(selectedCalendar.time))
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true
            )
            timePicker.show()
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = dateTime,
            onValueChange = {}, // Non éditable
            label = { Text(label) },
            readOnly = true,
            enabled = enabled,
            leadingIcon = {
                Icon(Icons.Default.CalendarToday, null, tint = MainColor)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else MainColor,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                disabledBorderColor = Color.LightGray,
                disabledLabelColor = Color.Gray,
                disabledTextColor = Color.Gray
            ),
            isError = isError,
            supportingText = {
                if (isError) {
                    Text("Ce champ est requis")
                }
            }
        )

        // Overlay clickable
        if (enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        datePicker.datePicker.minDate = System.currentTimeMillis() - 1000
                        datePicker.show()
                    }
                    .alpha(0f)
            )
        }
    }
}