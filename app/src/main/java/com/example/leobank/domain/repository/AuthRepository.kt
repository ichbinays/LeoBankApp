package com.example.leobank.domain.repository

import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    suspend fun signInWithCredential(credential: AuthCredential): Result<FirebaseUser?>
    fun getCurrentUser(): FirebaseUser?
    fun signOut()
}
