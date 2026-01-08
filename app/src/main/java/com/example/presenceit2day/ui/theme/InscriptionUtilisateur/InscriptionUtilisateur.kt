// com.example.presenceit2day.ui.theme.InscriptionUtilisateur/AccountCreationScreen.kt
package com.example.presenceit2day.ui.theme.InscriptionUtilisateur

import android.app.DatePickerDialog
import android.widget.DatePicker
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presenceit2day.R
import com.example.presenceit2day.Viewmodel.AuthViewModel
import com.example.presenceit2day.Viewmodel.RegistrationState
import com.it2day.presenceapp.navigation.Routes
import java.text.SimpleDateFormat
import java.util.*

val PrimaryGreen = Color(0xFF058851)
val BackgroundLight = Color(0xFFF5F5F5)

// Provinces du Burundi
data class Province(val id: Int, val nom: String, val communes: List<Commune>)
data class Commune(val id: Int, val nom: String, val zones: List<Zone>)
data class Zone(val id: Int, val nom: String, val collines: List<Colline>)
data class Colline(val id: Int, val nom: String)

// Données locales pour le Burundi
val burundiProvinces = listOf(
    Province(
        id = 1,
        nom = "Bujumbura Mairie",
        communes = listOf(
            Commune(
                id = 1,
                nom = "Muha",
                zones = listOf(
                    Zone(
                        id = 1,
                        nom = "Centre Ville",
                        collines = listOf(
                            Colline(id = 1, nom = "Nyakabiga"),
                            Colline(id = 2, nom = "Buyenzi"),
                            Colline(id = 3, nom = "Bwiza")
                        )
                    ),
                    Zone(
                        id = 2,
                        nom = "Nord",
                        collines = listOf(
                            Colline(id = 4, nom = "Kinindo"),
                            Colline(id = 5, nom = "Kanyosha"),
                            Colline(id = 6, nom = "Musaga")
                        )
                    )
                )
            ),
            Commune(
                id = 2,
                nom = "Ntahangwa",
                zones = listOf(
                    Zone(
                        id = 3,
                        nom = "Zone Rohero",
                        collines = listOf(
                            Colline(id = 7, nom = "Rohero I"),
                            Colline(id = 8, nom = "Rohero II"),
                            Colline(id = 9, nom = "Gihosha")
                        )
                    )
                )
            )
        )
    ),
    Province(
        id = 2,
        nom = "Bujumbura Rural",
        communes = listOf(
            Commune(
                id = 3,
                nom = "Isale",
                zones = listOf(
                    Zone(
                        id = 4,
                        nom = "Zone Mumena",
                        collines = listOf(
                            Colline(id = 10, nom = "Mumena"),
                            Colline(id = 11, nom = "Rukaramu"),
                            Colline(id = 12, nom = "Gitaza")
                        )
                    )
                )
            ),
            Commune(
                id = 4,
                nom = "Kabezi",
                zones = listOf(
                    Zone(
                        id = 5,
                        nom = "Zone Kabezi",
                        collines = listOf(
                            Colline(id = 13, nom = "Centre"),
                            Colline(id = 14, nom = "Gatumba"),
                            Colline(id = 15, nom = "Mubone")
                        )
                    )
                )
            )
        )
    ),
    Province(
        id = 3,
        nom = "Gitega",
        communes = listOf(
            Commune(
                id = 5,
                nom = "Gitega",
                zones = listOf(
                    Zone(
                        id = 6,
                        nom = "Centre Ville",
                        collines = listOf(
                            Colline(id = 16, nom = "Nyamugari"),
                            Colline(id = 17, nom = "Kiganda"),
                            Colline(id = 18, nom = "Musama")
                        )
                    )
                )
            )
        )
    ),
    Province(
        id = 4,
        nom = "Muyinga",
        communes = listOf(
            Commune(
                id = 6,
                nom = "Muyinga",
                zones = listOf(
                    Zone(
                        id = 7,
                        nom = "Zone Urbaine",
                        collines = listOf(
                            Colline(id = 19, nom = "Centre"),
                            Colline(id = 20, nom = "Kiremba"),
                            Colline(id = 21, nom = "Gashoho")
                        )
                    )
                )
            )
        )
    ),
    Province(
        id = 5,
        nom = "Ngozi",
        communes = listOf(
            Commune(
                id = 7,
                nom = "Ngozi",
                zones = listOf(
                    Zone(
                        id = 8,
                        nom = "Zone Municipale",
                        collines = listOf(
                            Colline(id = 22, nom = "Kirundo"),
                            Colline(id = 23, nom = "Muhanga"),
                            Colline(id = 24, nom = "Nyamurenza")
                        )
                    )
                )
            )
        )
    )
)

