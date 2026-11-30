package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettings
import com.example.ui.components.AboutAppDialog
import com.example.ui.components.AppActions
import com.example.ui.components.ConverterTdInfinityLogo
import com.example.ui.components.GlassBackground
import com.example.ui.components.PrivacyPolicyDialog
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    settings: AppSettings,
    onOpenConvert: () -> Unit,
    onOpenCalculate: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenScientific: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isDark = LocalIsDarkTheme.current

    var menuExpanded by remember { mutableStateOf(false) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }

    val primaryHeadingColor = if (isDark) Color.White else NavyDeep
    val accentHeadingColor = if (isDark) NeonCyan else TealPrimary

    GlassBackground {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        Box {
                            IconButton(
                                onClick = {
                                    AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                    menuExpanded = true
                                },
                                modifier = Modifier.testTag("home_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Menu,
                                    contentDescription = "Open menu",
                                    tint = if (isDark) Color.White else NavyDeep
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("History") },
                                    leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenHistory()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenSettings()
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("About App") },
                                    leadingIcon = { Icon(Icons.Default.Info, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        showAboutDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Share App") },
                                    leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        AppActions.shareText(
                                            context,
                                            "Converter TD",
                                            "Try Converter TD: Convert Binary, Decimal, Octal & Hexadecimal, compute with steps, and use the FX-100MS Scientific Calculator!"
                                        )
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Privacy Policy") },
                                    leadingIcon = { Icon(Icons.Default.PrivacyTip, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        showPrivacyDialog = true
                                    }
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onOpenHistory()
                            },
                            modifier = Modifier.testTag("home_history_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = "History",
                                tint = if (isDark) NeonCyanSoft else TealPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onOpenSettings()
                            },
                            modifier = Modifier.testTag("home_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = if (isDark) NeonCyanSoft else TealPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            }
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val viewportHeight = maxHeight
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .heightIn(min = viewportHeight)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Brand Header
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ConverterTdInfinityLogo(
                                modifier = Modifier
                                    .size(width = 112.dp, height = 66.dp)
                                    .testTag("home_logo")
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = primaryHeadingColor, fontWeight = FontWeight.ExtraBold)) {
                                        append("Converter ")
                                    }
                                    withStyle(SpanStyle(color = accentHeadingColor, fontWeight = FontWeight.ExtraBold)) {
                                        append("TD")
                                    }
                                },
                                fontSize = 34.sp,
                                letterSpacing = 0.5.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.testTag("home_title")
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Convert • Calculate • Learn • Explore",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color(0xFFBBD6EA) else Color(0xFF475569),
                                textAlign = TextAlign.Center
                            )
                        }

                        // Center 2x2 Feature Icon Cards (centered vertically & horizontally)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                DashboardFeatureCard(
                                    title = "CONVERT",
                                    subtitle = "Number Conversion",
                                    icon = Icons.Default.Sync,
                                    cardGradient = listOf(
                                        Color(0xFFE0FFFB),
                                        Color(0xFF8FF3EA),
                                        Color(0xFF39D2C4)
                                    ),
                                    borderColor = Color(0xFF5EEAD4),
                                    glowColor = Color(0xFF14F1D9),
                                    iconTint = Color(0xFF044E54),
                                    arrowBg = Color(0xFF063D49),
                                    testTag = "home_card_convert",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onOpenConvert()
                                    }
                                )

                                DashboardFeatureCard(
                                    title = "CALCULATE",
                                    subtitle = "Addition & Subtraction",
                                    icon = Icons.Default.Exposure,
                                    cardGradient = listOf(
                                        Color(0xFFE6F4FF),
                                        Color(0xFF9CD1FF),
                                        Color(0xFF53A8FB)
                                    ),
                                    borderColor = Color(0xFF7DD3FC),
                                    glowColor = Color(0xFF38BDF8),
                                    iconTint = Color(0xFF0C3B78),
                                    arrowBg = Color(0xFF0C3468),
                                    testTag = "home_card_calculate",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onOpenCalculate()
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                DashboardFeatureCard(
                                    title = "LEARN",
                                    subtitle = "Mathematics Lessons",
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    cardGradient = listOf(
                                        Color(0xFFF0E8FF),
                                        Color(0xFFC8B4FF),
                                        Color(0xFF9C84F7)
                                    ),
                                    borderColor = Color(0xFFC4B5FD),
                                    glowColor = Color(0xFFA78BFA),
                                    iconTint = Color(0xFF3B1E8A),
                                    arrowBg = Color(0xFF371C7A),
                                    testTag = "home_card_learn",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onOpenLearn()
                                    }
                                )

                                DashboardFeatureCard(
                                    title = "SCIENTIFIC",
                                    subtitle = "FX-100MS Style",
                                    icon = Icons.Default.Functions,
                                    cardGradient = listOf(
                                        Color(0xFFE6FCFF),
                                        Color(0xFFA2EEFC),
                                        Color(0xFF42C7E8)
                                    ),
                                    borderColor = Color(0xFF67E8F9),
                                    glowColor = NeonCyan,
                                    iconTint = Color(0xFF08425B),
                                    arrowBg = Color(0xFF08394F),
                                    testTag = "home_card_scientific",
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    onClick = {
                                        AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                        onOpenScientific()
                                    }
                                )
                            }
                        }

                        // Bottom Footer
                        Text(
                            text = "— Converter TD v3.0.0 —",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isDark) Color(0xFF7FA5C2) else Color(0xFF64748B),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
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
private fun DashboardFeatureCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardGradient: List<Color>,
    borderColor: Color,
    glowColor: Color,
    iconTint: Color,
    arrowBg: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "dash_card_scale"
    )
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .heightIn(min = 178.dp)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 4.dp else 12.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.55f),
                spotColor = glowColor.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(Brush.verticalGradient(cardGradient))
            .drawBehind {
                // Glossy top-left 3D glass reflection
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                        endY = size.height * 0.46f
                    )
                )
            }
            .border(
                BorderStroke(
                    width = 1.6.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.92f), borderColor)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                role = Role.Button,
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Subtle 3D Icon Pedestal
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(6.dp, CircleShape, ambientColor = iconTint.copy(alpha = 0.35f))
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.35f))
                        )
                    )
                    .border(BorderStroke(1.2.dp, Color.White.copy(alpha = 0.9f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = title,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF091B2E),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1E3A5F),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(arrowBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open $title",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
