package app.nivra.domain.model

enum class AppTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
) {
    NIVRA_TERMINAL(
        id = "nivra_terminal",
        title = "Nivra Terminal",
        subtitle = "AMOLED obsidian, acid lime & pixel utility",
        badge = "DEFAULT"
    ),
    EMBER_CLI(
        id = "ember_cli",
        title = "Ember CLI",
        subtitle = "Warm charcoal, terracotta orange & terminal visor",
        badge = "CLI"
    ),
    MATERIAL_EXPRESSIVE(
        id = "material_expressive",
        title = "Material 3 Expressive",
        subtitle = "Dynamic color, organic shapes & grouped containers",
        badge = "EXPRESSIVE"
    );

    companion object {
        fun fromId(id: String?): AppTheme = when (id) {
            "claude_code" -> EMBER_CLI
            else -> entries.firstOrNull { it.id == id } ?: NIVRA_TERMINAL
        }
    }
}
