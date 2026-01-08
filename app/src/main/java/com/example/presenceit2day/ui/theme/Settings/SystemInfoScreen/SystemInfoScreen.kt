package com.example.presenceit2day.ui.theme.Settings.SystemInfoScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.presenceit2day.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemInfoScreen(
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Informations du Système") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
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
            // En-tête avec logo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color(0xFF058851))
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
                            .size(70.dp)
                            .background(Color.White, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logoitday),
                            contentDescription = "Logo It2Day Solutions",
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "It2Day Solutions",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Système de Gestion de Présence",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 14.sp
                    )
                }
            }

            // Contenu principal
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Carte : À propos de l'application
                InfoCard(
                    title = "À propos de l'application",
                    icon = Icons.Default.Info,
                    content = {
                        Column {
                            InfoItem(
                                icon = Icons.Default.Apps,
                                title = "Version",
                                value = "2.0.1"
                            )
                            InfoItem(
                                icon = Icons.Default.DateRange,
                                title = "Dernière mise à jour",
                                value = "27/12/2024"
                            )
                            InfoItem(
                                icon = Icons.Default.DeveloperMode,
                                title = "Développeur",
                                value = "It2Day Solutions"
                            )
                            InfoItem(
                                icon = Icons.Default.PermDeviceInformation,
                                title = "Compatibilité",
                                value = "Android 8.0+"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Carte : Fonctionnalités principales
                InfoCard(
                    title = "Fonctionnalités principales",
                    icon = Icons.Default.FlashOn,
                    content = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FeatureItem(
                                icon = Icons.Default.QrCodeScanner,
                                text = "Scan QR code rapide",
                                description = "Vérification instantanée des présences"
                            )
                            FeatureItem(
                                icon = Icons.Default.Verified,
                                text = "Validation automatique",
                                description = "Système intelligent de validation"
                            )
                            FeatureItem(
                                icon = Icons.Default.History,
                                text = "Historique complet",
                                description = "Accès aux données passées"
                            )
                            FeatureItem(
                                icon = Icons.Default.Notifications,
                                text = "Notifications en temps réel",
                                description = "Alertes et rappels importants"
                            )
                            FeatureItem(
                                icon = Icons.Default.Security,
                                text = "Sécurité maximale",
                                description = "Données chiffrées et protégées"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Carte : Règles de l'entreprise
                InfoCard(
                    title = "Règles It2Day Solutions",
                    icon = Icons.Default.Business,
                    content = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RuleSection(
                                title = "Pour les employés",
                                rules = listOf(
                                    "• Heures de travail : 08h00 - 17h00",
                                    "• Pointage obligatoire à l'arrivée et au départ",
                                    "• Tolérance de retard : 15 minutes maximum",
                                    "• Justification requise pour absence > 1 jour"
                                )
                            )

                            Divider(color = Color(0xFFE0E0E0))

                            RuleSection(
                                title = "Pour les visiteurs",
                                rules = listOf(
                                    "• Inscription obligatoire avant première visite",
                                    "• Badge d'accès à porter en permanence",
                                    "• Horaires de visite : 09h00 - 16h00",
                                    "• Respect des zones autorisées uniquement"
                                )
                            )

                            Divider(color = Color(0xFFE0E0E0))

                            RuleSection(
                                title = "Politique générale",
                                rules = listOf(
                                    "• Confidentialité des données obligatoire",
                                    "• Respect du matériel et des locaux",
                                    "• Tenue professionnelle exigée",
                                    "• Communication respectueuse en tout temps"
                                )
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Carte : Contact & Support
                InfoCard(
                    title = "Contact & Support",
                    icon = Icons.Default.Support,
                    content = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ContactItem(
                                icon = Icons.Default.Phone,
                                title = "Support technique",
                                value = "+257 76 123 456"
                            )
                            ContactItem(
                                icon = Icons.Default.Email,
                                title = "Email",
                                value = "support@it2daysolutions.bi"
                            )
                            ContactItem(
                                icon = Icons.Default.LocationOn,
                                title = "Adresse",
                                value = "Bujumbura, Burundi"
                            )
                            ContactItem(
                                icon = Icons.Default.Schedule,
                                title = "Heures de support",
                                value = "Lun-Ven : 08h00-17h00"
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Message de conclusion
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9).copy(alpha = 0.3f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.ThumbUp,
                            contentDescription = null,
                            tint = Color(0xFF058851),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Merci d'utiliser notre système",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF058851),
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Nous nous engageons à fournir une solution efficace " +
                                    "pour optimiser la gestion de votre présence au travail.",
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp,
                            color = Color(0xFF666666),
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF058851),
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Color(0xFF333333)
                )
            }

            content()
        }
    }
}

@Composable
private fun InfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = Color(0xFF666666)
            )
        }
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF333333)
        )
    }
}

@Composable
private fun FeatureItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    description: String? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF058851),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF333333)
            )
            if (description != null) {
                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color(0xFF666666),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
private fun RuleSection(
    title: String,
    rules: List<String>
) {
    Column {
        Text(
            text = title,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = Color(0xFF333333),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            rules.forEach { rule ->
                Text(
                    text = rule,
                    fontSize = 13.sp,
                    color = Color(0xFF666666),
                    lineHeight = 18.sp
                )
            }
        }
    }
}

@Composable
private fun ContactItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                color = Color(0xFF666666)
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF333333)
            )
        }
    }
}