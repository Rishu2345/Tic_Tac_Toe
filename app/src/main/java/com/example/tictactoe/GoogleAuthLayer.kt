package com.example.tictactoe


import android.content.Context
import android.credentials.ClearCredentialStateRequest
import android.os.Build
//import android.credentials.ClearCredentialStateRequest
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class GoogleAuthUiClient(private val context: Context) {

    private val credentialManager = CredentialManager.create(context)
    private val firestore = FirebaseFirestore.getInstance()

    // Function to create a Google Sign-In request dynamically
    private fun createSignInRequest(): GetCredentialRequest {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) // Keep only one instance of this setting
            .setServerClientId(context.getString(R.string.Web_Client_Id)) // Fetch from resources
            .setAutoSelectEnabled(false) // Enable auto sign-in
            .build()

        return GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    }

    // Launch Google Sign-In Request


    suspend fun signIn(): GoogleSignInResult? {
        return try {
            val request = createSignInRequest() // Create request dynamically
            val result = credentialManager.getCredential(context, request)
            val user = handleSignIn(result)
            user?.let {
                storeUserInFirestore(it)
                if(it.userId != null)
                    assignUniqueUserIdIfNeeded(it.userId)
            }// Extract user details
            user
        } catch (e: GetCredentialException) {
            handleFailure(e)
            null
        }
    }



    private fun handleSignIn(result: GetCredentialResponse): GoogleSignInResult? {
        val credential = result.credential

        return when (credential) {
            is CustomCredential -> {
                if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                    try {
                        val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)

                        val idToken = googleIdTokenCredential.idToken

                        val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                        FirebaseAuth.getInstance().signInWithCredential(firebaseCredential)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    Log.d("GoogleSignIn", "Firebase Authentication Successful")
                                } else {
                                    Log.e("GoogleSignIn", "Firebase Authentication Failed", task.exception)
                                }
                            }

                        Log.d("the user id ",googleIdTokenCredential.id)
                        return GoogleSignInResult(
                            googleIdTokenCredential.id,
                            googleIdTokenCredential.displayName,
                            googleIdTokenCredential.idToken,
                            googleIdTokenCredential.profilePictureUri.toString()
                        )
                    } catch (e: GoogleIdTokenParsingException) {
                        Log.e("GoogleSignIn", "Invalid Google ID Token", e)
                        null
                    }
                } else {
                    Log.e("GoogleSignIn", "Unexpected credential type")
                    null
                }
            }
            else -> {
                Log.e("GoogleSignIn", "Unexpected credential type")
                null
            }
        }
    }


    private fun handleFailure(e: GetCredentialException) {
        Log.e("GoogleSignIn", "Sign-in failed", e)
    }

    private fun storeUserInFirestore(user: GoogleSignInResult) {
        val userRef = firestore.collection("users").document(user.userId!!)
        val metaRef = firestore.collection("metadata").document("userCounter")

        val metaData = mapOf(
            "lastAssignedId" to null
        )

        val userData = mapOf(
            "userId" to user.userId,
            "userName" to user.userName,
            "profilePicture" to user.profilePicture.toString(),
            "status" to "Offline",
            "wins" to 0,
            "draws" to 0,
            "losses" to 0,
            "uniqueID" to "",
            "friends" to emptyList<String>() ,
            "incomingRequests" to emptyList<String>() ,
            "outgoingRequests" to emptyList<String>(),
            "incomingPlayingRequest" to emptyList<String>(),
            "outgoingPlayingRequest" to emptyList<String>(),
            "gamingId" to null,

            // Store list of friend IDs
        )

        userRef.get().addOnSuccessListener { document ->
            if (!document.exists()) {
                userRef.set(userData)
                    .addOnSuccessListener { Log.d("Firestore", "User added successfully!") }
                    .addOnFailureListener { e -> Log.e("Firestore", "Error adding user", e) }
            } else {
                Log.d("Firestore", "User already exists")

            }
        }

        metaRef.get().addOnSuccessListener {metadata ->
            if(!metadata.exists()){
                metaRef.set(metaData)
                    .addOnSuccessListener { Log.d("Firestore", "User Meta data added successfully!") }
                    .addOnFailureListener { e -> Log.e("Firestore", "Error adding metadata", e) }
            }else {
                Log.d("Firestore", "User already exists")

            }

        }


    }

    private suspend fun assignUniqueUserIdIfNeeded(userId: String) {
        val firestore = FirebaseFirestore.getInstance()
        val userRef = firestore.collection("users").document(userId)

        try {
            val document = userRef.get().await()
            if (document.exists() && !document.getString("uniqueID").isNullOrEmpty()) {
                // If the user already has a unique ID, no need to generate one.
                Log.d("Firestore", "User already has a unique ID: ${document.getString("uniqueID")}")
                return
            }

            // Firestore reference for tracking last assigned ID
            val metaRef = firestore.collection("metadata").document("userCounter")

            firestore.runTransaction { transaction ->
                val metaSnapshot = transaction.get(metaRef)

                // Get the last assigned unique ID, default to 999 if none exists
                val lastId = metaSnapshot.getLong("lastAssignedId")?.toInt() ?: 999

                // Generate the new unique ID (increment last ID)
                val newUniqueId = "#${lastId + 1}"

                // Store the new unique ID for the user
                transaction.update(metaRef, "lastAssignedId", lastId + 1)
                Log.e("error", "Error assigning unique ID")
                transaction.update(userRef, "uniqueID", newUniqueId)
                Log.e("error", "Error assigning unique ID")

                Log.d("Firestore", "Assigned new unique ID: $newUniqueId to user: $userId")
            }.await()

        } catch (e: Exception) {
            Log.e("Firestore", "Error assigning unique ID", e)
        }
    }

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    suspend fun signOut(onComplete:()->Unit){
        try {
            FirebaseAuth.getInstance().signOut() // Sign out from Firebase
            val request = androidx.credentials.ClearCredentialStateRequest()
            credentialManager.clearCredentialState(request) // Clear Google Credential Cache
            Log.d("GoogleSignIn", "User signed out successfully")
            onComplete()
        } catch (e: Exception) {
            Log.e("GoogleSignIn", "Error signing out", e)
        }
    }


}




