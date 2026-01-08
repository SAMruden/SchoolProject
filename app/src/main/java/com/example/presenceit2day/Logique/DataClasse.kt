package com.example.presenceit2day.Logique

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

import com.google.firebase.Timestamp

// ==============================================================================================
// ## DATA CLASSES
// ==============================================================================================

// Pour la réponse des provinces
data class ProvinceResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Province>
)

data class Province(
    val id: Int,
    val nom: String,
    val communes: List<Commune>
)

data class Commune(
    val id: Int,
    val nom: String,
    val province_id: Int,
    val zones: List<Zone>
)

data class Zone(
    val id: Int,
    val nom: String,
    val commune_id: Int,
    val collines: List<Colline>
)

data class Colline(
    val id: Int,
    val nom: String,
    val zone_id: Int
)

// Requête pour créer un compte
data class AccountRequest(
    val email: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val password: String,
    val gender: String,
    val birthDate: String,
    val identityType: String,
    val passportNumber: String? = null,
    val cniNumber: String? = null,
    val permisNumber: String? = null,
    val provinceId: Int? = null,
    val communeId: Int? = null,
    val zoneId: Int? = null,
    val collineId: Int? = null,
    val provinceLoc: Int? = null,
    val communeLoc: Int? = null,
    val zoneLoc: Int? = null,
    val collineLoc: Int? = null,
    val nif: String? = null,
    val rc: String? = null,
    val department: String? = null,
    val position: String? = null,
    val school: String? = null,
    val studyLevel: String? = null,
    val internshipDuration: String? = null,
    val visitReason: String? = null,
    val contactPerson: String? = null,
    val visitDate: String? = null,
    val userType: String // PDG, Employe, Stagiaire, Visiteur
)

// Réponse de l'API pour création de compte
data class AccountResponse(
    val id: Int,
    val email: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val gender: String,
    val birthDate: String,
    val identityType: String,
    val userType: String,
    val isActive: Boolean,
    val createdAt: String
)

// Erreurs de validation
data class ValidationErrorAccount(
    val email: List<String>? = null,
    val firstName: List<String>? = null,
    val lastName: List<String>? = null,
    val phone: List<String>? = null,
    val password: List<String>? = null,
    val gender: List<String>? = null,
    val birthDate: List<String>? = null,
    val identityType: List<String>? = null,
    val passportNumber: List<String>? = null,
    val cniNumber: List<String>? = null,
    val permisNumber: List<String>? = null,
    val province: List<String>? = null,
    val commune: List<String>? = null,
    val zone: List<String>? = null,
    val colline: List<String>? = null,
    val nif: List<String>? = null,
    val rc: List<String>? = null,
    val department: List<String>? = null,
    val position: List<String>? = null,
    val school: List<String>? = null,
    val studyLevel: List<String>? = null,
    val internshipDuration: List<String>? = null,
    val visitReason: List<String>? = null,
    val contactPerson: List<String>? = null,
    val visitDate: List<String>? = null,
    val general: List<String>? = null
)

// ==============================================================================================
// ## VIEWMODEL
// ==============================================================================================
class AccountCreationViewModel : ViewModel() {

    // === ÉTATS DU FORMULAIRE ===
    var email = mutableStateOf("")
    var firstName = mutableStateOf("")
    var lastName = mutableStateOf("")
    var phone = mutableStateOf("")
    var password = mutableStateOf("")
    var gender = mutableStateOf("")
    var birthDate = mutableStateOf("")
    var identityType = mutableStateOf("")
    var passportNumber = mutableStateOf("")
    var cniNumber = mutableStateOf("")
    var permisNumber = mutableStateOf("")
    var provinceName = mutableStateOf("")
    var communeName = mutableStateOf("")
    var zoneName = mutableStateOf("")
    var collineName = mutableStateOf("")
    var provinceId = mutableStateOf(0)
    var communeId = mutableStateOf(0)
    var zoneId = mutableStateOf(0)
    var collineId = mutableStateOf(0)

    // Champs spécifiques PDG
    var nif = mutableStateOf("")
    var rc = mutableStateOf("")

    // Champs spécifiques Employé
    var department = mutableStateOf("")
    var position = mutableStateOf("")
    var roleType = mutableStateOf("Employe") // "Employe" ou "DG"

