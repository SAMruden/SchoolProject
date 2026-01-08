package com.example.presenceit2day.Viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date


// --- Data Models pour Firestore ---
data class UserProfile(
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "",
    val birthDate: String = "",
    val identityType: String = "",
    val cniNumber: String? = null,
    val passportNumber: String? = null,
    val permisNumber: String? = null,
    val province: String = "",
    val commune: String = "",
    val zone: String = "",
    val colline: String = "",
    val role: String = "",
    val isActive: Boolean = true,
    val createdAt: Timestamp = Timestamp.now()
)

// Modèle simplifié pour les visites (compatible avec votre logique actuelle)
data class Visit(
    val id: String = "",
    val userId: String = "",
    val userFullName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val visitorName: String = "",
    val visitorEmail: String = "",
    val visitReason: String = "",
    val contactPerson: String = "",
    val visitDate: String = "", // Format: "dd/MM/yyyy HH:mm"
    val checkInTime: Timestamp? = Timestamp.now(),
    val checkOutTime: Timestamp? = null,
    val status: String = "ENTER", // PENDING, ENTER, EXIT, COMPLETED, CANCELLED
    val entryCode: String = "",
    val exitCode: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val hostName: String = "",
    val company: String = "",
    val notes: String = "",
    val location: String = "",
    val department: String = ""
) {
    // Fonctions d'extension
    fun getDisplayName(): String {
        return if (visitorName.isNotBlank()) visitorName else userFullName.ifEmpty { "Visiteur" }
    }

    fun getDisplayEmail(): String {
        return visitorEmail.ifEmpty { userEmail }
    }

    fun formatCheckInTime(): String {
        return checkInTime?.toDate()?.formatToString("dd/MM/yyyy HH:mm") ?: "Non spécifié"
    }

    fun getDuration(): String {
        return if (checkInTime != null && checkOutTime != null) {
            val duration = checkOutTime.toDate().time - checkInTime.toDate().time
            val hours = duration / (1000 * 60 * 60)
            val minutes = (duration % (1000 * 60 * 60)) / (1000 * 60)
            "${hours}h ${minutes}min"
        } else if (checkInTime != null) {
            "En cours"
        } else {
            "N/A"
        }
    }

    fun isActive(): Boolean = status == "ENTER"
    fun isCompleted(): Boolean = status == "EXIT" || status == "COMPLETED"
}

// Fonction utilitaire pour Date
fun Date.formatToString(format: String): String {
    return try {
        java.text.SimpleDateFormat(format, java.util.Locale.getDefault()).format(this)
    } catch (e: Exception) {
        ""
    }
}

data class PDGDetails(
    val userId: String = "",
    val nif: String = "",
    val rc: String = ""
)

data class EmployeDetails(
    val userId: String = "",
    val department: String = "",
    val position: String = "",
    val isDG: Boolean = false
)

data class StagiaireDetails(
    val userId: String = "",
    val school: String = "",
    val studyLevel: String = "",
    val internshipDuration: String = ""
)

data class VisiteurDetails(
    val userId: String = "",
    val visitReason: String = "",
    val contactPerson: String = "",
    val visitDateTime: String = ""
)

sealed class RegistrationState {
    object Idle : RegistrationState()
    object Loading : RegistrationState()
    object Success : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}

sealed class VerificationState {
    object Idle : VerificationState()
    object Loading : VerificationState()
    data class Success(
        val checkInCode: String,
        val checkOutCode: String,
        val visitorName: String,
        val visitDateTime: String
    ) : VerificationState()
    data class Error(val message: String) : VerificationState()
}

