package com.smartyquest.core.data

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics

class ComplianceAnalytics(private val context: Context) {

    private var firebaseAnalytics: FirebaseAnalytics? = null
    private var crashlytics: FirebaseCrashlytics? = null

    init {
        initializeCompliance()
    }

    private fun initializeCompliance() {
        try {
            firebaseAnalytics = FirebaseAnalytics.getInstance(context).apply {
                setAnalyticsCollectionEnabled(true)
            }
            crashlytics = FirebaseCrashlytics.getInstance().apply {
                setCrashlyticsCollectionEnabled(true)
            }
        } catch (e: Exception) {
            // Catch for testing/uninitialized Firebase environment
        }
    }

    fun logEvent(name: String, params: Map<String, Any>) {
        val bundle = Bundle()
        params.forEach { (key, value) ->
            when (value) {
                is String -> bundle.putString(key, value)
                is Int -> bundle.putInt(key, value)
                is Long -> bundle.putLong(key, value)
                is Double -> bundle.putDouble(key, value)
                is Boolean -> bundle.putBoolean(key, value)
            }
        }
        firebaseAnalytics?.logEvent(name, bundle)
    }

    fun logNonPiiCrash(message: String) {
        crashlytics?.log(message)
    }

    fun recordException(throwable: Throwable) {
        crashlytics?.recordException(throwable)
    }
}
