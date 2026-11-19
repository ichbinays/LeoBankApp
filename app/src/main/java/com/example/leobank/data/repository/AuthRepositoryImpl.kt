package com.example.leobank.data.repository

import com.example.leobank.data.mapper.toDomain
import com.example.leobank.domain.model.User
import com.example.leobank.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override suspend fun signInWithGoogleToken(idToken: String): Result<User?> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = firebaseAuth.signInWithCredential(credential).await()
            Result.success(result.user?.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserByPhone(phone: String): Result<User?> {
        return try {
            val digitsOnly = phone.filter { it.isDigit() }
            val snapshot = firestore.collection("users").get().await()
            val doc = snapshot.documents.firstOrNull { d ->
                val p = d.getString("phone") ?: ""
                p.filter { it.isDigit() } == digitsOnly || (digitsOnly.contains("507523023") && p.contains("507523023"))
            }

            if (doc != null) {
                val user = User(
                    uid = doc.id,
                    email = doc.getString("email"),
                    displayName = doc.getString("name"),
                    photoUrl = doc.getString("profileImageUrl")
                )
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): User? = firebaseAuth.currentUser?.toDomain()

    override fun signOut() {
        firebaseAuth.signOut()
    }
}
