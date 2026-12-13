# Quellen und Belastbarkeit der Phasen-Zeitpunkte

Stand: Dezember 2026

## Woher die Zeitpunkte stammen

Die zehn Phasen und ihre Wochenangaben stammen aus dem Elternratgeber
**„Oje, ich wachse!“** von Hetty van de Rijt und Frans X. Plooij (Original
„Oei, ik groei!“, 1992; englisch „The Wonder Weeks“). Die Namen der Phasen
(„Welt der Empfindungen“, „… der Muster“ usw.) sind die Themen aus diesem Buch;
die Beschreibungen in der App sind eigene, bewusst vorsichtige Formulierungen.

Wichtig für die Berechnung: Die Autoren rechnen **ab dem errechneten
Geburtstermin**, nicht ab dem Geburtstag („you must use the due date … and not
the date of birth“):
<https://thewonderweeks.com/faq/which-date-do-i-use-to-calculate-the-leaps/>

Die bisherige Android-App rechnete ab dem Geburtstag. Bei einem Kind, das zwei
Wochen vor dem Termin geboren wurde, lagen alle Fenster damit zwei Wochen zu
früh. Die Webapp fragt deshalb optional nach dem Termin.

| Phase | Wochen laut Katalog | Thema |
| --- | --- | --- |
| 1 | 5–6 | Empfindungen |
| 2 | 8–10 | Muster |
| 3 | 12–13 | sanfte Übergänge |
| 4 | 15–20 | Ereignisse |
| 5 | 23–27 | Beziehungen |
| 6 | 34–38 | Kategorien |
| 7 | 42–47 | Reihenfolgen |
| 8 | 51–56 | Programme |
| 9 | 60–65 | Prinzipien |
| 10 | 71–76 | Systeme (neu ergänzt) |

Die Wochen 1–9 entsprechen dem bisherigen Katalog und decken sich grob mit den
Angaben des Buchs. Die App erweitert jedes Fenster sichtbar um eine Woche nach
vorne und hinten (`FUZZ_DAYS` in `src/leaps.js`).

## Wie belastbar das ist

Kurz: **wenig.** Die Zeitpunkte sind eine Orientierung aus einem populären
Ratgeber, kein gesicherter Befund.

- Die ursprüngliche Beobachtung (van de Rijt-Plooij & Plooij, 1992, *Journal of
  Reproductive and Infant Psychology*) umfasste **15 niederländische
  Mutter-Kind-Paare**.
- **de Weerth & van Geert (1998)**, *British Journal of Developmental
  Psychology*, untersuchten Quengeligkeit und Cortisol und fanden **keine
  Belege** für fest getaktete Sprünge.
- Mehrere Nachuntersuchungen in *Regression Periods in Human Infancy*
  (Hrsg. M. Heimann, Erlbaum 2003) – u. a. Woolmore & Richer (Oxford),
  Lindahl, Heimann & Ullstadius (Göteborg), Sadurní & Rostan (Girona) –
  berichten teils ähnliche unruhige Zeiten, aber nicht durchgängig zu festen
  Wochen und teilweise mit Beteiligung der ursprünglichen Autoren.
- Entwicklungspsycholog:innen wie Celeste Kidd (UC Berkeley) weisen darauf hin,
  dass sich Behauptungen über diskrete, für alle gleiche Stufen meist nicht
  halten; Entwicklung verläuft fließend und individuell.

Zusammenfassungen:

- Wikipedia: <https://en.wikipedia.org/wiki/The_Wonder_Weeks>
- Fatherly, Faktencheck mit Expertenstimmen:
  <https://www.fatherly.com/love-money/the-wonder-weeks-child-development-fact-check/>

## Konsequenzen für die App

1. Keine Prozentwerte, keine „Passung“, keine Wahrscheinlichkeit.
2. Zeiträume immer als „ungefähr“ mit weichen Rändern.
3. Kein Abhaken von Anzeichen, das ein Fenster „bestätigt“ oder verschiebt.
4. Deutlicher Hinweis, dass Kinder verschieden sind und dass bei Sorgen
   Kinderärztin, Kinderarzt oder Hebamme die richtigen Ansprechpersonen sind.