    // Champs spécifiques Stagiaire
    var school = mutableStateOf("")
    var studyLevel = mutableStateOf("")
    var internshipDuration = mutableStateOf("")

    // Champs spécifiques Visiteur
    var visitReason = mutableStateOf("")
    var contactPerson = mutableStateOf("")
    var visitDate = mutableStateOf("")

    // === ÉTATS DE L'APPLICATION ===
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _validationErrors = MutableStateFlow<ValidationErrorAccount?>(null)
    val validationErrors: StateFlow<ValidationErrorAccount?> = _validationErrors.asStateFlow()

    private val _provinces = MutableStateFlow<List<Province>>(emptyList())
    val provinces: StateFlow<List<Province>> = _provinces.asStateFlow()

    private val _isAccountCreated = MutableStateFlow(false)
    val isAccountCreated: StateFlow<Boolean> = _isAccountCreated.asStateFlow()

    // === MÉTHODES ===

    // Charger les provinces depuis l'API
    fun loadProvinces() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // TODO: Implémenter l'appel API
                // val response = RetrofitInstance.api.getProvinces()
                // if (response.isSuccessful) {
                //     _provinces.value = response.body()?.results ?: emptyList()
                // } else {
                //     _errorMessage.value = "Erreur de chargement des provinces"
                // }

