package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.material3.ripple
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.domain.math.AngleMode
import com.example.ui.ScientificUiState
import com.example.ui.components.AppActions
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassBrushes
import com.example.ui.components.GlassCard
import com.example.ui.theme.AlphaPurple
import com.example.ui.theme.DarkTealPrimary
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.ShiftAmber
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScientificCalculatorScreen(
    state: ScientificUiState,
    settings: AppSettings,
    onBack: () -> Unit,
    onToggleShift: () -> Unit,
    onToggleAlpha: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleFractionDisplay: () -> Unit,
    onAppendToken: (token: String, continueWithAnsOnPostEval: Boolean) -> Unit,
    onAppendExp: () -> Unit,
    onDelete: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var justCopied by remember { mutableStateOf(false) }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1800)
            justCopied = false
        }
    }

    val activeAnswerText = if (state.showFraction && state.fractionText != null) {
        state.fractionText
    } else {
        state.displayResult
    }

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
                                text = "Scientific Calculator",
                                style = MaterialTheme.typography.titleMedium,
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
                                modifier = Modifier.testTag("scientific_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        },
                        actions = {
                            // Glowing DEG ▾ / RAD ▾ mode pill in TopBar (Panel 5)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onToggleAngleMode()
                                    }
                                    .testTag("sci_key_mode"),
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF0A273B),
                                border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.78f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = state.angleMode.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = NeonCyanSoft
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Toggle DEG or RAD",
                                        tint = NeonCyanSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    AppActions.copyToClipboard(context, "Scientific Result", activeAnswerText)
                                    justCopied = true
                                    scope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar("Copied $activeAnswerText")
                                    }
                                },
                                modifier = Modifier.testTag("scientific_copy_button")
                            ) {
                                Icon(
                                    imageVector = if (justCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                    contentDescription = "Copy result",
                                    tint = if (justCopied) NeonCyanSoft else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    val exprLabel = state.lastEvaluatedExpression.ifBlank { state.expression.ifBlank { "0" } }
                                    AppActions.shareText(
                                        context,
                                        "Scientific Calculation",
                                        "Converter TD (FX-100MS, ${state.angleMode.name})\n$exprLabel = $activeAnswerText"
                                    )
                                },
                                modifier = Modifier.testTag("scientific_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share calculation",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )
                }
            }
        ) { innerPadding ->
            // Full-Screen Edge-to-Edge Responsive Scientific Layout (NO scroll wrapper clipping keypad)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 1. Top Dark Glass LCD Display
                ScientificLcdDisplay(
                    state = state,
                    isDark = isDark,
                    onToggleShift = {
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onToggleShift()
                    },
                    onToggleAlpha = {
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onToggleAlpha()
                    },
                    onToggleAngleMode = {
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onToggleAngleMode()
                    },
                    onToggleFractionDisplay = {
                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                        onToggleFractionDisplay()
                    }
                )

                // 2. Full-Height Responsive 8-Row Keypad occupying 100% remaining vertical space
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Row 1 (6 cols): SHIFT, ALPHA, M+, M−, MR, MC
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.86f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SciKeyButton(
                            label = "SHIFT",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.SHIFT,
                            testTag = "sci_key_shift",
                            contentDesc = "Shift secondary functions",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onToggleShift()
                            }
                        )
                        SciKeyButton(
                            label = "ALPHA",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.ALPHA,
                            testTag = "sci_key_alpha",
                            contentDesc = "Alpha alternate functions",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onToggleAlpha()
                            }
                        )
                        SciKeyButton(
                            label = "M+",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = false,
                            isAlphaActive = false,
                            role = SciKeyRole.MEMORY,
                            testTag = "sci_key_m_plus",
                            contentDesc = "Memory add",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onMemoryAdd()
                            }
                        )
                        SciKeyButton(
                            label = "M−",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = false,
                            isAlphaActive = false,
                            role = SciKeyRole.MEMORY,
                            testTag = "sci_key_m_minus",
                            contentDesc = "Memory subtract",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onMemorySubtract()
                            }
                        )
                        SciKeyButton(
                            label = "MR",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = false,
                            isAlphaActive = false,
                            role = SciKeyRole.MEMORY,
                            testTag = "sci_key_mr",
                            contentDesc = "Memory recall",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onMemoryRecall()
                            }
                        )
                        SciKeyButton(
                            label = "MC",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = false,
                            isAlphaActive = false,
                            role = SciKeyRole.MEMORY,
                            testTag = "sci_key_mc",
                            contentDesc = "Memory clear",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onMemoryClear()
                            }
                        )
                    }

                    // Row 2 (6 cols): sin, cos, tan, log, ln, a/b (S⇔D)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.92f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SciKeyButton(
                            label = "sin",
                            shiftLabel = "sin⁻¹",
                            alphaLabel = "sinh⁻¹",
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_sin",
                            contentDesc = "Sine, inverse sine, or inverse hyperbolic sine",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                val token = when {
                                    state.isAlphaActive -> "sinh⁻¹("
                                    state.isShiftActive -> "sin⁻¹("
                                    else -> "sin("
                                }
                                onAppendToken(token, false)
                            }
                        )
                        SciKeyButton(
                            label = "cos",
                            shiftLabel = "cos⁻¹",
                            alphaLabel = "cosh⁻¹",
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_cos",
                            contentDesc = "Cosine, inverse cosine, or inverse hyperbolic cosine",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                val token = when {
                                    state.isAlphaActive -> "cosh⁻¹("
                                    state.isShiftActive -> "cos⁻¹("
                                    else -> "cos("
                                }
                                onAppendToken(token, false)
                            }
                        )
                        SciKeyButton(
                            label = "tan",
                            shiftLabel = "tan⁻¹",
                            alphaLabel = "tanh⁻¹",
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_tan",
                            contentDesc = "Tangent, inverse tangent, or inverse hyperbolic tangent",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                val token = when {
                                    state.isAlphaActive -> "tanh⁻¹("
                                    state.isShiftActive -> "tan⁻¹("
                                    else -> "tan("
                                }
                                onAppendToken(token, false)
                            }
                        )
                        SciKeyButton(
                            label = "log",
                            shiftLabel = "10ˣ",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_log",
                            contentDesc = "Base 10 logarithm or 10 to power x",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken(if (state.isShiftActive) "10^(" else "log(", false)
                            }
                        )
                        SciKeyButton(
                            label = "ln",
                            shiftLabel = "eˣ",
                            alphaLabel = "e",
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_ln",
                            contentDesc = "Natural logarithm, e to x, or Euler constant e",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                val token = when {
                                    state.isAlphaActive -> "e"
                                    state.isShiftActive -> "e^("
                                    else -> "ln("
                                }
                                onAppendToken(token, false)
                            }
                        )
                        SciKeyButton(
                            label = "a/b",
                            shiftLabel = "S⇔D",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_fraction",
                            contentDesc = "Fraction bar or convert decimal to fraction",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                if (state.isShiftActive) {
                                    onToggleFractionDisplay()
                                } else {
                                    onAppendToken("/", true)
                                }
                            }
                        )
                    }

                    // Row 3 (6 cols): sinh, cosh, tanh, 1/x, n!, π (SHIFT -> e)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.92f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SciKeyButton(
                            label = "sinh",
                            shiftLabel = "sinh⁻¹",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_sinh",
                            contentDesc = "Hyperbolic sine",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken(if (state.isShiftActive) "sinh⁻¹(" else "sinh(", false)
                            }
                        )
                        SciKeyButton(
                            label = "cosh",
                            shiftLabel = "cosh⁻¹",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_cosh",
                            contentDesc = "Hyperbolic cosine",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken(if (state.isShiftActive) "cosh⁻¹(" else "cosh(", false)
                            }
                        )
                        SciKeyButton(
                            label = "tanh",
                            shiftLabel = "tanh⁻¹",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_tanh",
                            contentDesc = "Hyperbolic tangent",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken(if (state.isShiftActive) "tanh⁻¹(" else "tanh(", false)
                            }
                        )
                        SciKeyButton(
                            label = "1/x",
                            shiftLabel = "%",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_reciprocal",
                            contentDesc = "Reciprocal or percentage",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken(if (state.isShiftActive) "%" else "⁻¹", true)
                            }
                        )
                        SciKeyButton(
                            label = "n!",
                            shiftLabel = "eˣ",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_factorial",
                            contentDesc = "Factorial or e to power x",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                if (state.isShiftActive) {
                                    onAppendToken("e^(", false)
                                } else {
                                    onAppendToken("!", true)
                                }
                            }
                        )
                        SciKeyButton(
                            label = "π",
                            shiftLabel = "e",
                            alphaLabel = "e",
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_pi",
                            contentDesc = "Pi constant or Euler constant e",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                val token = if (state.isShiftActive || state.isAlphaActive) "e" else "π"
                                onAppendToken(token, false)
                            }
                        )
                    }

                    // Row 4 (6 cols): (, ), √, x², xʸ, ÷
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.92f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        SciKeyButton(
                            label = "(",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = false,
                            isAlphaActive = false,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_lparen",
                            contentDesc = "Left parenthesis",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken("(", false)
                            }
                        )
                        SciKeyButton(
                            label = ")",
                            shiftLabel = null,
                            alphaLabel = null,
                            isShiftActive = false,
                            isAlphaActive = false,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_rparen",
                            contentDesc = "Right parenthesis",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken(")", false)
                            }
                        )
                        SciKeyButton(
                            label = "√",
                            shiftLabel = "x²",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_sqrt",
                            contentDesc = "Square root or square",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                if (state.isShiftActive) {
                                    onAppendToken("²", true)
                                } else {
                                    onAppendToken("√(", false)
                                }
                            }
                        )
                        SciKeyButton(
                            label = "x²",
                            shiftLabel = "√",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_square",
                            contentDesc = "Square",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                if (state.isShiftActive) {
                                    onAppendToken("√(", false)
                                } else {
                                    onAppendToken("²", true)
                                }
                            }
                        )
                        SciKeyButton(
                            label = "xʸ",
                            shiftLabel = "10ˣ",
                            alphaLabel = null,
                            isShiftActive = state.isShiftActive,
                            isAlphaActive = state.isAlphaActive,
                            role = SciKeyRole.FUNCTION,
                            testTag = "sci_key_power",
                            contentDesc = "Power x to y or 10 to x",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                if (state.isShiftActive) {
                                    onAppendToken("10^(", false)
                                } else {
                                    onAppendToken("^", true)
                                }
                            }
                        )
                        NumKeyButton(
                            label = "÷",
                            role = NumKeyRole.OPERATOR,
                            testTag = "sci_key_div",
                            contentDesc = "Divide",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken("÷", true)
                            }
                        )
                    }

                    // Row 5 (5 cols): 7, 8, 9, DEL, AC
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.06f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("7", "8", "9").forEach { digit ->
                            NumKeyButton(
                                label = digit,
                                role = NumKeyRole.DIGIT,
                                testTag = "sci_key_$digit",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    onAppendToken(digit, false)
                                }
                            )
                        }
                        NumKeyButton(
                            label = "DEL",
                            role = NumKeyRole.DESTRUCTIVE,
                            testTag = "sci_key_del",
                            contentDesc = "Delete",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onDelete()
                            }
                        )
                        NumKeyButton(
                            label = "AC",
                            role = NumKeyRole.DESTRUCTIVE,
                            testTag = "sci_key_ac",
                            contentDesc = "All clear",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onClearAll()
                            }
                        )
                    }

                    // Row 6 (5 cols): 4, 5, 6, ×, −
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.06f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("4", "5", "6").forEach { digit ->
                            NumKeyButton(
                                label = digit,
                                role = NumKeyRole.DIGIT,
                                testTag = "sci_key_$digit",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    onAppendToken(digit, false)
                                }
                            )
                        }
                        NumKeyButton(
                            label = "×",
                            role = NumKeyRole.OPERATOR,
                            testTag = "sci_key_mul",
                            contentDesc = "Multiply",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken("×", true)
                            }
                        )
                        NumKeyButton(
                            label = "−",
                            role = NumKeyRole.OPERATOR,
                            testTag = "sci_key_sub",
                            contentDesc = "Subtract or negative",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onAppendToken("−", true)
                            }
                        )
                    }

                    // Rows 7 & 8 (4 cols left x 2 rows + tall glowing emerald '=' on right, matching Panel 5!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(2.14f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(4f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Row 7: 1, 2, 3, +
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("1", "2", "3").forEach { digit ->
                                    NumKeyButton(
                                        label = digit,
                                        role = NumKeyRole.DIGIT,
                                        testTag = "sci_key_$digit",
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = {
                                            AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                            onAppendToken(digit, false)
                                        }
                                    )
                                }
                                NumKeyButton(
                                    label = "+",
                                    role = NumKeyRole.OPERATOR,
                                    testTag = "sci_key_add",
                                    contentDesc = "Add",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onAppendToken("+", true)
                                    }
                                )
                            }

                            // Row 8: 0, ., EXP (ALPHA->e), Ans (SHIFT->(-))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                NumKeyButton(
                                    label = "0",
                                    role = NumKeyRole.DIGIT,
                                    testTag = "sci_key_0",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onAppendToken("0", false)
                                    }
                                )
                                NumKeyButton(
                                    label = ".",
                                    role = NumKeyRole.DIGIT,
                                    testTag = "sci_key_dot",
                                    contentDesc = "Decimal point",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onAppendToken(".", false)
                                    }
                                )
                                NumKeyButton(
                                    label = if (state.isAlphaActive) "e" else "EXP",
                                    role = NumKeyRole.DIGIT,
                                    testTag = "sci_key_exp",
                                    contentDesc = "Scientific notation exponent or Euler constant e",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        if (state.isAlphaActive) {
                                            onAppendToken("e", false)
                                        } else {
                                            onAppendExp()
                                        }
                                    }
                                )
                                NumKeyButton(
                                    label = if (state.isShiftActive) "(−)" else "Ans",
                                    role = NumKeyRole.OPERATOR,
                                    testTag = "sci_key_ans",
                                    contentDesc = "Previous answer or negative sign",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        if (state.isShiftActive) {
                                            onAppendToken("−", false)
                                        } else {
                                            onAppendToken("Ans", false)
                                        }
                                    }
                                )
                            }
                        }

                        // Tall 2-row Emerald Glossy '=' Button
                        NumKeyButton(
                            label = "=",
                            role = NumKeyRole.EQUALS,
                            testTag = "sci_key_equals",
                            contentDesc = "Equals",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onEvaluate()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScientificLcdDisplay(
    state: ScientificUiState,
    isDark: Boolean,
    onToggleShift: () -> Unit,
    onToggleAlpha: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleFractionDisplay: () -> Unit
) {
    val lcdInnerBg = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF071625), Color(0xFF0B2233))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xFFE7F6F5), Color(0xFFF3FBFC))
        )
    }

    GlassCard(
        cornerRadius = 18.dp,
        elevation = 8.dp,
        highlightGlow = true,
        modifier = Modifier.testTag("scientific_lcd_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(lcdInnerBg)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            // Top Status Indicators Bar (SHIFT | ALPHA | DEG/RAD | M | S⇔D)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LcdIndicatorPill(
                    text = "SHIFT",
                    active = state.isShiftActive,
                    activeColor = ShiftAmber,
                    onClick = onToggleShift,
                    testTag = "lcd_shift_indicator"
                )
                LcdIndicatorPill(
                    text = "ALPHA",
                    active = state.isAlphaActive,
                    activeColor = AlphaPurple,
                    onClick = onToggleAlpha,
                    testTag = "lcd_alpha_indicator"
                )
                LcdIndicatorPill(
                    text = state.angleMode.name,
                    active = true,
                    activeColor = if (isDark) NeonCyan else TealPrimary,
                    onClick = onToggleAngleMode,
                    testTag = "lcd_angle_indicator"
                )
                if (state.hasMemory) {
                    LcdIndicatorPill(
                        text = "M",
                        active = true,
                        activeColor = EmeraldBright,
                        onClick = null,
                        testTag = "lcd_memory_indicator"
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (state.fractionText != null) {
                    LcdIndicatorPill(
                        text = if (state.showFraction) "FRAC" else "S⇔D",
                        active = state.showFraction,
                        activeColor = if (isDark) NeonCyanSoft else TealSecondary,
                        onClick = onToggleFractionDisplay,
                        testTag = "lcd_fraction_toggle"
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Multi-line Expression Display (right-aligned for clean calculator feel)
            val exprText = when {
                state.justEvaluated && state.lastEvaluatedExpression.isNotEmpty() ->
                    state.lastEvaluatedExpression
                state.expression.isNotEmpty() -> state.expression
                else -> "0"
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 30.dp, max = 56.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = exprText,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    color = if (isDark) Color(0xFFB4D6EB) else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("scientific_expression_text")
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Large Bold Result / Error Display
            val mainDisplayText = when {
                state.errorMessage != null -> state.errorMessage
                state.showFraction && state.fractionText != null -> state.fractionText
                else -> state.displayResult
            }
            val resultColor = when {
                state.errorMessage != null -> if (isDark) ErrorRedDark else ErrorRed
                else -> if (isDark) Color.White else MaterialTheme.colorScheme.onSurface
            }

            AnimatedContent(
                targetState = mainDisplayText,
                label = "scientific_result_anim"
            ) { displayText ->
                SelectionContainer {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = displayText,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (displayText.length > 13) 24.sp else 33.sp,
                            lineHeight = 38.sp,
                            color = resultColor,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.testTag("scientific_result_text")
                        )
                    }
                }
            }

            // Secondary subtle fraction preview when available
            if (state.errorMessage == null && state.fractionText != null) {
                Text(
                    text = if (state.showFraction) "= ${state.displayResult}" else "≈ ${state.fractionText} (tap S⇔D)",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.5.sp,
                    color = if (isDark) NeonCyanSoft else TealPrimary,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LcdIndicatorPill(
    text: String,
    active: Boolean,
    activeColor: Color,
    onClick: (() -> Unit)?,
    testTag: String
) {
    val bgColor = if (active) activeColor.copy(alpha = 0.22f) else Color.Transparent
    val borderColor = if (active) activeColor.copy(alpha = 0.70f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
    val txtColor = if (active) activeColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .testTag(testTag),
        shape = RoundedCornerShape(6.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Text(
            text = text,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = txtColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

private enum class SciKeyRole {
    SHIFT, ALPHA, MODE, MEMORY, FUNCTION
}

@Composable
private fun SciKeyButton(
    label: String,
    shiftLabel: String?,
    alphaLabel: String?,
    isShiftActive: Boolean,
    isAlphaActive: Boolean,
    role: SciKeyRole,
    testTag: String,
    contentDesc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sci_key_scale"
    )

    val shape = RoundedCornerShape(12.dp)

    val (bgBrush, borderColor, textColor) = when (role) {
        SciKeyRole.SHIFT -> if (isShiftActive) {
            Triple(
                Brush.verticalGradient(listOf(Color(0xFFFCD34D), ShiftAmber, Color(0xFFD97706))),
                Color(0xFFFEF3C7),
                Color(0xFF1F1600)
            )
        } else {
            Triple(
                Brush.verticalGradient(
                    listOf(Color(0xFFFBBF24), Color(0xFFD97706), Color(0xFF92400E))
                ),
                Color(0xFFFDE68A).copy(alpha = 0.78f),
                Color(0xFF1F1400)
            )
        }

        SciKeyRole.ALPHA -> if (isAlphaActive) {
            Triple(
                Brush.verticalGradient(listOf(Color(0xFFC084FC), AlphaPurple, Color(0xFF7E22CE))),
                Color(0xFFF3E8FF),
                Color.White
            )
        } else {
            Triple(
                Brush.verticalGradient(
                    listOf(Color(0xFF9333EA), Color(0xFF6B21A8), Color(0xFF4C1D95))
                ),
                Color(0xFFD8B4FE).copy(alpha = 0.75f),
                Color.White
            )
        }

        SciKeyRole.MODE -> Triple(
            Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF143C57), Color(0xFF0A2233))
                else listOf(Color(0xFFE0F2FE), Color(0xFFBAE6FD))
            ),
            if (isDark) NeonCyan.copy(alpha = 0.60f) else TealPrimary.copy(alpha = 0.45f),
            if (isDark) NeonCyanSoft else Color(0xFF075985)
        )

        SciKeyRole.MEMORY -> Triple(
            Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF1C2D46), Color(0xFF0D1829))
                else listOf(Color(0xFFECFEFF), Color(0xFFCFFAFE))
            ),
            if (isDark) NeonCyan.copy(alpha = 0.42f) else TealPrimary.copy(alpha = 0.35f),
            if (isDark) Color(0xFFE2F4FF) else TealPrimary
        )

        SciKeyRole.FUNCTION -> Triple(
            Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF172B44), Color(0xFF0A1728))
                else listOf(Color(0xF8FFFFFF), Color(0xFFE6F3F9))
            ),
            when {
                isAlphaActive && alphaLabel != null -> AlphaPurple.copy(alpha = 0.85f)
                isShiftActive && shiftLabel != null -> ShiftAmber.copy(alpha = 0.85f)
                isDark -> NeonCyan.copy(alpha = 0.44f)
                else -> TealPrimary.copy(alpha = 0.28f)
            },
            when {
                isAlphaActive && alphaLabel != null -> Color(0xFFE9D5FF)
                isShiftActive && shiftLabel != null -> if (isDark) ShiftAmber else Color(0xFFB45309)
                isDark -> Color.White
                else -> NavyDeep
            }
        )
    }

    val activeMainLabel = when {
        isAlphaActive && alphaLabel != null -> alphaLabel
        isShiftActive && shiftLabel != null -> shiftLabel
        else -> label
    }
    val topLegendLabel = when {
        isAlphaActive && alphaLabel != null -> label
        isShiftActive && shiftLabel != null -> label
        shiftLabel != null -> shiftLabel
        alphaLabel != null -> alphaLabel
        else -> null
    }
    val topLegendColor = when {
        isAlphaActive && alphaLabel != null -> Color(0xFFD8B4FE)
        shiftLabel != null -> if (isDark) ShiftAmber.copy(alpha = 0.90f) else Color(0xFFB45309)
        else -> Color(0xFFD8B4FE)
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 1.dp else 5.dp,
                shape = shape,
                ambientColor = if (isDark) NeonCyan.copy(alpha = 0.22f) else NavyDeep.copy(alpha = 0.16f),
                spotColor = if (isDark) NeonCyan.copy(alpha = 0.22f) else NavyDeep.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(bgBrush)
            .drawBehind {
                // Specular glossy highlight band on top half of 3D keycap
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                        endY = size.height * 0.42f
                    )
                )
            }
            .border(BorderStroke(1.1.dp, borderColor), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = NeonCyan.copy(alpha = 0.28f)),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (topLegendLabel != null) {
                Text(
                    text = topLegendLabel,
                    fontSize = 8.5.sp,
                    lineHeight = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = topLegendColor,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }
            Text(
                text = activeMainLabel,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = when {
                    activeMainLabel.length >= 6 -> 10.sp
                    activeMainLabel.length >= 5 -> 11.sp
                    else -> 12.5.sp
                },
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip
            )
        }
    }
}

