package com.tcprivatelimited.hitlerai.data.local

import android.content.Context
import com.tcprivatelimited.hitlerai.data.model.AgentApiConfig
import com.tcprivatelimited.hitlerai.data.model.AgentApiProvider
import com.tcprivatelimited.hitlerai.data.model.AgentVoiceSelection
import com.tcprivatelimited.hitlerai.data.model.AiCapabilityProfile
import com.tcprivatelimited.hitlerai.data.model.AiIntelligenceTier
import com.tcprivatelimited.hitlerai.data.model.DictationLanguageOption
import com.tcprivatelimited.hitlerai.data.model.MobilePluginId
import com.tcprivatelimited.hitlerai.data.model.RemoteDesktopDevice
import com.tcprivatelimited.hitlerai.data.model.VoiceLanguageOption
import com.tcprivatelimited.hitlerai.data.model.VoiceSpeedOption
import com.tcprivatelimited.hitlerai.data.model.VoiceStyleMode
import com.tcprivatelimited.hitlerai.data.model.WorkspaceCatalog
import com.tcprivatelimited.hitlerai.ui.theme.WorkspaceBackgroundPreset
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

class WorkspacePreferences(context: Context) {
    private val appContext = context.applicationContext
    private val prefs by lazy {
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun loadBackgroundPreset(): WorkspaceBackgroundPreset {
        val id = prefs.getString(KEY_BACKGROUND_PRESET, WorkspaceBackgroundPreset.OBSIDIAN.id)
        return WorkspaceBackgroundPreset.fromId(id)
    }

    fun saveBackgroundPreset(preset: WorkspaceBackgroundPreset) {
        prefs.edit().putString(KEY_BACKGROUND_PRESET, preset.id).apply()
    }

    fun isAmbientGlowEnabled(): Boolean =
        prefs.getBoolean(KEY_AMBIENT_GLOW, true)

    fun setAmbientGlowEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AMBIENT_GLOW, enabled).apply()
    }

    fun isAutoSpeakRepliesEnabled(): Boolean =
        prefs.getBoolean(KEY_AUTO_SPEAK_REPLIES, true)

    fun setAutoSpeakRepliesEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_SPEAK_REPLIES, enabled).apply()
    }

    fun isHapticFeedbackEnabled(): Boolean =
        prefs.getBoolean(KEY_HAPTIC_FEEDBACK, true)

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC_FEEDBACK, enabled).apply()
    }

    fun loadEnabledPlugins(): Set<String> {
        val saved = prefs.getStringSet(KEY_ENABLED_PLUGINS, null)
        return saved?.toSet() ?: MobilePluginId.entries.map { it.id }.toSet()
    }

    fun saveEnabledPlugins(pluginIds: Set<String>) {
        prefs.edit().putStringSet(KEY_ENABLED_PLUGINS, pluginIds.toSet()).apply()
    }

    fun loadAllAgentApiConfigs(): Map<String, AgentApiConfig> {
        return WorkspaceCatalog.specialists.associate { specialist ->
            specialist.name to loadAgentApiConfig(specialist.name)
        }
    }

    fun loadAgentApiConfig(agentName: String): AgentApiConfig {
        val prefix = "agent_api_${agentName.lowercase()}_"
        val provider = AgentApiProvider.fromId(prefs.getString("${prefix}provider", null))
        val apiKey = prefs.getString("${prefix}key", "").orEmpty()
        val modelName = prefs.getString("${prefix}model", provider.defaultModel)
            ?.takeIf { it.isNotBlank() } ?: provider.defaultModel
        val baseUrl = prefs.getString("${prefix}url", "").orEmpty()
        return AgentApiConfig(
            agentName = agentName,
            provider = provider,
            apiKey = apiKey,
            modelName = modelName,
            customBaseUrl = baseUrl
        )
    }

    fun saveAgentApiConfig(config: AgentApiConfig) {
        val prefix = "agent_api_${config.agentName.lowercase()}_"
        prefs.edit()
            .putString("${prefix}provider", config.provider.id)
            .putString("${prefix}key", config.apiKey.trim())
            .putString("${prefix}model", config.modelName.trim().ifBlank { config.provider.defaultModel })
            .putString("${prefix}url", config.customBaseUrl.trim())
            .apply()
    }

    fun loadAllAgentOrbGifPaths(): Map<String, String> {
        val keys = WorkspaceCatalog.specialists.map { it.name } + listOf("Council")
        return keys.mapNotNull { key ->
            val path = prefs.getString("agent_orb_gif_${key.lowercase()}", null)
            if (!path.isNullOrBlank()) key to path else null
        }.toMap()
    }

    fun saveAgentOrbGifPath(agentName: String, filePath: String?) {
        val editor = prefs.edit()
        val key = "agent_orb_gif_${agentName.lowercase()}"
        if (filePath.isNullOrBlank()) {
            editor.remove(key)
        } else {
            editor.putString(key, filePath)
        }
        editor.apply()
    }

    fun isVoiceInfoCardDismissed(): Boolean =
        prefs.getBoolean(KEY_VOICE_INFO_DISMISSED, false)

    fun setVoiceInfoCardDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_VOICE_INFO_DISMISSED, dismissed).apply()
    }

    fun saveUserMobileProfile(uid: String, phoneNumber: String?, displayName: String?) {
        val editor = prefs.edit()
        val cleanPhone = phoneNumber?.trim().orEmpty()
        val cleanName = displayName?.trim().orEmpty()
        if (cleanPhone.isNotEmpty()) {
            editor.putString("user_phone_$uid", cleanPhone)
            editor.putString(KEY_LAST_MOBILE_NUMBER, cleanPhone)
        }
        if (cleanName.isNotEmpty()) {
            editor.putString("user_name_$uid", cleanName)
        }
        editor.apply()
    }

    fun saveUserEmailHint(uid: String, email: String?) {
        val cleanEmail = email?.trim().orEmpty()
        if (cleanEmail.isNotEmpty()) {
            prefs.edit().putString("user_email_hint_$uid", cleanEmail).apply()
        }
    }

    fun loadUserEmailHint(uid: String): String =
        prefs.getString("user_email_hint_$uid", "").orEmpty()

    fun loadUserMobileNumber(uid: String): String =
        prefs.getString("user_phone_$uid", null)
            ?: prefs.getString(KEY_LAST_MOBILE_NUMBER, "").orEmpty()

    fun loadUserPreferredName(uid: String): String =
        prefs.getString("user_name_$uid", "").orEmpty()

    fun saveUserPreferredName(uid: String, displayName: String) {
        val clean = displayName.trim()
        if (clean.isNotEmpty()) {
            prefs.edit().putString("user_name_$uid", clean).apply()
        }
    }

    fun saveUserMobileNumber(uid: String, phoneNumber: String) {
        val clean = phoneNumber.trim()
        val editor = prefs.edit()
        if (clean.isEmpty()) {
            editor.remove("user_phone_$uid")
        } else {
            editor.putString("user_phone_$uid", clean)
            editor.putString(KEY_LAST_MOBILE_NUMBER, clean)
        }
        editor.apply()
    }

    fun loadUserAgeLabel(uid: String): String =
        prefs.getString("user_age_$uid", "18 or older")?.takeIf { it.isNotBlank() } ?: "18 or older"

    fun saveUserAgeLabel(uid: String, ageLabel: String) {
        val clean = ageLabel.trim()
        if (clean.isNotEmpty()) {
            prefs.edit().putString("user_age_$uid", clean).apply()
        }
    }

    fun loadUserProfilePhotoPath(uid: String): String? =
        prefs.getString("user_profile_photo_$uid", null)?.takeIf { it.isNotBlank() }

    fun saveUserProfilePhotoPath(uid: String, filePath: String?) {
        val editor = prefs.edit()
        val key = "user_profile_photo_$uid"
        if (filePath.isNullOrBlank()) {
            editor.remove(key)
        } else {
            editor.putString(key, filePath)
        }
        editor.apply()
    }

    fun loadDisabledShieldServiceIds(): Set<String> =
        prefs.getStringSet(KEY_DISABLED_SHIELD_SERVICES, emptySet())?.toSet().orEmpty()

    fun saveDisabledShieldServiceIds(serviceIds: Set<String>) {
        prefs.edit().putStringSet(KEY_DISABLED_SHIELD_SERVICES, serviceIds.toSet()).apply()
    }

    fun loadTotalBlockedAdsCount(): Int =
        prefs.getInt(KEY_TOTAL_BLOCKED_ADS, 0)

    fun saveTotalBlockedAdsCount(count: Int) {
        prefs.edit().putInt(KEY_TOTAL_BLOCKED_ADS, count.coerceAtLeast(0)).apply()
    }

    fun loadAllAgentVoiceSelections(): Map<String, AgentVoiceSelection> {
        return WorkspaceCatalog.voiceAgentKeys.associateWith { key ->
            loadAgentVoiceSelection(key)
        }
    }

    fun loadAgentVoiceSelection(agentKey: String): AgentVoiceSelection {
        val prefix = "agent_voice_${agentKey.lowercase()}_"
        val defaultId = WorkspaceCatalog.defaultVoicePresetIdForAgent(agentKey)
        val voiceId = prefs.getString("${prefix}id", defaultId)
            ?.takeIf { it.isNotBlank() } ?: defaultId
        val pitchOffset = prefs.getFloat("${prefix}pitch_offset", 0f).coerceIn(-0.35f, 0.35f)
        val rateOffset = prefs.getFloat("${prefix}rate_offset", 0f).coerceIn(-0.30f, 0.35f)
        return AgentVoiceSelection(
            voiceId = voiceId,
            pitchOffset = pitchOffset,
            rateOffset = rateOffset
        )
    }

    fun saveAgentVoiceSelection(agentKey: String, selection: AgentVoiceSelection) {
        val prefix = "agent_voice_${agentKey.lowercase()}_"
        prefs.edit()
            .putString("${prefix}id", selection.voiceId)
            .putFloat("${prefix}pitch_offset", selection.pitchOffset.coerceIn(-0.35f, 0.35f))
            .putFloat("${prefix}rate_offset", selection.rateOffset.coerceIn(-0.30f, 0.35f))
            .apply()
    }

    fun loadVoiceStyleMode(): VoiceStyleMode =
        VoiceStyleMode.fromId(prefs.getString(KEY_VOICE_STYLE_MODE, VoiceStyleMode.GLASSY.id))

    fun saveVoiceStyleMode(mode: VoiceStyleMode) {
        prefs.edit().putString(KEY_VOICE_STYLE_MODE, mode.id).apply()
    }

    fun loadVoiceLanguage(): VoiceLanguageOption =
        VoiceLanguageOption.fromId(prefs.getString(KEY_VOICE_LANGUAGE, VoiceLanguageOption.ENGLISH_INDIA.id))

    fun saveVoiceLanguage(language: VoiceLanguageOption) {
        prefs.edit().putString(KEY_VOICE_LANGUAGE, language.id).apply()
    }

    fun loadVoiceSpeed(): VoiceSpeedOption =
        VoiceSpeedOption.fromId(prefs.getString(KEY_VOICE_SPEED, VoiceSpeedOption.NORMAL.id))

    fun saveVoiceSpeed(speed: VoiceSpeedOption) {
        prefs.edit().putString(KEY_VOICE_SPEED, speed.id).apply()
    }

    fun loadDictationLanguage(): DictationLanguageOption =
        DictationLanguageOption.fromId(prefs.getString(KEY_DICTATION_LANGUAGE, DictationLanguageOption.AUTO.id))

    fun saveDictationLanguage(language: DictationLanguageOption) {
        prefs.edit().putString(KEY_DICTATION_LANGUAGE, language.id).apply()
    }

    fun loadIntelligenceTier(): AiIntelligenceTier =
        AiIntelligenceTier.fromId(prefs.getString(KEY_INTELLIGENCE_TIER, AiIntelligenceTier.ASI.id))

    fun saveIntelligenceTier(tier: AiIntelligenceTier) {
        prefs.edit().putString(KEY_INTELLIGENCE_TIER, tier.id).apply()
    }

    fun loadCapabilityProfile(): AiCapabilityProfile =
        AiCapabilityProfile.fromId(prefs.getString(KEY_CAPABILITY_PROFILE, AiCapabilityProfile.AUTO.id))

    fun saveCapabilityProfile(profile: AiCapabilityProfile) {
        prefs.edit().putString(KEY_CAPABILITY_PROFILE, profile.id).apply()
    }

    fun loadOrCreateLocalRemoteAddress(): String {
        val existing = prefs.getString(KEY_LOCAL_REMOTE_ADDRESS, null)
        if (!existing.isNullOrBlank()) return existing
        val part1 = Random.nextInt(100, 999)
        val part2 = Random.nextInt(100, 999)
        val part3 = Random.nextInt(100, 999)
        val generated = "$part1 $part2 $part3"
        prefs.edit().putString(KEY_LOCAL_REMOTE_ADDRESS, generated).apply()
        return generated
    }

    fun isRemoteSetupCompleted(): Boolean =
        prefs.getBoolean(KEY_REMOTE_SETUP_DONE, false)

    fun setRemoteSetupCompleted(completed: Boolean) {
        prefs.edit().putBoolean(KEY_REMOTE_SETUP_DONE, completed).apply()
    }

    fun loadRemoteDevices(): List<RemoteDesktopDevice> {
        val raw = prefs.getString(KEY_REMOTE_DEVICES_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").takeIf { it.isNotBlank() } ?: continue
                    val name = obj.optString("name").takeIf { it.isNotBlank() } ?: "Desktop PC"
                    val address = obj.optString("deskAddress").takeIf { it.isNotBlank() } ?: continue
                    val os = obj.optString("osLabel").takeIf { it.isNotBlank() } ?: "Windows"
                    val last = obj.optString("lastConnectedLabel").takeIf { it.isNotBlank() } ?: "Paired"
                    add(RemoteDesktopDevice(id, name, address, os, last))
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveRemoteDevices(devices: List<RemoteDesktopDevice>) {
        val arr = JSONArray()
        devices.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("id", d.id)
                    put("name", d.name)
                    put("deskAddress", d.deskAddress)
                    put("osLabel", d.osLabel)
                    put("lastConnectedLabel", d.lastConnectedLabel)
                }
            )
        }
        prefs.edit().putString(KEY_REMOTE_DEVICES_JSON, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "hitler_ai_workspace_prefs"
        private const val KEY_BACKGROUND_PRESET = "background_preset"
        private const val KEY_AMBIENT_GLOW = "ambient_glow_enabled"
        private const val KEY_AUTO_SPEAK_REPLIES = "auto_speak_replies"
        private const val KEY_ENABLED_PLUGINS = "enabled_mobile_plugins_v3"
        private const val KEY_VOICE_INFO_DISMISSED = "voice_info_card_dismissed"
        private const val KEY_LAST_MOBILE_NUMBER = "last_registered_mobile_number"
        private const val KEY_DISABLED_SHIELD_SERVICES = "disabled_shield_service_ids"
        private const val KEY_TOTAL_BLOCKED_ADS = "total_blocked_ads_count"
        private const val KEY_INTELLIGENCE_TIER = "ai_intelligence_tier"
        private const val KEY_CAPABILITY_PROFILE = "ai_capability_profile"
        private const val KEY_VOICE_STYLE_MODE = "voice_style_mode"
        private const val KEY_VOICE_LANGUAGE = "voice_language_option"
        private const val KEY_VOICE_SPEED = "voice_speed_option"
        private const val KEY_DICTATION_LANGUAGE = "dictation_language_option"
        private const val KEY_LOCAL_REMOTE_ADDRESS = "local_remote_desk_address"
        private const val KEY_REMOTE_SETUP_DONE = "remote_setup_completed"
        private const val KEY_REMOTE_DEVICES_JSON = "remote_paired_devices_json"
        private const val KEY_HAPTIC_FEEDBACK = "haptic_feedback_enabled"
    }
}
