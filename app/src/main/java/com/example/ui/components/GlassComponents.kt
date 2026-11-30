package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Exposure
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.DarkTealPrimary
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FrostedIcyBottom
import com.example.ui.theme.FrostedIcyTop
import com.example.ui.theme.LightBackground
import com.example.ui.theme.LightBgBottom
import com.example.ui.theme.LightBgMint
import com.example.ui.theme.LightGlassSurface
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyDeepest
import com.example.ui.theme.NavyGlassSurface
import com.example.ui.theme.NavyMid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.TealPrimary
import com.example.ui.theme.TealSecondary
import com.example.ui.theme.TurquoiseGlow

object GlassBrushes {
    val HeaderGradient = Brush.horizontalGradient(
        colors = listOf(Color(0xFF030A14), Color(0xFF062135), Color(0xFF053749))
    )

    val EmeraldCyanButton = Brush.horizontalGradient(
        colors = listOf(Color(0xFF044A48), Color(0xFF009B8A), Color(0xFF00C8B3), Color(0xFF045552))
    )

    val CyanBlueButton = Brush.horizontalGradient(
        colors = listOf(Color(0xFF073B73), Color(0xFF0284C7), Color(0xFF14B8EC), Color(0xFF0A4D8C))
    )

    val ActiveEmeraldPill = Brush.verticalGradient(
        colors = listOf(Color(0xFF10E89A), Color(0xFF00A870), Color(0xFF00734D))
    )
}

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current

    val baseBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(ObsidianBlack, NavyDeepest, NavyDeep, Color(0xFF031422))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(LightBackground, LightBgMint, LightBgBottom)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBrush)
            .drawBehind {
                // Top-center / top-right bright aqua aurora glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = if (isDark) 0.22f else 0.20f),
                            TurquoiseGlow.copy(alpha = if (isDark) 0.08f else 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.55f, size.height * 0.14f),
                        radius = size.width * 0.85f
                    ),
                    center = Offset(size.width * 0.55f, size.height * 0.14f),
                    radius = size.width * 0.85f
                )

                // Mid-left emerald-cyan ambient orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            EmeraldBright.copy(alpha = if (isDark) 0.14f else 0.12f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.10f, size.height * 0.52f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.52f),
                    radius = size.width * 0.65f
                )

                // Bottom aqua light wave sweep
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = if (isDark) 0.24f else 0.18f),
                            EmeraldBright.copy(alpha = if (isDark) 0.10f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.50f, size.height * 0.96f),
                        radius = size.width * 0.88f
                    ),
                    center = Offset(size.width * 0.50f, size.height * 0.96f),
                    radius = size.width * 0.88f
                )

                // Subtle curved light wave ribbon at bottom
                val wavePath = Path().apply {
                    moveTo(0f, size.height * 0.89f)
                    cubicTo(
                        size.width * 0.30f, size.height * 0.83f,
                        size.width * 0.70f, size.height * 0.95f,
                        size.width, size.height * 0.86f
                    )
                }
                drawPath(
                    path = wavePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            NeonCyan.copy(alpha = if (isDark) 0.26f else 0.18f),
                            TurquoiseGlow.copy(alpha = if (isDark) 0.22f else 0.14f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 8.dp,
    highlightGlow: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(cornerRadius)

    val fillBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xD40C2038),
                Color(0xDE071426),
                Color(0xE6050F1E)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                LightGlassSurface.copy(alpha = 0.92f),
                Color(0xDCF0F9FD)
            )
        )
    }

    val borderBrush = if (highlightGlow) {
        Brush.linearGradient(
            colors = if (isDark) {
                listOf(
                    NeonCyan.copy(alpha = 0.72f),
                    TurquoiseGlow.copy(alpha = 0.38f),
                    NeonCyan.copy(alpha = 0.52f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.96f),
                    NeonCyan.copy(alpha = 0.45f),
                    TealPrimary.copy(alpha = 0.30f)
                )
            }
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                if (isDark) NeonCyan.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.85f),
                if (isDark) DarkTealPrimary.copy(alpha = 0.16f) else TealPrimary.copy(alpha = 0.20f)
            )
        )
    }

    val shadowTint = if (isDark) {
        NeonCyan.copy(alpha = if (highlightGlow) 0.30f else 0.16f)
    } else {
        NavyDeep.copy(alpha = 0.14f)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(shape)
            .background(fillBrush)
            .border(BorderStroke(if (highlightGlow) 1.25.dp else 1.dp, borderBrush), shape),
        color = Color.Transparent,
        shape = shape
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * Bright icy frosted glass card matching the high-contrast Result Card in panels 2 and 3.
 */
@Composable
fun FrostedLightGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 10.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(cornerRadius)

    val fillBrush = Brush.verticalGradient(
        colors = listOf(FrostedIcyTop, FrostedIcyBottom)
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White,
            NeonCyanSoft.copy(alpha = 0.85f),
            TurquoiseGlow.copy(alpha = 0.65f)
        )
    )
    val shadowTint = if (isDark) NeonCyan.copy(alpha = 0.35f) else NavyDeep.copy(alpha = 0.16f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowTint,
                spotColor = shadowTint
            )
            .clip(shape)
            .background(fillBrush)
            .border(BorderStroke(1.3.dp, borderBrush), shape),
        color = Color.Transparent,
        shape = shape
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
fun GlassActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    brush: Brush = GlassBrushes.EmeraldCyanButton,
    shadowColor: Color = NeonCyan,
    cornerRadius: Dp = 28.dp,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glass_btn_scale"
    )
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .scale(scale)
            .shadow(
                elevation = if (isPressed) 3.dp else 10.dp,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = 0.55f),
                spotColor = shadowColor.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(brush)
            .drawBehind {
                // Glossy specular top reflection band
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.04f),
                            Color.Transparent
                        ),
                        endY = size.height * 0.48f
                    )
                )
            }
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        NeonCyanSoft.copy(alpha = 0.90f),
                        TurquoiseGlow.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.45f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White.copy(alpha = 0.28f)),
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides Color.White) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Glowing 4-tab switcher pill bar shown in Convert & Calculate screens (Panels 2 & 3).
 */
