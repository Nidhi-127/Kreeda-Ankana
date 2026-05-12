package com.kreeda.ankana.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.kreeda.ankana.data.model.Challenge
import com.kreeda.ankana.data.model.ChallengeReply
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import android.app.Activity

class FirebaseRepository {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val challengesRef = db.collection("challenges")

    fun getAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun getCurrentUser() = auth.currentUser

    fun logout() {
        auth.signOut()
    }

    fun verifyPhoneNumber(
        phoneNumber: String,
        activity: Activity,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    suspend fun signInWithCredential(credential: com.google.firebase.auth.PhoneAuthCredential): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: throw Exception("Sign in failed - no user returned")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Login failed")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: throw Exception("Signup failed")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val user = result.user ?: throw Exception("Google sign in failed")
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getChallengesRealtime(): Flow<List<Challenge>> = callbackFlow {
        val listener = challengesRef
            .orderBy("postedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val challenges = snapshot?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        Challenge(
                            id = doc.id,
                            teamName = data["teamName"] as? String ?: "",
                            villageName = data["villageName"] as? String ?: "",
                            sport = data["sport"] as? String ?: "CRICKET",
                            message = data["message"] as? String ?: "",
                            scheduledDate = data["scheduledDate"] as? String ?: "",
                            scheduledTime = data["scheduledTime"] as? String ?: "",
                            groundName = data["groundName"] as? String ?: "",
                            playerCount = data["playerCount"] as? String ?: "",
                            status = data["status"] as? String ?: "OPEN",
                            isHighStakes = data["isHighStakes"] as? Boolean ?: false,
                            postedAt = data["postedAt"] as? Long ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(challenges)
            }
        awaitClose { listener.remove() }
    }

    suspend fun postChallenge(challenge: Challenge): Result<String> {
        return try {
            val data = hashMapOf(
                "teamName" to challenge.teamName,
                "villageName" to challenge.villageName,
                "sport" to challenge.sport,
                "message" to challenge.message,
                "scheduledDate" to challenge.scheduledDate,
                "scheduledTime" to challenge.scheduledTime,
                "groundName" to challenge.groundName,
                "playerCount" to challenge.playerCount,
                "status" to challenge.status,
                "isHighStakes" to challenge.isHighStakes,
                "postedAt" to System.currentTimeMillis()
            )
            val ref = challengesRef.add(data).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun postReply(challengeId: String, reply: ChallengeReply): Result<Unit> {
        return try {
            val replyData = hashMapOf(
                "teamName" to reply.teamName,
                "message" to reply.message,
                "postedAt" to System.currentTimeMillis()
            )
            challengesRef.document(challengeId)
                .collection("replies")
                .add(replyData)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun acceptChallenge(challengeId: String, acceptingTeam: String): Result<Unit> {
        return try {
            challengesRef.document(challengeId)
                .update("status", "ACCEPTED", "acceptedBy", acceptingTeam)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
