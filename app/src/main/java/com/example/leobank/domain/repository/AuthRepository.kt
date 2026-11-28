package com.example.leobank.domain.repository

import android.app.Activity
import com.example.leobank.domain.model.User

interface AuthRepository {
    suspend fun signInWithGoogleToken(idToken: String): Result<User?>
    suspend fun verifyPhoneNumber(
        phone: String,
        activity: Activity,
        onCodeSent: (verificationId: String) -> Unit,
        onVerificationCompleted: () -> Unit,
        onError: (Exception) -> Unit
    )
    suspend fun signInWithPhoneOtp(verificationId: String, code: String): Result<User?>
    suspend fun getUserByPhone(phone: String): Result<User?>
    suspend fun getUserByEmail(email: String): Result<User?>
    suspend fun saveUserToFirestore(uid: String, email: String, name: String, phone: String, photoUrl: String): Result<Unit>
    fun getCurrentUser(): User?
    fun signOut()
}
