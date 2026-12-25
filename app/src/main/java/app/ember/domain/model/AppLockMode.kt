package app.ember.domain.model

enum class AppLockMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    OFF(
        id = "off",
        title = "Off",
        subtitle = "Open Ember directly without locking"
    ),
    DEVICE_CREDENTIAL(
        id = "device_credential",
        title = "Same as lock screen",
        subtitle = "Use your phone's fingerprint, face, or screen lock"
    ),
    CUSTOM_PIN(
        id = "custom_pin",
        title = "Separate Ember PIN",
        subtitle = "Set a private 4–6 digit PIN just for Ember"
    );

    companion object {
        fun fromId(id: String?): AppLockMode =
            entries.firstOrNull { it.id == id } ?: OFF
    }
}
