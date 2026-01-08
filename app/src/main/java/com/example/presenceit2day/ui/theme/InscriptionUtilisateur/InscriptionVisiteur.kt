package com.example.presenceit2day.ui.theme.InscriptionUtilisateur

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presenceit2day.R
import com.example.presenceit2day.Viewmodel.AuthViewModel
import com.example.presenceit2day.Viewmodel.RegistrationState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountCreationVisiteur(navController: NavController) {
    // États pour les champs du formulaire
    val firstName = remember { mutableStateOf("") }
    val lastName = remember { mutableStateOf("") }
    val email = remember { mutableStateOf("") }
    val phone = remember { mutableStateOf("") }
    val gender = remember { mutableStateOf("") }
    val password = remember { mutableStateOf("") }
    val identityType = remember { mutableStateOf("") }
    val passportNumber = remember { mutableStateOf("") }
    val cniNumber = remember { mutableStateOf("") }
    val permisNumber = remember { mutableStateOf("") }
    val provinceName = remember { mutableStateOf("") }
    val communeName = remember { mutableStateOf("") }
    val zoneName = remember { mutableStateOf("") }
    val collineName = remember { mutableStateOf("") }

    // Injection du ViewModel
    val authViewModel: AuthViewModel = viewModel()

    // Observer l'état d'enregistrement
    val registrationState by authViewModel.registrationState.collectAsState()

    // État pour afficher les messages de validation
    var showValidation by remember { mutableStateOf(false) }

    // Dérivé pour déterminer si le formulaire est valide
    val isFormValid = remember {
        derivedStateOf {
            firstName.value.isNotBlank() &&
                    lastName.value.isNotBlank() &&
                    email.value.isNotBlank() && email.value.contains("@") &&
                    phone.value.isNotBlank() && phone.value.length >= 9 &&
                    gender.value.isNotBlank() &&
                    password.value.length in 8..12 &&
                    identityType.value.isNotBlank() &&
                    ((identityType.value == "CNI" && cniNumber.value.isNotBlank()) ||
                            (identityType.value == "PASSEPORT" && passportNumber.value.isNotBlank()) ||
                            (identityType.value == "PERMIS" && permisNumber.value.isNotBlank())) &&
                    provinceName.value.isNotBlank() &&
                    communeName.value.isNotBlank() &&
                    zoneName.value.isNotBlank() &&
                    collineName.value.isNotBlank()
        }
    }

    // Gérer la navigation après succès d'inscription
    LaunchedEffect(registrationState) {
        when (registrationState) {
            is RegistrationState.Success -> {
                // Réinitialiser l'état pour éviter les boucles
                authViewModel.resetRegistrationState()
                // Navigation (à adapter selon votre logique)
                // navController.navigate("route_suivante")
            }
            else -> { }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Création du Compte Visiteur",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.Filled.ArrowBack,
                            contentDescription = "Retour",
                            tint = Color.Black
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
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

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Champs communs (Nom, Email, Téléphone, etc.) SANS date de naissance
                VisitorCommonFields(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    phone = phone,
                    gender = gender,
                    password = password,
                    identityType = identityType,
                    passportNumber = passportNumber,
                    cniNumber = cniNumber,
                    permisNumber = permisNumber,
                    provinceName = provinceName,
                    communeName = communeName,
                    zoneName = zoneName,
                    collineName = collineName,
                    showValidation = showValidation
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Bouton de création
                Button(
                    onClick = {
                        showValidation = true
                        if (isFormValid.value) {
                            // Appel au ViewModel pour l'enregistrement
                            authViewModel.registerUser(
                                firstName = firstName.value,
                                lastName = lastName.value,
                                email = email.value,
                                phone = phone.value,
                                gender = gender.value,
                                birthDate = "", // Date de naissance vide pour les visiteurs
                                password = password.value,
                                identityType = identityType.value,
                                passportNumber = passportNumber.value.takeIf { identityType.value == "PASSEPORT" },
                                cniNumber = cniNumber.value.takeIf { identityType.value == "CNI" },
                                permisNumber = permisNumber.value.takeIf { identityType.value == "PERMIS" },
                                province = provinceName.value,
                                commune = communeName.value,
                                zone = zoneName.value,
                                colline = collineName.value,
                                role = "Visiteur"
                            )
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFormValid.value) PrimaryGreen else Color.Gray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(55.dp),
                    shape = RoundedCornerShape(16.dp),
                    enabled = isFormValid.value && registrationState !is RegistrationState.Loading
                ) {
                    when (registrationState) {
                        is RegistrationState.Loading -> {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        else -> {
                            Text(
                                "Enregistrer",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }

                // Message de validation
                if (showValidation && !isFormValid.value && registrationState !is RegistrationState.Error) {
                    Text(
                        text = "Veuillez remplir tous les champs obligatoires correctement",
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                // Afficher les erreurs de Firebase
                if (registrationState is RegistrationState.Error) {
                    Text(
                        text = (registrationState as RegistrationState.Error).message,
                        color = Color.Red,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun VisitorCommonFields(
    firstName: MutableState<String>,
    lastName: MutableState<String>,
    email: MutableState<String>,
    phone: MutableState<String>,
    gender: MutableState<String>,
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
            isError = showValidation && firstName.value.isEmpty(),
            errorMessage = if (showValidation && firstName.value.isEmpty()) "Ce champ est obligatoire" else null
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = lastName.value,
            onValueChange = { lastName.value = it },
            label = "Prénom",
            icon = Icons.Default.Person,
            isError = showValidation && lastName.value.isEmpty(),
            errorMessage = if (showValidation && lastName.value.isEmpty()) "Ce champ est obligatoire" else null
        )

        Spacer(modifier = Modifier.height(12.dp))

        CustomTextField(
            value = email.value,
            onValueChange = { email.value = it },
            label = "Email",
            icon = Icons.Default.Email,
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

        CustomTextField(
            value = password.value,
            onValueChange = {
                if (it.length <= 12) {
                    password.value = it
                }
            },
            label = "Mot de passe",
            icon = Icons.Default.Lock,
            isPassword = true,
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
            options = listOf("CNI", "PASSEPORT", "PERMIS"),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerField(
    dateTime: MutableState<String>,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isError: Boolean = false
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    // DatePickerDialog avec remember pour éviter la recréation
    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
                // TimePickerDialog après la sélection de la date
                android.app.TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        val selected = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, hour, minute)
                        }

                        val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
                        dateTime.value = format.format(selected.time)
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
    }

    OutlinedTextField(
        value = dateTime.value,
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
        modifier = modifier
            .clickable { datePickerDialog.show() }
            .fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
            unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
            focusedLabelColor = if (isError) Color.Red else PrimaryGreen
        ),
        shape = RoundedCornerShape(12.dp),
        isError = isError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerField(
    time: MutableState<String>,
    label: String,
    modifier: Modifier = Modifier.fillMaxWidth(),
    isError: Boolean = false
) {
    val context = LocalContext.current
    var showTimePicker by remember { mutableStateOf(false) }

    val timeFormatter = remember {
        SimpleDateFormat("HH:mm", Locale.FRANCE)
    }

    // TimePickerDialog
    if (showTimePicker) {
        val calendar = Calendar.getInstance()

        // Essayer de parser l'heure existante
        val initialCalendar = if (time.value.isNotEmpty()) {
            try {
                val parsedTime = timeFormatter.parse(time.value)
                val cal = Calendar.getInstance()
                parsedTime?.let { cal.time = it }
                cal
            } catch (e: Exception) {
                calendar
            }
        } else {
            calendar
        }

        android.app.TimePickerDialog(
            context,
            { _: android.widget.TimePicker, hour: Int, minute: Int ->
                val selectedCalendar = Calendar.getInstance()
                selectedCalendar.set(Calendar.HOUR_OF_DAY, hour)
                selectedCalendar.set(Calendar.MINUTE, minute)
                time.value = timeFormatter.format(selectedCalendar.time)
                showTimePicker = false
            },
            initialCalendar.get(Calendar.HOUR_OF_DAY),
            initialCalendar.get(Calendar.MINUTE),
            true
        ).show()
    }

    OutlinedTextField(
        value = time.value,
        onValueChange = { },
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = "Heure",
                tint = if (isError) Color.Red else PrimaryGreen
            )
        },
        trailingIcon = {
            IconButton(
                onClick = { showTimePicker = true },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Choisir l'heure",
                    tint = if (isError) Color.Red else PrimaryGreen
                )
            }
        },
        readOnly = true,
        modifier = modifier.clickable { showTimePicker = true },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
            unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
            focusedLabelColor = if (isError) Color.Red else PrimaryGreen
        ),
        shape = RoundedCornerShape(12.dp),
        isError = isError
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    isError: Boolean = false,
    errorMessage: String? = null
) {
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isError) Color.Red else PrimaryGreen
                )
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Cacher" else "Montrer",
                            tint = if (isError) Color.Red else PrimaryGreen
                        )
                    }
                }
            } else null,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isError) Color.Red else PrimaryGreen,
                unfocusedBorderColor = if (isError) Color.Red else Color.Gray,
                focusedLabelColor = if (isError) Color.Red else PrimaryGreen
            ),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (isPassword && !passwordVisible) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
            isError = isError
        )

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}