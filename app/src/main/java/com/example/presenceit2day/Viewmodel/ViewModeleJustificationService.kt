package com.example.presenceit2day.Viewmodel

import android.util.Log
import com.example.presenceit2day.Logique.Justification
import com.example.presenceit2day.Logique.Notification
import com.example.presenceit2day.Logique.SystemUser
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JustificationViewModel @Inject constructor() {
    private val db = FirebaseFirestore.getInstance()

    // Soumettre une justification
    suspend fun submitJustification(
        justification: Justification,
        currentUser: SystemUser
    ): Result<String> {
        return try {
            // Créer la justification avec les données manquantes
            val justificationRef = db.collection("justifications").document()
            val justificationId = justificationRef.id

            val justificationToSave = hashMapOf<String, Any>(
                "id" to justificationId,
                "type" to justification.type,
                "title" to justification.title,
                "description" to justification.description,
                "date" to justification.date,
                "startTime" to justification.startTime,
                "endDate" to justification.endDate,
                "status" to "pending",
                "userId" to currentUser.userId,
                "userName" to "${currentUser.firstName} ${currentUser.lastName}",
                "userEmail" to currentUser.email,
                "submittedAt" to Timestamp.now(),
                "reviewedBy" to "",
                "reviewerName" to "",
                "responseNote" to ""
            )

            justificationRef.set(justificationToSave).await()

            // Créer une notification pour PDG et DG
            createNotificationForManagers(justificationId, currentUser, justification.type)

            Result.success("Justification soumise avec succès")
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur: ${e.message}")
            Result.failure(e)
        }
    }

    // Créer notification pour les managers
    private suspend fun createNotificationForManagers(
        justificationId: String,
        user: SystemUser,
        type: String
    ) {
        try {
            val notificationRef = db.collection("notifications").document()

            val notificationData = hashMapOf<String, Any>(
                "id" to notificationRef.id,
                "type" to "justification",
                "userId" to user.userId,
                "targetRoles" to listOf("PDG", "DG"),
                "title" to "Nouvelle justification à approuver",
                "message" to "${user.firstName} ${user.lastName} a soumis une justification de $type",
                "justificationId" to justificationId,
                "createdAt" to Timestamp.now(),
                "isRead" to false
            )

            notificationRef.set(notificationData).await()

            Log.d("JustificationService", "Notification créée pour les managers")

        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur notification: ${e.message}")
        }
    }

    // Récupérer l'historique des justifications d'un utilisateur - VERSION CORRIGÉE
    suspend fun getUserJustifications(userId: String): List<Justification> {
        return try {
            Log.d("JustificationService", "Récupération des justifications pour l'utilisateur: $userId")

            val snapshot = db.collection("justifications")
                .whereEqualTo("userId", userId)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            Log.d("JustificationService", "Documents trouvés: ${snapshot.documents.size}")

            val justifications = mutableListOf<Justification>()

            for (document in snapshot.documents) {
                try {
                    val justification = documentToJustification(document)
                    justifications.add(justification)
                    Log.d("JustificationService", "Justification trouvée: ${justification.id}, ${justification.title}, ${justification.status}")
                } catch (e: Exception) {
                    Log.e("JustificationService", "Erreur conversion document ${document.id}: ${e.message}")
                }
            }

            justifications
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur récupération justifications: ${e.message}", e)
            emptyList()
        }
    }

    // Fonction utilitaire pour convertir un document Firestore en objet Justification
    private fun documentToJustification(document: com.google.firebase.firestore.DocumentSnapshot): Justification {
        return Justification(
            id = document.id,
            type = document.getString("type") ?: "",
            title = document.getString("title") ?: "",
            description = document.getString("description") ?: "",
            date = document.getString("date") ?: "",
            startTime = document.getString("startTime") ?: "",
            endDate = document.getString("endDate") ?: "",
            status = document.getString("status") ?: "pending",
            userId = document.getString("userId") ?: "",
            userName = document.getString("userName") ?: "",
            userEmail = document.getString("userEmail") ?: "",
            submittedAt = document.getTimestamp("submittedAt"),
            reviewedBy = document.getString("reviewedBy") ?: "",
            reviewerName = document.getString("reviewerName") ?: "",
            reviewedAt = document.getTimestamp("reviewedAt"),
            responseNote = document.getString("responseNote") ?: ""
        )
    }

    // Récupérer une justification spécifique par ID - VERSION CORRIGÉE
    suspend fun getJustificationById(justificationId: String): Justification? {
        return try {
            val doc = db.collection("justifications")
                .document(justificationId)
                .get()
                .await()

            if (doc.exists()) {
                documentToJustification(doc)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur récupération justification: ${e.message}")
            null
        }
    }

    // Mettre à jour le statut d'une justification
    suspend fun updateJustificationStatus(
        justificationId: String,
        status: String,
        reviewerId: String,
        reviewerName: String = "",
        note: String = ""
    ): Result<String> {
        return try {
            val updateData = hashMapOf<String, Any>(
                "status" to status,
                "reviewedBy" to reviewerId,
                "reviewedAt" to Timestamp.now()
            )

            if (reviewerName.isNotEmpty()) {
                updateData["reviewerName"] = reviewerName
            }

            if (note.isNotEmpty()) {
                updateData["responseNote"] = note
            }

            db.collection("justifications").document(justificationId)
                .update(updateData)
                .await()

            Log.d("JustificationService", "Statut mis à jour pour $justificationId: $status")
            Result.success("Statut mis à jour avec succès")
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur mise à jour statut: ${e.message}")
            Result.failure(e)
        }
    }

    // Récupérer toutes les justifications (pour les administrateurs) - VERSION CORRIGÉE
    suspend fun getAllJustifications(): List<Justification> {
        return try {
            val snapshot = db.collection("justifications")
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val justifications = mutableListOf<Justification>()

            for (document in snapshot.documents) {
                try {
                    val justification = documentToJustification(document)
                    justifications.add(justification)
                } catch (e: Exception) {
                    Log.e("JustificationService", "Erreur conversion document ${document.id}: ${e.message}")
                }
            }

            justifications
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur récupération toutes les justifications: ${e.message}")
            emptyList()
        }
    }

    // Récupérer les justifications par statut (pour les filtres) - VERSION CORRIGÉE
    suspend fun getJustificationsByStatus(status: String): List<Justification> {
        return try {
            val snapshot = db.collection("justifications")
                .whereEqualTo("status", status)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val justifications = mutableListOf<Justification>()

            for (document in snapshot.documents) {
                try {
                    val justification = documentToJustification(document)
                    justifications.add(justification)
                } catch (e: Exception) {
                    Log.e("JustificationService", "Erreur conversion document ${document.id}: ${e.message}")
                }
            }

            justifications
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur récupération par statut: ${e.message}")
            emptyList()
        }
    }

    // NOUVELLE FONCTION: Récupérer les justifications pour les managers (PDG, DG)
    suspend fun getJustificationsForManagers(): List<Justification> {
        return try {
            val snapshot = db.collection("justifications")
                .whereIn("status", listOf("pending"))
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val justifications = mutableListOf<Justification>()

            for (document in snapshot.documents) {
                try {
                    val justification = documentToJustification(document)
                    justifications.add(justification)
                } catch (e: Exception) {
                    Log.e("JustificationService", "Erreur conversion document ${document.id}: ${e.message}")
                }
            }

            justifications
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur récupération justifications managers: ${e.message}")
            emptyList()
        }
    }

    // NOUVELLE FONCTION: Marquer une notification comme lue
    suspend fun markNotificationAsRead(notificationId: String): Result<String> {
        return try {
            db.collection("notifications").document(notificationId)
                .update("isRead", true)
                .await()

            Result.success("Notification marquée comme lue")
        } catch (e: Exception) {
            Log.e("JustificationService", "Erreur marquer notification comme lue: ${e.message}")
            Result.failure(e)
        }
    }
}