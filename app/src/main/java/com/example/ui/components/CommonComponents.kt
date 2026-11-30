package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.math.MathUnicode
import com.example.domain.model.CalculationExplanation
import com.example.domain.model.CalculationResult
import com.example.domain.model.ConversionExplanation
import com.example.domain.model.ConversionResult
import com.example.domain.model.NumberSystem
import com.example.ui.theme.LightGlassSurface
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyGlassSurface
import com.example.ui.theme.NavyMid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.TealPrimary

object AppActions {
    fun performHaptic(view: View, enabled: Boolean) {
        if (enabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }

    fun formatResultForShare(result: ConversionResult): String = buildString {
        appendLine("Converter TD — Number System Conversion")
        appendLine("${MathUnicode.formatWithBase(result.normalizedInput, result.sourceSystem)} = ${MathUnicode.formatWithBase(result.convertedValue, result.targetSystem)}")
        appendLine("Method: ${result.explanation.methodTitle}")
        result.explanation.precisionNotice?.let {
            appendLine("Note: $it")
        }
    }

    fun formatExplanationForShare(explanation: ConversionExplanation): String = buildString {
        appendLine("Converter TD — Step-by-Step Explanation")
        appendLine(explanation.problemExpression)
        appendLine("Method: ${explanation.methodTitle}")
        appendLine()
        appendLine(explanation.introduction)
        appendLine()
        for (step in explanation.steps) {
            appendLine("Step ${step.stepNumber}: ${step.title}")
            step.formula?.let { appendLine("Formula: $it") }
            appendLine(step.description)
            step.calculationLines.forEach { appendLine("  $it") }
            step.resultHighlight?.let { appendLine("Result: $it") }
            appendLine()
        }
        appendLine("Final Answer: ${explanation.finalAnswer}")
        appendLine(explanation.verificationNote)
        explanation.precisionNotice?.let { appendLine("Note: $it") }
    }

    fun formatCalculationForShare(result: CalculationResult): String = buildString {
        appendLine("Converter TD — ${result.numberSystem.displayName} ${result.operation.displayName}")
        appendLine(result.explanation.solvedExpression)
        appendLine("Method: ${result.explanation.methodTitle}")
    }

    fun formatCalcExplanationForShare(explanation: CalculationExplanation): String = buildString {
        appendLine("Converter TD — Calculation Explanation")
        appendLine(explanation.problemExpression)
        appendLine("Method: ${explanation.methodTitle}")
        appendLine()
        appendLine(explanation.introduction)
        appendLine()
        for (step in explanation.steps) {
            appendLine("Step ${step.stepNumber}: ${step.title}")
            step.formula?.let { appendLine("Formula: $it") }
            appendLine(step.description)
            step.calculationLines.forEach { appendLine("  $it") }
            step.resultHighlight?.let { appendLine("Result: $it") }
            appendLine()
        }
        appendLine("Final Answer: ${explanation.finalAnswer}")
        appendLine(explanation.verificationNote)
    }
}

@Composable
fun NumberSystemDropdown(
    label: String,
    selected: NumberSystem,
    onSelected: (NumberSystem) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
    showLabel: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "dropdown_arrow_rotation"
    )

    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(14.dp)
    val glassBg = Brush.verticalGradient(
        colors = listOf(
            com.example.ui.theme.FrostedIcyTop,
            com.example.ui.theme.FrostedIcyBottom
        )
    )
    val borderColor = if (expanded) {
        NeonCyan
    } else if (isDark) {
        NeonCyan.copy(alpha = 0.72f)
    } else {
        TealPrimary.copy(alpha = 0.50f)
    }

    val badgeColors = when (selected) {
        NumberSystem.BINARY -> listOf(Color(0xFF009B72), Color(0xFF00C997))
        NumberSystem.DECIMAL -> listOf(Color(0xFF008F83), Color(0xFF06B6D4))
        NumberSystem.OCTAL -> listOf(Color(0xFF0284C7), Color(0xFF38BDF8))
        NumberSystem.HEXADECIMAL -> listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
    }

    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (showLabel) 54.dp else 48.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = shape,
                    ambientColor = if (isDark) NeonCyan.copy(alpha = 0.28f) else NavyDeep.copy(alpha = 0.14f),
                    spotColor = if (isDark) NeonCyan.copy(alpha = 0.28f) else NavyDeep.copy(alpha = 0.14f)
                )
                .clip(shape)
                .background(glassBg)
                .border(BorderStroke(if (expanded) 1.8.dp else 1.2.dp, borderColor), shape)
                .clickable { expanded = true }
                .testTag(testTag),
            shape = shape,
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Brush.linearGradient(badgeColors)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (selected) {
                                NumberSystem.BINARY -> "01"
                                NumberSystem.DECIMAL -> "10"
                                NumberSystem.OCTAL -> "08"
                                NumberSystem.HEXADECIMAL -> "0x"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (showLabel) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF475569)
                            )
                        }
                        Text(
                            text = selected.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Select $label number system",
                    tint = Color(0xFF0F2942),
                    modifier = Modifier
                        .size(20.dp)
                        .rotate(rotation)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            NumberSystem.entries.forEach { system ->
                val isSelected = system == selected
                DropdownMenuItem(
                    text = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = system.displayName,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Base ${system.base} (${system.allowedDigitsLabel})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSelected) {
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        expanded = false
                        onSelected(system)
                    },
                    modifier = if (isSelected) {
                        Modifier.background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                    } else {
                        Modifier
                    }
                )
            }
        }
    }
}

@Composable
fun AboutAppDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "About Converter TD",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Converter TD is a precision offline Number System Converter and educational companion built for students, educators, and engineers.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Arbitrary-precision integer and fractional arithmetic across Binary (Base 2), Octal (Base 8), Decimal (Base 10), and Hexadecimal (Base 16).\n• Number System Calculator (+ and −) with carry & borrow explanations.\n• FX-100MS style Scientific Calculator with trig, hyperbolic, logs, roots, fractions & memory.\n• Built-in Learn curriculum with worked examples and practice problems.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Converter TD • 100% Offline",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun PrivacyPolicyDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Privacy Policy",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Converter TD operates completely offline and respects your privacy.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• No personal data, analytics, or telemetry is collected or transmitted.\n• Conversion history, favorites, and app preferences are stored strictly on your device using local storage.\n• You can clear your conversion history or reset settings at any time from History or Settings.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got It")
            }
        }
    )
}
