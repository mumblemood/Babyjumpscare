package de.babyjumpscare.app.data.backup

import kotlinx.serialization.Serializable

/**
 * Versioniertes JSON-Format der Sicherung.
 *
 * Die Datei ist bewusst selbsterklärend und für Menschen lesbar. IDs der
 * Anzeichen bleiben stabil, damit Sicherungen auch nach Textänderungen gültig
 * bleiben. [version] erlaubt später eine kontrollierte Migration.
 */
@Serializable
data class BackupDocument(
    val format: String,
    val version: Int,
    val exportedAt: String,
    val profile: BackupProfile,
    val checkIns: List<BackupCheckIn> = emptyList(),
)

@Serializable
data class BackupProfile(
    val babyName: String? = null,
    val birthDate: String,
)

@Serializable
data class BackupCheckIn(
    val date: String,
    val signs: List<String> = emptyList(),
    val note: String = "",
    /**
     * Optionaler Dateiname eines Tagesfotos. Ältere Sicherungen (Version 1)
     * kennen das Feld nicht und werden weiterhin gelesen. Ohne Fotos
     * exportierte Sicherungen lassen das Feld leer.
     */
    val photoFileName: String? = null,
)
