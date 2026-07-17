package com.smartyquest.core.data

import android.app.Activity
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import com.google.android.play.core.review.ReviewManagerFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class ReviewPromptManager(private val context: Context) {

    companion object {
        private val KEY_CORRECT_COUNT = intPreferencesKey("review_correct_count")
        private val KEY_HAS_PROMPTED = booleanPreferencesKey("review_has_prompted")
    }

    val correctCountFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_CORRECT_COUNT] ?: 0
    }

    val hasPromptedFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_HAS_PROMPTED] ?: false
    }

    suspend fun incrementCorrectCount() {
        try {
            context.dataStore.edit { prefs ->
                val current = prefs[KEY_CORRECT_COUNT] ?: 0
                prefs[KEY_CORRECT_COUNT] = current + 1
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun shouldShowPrompt(): Boolean {
        return try {
            val count = correctCountFlow.first()
            val prompted = hasPromptedFlow.first()
            count >= 5 && !prompted
        } catch (e: Exception) {
            false
        }
    }

    suspend fun markPrompted() {
        try {
            context.dataStore.edit { prefs ->
                prefs[KEY_HAS_PROMPTED] = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun launchReviewFlow(activity: Activity) {
        try {
            val manager = ReviewManagerFactory.create(activity)
            val request = manager.requestReviewFlow()
            request.addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val reviewInfo = task.result
                    manager.launchReviewFlow(activity, reviewInfo)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