                // Données de test pour le Burundi
                val testProvinces = listOf(
                    Province(
                        id = 1,
                        nom = "Bujumbura Mairie",
                        communes = listOf(
                            Commune(
                                id = 101,
                                nom = "Muha",
                                province_id = 1,
                                zones = listOf(
                                    Zone(
                                        id = 1001,
                                        nom = "Zone Industrielle",
                                        commune_id = 101,
                                        collines = listOf(
                                            Colline(id = 10001, nom = "Kinindo", zone_id = 1001),
                                            Colline(id = 10002, nom = "Kigobe", zone_id = 1001)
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
                                id = 201,
                                nom = "Isale",
                                province_id = 2,
                                zones = listOf(
                                    Zone(
                                        id = 2001,
                                        nom = "Centre",
                                        commune_id = 201,
                                        collines = listOf(
                                            Colline(id = 20001, nom = "Gatumba", zone_id = 2001),
                                            Colline(id = 20002, nom = "Kabezi", zone_id = 2001)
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
                                id = 301,
                                nom = "Gitega",
                                province_id = 3,
                                zones = listOf(
                                    Zone(
                                        id = 3001,
                                        nom = "Centre Ville",
                                        commune_id = 301,
                                        collines = listOf(
                                            Colline(id = 30001, nom = "Nyamugari", zone_id = 3001),
                                            Colline(id = 30002, nom = "Kanyinya", zone_id = 3001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 4,
                        nom = "Ngozi",
                        communes = listOf(
                            Commune(
                                id = 401,
                                nom = "Ngozi",
                                province_id = 4,
                                zones = listOf(
                                    Zone(
                                        id = 4001,
                                        nom = "Centre",
                                        commune_id = 401,
                                        collines = listOf(
                                            Colline(id = 40001, nom = "Muhanga", zone_id = 4001),
                                            Colline(id = 40002, nom = "Ruhororo", zone_id = 4001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 5,
                        nom = "Kirundo",
                        communes = listOf(
                            Commune(
                                id = 501,
                                nom = "Kirundo",
                                province_id = 5,
                                zones = listOf(
                                    Zone(
                                        id = 5001,
                                        nom = "Centre",
                                        commune_id = 501,
                                        collines = listOf(
                                            Colline(id = 50001, nom = "Gashoho", zone_id = 5001),
                                            Colline(id = 50002, nom = "Busoni", zone_id = 5001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 6,
                        nom = "Muyinga",
                        communes = listOf(
                            Commune(
                                id = 601,
                                nom = "Muyinga",
                                province_id = 6,
                                zones = listOf(
                                    Zone(
                                        id = 6001,
                                        nom = "Centre",
                                        commune_id = 601,
                                        collines = listOf(
                                            Colline(id = 60001, nom = "Gashoho", zone_id = 6001),
                                            Colline(id = 60002, nom = "Buhinyuza", zone_id = 6001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 7,
                        nom = "Ruyigi",
                        communes = listOf(
                            Commune(
                                id = 701,
                                nom = "Ruyigi",
                                province_id = 7,
                                zones = listOf(
                                    Zone(
                                        id = 7001,
                                        nom = "Centre",
                                        commune_id = 701,
                                        collines = listOf(
                                            Colline(id = 70001, nom = "Kinyinya", zone_id = 7001),
                                            Colline(id = 70002, nom = "Gisuru", zone_id = 7001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 8,
                        nom = "Bururi",
                        communes = listOf(
                            Commune(
                                id = 801,
                                nom = "Bururi",
                                province_id = 8,
                                zones = listOf(
                                    Zone(
                                        id = 8001,
                                        nom = "Centre",
                                        commune_id = 801,
                                        collines = listOf(
                                            Colline(id = 80001, nom = "Matana", zone_id = 8001),
                                            Colline(id = 80002, nom = "Rumonge", zone_id = 8001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 9,
                        nom = "Makamba",
                        communes = listOf(
                            Commune(
                                id = 901,
                                nom = "Makamba",
                                province_id = 9,
                                zones = listOf(
                                    Zone(
                                        id = 9001,
                                        nom = "Centre",
                                        commune_id = 901,
                                        collines = listOf(
                                            Colline(id = 90001, nom = "Nyanza-Lac", zone_id = 9001),
                                            Colline(id = 90002, nom = "Vugizo", zone_id = 9001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 10,
                        nom = "Rutana",
                        communes = listOf(
                            Commune(
                                id = 1001,
                                nom = "Rutana",
                                province_id = 10,
                                zones = listOf(
                                    Zone(
                                        id = 10001,
                                        nom = "Centre",
                                        commune_id = 1001,
                                        collines = listOf(
                                            Colline(id = 100001, nom = "Musongati", zone_id = 10001),
                                            Colline(id = 100002, nom = "Giharo", zone_id = 10001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 11,
                        nom = "Cibitoke",
                        communes = listOf(
                            Commune(
                                id = 1101,
                                nom = "Cibitoke",
                                province_id = 11,
                                zones = listOf(
                                    Zone(
                                        id = 11001,
                                        nom = "Centre",
                                        commune_id = 1101,
                                        collines = listOf(
                                            Colline(id = 110001, nom = "Rugombo", zone_id = 11001),
                                            Colline(id = 110002, nom = "Mugina", zone_id = 11001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 12,
                        nom = "Karuzi",
                        communes = listOf(
                            Commune(
                                id = 1201,
                                nom = "Karuzi",
                                province_id = 12,
                                zones = listOf(
                                    Zone(
                                        id = 12001,
                                        nom = "Centre",
                                        commune_id = 1201,
                                        collines = listOf(
                                            Colline(id = 120001, nom = "Gihogazi", zone_id = 12001),
                                            Colline(id = 120002, nom = "Bugenyuzi", zone_id = 12001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 13,
                        nom = "Kayanza",
                        communes = listOf(
                            Commune(
                                id = 1301,
                                nom = "Kayanza",
                                province_id = 13,
                                zones = listOf(
                                    Zone(
                                        id = 13001,
                                        nom = "Centre",
                                        commune_id = 1301,
                                        collines = listOf(
                                            Colline(id = 130001, nom = "Matongo", zone_id = 13001),
                                            Colline(id = 130002, nom = "Muruta", zone_id = 13001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 14,
                        nom = "Muramvya",
                        communes = listOf(
                            Commune(
                                id = 1401,
                                nom = "Muramvya",
                                province_id = 14,
                                zones = listOf(
                                    Zone(
                                        id = 14001,
                                        nom = "Centre",
                                        commune_id = 1401,
                                        collines = listOf(
                                            Colline(id = 140001, nom = "Mubimbi", zone_id = 14001),
                                            Colline(id = 140002, nom = "Kiganda", zone_id = 14001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 15,
                        nom = "Mwaro",
                        communes = listOf(
                            Commune(
                                id = 1501,
                                nom = "Mwaro",
                                province_id = 15,
                                zones = listOf(
                                    Zone(
                                        id = 15001,
                                        nom = "Centre",
                                        commune_id = 1501,
                                        collines = listOf(
                                            Colline(id = 150001, nom = "Rusaka", zone_id = 15001),
                                            Colline(id = 150002, nom = "Nyabihanga", zone_id = 15001)
                                        )
                                    )
                                )
                            )
                        )
                    ),
                    Province(
                        id = 16,
                        nom = "Rumonge",
                        communes = listOf(
                            Commune(
                                id = 1601,
                                nom = "Rumonge",
                                province_id = 16,
                                zones = listOf(
                                    Zone(
                                        id = 16001,
                                        nom = "Centre",
                                        commune_id = 1601,
                                        collines = listOf(
                                            Colline(id = 160001, nom = "Buyengero", zone_id = 16001),
                                            Colline(id = 160002, nom = "Muhuta", zone_id = 16001)
                                        )
                                    )
                                )
                            )
                        )
                    )
                )

                _provinces.value = testProvinces

            } catch (e: Exception) {
                _errorMessage.value = "Erreur de connexion: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Valider les champs communs
    fun validateCommonFields(): Boolean {
        val errors = mutableMapOf<String, String>()

        if (email.value.isEmpty()) errors["email"] = "L'email est requis"
        else if (!email.value.contains("@")) errors["email"] = "Email invalide"

        if (firstName.value.isEmpty()) errors["firstName"] = "Le prénom est requis"
        if (lastName.value.isEmpty()) errors["lastName"] = "Le nom est requis"

        if (phone.value.isEmpty()) errors["phone"] = "Le téléphone est requis"
        else if (phone.value.length < 8) errors["phone"] = "Numéro de téléphone invalide"

        if (password.value.isEmpty()) errors["password"] = "Le mot de passe est requis"
        else if (password.value.length < 6) errors["password"] = "Le mot de passe doit avoir au moins 6 caractères"

        if (gender.value.isEmpty()) errors["gender"] = "Le genre est requis"
        if (birthDate.value.isEmpty()) errors["birthDate"] = "La date de naissance est requise"
        if (identityType.value.isEmpty()) errors["identityType"] = "Le type d'identité est requis"

        // Validation selon le type d'identité
        when (identityType.value) {
            "Passeport" -> {
                if (passportNumber.value.isEmpty()) errors["passportNumber"] = "Le numéro de passeport est requis"
            }
            "CNI" -> {
                if (cniNumber.value.isEmpty()) errors["cniNumber"] = "Le numéro CNI est requis"
            }
            "Permis" -> {
                if (permisNumber.value.isEmpty()) errors["permisNumber"] = "Le numéro de permis est requis"
            }
        }

        // Validation de la localisation
        if (provinceName.value.isEmpty()) errors["province"] = "La province est requise"
        if (communeName.value.isEmpty()) errors["commune"] = "La commune est requise"
        if (zoneName.value.isEmpty()) errors["zone"] = "La zone est requise"
        if (collineName.value.isEmpty()) errors["colline"] = "La colline est requise"

        // Convertir les erreurs en ValidationErrorAccount
        _validationErrors.value = ValidationErrorAccount(
            email = errors["email"]?.let { listOf(it) },
            firstName = errors["firstName"]?.let { listOf(it) },
            lastName = errors["lastName"]?.let { listOf(it) },
            phone = errors["phone"]?.let { listOf(it) },
            password = errors["password"]?.let { listOf(it) },
            gender = errors["gender"]?.let { listOf(it) },
            birthDate = errors["birthDate"]?.let { listOf(it) },
            identityType = errors["identityType"]?.let { listOf(it) },
            passportNumber = errors["passportNumber"]?.let { listOf(it) },
            cniNumber = errors["cniNumber"]?.let { listOf(it) },
            permisNumber = errors["permisNumber"]?.let { listOf(it) },
            province = errors["province"]?.let { listOf(it) },
            commune = errors["commune"]?.let { listOf(it) },
            zone = errors["zone"]?.let { listOf(it) },
            colline = errors["colline"]?.let { listOf(it) }
        )

        return errors.isEmpty()
    }

    // Créer un compte PDG
    fun createPDGAccount() {
        if (!validateCommonFields()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Validation spécifique PDG
                if (nif.value.isEmpty()) {
                    _validationErrors.value = ValidationErrorAccount(
                        nif = listOf("Le NIF est requis pour un PDG")
                    )
                    return@launch
                }

                val request = AccountRequest(
                    email = email.value,
                    firstName = firstName.value,
                    lastName = lastName.value,
                    phone = phone.value,
                    password = password.value,
                    gender = gender.value,
                    birthDate = birthDate.value,
                    identityType = identityType.value,
                    passportNumber = if (identityType.value == "Passeport") passportNumber.value else null,
                    cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                    permisNumber = if (identityType.value == "Permis") permisNumber.value else null,
                    provinceId = provinceId.value,
                    communeId = communeId.value,
                    zoneId = zoneId.value,
                    collineId = collineId.value,
                    nif = nif.value,
                    rc = rc.value,
                    userType = "PDG"
                )

                // TODO: Implémenter l'appel API
                // val response = RetrofitInstance.api.createAccount(request)
                // if (response.isSuccessful) {
                //     _isAccountCreated.value = true
                // } else {
                //     handleErrorResponse(response)
                // }

                // Simulation de succès
                _isAccountCreated.value = true

            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Créer un compte Employé
    fun createEmployeeAccount() {
        if (!validateCommonFields()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (department.value.isEmpty() || position.value.isEmpty()) {
                    _validationErrors.value = ValidationErrorAccount(
                        department = if (department.value.isEmpty()) listOf("Le département est requis") else null,
                        position = if (position.value.isEmpty()) listOf("Le poste est requis") else null
                    )
                    return@launch
                }

                val request = AccountRequest(
                    email = email.value,
                    firstName = firstName.value,
                    lastName = lastName.value,
                    phone = phone.value,
                    password = password.value,
                    gender = gender.value,
                    birthDate = birthDate.value,
                    identityType = identityType.value,
                    passportNumber = if (identityType.value == "Passeport") passportNumber.value else null,
                    cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                    permisNumber = if (identityType.value == "Permis") permisNumber.value else null,
                    provinceId = provinceId.value,
                    communeId = communeId.value,
                    zoneId = zoneId.value,
                    collineId = collineId.value,
                    department = department.value,
                    position = position.value,
                    userType = "Employe"
                )

                // TODO: Implémenter l'appel API
                _isAccountCreated.value = true

            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Créer un compte DG
    fun createDGAccount() {
        if (!validateCommonFields()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val request = AccountRequest(
                    email = email.value,
                    firstName = firstName.value,
                    lastName = lastName.value,
                    phone = phone.value,
                    password = password.value,
                    gender = gender.value,
                    birthDate = birthDate.value,
                    identityType = identityType.value,
                    passportNumber = if (identityType.value == "Passeport") passportNumber.value else null,
                    cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                    permisNumber = if (identityType.value == "Permis") permisNumber.value else null,
                    provinceId = provinceId.value,
                    communeId = communeId.value,
                    zoneId = zoneId.value,
                    collineId = collineId.value,
                    department = department.value,
                    position = position.value,
                    userType = "DG"
                )

                // TODO: Implémenter l'appel API
                _isAccountCreated.value = true

            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Créer un compte Stagiaire
    fun createInternAccount() {
        if (!validateCommonFields()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (school.value.isEmpty() || studyLevel.value.isEmpty() || internshipDuration.value.isEmpty()) {
                    _validationErrors.value = ValidationErrorAccount(
                        school = if (school.value.isEmpty()) listOf("L'école/université est requise") else null,
                        studyLevel = if (studyLevel.value.isEmpty()) listOf("Le niveau d'études est requis") else null,
                        internshipDuration = if (internshipDuration.value.isEmpty()) listOf("La durée du stage est requise") else null
                    )
                    return@launch
                }

                val request = AccountRequest(
                    email = email.value,
                    firstName = firstName.value,
                    lastName = lastName.value,
                    phone = phone.value,
                    password = password.value,
                    gender = gender.value,
                    birthDate = birthDate.value,
                    identityType = identityType.value,
                    passportNumber = if (identityType.value == "Passeport") passportNumber.value else null,
                    cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                    permisNumber = if (identityType.value == "Permis") permisNumber.value else null,
                    provinceId = provinceId.value,
                    communeId = communeId.value,
                    zoneId = zoneId.value,
                    collineId = collineId.value,
                    school = school.value,
                    studyLevel = studyLevel.value,
                    internshipDuration = internshipDuration.value,
                    userType = "Stagiaire"
                )

                // TODO: Implémenter l'appel API
                _isAccountCreated.value = true

            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Créer un compte Visiteur
    fun createVisitorAccount() {
        // Pour les visiteurs, on ne valide pas la localisation
        val errors = mutableMapOf<String, String>()

        if (email.value.isEmpty()) errors["email"] = "L'email est requis"
        else if (!email.value.contains("@")) errors["email"] = "Email invalide"

        if (firstName.value.isEmpty()) errors["firstName"] = "Le prénom est requis"
        if (lastName.value.isEmpty()) errors["lastName"] = "Le nom est requis"

        if (phone.value.isEmpty()) errors["phone"] = "Le téléphone est requis"
        else if (phone.value.length < 8) errors["phone"] = "Numéro de téléphone invalide"

        if (password.value.isEmpty()) errors["password"] = "Le mot de passe est requis"
        else if (password.value.length < 6) errors["password"] = "Le mot de passe doit avoir au moins 6 caractères"

        if (visitReason.value.isEmpty()) errors["visitReason"] = "Le motif de visite est requis"
        if (contactPerson.value.isEmpty()) errors["contactPerson"] = "La personne à contacter est requise"
        if (visitDate.value.isEmpty()) errors["visitDate"] = "La date/heure de visite est requise"

        _validationErrors.value = ValidationErrorAccount(
            email = errors["email"]?.let { listOf(it) },
            firstName = errors["firstName"]?.let { listOf(it) },
            lastName = errors["lastName"]?.let { listOf(it) },
            phone = errors["phone"]?.let { listOf(it) },
            password = errors["password"]?.let { listOf(it) },
            visitReason = errors["visitReason"]?.let { listOf(it) },
            contactPerson = errors["contactPerson"]?.let { listOf(it) },
            visitDate = errors["visitDate"]?.let { listOf(it) }
        )

        if (errors.isNotEmpty()) return

        viewModelScope.launch {
            _isLoading.value = true
            try {
                val request = AccountRequest(
                    email = email.value,
                    firstName = firstName.value,
                    lastName = lastName.value,
                    phone = phone.value,
                    password = password.value,
                    gender = gender.value,
                    birthDate = birthDate.value,
                    identityType = identityType.value,
                    passportNumber = if (identityType.value == "Passeport") passportNumber.value else null,
                    cniNumber = if (identityType.value == "CNI") cniNumber.value else null,
                    permisNumber = if (identityType.value == "Permis") permisNumber.value else null,
                    visitReason = visitReason.value,
                    contactPerson = contactPerson.value,
                    visitDate = visitDate.value,
                    userType = "Visiteur"
                )

                // TODO: Implémenter l'appel API
                _isAccountCreated.value = true

            } catch (e: Exception) {
                _errorMessage.value = "Erreur: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Réinitialiser le formulaire
    fun resetForm() {
        email.value = ""
        firstName.value = ""
        lastName.value = ""
        phone.value = ""
        password.value = ""
        gender.value = ""
        birthDate.value = ""
        identityType.value = ""
        passportNumber.value = ""
        cniNumber.value = ""
        permisNumber.value = ""
        provinceName.value = ""
        communeName.value = ""
        zoneName.value = ""
        collineName.value = ""
        nif.value = ""
        rc.value = ""
        department.value = ""
        position.value = ""
        school.value = ""
        studyLevel.value = ""
        internshipDuration.value = ""
        visitReason.value = ""
        contactPerson.value = ""
        visitDate.value = ""

        _errorMessage.value = null
        _validationErrors.value = null
        _isAccountCreated.value = false
    }

    // Gérer les erreurs de l'API
//    private fun handleErrorResponse(response: retrofit2.Response<*>) {
//        try {
//            // TODO: Parser les erreurs du backend
//            _errorMessage.value = "Erreur: ${response.code()}"
//        } catch (e: Exception) {
//            _errorMessage.value = "Erreur inconnue"
//        }
//    }
}

// SystemUser.kt
data class SystemUser(
    val id: String = "",
    val userId: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val gender: String = "",
    val birthDate: String = "",
    val identityType: String = "",
    val province: String = "",
    val commune: String = "",
    val zone: String = "",
    val colline: String = "",
    val role: String = "",
    val createdAt: String = "",
    val isActive: Boolean = true
)

data class Justification(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val title: String = "",
    val description: String = "",
    val type: String = "", // "Retard", "Absence", "Congé"
    val date: String = "", // Date du retard/début d'absence
    val startTime: String = "", // Heure d'arrivée (pour les retards)
    val endDate: String = "", // Date de fin (pour les absences)
    val status: String = "pending", // "pending", "approved", "rejected"
    val submittedAt: Timestamp? = null,
    val reviewedBy: String = "",
    val reviewerName: String = "", // Champ manquant - ajoutez ceci
    val reviewedAt: Timestamp? = null,
    val responseNote: String = ""
) {
    // Constructeur secondaire pour faciliter la création
    constructor() : this(
        id = "",
        userId = "",
        userName = "",
        userEmail = "",
        title = "",
        description = "",
        type = "",
        date = "",
        startTime = "",
        endDate = "",
        status = "pending",
        submittedAt = null,
        reviewedBy = "",
        reviewerName = "",
        reviewedAt = null,
        responseNote = ""
    )
}

data class Notification(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "", // justification, presence, warning, info, visitor
    val userId: String = "",
    val justificationId: String = "",
    val read: Boolean = false, // ⚠️ CHANGEMENT: "read" au lieu de "isRead"
    val createdAt: Timestamp? = null,
    val targetRoles: List<String> = emptyList(),
    val targetUserIds: List<String> = emptyList(),
    val priority: String = "normal" // normal, medium, high
) {
    // Propriété calculée pour compatibilité avec l'ancien code
    val isRead: Boolean
        get() = read
}


data class PresenceRecord(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userRole: String = "",
    val scanType: String = "", // "Entrée" ou "Sortie"
    val status: String = "", // "Présent", "Retard", "Absent non justifié"
    val scanTime: String = "", // Format HH:mm
    val date: String = "", // Format dd/MM/yyyy
    val timestamp: Date = Date(),
    val qrCodeValue: String = "",
    val notes: String = ""
) {
    fun toMap(): Map<String, Any> {
        return mapOf(
            "id" to id,
            "userId" to userId,
            "userName" to userName,
            "userRole" to userRole,
            "scanType" to scanType,
            "status" to status,
            "scanTime" to scanTime,
            "date" to date,
            "timestamp" to timestamp,
            "qrCodeValue" to qrCodeValue,
            "notes" to notes
        )
    }

    companion object {
        fun fromMap(map: Map<String, Any>, id: String = ""): PresenceRecord {
            return PresenceRecord(
                id = id,
                userId = map["userId"] as? String ?: "",
                userName = map["userName"] as? String ?: "",
                userRole = map["userRole"] as? String ?: "",
                scanType = map["scanType"] as? String ?: "",
                status = map["status"] as? String ?: "",
                scanTime = map["scanTime"] as? String ?: "",
                date = map["date"] as? String ?: "",
                timestamp = (map["timestamp"] as? com.google.firebase.Timestamp)?.toDate() ?: Date(),
                qrCodeValue = map["qrCodeValue"] as? String ?: "",
                notes = map["notes"] as? String ?: ""
            )
        }
    }
}


data class Visit(
    val id: String = "",
    val userId: String = "",
    val visitorName: String = "",
    val visitorEmail: String = "",
    val userFullName: String = "",
    val userEmail: String = "",
    val userPhone: String = "",
    val visitReason: String = "",
    val contactPerson: String = "",
    val visitDate: String = "", // Format: "dd/MM/yyyy HH:mm"
    val checkInTime: Timestamp? = Timestamp.now(),
    val checkOutTime: Timestamp? = null,
    val status: String = "ENTER", // ENTER, EXIT, COMPLETED
    val entryCode: String = "",
    val exitCode: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

// 🔥 CLASSE: Modèle pour les réponses de justification
data class JustificationResponse(
    val id: String = "",
    val justificationId: String = "",
    val justificationTitle: String = "",
    val justificationDescription: String = "",
    val justificationDate: String = "",
    val justificationType: String = "",
    val justificationStatus: String = "", // "approved" ou "rejected"

    // Informations sur l'utilisateur qui a envoyé
    val senderUserId: String = "",
    val senderName: String = "",
    val senderRole: String = "",
    val senderEmail: String = "",

    // Informations sur le PDG/DG qui répond
    val reviewerId: String = "",
    val reviewerName: String = "",
    val reviewerRole: String = "",
    val reviewerEmail: String = "",

    // Détails de la réponse
    val reviewerNote: String = "",
    val responseDate: com.google.firebase.Timestamp? = null,
    val createdAt: com.google.firebase.Timestamp? = null
)