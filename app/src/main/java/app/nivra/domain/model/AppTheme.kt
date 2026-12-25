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
    MATERIAL_EXPRESSIVE(
        id = "material_expressive",
        title = "Material 3 Expressive",
        subtitle = "Dynamic color, organic shapes & grouped containers",
        badge = "EXPRESSIVE"
    ),
    LIQUID_GLASS(
        id = "liquid_glass",
        title = "Liquid Glass",
        subtitle = "Real backdrop blur, specular rims & capsule tabs",
        badge = "GLASS"
    );

    companion object {
        fun fromId(id: String?): AppTheme =
            entries.firstOrNull { it.id == id } ?: NIVRA_TERMINAL
    }
}