// Types d'identité
val identityTypes = listOf("CNI", "PASSEPORT", "PERMIS")

// Niveaux d'études
val studyLevels = listOf(
    "Licence", "Master", "Doctorat", "Diplôme d'État",
    "Baccalauréat", "Secondaire", "Primaire"
)

// Départements/Services
val departments = listOf(
    "Direction Générale", "Ressources Humaines", "Finances", "Informatique",
    "Marketing", "Production", "Logistique", "Commercial", "Administration"
)

// Postes
val positions = listOf(
    "Directeur Général", "Directeur Adjoint", "Chef de Service", "Chef de Département",
    "Cadre", "Employé", "Technicien", "Agent"
)

// Écoles/Universités
val schools = listOf(
    "Université du Burundi", "Université Lumière de Bujumbura", "Université de Ngozi",
    "Université de Mwaro", "Université du Lac Tanganyika", "École Supérieure de Gestion",
    "Institut Supérieur d'Informatique"
)

@Composable
fun AccountCreationScreen(
    navController: NavController,
    role: String,
    authViewModel: AuthViewModel = viewModel()
) {
    val roleLabel = when (role) {
        "PDG" -> "PDG"
        "Employe" -> "Employé"
        "Stagiaire" -> "Stagiaire"
        "Visiteur" -> "Visiteur"
        else -> "Utilisateur"
    }

    val registrationState by authViewModel.registrationState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(registrationState) {
        when (registrationState) {
            is RegistrationState.Success -> {
                Toast.makeText(context, "Compte créé avec succès !", Toast.LENGTH_LONG).show()
                navController.navigate(Routes.dashboardWithRole("Employe")) {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    launchSingleTop = true
                }
                authViewModel.resetRegistrationState()
            }
            is RegistrationState.Error -> {
                Toast.makeText(context, (registrationState as RegistrationState.Error).message, Toast.LENGTH_LONG).show()
                authViewModel.resetRegistrationState()
            }
            else -> { }
        }
    }

    Scaffold(
        topBar = { FixedHeader(navController, roleLabel) },
        containerColor = BackgroundLight
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // En-tête avec logo amélioré - FIXE (ne scroll pas)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(PrimaryGreen)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color.White, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logoitday),
                            contentDescription = "Logo It2Day Solutions",
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "It2Day Solutions",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Gestion de présence",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }

            // CORRECTION CRITIQUE :
            // 1. Supprimer le fillMaxSize() qui cause des contraintes infinies
            // 2. Garder UN SEUL verticalScroll() pour tout le contenu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) // Prend tout l'espace restant
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                when (role) {
                    "PDG" -> AccountCreationPDG(authViewModel)
                    "Employe" -> AccountCreationEmploye(authViewModel)
                    "Stagiaire" -> AccountCreationStagiaire(authViewModel)
                    "Visiteur" -> AccountCreationVisiteur(navController = navController)
                    else -> AccountCreationVisiteur(navController = navController)
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixedHeader(navController: NavController, roleLabel: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
    ) {
        TopAppBar(
            title = {
                Text(
                    "Créer un Compte",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Retour",
                        tint = Color.Black
                    )
                }
            },
            actions = {
                Image(
                    painter = painterResource(id = R.drawable.logoitday),
                    contentDescription = "Logo IT2DAY",
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PrimaryGreen.copy(alpha = 0.1f), CircleShape)
                        .padding(4.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.White
            )
        )
        Divider(thickness = 1.dp, color = Color(0xFFDDDDDD))

        Column(modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 12.dp, top = 4.dp)
        ) {
            Text(
                text = "Créer en tant que $roleLabel",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF444444)
            )
        }
    }
}

@Composable
fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.Black.copy(alpha = 0.9f),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                content()
            }
        }
    }
}