@Composable
fun WorkspaceTabBar(
    activeIndex: Int, // 0 = CONVERT, 1 = CALCULATE
    onSelectConvert: () -> Unit,
    onSelectCalculate: () -> Unit,
    onOpenLearn: () -> Unit,
    onOpenScientific: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        WorkspaceTabPill(
            label = "CONVERT",
            icon = Icons.Default.Calculate,
            selected = activeIndex == 0,
            onClick = onSelectConvert,
            modifier = Modifier.weight(1f)
        )
        WorkspaceTabPill(
            label = "CALCULATE",
            icon = Icons.Default.Exposure,
            selected = activeIndex == 1,
            onClick = onSelectCalculate,
            modifier = Modifier.weight(1f)
        )
        WorkspaceTabPill(
            label = "LEARN",
            icon = Icons.Default.School,
            selected = false,
            onClick = onOpenLearn,
            modifier = Modifier.weight(1f)
        )
        WorkspaceTabPill(
            label = "SCIENTIFIC",
            icon = Icons.Default.Functions,
            selected = false,
            onClick = onOpenScientific,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun WorkspaceTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(14.dp)
    val bgBrush = if (selected) {
        Brush.verticalGradient(
            colors = listOf(Color(0xFF105E6B), Color(0xFF0A3949))
        )
    } else if (isDark) {
        Brush.verticalGradient(
            colors = listOf(Color(0xAA0C1E33), Color(0xCC071324))
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(Color(0xCCFFFFFF), Color(0xAAE2F3F9))
        )
    }
    val borderColor = if (selected) {
        NeonCyan
    } else if (isDark) {
        NeonCyan.copy(alpha = 0.25f)
    } else {
        TealPrimary.copy(alpha = 0.28f)
    }

    Column(
        modifier = modifier
            .heightIn(min = 56.dp)
            .shadow(
                elevation = if (selected) 8.dp else 2.dp,
                shape = shape,
                ambientColor = if (selected) NeonCyan.copy(alpha = 0.55f) else Color.Transparent,
                spotColor = if (selected) NeonCyan.copy(alpha = 0.55f) else Color.Transparent
            )
            .clip(shape)
            .background(bgBrush)
            .border(BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) NeonCyanSoft else if (isDark) Color.White.copy(alpha = 0.80f) else TealPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            color = if (selected) Color.White else if (isDark) Color.White.copy(alpha = 0.82f) else NavyDeep,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

/**
 * Custom 3D Infinity Neon Logo matching Panel 1 of the reference image.
 */
@Composable
fun ConverterTdInfinityLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f

        // Ambient halo behind infinity loop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.35f),
                    EmeraldBright.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = w * 0.56f
            ),
            center = Offset(cx, cy),
            radius = w * 0.56f
        )

        val rx = w * 0.36f
        val ry = h * 0.34f
        val infinityPath = Path().apply {
            moveTo(cx, cy)
            cubicTo(cx + rx * 0.45f, cy - ry, cx + rx, cy - ry, cx + rx, cy)
            cubicTo(cx + rx, cy + ry, cx + rx * 0.45f, cy + ry, cx, cy)
            cubicTo(cx - rx * 0.45f, cy - ry, cx - rx, cy - ry, cx - rx, cy)
            cubicTo(cx - rx, cy + ry, cx - rx * 0.45f, cy + ry, cx, cy)
            close()
        }

        // Outer neon shadow ring
        drawPath(
            path = infinityPath,
            brush = Brush.horizontalGradient(
                colors = listOf(EmeraldBright.copy(alpha = 0.45f), NeonCyan.copy(alpha = 0.45f))
            ),
            style = Stroke(width = w * 0.135f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Core 3D gradient ribbon
        drawPath(
            path = infinityPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    EmeraldBright,
                    TurquoiseGlow,
                    NeonCyan,
                    Color(0xFF38BDF8)
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Specular highlight thread
        drawPath(
            path = infinityPath,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.70f),
                    NeonCyanSoft.copy(alpha = 0.45f),
                    Color.White.copy(alpha = 0.65f)
                )
            ),
            style = Stroke(width = w * 0.025f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
