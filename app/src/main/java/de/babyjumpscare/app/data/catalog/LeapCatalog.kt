package de.babyjumpscare.app.data.catalog

import de.babyjumpscare.app.domain.model.DevelopmentLeap

/**
 * Lokaler, fest eingebauter Katalog der klassischen Entwicklungssprünge.
 *
 * Die Zeitfenster orientieren sich an den bekannten „Sprüngen“ im ersten
 * Lebensjahr und dienen als Standardmodell. Sie sind keine medizinische
 * Diagnose: Jedes Kind entwickelt sich in seinem eigenen Tempo. Die spätere
 * Vorhersage-Logik passt die Fenster anhand der täglichen Beobachtungen an.
 *
 * Die Wochen zählen ab der Geburt und sind inklusive (siehe [DevelopmentLeap]).
 */
object LeapCatalog {

    val leaps: List<DevelopmentLeap> = listOf(
        DevelopmentLeap(
            id = "leap-1",
            title = "Sprung 1: Welt der Empfindungen",
            standardStartWeek = 5,
            standardEndWeek = 6,
            summary = "In den ersten Wochen nimmt dein Baby die Welt vor allem über " +
                "Empfindungen wahr. Es verarbeitet plötzlich mehr Eindrücke und wirkt " +
                "dadurch oft unruhig oder anhänglicher.",
            typicalSigns = listOf(
                "Sucht plötzlich mehr Körperkontakt und lässt sich schwerer ablegen",
                "Unruhiger Schlaf oder häufigeres Aufwachen",
                "Saugt häufiger oder trinkt unruhig",
                "Wirkt schneller reizbar oder quengelig",
                "Beobachtet Gesichter und Licht intensiver",
                "Braucht mehr Nähe und Beruhigung",
            ),
        ),
        DevelopmentLeap(
            id = "leap-2",
            title = "Sprung 2: Welt der Muster",
            standardStartWeek = 8,
            standardEndWeek = 10,
            summary = "Muster in Gesichtern, Kontrasten und Bewegungen werden interessant. " +
                "Dein Baby beginnt, Zusammenhänge zu erkennen, und reagiert spürbar auf " +
                "Veränderungen in seiner Umgebung.",
            typicalSigns = listOf(
                "Fixiert Muster, Kontraste und Gesichter",
                "Unruhiger Schlaf und schwereres Einschlafen",
                "Mehr Quengeln am Abend",
                "Verändertes Trinkverhalten",
                "Will ständig getragen werden",
                "Reagiert empfindlicher auf Geräusche",
            ),
        ),
        DevelopmentLeap(
            id = "leap-3",
            title = "Sprung 3: Welt der sanften Übergänge",
            standardStartWeek = 12,
            standardEndWeek = 13,
            summary = "Bewegungen und Übergänge werden fließender wahrgenommen. Dein Baby " +
                "übt, Bewegungen zu verfolgen, und ist dabei schnell überreizt, weil es " +
                "viele neue Eindrücke gleichzeitig verarbeitet.",
            typicalSigns = listOf(
                "Verfolgt Bewegungen und Geräusche aufmerksamer",
                "Probiert neue Bewegungen mit Armen und Beinen",
                "Unruhige Phasen und schlechter Schlaf",
                "Schneller überreizt",
                "Mehr Nähe und Beruhigung nötig",
                "Appetit kann schwanken",
            ),
        ),
        DevelopmentLeap(
            id = "leap-4",
            title = "Sprung 4: Welt der Ereignisse",
            standardStartWeek = 15,
            standardEndWeek = 20,
            summary = "Dein Baby entdeckt Ereignisse: Dinge fallen, rollen und verändern " +
                "sich. Greifen, Drehen und gezieltes Beobachten werden wichtiger – und " +
                "damit auch der Wunsch, selbst etwas auszulösen.",
            typicalSigns = listOf(
                "Greift gezielt nach Gegenständen",
                "Dreht sich oder rollt in neue Positionen",
                "Schlaf wird unruhiger und unterbrochener",
                "Starke Stimmungsschwankungen",
                "Will beschäftigt und beobachtet werden",
                "Probiert immer wieder neue Bewegungen",
            ),
        ),
        DevelopmentLeap(
            id = "leap-5",
            title = "Sprung 5: Welt der Beziehungen",
            standardStartWeek = 23,
            standardEndWeek = 27,
            summary = "Beziehungen und Entfernungen werden bewusst: Wer ist da, wer geht " +
                "weg? Fremdeln und ein stärkeres Nähebedürfnis sind typisch, während dein " +
                "Baby immer genauer zwischen vertrauten und fremden Personen unterscheidet.",
            typicalSigns = listOf(
                "Fremdelt und unterscheidet vertraute von fremden Personen",
                "Starkes Nähebedürfnis, besonders bei Trennung",
                "Unruhiger Schlaf und häufigeres Aufwachen",
                "Schneller reizbar oder anhänglich",
                "Beobachtet Beziehungen und Entfernungen genau",
                "Beruhigt sich schwerer ohne Bezugsperson",
            ),
        ),
        DevelopmentLeap(
            id = "leap-6",
            title = "Sprung 6: Welt der Kategorien",
            standardStartWeek = 34,
            standardEndWeek = 38,
            summary = "Dinge werden in Kategorien sortiert – groß/klein, weich/hart, " +
                "bekannt/fremd. Dein Baby untersucht Unterschiede, wird mobiler und zeigt " +
                "deutlicher, was es möchte.",
            typicalSigns = listOf(
                "Untersucht Unterschiede: groß/klein, weich/hart",
                "Wird mobiler und erkundet die Umgebung",
                "Unruhige Phasen und schlechter Schlaf",
                "Zeigt deutlich, was es will und was nicht",
                "Ahmt Geräusche und Bewegungen nach",
                "Braucht mehr Aufmerksamkeit und Nähe",
            ),
        ),
        DevelopmentLeap(
            id = "leap-7",
            title = "Sprung 7: Welt der Reihenfolge",
            standardStartWeek = 42,
            standardEndWeek = 47,
            summary = "Reihenfolgen und Abläufe werden interessant: Dinge einordnen, " +
                "stapeln, nachahmen. Dein Baby will verstehen, wie Schritte zusammenhängen, " +
                "und besteht zunehmend auf bestimmten Abläufen.",
            typicalSigns = listOf(
                "Sortiert, stapelt und ordnet Gegenstände",
                "Ahmt Abläufe und Handgriffe nach",
                "Schlaf und Stimmung schwanken",
                "Wird trotziger, wenn etwas nicht klappt",
                "Will Abläufe selbst bestimmen",
                "Beobachtet Reihenfolgen sehr genau",
            ),
        ),
        DevelopmentLeap(
            id = "leap-8",
            title = "Sprung 8: Welt der Programme",
            standardStartWeek = 51,
            standardEndWeek = 56,
            summary = "Dein Baby entdeckt Programme und Werkzeuge: Öffnen, Drücken, Tragen, " +
                "Nachahmen. Eigenständigkeit und Frustration liegen nah beieinander, weil " +
                "vieles schon klappt – aber noch nicht immer.",
            typicalSigns = listOf(
                "Öffnet, drückt, zieht und trägt Dinge zielgerichtet",
                "Ahmt Alltagshandlungen nach",
                "Frustriert, wenn etwas noch nicht gelingt",
                "Unruhiger Schlaf und mehr Nähebedarf",
                "Probiert Werkzeuge und Hilfsmittel aus",
                "Will mehr selbst machen",
            ),
        ),
        DevelopmentLeap(
            id = "leap-9",
            title = "Sprung 9: Welt der Prinzipien",
            standardStartWeek = 60,
            standardEndWeek = 65,
            summary = "Regeln und Prinzipien werden sichtbar: Ursache und Wirkung, Grenzen, " +
                "Sprache. Dein Baby testet aus, wie die Welt funktioniert, und fordert " +
                "gleichzeitig mehr Eigenständigkeit.",
            typicalSigns = listOf(
                "Testet Grenzen und Regeln aus",
                "Versteht Ursache und Wirkung besser",
                "Sprache und Nachahmung werden wichtiger",
                "Trotzige oder eigensinnige Phasen",
                "Schlaf kann unruhig sein",
                "Will Eigenständigkeit, braucht aber Sicherheit",
            ),
        ),
    )

    /** Liefert den Sprung mit der angegebenen Kennung oder `null`. */
    fun byId(id: String): DevelopmentLeap? = leaps.firstOrNull { it.id == id }
}
