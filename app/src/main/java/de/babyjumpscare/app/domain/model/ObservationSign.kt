package de.babyjumpscare.app.domain.model

/**
 * Die fünf allgemeinen Beobachtungen, die beim täglichen Check-in abgehakt
 * werden können.
 *
 * Alle Anzeichen zählen gleich viel: Bei fünf Anzeichen entspricht jedes
 * abgehakte Feld 20 % Tagesintensität. Die stabilen [id]s werden später auch im
 * JSON-Backup verwendet und dürfen deshalb nicht umbenannt werden.
 */
enum class ObservationSign(
    val id: String,
    val label: String,
) {
    CLINGINESS("clinginess", "Mehr Nähe / Klammern"),
    SLEEP("sleep", "Unruhiger Schlaf"),
    APPETITE("appetite", "Appetit verändert"),
    FUSSINESS("fussiness", "Schneller reizbar / quengelig"),
    NEW_SKILLS("new_skills", "Neue Fähigkeiten / intensives Beobachten"),
    ;

    companion object {
        private val byId = entries.associateBy { it.id }

        /** Liefert das Anzeichen zur stabilen ID aus Datenbank oder Backup. */
        fun fromId(id: String): ObservationSign? = byId[id]
    }
}