private enum class NumKeyRole {
    DIGIT, OPERATOR, DESTRUCTIVE, EQUALS
}

@Composable
private fun NumKeyButton(
    label: String,
    role: NumKeyRole,
    testTag: String,
    modifier: Modifier = Modifier,
    contentDesc: String = label,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "num_key_scale"
    )

    val shape = RoundedCornerShape(14.dp)

    val (bgBrush, borderColor, contentColor) = when (role) {
        NumKeyRole.DIGIT -> Triple(
            Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF1B2E48), Color(0xFF0E1B2E))
                else listOf(Color(0xFFFFFFFF), Color(0xFFEAF3F9))
            ),
            if (isDark) NeonCyan.copy(alpha = 0.48f) else Color(0xFF94A3B8),
            if (isDark) Color.White else NavyDeep
        )

        NumKeyRole.OPERATOR -> Triple(
            Brush.verticalGradient(
                if (isDark) listOf(Color(0xFF153D4E), Color(0xFF0A2431))
                else listOf(Color(0xFFDDF7F3), Color(0xFFC2EFE9))
            ),
            if (isDark) NeonCyan.copy(alpha = 0.62f) else TealPrimary.copy(alpha = 0.50f),
            if (isDark) NeonCyanSoft else TealPrimary
        )

        NumKeyRole.DESTRUCTIVE -> Triple(
            Brush.verticalGradient(
                listOf(Color(0xFFEF4444), Color(0xFFDC2626), Color(0xFF991B1B))
            ),
            Color(0xFFFCA5A5).copy(alpha = 0.85f),
            Color.White
        )

        NumKeyRole.EQUALS -> Triple(
            Brush.verticalGradient(
                listOf(EmeraldBright, Color(0xFF00B87A), Color(0xFF007853))
            ),
            Color(0xFFA7F3D0).copy(alpha = 0.90f),
            Color.White
        )
    }

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 1.dp else if (role == NumKeyRole.EQUALS) 10.dp else 5.dp,
                shape = shape,
                ambientColor = when (role) {
                    NumKeyRole.EQUALS -> EmeraldBright.copy(alpha = 0.60f)
                    NumKeyRole.DESTRUCTIVE -> ErrorRed.copy(alpha = 0.45f)
                    else -> if (isDark) NeonCyan.copy(alpha = 0.24f) else NavyDeep.copy(alpha = 0.18f)
                },
                spotColor = when (role) {
                    NumKeyRole.EQUALS -> EmeraldBright.copy(alpha = 0.60f)
                    NumKeyRole.DESTRUCTIVE -> ErrorRed.copy(alpha = 0.45f)
                    else -> if (isDark) NeonCyan.copy(alpha = 0.24f) else NavyDeep.copy(alpha = 0.18f)
                }
            )
            .clip(shape)
            .background(bgBrush)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.24f), Color.Transparent),
                        endY = size.height * 0.42f
                    )
                )
            }
            .border(BorderStroke(1.2.dp, borderColor), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = if (role == NumKeyRole.EQUALS) Color.White.copy(alpha = 0.35f) else NeonCyan.copy(alpha = 0.25f)),
                role = Role.Button,
                onClick = onClick
            )
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
            .padding(2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = when {
                role == NumKeyRole.EQUALS -> 28.sp
                label == "Ans" || label == "EXP" || label == "DEL" || label == "AC" || label == "(−)" -> 15.sp
                else -> 21.sp
            },
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            softWrap = false
        )
    }
}
