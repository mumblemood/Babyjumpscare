package de.babyjumpscare.app.data.backup

/**
 * Eine Sicherungsdatei konnte nicht gelesen, geprüft oder geschrieben werden.
 *
 * Die Meldung ist für die Oberfläche gedacht und nennt den konkreten Grund,
 * damit Nutzer die Datei korrigieren oder eine andere auswählen können.
 */
class BackupException(
    message: String,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause)
