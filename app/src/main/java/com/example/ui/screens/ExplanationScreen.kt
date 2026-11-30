package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.math.MathUnicode
import com.example.domain.model.ConversionResult
import com.example.domain.model.ExplanationStep
import com.example.ui.components.AppActions
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassBrushes
import com.example.ui.components.GlassCard
import com.example.ui.theme.EmeraldBright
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
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.WarningAmber
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplanationScreen(
    result: ConversionResult?,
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
                                modifier = Modifier.testTag("explanation_back_button")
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
                                            "Conversion Explanation",
                                            AppActions.formatExplanationForShare(result.explanation)
                                        )
                                    },
                                    modifier = Modifier.testTag("explanation_top_share_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share explanation",
                                        tint = Color.White
                                    )
                                }
                            }
                            Box {
                                IconButton(
                                    onClick = { menuExpanded = true },
                                    modifier = Modifier.testTag("explanation_menu_button")
                                ) {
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
                                                    "Conversion Explanation",
                                                    AppActions.formatExplanationForShare(result.explanation)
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
                                                    "Conversion Explanation",
                                                    AppActions.formatExplanationForShare(result.explanation)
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
                        text = "Convert a number first to view its step-by-step explanation.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(24.dp)
                    )
                }
                return@Scaffold
            }

            val explanation = result.explanation
            val fullShareText = remember(result) { AppActions.formatExplanationForShare(explanation) }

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

                        // 2. Original Conversion Summary Card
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
                                        text = "Original Conversion:",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "• ${explanation.problemExpression}",
                                        style = MathTextStyles.Formula.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.testTag("explanation_problem_text")
                                    )
                                    Text(
                                        text = "• From: ${result.sourceSystem.displayName} → ${result.targetSystem.displayName}",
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
                                    text = MathUnicode.formatWithBase(result.normalizedInput, result.sourceSystem)
                                        .take(6),
                                    isConversion = true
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

                        // 4. Final Result Glowing Cyan Card + Emerald Verification Badge
                        ExplanationFinalResultCard(
                            stepNumber = explanation.steps.size + 1,
                            finalExpression = explanation.finalAnswer,
                            verificationNote = explanation.verificationNote,
                            cardTestTag = "explanation_final_answer_card"
                        )

                        // Precision notice if non-terminating/truncated
                        explanation.precisionNotice?.let { notice ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = WarningAmber.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = notice,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // 5. Bottom Twin Glossy Share & Copy Action Buttons (Panel 6)
                        ExplanationBottomActionButtons(
                            onShare = {
                                AppActions.shareText(context, "Conversion Explanation", fullShareText)
                            },
                            onCopy = {
                                AppActions.copyToClipboard(context, "Conversion Explanation", fullShareText)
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

@Composable
internal fun ExplanationMethodHeaderPill(title: String) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(22.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = shape,
                ambientColor = if (isDark) NeonCyan.copy(alpha = 0.25f) else NavyDeep.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(
                if (isDark) {
                    Brush.verticalGradient(listOf(Color(0xD41B3552), Color(0xD80A1D33)))
                } else {
                    Brush.verticalGradient(listOf(FrostedIcyTop, FrostedIcyBottom))
                }
            )
            .border(
                BorderStroke(1.2.dp, if (isDark) NeonCyan.copy(alpha = 0.65f) else TealPrimary.copy(alpha = 0.45f)),
                shape
            ),
        shape = shape,
        color = Color.Transparent
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
internal fun GlowingStepBadge(
    number: Int,
    labelOverride: String? = null
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .shadow(6.dp, CircleShape, ambientColor = TurquoiseGlow)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(EmeraldBright, TealPrimary, Color(0xFF047857))
                )
            )
            .border(BorderStroke(1.3.dp, Color.White.copy(alpha = 0.85f)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = labelOverride ?: number.toString(),
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
    }
}

@Composable
internal fun DecorativeMathOrbBadge(
    text: String,
    isConversion: Boolean
) {
    val isDark = LocalIsDarkTheme.current
    Box(
        modifier = Modifier
            .size(52.dp)
            .shadow(8.dp, CircleShape, ambientColor = NeonCyan.copy(alpha = 0.55f))
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(
                        if (isDark) Color(0xFF0E445A) else Color(0xFFD6F4FC),
                        if (isDark) Color(0xFF061B2E) else Color(0xFFB5E6F6)
                    )
                )
            )
            .border(BorderStroke(1.3.dp, NeonCyan.copy(alpha = 0.72f)), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (isConversion) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = null,
                    tint = if (isDark) NeonCyanSoft else TealPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = text,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color.White else NavyDeep,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
        } else {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = if (isDark) NeonCyanSoft else TealPrimary,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

@Composable
internal fun GlassExplanationStepCard(step: ExplanationStep) {
    val isDark = LocalIsDarkTheme.current
    GlassCard(
        cornerRadius = 18.dp,
        elevation = 6.dp,
        highlightGlow = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlowingStepBadge(number = step.stepNumber)
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Step ${step.stepNumber}: ${step.title}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            step.formula?.let { formula ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDark) Color(0xFF0E2C42) else Color(0xFFE0F7FA),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "Formula: $formula",
                        style = MathTextStyles.Formula,
                        color = if (isDark) NeonCyanSoft else TealPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Text(
                text = step.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (step.calculationLines.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isDark) Color(0xAA040F1C) else Color(0xDCFFFFFF),
                    border = BorderStroke(
                        1.dp,
                        if (isDark) NeonCyan.copy(alpha = 0.32f) else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        step.calculationLines.forEach { line ->
                            Text(
                                text = line,
                                style = MathTextStyles.StepLine,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            step.resultHighlight?.let { highlight ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isDark) Color(0xFF0A3D4A) else Color(0xFFD1F5EE),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "Result: $highlight",
                            style = MathTextStyles.Formula,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) NeonCyanSoft else Color(0xFF004D40),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun ExplanationFinalResultCard(
    stepNumber: Int,
    finalExpression: String,
    verificationNote: String,
    cardTestTag: String
) {
    val isDark = LocalIsDarkTheme.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        GlassCard(
            modifier = Modifier.testTag(cardTestTag),
            cornerRadius = 20.dp,
            elevation = 8.dp,
            highlightGlow = true
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlowingStepBadge(number = stepNumber)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Final Result",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Glowing Cyan-Teal Final Answer Pill (matching Panel 6)
                val pillShape = RoundedCornerShape(16.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 10.dp,
                            shape = pillShape,
                            ambientColor = NeonCyan.copy(alpha = 0.55f),
                            spotColor = NeonCyan.copy(alpha = 0.55f)
                        )
                        .clip(pillShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF054B5C), Color(0xFF008FA3), Color(0xFF054B5C))
                            )
                        )
                        .border(BorderStroke(1.5.dp, NeonCyanSoft), pillShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = finalExpression,
                        style = MathTextStyles.InputLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Emerald Verification Pill Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isDark) Color(0xCC062724) else Color(0xE8ECFDF5),
            border = BorderStroke(1.2.dp, SuccessGreen.copy(alpha = 0.65f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.Top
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
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Calculation is correct!",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) EmeraldBright else Color(0xFF047857)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = verificationNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
internal fun ExplanationBottomActionButtons(
    onShare: () -> Unit,
    onCopy: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        GlassPillAction(
            icon = Icons.Default.Share,
            label = "Share",
            isDark = isDark,
            onClick = onShare,
            modifier = Modifier
                .weight(1f)
                .testTag("explanation_bottom_share_button")
        )
        GlassPillAction(
            icon = Icons.Default.ContentCopy,
            label = "Copy",
            isDark = isDark,
            onClick = onCopy,
            modifier = Modifier
                .weight(1f)
                .testTag("explanation_bottom_copy_button")
        )
    }
}

@Composable
private fun GlassPillAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .heightIn(min = 50.dp)
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = if (isDark) NeonCyan.copy(alpha = 0.35f) else NavyDeep.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(
                if (isDark) {
                    Brush.verticalGradient(listOf(Color(0xFF12324B), Color(0xFF081B2C)))
                } else {
                    Brush.verticalGradient(listOf(FrostedIcyTop, FrostedIcyBottom))
                }
            )
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                        endY = size.height * 0.45f
                    )
                )
            }
            .border(
                BorderStroke(1.3.dp, if (isDark) NeonCyan.copy(alpha = 0.65f) else TealPrimary.copy(alpha = 0.45f)),
                shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isDark) NeonCyanSoft else TealPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
