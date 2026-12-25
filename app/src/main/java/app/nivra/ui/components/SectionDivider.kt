package app.nivra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.nivra.ui.theme.InterFont
import app.nivra.ui.theme.JetBrainsMonoFont
import app.nivra.ui.theme.Nivra

@Composable
fun SectionDivider(
    label: String,
    modifier: Modifier = Modifier
) {
    val spec = Nivra.spec
    val colors = spec.colors

    when {
        spec.isExpressive -> {
            Text(
                text = label.lowercase().replaceFirstChar { it.uppercase() },
                modifier = modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                fontFamily = InterFont,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.1.sp,
                color = colors.primary
            )
        }
        spec.isClaudeCode -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.Bold)) {
                            append("~/")
                        }
                        withStyle(SpanStyle(color = colors.textMuted, fontWeight = FontWeight.Medium)) {
                            append(label.lowercase().replace(" ", "_"))
                        }
                    },
                    modifier = Modifier.padding(end = 10.dp),
                    fontFamily = JetBrainsMonoFont,
                    fontSize = 11.sp,
                    letterSpacing = 0.6.sp
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(colors.border)
                )
            }
        }
        else -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(colors.border)
                )
                Text(
                    text = label,
                    modifier = Modifier.padding(horizontal = 12.dp),
                    fontFamily = JetBrainsMonoFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp,
                    letterSpacing = 1.2.sp,
                    color = colors.textMuted
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.dp)
                        .background(colors.border)
                )
            }
        }
    }
}
