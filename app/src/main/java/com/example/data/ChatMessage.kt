package com.example.data

enum class MessageSender {
    USER,
    GEMINI,
    SYSTEM
}

data class QuickAction(
    val title: String,
    val description: String,
    val actionType: ActionType
)

enum class ActionType {
    OPEN_SECURITY_AUDIT,
    OPEN_ADGUARD_DNS,
    OPEN_APK_MANAGER,
    OPEN_DEV_OPTIONS,
    OPEN_SHIZUKU,
    OPEN_SECRET_VAULT,
    OPTIMIZE_MEMORY,
    CHECK_CALL_DIVERT,
    OPEN_PRIVACY_SENSORS,
    OPEN_NFC_WALLET,
    OPEN_BLUETOOTH,
    OPEN_APN_SETTINGS,
    OPEN_ACCOUNTS,
    SCAN_LOCALHOST_PORTS,
    SCAN_DUPLICATES,
    TOGGLE_DARK_MODE,
    TOGGLE_LIGHT_MODE,
    DEEP_FORCED_SECURITY_SCAN,
    MANAGE_APP_PERMISSIONS,
    MANAGE_ALL_APPLICATIONS,
    OPEN_STUDIO_ENGINE,
    RUN_AUTO_CORRECTION,
    MODIFY_APP_UI,
    ADD_CUSTOM_FEATURE,
    SAVE_APK_GOOGLE_DRIVE,
    OPEN_IMAGE_STUDIO,
    OPEN_VOICE_CONVERSATION
}

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val text: String,
    val imageBase64: String? = null,
    val videoUri: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val modelUsed: String? = null,
    val isHighThinking: Boolean = false,
    val isVoice: Boolean = false,
    val quickActions: List<QuickAction> = emptyList(),
    val autoExecutedAction: ActionType? = null
)
