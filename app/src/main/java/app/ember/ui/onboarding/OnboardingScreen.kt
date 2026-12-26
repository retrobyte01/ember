package app.ember.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ember.core.money.MoneyFormatter
import app.ember.ui.components.EmberBackdrop
import app.ember.ui.components.EmberCard
import app.ember.ui.components.EmberChip
import app.ember.ui.components.EmberPrimaryButton
import app.ember.ui.components.EmberSecondaryButton
import app.ember.ui.components.EmberTextField
import app.ember.ui.components.SectionDivider
import app.ember.ui.icons.EmberIcon
import app.ember.ui.icons.EmberIconKind
import app.ember.ui.icons.EmberLogoMark
import app.ember.ui.theme.InterFont
import app.ember.ui.theme.JetBrainsMonoFont
import app.ember.ui.theme.Ember
import app.ember.ui.theme.SilkscreenFont

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel
) {
    val state by viewModel.uiState.collectAsState()

    EmberBackdrop {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = {
                val forward = targetState > initialState
                (fadeIn() + slideInHorizontally { if (forward) it / 4 else -it / 4 }) togetherWith
                    (fadeOut() + slideOutHorizontally { if (forward) -it / 4 else it / 4 })
            },
            label = "onboardingStep"
        ) { step ->
            if (step == 0) {
                WelcomeStep(onGetStarted = viewModel::goToBalanceStep)
            } else {
                StartingBalanceStep(
                    amountInput = state.amountInput,
                    error = state.error,
                    isSaving = state.isSaving,
                    onAmountChange = viewModel::onAmountChange,
                    onQuickAmount = viewModel::setQuickAmount,
                    onBack = viewModel::goBack,
                    onContinue = viewModel::complete
                )
            }
        }
    }
}

@Composable
private fun WelcomeStep(onGetStarted: () -> Unit) {
    val colors = Ember.colors
    val usePixel = Ember.spec.usePixelBrandFont

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val minScreenHeight = maxHeight
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minScreenHeight)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .displayCutoutPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            EmberLogoMark(size = 76.dp)
        Spacer(Modifier.height(22.dp))

        Text(
            text = if (usePixel) "EMBER" else "Ember",
            fontFamily = if (usePixel) SilkscreenFont else InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            letterSpacing = if (usePixel) 4.sp else (-1.0).sp,
            color = colors.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Personal Money,\nSimplified.",
            fontFamily = InterFont,
            fontWeight = FontWeight.Medium,
            fontSize = 20.sp,
            lineHeight = 27.sp,
            textAlign = TextAlign.Center,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(34.dp))
        SectionDivider(label = "OFFLINE FIRST")
        Spacer(Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EmberCard(modifier = Modifier.weight(1f), contentPadding = 16.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    EmberIcon(kind = EmberIconKind.WALLET, tint = colors.secondary, size = 26.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Real Balance",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Track income &\nexpenses fast",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        color = colors.textSecondary
                    )
                }
            }
            EmberCard(modifier = Modifier.weight(1f), contentPadding = 16.dp) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    EmberIcon(kind = EmberIconKind.PEOPLE, tint = colors.secondary, size = 26.dp)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Clean IOUs",
                        fontFamily = InterFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Partials, due dates\n& clear history",
                        fontFamily = InterFont,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        textAlign = TextAlign.Center,
                        color = colors.textSecondary
                    )
                }
            }
        }

            Spacer(Modifier.height(36.dp))

            EmberPrimaryButton(
                text = "GET STARTED",
                onClick = onGetStarted
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = "No account. No permissions. Everything stays on your phone.",
                fontFamily = JetBrainsMonoFont,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                color = colors.textMuted
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StartingBalanceStep(
    amountInput: String,
    error: String?,
    isSaving: Boolean,
    onAmountChange: (String) -> Unit,
    onQuickAmount: (Long) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val colors = Ember.colors
    val currency = Ember.currency
    val parsed = MoneyFormatter.parseToMinorUnits(amountInput)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .displayCutoutPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        EmberSecondaryButton(
            text = "Back",
            icon = EmberIconKind.BACK,
            tint = colors.textSecondary,
            onClick = onBack,
            modifier = Modifier.padding(0.dp)
        )

        Spacer(Modifier.height(28.dp))
        Text(
            text = "OPENING BALANCE",
            fontFamily = JetBrainsMonoFont,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 1.4.sp,
            color = colors.secondary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "How much money\ndo you have right now?",
            fontFamily = InterFont,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            letterSpacing = (-0.6).sp,
            color = colors.textPrimary
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Saved as your opening balance — never as a fake transaction. You can adjust it anytime in Settings.",
            fontFamily = InterFont,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = colors.textSecondary
        )

        Spacer(Modifier.height(28.dp))

        EmberTextField(
            value = amountInput,
            onValueChange = onAmountChange,
            label = "Starting Balance",
            placeholder = "25,000",
            prefix = currency.symbol,
            error = error,
            keyboardType = KeyboardType.Decimal,
            largeAmountStyle = true
        )

        if (parsed != null && amountInput.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Formatted: ${MoneyFormatter.format(parsed, currency)}",
                fontFamily = JetBrainsMonoFont,
                fontSize = 12.sp,
                color = colors.primary
            )
        }

        Spacer(Modifier.height(18.dp))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0L, 5000L, 10000L, 25000L).forEach { value ->
                EmberChip(
                    label = MoneyFormatter.format(value * 100L, currency),
                    selected = amountInput == value.toString(),
                    onClick = { onQuickAmount(value) }
                )
            }
        }

        Spacer(Modifier.height(40.dp))
        EmberPrimaryButton(
            text = if (isSaving) "SAVING..." else "CONTINUE",
            enabled = !isSaving,
            onClick = onContinue
        )
    }
}
