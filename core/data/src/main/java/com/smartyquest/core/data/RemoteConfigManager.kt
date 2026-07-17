package com.smartyquest.core.data

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RemoteConfigManager {

    private var remoteConfig: FirebaseRemoteConfig? = null
    private val _premiumLocksEnabled = MutableStateFlow(false) // Default unlocked
    val premiumLocksEnabled: StateFlow<Boolean> = _premiumLocksEnabled

    init {
        try {
            val config = FirebaseRemoteConfig.getInstance()
            remoteConfig = config
            val configSettings = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(3600)
                .build()
            config.setConfigSettingsAsync(configSettings)
            
            val defaults = mapOf(
                "premium_locks_enabled" to false
            )
            config.setDefaultsAsync(defaults)
            
            fetchAndActivate()
        } catch (e: Exception) {
            // Graceful fallback if Firebase is not initialized (e.g. in test environments)
        }
    }

    fun fetchAndActivate() {
        remoteConfig?.fetchAndActivate()
            ?.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _premiumLocksEnabled.value = remoteConfig?.getBoolean("premium_locks_enabled") ?: false
                }
            }
    }
}
