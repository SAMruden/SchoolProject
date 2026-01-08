package com.example.presenceit2day.ui.theme.Settings.SystemSettingsScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.presenceit2day.R
import java.util.*

// Couleur principale de l'application
val ManagerPresenceColor = Color(0xFF058851) // Vert It2Day

// États globaux pour gérer la langue et le thème
object AppSettings {
    var currentLanguage by mutableStateOf("Français")
    var isDarkModeEnabled by mutableStateOf(false)
    var notificationsEnabled by mutableStateOf(true)
    var emailNotifications by mutableStateOf(true)
    var pushNotifications by mutableStateOf(true)
    var importantAlerts by mutableStateOf(true)

    // Map des langues avec leurs codes
    val availableLanguages = mapOf(
        "Français" to "fr",
        "Anglais" to "en",
        "Kirundi" to "rn",
        "Kiswahili" to "sw"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemSettingsScreen(navController: NavHostController) {
    // États locaux liés aux états globaux
    var selectedLanguage by remember { mutableStateOf(AppSettings.currentLanguage) }
    var darkModeEnabled by remember { mutableStateOf(AppSettings.isDarkModeEnabled) }
    var notificationsEnabled by remember { mutableStateOf(AppSettings.notificationsEnabled) }
    var emailNotifications by remember { mutableStateOf(AppSettings.emailNotifications) }
    var pushNotifications by remember { mutableStateOf(AppSettings.pushNotifications) }
    var importantAlerts by remember { mutableStateOf(AppSettings.importantAlerts) }

    // États pour les dialogues
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showTimeZoneDialog by remember { mutableStateOf(false) }
    var showDateFormatDialog by remember { mutableStateOf(false) }
    var showCustomizeNotificationsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Paramètres système",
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
            // En-tête avec logo et couleur verte
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(ManagerPresenceColor)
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
                        text = "Gestion de présence",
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
                // Carte : Paramètres Généraux
                SettingsCard(
                    title = "Paramètres Généraux",
                    icon = Icons.Default.Settings,
                    content = {
                        Column {
                            SettingsCardItem(
                                icon = Icons.Default.Language,
                                title = "Langue",
                                value = selectedLanguage,
                                onClick = { showLanguageDialog = true }
                            )

                            SettingsCardItem(
                                icon = Icons.Default.Palette,
                                title = "Thème",
                                value = if (darkModeEnabled) "Sombre" else "Clair",
                                onClick = { showThemeDialog = true }
                            )

                            SettingsCardItem(
                                icon = Icons.Default.AccessTime,
                                title = "Fuseau horaire",
                                value = "UTC+1",
                                onClick = { showTimeZoneDialog = true }
                            )

                            SettingsCardItem(
                                icon = Icons.Default.DateRange,
                                title = "Format de date",
                                value = "JJ/MM/AAAA",
                                onClick = { showDateFormatDialog = true }
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Carte : Paramètres de Notifications
                SettingsCard(
                    title = "Paramètres de Notifications",
                    icon = Icons.Default.Notifications,
                    content = {
                        Column {
                            SettingsSwitchCardItem(
                                icon = Icons.Default.Notifications,
                                title = "Activer les notifications",
                                checked = notificationsEnabled,
                                onCheckedChange = {
                                    notificationsEnabled = it
                                    AppSettings.notificationsEnabled = it
                                }
                            )

                            if (notificationsEnabled) {
                                SettingsSwitchCardItem(
                                    icon = Icons.Default.Email,
                                    title = "Notifications par email",
                                    checked = emailNotifications,
                                    onCheckedChange = {
                                        emailNotifications = it
                                        AppSettings.emailNotifications = it
                                    }
                                )

                                SettingsSwitchCardItem(
                                    icon = Icons.Default.NotificationsActive,
                                    title = "Notifications push",
                                    checked = pushNotifications,
                                    onCheckedChange = {
                                        pushNotifications = it
                                        AppSettings.pushNotifications = it
                                    }
                                )

                                SettingsSwitchCardItem(
                                    icon = Icons.Default.Warning,
                                    title = "Alertes importantes",
                                    checked = importantAlerts,
                                    onCheckedChange = {
                                        importantAlerts = it
                                        AppSettings.importantAlerts = it
                                    }
                                )

                                SettingsCardItem(
                                    icon = Icons.Default.Tune,
                                    title = "Personnaliser les notifications",
                                    value = "Configurer",
                                    onClick = { showCustomizeNotificationsDialog = true }
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    // Dialogues pour les différentes options
    if (showLanguageDialog) {
        LanguageSelectionDialog(
            currentLanguage = selectedLanguage,
            onLanguageSelected = { language ->
                selectedLanguage = language
                AppSettings.currentLanguage = language
                // Ici, vous devriez changer la langue de l'application
                // Exemple: setAppLocale(languageCode)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showThemeDialog) {
        ThemeSelectionDialog(
            currentTheme = if (darkModeEnabled) "Sombre" else "Clair",
            onThemeSelected = { theme ->
                darkModeEnabled = (theme == "Sombre")
                AppSettings.isDarkModeEnabled = darkModeEnabled
                // Ici, vous devriez changer le thème de l'application
                showThemeDialog = false
            },
            onDismiss = { showThemeDialog = false }
        )
    }

    if (showTimeZoneDialog) {
        TimeZoneSelectionDialog(
            onTimeZoneSelected = { timeZone ->
                // Implémenter le changement de fuseau horaire
                showTimeZoneDialog = false
            },
            onDismiss = { showTimeZoneDialog = false }
        )
    }

    if (showDateFormatDialog) {
        DateFormatSelectionDialog(
            currentFormat = "JJ/MM/AAAA",
            onFormatSelected = { format ->
                // Implémenter le changement de format de date
                showDateFormatDialog = false
            },
            onDismiss = { showDateFormatDialog = false }
        )
    }

    if (showCustomizeNotificationsDialog) {
        CustomizeNotificationsDialog(
            emailEnabled = emailNotifications,
            pushEnabled = pushNotifications,
            alertsEnabled = importantAlerts,
            onEmailChanged = { emailNotifications = it },
            onPushChanged = { pushNotifications = it },
            onAlertsChanged = { importantAlerts = it },
            onDismiss = { showCustomizeNotificationsDialog = false }
        )
    }
}

// Composants adaptés du style SystemInfoScreen
@Composable
private fun SettingsCard(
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
                    tint = ManagerPresenceColor,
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
private fun SettingsCardItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                color = Color(0xFF333333),
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
                color = Color(0xFF666666)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = "Aller",
                tint = Color(0xFF999999),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SettingsSwitchCardItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF666666),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 15.sp,
                color = Color(0xFF333333),
                fontWeight = FontWeight.Medium
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ManagerPresenceColor,
                checkedTrackColor = ManagerPresenceColor.copy(alpha = 0.5f),
                uncheckedThumbColor = Color.Gray,
                uncheckedTrackColor = Color(0xFFE0E0E0)
            )
        )
    }
}

// Dialogues adaptés au style
@Composable
fun LanguageSelectionDialog(
    currentLanguage: String,
    onLanguageSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val languages = listOf("Français", "Anglais", "Kirundi", "Kiswahili")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Sélectionner la langue",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                languages.forEach { language ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLanguageSelected(language) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = language == currentLanguage,
                            onClick = { onLanguageSelected(language) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = ManagerPresenceColor
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = language,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ManagerPresenceColor
                )
            ) {
                Text("Fermer", fontSize = 16.sp)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun ThemeSelectionDialog(
    currentTheme: String,
    onThemeSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val themes = listOf("Clair", "Sombre", "Système")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Sélectionner le thème",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                themes.forEach { theme ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onThemeSelected(theme) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = theme == currentTheme,
                            onClick = { onThemeSelected(theme) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = ManagerPresenceColor
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = theme,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ManagerPresenceColor
                )
            ) {
                Text("Fermer", fontSize = 16.sp)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun TimeZoneSelectionDialog(
    onTimeZoneSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Sélectionner le fuseau horaire",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                Text(
                    "Fonctionnalité à implémenter avec une liste complète des fuseaux horaires",
                    fontSize = 14.sp,
                    color = Color(0xFF666666)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ManagerPresenceColor
                )
            ) {
                Text("Fermer", fontSize = 16.sp)
            }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    onTimeZoneSelected("UTC+1")
                    onDismiss()
                },
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ManagerPresenceColor
                )
            ) {
                Text("UTC+1 (Par défaut)", fontSize = 16.sp)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun DateFormatSelectionDialog(
    currentFormat: String,
    onFormatSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val formats = listOf("JJ/MM/AAAA", "MM/JJ/AAAA", "AAAA-MM-JJ", "JJ MMM AAAA")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Format de date",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                formats.forEach { format ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onFormatSelected(format) }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = format == currentFormat,
                            onClick = { onFormatSelected(format) },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = ManagerPresenceColor
                            )
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = format,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ManagerPresenceColor
                )
            ) {
                Text("Fermer", fontSize = 16.sp)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
fun CustomizeNotificationsDialog(
    emailEnabled: Boolean,
    pushEnabled: Boolean,
    alertsEnabled: Boolean,
    onEmailChanged: (Boolean) -> Unit,
    onPushChanged: (Boolean) -> Unit,
    onAlertsChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                "Personnaliser les notifications",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column {
                // Email notifications
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Notifications par email",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = emailEnabled,
                        onCheckedChange = onEmailChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ManagerPresenceColor,
                            checkedTrackColor = ManagerPresenceColor.copy(alpha = 0.5f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Push notifications
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Notifications push",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = pushEnabled,
                        onCheckedChange = onPushChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ManagerPresenceColor,
                            checkedTrackColor = ManagerPresenceColor.copy(alpha = 0.5f)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Important alerts
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Alertes importantes",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = alertsEnabled,
                        onCheckedChange = onAlertsChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ManagerPresenceColor,
                            checkedTrackColor = ManagerPresenceColor.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = ManagerPresenceColor
                )
            ) {
                Text("Fermer", fontSize = 16.sp)
            }
        },
        shape = RoundedCornerShape(16.dp)
    )
}