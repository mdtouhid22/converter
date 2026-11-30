package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.math.MathUnicode
import com.example.domain.model.CalcOperation
import com.example.domain.model.CalculationResult
import com.example.domain.model.NumberSystem
import com.example.ui.CalculatorUiState
import com.example.ui.components.AppActions
import com.example.ui.components.FrostedLightGlassCard
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassBrushes
import com.example.ui.components.GlassCard
import com.example.ui.components.NumberSystemDropdown
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ExplanationBlue
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.FrostedIcyBottom
import com.example.ui.theme.FrostedIcyTop
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MathTextStyles
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyGlassElevated
import com.example.ui.theme.NavyGlassSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimary
import kotlinx.coroutines.delay

@Composable
fun CalculateTabContent(
    calcState: CalculatorUiState,
    settings: AppSettings,
    recentCalculations: List<CalculationHistoryEntity>,
    onSystemSelected: (NumberSystem) -> Unit,
    onOperationSelected: (CalcOperation) -> Unit,
    onOperandChange: (Int, String) -> Unit,
    onAddOperand: () -> Unit,
    onRemoveOperand: (Int) -> Unit,
    onClearAllInputs: () -> Unit,
    onCalculate: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenExplanation: () -> Unit,
    onLoadCalcHistoryItem: (CalculationHistoryEntity) -> Unit,
    onOpenHistory: () -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val isDark = LocalIsDarkTheme.current

    val anyInputFilled = calcState.operands.any { it.isNotEmpty() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Glass Panel enclosing operation pills, inputs, and Calculate CTA (Panel 3)
            GlassCard(
                cornerRadius = 22.dp,
                elevation = 10.dp,
                highlightGlow = true
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 1. Operation Selector (+ Addition / − Subtraction)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalcOperation.entries.forEach { op ->
                            val selected = calcState.operation == op
                            val opShape = RoundedCornerShape(24.dp)
                            val opBgBrush = if (selected) {
                                GlassBrushes.ActiveEmeraldPill
                            } else if (isDark) {
                                Brush.verticalGradient(listOf(NavyGlassElevated, NavyGlassSurface))
                            } else {
                                Brush.verticalGradient(listOf(Color(0xE8FFFFFF), Color(0xD8E2EFF6)))
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .shadow(
                                        elevation = if (selected) 8.dp else 2.dp,
                                        shape = opShape,
                                        ambientColor = if (selected) EmeraldBright.copy(alpha = 0.65f) else Color.Transparent,
                                        spotColor = if (selected) EmeraldBright.copy(alpha = 0.65f) else Color.Transparent
                                    )
                                    .clip(opShape)
                                    .background(opBgBrush)
                                    .drawBehind {
                                        if (selected) {
                                            drawRect(
                                                brush = Brush.verticalGradient(
                                                    colors = listOf(Color.White.copy(alpha = 0.28f), Color.Transparent),
                                                    endY = size.height * 0.45f
                                                )
                                            )
                                        }
                                    }
                                    .border(
                                        BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) {
                                                Color.White.copy(alpha = 0.72f)
                                            } else if (isDark) {
                                                NeonCyan.copy(alpha = 0.35f)
                                            } else {
                                                TealPrimary.copy(alpha = 0.35f)
                                            }
                                        ),
                                        opShape
                                    )
                                    .clickable {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onOperationSelected(op)
                                    }
                                    .testTag("calc_op_${op.name.lowercase()}"),
                                shape = opShape,
                                color = Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (op == CalcOperation.ADDITION) Icons.Default.Add else Icons.Default.Remove,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = op.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2. Number System Row (Label left, frosted pill right)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Number System:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(120.dp)
                        )
                        NumberSystemDropdown(
                            label = "Number System",
                            selected = calcState.numberSystem,
                            onSelected = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onSystemSelected(it)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "calc_system_dropdown",
                            showLabel = false
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 3. Operand Input Rows
                    calcState.operands.forEachIndexed { index, value ->
                        val isLast = index == calcState.operands.lastIndex
                        val label = when (index) {
                            0 -> "First Number:"
                            1 -> "Second Number:"
                            2 -> "Third Number:"
                            else -> "Number ${index + 1}:"
                        }
                        val placeholder = when (calcState.numberSystem) {
                            NumberSystem.BINARY -> if (index == 0) "e.g. 10110" else "e.g. 1010"
                            NumberSystem.DECIMAL -> if (index == 0) "e.g. 125" else "e.g. 75"
                            NumberSystem.OCTAL -> if (index == 0) "e.g. 75" else "e.g. 25"
                            NumberSystem.HEXADECIMAL -> if (index == 0) "e.g. FF" else "e.g. 1A"
                        }

                        FrostedOperandRow(
                            label = label,
                            placeholder = placeholder,
                            value = value,
                            error = calcState.operandErrors.getOrNull(index),
                            onValueChange = { onOperandChange(index, it) },
                            onClear = { onOperandChange(index, "") },
                            canRemove = index >= 2,
                            onRemove = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onRemoveOperand(index)
                            },
                            imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
                            onDone = {
                                focusManager.clearFocus()
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onCalculate()
                            },
                            testTag = "calc_operand_$index"
                        )

                        if (!isLast) {
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }

                    // 4. Add Another Number + Clear Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (calcState.operation == CalcOperation.ADDITION && calcState.operands.size < 8) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onAddOperand()
                                    }
                                    .testTag("calc_add_operand_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(SuccessGreen),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Text(
                                        text = "Add Another Number",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (anyInputFilled) {
                            Spacer(modifier = Modifier.width(8.dp))
                            TextButton(
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    onClearAllInputs()
                                },
                                modifier = Modifier.testTag("calc_clear_all_button"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ClearAll,
                                    contentDescription = "Clear all inputs",
                                    tint = if (isDark) NeonCyanSoft else TealPrimary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Clear",
                                    color = if (isDark) NeonCyanSoft else TealPrimary
                                )
                            }
                        }
                    }

                    // Submit validation error
                    AnimatedContent(
                        targetState = calcState.submitError,
                        label = "calc_submit_error"
                    ) { err ->
                        if (err != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .testTag("calc_error_text"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 5. Full-width glossy CALCULATE Button
                    GlassActionButton(
                        onClick = {
                            focusManager.clearFocus()
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onCalculate()
                        },
                        brush = GlassBrushes.EmeraldCyanButton,
                        shadowColor = NeonCyan,
                        modifier = Modifier.testTag("calculate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Calculate,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "CALCULATE",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }

                    // 6. Bright Icy Frosted Result Card + Explanation Button (inside/anchored nicely)
                    AnimatedVisibility(
                        visible = calcState.currentResult != null,
                        enter = fadeIn(tween(260)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut(tween(160)) + shrinkVertically()
                    ) {
                        calcState.currentResult?.let { result ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                CalculationResultSection(
                                    result = result,
                                    isFavorite = calcState.currentIsFavorite,
                                    onCopy = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        AppActions.copyToClipboard(context, "Calculation Result", result.resultValue)
                                        onShowSnackbar("Copied ${result.resultValue} to clipboard")
                                    },
                                    onShare = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        AppActions.shareText(
                                            context,
                                            "Number System Calculation",
                                            AppActions.formatCalculationForShare(result)
                                        )
                                    },
                                    onToggleFavorite = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onToggleFavorite()
                                    },
                                    onOpenExplanation = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onOpenExplanation()
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Recent Calculations strip
            if (recentCalculations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(18.dp))
                RecentCalculationsSection(
                    recent = recentCalculations.take(3),
                    onSelect = { item ->
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onLoadCalcHistoryItem(item)
                    },
                    onViewAll = onOpenHistory
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FrostedOperandRow(
    label: String,
    placeholder: String,
    value: String,
    error: String?,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    canRemove: Boolean,
    onRemove: () -> Unit,
    imeAction: ImeAction,
    onDone: () -> Unit,
    testTag: String
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(14.dp)
    val frostedBrush = Brush.verticalGradient(listOf(FrostedIcyTop, FrostedIcyBottom))
    val borderColor = when {
        error != null -> ErrorRed
        isDark -> NeonCyan.copy(alpha = 0.72f)
        else -> TealPrimary.copy(alpha = 0.50f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.width(120.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (canRemove) {
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .clickable(onClick = onRemove)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = shape,
                        ambientColor = if (isDark) NeonCyan.copy(alpha = 0.25f) else NavyDeep.copy(alpha = 0.12f),
                        spotColor = if (isDark) NeonCyan.copy(alpha = 0.25f) else NavyDeep.copy(alpha = 0.12f)
                    )
                    .clip(shape)
                    .background(frostedBrush)
                    .border(BorderStroke(1.2.dp, borderColor), shape)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = value,
                            onValueChange = onValueChange,
                            singleLine = true,
                            textStyle = MathTextStyles.Formula.copy(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0B172A)
                            ),
                            cursorBrush = SolidColor(TealPrimary),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Ascii,
                                imeAction = imeAction
                            ),
                            keyboardActions = KeyboardActions(onDone = { onDone() }),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(testTag)
                        )
                    }
                    if (value.isNotEmpty()) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E3A5F).copy(alpha = 0.85f))
                                .clickable(onClick = onClear),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear $label",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
        if (error != null) {
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 130.dp, top = 4.dp)
            )
        }
    }
}

@Composable
private fun CalculationResultSection(
    result: CalculationResult,
    isFavorite: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenExplanation: () -> Unit
) {
    var justCopied by remember(result.resultValue) { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    val expressionText = result.operands.joinToString(" ${result.operation.symbol} ") {
        MathUnicode.formatWithBase(it, result.numberSystem)
    } + " ="

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Bright Icy Frosted Result Card matching Panel 3
        FrostedLightGlassCard(
            modifier = Modifier.testTag("calc_result_card"),
            cornerRadius = 20.dp,
            elevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(SuccessGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "Result:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B172A)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ResultMiniPillButton(
                            icon = if (justCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            label = if (justCopied) "Copied" else "Copy",
                            tint = if (justCopied) SuccessGreen else Color(0xFF0F2942),
                            onClick = {
                                justCopied = true
                                onCopy()
                            },
                            testTag = "calc_copy_button"
                        )
                        ResultMiniPillButton(
                            icon = Icons.Default.Share,
                            label = "Share",
                            tint = Color(0xFF0F2942),
                            onClick = onShare,
                            testTag = "calc_share_button"
                        )
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("calc_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Toggle favorite",
                                tint = if (isFavorite) FavoriteGold else Color(0xFF475569),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = expressionText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                SelectionContainer {
                    Text(
                        text = result.resultValue,
                        style = MathTextStyles.ResultLarge.copy(fontSize = 30.sp),
                        color = Color(0xFF0B172A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_result_value_text")
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "${result.numberSystem.displayName} (Base ${result.numberSystem.base})",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF00776B)
                )
            }
        }

        // Glowing Explanation Button
        GlassActionButton(
            onClick = onOpenExplanation,
            brush = GlassBrushes.CyanBlueButton,
            shadowColor = NeonCyan,
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .testTag("calc_explanation_button")
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Explanation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun ResultMiniPillButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val shape = RoundedCornerShape(10.dp)
    Surface(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .clip(shape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = shape,
        color = Color(0xFFE6F4FA),
        border = BorderStroke(1.dp, Color(0xFF94D7EC))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tint
            )
        }
    }
}

@Composable
private fun RecentCalculationsSection(
    recent: List<CalculationHistoryEntity>,
    onSelect: (CalculationHistoryEntity) -> Unit,
    onViewAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Recent Calculations",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onViewAll) {
                Text("View All")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            recent.forEach { item ->
                val sys = NumberSystem.fromBase(item.base)
                val expr = item.operandsList().joinToString(" ${item.operationSymbol} ")
                GlassCard(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(item) },
                    cornerRadius = 14.dp,
                    elevation = 3.dp,
                    highlightGlow = false
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "($expr)${sys.subscript} = ${MathUnicode.formatWithBase(item.resultValue, sys)}",
                                style = MathTextStyles.Formula,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${sys.displayName} • ${item.operationName.lowercase().replaceFirstChar { it.uppercase() }}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (item.isFavorite) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Favorite",
                                tint = FavoriteGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
