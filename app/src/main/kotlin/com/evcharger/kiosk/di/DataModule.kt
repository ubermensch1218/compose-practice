package com.evcharger.kiosk.di

import com.evcharger.kiosk.data.repository.AuthRepositoryImpl
import com.evcharger.kiosk.data.repository.ChargerRepositoryImpl
import com.evcharger.kiosk.data.repository.ChargingRepositoryImpl
import com.evcharger.kiosk.data.repository.PaymentRepositoryImpl
import com.evcharger.kiosk.domain.repository.AuthRepository
import com.evcharger.kiosk.domain.repository.ChargerRepository
import com.evcharger.kiosk.domain.repository.ChargingRepository
import com.evcharger.kiosk.domain.repository.PaymentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindChargerRepository(impl: ChargerRepositoryImpl): ChargerRepository

    @Binds
    @Singleton
    abstract fun bindChargingRepository(impl: ChargingRepositoryImpl): ChargingRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPaymentRepository(impl: PaymentRepositoryImpl): PaymentRepository
}
