/**
 * Optionale Stichworte fürs Tagebuch.
 *
 * Sie dienen nur der eigenen Erinnerung. Es gibt keine Punkte, keine
 * Intensität und keine Auswertung: Ein Tag wird nie „bewertet“. Die ersten
 * fünf IDs stimmen mit den Anzeichen der früheren Android-App überein, damit
 * deren Sicherungen lesbar bleiben.
 */
export const TAGS = [
  { id: 'clinginess', label: 'Viel Nähe gebraucht' },
  { id: 'sleep', label: 'Unruhige Nacht' },
  { id: 'appetite', label: 'Anders getrunken oder gegessen' },
  { id: 'fussiness', label: 'Schnell quengelig' },
  { id: 'new_skills', label: 'Etwas Neues entdeckt' },
  { id: 'calm', label: 'Entspannter Tag' },
  { id: 'laughter', label: 'Viel gelacht' },
];

const byId = new Map(TAGS.map((t) => [t.id, t]));

export function tagLabel(id) {
  return byId.get(id)?.label ?? id;
}

export function isKnownTag(id) {
  return byId.has(id);
}
