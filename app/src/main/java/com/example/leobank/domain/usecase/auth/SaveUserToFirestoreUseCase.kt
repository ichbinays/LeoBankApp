package com.example.leobank.domain.usecase.auth

import com.example.leobank.domain.repository.AuthRepository
import javax.inject.Inject

class SaveUserToFirestoreUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        uid: String,
        email: String,
        name: String,
        phone: String,
        photoUrl: String,
        cardHolderName: String = ""
    ): Result<Unit> {
        return authRepository.saveUserToFirestore(uid, email, name, phone, photoUrl, cardHolderName)
    }
}
