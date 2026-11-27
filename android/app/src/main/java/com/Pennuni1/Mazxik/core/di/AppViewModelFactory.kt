package com.Pennuni1.Mazxik.core.di

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.Pennuni1.Mazxik.presentation.app.AppViewModel
import com.Pennuni1.Mazxik.presentation.collection.CollectionViewModel
import com.Pennuni1.Mazxik.presentation.game.GameViewModel
import com.Pennuni1.Mazxik.presentation.levelmap.LevelMapViewModel
import com.Pennuni1.Mazxik.presentation.menu.MenuViewModel
import com.Pennuni1.Mazxik.presentation.missions.MissionsViewModel
import com.Pennuni1.Mazxik.presentation.results.ResultsViewModel
import com.Pennuni1.Mazxik.presentation.settings.SettingsViewModel
import com.Pennuni1.Mazxik.presentation.splash.SplashViewModel
import com.Pennuni1.Mazxik.presentation.tutorial.TutorialViewModel

object AppViewModelFactory {

    val instance: ViewModelProvider.Factory = viewModelFactory {
        initializer { AppViewModel() }
        initializer { SplashViewModel() }
        initializer { MenuViewModel(ServiceLocator.progress, ServiceLocator.settings, ServiceLocator.session) }
        initializer { GameViewModel(ServiceLocator.progress, ServiceLocator.settings, ServiceLocator.session) }
        initializer { ResultsViewModel(ServiceLocator.progress, ServiceLocator.session) }
        initializer { LevelMapViewModel(ServiceLocator.progress, ServiceLocator.settings, ServiceLocator.session) }
        initializer { MissionsViewModel(ServiceLocator.progress) }
        initializer { CollectionViewModel(ServiceLocator.progress) }
        initializer { TutorialViewModel() }
        initializer { SettingsViewModel(ServiceLocator.progress, ServiceLocator.settings) }
    }
}
