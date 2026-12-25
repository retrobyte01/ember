package app.nivra.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import app.nivra.core.money.MoneyFormatter
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.Nivra
import kotlin.math.roundToLong

@Composable
fun AnimatedAmountText(
    amountPaise: Long,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 38.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    color: Color = Nivra.colors.textPrimary,
    includePlus: Boolean = false,
    spacedSign: Boolean = false,
    showDecimalsWhenZero: Boolean = false
) {
    val currency = Nivra.currency
    val hidden = Nivra.hideBalances

    if (hidden) {
        Text(
            text = "${currency.symbol} •••••",
            modifier = modifier,
            fontFamily = InterFont,
            fontWeight = fontWeight,
            fontSize = fontSize,
            letterSpacing = 1.sp,
            color = color.copy(alpha = 0.72f),
            maxLines = 1
        )
        return
    }

    var revealedOnce by rememberSaveable { mutableStateOf(false) }
    var lastSettledPaise by rememberSaveable { mutableLongStateOf(0L) }

    val fromRef = remember { longArrayOf(if (revealedOnce) lastSettledPaise else 0L) }
    val targetRef = remember { longArrayOf(amountPaise) }
    val progress = remember { Animatable(if (revealedOnce && amountPaise == lastSettledPaise) 1f else 0f) }

    LaunchedEffect(amountPaise) {
        if (!revealedOnce || amountPaise != lastSettledPaise) {
            val currentDisplayed = if (progress.value >= 1f) {
                lastSettledPaise
            } else {
                lerpWholeUnits(fromRef[0], targetRef[0], progress.value)
            }
            fromRef[0] = currentDisplayed
            targetRef[0] = amountPaise
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
            lastSettledPaise = amountPaise
            revealedOnce = true
        }
    }

    val t = progress.value
    val displayUnits = if (t >= 0.999f) {
        amountPaise
    } else {
        lerpWholeUnits(fromRef[0], targetRef[0], t)
    }

    Text(
        text = MoneyFormatter.format(
            minorUnits = displayUnits,
            currency = currency,
            showDecimalsWhenZero = showDecimalsWhenZero && t >= 0.999f,
            includePlus = includePlus,
            spacedSign = spacedSign
        ),
        modifier = modifier,
        fontFamily = InterFont,
        fontWeight = fontWeight,
        fontSize = fontSize,
        letterSpacing = (-0.8).sp,
        color = color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(fontFeatureSettings = "tnum")
    )
}

private fun lerpWholeUnits(fromMinor: Long, toMinor: Long, fraction: Float): Long {
    val fromMajor = fromMinor / 100.0
    val toMajor = toMinor / 100.0
    val interpolatedMajor = (fromMajor + (toMajor - fromMajor) * fraction.toDouble()).roundToLong()
    return interpolatedMajor * 100L
}

@Composable
fun AmountText(
    amountPaise: Long,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 15.sp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    color: Color = Nivra.colors.textPrimary,
    includePlus: Boolean = false,
    spacedSign: Boolean = false,
    allowHide: Boolean = true
) {
    val currency = Nivra.currency
    val hidden = allowHide && Nivra.hideBalances
    Text(
        text = if (hidden) "${currency.symbol} ••••" else MoneyFormatter.format(
            minorUnits = amountPaise,
            currency = currency,
            includePlus = includePlus,
            spacedSign = spacedSign
        ),
        modifier = modifier,
        fontFamily = InterFont,
        fontWeight = fontWeight,
        fontSize = fontSize,
        color = if (hidden) color.copy(alpha = 0.72f) else color,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(fontFeatureSettings = "tnum")
    )
}
