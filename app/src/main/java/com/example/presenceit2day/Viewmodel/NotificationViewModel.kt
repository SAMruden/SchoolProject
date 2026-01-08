package com.example.presenceit2day.Viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.presenceit2day.Logique.Notification
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class NotificationViewModel : ViewModel() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole

    private val _userId = MutableStateFlow<String?>(null)
    val userId: StateFlow<String?> = _userId

    // 🔥 CHARGER TOUTES LES NOTIFICATIONS DE JUSTIFICATION POUR TOUS LES UTILISATEURS
    fun loadAllJustificationNotifications() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Charger d'abord le rôle utilisateur
                loadUserRole()

                // 🔥 CHARGER TOUTES LES NOTIFICATIONS DE TYPE "justification"
                // Les employés, stagiaires, visiteurs voient TOUTES les justifications
                val snapshot = db.collection("notifications")
                    .whereEqualTo("type", "justification")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val notificationsList = mutableListOf<Notification>()

                for (document in snapshot.documents) {
                    try {
                        val data = document.data
                        val notification = Notification(
                            id = document.id,
                            title = data?.get("title") as? String ?: "",
                            message = data?.get("message") as? String ?: "",
                            type = data?.get("type") as? String ?: "",
                            userId = data?.get("userId") as? String ?: "",
                            justificationId = data?.get("justificationId") as? String ?: "",
                            read = data?.get("read") as? Boolean ?: false,
                            createdAt = data?.get("createdAt") as? Timestamp,
                            targetRoles = (data?.get("targetRoles") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                            targetUserIds = (data?.get("targetUserIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                            priority = data?.get("priority") as? String ?: "normal"
                        )

                        notificationsList.add(notification)
                        Log.d("NotificationViewModel", "Notification chargée: ${notification.title}")

                    } catch (e: Exception) {
                        Log.e("NotificationViewModel", "Erreur parsing document ${document.id}: ${e.message}")
                    }
                }

                _notifications.value = notificationsList
                Log.d("NotificationViewModel", "Total notifications de justification chargées: ${notificationsList.size}")

            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Erreur loadAllJustificationNotifications: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Charger le rôle de l'utilisateur
    private suspend fun loadUserRole(): String? {
        return try {
            val currentUser = auth.currentUser
            _userId.value = currentUser?.uid

            if (currentUser != null) {
                val userDoc = db.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()

                if (userDoc.exists()) {
                    val role = userDoc.getString("role")
                    _userRole.value = role
                    Log.d("NotificationViewModel", "Rôle chargé: $role")
                    role
                } else {
                    null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("NotificationViewModel", "Erreur loadUserRole: ${e.message}")
            null
        }
    }

    // 🔥 CHARGER LES NOTIFICATIONS POUR L'UTILISATEUR COURANT
    // TOUS les utilisateurs (employee, stagiaire, visitor) voient TOUTES les justifications
    fun loadNotificationsForCurrentUser() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Charger le rôle de l'utilisateur
                val role = loadUserRole()
                val currentUserId = _userId.value

                Log.d("NotificationViewModel", "Chargement notifications pour: rôle=$role, ID=$currentUserId")

                // 🔥 CORRECTION IMPORTANTE:
                // Peu importe le rôle (employee, stagiaire, visitor), on charge TOUTES les justifications
                if (currentUserId != null) {
                    // Pour tous les rôles, charger toutes les notifications de justification
                    loadAllJustificationNotifications()
                } else {
                    Log.w("NotificationViewModel", "Aucun utilisateur connecté")
                    _notifications.value = emptyList()
                }

            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Erreur loadNotificationsForCurrentUser: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🔥 CHARGER TOUTES LES NOTIFICATIONS (Pour PDG/DG seulement)
    fun loadAllNotifications() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                loadUserRole()

                // PDG/DG voient TOUTES les notifications, pas seulement les justifications
                val snapshot = db.collection("notifications")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .await()

                val notificationsList = mutableListOf<Notification>()

                for (document in snapshot.documents) {
                    try {
                        val data = document.data
                        val notification = Notification(
                            id = document.id,
                            title = data?.get("title") as? String ?: "",
                            message = data?.get("message") as? String ?: "",
                            type = data?.get("type") as? String ?: "",
                            userId = data?.get("userId") as? String ?: "",
                            justificationId = data?.get("justificationId") as? String ?: "",
                            read = data?.get("read") as? Boolean ?: false,
                            createdAt = data?.get("createdAt") as? Timestamp,
                            targetRoles = (data?.get("targetRoles") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                            targetUserIds = (data?.get("targetUserIds") as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                            priority = data?.get("priority") as? String ?: "normal"
                        )

                        notificationsList.add(notification)

                    } catch (e: Exception) {
                        Log.e("NotificationViewModel", "Erreur parsing document ${document.id}: ${e.message}")
                    }
                }

                _notifications.value = notificationsList
                Log.d("NotificationViewModel", "Toutes les notifications chargées (PDG/DG): ${notificationsList.size}")

            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Erreur loadAllNotifications: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Marquer une notification comme lue
    fun markNotificationAsRead(notificationId: String) {
        viewModelScope.launch {
            try {
                db.collection("notifications")
                    .document(notificationId)
                    .update("read", true)
                    .await()

                // Mettre à jour l'état local
                _notifications.value = _notifications.value.map {
                    if (it.id == notificationId) it.copy(read = true) else it
                }

                Log.d("NotificationViewModel", "Notification $notificationId marquée comme lue")

            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Erreur markNotificationAsRead: ${e.message}")
            }
        }
    }

    // 🔥 AJOUT: Marquer TOUTES les notifications comme lues (Pour PDG/DG)
    fun markAllNotificationsAsRead() {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // Chercher toutes les notifications non lues
                val unreadNotifications = _notifications.value.filter { !it.read }

                if (unreadNotifications.isNotEmpty()) {
                    val batch = db.batch()

                    unreadNotifications.forEach { notification ->
                        val notificationRef = db.collection("notifications").document(notification.id)
                        batch.update(notificationRef, "read", true)
                    }

                    batch.commit().await()

                    // Mettre à jour l'état local
                    _notifications.value = _notifications.value.map { it.copy(read = true) }

                    Log.d("NotificationViewModel", "Toutes les notifications marquées comme lues")
                }

            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Erreur markAllNotificationsAsRead: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 🔥 Marquer les notifications de l'utilisateur comme lues
    fun markUserNotificationsAsRead(userId: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true

                // 🔥 CORRECTION: Marquer TOUTES les notifications comme lues
                val unreadNotifications = _notifications.value.filter { !it.read }

                if (unreadNotifications.isNotEmpty()) {
                    val batch = db.batch()

                    unreadNotifications.forEach { notification ->
                        val notificationRef = db.collection("notifications").document(notification.id)
                        batch.update(notificationRef, "read", true)
                    }

                    batch.commit().await()

                    // Mettre à jour l'état local
                    _notifications.value = _notifications.value.map { it.copy(read = true) }

                    Log.d("NotificationViewModel", "${unreadNotifications.size} notifications marquées comme lues")
                }

            } catch (e: Exception) {
                Log.e("NotificationViewModel", "Erreur markUserNotificationsAsRead: ${e.message}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // Rafraîchir les notifications
    fun refreshNotifications() {
        loadNotificationsForCurrentUser()
    }
}