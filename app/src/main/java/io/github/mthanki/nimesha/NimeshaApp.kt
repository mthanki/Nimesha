package io.github.mthanki.nimesha

import android.app.Application
import io.github.mthanki.nimesha.data.PreferencesRepository

class NimeshaApp : Application() {
    lateinit var preferencesRepository: PreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        preferencesRepository = PreferencesRepository(this)
    }
}
