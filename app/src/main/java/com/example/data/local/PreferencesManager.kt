package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SchoolSettings
import com.example.data.model.ThemePreference
import com.example.data.model.UserRole
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lh_quran_prefs")

class PreferencesManager(private val context: Context) {
    private object Keys {
        val APP_NAME = stringPreferencesKey("app_name")
        val SCHOOL_NAME = stringPreferencesKey("school_name")
        val SLOGAN = stringPreferencesKey("slogan")
        val LOGO_URI = stringPreferencesKey("logo_uri")
        val THEME_PREF = stringPreferencesKey("theme_pref")
        val ACTIVE_ROLE = stringPreferencesKey("active_role")
        val VOICE_CONSENT = booleanPreferencesKey("voice_consent_accepted")
    }

    val settingsFlow: Flow<SchoolSettings> = context.dataStore.data.map { prefs ->
        val themeName = prefs[Keys.THEME_PREF] ?: ThemePreference.LIGHT.name
        val roleName = prefs[Keys.ACTIVE_ROLE] ?: UserRole.SISWA.name
        SchoolSettings(
            appName = prefs[Keys.APP_NAME] ?: "LH QURAN AI",
            schoolName = prefs[Keys.SCHOOL_NAME] ?: "SMP ISLAM TERPADU LUKMANUL HAKIM",
            slogan = prefs[Keys.SLOGAN] ?: "Qur'ani, Cerdas, Berakhlak Mulia",
            logoUri = prefs[Keys.LOGO_URI] ?: "",
            themePreference = ThemePreference.entries.firstOrNull { it.name == themeName }
                ?: ThemePreference.LIGHT,
            activeRole = UserRole.entries.firstOrNull { it.name == roleName }
                ?: UserRole.SISWA,
            voiceConsentAccepted = prefs[Keys.VOICE_CONSENT] ?: false
        )
    }

    suspend fun updateSchoolIdentity(appName: String, schoolName: String, slogan: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.APP_NAME] = appName.trim().ifBlank { "LH QURAN AI" }
            prefs[Keys.SCHOOL_NAME] = schoolName.trim().ifBlank { "SMP ISLAM TERPADU LUKMANUL HAKIM" }
            prefs[Keys.SLOGAN] = slogan.trim().ifBlank { "Qur'ani, Cerdas, Berakhlak Mulia" }
        }
    }

    suspend fun updateLogoUri(uriString: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LOGO_URI] = uriString
        }
    }

    suspend fun updateTheme(preference: ThemePreference) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_PREF] = preference.name
        }
    }

    suspend fun updateRole(role: UserRole) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_ROLE] = role.name
        }
    }

    suspend fun setVoiceConsentAccepted(accepted: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.VOICE_CONSENT] = accepted
        }
    }
}
