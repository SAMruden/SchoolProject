package com.example.presenceit2day.ui.theme.Settings.ChangePasswordScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.EmailAuthProvider

// Couleur principale de l'application
val ManagerAccountColor = Color(0xFF058851) // Vert It2Day

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangePasswordScreen(navController: NavHostController) {
    // États pour les champs de mot de passe
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    // États pour la visibilité des mots de passe
    var showCurrentPassword by remember { mutableStateOf(false) }
    var showNewPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }

    // États pour la validation
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    // Validation des règles de mot de passe
    val isCurrentPasswordValid = currentPassword.isNotEmpty()
    val isNewPasswordValid = newPassword.length >= 6
    val isConfirmPasswordValid = confirmPassword == newPassword
    val isFormValid = isCurrentPasswordValid && isNewPasswordValid && isConfirmPasswordValid

    // Règles de mot de passe
    val hasMinLength = newPassword.length >= 6
    val hasUppercase = newPassword.any { it.isUpperCase() }
    val hasLowercase = newPassword.any { it.isLowerCase() }
    val hasDigit = newPassword.any { it.isDigit() }
    val hasSpecialChar = newPassword.any { !it.isLetterOrDigit() && !it.isWhitespace() }
    val passwordsMatch = newPassword == confirmPassword && confirmPassword.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Changer le mot de passe",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.White,
                    titleContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .background(Color(0xFFF8F9FA))
        ) {
            // En-tête avec logo - CORRIGÉ POUR UNE MEILLEURE VISIBILITÉ
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp) // Augmenter la hauteur
                    .background(ManagerAccountColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp), // Plus de padding
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp) // Boîte plus grande
                            .background(Color.White, RoundedCornerShape(20.dp)), // Coins plus arrondis
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = "Sécurité",
                            tint = ManagerAccountColor,
                            modifier = Modifier.size(40.dp) // Icône plus grande
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp)) // Plus d'espace

                    Text(
                        text = "Sécurité du compte",
                        color = Color.White,
                        fontSize = 24.sp, // Plus grand
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            // Contenu principal
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Messages d'état
                errorMessage?.let { message ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFDEDED)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Error,
                                contentDescription = "Erreur",
                                tint = Color(0xFFD32F2F),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message,
                                color = Color(0xFFD32F2F),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                successMessage?.let { message ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFEDF7ED)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Succès",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message,
                                color = Color(0xFF2E7D32),
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Carte : Formulaire de changement de mot de passe
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Text(
                            text = "Formulaire de changement",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFF333333),
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Mot de passe actuel
                        OutlinedTextField(
                            value = currentPassword,
                            onValueChange = {
                                currentPassword = it
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("Mot de passe actuel") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showCurrentPassword = !showCurrentPassword }) {
                                    Icon(
                                        if (showCurrentPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (showCurrentPassword) "Cacher" else "Afficher"
                                    )
                                }
                            },
                            visualTransformation = if (showCurrentPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            isError = currentPassword.isNotEmpty() && !isCurrentPasswordValid,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Nouveau mot de passe
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = {
                                newPassword = it
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("Nouveau mot de passe") },
                            leadingIcon = {
                                Icon(Icons.Default.LockReset, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showNewPassword = !showNewPassword }) {
                                    Icon(
                                        if (showNewPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (showNewPassword) "Cacher" else "Afficher"
                                    )
                                }
                            },
                            visualTransformation = if (showNewPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            isError = newPassword.isNotEmpty() && !isNewPasswordValid,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        // Indicateurs de force du mot de passe
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            PasswordRuleItem(
                                isValid = hasMinLength,
                                text = "Au moins 6 caractères"
                            )
                            PasswordRuleItem(
                                isValid = hasUppercase,
                                text = "Contient une majuscule"
                            )
                            PasswordRuleItem(
                                isValid = hasLowercase,
                                text = "Contient une minuscule"
                            )
                            PasswordRuleItem(
                                isValid = hasDigit,
                                text = "Contient un chiffre"
                            )
                            PasswordRuleItem(
                                isValid = hasSpecialChar,
                                text = "Contient un caractère spécial"
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Confirmation du nouveau mot de passe
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = {
                                confirmPassword = it
                                errorMessage = null
                                successMessage = null
                            },
                            label = { Text("Confirmer le nouveau mot de passe") },
                            leadingIcon = {
                                Icon(Icons.Default.Verified, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                    Icon(
                                        if (showConfirmPassword) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = if (showConfirmPassword) "Cacher" else "Afficher"
                                    )
                                }
                            },
                            visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            isError = confirmPassword.isNotEmpty() && !isConfirmPasswordValid,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        if (confirmPassword.isNotEmpty()) {
                            PasswordRuleItem(
                                isValid = passwordsMatch,
                                text = "Les mots de passe correspondent"
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Bouton de soumission
                        Button(
                            onClick = {
                                if (isFormValid) {
                                    changePassword(
                                        currentPassword = currentPassword,
                                        newPassword = newPassword,
                                        onLoading = { isLoading = true },
                                        onSuccess = {
                                            successMessage = "Mot de passe changé avec succès!"
                                            errorMessage = null
                                            currentPassword = ""
                                            newPassword = ""
                                            confirmPassword = ""
                                            isLoading = false
                                        },
                                        onError = { error ->
                                            errorMessage = error
                                            successMessage = null
                                            isLoading = false
                                        }
                                    )
                                } else {
                                    errorMessage = "Veuillez remplir correctement tous les champs"
                                }
                            },
                            enabled = isFormValid && !isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ManagerAccountColor,
                                contentColor = Color.White,
                                disabledContainerColor = ManagerAccountColor.copy(alpha = 0.5f),
                                disabledContentColor = Color.White.copy(alpha = 0.7f)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "Changer le mot de passe",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bouton d'annulation
                        OutlinedButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = ManagerAccountColor
                            )
                        ) {
                            Text("Annuler")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Carte : Conseils de sécurité
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF5F5F5)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = ManagerAccountColor,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Conseils de sécurité",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFF333333)
                            )
                        }

                        SecurityTipItem(
                            icon = Icons.Default.Shield,
                            text = "Utilisez un mot de passe unique que vous n'utilisez nulle part ailleurs"
                        )

                        SecurityTipItem(
                            icon = Icons.Default.Update,
                            text = "Changez votre mot de passe régulièrement (tous les 3 mois)"
                        )

                        SecurityTipItem(
                            icon = Icons.Default.PhoneAndroid,
                            text = "Ne partagez jamais votre mot de passe avec qui que ce soit"
                        )

                        SecurityTipItem(
                            icon = Icons.Default.Warning,
                            text = "Évitez les mots de passe évidents comme '123456' ou 'password'"
                        )
                    }
                }
            }
        }
    }
}

