package app.nivra.domain.model

enum class AppLauncherIcon(
    val aliasClassName: String,
    val title: String,
    val launcherLabel: String,
    val subtitle: String
) {
    VAULT_PRISM(
        aliasClassName = "app.nivra.alias.VaultPrismAlias",
        title = "Vault Prism",
        launcherLabel = "Nivra",
        subtitle = "Default geometric vault mark"
    ),
    TERMINAL_CLASSIC(
        aliasClassName = "app.nivra.alias.TerminalClassicAlias",
        title = "Terminal Classic",
        launcherLabel = "Nivra",
        subtitle = "Acid lime speed-streak emblem"
    ),
    EMBER_BOT(
        aliasClassName = "app.nivra.alias.EmberBotAlias",
        title = "Ember",
        launcherLabel = "Ember",
        subtitle = "Terracotta CRT monitor on dark charcoal"
    ),
    EMERALD_SAFE(
        aliasClassName = "app.nivra.alias.EmeraldSafeAlias",
        title = "Emerald Safe",
        launcherLabel = "Vault",
        subtitle = "Discreet safe dial icon & name"
    ),
    COBALT_LEDGER(
        aliasClassName = "app.nivra.alias.CobaltLedgerAlias",
        title = "Cobalt Ledger",
        launcherLabel = "Ledger",
        subtitle = "Minimal card stack & Ledger label"
    ),
    STEALTH_CALC(
        aliasClassName = "app.nivra.alias.StealthCalcAlias",
        title = "Stealth Calc",
        launcherLabel = "Calc",
        subtitle = "Monochrome calculator disguise"
    )
}
