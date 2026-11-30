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
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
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
import com.example.data.local.HistoryEntity
import com.example.domain.math.MathUnicode
import com.example.domain.model.CalcOperation
import com.example.domain.model.ConversionResult
import com.example.domain.model.NumberSystem
import com.example.ui.CalculatorUiState
import com.example.ui.ConverterUiState
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.AppActions
import com.example.ui.components.FrostedLightGlassCard
import com.example.ui.components.GlassActionButton
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassBrushes
import com.example.ui.components.GlassCard
import com.example.ui.components.NumberSystemDropdown
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.components.WorkspaceTabBar
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.FrostedIcyBottom
import com.example.ui.theme.FrostedIcyTop
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.MathTextStyles
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkspaceScreen(
    uiState: ConverterUiState,
    calcState: CalculatorUiState,
    settings: AppSettings,
    recentHistory: List<HistoryEntity>,
    recentCalculations: List<CalculationHistoryEntity>,
    selectedTabIndex: Int,
    onBack: () -> Unit,
    onTabSelected: (Int) -> Unit,
    onInputChange: (String) -> Unit,
    onClearInput: () -> Unit,
    onSourceSystemSelected: (NumberSystem) -> Unit,
    onTargetSystemSelected: (NumberSystem) -> Unit,
    onSwapSystems: () -> Unit,
    onConvert: () -> Unit,
    onUseResultAsInput: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenExplanation: () -> Unit,
    onLoadHistoryItem: (HistoryEntity) -> Unit,
    onCalcSystemSelected: (NumberSystem) -> Unit,
    onCalcOperationSelected: (CalcOperation) -> Unit,
    onCalcOperandChange: (Int, String) -> Unit,
    onAddCalcOperand: () -> Unit,
    onRemoveCalcOperand: (Int) -> Unit,
    onClearCalcInputs: () -> Unit,
    onCalculate: () -> Unit,
    onToggleCalcFavorite: () -> Unit,
    onOpenCalcExplanation: () -> Unit,
    onLoadCalcHistoryItem: (CalculationHistoryEntity) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenScientific: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var overflowExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    val screenTitle = if (selectedTabIndex == 1) "Calculator" else "Number System Converter"

    GlassBackground {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = Color.Transparent,
            topBar = {
                Column(modifier = Modifier.background(GlassBrushes.HeaderGradient)) {
                    TopAppBar(
                        title = {
                            Text(
                                text = screenTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    onBack()
                                },
                                modifier = Modifier.testTag("workspace_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back to Home",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    onOpenHistory()
                                },
                                modifier = Modifier.testTag("workspace_history_button")
                            ) {
                                Icon(
                                    imageVector = if (selectedTabIndex == 1) Icons.Default.History else Icons.Default.BarChart,
                                    contentDescription = "History",
                                    tint = NeonCyanSoft
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { overflowExpanded = true },
                                    modifier = Modifier.testTag("overflow_menu_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "More options",
                                        tint = Color.White
                                    )
                                }
                                DropdownMenu(
                                    expanded = overflowExpanded,
                                    onDismissRequest = { overflowExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Settings") },
                                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                        onClick = {
                                            overflowExpanded = false
                                            onOpenSettings()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("History") },
                                        leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                                        onClick = {
                                            overflowExpanded = false
                                            onOpenHistory()
                                        }
                                    )
                                    HorizontalDivider()
                                    DropdownMenuItem(
                                        text = { Text("About App") },
                                        leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                        onClick = {
                                            overflowExpanded = false
                                            showAboutDialog = true
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Share App") },
                                        leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                        onClick = {
                                            overflowExpanded = false
                                            AppActions.shareText(
                                                context,
                                                "Converter TD",
                                                "Try Converter TD: Convert Binary, Decimal, Octal & Hexadecimal with step-by-step explanations!"
                                            )
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Privacy Policy") },
                                        leadingIcon = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                                        onClick = {
                                            overflowExpanded = false
                                            showPrivacyDialog = true
                                        }
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )

                    WorkspaceTabBar(
                        activeIndex = selectedTabIndex,
                        onSelectConvert = {
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onTabSelected(0)
                        },
                        onSelectCalculate = {
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onTabSelected(1)
                        },
                        onOpenLearn = {
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onOpenLearn()
                        },
                        onOpenScientific = {
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onOpenScientific()
                        }
                    )
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = selectedTabIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "workspace_tab_transition"
            ) { tabIndex ->
                if (tabIndex == 1) {
                    CalculateTabContent(
                        calcState = calcState,
                        settings = settings,
                        recentCalculations = recentCalculations,
                        onSystemSelected = onCalcSystemSelected,
                        onOperationSelected = onCalcOperationSelected,
                        onOperandChange = onCalcOperandChange,
                        onAddOperand = onAddCalcOperand,
                        onRemoveOperand = onRemoveCalcOperand,
                        onClearAllInputs = onClearCalcInputs,
                        onCalculate = onCalculate,
                        onToggleFavorite = onToggleCalcFavorite,
                        onOpenExplanation = onOpenCalcExplanation,
                        onLoadCalcHistoryItem = onLoadCalcHistoryItem,
                        onOpenHistory = onOpenHistory,
                        onShowSnackbar = { msg ->
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(msg)
                            }
                        }
                    )
                } else {
                    ConvertTabContent(
                        uiState = uiState,
                        settings = settings,
                        recentHistory = recentHistory,
                        onInputChange = onInputChange,
                        onClearInput = onClearInput,
                        onSourceSystemSelected = onSourceSystemSelected,
                        onTargetSystemSelected = onTargetSystemSelected,
                        onSwapSystems = onSwapSystems,
                        onConvert = onConvert,
                        onUseResultAsInput = onUseResultAsInput,
                        onToggleFavorite = onToggleFavorite,
                        onOpenExplanation = onOpenExplanation,
                        onLoadHistoryItem = onLoadHistoryItem,
                        onOpenHistory = onOpenHistory,
                        onShowSnackbar = { msg ->
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                snackbarHostState.showSnackbar(msg)
                            }
                        }
                    )
                }
            }
        }
    }

    if (showAboutDialog) {
        AboutAppDialog(onDismiss = { showAboutDialog = false })
    }
    if (showPrivacyDialog) {
        PrivacyPolicyDialog(onDismiss = { showPrivacyDialog = false })
    }
}

@Composable
private fun ConvertTabContent(
    uiState: ConverterUiState,
    settings: AppSettings,
    recentHistory: List<HistoryEntity>,
    onInputChange: (String) -> Unit,
    onClearInput: () -> Unit,
    onSourceSystemSelected: (NumberSystem) -> Unit,
    onTargetSystemSelected: (NumberSystem) -> Unit,
    onSwapSystems: () -> Unit,
    onConvert: () -> Unit,
    onUseResultAsInput: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenExplanation: () -> Unit,
    onLoadHistoryItem: (HistoryEntity) -> Unit,
    onOpenHistory: () -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val isDark = LocalIsDarkTheme.current

    val activeError = uiState.submitError ?: uiState.liveError
    var swapCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapCount * 180f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "swap_rotation"
    )

    val inputShape = RoundedCornerShape(16.dp)
    val frostedInputBrush = Brush.verticalGradient(listOf(FrostedIcyTop, FrostedIcyBottom))
    val inputBorder = when {
        activeError != null -> ErrorRed
        isDark -> NeonCyan.copy(alpha = 0.80f)
        else -> TealPrimary.copy(alpha = 0.55f)
    }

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
            // Main Glass Container (Panel 2)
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
                    // 1. Bright Icy Frosted Number Input Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = inputShape,
                                ambientColor = if (isDark) NeonCyan.copy(alpha = 0.30f) else NavyDeep.copy(alpha = 0.14f),
                                spotColor = if (isDark) NeonCyan.copy(alpha = 0.30f) else NavyDeep.copy(alpha = 0.14f)
                            )
                            .clip(inputShape)
                            .background(frostedInputBrush)
                            .border(BorderStroke(1.3.dp, inputBorder), inputShape)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                if (uiState.inputText.isEmpty()) {
                                    Text(
                                        text = "Enter a number (e.g. 1100.11)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color(0xFF475569),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                BasicTextField(
                                    value = uiState.inputText,
                                    onValueChange = onInputChange,
                                    singleLine = true,
                                    textStyle = MathTextStyles.InputLarge.copy(
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0B172A)
                                    ),
                                    cursorBrush = SolidColor(TealPrimary),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Ascii,
                                        imeAction = ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                            onConvert()
                                        }
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("number_input_field")
                                )
                            }
                            if (uiState.inputText.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1E3A5F).copy(alpha = 0.85f))
                                        .clickable {
                                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                            onClearInput()
                                        }
                                        .testTag("clear_input_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear input",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    AnimatedContent(
                        targetState = activeError,
                        label = "input_status_message"
                    ) { errorMessage ->
                        if (errorMessage != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp)
                                    .testTag("input_error_text"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            Text(
                                text = "${uiState.sourceSystem.displayName} (Base ${uiState.sourceSystem.base}) • Allowed: ${uiState.sourceSystem.allowedDigitsLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 2. [ Binary ▾ ] ⇄ [ Decimal ▾ ] Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NumberSystemDropdown(
                            label = "From",
                            selected = uiState.sourceSystem,
                            onSelected = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onSourceSystemSelected(it)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "source_system_dropdown",
                            showLabel = false
                        )

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isDark) Color(0xFF0A2738) else Color(0xFFE0F2FE)
                                )
                                .border(
                                    BorderStroke(1.dp, if (isDark) NeonCyan.copy(alpha = 0.5f) else TealPrimary.copy(alpha = 0.35f)),
                                    CircleShape
                                )
                                .clickable {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    swapCount++
                                    onSwapSystems()
                                }
                                .testTag("swap_systems_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "Swap source and target number systems",
                                tint = if (isDark) NeonCyanSoft else TealPrimary,
                                modifier = Modifier
                                    .size(21.dp)
                                    .rotate(swapRotation)
                            )
                        }

                        NumberSystemDropdown(
                            label = "To",
                            selected = uiState.targetSystem,
                            onSelected = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onTargetSystemSelected(it)
                            },
                            modifier = Modifier.weight(1f),
                            testTag = "target_system_dropdown",
                            showLabel = false
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 3. Full-width glossy 3D CONVERT Button
                    GlassActionButton(
                        onClick = {
                            focusManager.clearFocus()
                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                            onConvert()
                        },
                        brush = GlassBrushes.EmeraldCyanButton,
                        shadowColor = NeonCyan,
                        modifier = Modifier.testTag("convert_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CONVERT",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }

                    // 4. Result Card + Explanation Button
                    AnimatedVisibility(
                        visible = uiState.currentResult != null,
                        enter = fadeIn(tween(260)) + expandVertically(spring(stiffness = Spring.StiffnessMediumLow)),
                        exit = fadeOut(tween(160)) + shrinkVertically()
                    ) {
                        uiState.currentResult?.let { result ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                ResultAndExplanationSection(
                                    result = result,
                                    isFavorite = uiState.currentIsFavorite,
                                    onCopy = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        AppActions.copyToClipboard(context, "Converted Result", result.convertedValue)
                                        onShowSnackbar("Copied ${result.convertedValue} to clipboard")
                                    },
                                    onShare = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        AppActions.shareText(
                                            context,
                                            "Number System Conversion",
                                            AppActions.formatResultForShare(result)
                                        )
                                    },
                                    onToggleFavorite = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onToggleFavorite()
                                    },
                                    onUseAsInput = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onUseResultAsInput()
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

            Spacer(modifier = Modifier.height(14.dp))

            // 5. Quick Tip Glass Pill Card (matching bottom of Panel 2)
            QuickTipCard(
                sourceSystem = uiState.sourceSystem,
                targetSystem = uiState.targetSystem
            )

            // 6. Recent Conversions strip
            if (recentHistory.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                RecentConversionsSection(
                    recent = recentHistory.take(3),
                    onSelect = { item ->
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onLoadHistoryItem(item)
                    },
                    onViewAll = onOpenHistory
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ResultAndExplanationSection(
    result: ConversionResult,
    isFavorite: Boolean,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onUseAsInput: () -> Unit,
    onOpenExplanation: () -> Unit
) {
    var justCopied by remember(result.convertedValue) { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FrostedLightGlassCard(
            modifier = Modifier.testTag("result_card"),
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
                            testTag = "copy_result_button"
                        )
                        ResultMiniPillButton(
                            icon = Icons.Default.Share,
                            label = "Share",
                            tint = Color(0xFF0F2942),
                            onClick = onShare,
                            testTag = "share_result_button"
                        )
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("favorite_result_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = if (isFavorite) FavoriteGold else Color(0xFF475569),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${MathUnicode.formatWithBase(result.normalizedInput, result.sourceSystem)} =",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF475569),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                SelectionContainer {
                    Text(
                        text = result.convertedValue,
                        style = MathTextStyles.ResultLarge.copy(fontSize = 30.sp),
                        color = Color(0xFF0B172A),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("result_value_text")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${result.targetSystem.displayName} (Base ${result.targetSystem.base})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF00776B)
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF64748B)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onUseAsInput)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("reconvert_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Repeat,
                            contentDescription = "Reuse result",
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Reuse",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0284C7)
                        )
                    }
                }

                result.explanation.precisionNotice?.let { notice ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarningAmber.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }

        // Glowing Cyan-Blue Explanation Button
        GlassActionButton(
            onClick = onOpenExplanation,
            brush = GlassBrushes.CyanBlueButton,
            shadowColor = NeonCyan,
            modifier = Modifier
                .fillMaxWidth(0.76f)
                .testTag("explanation_button")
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
private fun QuickTipCard(
    sourceSystem: NumberSystem,
    targetSystem: NumberSystem
) {
    val tip = remember(sourceSystem, targetSystem) {
        when {
            sourceSystem == NumberSystem.BINARY && targetSystem == NumberSystem.DECIMAL ->
                "Binary uses only 0 and 1 — each bit doubles from right to left!"
            sourceSystem == NumberSystem.BINARY && targetSystem == NumberSystem.HEXADECIMAL ->
                "Group binary digits in 4s (8-4-2-1) from the decimal point!"
            sourceSystem == NumberSystem.BINARY && targetSystem == NumberSystem.OCTAL ->
                "Group binary digits in 3s (4-2-1) for instant octal conversion!"
            sourceSystem == NumberSystem.HEXADECIMAL ->
                "Hexadecimal uses 0–9 and A–F where A=10, B=11 ... F=15."
            sourceSystem == NumberSystem.OCTAL ->
                "Octal uses digits 0–7, each representing 3 binary bits."
            else ->
                "Divide integers repeatedly by Base ${targetSystem.base} and multiply fractions by ${targetSystem.base}."
        }
    }

    GlassCard(
        cornerRadius = 18.dp,
        elevation = 5.dp,
        highlightGlow = false
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(FavoriteGold.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lightbulb,
                    contentDescription = "Quick Tip",
                    tint = FavoriteGold,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quick Tip:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = tip,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RecentConversionsSection(
    recent: List<HistoryEntity>,
    onSelect: (HistoryEntity) -> Unit,
    onViewAll: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Recent Conversions",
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
                val src = NumberSystem.fromBase(item.sourceBase)
                val tgt = NumberSystem.fromBase(item.targetBase)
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
                                text = "${MathUnicode.formatWithBase(item.inputValue, src)} = ${MathUnicode.formatWithBase(item.resultValue, tgt)}",
                                style = MathTextStyles.Formula,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${src.displayName} → ${tgt.displayName}",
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