@Composable
fun CreateButton(
    onClick: () -> Unit,
    isEnabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = {
            if (isEnabled && !isLoading) {
                onClick()
            }
        },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isEnabled) PrimaryGreen else Color.Gray
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(55.dp),
        shape = RoundedCornerShape(16.dp),
        enabled = isEnabled && !isLoading
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Text("Créer mon compte", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboardType: KeyboardType = KeyboardType.Text,
    password: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    var focused by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isError) Color.Red else if (focused) PrimaryGreen else Color.Gray
                )
            },
            trailingIcon = {
                if (password) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = if (isError) Color.Red else PrimaryGreen,
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
            visualTransformation = if (password && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = keyboardType, imeAction = ImeAction.Next),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                focusedLabelColor = if (isError) Color.Red else PrimaryGreen,
                errorBorderColor = Color.Red,
                errorLabelColor = Color.Red
            ),
            shape = RoundedCornerShape(12.dp),
            isError = isError
        )

        errorMessage?.let {
            Text(
                text = it,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
    }
}

// DatePickerField amélioré - non saisissable manuellement
@Composable
fun DatePickerField(
    date: MutableState<String>,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isError: Boolean = false
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val selectedCalendar = Calendar.getInstance()
            selectedCalendar.set(year, month, dayOfMonth)
            val format = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            date.value = format.format(selectedCalendar.time)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Afficher le dialog quand showDialog devient true
    if (showDialog) {
        LaunchedEffect(showDialog) {
            datePickerDialog.show()
            showDialog = false
        }
    }

    // Utiliser une Box avec un overlay clickable sans matchParentSize
    Box(
        modifier = modifier
    ) {
        OutlinedTextField(
            value = date.value,
            onValueChange = { },
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = if (isError) Color.Red else PrimaryGreen
                )
            },
            trailingIcon = {
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = "Ouvrir le calendrier",
                    tint = if (isError) Color.Red else Color.Gray
                )
            },
            readOnly = true,
            enabled = false, // Désactivé pour empêcher la saisie manuelle
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                focusedLabelColor = if (isError) Color.Red else PrimaryGreen,
                disabledBorderColor = if (isError) Color.Red else Color.Gray,
                disabledLabelColor = Color.Gray,
                disabledTextColor = Color.Black
            ),
            shape = RoundedCornerShape(12.dp),
            isError = isError
        )

        // Overlay clickable avec hauteur fixe pour éviter les problèmes de layout
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp) // Hauteur standard pour les champs Material Design
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null // Pas d'effet visuel au clic
                ) {
                    showDialog = true
                }
        )
    }
}

