package com.example.presenceit2day.Viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenceit2day.Logique.PresenceRecord
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class PresenceViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()

    private val _presenceRecords = MutableStateFlow<List<PresenceRecord>>(emptyList())
    val presenceRecords: StateFlow<List<PresenceRecord>> = _presenceRecords

    private val _allPresenceRecords = MutableStateFlow<List<PresenceRecord>>(emptyList())
    val allPresenceRecords: StateFlow<List<PresenceRecord>> = _allPresenceRecords

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    // Types d'erreurs
    sealed class PresenceError(message: String) : Exception(message) {
        class NetworkError : PresenceError("Erreur de connexion réseau")
        class PermissionError : PresenceError("Permission refusée")
        class DataError : PresenceError("Erreur de données")
        class UnknownError : PresenceError("Erreur inconnue")
    }

    // Sauvegarder un enregistrement de présence
    suspend fun savePresenceRecord(record: PresenceRecord): Result<Unit> {
        return try {
            _isLoading.value = true

            db.collection("presence_records")
                .document(record.id)
                .set(record.toMap())
                .await()

            Log.d("PresenceViewModel", "Enregistrement sauvegardé: ${record.id}")
            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("PresenceViewModel", "Erreur sauvegarde: ${e.message}")
            Result.failure(e)
        } finally {
            _isLoading.value = false
        }
    }

    // Charger les enregistrements pour un utilisateur
    fun loadPresenceRecords(userId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val snapshot = db.collection("presence_records")
                    .whereEqualTo("userId", userId)
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val records = snapshot.documents.mapNotNull { document ->
                    try {
                        PresenceRecord.fromMap(document.data ?: emptyMap(), document.id)
                    } catch (e: Exception) {
                        Log.e("PresenceViewModel", "Erreur parsing document ${document.id}: ${e.message}")
                        null
                    }
                }

                _presenceRecords.value = records
                Log.d("PresenceViewModel", "${records.size} enregistrements chargés pour l'utilisateur $userId")

            } catch (e: Exception) {
                Log.e("PresenceViewModel", "Erreur chargement pour l'utilisateur $userId: ${e.message}")
                _presenceRecords.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Charger TOUTES les présences (pour le PDG/Admin)
    fun loadAllPresenceRecords() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                val snapshot = db.collection("presence_records")
                    .orderBy("timestamp", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val records = snapshot.documents.mapNotNull { document ->
                    try {
                        PresenceRecord.fromMap(document.data ?: emptyMap(), document.id)
                    } catch (e: Exception) {
                        Log.e("PresenceViewModel", "Erreur parsing document ${document.id}: ${e.message}")
                        null
                    }
                }

                _allPresenceRecords.value = records
                Log.d("PresenceViewModel", "${records.size} enregistrements chargés (tous utilisateurs)")

            } catch (e: Exception) {
                Log.e("PresenceViewModel", "Erreur chargement toutes présences: ${e.message}")
                _allPresenceRecords.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Récupérer les statistiques pour un utilisateur
    fun getUserStatistics(): Map<String, Int> {
        val records = _presenceRecords.value
        return mapOf(
            "total" to records.size,
            "present" to records.count { it.status == "Présent" },
            "late" to records.count { it.status == "Retard" },
            "absent" to records.count { it.status.contains("Absent") }
        )
    }

    // Récupérer les statistiques globales (PDG)
    fun getAllStatistics(): Map<String, Int> {
        val records = _allPresenceRecords.value
        val totalUsers = records.map { it.userId }.distinct().size

        return mapOf(
            "totalUsers" to totalUsers,
            "totalRecords" to records.size,
            "present" to records.count { it.status == "Présent" },
            "late" to records.count { it.status == "Retard" },
            "absent" to records.count { it.status.contains("Absent") }
        )
    }

    // Vider les données
    fun clearData() {
        _presenceRecords.value = emptyList()
        _allPresenceRecords.value = emptyList()
    }
}