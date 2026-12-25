package com.example.leobank.domain.repository

import com.example.leobank.domain.model.User

interface AuthRepository {
    suspend fun signInWithGoogleToken(idToken: String): Result<User?>
    suspend fun getUserByPhone(phone: String): Result<User?>
    suspend fun getUserByEmail(email: String): Result<User?>
    suspend fun saveUserToFirestore(uid: String, email: String, name: String, phone: String, photoUrl: String, cardHolderName: String = ""): Result<Unit>
    fun getCurrentUser(): User?
    fun signOut()
}
