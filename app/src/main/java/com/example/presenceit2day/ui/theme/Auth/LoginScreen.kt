package com.it2day.presenceapp.ui.auth

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.presenceit2day.R
import com.example.presenceit2day.Viewmodel.AuthViewModel
import com.it2day.presenceapp.navigation.Routes
import kotlinx.coroutines.launch
import kotlinx.coroutines.CoroutineScope
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import kotlinx.coroutines.tasks.await
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll


@Composable
fun LoginScreen(
    navController: NavController,
    onForgotPasswordClick: () -> Unit,
    onNavigateToSelectionInscription: () -> Unit,
    authViewModel: AuthViewModel = viewModel()  // AJOUT: ViewModel pour Firebase
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }  //  AJOUT: État de chargement

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()  //  AJOUT: Pour les coroutines

    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    var emailFocused by remember { mutableStateOf(false) }
    var passwordFocused by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Image(
            painter = painterResource(id = R.drawable.logoitday),
            contentDescription = "Logo It2Day",
            modifier = Modifier
                .height(120.dp)
                .padding(bottom = 10.dp)
        )

        Text(
            text = "Connectez-vous !",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Connectez-vous pour accéder à votre espace personnel et profiter de nos services exclusifs.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 10.dp)
        )

        Spacer(modifier = Modifier.height(25.dp))

        // ================= EMAIL =================
        OutlinedTextField(
            value = email,
            onValueChange = { email = it.trim() },
            label = { Text("Email") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { emailFocused = it.isFocused }
                .focusRequester(emailFocusRequester),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = if (emailFocused) Color(0xFF058851) else Color.Gray
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF058851),
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(
                onNext = { passwordFocusRequester.requestFocus() }
            ),
            enabled = !isLoading  //  AJOUT: Désactivé pendant le chargement
        )

        Spacer(modifier = Modifier.height(12.dp))

        // ================= PASSWORD =================
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Mot de passe") },
            singleLine = true,
            visualTransformation =
                if (passwordVisible) VisualTransformation.None
                else PasswordVisualTransformation(),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { passwordFocused = it.isFocused }
                .focusRequester(passwordFocusRequester),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (passwordFocused) Color(0xFF058851) else Color.Gray
                )
            },
            trailingIcon = {
                Icon(
                    imageVector =
                        if (passwordVisible)
                            Icons.Default.Visibility
                        else
                            Icons.Default.VisibilityOff,
                    contentDescription = null,
                    tint = Color(0xFF058851),
                    modifier = Modifier.clickable {
                        passwordVisible = !passwordVisible
                    }
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFF058851),
                unfocusedBorderColor = Color.Gray
            ),
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            enabled = !isLoading  // AJOUT: Désactivé pendant le chargement
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "J'ai oublié le mot de passe !",
            color = Color(0xFF058851),
            modifier = Modifier
                .align(Alignment.End)
                .clickable {
                    if (!isLoading) onForgotPasswordClick()
                }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ================= BUTTON =================
        Button(
            onClick = {
                if (isLoading) return@Button  // Empêcher les clics multiples

                when {
                    email.isBlank() || password.isBlank() -> {
                        errorMessage = "Veuillez remplir tous les champs"
                    }

                    !isValidGmail(email) -> {
                        errorMessage = "Veuillez entrer une adresse Gmail valide (ex: nom@gmail.com)"
                    }

                    else -> {
                        errorMessage = ""
                        isLoading = true

                        // CORRECTION: Utiliser la fonction du ViewModel
                        coroutineScope.launch {
                            try {
                                authViewModel.loginUser(
                                    email = email,
                                    password = password,
                                    onSuccess = { role, userId ->
                                        //  SUCCÈS: Naviguer avec le rôle
                                        Toast.makeText(
                                            context,
                                            "✅ Vous êtes connecté en tant que $role !",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        // Option 1: Utiliser la fonction helper
                                        navController.navigate(Routes.dashboardWithRole(role)) {
                                            popUpTo(Routes.LOGIN) { inclusive = true }
                                        }

                                        // OU Option 2: Utiliser directement la route
                                        // navController.navigate("dashboard/$role") {
                                        //     popUpTo(Routes.LOGIN) { inclusive = true }
                                        // }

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
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF058851)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !isLoading  // AJOUT: Désactivé pendant le chargement
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text(text = "Se Connecter", color = Color.White)
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row {
            Text(text = "Vous n'avez pas un compte ? ")
            Text(
                text = "Créez un !",
                color = Color(0xFF058851),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable {
                    if (!isLoading) onNavigateToSelectionInscription()
                }
            )
        }
    }
}

/* ================= VALIDATION GMAIL ================= */
private fun isValidGmail(email: String): Boolean {
    val gmailRegex = Regex("^[A-Za-z0-9._%+-]+@gmail\\.com$")
    return gmailRegex.matches(email)
}