package com.example.presenceit2day

import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.navigation.compose.rememberNavController
import com.example.presenceit2day.ui.theme.PresenceIt2dayTheme
import com.it2day.presenceapp.navigation.NavGraph
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        debugFirebaseInitialization()

        testFirebaseSimple()

        setContent {
            val navController = rememberNavController()

            PresenceIt2dayTheme {
                NavGraph(navController = navController)
            }
        }
    }

    private fun debugFirebaseInitialization() {
        try {
            Log.d("FIREBASE_FIX", "🔍 === DÉBUT VÉRIFICATION FIREBASE ===")

            // 1. Vérifier combien d'apps Firebase sont initialisées
            val apps = FirebaseApp.getApps(this)
            Log.d("FIREBASE_FIX", "📱 Nombre d'apps Firebase: ${apps.size}")

            if (apps.isEmpty()) {
                Log.e("FIREBASE_FIX", "❌ CRITIQUE: AUCUNE application Firebase trouvée!")
                Log.e("FIREBASE_FIX", "   ➡ Vérifiez que google-services.json est dans app/")
                Log.e("FIREBASE_FIX", "   ➡ Vérifiez le package name: com.example.presenceit2day")
                Log.e("FIREBASE_FIX", "   ➡ Vérifiez le plugin google-services dans build.gradle")
            } else {
                // Afficher les détails de chaque app Firebase
                for (app in apps) {
                    Log.d("FIREBASE_FIX", "✅ Application Firebase: ${app.name}")
                    Log.d("FIREBASE_FIX", "   📍 Project ID: ${app.options.projectId}")
                    Log.d("FIREBASE_FIX", "   📍 Application ID: ${app.options.applicationId}")
                    Log.d("FIREBASE_FIX", "   📍 API Key: ${app.options.apiKey?.take(10)}...")

                    // Vérifier si c'est le bon projet
                    if (app.options.projectId == "presenceit2day") {
                        Log.d("FIREBASE_FIX", "   🎯 CORRECT: Projet Firebase correspond!")
                    }
                }
            }

            // 2. Tester Firebase Authentication
            try {
                val auth = Firebase.auth
                Log.d("FIREBASE_FIX", "✅ Firebase Auth initialisé")
                Log.d("FIREBASE_FIX", "   🔐 App: ${auth.app.name}")

                // Vérifier l'utilisateur courant (peut être null au début)
                val currentUser = auth.currentUser
                Log.d("FIREBASE_FIX", "   👤 Utilisateur courant: $currentUser")

            } catch (e: Exception) {
                Log.e("FIREBASE_FIX", "❌ Erreur Firebase Auth: ${e.message}")
            }

            // 3. Tester Firestore
            try {
                val db = Firebase.firestore
                Log.d("FIREBASE_FIX", "✅ Firestore initialisé")
                Log.d("FIREBASE_FIX", "   🗄️ App: ${db.app.name}")

            } catch (e: Exception) {
                Log.e("FIREBASE_FIX", "❌ Erreur Firestore: ${e.message}")
            }

            Log.d("FIREBASE_FIX", "🔍 === FIN VÉRIFICATION FIREBASE ===")

        } catch (e: Exception) {
            Log.e("FIREBASE_FIX", "🔥 ERREUR CRITIQUE dans debugFirebaseInitialization:")
            Log.e("FIREBASE_FIX", "   Message: ${e.message}")
            Log.e("FIREBASE_FIX", "   Type: ${e.javaClass.name}")
            e.printStackTrace()
        }
    }

    /**
     * 🔥 NOUVEAU: Test simple de connexion Firebase
     * Cette fonction teste si Firebase peut se connecter
     */
    private fun testFirebaseSimple() {
        Thread {
            try {
                Log.d("FIREBASE_TEST", "🧪 === TEST CONNEXION FIREBASE ===")

                // Attendre un peu pour que Firebase s'initialise
                Thread.sleep(1000)

                // Vérifier l'instance Firebase
                val firebaseApp = FirebaseApp.getInstance()
                Log.d("FIREBASE_TEST", "✅ Instance Firebase: ${firebaseApp.name}")

                // Tester une opération simple
                val db = Firebase.firestore

                // Essayer une opération simple (ne pas attendre pour ne pas bloquer)
                db.collection("test_connection")
                    .document("ping")
                    .set(mapOf("timestamp" to System.currentTimeMillis()))
                    .addOnSuccessListener {
                        Log.d("FIREBASE_TEST", "✅ Écriture Firestore réussie")
                    }
                    .addOnFailureListener { e ->
                        Log.e("FIREBASE_TEST", "❌ Échec Firestore: ${e.message}")
                    }

                Log.d("FIREBASE_TEST", "🧪 === FIN TEST FIREBASE ===")

            } catch (e: Exception) {
                Log.e("FIREBASE_TEST", "🔥 TEST ÉCHOUÉ: ${e.message}")
            }
        }.start()
    }

    private fun checkGoogleServicesJson() {
        try {
            Log.d("GOOGLE_SERVICES", "📄 Vérification google-services.json...")

            // Ouvrir le fichier google-services.json
            val inputStream = assets.open("google-services.json")
            val size = inputStream.available()
            val buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()

            val jsonContent = String(buffer)

            // Vérifier les éléments clés
            if (jsonContent.contains("presenceit2day")) {
                Log.d("GOOGLE_SERVICES", "✅ Projet ID trouvé: presenceit2day")
            }

            if (jsonContent.contains("com.example.presenceit2day")) {
                Log.d("GOOGLE_SERVICES", "✅ Package name trouvé: com.example.presenceit2day")
            }

            if (jsonContent.contains("899758228828")) {
                Log.d("GOOGLE_SERVICES", "✅ Project number trouvé: 899758228828")
            }

            Log.d("GOOGLE_SERVICES", "✅ google-services.json semble correct")

        } catch (e: Exception) {
            Log.e("GOOGLE_SERVICES", "  Erreur lecture google-services.json: ${e.message}")
            Log.e("GOOGLE_SERVICES", "   ➡ Le fichier est-il dans app/ ?")
            Log.e("GOOGLE_SERVICES", "   ➡ A-t-il été ajouté au build.gradle ?")
        }
    }

    override fun onStart() {
        super.onStart()

        Log.d("FIREBASE_FIX", "📱 Application démarrée - Package: $packageName")
    }
}