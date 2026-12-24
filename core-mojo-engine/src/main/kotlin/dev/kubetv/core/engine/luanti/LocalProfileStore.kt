package dev.kubetv.core.engine.luanti

import android.content.Context
import dev.kubetv.core.model.LocalPlayerProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

/**
 * Persists real local/offline player profiles on device using SharedPreferences + JSON.
 * No remote accounts, OAuth, or passwords are used.
 */
class LocalProfileStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _profiles = MutableStateFlow(loadProfiles())
    val profiles: StateFlow<List<LocalPlayerProfile>> = _profiles.asStateFlow()

    private val _activeProfileId = MutableStateFlow(loadActiveProfileId())
    val activeProfileId: StateFlow<String> = _activeProfileId.asStateFlow()

    fun addProfile(rawName: String, preferredGame: String = "Mineclonia"): LocalPlayerProfile {
        val cleanName = rawName.trim().ifEmpty { "Jugador ${_profiles.value.size + 1}" }.take(20)
        val palette = listOf(0xFF39D98A, 0xFF56CCF2, 0xFFFFB74D, 0xFF9B8CFF, 0xFFFF6B9D)
        val profile = LocalPlayerProfile(
            id = UUID.randomUUID().toString(),
            displayName = cleanName,
            preferredGameName = preferredGame,
            accentHex = palette[_profiles.value.size % palette.size],
        )
        val updated = _profiles.value + profile
        saveProfiles(updated)
        setActiveProfile(profile.id)
        return profile
    }

    fun setActiveProfile(id: String) {
        if (_profiles.value.any { it.id == id }) {
            _activeProfileId.value = id
            prefs.edit().putString(KEY_ACTIVE_ID, id).apply()
        }
    }

    fun deleteProfile(id: String) {
        if (_profiles.value.size <= 1) return
        val updated = _profiles.value.filterNot { it.id == id }
        saveProfiles(updated)
        if (_activeProfileId.value == id) {
            setActiveProfile(updated.first().id)
        }
    }

    private fun loadProfiles(): List<LocalPlayerProfile> {
        val raw = prefs.getString(KEY_PROFILES, null)
        if (!raw.isNullOrBlank()) {
            runCatching {
                val decoded = json.decodeFromString<List<LocalPlayerProfile>>(raw)
                if (decoded.isNotEmpty()) return decoded
            }
        }
        val defaults = listOf(
            LocalPlayerProfile(
                id = "local-player-1",
                displayName = "Jugador TV",
                preferredGameName = "Mineclonia",
                accentHex = 0xFF39D98A,
            ),
            LocalPlayerProfile(
                id = "local-guest",
                displayName = "Invitado",
                preferredGameName = "Minetest Game",
                accentHex = 0xFF56CCF2,
            ),
        )
        prefs.edit()
            .putString(KEY_PROFILES, json.encodeToString(defaults))
            .putString(KEY_ACTIVE_ID, defaults.first().id)
            .apply()
        return defaults
    }

    private fun loadActiveProfileId(): String {
        val saved = prefs.getString(KEY_ACTIVE_ID, null)
        val list = _profiles.value
        return if (saved != null && list.any { it.id == saved }) saved else list.first().id
    }

    private fun saveProfiles(list: List<LocalPlayerProfile>) {
        _profiles.value = list
        prefs.edit().putString(KEY_PROFILES, json.encodeToString(list)).apply()
    }

    companion object {
        private const val PREFS_NAME = "kubetv_local_profiles"
        private const val KEY_PROFILES = "profiles_json"
        private const val KEY_ACTIVE_ID = "active_profile_id"
    }
}
