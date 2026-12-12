package com.example

import android.app.Application
import com.example.audio.HapticsManager
import com.example.audio.SoundManager
import com.example.database.DartsDatabase
import com.example.database.DartsRepository
import com.example.settings.SettingsDataStore

class DartsProApp : Application() {
    lateinit var database: DartsDatabase
        private set
    lateinit var repository: DartsRepository
        private set
    lateinit var settingsDataStore: SettingsDataStore
        private set
    lateinit var soundManager: SoundManager
        private set
    lateinit var hapticsManager: HapticsManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = DartsDatabase.getInstance(this)
        repository = DartsRepository(database.dartsDao())
        settingsDataStore = SettingsDataStore(this)
        soundManager = SoundManager(this)
        hapticsManager = HapticsManager(this)
    }
}
