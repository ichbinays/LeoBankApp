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
            val digits = phone.filter { it.isDigit() }
            val shortDigits = if (digits.startsWith("994")) digits.substring(3) else digits
            val possiblePhones = listOf(
                phone,
                phone.replace(" ", ""),
                digits,
                shortDigits,
                "0$shortDigits",
                "+994$shortDigits",
                "+994 $shortDigits"
            ).filter { it.isNotEmpty() }.distinct()

            val snapshot = firestore.collection("users")
                .whereIn("phone", possiblePhones.take(10))
                .get()
                .await()

            val doc = snapshot.documents.firstOrNull()
            if (doc != null) {
                val user = User(
                    uid = doc.id,
                    email = doc.getString("email"),
                    displayName = doc.getString("name"),
                    photoUrl = doc.getString("profileImageUrl"),
                    phone = doc.getString("phone")
                )
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserByEmail(email: String): Result<User?> {
        return try {
            val snapshot = firestore.collection("users")
                .whereEqualTo("email", email)
                .get()
                .await()

            val doc = snapshot.documents.firstOrNull()
            if (doc != null) {
                val user = User(
                    uid = doc.id,
                    email = doc.getString("email"),
                    displayName = doc.getString("name"),
                    photoUrl = doc.getString("profileImageUrl"),
                    phone = doc.getString("phone")
                )
                Result.success(user)
            } else {
                Result.success(null)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveUserToFirestore(
        uid: String,
        email: String,
        name: String,
        phone: String,
        photoUrl: String
    ): Result<Unit> {
        return try {
            val userData = hashMapOf(
                "uid" to uid,
                "email" to email,
                "name" to name,
                "phone" to phone,
                "profileImageUrl" to photoUrl
            )
            firestore.collection("users").document(uid).set(userData).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): User? = firebaseAuth.currentUser?.toDomain()

    override fun signOut() {
        firebaseAuth.signOut()
    }
}
