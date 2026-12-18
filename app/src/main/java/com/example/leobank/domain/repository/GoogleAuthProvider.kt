package com.example.leobank.domain.repository

interface GoogleAuthProvider {
    suspend fun signIn(activityContext: Any): Result<String>
    suspend fun signOut()
}
