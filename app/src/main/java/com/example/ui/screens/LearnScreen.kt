package com.example.ui.screens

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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.learn.LearnCurriculum
import com.example.data.learn.LearnTopic
import com.example.data.local.AppSettings
import com.example.ui.components.AppActions
import com.example.ui.components.GlassBackground
import com.example.ui.components.GlassBrushes
import com.example.ui.components.GlassCard
import com.example.ui.theme.FavoriteGold
import com.example.ui.theme.FrostedIcyBottom
import com.example.ui.theme.FrostedIcyTop
import com.example.ui.theme.LocalIsDarkTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonCyanSoft
import com.example.ui.theme.TealPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnScreen(
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenHistory: () -> Unit,
    onTopicClick: (LearnTopic) -> Unit
) {
    val view = LocalView.current
    val topics = LearnCurriculum.topics

    GlassBackground {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = Color.Transparent,
            topBar = {
                Box(modifier = Modifier.background(GlassBrushes.HeaderGradient)) {
                    TopAppBar(
                        title = {
                            Text(
                                text = "Mathematics Learn",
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
                                modifier = Modifier.testTag("learn_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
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
                                modifier = Modifier.testTag("learn_history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Bookmark,
                                    contentDescription = "Saved & History",
                                    tint = NeonCyanSoft
                                )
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(topics, key = { _, topic -> topic.id }) { index, topic ->
                        LearnLessonCard(
                            number = index + 1,
                            topic = topic,
                            onClick = {
                                AppActions.performHaptic(view, settings.hapticFeedbackEnabled)
                                onTopicClick(topic)
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        GlassCard(
                            cornerRadius = 26.dp,
                            elevation = 8.dp,
                            highlightGlow = true
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                listOf(FavoriteGold, Color(0xFFD97706))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.School,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "Learn • Practice • Excel",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun LearnLessonCard(
    number: Int,
    topic: LearnTopic,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(18.dp)

    val badgeGradient = when ((number - 1) % 5) {
        0 -> listOf(Color(0xFF38BDF8), Color(0xFF1D4ED8))
        1 -> listOf(Color(0xFF34D399), Color(0xFF047857))
        2 -> listOf(Color(0xFFFBBF24), Color(0xFFD97706))
        3 -> listOf(Color(0xFFA78BFA), Color(0xFF6D28D9))
        else -> listOf(Color(0xFF22D3EE), Color(0xFF0284C7))
    }

    val cardBrush = Brush.verticalGradient(
        colors = listOf(FrostedIcyTop, FrostedIcyBottom)
    )
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White,
            if (isDark) NeonCyan.copy(alpha = 0.78f) else TealPrimary.copy(alpha = 0.45f)
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 7.dp,
                shape = shape,
                ambientColor = if (isDark) NeonCyan.copy(alpha = 0.25f) else NavyDeep.copy(alpha = 0.14f),
                spotColor = if (isDark) NeonCyan.copy(alpha = 0.25f) else NavyDeep.copy(alpha = 0.14f)
            )
            .clip(shape)
            .background(cardBrush)
            .border(BorderStroke(1.3.dp, borderBrush), shape)
            .clickable(onClick = onClick)
            .testTag("learn_card_${topic.id}"),
        shape = shape,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Colorful glowing circular number badge
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .shadow(6.dp, CircleShape, ambientColor = badgeGradient.first())
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(badgeGradient))
                    .border(BorderStroke(1.5.dp, Color.White.copy(alpha = 0.85f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = number.toString(),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0B172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = topic.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF334155),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Circular chevron button
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E3A5F).copy(alpha = 0.14f))
                    .border(BorderStroke(1.dp, Color(0xFF1E3A5F).copy(alpha = 0.25f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Open lesson ${topic.title}",
                    tint = Color(0xFF0B172A),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
