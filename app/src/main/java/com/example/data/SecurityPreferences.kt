package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SecurityPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("hyper_ao_prefs", Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean("is_dark_mode", true)
        set(value) = prefs.edit().putBoolean("is_dark_mode", value).apply()

    var isBiometricLockEnabled: Boolean
        get() = prefs.getBoolean("biometric_lock_enabled", false)
        set(value) = prefs.edit().putBoolean("biometric_lock_enabled", value).apply()

    var masterSecretCode: String
        get() = prefs.getString("master_secret_code", "*#007#*") ?: "*#007#*"
        set(value) = prefs.edit().putString("master_secret_code", value).apply()

    // AI Engine Selection: "GEMMA3_OFFLINE", "GEMMA4_CLOUD_DRIVE", "CUSTOM_CONFIG_KEY"
    var aiEngineMode: String
        get() = prefs.getString("ai_engine_mode", "GEMMA3_OFFLINE") ?: "GEMMA3_OFFLINE"
        set(value) = prefs.edit().putString("ai_engine_mode", value).apply()

    // Gemma 4 Google Cloud Console & Google Drive configuration
    var gemma4EndpointUrl: String
        get() = prefs.getString("gemma4_endpoint_url", "https://gemma4-cloud.run.app/v1") ?: "https://gemma4-cloud.run.app/v1"
        set(value) = prefs.edit().putString("gemma4_endpoint_url", value).apply()

    var gemma4CloudToken: String
        get() = prefs.getString("gemma4_cloud_token", "") ?: ""
        set(value) = prefs.edit().putString("gemma4_cloud_token", value).apply()

    var gemma4DriveFileId: String
        get() = prefs.getString("gemma4_drive_file_id", "1Gemma4_Cloud_Weights_Checkpoint_A&O") ?: "1Gemma4_Cloud_Weights_Checkpoint_A&O"
        set(value) = prefs.edit().putString("gemma4_drive_file_id", value).apply()

    // Custom configuration keys that the user adds
    var customConfigKey: String
        get() = prefs.getString("custom_config_key", "") ?: ""
        set(value) = prefs.edit().putString("custom_config_key", value).apply()

    var customConfigEndpoint: String
        get() = prefs.getString("custom_config_endpoint", "") ?: ""
        set(value) = prefs.edit().putString("custom_config_endpoint", value).apply()

    var customGeminiApiKey: String
        get() = prefs.getString("custom_gemini_api_key", "") ?: ""
        set(value) = prefs.edit().putString("custom_gemini_api_key", value).apply()

    // AI Support programs: error correction, auto-updating, continuous improvement & adaptive learning
    var isAiSupportAutoCorrectionEnabled: Boolean
        get() = prefs.getBoolean("ai_support_autocorrection", true)
        set(value) = prefs.edit().putBoolean("ai_support_autocorrection", value).apply()

    var isAiSupportAutoUpdatesEnabled: Boolean
        get() = prefs.getBoolean("ai_support_autoupdates", true)
        set(value) = prefs.edit().putBoolean("ai_support_autoupdates", value).apply()

    var isAiSupportAdaptiveLearningEnabled: Boolean
        get() = prefs.getBoolean("ai_support_adaptivelearning", true)
        set(value) = prefs.edit().putBoolean("ai_support_adaptivelearning", value).apply()

    // Gemma 3 On-Device 500 MB model status
    var isGemma3OnDeviceReady: Boolean
        get() = prefs.getBoolean("gemma3_ondevice_ready", true)
        set(value) = prefs.edit().putBoolean("gemma3_ondevice_ready", value).apply()

    val gemma3ModelSizeBytes: Long = 524_288_000L // 500 MB internal model size

    var isHighThinkingEnabled: Boolean
        get() = prefs.getBoolean("high_thinking_enabled", false)
        set(value) = prefs.edit().putBoolean("high_thinking_enabled", value).apply()

    var isFloatingButtonEnabled: Boolean
        get() = prefs.getBoolean("floating_button_enabled", false)
        set(value) = prefs.edit().putBoolean("floating_button_enabled", value).apply()

    var isPermissionsGrantedViewed: Boolean
        get() = prefs.getBoolean("permissions_viewed", false)
        set(value) = prefs.edit().putBoolean("permissions_viewed", value).apply()

    var isGoogleAccountLinked: Boolean
        get() = prefs.getBoolean("google_account_linked", false)
        set(value) = prefs.edit().putBoolean("google_account_linked", value).apply()

    var googleAccountEmail: String
        get() = prefs.getString("google_account_email", "") ?: ""
        set(value) = prefs.edit().putString("google_account_email", value).apply()

    var googleAccountName: String
        get() = prefs.getString("google_account_name", "") ?: ""
        set(value) = prefs.edit().putString("google_account_name", value).apply()

    var googleAccountPhotoUrl: String
        get() = prefs.getString("google_account_photo_url", "") ?: ""
        set(value) = prefs.edit().putString("google_account_photo_url", value).apply()

    fun linkGoogleAccount(email: String, name: String = "", photoUrl: String = "", autoApiKey: String = "") {
        val editor = prefs.edit()
            .putBoolean("google_account_linked", true)
            .putString("google_account_email", email)
            .putString("google_account_name", name.ifBlank { email.substringBefore("@") })
            .putString("google_account_photo_url", photoUrl)
        
        // If user does not have a custom key configured yet or provided an auto-generated one, activate the default AI key
        val currentKey = prefs.getString("custom_gemini_api_key", "") ?: ""
        if (currentKey.isBlank() && autoApiKey.isNotBlank()) {
            editor.putString("custom_gemini_api_key", autoApiKey)
        }
        editor.apply()
    }

    fun unlinkGoogleAccount() {
        prefs.edit()
            .putBoolean("google_account_linked", false)
            .putString("google_account_email", "")
            .putString("google_account_name", "")
            .putString("google_account_photo_url", "")
            .apply()
    }
}
