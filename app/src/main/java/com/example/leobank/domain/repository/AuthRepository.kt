package com.example.leobank.domain.repository

import com.example.leobank.domain.model.User

interface AuthRepository {
    suspend fun signInWithGoogleToken(idToken: String): Result<User?>
    suspend fun getUserByPhone(phone: String): Result<User?>
    fun getCurrentUser(): User?
    fun signOut()
}
