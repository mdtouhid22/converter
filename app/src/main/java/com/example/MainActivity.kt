package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ThemeMode
import com.example.ui.MainViewModel
import com.example.ui.screens.CalculationExplanationScreen
import com.example.ui.screens.ExplanationScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.ConverterTDTheme

object Routes {
    const val HOME = "home"
    const val WORKSPACE = "workspace"
    const val LEARN = "learn"
    const val EXPLANATION = "explanation"
    const val CALCULATION_EXPLANATION = "calc_explanation"
    const val SCIENTIFIC = "scientific"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val LESSON = "lesson/{topicId}"

    fun lesson(topicId: String) = "lesson/$topicId"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val isDark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            LaunchedEffect(isDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    } else {
                        SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                    }
                )
            }

            ConverterTDTheme(darkTheme = isDark) {
                ConverterApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ConverterApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val calcState by viewModel.calcState.collectAsStateWithLifecycle()
    val scientificState by viewModel.scientificState.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val favoriteHistory by viewModel.favoriteHistory.collectAsStateWithLifecycle()
    val allCalculations by viewModel.allCalculations.collectAsStateWithLifecycle()
    val recentCalculations by viewModel.recentCalculations.collectAsStateWithLifecycle()
    val favoriteCalculations by viewModel.favoriteCalculations.collectAsStateWithLifecycle()

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it / 5 },
                animationSpec = tween(260)
            ) + fadeIn(animationSpec = tween(260))
        },
        exitTransition = {
            fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(220))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it / 5 },
                animationSpec = tween(240)
            ) + fadeOut(animationSpec = tween(220))
        }
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                settings = settings,
                onOpenConvert = {
                    selectedTabIndex = 0
                    navController.navigate(Routes.WORKSPACE)
                },
                onOpenCalculate = {
                    selectedTabIndex = 1
                    navController.navigate(Routes.WORKSPACE)
                },
                onOpenLearn = { navController.navigate(Routes.LEARN) },
                onOpenScientific = { navController.navigate(Routes.SCIENTIFIC) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.WORKSPACE) {
            WorkspaceScreen(
                uiState = uiState,
                calcState = calcState,
                settings = settings,
                recentHistory = recentHistory,
                recentCalculations = recentCalculations,
                selectedTabIndex = selectedTabIndex,
                onBack = { navController.popBackStack() },
                onTabSelected = { selectedTabIndex = it },
                onInputChange = viewModel::onInputChange,
                onClearInput = viewModel::clearInput,
                onSourceSystemSelected = viewModel::onSourceSystemSelected,
                onTargetSystemSelected = viewModel::onTargetSystemSelected,
                onSwapSystems = viewModel::swapSystems,
                onConvert = viewModel::convert,
                onUseResultAsInput = viewModel::useResultAsInput,
                onToggleFavorite = viewModel::toggleCurrentFavorite,
                onOpenExplanation = { navController.navigate(Routes.EXPLANATION) },
                onLoadHistoryItem = viewModel::loadFromHistory,
                onCalcSystemSelected = viewModel::onCalcSystemSelected,
                onCalcOperationSelected = viewModel::onCalcOperationSelected,
                onCalcOperandChange = viewModel::onCalcOperandChange,
                onAddCalcOperand = viewModel::addCalcOperand,
                onRemoveCalcOperand = viewModel::removeCalcOperand,
                onClearCalcInputs = viewModel::clearCalcInputs,
                onCalculate = viewModel::calculate,
                onToggleCalcFavorite = viewModel::toggleCurrentCalcFavorite,
                onOpenCalcExplanation = { navController.navigate(Routes.CALCULATION_EXPLANATION) },
                onLoadCalcHistoryItem = viewModel::loadFromCalcHistory,
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                onOpenLearn = { navController.navigate(Routes.LEARN) },
                onOpenScientific = { navController.navigate(Routes.SCIENTIFIC) }
            )
        }

        composable(Routes.LEARN) {
            LearnScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onTopicClick = { topic -> navController.navigate(Routes.lesson(topic.id)) }
            )
        }

        composable(Routes.SCIENTIFIC) {
            ScientificCalculatorScreen(
                state = scientificState,
                settings = settings,
                onBack = { navController.popBackStack() },
                onToggleShift = viewModel::toggleScientificShift,
                onToggleAlpha = viewModel::toggleScientificAlpha,
                onToggleAngleMode = viewModel::toggleScientificAngleMode,
                onToggleFractionDisplay = viewModel::toggleScientificFractionDisplay,
                onAppendToken = viewModel::appendScientificToken,
                onAppendExp = viewModel::appendScientificExp,
                onDelete = viewModel::deleteScientificToken,
                onClearAll = viewModel::clearScientificAll,
                onEvaluate = viewModel::evaluateScientific,
                onMemoryClear = viewModel::memoryClear,
                onMemoryRecall = viewModel::memoryRecall,
                onMemoryAdd = viewModel::memoryAdd,
                onMemorySubtract = viewModel::memorySubtract
            )
        }

        composable(Routes.EXPLANATION) {
            ExplanationScreen(
                result = uiState.currentResult,
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.CALCULATION_EXPLANATION) {
            CalculationExplanationScreen(
                result = calcState.currentResult,
                onBack = { navController.popBackStack() },
                onOpenSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                allHistory = allHistory,
                favoriteHistory = favoriteHistory,
                allCalculations = allCalculations,
                favoriteCalculations = favoriteCalculations,
                onBack = { navController.popBackStack() },
                onSelectHistoryItem = { item ->
                    viewModel.loadFromHistory(item)
                    selectedTabIndex = 0
                    navController.navigate(Routes.WORKSPACE) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                },
                onToggleFavorite = viewModel::toggleHistoryFavorite,
                onDeleteItem = viewModel::deleteHistoryItem,
                onClearAll = viewModel::clearHistory,
                onSelectCalcItem = { item ->
                    viewModel.loadFromCalcHistory(item)
                    selectedTabIndex = 1
                    navController.navigate(Routes.WORKSPACE) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                },
                onToggleCalcFavorite = viewModel::toggleCalcHistoryFavorite,
                onDeleteCalcItem = viewModel::deleteCalcHistoryItem,
                onClearAllCalculations = viewModel::clearCalcHistory
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onBack = { navController.popBackStack() },
                onThemeSelected = viewModel::updateThemeMode,
                onDecimalPrecisionChange = viewModel::updateDecimalPrecision,
                onMaxFractionDigitsChange = viewModel::updateMaxFractionDigits,
                onHapticToggle = viewModel::updateHapticFeedback,
                onClearHistory = viewModel::clearHistory,
                onResetSettings = viewModel::resetSettings
            )
        }

        composable(
            route = Routes.LESSON,
            arguments = listOf(navArgument("topicId") { type = NavType.StringType })
        ) { backStackEntry ->
            val topicId = backStackEntry.arguments?.getString("topicId").orEmpty()
            LessonDetailScreen(
                topicId = topicId,
                onBack = { navController.popBackStack() },
                onTryInConverter = { input, source, target ->
                    viewModel.loadConversionAndConvert(input, source, target)
                    selectedTabIndex = 0
                    navController.navigate(Routes.WORKSPACE) {
                        popUpTo(Routes.HOME)
                        launchSingleTop = true
                    }
                }
            )
        }
    }
}
