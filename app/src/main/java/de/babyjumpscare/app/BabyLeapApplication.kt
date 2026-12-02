package de.babyjumpscare.app

import android.app.Application

/**
 * Einstiegspunkt für den appweiten Datenbestand.
 *
 * Die Oberfläche greift über `(application as BabyLeapApplication).container`
 * auf Repository und Backup-Manager zu. Dadurch bleiben Datenbank und
 * Einstellungen über Konfigurationswechsel hinweg erhalten.
 */
class BabyLeapApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