// État pour la gestion des visites
sealed class VisitState {
    object Idle : VisitState()
    object Loading : VisitState()
    data class Success(val visits: List<Visit>) : VisitState()
    data class Error(val message: String) : VisitState()
}

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore

    // États existants
    private val _registrationState = MutableStateFlow<RegistrationState>(RegistrationState.Idle)
    val registrationState: StateFlow<RegistrationState> = _registrationState.asStateFlow()

    private val _verificationState = MutableStateFlow<VerificationState>(VerificationState.Idle)
    val verificationState: StateFlow<VerificationState> = _verificationState.asStateFlow()

    // Nouveaux états pour la gestion des visites
    private val _visitState = MutableStateFlow<VisitState>(VisitState.Idle)
    val visitState: StateFlow<VisitState> = _visitState.asStateFlow()

    // États réactifs pour l'écran d'historique
    val visits = mutableStateOf<List<Visit>>(emptyList())
    val filteredVisits = mutableStateOf<List<Visit>>(emptyList())
    val isLoading = mutableStateOf(false)
    val error = mutableStateOf<String?>(null)
    val searchQuery = mutableStateOf("")
    val selectedFilter = mutableStateOf("all")

    // AJOUT: État pour la visite sélectionnée (CORRIGÉ)
    private val _selectedVisit = MutableStateFlow<Visit?>(null)
    val selectedVisit: StateFlow<Visit?> = _selectedVisit.asStateFlow()

    companion object {
        private const val TAG = "AuthViewModel"

        // CODES FIXES pour toute l'application
        private const val CHECK_IN_CODE = "ENTREE_2025"
        private const val CHECK_OUT_CODE = "SORTIE_2025"

        // Fonction pour générer un code aléatoire
        private fun generateRandomCode(length: Int = 6): String {
            val chars = "0123456789"
            return (1..length).map { chars.random() }.joinToString("")
        }
    }

    // ============ GESTION DES VISITES ============

    /**
     * Récupérer toutes les visites
     */
    fun fetchAllVisits() {
        viewModelScope.launch {
            _visitState.value = VisitState.Loading
            isLoading.value = true
            error.value = null

            try {
                val visitsSnapshot = db.collection("visits")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val visitsList = mutableListOf<Visit>()

                for (document in visitsSnapshot.documents) {
                    try {
                        val visit = Visit(
                            id = document.id,
                            userId = document.getString("userId") ?: "",
                            userFullName = document.getString("userFullName") ?: "",
                            userEmail = document.getString("userEmail") ?: "",
                            userPhone = document.getString("userPhone") ?: "",
                            visitorName = document.getString("visitorName") ?: "",
                            visitorEmail = document.getString("visitorEmail") ?: "",
                            visitReason = document.getString("visitReason") ?: "",
                            contactPerson = document.getString("contactPerson") ?: "",
                            visitDate = document.getString("visitDate") ?: "",
                            checkInTime = document.getTimestamp("checkInTime"),
                            checkOutTime = document.getTimestamp("checkOutTime"),
                            status = document.getString("status") ?: "ENTER",
                            entryCode = document.getString("entryCode") ?: "",
                            exitCode = document.getString("exitCode") ?: "",
                            createdAt = document.getTimestamp("createdAt") ?: Timestamp.now(),
                            hostName = document.getString("hostName") ?: "",
                            company = document.getString("company") ?: "",
                            notes = document.getString("notes") ?: "",
                            location = document.getString("location") ?: "",
                            department = document.getString("department") ?: ""
                        )
                        visitsList.add(visit)
                    } catch (e: Exception) {
                        Log.e(TAG, "Erreur parsing document ${document.id}: ${e.message}")
                    }
                }

                visits.value = visitsList
                filteredVisits.value = visitsList
                _visitState.value = VisitState.Success(visitsList)

            } catch (e: Exception) {
                val errorMsg = "Erreur lors du chargement: ${e.message}"
                error.value = errorMsg
                _visitState.value = VisitState.Error(errorMsg)
                Log.e(TAG, errorMsg, e)
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Rechercher des visites
     */
    fun searchVisits(query: String) {
        searchQuery.value = query
        applyFilters()
    }

    /**
     * Appliquer les filtres
     */
    private fun applyFilters() {
        var filtered = visits.value

        // Appliquer la recherche
        if (searchQuery.value.isNotBlank()) {
            filtered = filtered.filter { visit ->
                visit.getDisplayName().contains(searchQuery.value, ignoreCase = true) ||
                        visit.getDisplayEmail().contains(searchQuery.value, ignoreCase = true) ||
                        visit.visitReason.contains(searchQuery.value, ignoreCase = true) ||
                        visit.contactPerson.contains(searchQuery.value, ignoreCase = true) ||
                        visit.userPhone.contains(searchQuery.value, ignoreCase = true)
            }
        }

        // Appliquer le filtre de statut
        filtered = when (selectedFilter.value) {
            "active" -> filtered.filter { it.status == "ENTER" }
            "completed" -> filtered.filter { it.status == "COMPLETED" }
            "cancelled" -> filtered.filter { it.status == "CANCELLED" }
            "enter" -> filtered.filter { it.status == "ENTER" }
            "exit" -> filtered.filter { it.status == "EXIT" }
            "pending" -> filtered.filter { it.status == "PENDING" }
            else -> filtered
        }

        filteredVisits.value = filtered
    }

    /**
     * Filtrer par statut
     */
    fun filterByStatus(status: String) {
        selectedFilter.value = status
        applyFilters()
    }

    /**
     * Récupérer une visite par ID (CORRIGÉ avec meilleure gestion d'erreurs)
     */
    suspend fun fetchVisitById(visitId: String): Visit? {
        return try {
            if (visitId.isBlank()) {
                Log.e(TAG, "ID de visite vide")
                return null
            }

            val document = db.collection("visits").document(visitId).get().await()
            if (document.exists()) {
                Visit(
                    id = document.id,
                    userId = document.getString("userId") ?: "",
                    userFullName = document.getString("userFullName") ?: "",
                    userEmail = document.getString("userEmail") ?: "",
                    userPhone = document.getString("userPhone") ?: "",
                    visitorName = document.getString("visitorName") ?: "",
                    visitorEmail = document.getString("visitorEmail") ?: "",
                    visitReason = document.getString("visitReason") ?: "",
                    contactPerson = document.getString("contactPerson") ?: "",
                    visitDate = document.getString("visitDate") ?: "",
                    checkInTime = document.getTimestamp("checkInTime"),
                    checkOutTime = document.getTimestamp("checkOutTime"),
                    status = document.getString("status") ?: "ENTER",
                    entryCode = document.getString("entryCode") ?: "",
                    exitCode = document.getString("exitCode") ?: "",
                    createdAt = document.getTimestamp("createdAt") ?: Timestamp.now(),
                    hostName = document.getString("hostName") ?: "",
                    company = document.getString("company") ?: "",
                    notes = document.getString("notes") ?: "",
                    location = document.getString("location") ?: "",
                    department = document.getString("department") ?: ""
                )
            } else {
                Log.e(TAG, "Document non trouvé pour ID: $visitId")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Erreur fetchVisitById: ${e.message}", e)
            error.value = "Erreur: ${e.localizedMessage ?: "Erreur inconnue"}"
            null
        }
    }

    /**
     * Fonction pour récupérer les détails d'une visite (CORRIGÉ)
     */
    fun fetchVisitDetails(visitId: String) {
        viewModelScope.launch {
            try {
                if (visitId.isBlank()) {
                    error.value = "ID de visite invalide"
                    return@launch
                }

                Log.d(TAG, "fetchVisitDetails appelé avec ID: $visitId")

                val document = db.collection("visits").document(visitId).get().await()

                if (document.exists()) {
                    Log.d(TAG, "Document trouvé pour ID: $visitId")

                    val visit = try {
                        Visit(
                            id = document.id,
                            userId = document.getString("userId") ?: "",
                            userFullName = document.getString("userFullName") ?: "",
                            userEmail = document.getString("userEmail") ?: "",
                            userPhone = document.getString("userPhone") ?: "",
                            visitorName = document.getString("visitorName") ?: "",
                            visitorEmail = document.getString("visitorEmail") ?: "",
                            visitReason = document.getString("visitReason") ?: "",
                            contactPerson = document.getString("contactPerson") ?: "",
                            visitDate = document.getString("visitDate") ?: "",
                            checkInTime = document.getTimestamp("checkInTime"),
                            checkOutTime = document.getTimestamp("checkOutTime"),
                            status = document.getString("status") ?: "ENTER",
                            entryCode = document.getString("entryCode") ?: "",
                            exitCode = document.getString("exitCode") ?: "",
                            createdAt = document.getTimestamp("createdAt") ?: Timestamp.now(),
                            hostName = document.getString("hostName") ?: "",
                            company = document.getString("company") ?: "",
                            notes = document.getString("notes") ?: "",
                            location = document.getString("location") ?: "",
                            department = document.getString("department") ?: ""
                        )
                    } catch (e: Exception) {
                        Log.e(TAG, "Erreur parsing document: ${e.message}", e)
                        null
                    }

                    if (visit != null) {
                        _selectedVisit.value = visit
                        error.value = null
                        Log.d(TAG, "Visit chargée avec succès: ${visit.id}")
                    } else {
                        error.value = "Erreur de parsing des données"
                    }
                } else {
                    error.value = "Visite non trouvée"
                    _selectedVisit.value = null
                    Log.e(TAG, "Document non trouvé pour ID: $visitId")
                }
            } catch (e: Exception) {
                error.value = "Erreur lors du chargement: ${e.localizedMessage}"
                _selectedVisit.value = null
                Log.e(TAG, "Erreur fetchVisitDetails: ${e.message}", e)
            }
        }
    }

    /**
     * Créer une nouvelle visite
     */
    fun createVisit(
        userId: String,
        visitorName: String,
        visitorEmail: String,
        visitReason: String,
        contactPerson: String,
        visitDate: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                // Récupérer les infos utilisateur
                val userDoc = db.collection("users").document(userId).get().await()
                if (!userDoc.exists()) {
                    onError("Utilisateur non trouvé")
                    return@launch
                }

                val userFullName = "${userDoc.getString("firstName") ?: ""} ${userDoc.getString("lastName") ?: ""}"
                val userPhone = userDoc.getString("phone") ?: ""
                val userEmail = userDoc.getString("email") ?: ""

                // Générer les codes
                val entryCode = generateRandomCode()
                val exitCode = generateRandomCode()
                val visitId = db.collection("visits").document().id

                val visitData = hashMapOf<String, Any>(
                    "id" to visitId,
                    "userId" to userId,
                    "userFullName" to userFullName.trim(),
                    "userEmail" to userEmail,
                    "userPhone" to userPhone,
                    "visitorName" to visitorName,
                    "visitorEmail" to visitorEmail,
                    "visitReason" to visitReason,
                    "contactPerson" to contactPerson,
                    "visitDate" to visitDate,
                    "checkInTime" to Timestamp.now(),
                    "status" to "ENTER",
                    "entryCode" to entryCode,
                    "exitCode" to exitCode,
                    "createdAt" to Timestamp.now(),
                    "updatedAt" to Timestamp.now()
                )

                db.collection("visits").document(visitId).set(visitData).await()

                // Incrémenter le compteur de visites
                db.collection("users").document(userId).update("visitCount", FieldValue.increment(1)).await()

                fetchAllVisits() // Rafraîchir la liste
                onSuccess(visitId)

            } catch (e: Exception) {
                onError("Erreur lors de la création: ${e.message}")
                Log.e(TAG, "Erreur création visite", e)
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Mettre à jour une visite
     */
    fun updateVisit(
        visitId: String,
        updates: Map<String, Any>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val updateData = HashMap<String, Any?>()
                updateData.putAll(updates)
                updateData["updatedAt"] = Timestamp.now()

                db.collection("visits").document(visitId).update(updateData).await()
                fetchAllVisits()
                onSuccess()

            } catch (e: Exception) {
                onError("Erreur lors de la mise à jour: ${e.message}")
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Enregistrer l'entrée (Check-in)
     */
    fun checkInVisitor(
        visitId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val updateData = HashMap<String, Any?>(
                    mapOf(
                        "status" to "ENTER",
                        "checkInTime" to Timestamp.now(),
                        "updatedAt" to Timestamp.now()
                    )
                )

                db.collection("visits").document(visitId).update(updateData).await()
                fetchAllVisits()
                onSuccess()

            } catch (e: Exception) {
                onError("Erreur lors de l'entrée: ${e.message}")
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Enregistrer la sortie (Check-out)
     */
    fun checkOutVisitor(
        visitId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val updateData = HashMap<String, Any?>(
                    mapOf(
                        "status" to "EXIT",
                        "checkOutTime" to Timestamp.now(),
                        "updatedAt" to Timestamp.now()
                    )
                )

                db.collection("visits").document(visitId).update(updateData).await()
                fetchAllVisits()
                onSuccess()

            } catch (e: Exception) {
                onError("Erreur lors de la sortie: ${e.message}")
            } finally {
                isLoading.value = false
            }
        }
    }

    /**
     * Obtenir les statistiques
     */
    fun getVisitStatistics(): Map<String, Int> {
        return mapOf(
            "total" to visits.value.size,
            "pending" to visits.value.count { it.status == "PENDING" },
            "enter" to visits.value.count { it.status == "ENTER" },
            "exit" to visits.value.count { it.status == "EXIT" },
            "completed" to visits.value.count { it.status == "COMPLETED" },
            "cancelled" to visits.value.count { it.status == "CANCELLED" }
        )
    }

    /**
     * Réinitialiser les filtres
     */
    fun resetFilters() {
        searchQuery.value = ""
        selectedFilter.value = "all"
        applyFilters()
    }

    // ============ FONCTIONS EXISTANTES (MAINTENUES) ============

    /**
     * Vérifie un visiteur existant
     */
    fun verifyVisitor(
        email: String,
        password: String,
        visitReason: String,
        contactPerson: String,
        visitDateTime: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        _verificationState.value = VerificationState.Loading

        viewModelScope.launch {
            try {
                Log.d(TAG, "Vérification du visiteur: $email")

                // 1. Vérifier les identifiants avec Firebase Auth
                val authResult = auth.signInWithEmailAndPassword(email, password).await()
                val user = authResult.user

                if (user != null) {
                    val userId = user.uid

                    // 2. Vérifier si c'est bien un visiteur dans Firestore
                    val userDoc = db.collection("users").document(userId).get().await()

                    if (userDoc.exists()) {
                        val role = userDoc.getString("role") ?: ""
                        val firstName = userDoc.getString("firstName") ?: ""
                        val lastName = userDoc.getString("lastName") ?: ""

                        if (role != "Visiteur") {
                            onError("Ce compte n'est pas un compte visiteur")
                            return@launch
                        }

                        // 3. Vérifier si le compte est actif
                        val isActive = userDoc.getBoolean("isActive") ?: true
                        if (!isActive) {
                            onError("Compte visiteur désactivé")
                            return@launch
                        }

                        // 4. Créer la visite avec le nouveau système
                        createVisit(
                            userId = userId,
                            visitorName = "$firstName $lastName",
                            visitorEmail = email,
                            visitReason = visitReason,
                            contactPerson = contactPerson,
                            visitDate = visitDateTime,
                            onSuccess = { visitId ->
                                // 5. Succès
                                _verificationState.value = VerificationState.Success(
                                    checkInCode = CHECK_IN_CODE,
                                    checkOutCode = CHECK_OUT_CODE,
                                    visitorName = "$firstName $lastName",
                                    visitDateTime = visitDateTime
                                )
                                onSuccess()
                                Log.d(TAG, "✅ Vérification réussie pour: $firstName $lastName, visite ID: $visitId")
                            },
                            onError = { errorMsg ->
                                _verificationState.value = VerificationState.Error(errorMsg)
                                onError(errorMsg)
                            }
                        )

                    } else {
                        val errorMsg = "Profil visiteur non trouvé dans la base de données"
                        _verificationState.value = VerificationState.Error(errorMsg)
                        onError(errorMsg)
                    }

                } else {
                    val errorMsg = "Échec de l'authentification"
                    _verificationState.value = VerificationState.Error(errorMsg)
                    onError(errorMsg)
                }

            } catch (e: Exception) {
                Log.e(TAG, "Erreur lors de la vérification: ${e.message}", e)

                val errorMessage = when (e) {
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                        "Email ou mot de passe incorrect"
                    is com.google.firebase.auth.FirebaseAuthInvalidUserException ->
                        "Aucun compte visiteur trouvé avec cet email"
                    is com.google.firebase.FirebaseNetworkException ->
                        "Erreur réseau. Vérifiez votre connexion"
                    else -> "Erreur lors de la vérification: ${e.message}"
                }

                _verificationState.value = VerificationState.Error(errorMessage)
                onError(errorMessage)
            }
        }
    }

    /**
     * Fonction de vérification simplifiée (pour compatibilité)
     */
    fun verifyVisitorSimple(
        email: String,
        password: String,
        visitReason: String,
        contactPerson: String,
        visitDateTime: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        verifyVisitor(email, password, visitReason, contactPerson, visitDateTime, onSuccess, onError)
    }

    /**
     * Réinitialise l'état de vérification
     */
    fun resetVerificationState() {
        _verificationState.value = VerificationState.Idle
    }

    /**
     * Enregistre un nouvel utilisateur
     */
    fun registerUser(
        firstName: String,
        lastName: String,
        email: String,
        phone: String,
        gender: String,
        birthDate: String,
        password: String,
        identityType: String,
        passportNumber: String?,
        cniNumber: String?,
        permisNumber: String?,
        province: String,
        commune: String,
        zone: String,
        colline: String,
        role: String,
        nif: String? = null,
        rc: String? = null,
        department: String? = null,
        position: String? = null,
        isDG: Boolean? = null,
        school: String? = null,
        studyLevel: String? = null,
        internshipDuration: String? = null,
        visitReason: String? = null,
        contactPerson: String? = null,
        visitDateTime: String? = null
    ) {
        _registrationState.value = RegistrationState.Loading

        viewModelScope.launch {
            try {
                // 1. Authentification Firebase
                val authResult = auth.createUserWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user

                if (firebaseUser != null) {
                    val userId = firebaseUser.uid

                    // 2. Création du profil utilisateur
                    val userProfile = mutableMapOf<String, Any>(
                        "userId" to userId,
                        "firstName" to firstName,
                        "lastName" to lastName,
                        "email" to email,
                        "phone" to phone,
                        "gender" to gender,
                        "birthDate" to birthDate,
                        "identityType" to identityType,
                        "province" to province,
                        "commune" to commune,
                        "zone" to zone,
                        "colline" to colline,
                        "role" to role,
                        "createdAt" to Timestamp.now(),
                        "isActive" to true,
                        "visitCount" to if (role == "Visiteur") 0 else 0
                    )

                    // Ajout des champs d'identité
                    when (identityType) {
                        "CNI" -> cniNumber?.let { userProfile["cniNumber"] = it }
                        "PASSEPORT" -> passportNumber?.let { userProfile["passportNumber"] = it }
                        "PERMIS" -> permisNumber?.let { userProfile["permisNumber"] = it }
                    }

                    // 3. Sauvegarde du profil
                    db.collection("users").document(userId).set(userProfile).await()

                    // 4. Sauvegarde des détails spécifiques au rôle
                    when (role) {
                        "PDG" -> {
                            if (nif != null && rc != null) {
                                val pdgDetails = mapOf<String, Any>(
                                    "userId" to userId,
                                    "nif" to nif,
                                    "rc" to rc,
                                    "createdAt" to Timestamp.now()
                                )
                                db.collection("users").document(userId)
                                    .collection("roles").document("pdg")
                                    .set(pdgDetails).await()
                            }
                        }
                        "Employe" -> {
                            if (department != null && position != null) {
                                val isDGValue = isDG ?: false
                                val employeDetails = mapOf<String, Any>(
                                    "userId" to userId,
                                    "department" to department,
                                    "position" to position,
                                    "isDG" to isDGValue,
                                    "createdAt" to Timestamp.now()
                                )
                                db.collection("users").document(userId)
                                    .collection("roles").document("employe")
                                    .set(employeDetails).await()
                            }
                        }
                        "Stagiaire" -> {
                            if (school != null && studyLevel != null && internshipDuration != null) {
                                val stagiaireDetails = mapOf<String, Any>(
                                    "userId" to userId,
                                    "school" to school,
                                    "studyLevel" to studyLevel,
                                    "internshipDuration" to internshipDuration,
                                    "createdAt" to Timestamp.now()
                                )
                                db.collection("users").document(userId)
                                    .collection("roles").document("stagiaire")
                                    .set(stagiaireDetails).await()
                            }
                        }
                        "Visiteur" -> {
                            // Pour les visiteurs, on ne crée pas de sous-collection ici
                            // La visite sera créée lors de la vérification
                        }
                    }

                    _registrationState.value = RegistrationState.Success

                } else {
                    _registrationState.value = RegistrationState.Error("Échec de l'authentification")
                }

            } catch (e: Exception) {
                Log.e(TAG, "Exception lors de l'enregistrement", e)

                val errorMessage = when {
                    e is com.google.firebase.auth.FirebaseAuthWeakPasswordException ->
                        "Mot de passe trop faible. Minimum 6 caractères."
                    e is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                        "Email invalide."
                    e is com.google.firebase.auth.FirebaseAuthUserCollisionException ->
                        "Cet email est déjà utilisé."
                    else -> "Erreur d'enregistrement: ${e.message ?: "Erreur inconnue"}"
                }

                _registrationState.value = RegistrationState.Error(errorMessage)
            }
        }
    }

    // ============ AUTRES FONCTIONS UTILES ============

    /**
     * Récupère l'historique des visites d'un utilisateur
     */
    fun getVisitHistory(userId: String, onResult: (List<Visit>) -> Unit) {
        viewModelScope.launch {
            try {
                val querySnapshot = db.collection("visits")
                    .whereEqualTo("userId", userId)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .limit(50)
                    .get()
                    .await()

                val visitsList = querySnapshot.documents.mapNotNull { doc ->
                    try {
                        Visit(
                            id = doc.id,
                            userId = doc.getString("userId") ?: "",
                            userFullName = doc.getString("userFullName") ?: "",
                            userEmail = doc.getString("userEmail") ?: "",
                            userPhone = doc.getString("userPhone") ?: "",
                            visitorName = doc.getString("visitorName") ?: "",
                            visitorEmail = doc.getString("visitorEmail") ?: "",
                            visitReason = doc.getString("visitReason") ?: "",
                            contactPerson = doc.getString("contactPerson") ?: "",
                            visitDate = doc.getString("visitDate") ?: "",
                            checkInTime = doc.getTimestamp("checkInTime"),
                            checkOutTime = doc.getTimestamp("checkOutTime"),
                            status = doc.getString("status") ?: "ENTER",
                            entryCode = doc.getString("entryCode") ?: "",
                            exitCode = doc.getString("exitCode") ?: "",
                            createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                            hostName = doc.getString("hostName") ?: "",
                            company = doc.getString("company") ?: "",
                            notes = doc.getString("notes") ?: "",
                            location = doc.getString("location") ?: "",
                            department = doc.getString("department") ?: ""
                        )
                    } catch (e: Exception) {
                        null
                    }
                }

                onResult(visitsList)

            } catch (e: Exception) {
                Log.e(TAG, "Erreur lors de la récupération de l'historique", e)
                onResult(emptyList())
            }
        }
    }

    /**
     * Fonction de login
     */
    fun loginUser(
        email: String,
        password: String,
        onSuccess: (role: String, userId: String) -> Unit,
        onError: (message: String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val authResult = auth.signInWithEmailAndPassword(email, password).await()
                val user = authResult.user

                if (user != null) {8
                    val userId = user.uid
                    val userDoc = db.collection("users").document(userId).get().await()

                    if (userDoc.exists()) {
                        val role = userDoc.getString("role") ?: "Utilisateur"
                        val isActive = userDoc.getBoolean("isActive") ?: true

                        if (!isActive) {
                            onError("Compte désactivé")
                            return@launch
                        }

                        onSuccess(role, userId)

                    } else {
                        onError("Profil utilisateur non trouvé")
                    }

                } else {
                    onError("Échec de l'authentification")
                }

            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is com.google.firebase.auth.FirebaseAuthInvalidCredentialsException ->
                        "Email ou mot de passe incorrect"
                    is com.google.firebase.auth.FirebaseAuthInvalidUserException ->
                        "Aucun compte trouvé avec cet email"
                    else -> "Erreur de connexion: ${e.message}"
                }
                onError(errorMessage)
            }
        }
    }

    /**
     * Déconnexion
     */
    fun logout() {
        auth.signOut()
        Log.d(TAG, "Utilisateur déconnecté")
    }

    /**
     * Réinitialise l'état d'enregistrement
     */
    fun resetRegistrationState() {
        _registrationState.value = RegistrationState.Idle
    }

    /**
     * Réinitialise l'état de la visite sélectionnée
     */
    fun resetSelectedVisit() {
        _selectedVisit.value = null
    }

    //================POUR LA MODIFICATION=====================

    // Fonction pour modifier un utilisateur
    fun updateUser(
        userId: String,
        updates: Map<String, Any>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(userId)
            .update(updates)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError("Erreur lors de la mise à jour: ${e.message}")
            }
    }

    // Fonction pour activer/désactiver un utilisateur
    fun toggleUserStatus(
        userId: String,
        currentStatus: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val updates = mapOf(
            "isActive" to !currentStatus,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        updateUser(userId, updates, onSuccess, onError)
    }
}