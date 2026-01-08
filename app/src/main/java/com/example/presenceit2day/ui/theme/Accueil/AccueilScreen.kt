package com.example.presenceit2day.ui.Accueil

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.presenceit2day.R
import com.it2day.presenceapp.navigation.Routes
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AccueilScreen(navController: NavController) {

    var currentTime by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = SimpleDateFormat("HH : mm : ss", Locale.getDefault()).format(Date())
            delay(1000)
        }
    }

    // AJOUT: Scroll vertical pour s'adapter à tous les écrans
    androidx.compose.foundation.rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()) // AJOUT: Scroll vertical
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center // AJOUT: Centrer verticalement quand le contenu est court
    ) {

        // AJOUT: Spacer dynamique pour s'adapter aux écrans courts
        val screenHeight = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp
        val topSpacerHeight = remember(screenHeight) {
            when {
                screenHeight < 600 -> 20.dp
                screenHeight < 700 -> 30.dp
                screenHeight < 800 -> 40.dp
                else -> 50.dp
            }
        }

        Spacer(modifier = Modifier.height(topSpacerHeight))

        Image(
            painter = painterResource(id = R.drawable.logoitday),
            contentDescription = "Logo It2Day",
            modifier = Modifier
                .height(160.dp)
                .padding(10.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(140.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF058851)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = currentTime,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = "Bienvenue sur It2Day Solutions",
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Êtes-vous au Burundi ?",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Nous vous offrons un système moderne de gestion de présence. "
                    + "Profitez d’un suivi simple, rapide et sécurisé.",
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        // AJOUT: Spacer dynamique avant les boutons
        val bottomSpacerHeight = remember(screenHeight) {
            when {
                screenHeight < 600 -> 30.dp
                screenHeight < 700 -> 40.dp
                screenHeight < 800 -> 50.dp
                else -> 60.dp
            }
        }

        Spacer(modifier = Modifier.height(bottomSpacerHeight))

        Button(
            onClick = {
                navController.navigate(Routes.LOGIN)
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF058851)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Se connecter", color = Color.White, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedButton(
            onClick = {  navController.navigate(Routes.SECTION_INSCRIPTION) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF058851))
        ) {
            Text("Créer un compte", fontSize = 16.sp)
        }

        // AJOUT: Spacer final pour permettre le scroll même sur écrans longs
        Spacer(modifier = Modifier.height(30.dp))
    }
}