// SimpleDatePickerField - version simplifiée
@Composable
fun SimpleDatePickerField(
    date: MutableState<String>,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isError: Boolean = false
) {
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    val calendar = Calendar.getInstance()
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            val selected = Calendar.getInstance().apply {
                set(year, month, day)
            }
            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.FRANCE)
            date.value = formatter.format(selected.time)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    // Afficher le dialog quand showDialog devient true
    if (showDialog) {
        LaunchedEffect(showDialog) {
            datePickerDialog.show()
            showDialog = false
        }
    }

    // Version simplifiée avec Box
    Box(
        modifier = modifier
    ) {
        OutlinedTextField(
            value = date.value,
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = if (isError) Color.Red else PrimaryGreen
                )
            },
            enabled = false, // Désactivé pour empêcher la saisie
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                focusedLabelColor = if (isError) Color.Red else PrimaryGreen,
                disabledBorderColor = if (isError) Color.Red else Color.Gray
            ),
            shape = RoundedCornerShape(12.dp),
            isError = isError
        )

        // Overlay clickable avec hauteur fixe
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clickable(
                    interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = null
                ) {
                    showDialog = true
                }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    options: List<String>,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isError: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            leadingIcon = icon?.let {
                {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = if (isError) Color.Red else PrimaryGreen
                    )
                }
            },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                focusedLabelColor = if (isError) Color.Red else PrimaryGreen
            ),
            shape = RoundedCornerShape(12.dp),
            isError = isError
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { selectionOption ->
                DropdownMenuItem(
                    text = { Text(selectionOption) },
                    onClick = {
                        onValueChange(selectionOption)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocationSelector(
    province: MutableState<String>,
    commune: MutableState<String>,
    zone: MutableState<String>,
    colline: MutableState<String>,
    isError: Boolean = false
) {
    val selectedProvince = burundiProvinces.find { it.nom == province.value }
    val communes = selectedProvince?.communes ?: emptyList()
    val selectedCommune = communes.find { it.nom == commune.value }
    val zones = selectedCommune?.zones ?: emptyList()
    val selectedZone = zones.find { it.nom == zone.value }
    val collines = selectedZone?.collines ?: emptyList()

    // Province
    DropdownField(
        value = province.value,
        onValueChange = {
            province.value = it
            commune.value = ""
            zone.value = ""
            colline.value = ""
        },
        label = "Province",
        options = burundiProvinces.map { it.nom },
        icon = Icons.Default.LocationCity,
        isError = isError && province.value.isEmpty()
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Commune
    if (communes.isNotEmpty()) {
        DropdownField(
            value = commune.value,
            onValueChange = {
                commune.value = it
                zone.value = ""
                colline.value = ""
            },
            label = "Commune",
            options = communes.map { it.nom },
            icon = Icons.Default.Map,
            isError = isError && commune.value.isEmpty()
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Zone
    if (zones.isNotEmpty()) {
        DropdownField(
            value = zone.value,
            onValueChange = {
                zone.value = it
                colline.value = ""
            },
            label = "Zone",
            options = zones.map { it.nom },
            icon = Icons.Default.Place,
            isError = isError && zone.value.isEmpty()
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Colline
    if (collines.isNotEmpty()) {
        DropdownField(
            value = colline.value,
            onValueChange = { colline.value = it },
            label = "Colline",
            options = collines.map { it.nom },
            icon = Icons.Default.Home,
            isError = isError && colline.value.isEmpty()
        )
    }
}

@Composable
fun CommonFields(
    firstName: MutableState<String>,
    lastName: MutableState<String>,
    email: MutableState<String>,
    phone: MutableState<String>,
    gender: MutableState<String>,
    birthDate: MutableState<String>,
    password: MutableState<String>,
    identityType: MutableState<String>,
    passportNumber: MutableState<String>,
    cniNumber: MutableState<String>,
    permisNumber: MutableState<String>,
    provinceName: MutableState<String>,
    communeName: MutableState<String>,
    zoneName: MutableState<String>,
    collineName: MutableState<String>,
    showValidation: Boolean
) {
    // --- CADRE 1: Informations Personnelles ---
    SectionCard(title = "Informations Personnelles") {
        CustomTextField(
            value = firstName.value,
            onValueChange = { firstName.value = it },
            label = "Nom",
            icon = Icons.Default.Person,
            keyboardType = KeyboardType.Text,
            isError = showValidation && firstName.value.isEmpty(),
            errorMessage = if (showValidation && firstName.value.isEmpty()) "Ce champ est obligatoire" else null
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = lastName.value,
            onValueChange = { lastName.value = it },
            label = "Prénom",
            icon = Icons.Default.Person,
            keyboardType = KeyboardType.Text,
            isError = showValidation && lastName.value.isEmpty(),
            errorMessage = if (showValidation && lastName.value.isEmpty()) "Ce champ est obligatoire" else null
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = "Email",
            icon = Icons.Default.Email,
            keyboardType = KeyboardType.Email,
            isError = showValidation && (email.value.isEmpty() || !email.value.contains("@")),
            errorMessage = if (showValidation && email.value.isEmpty()) "Ce champ est obligatoire"
            else if (showValidation && !email.value.contains("@")) "Email invalide"
            else null
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = phone.value,
            onValueChange = {
                // Filtrer pour n'accepter que les chiffres
                if (it.all { char -> char.isDigit() } && it.length <= 10) {
                    phone.value = it
                }
            },
            label = "Téléphone",
            icon = Icons.Default.Phone,
            keyboardType = KeyboardType.Phone,
            isError = showValidation && (phone.value.isEmpty() || phone.value.length < 9),
            errorMessage = if (showValidation && phone.value.isEmpty()) "Ce champ est obligatoire"
            else if (showValidation && phone.value.length < 9) "Minimum 9 chiffres" else null
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Genre
        DropdownField(
            value = gender.value,
            onValueChange = { gender.value = it },
            label = "Genre",
            options = listOf("Homme", "Femme"),
            icon = Icons.Default.Face,
            modifier = Modifier.fillMaxWidth(),
            isError = showValidation && gender.value.isEmpty()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Date de Naissance
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            DatePickerField(
                date = birthDate,
                label = "Date de Naissance",
                modifier = Modifier.fillMaxWidth(),
                isError = showValidation && birthDate.value.isEmpty()
            )
        }

        // Message d'erreur pour la date de naissance
        if (showValidation && birthDate.value.isEmpty()) {
            Text(
                text = "Ce champ est obligatoire",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = password.value,
            onValueChange = {
                if (it.length <= 12) {
                    password.value = it
                }
            },
            label = "Mot de passe",
            icon = Icons.Default.Lock,
            password = true,
            isError = showValidation && (password.value.length < 8 || password.value.length > 12),
            errorMessage = if (showValidation && password.value.length < 8) "Minimum 8 caractères"
            else if (showValidation && password.value.length > 12) "Maximum 12 caractères"
            else null
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    // --- CADRE 2: Pièces d'Identité ---
    SectionCard(title = "Pièces d'Identité") {
        DropdownField(
            value = identityType.value,
            onValueChange = {
                identityType.value = it
                // Réinitialise les numéros d'identité quand le type change
                passportNumber.value = ""
                cniNumber.value = ""
                permisNumber.value = ""
            },
            label = "Type d'identité",
            options = identityTypes,
            icon = Icons.Default.Badge,
            isError = showValidation && identityType.value.isEmpty()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Affiche le champ de saisie du numéro d'identité basé sur le type sélectionné
        when (identityType.value) {
            "PASSEPORT" -> {
                CustomTextField(
                    value = passportNumber.value,
                    onValueChange = { passportNumber.value = it },
                    label = "Numéro de Passeport",
                    icon = Icons.Default.PermIdentity,
                    isError = showValidation && passportNumber.value.isEmpty(),
                    errorMessage = if (showValidation && passportNumber.value.isEmpty()) "Numéro de passeport requis" else null
                )
            }
            "CNI" -> {
                CustomTextField(
                    value = cniNumber.value,
                    onValueChange = { cniNumber.value = it },
                    label = "Numéro CNI",
                    icon = Icons.Default.CreditCard,
                    isError = showValidation && cniNumber.value.isEmpty(),
                    errorMessage = if (showValidation && cniNumber.value.isEmpty()) "Numéro CNI requis" else null
                )
            }
            "PERMIS" -> {
                CustomTextField(
                    value = permisNumber.value,
                    onValueChange = { permisNumber.value = it },
                    label = "Numéro de Permis",
                    icon = Icons.Default.DirectionsCar,
                    isError = showValidation && permisNumber.value.isEmpty(),
                    errorMessage = if (showValidation && permisNumber.value.isEmpty()) "Numéro de permis requis" else null
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // --- CADRE 3: Localisation ---
    SectionCard(title = "Adresse de résidence") {
        LocationSelector(
            province = provinceName,
            commune = communeName,
            zone = zoneName,
            colline = collineName,
            isError = showValidation && (provinceName.value.isEmpty() || communeName.value.isEmpty() ||
                    zoneName.value.isEmpty() || collineName.value.isEmpty())
        )
    }
}

@Composable
fun RoleCheckbox(label: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { onCheckedChange(!isChecked) }
    ) {
        Checkbox(
            checked = isChecked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = PrimaryGreen,
                uncheckedColor = Color.Gray
            )
        )
        Text(label, fontSize = 14.sp, color = Color.Black)
    }
}

@Composable
fun AccountCreationPDG(authViewModel: AuthViewModel) {
    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val gender = remember { mutableStateOf("") }
    val birthDate = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val identityType = remember { mutableStateOf("") }
    val passportNumber = remember { mutableStateOf("") }
    val cniNumber = remember { mutableStateOf("") }
    val permisNumber = remember { mutableStateOf("") }
    val provinceName = remember { mutableStateOf("") }
    val communeName = remember { mutableStateOf("") }
    val zoneName = remember { mutableStateOf("") }
    val collineName = remember { mutableStateOf("") }
    val nif = remember { mutableStateOf("") }
    val rc = remember { mutableStateOf("") }

    val registrationState by authViewModel.registrationState.collectAsState()
    val isLoading = registrationState is RegistrationState.Loading

    var showValidation by remember { mutableStateOf(false) }

    // CORRECTION SIMPLIFIÉE DE LA VALIDATION
    val isFormValid = remember {
        derivedStateOf {
            // Validation des champs obligatoires de base
            val basicInfoValid = firstName.value.isNotBlank() &&
                    lastName.value.isNotBlank() &&
                    email.value.isNotBlank() && email.value.contains("@") &&
                    phone.value.isNotBlank() && phone.value.length >= 9 &&
                    gender.value.isNotBlank() &&
                    birthDate.value.isNotBlank() &&
                    password.value.length in 8..12

            // Validation de l'identité
            val identityValid = when {
                identityType.value.isEmpty() -> false
                identityType.value == "CNI" && cniNumber.value.isBlank() -> false
                identityType.value == "PASSEPORT" && passportNumber.value.isBlank() -> false
                identityType.value == "PERMIS" && permisNumber.value.isBlank() -> false
                else -> true
            }

            // Validation de la localisation
            val locationValid = provinceName.value.isNotBlank() &&
                    communeName.value.isNotBlank() &&
                    zoneName.value.isNotBlank() &&
                    collineName.value.isNotBlank()

            // Validation des champs PDG
            val pdgFieldsValid = nif.value.isNotBlank() && rc.value.isNotBlank()

            basicInfoValid && identityValid && locationValid && pdgFieldsValid
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CommonFields(
            firstName, lastName, email, phone, gender, birthDate,
            password, identityType, passportNumber, cniNumber, permisNumber,
            provinceName, communeName, zoneName, collineName, showValidation
        )

        Spacer(modifier = Modifier.height(20.dp))

        SectionCard(title = "Informations légales") {
            CustomTextField(
                value = nif.value,
                onValueChange = { nif.value = it },
                label = "NIF",
                icon = Icons.Default.Assignment,
                isError = showValidation && nif.value.isEmpty(),
                errorMessage = if (showValidation && nif.value.isEmpty()) "NIF requis" else null
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = rc.value,
                onValueChange = { rc.value = it },
                label = "Registre de Commerce (RC)",
                icon = Icons.Default.Receipt,
                isError = showValidation && rc.value.isEmpty(),
                errorMessage = if (showValidation && rc.value.isEmpty()) "RC requis" else null
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        CreateButton(
            onClick = {
                showValidation = true
                if (isFormValid.value) {
                    authViewModel.registerUser(
                        firstName = firstName.value,
                        lastName = lastName.value,
                        email = email.value,
                        phone = phone.value,
                        gender = gender.value,
                        birthDate = birthDate.value,
                        password = password.value,
                        identityType = identityType.value,
                        passportNumber = if (identityType.value == "PASSEPORT") passportNumber.value else null,
                        cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                        permisNumber = if (identityType.value == "PERMIS") permisNumber.value else null,
                        province = provinceName.value,
                        commune = communeName.value,
                        zone = zoneName.value,
                        colline = collineName.value,
                        role = "PDG",
                        nif = nif.value,  // ✅ Gardez ces paramètres
                        rc = rc.value      // ✅ Gardez ces paramètres
                    )
                }
            },
            isEnabled = isFormValid.value,
            isLoading = isLoading
        )

        if (showValidation && !isFormValid.value && registrationState !is RegistrationState.Error) {
            Text(
                text = "Veuillez remplir tous les champs obligatoires correctement",
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (registrationState is RegistrationState.Error && !isLoading) {
            Text(
                text = (registrationState as RegistrationState.Error).message,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun AccountCreationEmploye(authViewModel: AuthViewModel) {
    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val gender = remember { mutableStateOf("") }
    val birthDate = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val identityType = remember { mutableStateOf("") }
    val passportNumber = remember { mutableStateOf("") }
    val cniNumber = remember { mutableStateOf("") }
    val permisNumber = remember { mutableStateOf("") }
    val provinceName = remember { mutableStateOf("") }
    val communeName = remember { mutableStateOf("") }
    val zoneName = remember { mutableStateOf("") }
    val collineName = remember { mutableStateOf("") }
    val department = remember { mutableStateOf("") }
    val position = remember { mutableStateOf("") }
    val isEmployeCheckbox = remember { mutableStateOf(true) }
    val isDGCheckbox = remember { mutableStateOf(false) }

    val registrationState by authViewModel.registrationState.collectAsState()
    val isLoading = registrationState is RegistrationState.Loading

    var showValidation by remember { mutableStateOf(false) }

    // CORRECTION SIMPLIFIÉE DE LA VALIDATION
    val isFormValid = remember {
        derivedStateOf {
            // Validation des champs obligatoires de base
            val basicInfoValid = firstName.value.isNotBlank() &&
                    lastName.value.isNotBlank() &&
                    email.value.isNotBlank() && email.value.contains("@") &&
                    phone.value.isNotBlank() && phone.value.length >= 9 &&
                    gender.value.isNotBlank() &&
                    birthDate.value.isNotBlank() &&
                    password.value.length in 8..12

            // Validation de l'identité
            val identityValid = when {
                identityType.value.isEmpty() -> false
                identityType.value == "CNI" && cniNumber.value.isBlank() -> false
                identityType.value == "PASSEPORT" && passportNumber.value.isBlank() -> false
                identityType.value == "PERMIS" && permisNumber.value.isBlank() -> false
                else -> true
            }

            // Validation de la localisation
            val locationValid = provinceName.value.isNotBlank() &&
                    communeName.value.isNotBlank() &&
                    zoneName.value.isNotBlank() &&
                    collineName.value.isNotBlank()

            // Validation des champs professionnels
            val professionalValid = department.value.isNotBlank() && position.value.isNotBlank()

            basicInfoValid && identityValid && locationValid && professionalValid
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoleCheckbox(label = "Employé simple", isChecked = isEmployeCheckbox.value) {
                isEmployeCheckbox.value = it
                if (it) isDGCheckbox.value = false
            }
            RoleCheckbox(label = "Directeur Général (DG)", isChecked = isDGCheckbox.value) {
                isDGCheckbox.value = it
                if (it) isEmployeCheckbox.value = false
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        CommonFields(
            firstName, lastName, email, phone, gender, birthDate,
            password, identityType, passportNumber, cniNumber, permisNumber,
            provinceName, communeName, zoneName, collineName, showValidation
        )

        Spacer(modifier = Modifier.height(20.dp))

        SectionCard(title = "Informations professionnelles") {
            DropdownField(
                value = department.value,
                onValueChange = { department.value = it },
                label = "Département / Service",
                options = departments,
                icon = Icons.Default.Business,
                isError = showValidation && department.value.isEmpty()
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownField(
                value = position.value,
                onValueChange = { position.value = it },
                label = "Poste",
                options = positions,
                icon = Icons.Default.Work,
                isError = showValidation && position.value.isEmpty()
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        CreateButton(
            onClick = {
                showValidation = true
                if (isFormValid.value) {
                    authViewModel.registerUser(
                        firstName = firstName.value,
                        lastName = lastName.value,
                        email = email.value,
                        phone = phone.value,
                        gender = gender.value,
                        birthDate = birthDate.value,
                        password = password.value,
                        identityType = identityType.value,
                        passportNumber = if (identityType.value == "PASSEPORT") passportNumber.value else null,
                        cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                        permisNumber = if (identityType.value == "PERMIS") permisNumber.value else null,
                        province = provinceName.value,
                        commune = communeName.value,
                        zone = zoneName.value,
                        colline = collineName.value,
                        role = "Employe",
                        department = department.value,
                        position = position.value,
                        isDG = isDGCheckbox.value
                    )
                }
            },
            isEnabled = isFormValid.value,
            isLoading = isLoading
        )

        if (showValidation && !isFormValid.value && registrationState !is RegistrationState.Error) {
            Text(
                text = "Veuillez remplir tous les champs obligatoires correctement",
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (registrationState is RegistrationState.Error && !isLoading) {
            Text(
                text = (registrationState as RegistrationState.Error).message,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun AccountCreationStagiaire(authViewModel: AuthViewModel) {
    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val gender = remember { mutableStateOf("") }
    val birthDate = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val identityType = remember { mutableStateOf("") }
    val passportNumber = remember { mutableStateOf("") }
    val cniNumber = remember { mutableStateOf("") }
    val permisNumber = remember { mutableStateOf("") }
    val provinceName = remember { mutableStateOf("") }
    val communeName = remember { mutableStateOf("") }
    val zoneName = remember { mutableStateOf("") }
    val collineName = remember { mutableStateOf("") }
    val school = remember { mutableStateOf("") }
    val studyLevel = remember { mutableStateOf("") }
    val internshipDuration = remember { mutableStateOf("") }

    val registrationState by authViewModel.registrationState.collectAsState()
    val isLoading = registrationState is RegistrationState.Loading

    var showValidation by remember { mutableStateOf(false) }

    // CORRECTION SIMPLIFIÉE DE LA VALIDATION
    val isFormValid = remember {
        derivedStateOf {
            // Validation des champs obligatoires de base
            val basicInfoValid = firstName.value.isNotBlank() &&
                    lastName.value.isNotBlank() &&
                    email.value.isNotBlank() && email.value.contains("@") &&
                    phone.value.isNotBlank() && phone.value.length >= 9 &&
                    gender.value.isNotBlank() &&
                    birthDate.value.isNotBlank() &&
                    password.value.length in 8..12

            // Validation de l'identité
            val identityValid = when {
                identityType.value.isEmpty() -> false
                identityType.value == "CNI" && cniNumber.value.isBlank() -> false
                identityType.value == "PASSEPORT" && passportNumber.value.isBlank() -> false
                identityType.value == "PERMIS" && permisNumber.value.isBlank() -> false
                else -> true
            }

            // Validation de la localisation
            val locationValid = provinceName.value.isNotBlank() &&
                    communeName.value.isNotBlank() &&
                    zoneName.value.isNotBlank() &&
                    collineName.value.isNotBlank()

            // Validation des champs de stage
            val stageValid = school.value.isNotBlank() &&
                    studyLevel.value.isNotBlank() &&
                    internshipDuration.value.isNotBlank()

            basicInfoValid && identityValid && locationValid && stageValid
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CommonFields(
            firstName, lastName, email, phone, gender, birthDate,
            password, identityType, passportNumber, cniNumber, permisNumber,
            provinceName, communeName, zoneName, collineName, showValidation
        )

        Spacer(modifier = Modifier.height(20.dp))

        SectionCard(title = "Informations du Stage") {
            DropdownField(
                value = school.value,
                onValueChange = { school.value = it },
                label = "École / Université",
                options = schools,
                icon = Icons.Default.School,
                isError = showValidation && school.value.isEmpty()
            )
            Spacer(modifier = Modifier.height(12.dp))
            DropdownField(
                value = studyLevel.value,
                onValueChange = { studyLevel.value = it },
                label = "Niveau d'études",
                options = studyLevels,
                icon = Icons.Default.MenuBook,
                isError = showValidation && studyLevel.value.isEmpty()
            )
            Spacer(modifier = Modifier.height(12.dp))
            CustomTextField(
                value = internshipDuration.value,
                onValueChange = { internshipDuration.value = it },
                label = "Durée du stage (ex: 3 mois)",
                icon = Icons.Default.DateRange,
                isError = showValidation && internshipDuration.value.isEmpty(),
                errorMessage = if (showValidation && internshipDuration.value.isEmpty()) "Durée requise" else null
            )
        }
        Spacer(modifier = Modifier.height(20.dp))

        CreateButton(
            onClick = {
                showValidation = true
                if (isFormValid.value) {
                    authViewModel.registerUser(
                        firstName = firstName.value,
                        lastName = lastName.value,
                        email = email.value,
                        phone = phone.value,
                        gender = gender.value,
                        birthDate = birthDate.value,
                        password = password.value,
                        identityType = identityType.value,
                        passportNumber = if (identityType.value == "PASSEPORT") passportNumber.value else null,
                        cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                        permisNumber = if (identityType.value == "PERMIS") permisNumber.value else null,
                        province = provinceName.value,
                        commune = communeName.value,
                        zone = zoneName.value,
                        colline = collineName.value,
                        role = "Stagiaire",
                        school = school.value,
                        studyLevel = studyLevel.value,
                        internshipDuration = internshipDuration.value
                    )
                }
            },
            isEnabled = isFormValid.value,
            isLoading = isLoading
        )

        if (showValidation && !isFormValid.value && registrationState !is RegistrationState.Error) {
            Text(
                text = "Veuillez remplir tous les champs obligatoires correctement",
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        if (registrationState is RegistrationState.Error && !isLoading) {
            Text(
                text = (registrationState as RegistrationState.Error).message,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}