package com.Pennuni1.Mazxik.core.di

import android.content.Context
import com.Pennuni1.Mazxik.data.local.CoralPrefs
import com.Pennuni1.Mazxik.data.repository.ProgressRepositoryImpl
import com.Pennuni1.Mazxik.data.repository.SessionRepositoryImpl
import com.Pennuni1.Mazxik.data.repository.SettingsRepositoryImpl
import com.Pennuni1.Mazxik.domain.repository.ProgressRepository
import com.Pennuni1.Mazxik.domain.repository.SessionRepository
import com.Pennuni1.Mazxik.domain.repository.SettingsRepository

object ServiceLocator {

    private var progressRef: ProgressRepository? = null
    private var settingsRef: SettingsRepository? = null
    private val sessionRef: SessionRepository = SessionRepositoryImpl()

    fun init(context: Context) {
        if (progressRef == null || settingsRef == null) {
            val prefs = CoralPrefs(context)
            progressRef = ProgressRepositoryImpl(prefs)
            settingsRef = SettingsRepositoryImpl(prefs)
        }
    }

    val progress: ProgressRepository get() = requireNotNull(progressRef)

    val settings: SettingsRepository get() = requireNotNull(settingsRef)

    val session: SessionRepository get() = sessionRef
}
