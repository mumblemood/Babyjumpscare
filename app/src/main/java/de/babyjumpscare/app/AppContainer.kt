package de.babyjumpscare.app

import android.content.Context
import android.net.Uri
import de.babyjumpscare.app.data.backup.BackupCodec
import de.babyjumpscare.app.data.backup.BackupManager
import de.babyjumpscare.app.data.backup.BackupStorage
import de.babyjumpscare.app.data.backup.UriBackupStorage
import de.babyjumpscare.app.data.local.BabyLeapDatabase
import de.babyjumpscare.app.data.photo.CheckInPhotoStore
import de.babyjumpscare.app.data.repository.BabyLeapRepository
import java.time.Clock

/**
 * Manuelle Abhängigkeitsverwaltung ohne DI-Framework.
 *
 * Alles wird erst beim ersten Zugriff erzeugt. Die Datenbank lebt im
 * Anwendungs-Kontext und übersteht dadurch Aktivitätswechsel.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    /** Eine Uhr für Repository, Vorhersage und Oberfläche (lokale Zeitzone). */
    val clock: Clock = Clock.systemDefaultZone()

    private val database: BabyLeapDatabase = BabyLeapDatabase.build(appContext)

    val repository: BabyLeapRepository = BabyLeapRepository(database, clock)

    /** Private Ablage für optionale Tagesfotos. */
    val photoStore: CheckInPhotoStore = CheckInPhotoStore(appContext)

    private val backupCodec = BackupCodec(clock)

    val backupManager: BackupManager =
        BackupManager(repository, backupCodec, photoStore, clock)

    /** Datei-Zugriff für eine über SAF ausgewählte Sicherung. */
    fun backupStorage(uri: Uri): BackupStorage =
        UriBackupStorage(appContext.contentResolver, uri)
}
