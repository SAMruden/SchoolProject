package com.example.presenceit2day.Viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenceit2day.Logique.SystemUser
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class UserViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val _currentUser = MutableStateFlow<SystemUser?>(null)
    val currentUser: StateFlow<SystemUser?> = _currentUser.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    fun loadCurrentUser() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val firebaseUser = auth.currentUser
                if (firebaseUser != null) {
                    val userDoc = db.collection("users")
                        .document(firebaseUser.uid)
                        .get()
                        .await()

                    if (userDoc.exists()) {
                        _currentUser.value = SystemUser(
                            id = userDoc.id,
                            userId = userDoc.getString("userId") ?: userDoc.id,
                            firstName = userDoc.getString("firstName") ?: "",
                            lastName = userDoc.getString("lastName") ?: "",
                            email = userDoc.getString("email") ?: firebaseUser.email ?: "",
                            phone = userDoc.getString("phone") ?: "",
                            gender = userDoc.getString("gender") ?: "",
                            birthDate = userDoc.getString("birthDate") ?: "",
                            identityType = userDoc.getString("identityType") ?: "",
                            province = userDoc.getString("province") ?: "",
                            commune = userDoc.getString("commune") ?: "",
                            zone = userDoc.getString("zone") ?: "",
                            colline = userDoc.getString("colline") ?: "",
                            role = userDoc.getString("role") ?: "Utilisateur",
                            createdAt = "",
                            isActive = userDoc.getBoolean("isActive") ?: true
                        )
                    }
                }
            } catch (e: Exception) {
                // Gérer l'erreur
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun getCurrentUser(): SystemUser? {
        return _currentUser.value
    }
}