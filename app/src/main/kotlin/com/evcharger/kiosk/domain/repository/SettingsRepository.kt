package com.evcharger.kiosk.domain.repository

import com.evcharger.kiosk.domain.model.AudioSettings
import com.evcharger.kiosk.domain.model.DisplaySettings
import com.evcharger.kiosk.domain.model.NetworkStatus

interface SettingsRepository {

    suspend fun getDisplaySettings(): Result<DisplaySettings>

    suspend fun saveDisplaySettings(settings: DisplaySettings): Result<Unit>

    suspend fun getAudioSettings(): Result<AudioSettings>

    suspend fun saveAudioSettings(settings: AudioSettings): Result<Unit>

    suspend fun getNetworkStatus(): Result<NetworkStatus>

    suspend fun changeAdminPassword(
        currentPassword: String,
        newPassword: String
    ): Result<Unit>

    suspend fun resetToDefault(): Result<Unit>
}
