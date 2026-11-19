package com.example.leobank.domain.usecase.auth

import com.example.leobank.domain.model.User
import com.example.leobank.domain.repository.AuthRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): User? {
        return authRepository.getCurrentUser()
    }
}
