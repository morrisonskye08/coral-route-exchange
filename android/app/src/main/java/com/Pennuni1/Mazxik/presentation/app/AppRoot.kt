package com.Pennuni1.Mazxik.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Pennuni1.Mazxik.core.di.AppViewModelFactory
import com.Pennuni1.Mazxik.core.navigation.Screen
import com.Pennuni1.Mazxik.core.theme.BackgroundBase
import com.Pennuni1.Mazxik.presentation.collection.CollectionPanel
import com.Pennuni1.Mazxik.presentation.game.GameScreen
import com.Pennuni1.Mazxik.presentation.levelmap.LevelMapPanel
import com.Pennuni1.Mazxik.presentation.menu.MenuScreen
import com.Pennuni1.Mazxik.presentation.missions.MissionsPanel
import com.Pennuni1.Mazxik.presentation.results.ResultsScreen
import com.Pennuni1.Mazxik.presentation.settings.SettingsPanel
import com.Pennuni1.Mazxik.presentation.splash.SplashScreen
import com.Pennuni1.Mazxik.presentation.tutorial.TutorialPanel

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = AppViewModelFactory.instance)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundBase)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (initialState == Screen.Splash) {
                    fadeIn(tween(320)) togetherWith fadeOut(tween(260))
                } else {
                    (slideInHorizontally(tween(280)) { it / 5 } + fadeIn(tween(260))) togetherWith
                        fadeOut(tween(220))
                }
            },
            label = "screenHost"
        ) { target ->
            when (target) {
                Screen.Splash -> SplashScreen(onFinished = { appViewModel.openMenu() })

                Screen.Menu -> MenuScreen(
                    onPlay = { appViewModel.openGame() },
                    onLevelMap = { appViewModel.navigate(Screen.LevelMap) },
                    onMissions = { appViewModel.navigate(Screen.Missions) },
                    onCollection = { appViewModel.navigate(Screen.Collection) },
                    onTutorial = { appViewModel.navigate(Screen.Tutorial) },
                    onSettings = { appViewModel.navigate(Screen.Settings) }
                )

                Screen.Game -> GameScreen(
                    onFinished = { appViewModel.openResults() },
                    onMenu = { appViewModel.backToMenu() }
                )

                Screen.Results -> ResultsScreen(
                    onPlayAgain = { appViewModel.openGame() },
                    onNextRoute = { appViewModel.openGame() },
                    onMenu = { appViewModel.backToMenu() }
                )

                Screen.LevelMap -> LevelMapPanel(
                    onStageChosen = { appViewModel.openGame() },
                    onMenu = { appViewModel.backToMenu() }
                )

                Screen.Missions -> MissionsPanel(onMenu = { appViewModel.backToMenu() })

                Screen.Collection -> CollectionPanel(onMenu = { appViewModel.backToMenu() })

                Screen.Tutorial -> TutorialPanel(onMenu = { appViewModel.backToMenu() })

                Screen.Settings -> SettingsPanel(onMenu = { appViewModel.backToMenu() })
            }
        }
    }
}