// Fonction pour changer le mot de passe avec Firebase
private fun changePassword(
    currentPassword: String,
    newPassword: String,
    onLoading: () -> Unit,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val user = FirebaseAuth.getInstance().currentUser

    if (user == null) {
        onError("Aucun utilisateur connecté")
        return
    }

    if (user.email == null) {
        onError("Email utilisateur non disponible")
        return
    }

    onLoading()

    // Recréer l'utilisateur avec l'email et le mot de passe actuel
    val credential = EmailAuthProvider.getCredential(user.email!!, currentPassword)

    user.reauthenticate(credential)
        .addOnCompleteListener { reauthTask ->
            if (reauthTask.isSuccessful) {
                // Mettre à jour le mot de passe
                user.updatePassword(newPassword)
                    .addOnCompleteListener { updateTask ->
                        if (updateTask.isSuccessful) {
                            onSuccess()
                        } else {
                            onError(updateTask.exception?.message ?: "Erreur lors du changement de mot de passe")
                        }
                    }
            } else {
                onError("Mot de passe actuel incorrect")
            }
        }
        .addOnFailureListener { exception ->
            onError(exception.message ?: "Erreur d'authentification")
        }
}

// Composant pour les règles de mot de passe
@Composable
fun PasswordRuleItem(isValid: Boolean, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isValid) Icons.Default.CheckCircle else Icons.Default.Circle,
            contentDescription = null,
            tint = if (isValid) Color(0xFF4CAF50) else Color(0xFFBDBDBD),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (isValid) Color(0xFF4CAF50) else Color(0xFF757575)
        )
    }
}

// Composant pour les conseils de sécurité
@Composable
fun SecurityTipItem(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 13.sp,
            color = Color(0xFF666666),
            lineHeight = 18.sp,
            modifier = Modifier.weight(1f)
        )
    }
}