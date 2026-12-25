package app.ember.domain.model

enum class AppTheme(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String
) {
    EMBER_TERMINAL(
        id = "ember_terminal",
        title = "Ember Terminal",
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
        fun fromId(id: String?): AppTheme =
            entries.firstOrNull { it.id == id } ?: EMBER_TERMINAL
    }
}
