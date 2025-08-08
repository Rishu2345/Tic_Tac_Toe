package com.example.tictactoe

import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.tasks.await

class FireStoreFunction {
    private val firestore = FirebaseFirestore.getInstance()
    private fun fetchUserFromFirestore(userId: String, onComplete: (GoogleSignInResult?) -> Unit) {
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val user = GoogleSignInResult(
                    userId = document.getString("userId"),
                    userName = document.getString("userName"),
                    userEmail = document.getString("email"),
                    profilePicture = document.getString("profilePicture")
                )
                onComplete(user)
            } else {
                onComplete(null)
            }
        }.addOnFailureListener { e ->
            Log.e("Firestore", "Error fetching user", e)
            onComplete(null)
        }
    }



    fun searchUserById(searchedID: String, onResult: (List<FriendStatus>?) -> Unit) {

        val userRef = firestore.collection("users")
            .orderBy("uniqueID")
            .startAt(searchedID)
            .endAt(searchedID + "\uf8ff")

        userRef.addSnapshotListener { value, error ->
            if (error != null) {
                Log.e("Firestore", "Error fetching users: ${error.message}", error)
                onResult(null)
                return@addSnapshotListener
            }

            val friendsList = value?.documents?.mapNotNull { document ->
                FriendStatus(
                    name = document.getString("userName"),
                    userId = document.getString("userId"),
                    status = document.getString("status") ?: "Offline" // Default to "Offline" if null
                )
            } ?: emptyList()

            onResult(friendsList)
        }
    }

    fun searchUserByName(searchedName: String, onResult: (List<FriendStatus>?) -> Unit) {
        val userRef = firestore.collection("users")
            .orderBy("userName")
            .startAt(searchedName)
            .endAt(searchedName + "\uf8ff")

        userRef.addSnapshotListener { value, error ->
            if (error != null) {
                Log.e("Firestore", "Error fetching users: ${error.message}", error)
                onResult(null)
                return@addSnapshotListener
            }

            val friendsList = value?.documents?.mapNotNull { document ->
                FriendStatus(
                    name = document.getString("userName"),
                    userId = document.getString("userId"),
                    status = document.getString("status") ?: "Offline" // Default to "Offline" if null
                )
            } ?: emptyList()

            onResult(friendsList)
        }
    }




    fun sendFriendRequest(senderId:String,receiverId:String , onComplete:(Boolean) -> Unit){
        Log.d("Request Status","In The Function")
        val receiverRef = firestore.collection("users").document(receiverId)
        val senderRef = firestore.collection("users").document(senderId)

        Log.d("Request Status sender ",senderId)
        Log.d("Request Status receiver ",receiverId)


        firestore.runTransaction {transaction ->
            val receiverSnapshot = transaction.get(receiverRef)
            val senderSnapshot = transaction.get(senderRef)

            if(!receiverSnapshot.exists() || !senderSnapshot.exists()){
                Log.d("Request Status","User Not Found")
                throw Exception("User Not Found")
            }

            val incomingRequests = receiverSnapshot.get("incomingRequests") as? MutableList<String> ?: mutableListOf()
            val outgoingRequests = senderSnapshot.get("outgoingRequests") as? MutableList<String> ?: mutableListOf()

            if(receiverId in outgoingRequests) {
                Log.d("Request Status","Already Sent The Request")
                throw Exception("Already Sent The Request")
            }

            incomingRequests.add(senderId)
            outgoingRequests.add(receiverId)
            Log.d("Request Status","Request is updated")

            transaction.update(receiverRef, "incomingRequests", incomingRequests)
            transaction.update(senderRef, "outgoingRequests", outgoingRequests)
        }.addOnSuccessListener {
            onComplete(true)
            Log.d("Request Status","Successes")
        }.addOnFailureListener {
            Log.d("Request Status","Failure")
            onComplete(false)
        }
    }
    fun sendPlayingRequest(senderId:String,receiverId:String , onComplete:(Boolean) -> Unit){
        val receiverRef = firestore.collection("users").document(receiverId)
        val senderRef = firestore.collection("users").document(senderId)



        firestore.runTransaction {transaction ->
            val receiverSnapshot = transaction.get(receiverRef)
            val senderSnapshot = transaction.get(senderRef)

            if(!receiverSnapshot.exists() || !senderSnapshot.exists()){
                throw Exception("User Not Found")
            }

            val incomingRequests = receiverSnapshot.get("incomingPlayingRequest") as? MutableList<String> ?: mutableListOf()
            val outgoingRequests = senderSnapshot.get("outgoingPlayingRequest") as? MutableList<String> ?: mutableListOf()

            if(receiverId in outgoingRequests) {
                throw Exception("Already Sent The Request")
            }

            incomingRequests.add(senderId)
            outgoingRequests.add(receiverId)

            transaction.update(receiverRef, "incomingPlayingRequest", incomingRequests)
            transaction.update(senderRef, "outgoingPlayingRequest", outgoingRequests)
        }.addOnSuccessListener {
            onComplete(true)
        }.addOnFailureListener {
            onComplete(false)
        }
    }
    fun removePlayingRequest(senderId:String,receiverId:String , onComplete:(Boolean) -> Unit){
        val receiverRef = firestore.collection("users").document(receiverId)
        val senderRef = firestore.collection("users").document(senderId)



        firestore.runTransaction {transaction ->
            val receiverSnapshot = transaction.get(receiverRef)
            val senderSnapshot = transaction.get(senderRef)

            if(!receiverSnapshot.exists() || !senderSnapshot.exists()){
                throw Exception("User Not Found")
            }

            val incomingRequests = receiverSnapshot.get("incomingPlayingRequest") as? MutableList<String> ?: mutableListOf()
            val outgoingRequests = senderSnapshot.get("outgoingPlayingRequest") as? MutableList<String> ?: mutableListOf()


            incomingRequests.remove(senderId)
            outgoingRequests.remove(receiverId)

            transaction.update(receiverRef, "incomingPlayingRequest", incomingRequests)
            transaction.update(senderRef, "outgoingPlayingRequest", outgoingRequests)
        }.addOnSuccessListener {
            onComplete(true)
        }.addOnFailureListener {
            onComplete(false)
        }
    }
    fun isRequestAccepted(senderId: String, receiverId: String, onComplete: (String) -> Unit) {
        val receiverRef = firestore.collection("users").document(receiverId)
        val senderRef = firestore.collection("users").document(senderId)

        firestore.runTransaction { transaction ->
            val receiverSnapshot = transaction.get(receiverRef)
            val senderSnapshot = transaction.get(senderRef)

            if (!receiverSnapshot.exists() || !senderSnapshot.exists()) {
                throw Exception("User Not Found")
            }

            val receiverFriends = receiverSnapshot.get("friends") as? List<String> ?: emptyList()
            val senderFriends = senderSnapshot.get("friends") as? List<String> ?: emptyList()
            val receiverIncomingRequests = receiverSnapshot.get("incomingRequests") as? List<String> ?: emptyList()

            when {
                senderId in receiverIncomingRequests -> onComplete("Pending")
                senderId in receiverFriends || receiverId in senderFriends -> onComplete("Accepted")
                else -> onComplete("Denied")
            }
        }.addOnFailureListener {
            onComplete("Error")
        }
    }
    fun acceptFriendRequest(userId: String, senderId: String, onComplete: (Boolean) -> Unit) {
        val userRef = firestore.collection("users").document(userId)
        val senderRef = firestore.collection("users").document(senderId)

        firestore.runTransaction { transaction ->
            Log.d("AcceptRequest", "Transaction started for $userId and $senderId")

            val userSnapshot = transaction.get(userRef)
            val senderSnapshot = transaction.get(senderRef)

            if (!userSnapshot.exists() || !senderSnapshot.exists()) {
                Log.e("AcceptRequest", "User not found")
                throw Exception("User not found")
            }

            val userFriends = userSnapshot.get("friends") as? MutableList<String> ?: mutableListOf()
            val senderFriends = senderSnapshot.get("friends") as? MutableList<String> ?: mutableListOf()

            val userIncomingRequests = userSnapshot.get("incomingRequests") as? MutableList<String> ?: mutableListOf()
            val senderOutgoingRequests = senderSnapshot.get("outgoingRequests") as? MutableList<String> ?: mutableListOf()

            Log.d("AcceptRequest", "Before Modification: User Friends: $userFriends, Sender Friends: $senderFriends")
            Log.d("AcceptRequest", "Before Modification: User Incoming Requests: $userIncomingRequests, Sender Outgoing Requests: $senderOutgoingRequests")

            if (senderOutgoingRequests.isEmpty() || (userIncomingRequests.isNotEmpty() && senderId !in userIncomingRequests)) {
                Log.e("AcceptRequest", "Friend request not found!")
                throw Exception("Friend request not found!")
            }

            // Add friends to each other's list
            userFriends.add(senderId)
            senderFriends.add(userId)

            // Remove the request from lists
            userIncomingRequests.remove(senderId)
            senderOutgoingRequests.remove(userId)

            Log.d("AcceptRequest", "After Modification: User Friends: $userFriends, Sender Friends: $senderFriends")
            Log.d("AcceptRequest", "After Modification: User Incoming Requests: $userIncomingRequests, Sender Outgoing Requests: $senderOutgoingRequests")

            // Update Firestore
            transaction.update(userRef, "friends", userFriends)
            transaction.update(senderRef, "friends", senderFriends)

            if (userIncomingRequests.isEmpty()) {
                transaction.update(userRef, "incomingRequests", FieldValue.delete())
                Log.d("AcceptRequest", "Deleted incomingRequests from user: $userId")
            } else {
                transaction.update(userRef, "incomingRequests", userIncomingRequests)
            }

            if (senderOutgoingRequests.isEmpty()) {
                transaction.update(senderRef, "outgoingRequests", FieldValue.delete())
                Log.d("AcceptRequest", "Deleted outgoingRequests from sender: $senderId")
            } else {
                transaction.update(senderRef, "outgoingRequests", senderOutgoingRequests)
            }
        }.addOnSuccessListener {
            Log.d("AcceptRequest", "Transaction successful")
            onComplete(true)
        }.addOnFailureListener { e ->
            Log.e("AcceptRequest", "Transaction failed: ${e.message}")
            onComplete(false)
        }
    }
    fun rejectFriendRequest(userId: String, senderId: String, onComplete: (Boolean) -> Unit) {
        val userRef = firestore.collection("users").document(userId)
        val senderRef = firestore.collection("users").document(senderId)

        firestore.runTransaction { transaction ->
            val userSnapshot = transaction.get(userRef)
            val senderSnapshot = transaction.get(senderRef)

            if (!userSnapshot.exists() || !senderSnapshot.exists()) {
                throw Exception("User not found")
            }


            val userIncomingRequests = userSnapshot.get("incomingRequests") as? MutableList<String> ?: mutableListOf()
            val senderOutgoingRequests = senderSnapshot.get("outgoingRequests") as? MutableList<String> ?: mutableListOf()

            if (senderOutgoingRequests.isEmpty() || (userIncomingRequests.isNotEmpty() && senderId !in userIncomingRequests)) {
                throw Exception("Friend request not found!")
            }

            // Remove the request from lists
            userIncomingRequests.remove(senderId)
            senderOutgoingRequests.remove(userId)

            if (userIncomingRequests.isEmpty()) {
                transaction.update(userRef, "incomingRequests", FieldValue.delete())
            } else {
                transaction.update(userRef, "incomingRequests", userIncomingRequests)
            }

            if (senderOutgoingRequests.isEmpty()) {
                transaction.update(senderRef, "outgoingRequests", FieldValue.delete())
            } else {
                transaction.update(senderRef, "outgoingRequests", senderOutgoingRequests)
            }
        }.addOnSuccessListener {
            onComplete(true)
        }.addOnFailureListener {
            onComplete(false)
        }
    }

    fun removeGamingId(userId: String, onComplete: (Boolean) -> Unit) {
        val userDocRef = FirebaseFirestore.getInstance().collection("users").document(userId)

        userDocRef.update("gamingId", FieldValue.delete())
            .addOnSuccessListener { onComplete(true)
            Log.d("firestore", "Gaming Id Removed")}
            .addOnFailureListener {
                onComplete(false)
                Log.e("firestore", "Cant remove Gaming Id")
            }

    }

    fun removePendingRequest(userId: String,onComplete: (Boolean) -> Unit){
        val userRef = firestore.collection("users").document(userId)

        userRef.update("outgoingPlayingRequest",FieldValue.delete())
            .addOnSuccessListener {
                userRef.update("incomingPlayingRequest",FieldValue.delete())
                    .addOnSuccessListener {
                        onComplete(true)
                        Log.d("firestore","remove Pending request")
                    }
                    .addOnFailureListener {
                        onComplete(false)
                        Log.d("firestore"," faliled to remove Pending request")
                    }
            }
            .addOnFailureListener {
                onComplete(false)
                Log.d("firestore","failed remove Pending request")
            }

    }

    fun listenToGamingIdUpdates(userId: String, onGamingIdChanged: (String?) -> Unit) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        var lastGamingId: String? = null // Store the last gamingId

        userRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e("Firestore", "Listen failed", error)
                return@addSnapshotListener
            }

            if (snapshot != null && snapshot.exists()) {
                val updatedGamingId = snapshot.getString("gamingId")

                // Trigger only if gamingId ACTUALLY changes
                if (updatedGamingId != lastGamingId) {
                    lastGamingId = updatedGamingId
                    Log.d("Firestore", "Gaming ID updated: $updatedGamingId")
                    onGamingIdChanged(updatedGamingId) // Callback function
                } else {
                    Log.d("Firestore", "Gaming ID is the same, ignoring update")
                }
            }
        }
    }

    fun updateGamingId(userId: String, newGamingId: String,onSuccess:() ->Unit) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        userRef.update("gamingId", newGamingId)
            .addOnSuccessListener {
                onSuccess()
                Log.d("Firestore", "Gaming ID updated successfully")
            }
            .addOnFailureListener { e ->
                Log.e("This is the function", "Error updating Gaming ID", e)
            }
    }

    fun updateUserStatus(userId: String, status: String,onSuccess:() ->Unit) {
        val db = FirebaseFirestore.getInstance()
        val userRef = db.collection("users").document(userId)

        userRef.update("status",status )
            .addOnSuccessListener {
                onSuccess()
                Log.d("Firestore", "Succesfully Updated User Status")
            }
            .addOnFailureListener { e ->
                Log.e("Firestore", "Error updating User Status")
            }
    }


    fun fetchFriendList(userId: String,onResult:(List<String>)->Unit){
        val userRef = firestore.collection("users").document(userId)
        userRef.addSnapshotListener(){ document,_ ->
            if (document == null || !document.exists()) {
                onResult(emptyList())
                return@addSnapshotListener
            }
            val friends = document.get("friends") as? List<String> ?: emptyList()
            onResult(friends)
        }
    }
    fun fetchUserName(userId: String,onResult:(String)->Unit){
        val userRef = firestore.collection("users").document(userId)
        userRef.addSnapshotListener(){ document,_ ->
            if (document == null || !document.exists()) {
                onResult("Error")
                return@addSnapshotListener
            }
            val userName = document.get("userName") as? String ?: "Unknown"
            onResult(userName)
        }
    }
    fun fetchUserProfile(userId: String,onComplete: (String) -> Unit){
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener { document ->
            if(document.exists()){
                val profilePic = document.getString("profilePicture")
                profilePic?.let {
                    onComplete(profilePic)
                }
            }
            else
                onComplete("")
        }
    }
    fun fetchUserUniqueId(userId: String,onComplete: (String) -> Unit){
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener { document ->
            if(document.exists()){
                val profilePic = document.getString("uniqueID")
                profilePic?.let {
                    onComplete(profilePic)
                }
            }
            else
                onComplete("")
        }
    }
    fun updateWins(userId: String , onComplete :(Boolean) -> Unit) {
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener {document ->
            if (document == null || !document.exists()) {
                onComplete(false)
            }
            var wins = document.getLong("wins")?.toInt()
            wins?.let{
                wins += 1
            }
            userRef.update("wins", wins)
            onComplete(true)
        }.addOnFailureListener{
            onComplete(false)
        }
    }
    fun updateLoss(userId: String,  onComplete :(Boolean) -> Unit) {
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener {document ->
            if (document == null || !document.exists()) {
                onComplete(false)
            }
            var losses = document.getLong("losses")?.toInt()
            losses?.let{
                losses += 1
            }
            userRef.update("losses", losses)
            onComplete(true)
        }.addOnFailureListener{
            onComplete(false)
        }
    }
    fun updateDraw(userId: String,  onComplete :(Boolean) -> Unit) {
        val userRef = firestore.collection("users").document(userId)

        userRef.get().addOnSuccessListener {document ->
            if (document == null || !document.exists()) {
                onComplete(false)
            }
            var draws = document.getLong("draws")?.toInt()
            draws?.let{
                draws += 1
            }
            userRef.update("draws", draws)
            onComplete(true)
        }.addOnFailureListener{
            onComplete(false)
        }
    }

    fun fetchFriendsStatus(userId: String, onResult:(List<FriendStatus>) -> Unit): ListenerRegistration {
        val userRef = firestore.collection("users").document(userId)


        return userRef.addSnapshotListener(){ document,_ ->
            if (document == null || !document.exists()) {
                onResult(emptyList())
                return@addSnapshotListener
            }


            val friends = document.get("friends") as? List<String> ?: emptyList()

            if(friends.isNotEmpty()){
                firestore.collection("users")
                    .whereIn("userId", friends)
                    .addSnapshotListener { snapshots, _ ->
                        val friendList = snapshots?.documents?.map { doc ->
                            FriendStatus(
                                userId = doc.getString("userId") ?: "",
                                name = doc.getString("userName") ?: "",
                                status = doc.getString("status") ?: "offline"
                            )

                        } ?: emptyList()
                        onResult(friendList)
                    }
            }
            else{
                onResult(emptyList())
            }
        }
    }

    fun fetchIncomingFriendsStatus(userId: String, onResult: (List<FriendStatus>) -> Unit): ListenerRegistration {
        val userRef = firestore.collection("users").document(userId)

        // Attach a real-time listener to the user's document
        return userRef.addSnapshotListener { document, _ ->
            if (document == null || !document.exists()) {
                onResult(emptyList())
                return@addSnapshotListener
            }

            val friends = document.get("incomingRequests") as? List<String> ?: emptyList()

            if (friends.isNotEmpty()) {
                firestore.collection("users")
                    .whereIn("userId", friends)
                    .addSnapshotListener { snapshots, _ ->
                        val friendList = snapshots?.documents?.map { doc ->
                            FriendStatus(
                                userId = doc.getString("userId") ?: "",
                                name = doc.getString("userName") ?: "",
                                status = doc.getString("status") ?: "offline"
                            )
                        } ?: emptyList()
                        onResult(friendList)
                    }
            } else {
                onResult(emptyList())
            }
        }
    }

    fun fetchIncomingPlayingRequestFriendStatus(userId: String, onResult: (List<FriendStatus>) -> Unit): ListenerRegistration {
        val userRef = firestore.collection("users").document(userId)

        // Attach a real-time listener to the user's document
        return userRef.addSnapshotListener { document, _ ->
            if (document == null || !document.exists()) {
                onResult(emptyList())
                return@addSnapshotListener
            }

            val friends = document.get("incomingPlayingRequest") as? List<String> ?: emptyList()

            if (friends.isNotEmpty()) {
                firestore.collection("users")
                    .whereIn("userId", friends)
                    .addSnapshotListener { snapshots, _ ->
                        val friendList = snapshots?.documents?.map { doc ->
                            FriendStatus(
                                userId = doc.getString("userId") ?: "",
                                name = doc.getString("userName") ?: "",
                                status = doc.getString("status") ?: "offline"
                            )
                        } ?: emptyList()
                        onResult(friendList)
                    }
            } else {
                onResult(emptyList())
            }
        }
    }


    fun fetchTopFiveScore(onResult:(List<Score>) -> Unit) {
        val userRef = firestore.collection("users").orderBy("wins", Query.Direction.DESCENDING).limit(5)

        userRef.addSnapshotListener { value, error ->
            if (error != null) {
                Log.e("Firestore", "Error fetching users: ${error.message}", error)
                onResult(listOf())
                return@addSnapshotListener
            }

            val friendsList = value?.documents?.mapNotNull { document ->
                Score(
                    userName = document.getString("userName"),
                    wins = document.getLong("wins")?.toInt() ?: 0
                )
            } ?: emptyList()

            onResult(friendsList)
        }
    }

    fun fetchTopScore(onResult:(List<Score>) -> Unit) {
        val userRef = firestore.collection("users").orderBy("wins", Query.Direction.DESCENDING)

        userRef.addSnapshotListener { value, error ->
            if (error != null) {
                Log.e("Firestore", "Error fetching users: ${error.message}", error)
                onResult(listOf())
                return@addSnapshotListener
            }

            val friendsList = value?.documents?.mapNotNull { document ->
                Score(
                    userName = document.getString("userName"),
                    wins = document.getLong("wins")?.toInt() ?: 0
                )
            } ?: emptyList()

            onResult(friendsList)
        }
    }


    fun fetchUserGamingStatus(userId: String, onResult: (UserGamingStatus?) -> Unit) {

        val userRef = firestore.collection("users").document(userId)
        Log.d("Finding Error",userId)

        userRef.get().addOnSuccessListener { document ->
            if (document.exists()) {
                val status = UserGamingStatus(
                    uniqueId = document.getString("uniqueId") ?: "",
                    userName = document.getString("userName") ?: "",
                    status = document.getString("status"),
                    wins = document.getLong("wins")?.toInt() ?: 0,  // Fixed assignment
                    draw = document.getLong("draws")?.toInt() ?: 0,  // Fixed assignment
                    losses = document.getLong("losses")?.toInt() ?: 0,  // Fixed type
                    friendsList = document.get("friends") as? List<String> ?: emptyList() // Use List<String>
                )

                onResult(status)  // Return the result via callback
            } else {
                onResult(null) // If user doesn't exist, return null
            }
        }.addOnFailureListener { exception ->
            Log.e("Firestore", "Error fetching user status", exception)
            onResult(null)
        }
    }



}