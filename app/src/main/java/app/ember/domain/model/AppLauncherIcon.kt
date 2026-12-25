package app.ember.domain.model

enum class AppLauncherIcon(
    val aliasClassName: String,
    val title: String,
    val launcherLabel: String,
    val subtitle: String
) {
    EMBER_BOT(
        aliasClassName = "app.ember.alias.EmberBotAlias",
        title = "Ember",
        launcherLabel = "Ember",
        subtitle = "Default terracotta CRT monitor icon"
    ),
    VAULT_PRISM(
        aliasClassName = "app.ember.alias.VaultPrismAlias",
        title = "Vault Prism",
        launcherLabel = "Ember",
        subtitle = "Geometric lime & cyan prism mark"
    ),
    TERMINAL_CLASSIC(
        aliasClassName = "app.ember.alias.TerminalClassicAlias",
        title = "Terminal Classic",
        launcherLabel = "Ember",
        subtitle = "Acid lime speed-streak emblem"
    ),
    EMERALD_SAFE(
        aliasClassName = "app.ember.alias.EmeraldSafeAlias",
        title = "Emerald Safe",
        launcherLabel = "Vault",
        subtitle = "Discreet safe dial icon & name"
    ),
    COBALT_LEDGER(
        aliasClassName = "app.ember.alias.CobaltLedgerAlias",
        title = "Cobalt Ledger",
        launcherLabel = "Ledger",
        subtitle = "Minimal card stack & Ledger label"
    ),
    STEALTH_CALC(
        aliasClassName = "app.ember.alias.StealthCalcAlias",
        title = "Stealth Calc",
        launcherLabel = "Calc",
        subtitle = "Monochrome calculator disguise"
    )
}
