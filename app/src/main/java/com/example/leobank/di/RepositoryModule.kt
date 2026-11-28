package com.example.leobank.di

import com.example.leobank.data.repository.AuthRepositoryImpl
import com.example.leobank.data.repository.BankRepositoryImpl
import com.example.leobank.data.repository.EdvRepositoryImpl
import com.example.leobank.data.repository.SavingsRepositoryImpl
import com.example.leobank.data.repository.SessionRepositoryImpl
import com.example.leobank.domain.repository.AuthRepository
import com.example.leobank.domain.repository.BankRepository
import com.example.leobank.domain.repository.EdvRepository
import com.example.leobank.domain.repository.GoogleAuthProvider
import com.example.leobank.domain.repository.SavingsRepository
import com.example.leobank.domain.repository.SessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindBankRepository(
        bankRepositoryImpl: BankRepositoryImpl
    ): BankRepository

    @Binds
    @Singleton
    abstract fun bindSavingsRepository(
        savingsRepositoryImpl: SavingsRepositoryImpl
    ): SavingsRepository

    @Binds
    @Singleton
    abstract fun bindTreasureRepository(
        savingsRepositoryImpl: SavingsRepositoryImpl
    ): com.example.leobank.domain.repository.TreasureRepository

    @Binds
    @Singleton
    abstract fun bindEdvRepository(
        edvRepositoryImpl: EdvRepositoryImpl
    ): EdvRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        sessionRepositoryImpl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindInvestRepository(
        investRepositoryImpl: com.example.leobank.data.repository.InvestRepositoryImpl
    ): com.example.leobank.domain.repository.InvestRepository

    @Binds
    @Singleton
    abstract fun bindGoogleAuthProvider(
        googleAuthClient: com.example.leobank.data.auth.GoogleAuthClient
    ): GoogleAuthProvider
}
