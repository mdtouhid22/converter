package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.CalculationResult
import com.example.ui.components.AppActions
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassBrushes
import com.example.ui.components.GlassCard
import com.example.ui.theme.MathTextStyles
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculationExplanationScreen(
    result: CalculationResult?,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var menuExpanded by remember { mutableStateOf(false) }

    GlassBackground {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.Transparent,
            topBar = {
                Box(modifier = Modifier.background(GlassBrushes.HeaderGradient)) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Explanation",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        },
                        navigationIcon = {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("calc_explanation_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            if (result != null) {
                                IconButton(
                                    onClick = {
                                        AppActions.performHaptic(view, true)
                                        AppActions.shareText(
                                            context,
                                            "Calculation Explanation",
                                            AppActions.formatCalcExplanationForShare(result.explanation)
                                        )
                                    },
                                    modifier = Modifier.testTag("calc_explanation_top_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share explanation",
                                        tint = Color.White
                                    )
                                }
                            }
                            Box {
                                IconButton(onClick = { menuExpanded = true }) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Explanation options",
                                        tint = Color.White
                                    )
                                }
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false }
                                ) {
                                    if (result != null) {
                                        DropdownMenuItem(
                                            text = { Text("Copy Explanation") },
                                            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null) },
                                            onClick = {
                                                menuExpanded = false
                                                AppActions.copyToClipboard(
                                                    context,
                                                    "Calculation Explanation",
                                                    AppActions.formatCalcExplanationForShare(result.explanation)
                                                )
                                                scope.launch {
                                                    snackbarHostState.showSnackbar("Full explanation copied")
                                                }
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share Explanation") },
                                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                            onClick = {
                                                menuExpanded = false
                                                AppActions.shareText(
                                                    context,
                                                    "Calculation Explanation",
                                                    AppActions.formatCalcExplanationForShare(result.explanation)
                                                )
                                            }
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Settings") },
                                        leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                        onClick = {
                                            menuExpanded = false
                                            onOpenSettings()
                                        }
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White
                        )
                    )
                }
            }
        ) { innerPadding ->
            if (result == null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Perform a calculation first to view its step-by-step explanation.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                return@Scaffold
            }

            val explanation = result.explanation
            val fullShareText = remember(result) { AppActions.formatCalcExplanationForShare(explanation) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                SelectionContainer {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. Frosted Method Pill Header (Panel 6)
                        ExplanationMethodHeaderPill(title = explanation.methodTitle)

                        // 2. Original Numbers Card
                        GlassCard(
                            cornerRadius = 20.dp,
                            elevation = 8.dp,
                            highlightGlow = true
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlowingStepBadge(number = 0, labelOverride = "★")
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Original Numbers:",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• ${explanation.problemExpression}",
                                        style = MathTextStyles.Formula.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("calc_explanation_problem_text")
                                    )
                                    Text(
                                        text = "• Base : ${result.numberSystem.displayName} (Base ${result.numberSystem.base})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = explanation.introduction,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                DecorativeMathOrbBadge(
                                    text = result.operation.symbol,
                                    isConversion = false
                                )
                            }
                        }

                        // 3. Staggered Glowing Step Cards
                        explanation.steps.forEachIndexed { index, step ->
                            var visible by remember(explanation.solvedExpression, index) { mutableStateOf(false) }
                            LaunchedEffect(explanation.solvedExpression, index) {
                                delay(index * 70L)
                                visible = true
                            }
                            AnimatedVisibility(
                                visible = visible,
                                enter = fadeIn(tween(260)) + slideInVertically(
                                    initialOffsetY = { it / 6 },
                                    animationSpec = tween(260)
                                )
                            ) {
                                GlassExplanationStepCard(step = step)
                            }
                        }

                        // 4. Final Result Glowing Cyan Card + Verification Badge
                        ExplanationFinalResultCard(
                            stepNumber = explanation.steps.size + 1,
                            finalExpression = explanation.finalAnswer,
                            verificationNote = explanation.verificationNote,
                            cardTestTag = "calc_explanation_final_answer_card"
                        )

                        // 5. Bottom Twin Glossy Share & Copy Action Buttons (Panel 6)
                        ExplanationBottomActionButtons(
                            onShare = {
                                AppActions.shareText(context, "Calculation Explanation", fullShareText)
                            },
                            onCopy = {
                                AppActions.copyToClipboard(context, "Calculation Explanation", fullShareText)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar("Full explanation copied")
                                }
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}
