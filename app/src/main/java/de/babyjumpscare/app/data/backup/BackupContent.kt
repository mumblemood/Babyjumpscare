package de.babyjumpscare.app.data.backup

import de.babyjumpscare.app.domain.model.BabyProfile
import de.babyjumpscare.app.domain.model.DailyCheckIn
import java.time.Instant
import java.time.LocalDate

/** Geprüfter Inhalt einer Sicherung, bereit zum Speichern in Room. */
data class BackupContent(
    val profile: BabyProfile,
    val checkIns: List<DailyCheckIn>,
    val exportedAt: Instant,
    val formatVersion: Int,
)

/** Kurze Zusammenfassung für die Oberfläche nach Export oder Import. */
data class BackupInfo(
    val birthDate: LocalDate,
    val babyName: String?,
    val checkInCount: Int,
    val photoCount: Int = 0,
)
