package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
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
import com.example.data.local.AppSettings
import com.example.data.local.CalculationHistoryEntity
import com.example.domain.math.MathUnicode
import com.example.domain.model.CalcOperation
import com.example.domain.model.CalculationResult
import com.example.domain.model.NumberSystem
import com.example.ui.CalculatorUiState
import com.example.ui.components.AppActions
import com.example.ui.components.NumberSystemDropdown
import com.example.ui.theme.ExplanationBlue
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.MathTextStyles
import com.example.ui.theme.SuccessGreen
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

    val calcInteraction = remember { MutableInteractionSource() }
    val isCalcPressed by calcInteraction.collectIsPressedAsState()
    val calcScale by animateFloatAsState(
        targetValue = if (isCalcPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "calc_press_scale"
    )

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
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Number System Dropdown + Clear Inputs Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NumberSystemDropdown(
                    label = "Number System",
                    selected = calcState.numberSystem,
                    onSelected = {
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onSystemSelected(it)
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "calc_system_dropdown"
                )

                if (anyInputFilled) {
                    OutlinedButton(
                        onClick = {
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onClearAllInputs()
                        },
                        modifier = Modifier
                            .heightIn(min = 56.dp)
                            .testTag("calc_clear_all_button"),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ClearAll,
                            contentDescription = "Clear all inputs",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "${calcState.numberSystem.displayName} (Base ${calcState.numberSystem.base}) • Allowed: ${calcState.numberSystem.allowedDigitsLabel} • Supports '.' & '-'",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 2. First Number Input
            OperandInputField(
                label = "First Number",
                placeholder = when (calcState.numberSystem) {
                    NumberSystem.BINARY -> "e.g. 10110"
                    NumberSystem.DECIMAL -> "e.g. 150"
                    NumberSystem.OCTAL -> "e.g. 75"
                    NumberSystem.HEXADECIMAL -> "e.g. FF"
                },
                value = calcState.operands.getOrElse(0) { "" },
                error = calcState.operandErrors.getOrNull(0),
                onValueChange = { onOperandChange(0, it) },
                onClear = { onOperandChange(0, "") },
                canRemove = false,
                onRemove = {},
                imeAction = ImeAction.Next,
                onDone = {},
                testTag = "calc_operand_0"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Operation Selector (+ / −)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CalcOperation.entries.forEach { op ->
                    val selected = calcState.operation == op
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onOperationSelected(op)
                            }
                            .testTag("calc_op_${op.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.5.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                            }
                        ),
                        tonalElevation = if (selected) 2.dp else 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (op == CalcOperation.ADDITION) Icons.Default.Add else Icons.Default.Remove,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${op.displayName} (${op.symbol})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Second (and additional) Number Inputs
            calcState.operands.drop(1).forEachIndexed { offset, value ->
                val actualIndex = offset + 1
                val isLast = actualIndex == calcState.operands.lastIndex
                val label = when (actualIndex) {
                    1 -> "Second Number"
                    2 -> "Third Number"
                    else -> "Number ${actualIndex + 1}"
                }

                OperandInputField(
                    label = label,
                    placeholder = when (calcState.numberSystem) {
                        NumberSystem.BINARY -> "e.g. 1010"
                        NumberSystem.DECIMAL -> "e.g. 75"
                        NumberSystem.OCTAL -> "e.g. 25"
                        NumberSystem.HEXADECIMAL -> "e.g. 1A"
                    },
                    value = value,
                    error = calcState.operandErrors.getOrNull(actualIndex),
                    onValueChange = { onOperandChange(actualIndex, it) },
                    onClear = { onOperandChange(actualIndex, "") },
                    canRemove = actualIndex >= 2,
                    onRemove = {
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onRemoveOperand(actualIndex)
                    },
                    imeAction = if (isLast) ImeAction.Done else ImeAction.Next,
                    onDone = {
                        focusManager.clearFocus()
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onCalculate()
                    },
                    testTag = "calc_operand_$actualIndex"
                )

                if (!isLast) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            // 5. Add Another Number option (only for Addition)
            AnimatedVisibility(
                visible = calcState.operation == CalcOperation.ADDITION && calcState.operands.size < 8,
                enter = fadeIn(tween(200)) + expandVertically(),
                exit = fadeOut(tween(150)) + shrinkVertically()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onAddOperand()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("calc_add_operand_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Add Another Number",
                            style = MaterialTheme.typography.labelLarge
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
                            .padding(top = 10.dp)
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

            Spacer(modifier = Modifier.height(18.dp))

            // 6. Full-width CALCULATE Button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                    onCalculate()
                },
                interactionSource = calcInteraction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .scale(calcScale)
                    .testTag("calculate_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 4.dp,
                    pressedElevation = 1.dp
                )
            ) {
                Text(
                    text = "CALCULATE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 7. Result Card + 8. Explanation Button
            AnimatedVisibility(
                visible = calcState.currentResult != null,
                enter = fadeIn(tween(260)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                exit = fadeOut(tween(160)) + shrinkVertically()
            ) {
                calcState.currentResult?.let { result ->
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

            // Recent Calculations strip
            if (recentCalculations.isNotEmpty()) {
                Spacer(modifier = Modifier.height(22.dp))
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
private fun OperandInputField(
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
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (canRemove) {
                TextButton(
                    onClick = onRemove,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Remove",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
            textStyle = MathTextStyles.InputLarge.copy(
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface
            ),
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            trailingIcon = {
                if (value.isNotEmpty()) {
                    IconButton(onClick = onClear) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear $label",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            isError = error != null,
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                errorContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                errorBorderColor = MaterialTheme.colorScheme.error
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onDone() }
            )
        )
        if (error != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = error,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("calc_result_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = "${result.numberSystem.displayName} (Base ${result.numberSystem.base}) • ${result.operation.displayName}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.testTag("calc_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = "Toggle favorite",
                            tint = if (isFavorite) FavoriteGold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = expressionText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(10.dp))

                SelectionContainer {
                    Text(
                        text = result.resultValue,
                        style = MathTextStyles.ResultLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calc_result_value_text")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${result.numberSystem.displayName} (Base ${result.numberSystem.base})",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            justCopied = true
                            onCopy()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("calc_copy_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (justCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = if (justCopied) SuccessGreen else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (justCopied) "Copied" else "Copy",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (justCopied) SuccessGreen else MaterialTheme.colorScheme.primary
                        )
                    }

                    OutlinedButton(
                        onClick = onShare,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("calc_share_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Share",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Blue Explanation Button
        Button(
            onClick = onOpenExplanation,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("calc_explanation_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ExplanationBlue,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 3.dp,
                pressedElevation = 1.dp
            )
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Explanation",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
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
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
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
