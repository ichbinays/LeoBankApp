package com.example.leobank.data.repository

import com.example.leobank.data.mapper.toDomain
import com.example.leobank.domain.model.User
import com.example.leobank.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

import com.google.firebase.firestore.SetOptions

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
            if (digits.isEmpty()) return Result.success(null)

            val shortDigits = if (digits.startsWith("994")) digits.substring(3) else if (digits.startsWith("0")) digits.substring(1) else digits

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

            var doc = snapshot.documents.firstOrNull()

            if (doc == null) {
                val allUsersSnap = firestore.collection("users").get().await()
                doc = allUsersSnap.documents.firstOrNull { d ->
                    val dPhone = d.getString("phone")
                        ?: d.getString("phoneNumber")
                        ?: d.getString("userPhone")
                        ?: ""
                    val dDigits = dPhone.filter { it.isDigit() }
                    dDigits.endsWith(shortDigits) || (shortDigits.isNotEmpty() && dDigits == digits)
                }
            }

            if (doc != null) {
                val uidVal = doc.getString("uid")?.takeIf { it.isNotEmpty() } ?: doc.id
                val nameVal = doc.getString("name")
                    ?: doc.getString("displayName")
                    ?: doc.getString("userName")
                    ?: ""
                val photoVal = doc.getString("profileImageUrl")
                    ?: doc.getString("photoUrl")
                    ?: ""
                val emailVal = doc.getString("email")
                    ?: doc.getString("userEmail")
                    ?: ""
                val phoneVal = doc.getString("phone")
                    ?: doc.getString("phoneNumber")
                    ?: doc.getString("userPhone")
                    ?: phone
                val cardHolderVal = doc.getString("cardHolderName") ?: ""

                val user = User(
                    uid = uidVal,
                    email = emailVal,
                    displayName = nameVal,
                    photoUrl = photoVal,
                    phone = phoneVal,
                    cardHolderName = cardHolderVal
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
            val trimmedEmail = email.trim()
            if (trimmedEmail.isEmpty()) return Result.success(null)

            val snapshot = firestore.collection("users")
                .whereEqualTo("email", trimmedEmail)
                .get()
                .await()

            var doc = snapshot.documents.firstOrNull()

            if (doc == null) {
                val allUsersSnap = firestore.collection("users").get().await()
                doc = allUsersSnap.documents.firstOrNull { d ->
                    val dEmail = d.getString("email") ?: d.getString("userEmail") ?: ""
                    dEmail.equals(trimmedEmail, ignoreCase = true)
                }
            }

            if (doc != null) {
                val uidVal = doc.getString("uid")?.takeIf { it.isNotEmpty() } ?: doc.id
                val nameVal = doc.getString("name")
                    ?: doc.getString("displayName")
                    ?: doc.getString("userName")
                    ?: ""
                val photoVal = doc.getString("profileImageUrl")
                    ?: doc.getString("photoUrl")
                    ?: ""
                val emailVal = doc.getString("email")
                    ?: doc.getString("userEmail")
                    ?: trimmedEmail
                val phoneVal = doc.getString("phone")
                    ?: doc.getString("phoneNumber")
                    ?: doc.getString("userPhone")
                    ?: ""
                val cardHolderVal = doc.getString("cardHolderName") ?: ""

                val user = User(
                    uid = uidVal,
                    email = emailVal,
                    displayName = nameVal,
                    photoUrl = photoVal,
                    phone = phoneVal,
                    cardHolderName = cardHolderVal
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
        photoUrl: String,
        cardHolderName: String
    ): Result<Unit> {
        return try {
            val userData = mutableMapOf<String, Any>()
            userData["uid"] = uid
            if (email.isNotEmpty()) userData["email"] = email
            if (name.isNotEmpty()) userData["name"] = name
            if (phone.isNotEmpty()) userData["phone"] = phone
            if (photoUrl.isNotEmpty()) userData["profileImageUrl"] = photoUrl
            if (cardHolderName.isNotEmpty()) userData["cardHolderName"] = cardHolderName

            firestore.collection("users").document(uid).set(userData, SetOptions.merge()).await()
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
