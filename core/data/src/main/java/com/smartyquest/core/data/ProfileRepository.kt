package com.smartyquest.core.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.smartyquest.core.model.Profile
import com.smartyquest.core.model.GradeLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface ProfileRepository {
    fun getProfiles(): Flow<List<Profile>>
    fun getActiveProfile(): Flow<Profile?>
    suspend fun saveProfile(profile: Profile)
    suspend fun selectProfile(profileId: String?)
    suspend fun deleteProfile(profileId: String)
}

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "smarty_quest_prefs")

class ProfileRepositoryImpl(private val context: Context) : ProfileRepository {

    companion object {
        private val KEY_PROFILES = stringSetPreferencesKey("profiles")
        private val KEY_ACTIVE_PROFILE_ID = stringPreferencesKey("active_profile_id")
    }

    override fun getProfiles(): Flow<List<Profile>> {
        return context.dataStore.data.map { preferences ->
            val rows = preferences[KEY_PROFILES] ?: emptySet()
            rows.mapNotNull { it.toProfile() }
        }
    }

    override fun getActiveProfile(): Flow<Profile?> {
        return context.dataStore.data.map { preferences ->
            val activeId = preferences[KEY_ACTIVE_PROFILE_ID] ?: return@map null
            val rows = preferences[KEY_PROFILES] ?: emptySet()
            val profiles = rows.mapNotNull { it.toProfile() }
            profiles.firstOrNull { it.id == activeId }
        }
    }

    override suspend fun saveProfile(profile: Profile) {
        context.dataStore.edit { preferences ->
            val currentRows = preferences[KEY_PROFILES] ?: emptySet()
            val profiles = currentRows.mapNotNull { it.toProfile() }.toMutableList()
            
            val index = profiles.indexOfFirst { it.id == profile.id }
            if (index >= 0) {
                profiles[index] = profile
            } else {
                profiles.add(profile)
            }

            preferences[KEY_PROFILES] = profiles.map { it.toRowString() }.toSet()
        }
    }

    override suspend fun selectProfile(profileId: String?) {
        context.dataStore.edit { preferences ->
            if (profileId == null) {
                preferences.remove(KEY_ACTIVE_PROFILE_ID)
            } else {
                preferences[KEY_ACTIVE_PROFILE_ID] = profileId
            }
        }
    }

    override suspend fun deleteProfile(profileId: String) {
        context.dataStore.edit { preferences ->
            val currentRows = preferences[KEY_PROFILES] ?: emptySet()
            val profiles = currentRows.mapNotNull { it.toProfile() }.filter { it.id != profileId }
            preferences[KEY_PROFILES] = profiles.map { it.toRowString() }.toSet()

            val activeId = preferences[KEY_ACTIVE_PROFILE_ID]
            if (activeId == profileId) {
                preferences.remove(KEY_ACTIVE_PROFILE_ID)
            }
        }
    }
}

private fun Profile.toRowString(): String {
    val stickerStr = if (stickers.isEmpty()) "NONE" else stickers.joinToString("|")
    return listOf(
        id,
        name.replace(",", "\\,"),
        gradeLevel.name,
        themeName,
        stickerStr,
        isPremium.toString(),
        completedLessons.toString(),
        mathScore.toString(),
        readingScore.toString(),
        logicScore.toString()
    ).joinToString(",")
}

private fun String.toProfile(): Profile? {
    try {
        val parts = this.split("(?<!\\\\),".toRegex())
        if (parts.size < 10) return null
        val id = parts[0]
        val name = parts[1].replace("\\,", ",")
        val gradeLevel = GradeLevel.valueOf(parts[2])
        val themeName = parts[3]
        val stickerStr = parts[4]
        val stickers = if (stickerStr == "NONE") emptySet() else stickerStr.split("|").toSet()
        val isPremium = parts[5].toBoolean()
        val completedLessons = parts[6].toInt()
        val mathScore = parts[7].toInt()
        val readingScore = parts[8].toInt()
        val logicScore = parts[9].toInt()
        return Profile(id, name, gradeLevel, themeName, stickers, isPremium, completedLessons, mathScore, readingScore, logicScore)
    } catch (e: Exception) {
        return null
    }
}
