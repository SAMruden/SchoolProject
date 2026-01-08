package com.example.presenceit2day.ui.theme.Presence

import android.os.Build
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.util.Size
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.presenceit2day.Viewmodel.PresenceViewModel
import com.example.presenceit2day.Logique.PresenceRecord

@Composable
fun QrActionDialog(
    onDismiss: () -> Unit,
    onChoice: (String) -> Unit
) {
    val buttonColor = Color(0xFF058851)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Sélectionner le type") },
        text = { Text(text = "Voulez-vous enregistrer l'Entrée ou la Sortie ?") },
        confirmButton = {
            Button(
                onClick = { onChoice("Entrée") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White
                )
            ) {
                Text("Entrée")
            }
        },
        dismissButton = {
            Button(
                onClick = { onChoice("Sortie") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White
                )
            ) {
                Text("Sortie")
            }
        }
    )
}

@RequiresApi(Build.VERSION_CODES.P)
@OptIn(ExperimentalGetImage::class)
@Composable
fun QrScannerScreen(
    type: String,
    navController: NavController,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val presenceViewModel: PresenceViewModel = viewModel()

    var scanning by remember { mutableStateOf(true) }
    var showResultDialog by remember { mutableStateOf(false) }
    var resultMessage by remember { mutableStateOf("") }
    var showAlreadyScannedDialog by remember { mutableStateOf(false) }
    var alreadyScannedMessage by remember { mutableStateOf("") }

    // AJOUT: Variable pour empêcher les scans multiples
    var isProcessingScan by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    val greenColor = Color(0xFF058851)

    // Animation laser
    val infiniteTransition = rememberInfiniteTransition(label = "")
    val laserOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = ""
    )

    // Fonction pour déterminer le statut en fonction de l'heure
    fun determineStatus(scanTime: String, scanType: String): String {
        return try {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            val currentTime = sdf.parse(scanTime) ?: return "Inconnu"

            val arrivalDeadline = sdf.parse("08:45")
            val afternoonStart = sdf.parse("15:30")

            when (scanType) {
                "Entrée" -> {
                    when {
                        currentTime.before(arrivalDeadline) || currentTime == arrivalDeadline -> "Présent"
                        else -> "Retard"
                    }
                }
                "Sortie" -> {
                    when {
                        currentTime.before(afternoonStart) -> "Absent non justifié"
                        else -> "Sortie normale"
                    }
                }
                else -> "Inconnu"
            }
        } catch (e: Exception) {
            "Erreur"
        }
    }

    // Fonction pour vérifier si l'utilisateur a déjà scanné pour cette action aujourd'hui
    suspend fun checkIfAlreadyScannedToday(userId: String, scanType: String): Boolean {
        return try {
            val db = FirebaseFirestore.getInstance()
            val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

            val querySnapshot = db.collection("presence_records")
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", currentDate)
                .whereEqualTo("scanType", scanType)
                .get()
                .await()

            !querySnapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    // Fonction pour obtenir les détails du dernier scan pour cette action
    suspend fun getLastScanDetails(userId: String, scanType: String): String? {
        return try {
            val db = FirebaseFirestore.getInstance()
            val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

            val querySnapshot = db.collection("presence_records")
                .whereEqualTo("userId", userId)
                .whereEqualTo("date", currentDate)
                .whereEqualTo("scanType", scanType)
                .orderBy("timestamp")
                .get()
                .await()

            if (!querySnapshot.isEmpty) {
                val lastDocument = querySnapshot.documents.last()
                val scanTime = lastDocument.getString("scanTime") ?: ""
                val status = lastDocument.getString("status") ?: ""
                return "Déjà scanné à $scanTime (Statut: $status)"
            }
            null
        } catch (e: Exception) {
            null
        }
    }

    // Fonction pour enregistrer la présence (CORRIGÉE)
    fun handleQrCodeScan(scanType: String) {
        // AJOUT: Vérifier si un scan est déjà en cours
        if (isProcessingScan) {
            return
        }

        isProcessingScan = true

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            Toast.makeText(context, "❌ Utilisateur non connecté", Toast.LENGTH_SHORT).show()
            isProcessingScan = false
            return
        }

        coroutineScope.launch {
            try {
                // 1. VÉRIFIER D'ABORD SI DÉJÀ SCANNÉ AUJOURD'HUI
                val alreadyScanned = checkIfAlreadyScannedToday(currentUser.uid, scanType)

                if (alreadyScanned) {
                    // SI DÉJÀ SCANNÉ: Afficher avertissement
                    val lastScanDetails = getLastScanDetails(currentUser.uid, scanType)
                    scanning = false
                    isProcessingScan = false
                    alreadyScannedMessage = lastScanDetails ?: "Vous avez déjà effectué cette action aujourd'hui."
                    showAlreadyScannedDialog = true
                    return@launch
                }

                // 2. RÉCUPÉRER LES INFOS UTILISATEUR
                val db = FirebaseFirestore.getInstance()
                val userDoc = db.collection("users").document(currentUser.uid).get().await()

                val userName = if (userDoc.exists()) {
                    val firstName = userDoc.getString("firstName") ?: ""
                    val lastName = userDoc.getString("lastName") ?: ""
                    "$firstName $lastName".trim()
                } else {
                    currentUser.email?.substringBefore("@") ?: "Utilisateur"
                }

                val userRole = userDoc.getString("role") ?: "Employé"

                // 3. OBTENIR L'HEURE ET LA DATE ACTUELLES
                val currentTime = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                val timestamp = Date()

                // 4. DÉTERMINER LE STATUT
                val status = determineStatus(currentTime, scanType)

                // 5. CRÉER L'ENREGISTREMENT
                val presenceRecord = PresenceRecord(
                    id = UUID.randomUUID().toString(),
                    userId = currentUser.uid,
                    userName = userName,
                    userRole = userRole,
                    scanType = scanType,
                    status = status,
                    scanTime = currentTime,
                    date = currentDate,
                    timestamp = timestamp,
                    qrCodeValue = "IT2DAY_QR_${System.currentTimeMillis()}",
                    notes = when (status) {
                        "Retard" -> "Arrivée après 8h45"
                        "Absent non justifié" -> "Sortie avant 15h30 sans justification"
                        else -> "Scannage normal"
                    }
                )

                // 6. ENREGISTRER DANS FIREBASE
                val result = presenceViewModel.savePresenceRecord(presenceRecord)

                if (result.isSuccess) {
                    scanning = false
                    isProcessingScan = false
                    resultMessage = "✅ $scanType enregistrée à $currentTime\nStatut: $status"
                    showResultDialog = true
                } else {
                    isProcessingScan = false
                    Toast.makeText(context, "❌ Erreur d'enregistrement", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                isProcessingScan = false
                Toast.makeText(context, "❌ Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Dialog de résultat (popup succès)
    if (showResultDialog) {
        AlertDialog(
            onDismissRequest = {
                showResultDialog = false
                onBack()
            },
            title = {
                Text(
                    text = "✅ Scan Réussi",
                    color = Color(0xFF4CAF50),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Première $type enregistrée avec succès !",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4CAF50)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = resultMessage)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Heure: ${SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Text(
                        text = "Date: ${SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())}",
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE8F5E8)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "📋 Règles de scan:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Maximum 1 Entrée par jour",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = "• Maximum 1 Sortie par jour",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = "• Total: 2 scans maximum par jour",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResultDialog = false
                        navController.navigate("presence_history")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("Voir l'historique")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showResultDialog = false
                    onBack()
                }) {
                    Text("Retour à l'accueil")
                }
            }
        )
    }

    // Dialog pour informer que l'utilisateur a déjà scanné
    if (showAlreadyScannedDialog) {
        AlertDialog(
            onDismissRequest = {
                showAlreadyScannedDialog = false
                scanning = true
                isProcessingScan = false
            },
            title = {
                Text(
                    text = "⚠️ Action déjà effectuée",
                    color = Color(0xFFFF9800),
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Vous avez déjà enregistré cette action aujourd'hui.",
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = alreadyScannedMessage,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF3E0)
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "📋 Règles de scan:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE65100)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "• Maximum 1 Entrée par jour",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = "• Maximum 1 Sortie par jour",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                            Text(
                                text = "• Total: 2 scans maximum par jour",
                                fontSize = 12.sp,
                                color = Color(0xFF666666)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAlreadyScannedDialog = false
                        navController.navigate("presence_history")
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF9800)
                    )
                ) {
                    Text("Voir l'historique")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showAlreadyScannedDialog = false
                    scanning = true
                    isProcessingScan = false
                }) {
                    Text("Scanner autre chose")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // 🎥 CAMERA VIEW
        if (scanning) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    val previewView = PreviewView(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()

                        val preview = Preview.Builder().build()
                        preview.setSurfaceProvider(previewView.surfaceProvider)

                        val scanner = BarcodeScanning.getClient()

                        // CORRECTION: Utiliser un AtomicBoolean pour éviter les scans multiples
                        val isAnalyzing = java.util.concurrent.atomic.AtomicBoolean(false)

                        val analysis = ImageAnalysis.Builder()
                            .setTargetResolution(Size(1280, 720))
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                            // AJOUT: Empêcher l'analyse si déjà en cours
                            if (isAnalyzing.get()) {
                                imageProxy.close()
                                return@setAnalyzer
                            }

                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                isAnalyzing.set(true)

                                val img = InputImage.fromMediaImage(
                                    mediaImage,
                                    imageProxy.imageInfo.rotationDegrees
                                )

                                scanner.process(img)
                                    .addOnSuccessListener { barcodes ->
                                        for (barcode in barcodes) {
                                            barcode.rawValue?.let { value ->
                                                // Vérifier si c'est notre QR code spécifique
                                                if (value.startsWith("IT2DAY_PRESENCE_SYSTEM_ACTIVATION_2025")) {
                                                    // Appeler la fonction de traitement
                                                    handleQrCodeScan(type)
                                                } else {
                                                    Toast.makeText(context, "❌ QR Code invalide", Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }
                                    .addOnFailureListener { e ->
                                        // En cas d'erreur, réinitialiser
                                        isAnalyzing.set(false)
                                    }
                                    .addOnCompleteListener {
                                        // Réinitialiser après traitement
                                        isAnalyzing.set(false)
                                        imageProxy.close()
                                    }
                            } else {
                                imageProxy.close()
                            }
                        }

                        val selector = CameraSelector.DEFAULT_BACK_CAMERA

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                selector,
                                preview,
                                analysis
                            )
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }

                    }, ctx.mainExecutor)

                    previewView
                }
            )

            // CADRE SCAN + LASER
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .align(Alignment.Center)
                    .border(BorderStroke(3.dp, greenColor), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Laser animé
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .offset(y = (laserOffset * 250).dp)
                        .background(greenColor.copy(alpha = 0.8f))
                )
            }

            // Indications
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp)
                    .align(Alignment.TopCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Scanner le QR Code",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Type: $type",
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "QR Code: IT2DAY_PRESENCE_SYSTEM_ACTIVATION_2025",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "⚠️ Maximum 1 scan par action par jour",
                    color = Color(0xFFFF9800),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            // Règles d'heure
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 100.dp)
                    .align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Règles d'enregistrement:",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                when (type) {
                    "Entrée" -> {
                        Text(
                            text = "• 1 seule Entrée autorisée par jour",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "• Avant/à 8h45 → Présent",
                            color = Color(0xFF4CAF50),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "• Après 8h45 → Retard",
                            color = Color(0xFFFF9800),
                            fontSize = 12.sp
                        )
                    }
                    "Sortie" -> {
                        Text(
                            text = "• 1 seule Sortie autorisée par jour",
                            color = Color.White,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "• Avant 15h30 → Absent non justifié",
                            color = Color(0xFFF44336),
                            fontSize = 12.sp
                        )
                        Text(
                            text = "• Après 15h30 → Sortie normale",
                            color = Color(0xFF4CAF50),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Bouton Retour
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 35.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(greenColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Retour", color = Color.White)
            }
        }
    }
}