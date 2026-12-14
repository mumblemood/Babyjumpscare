import { LEAPS, TIMELINE_WEEKS } from './src/leaps.js';
import { ageInfo, orientation, phaseState, todayIso, daysBetween, isIsoDate } from './src/dates.js';
import { TAGS, tagLabel } from './src/tags.js';
import { LEAP_DETAILS } from './src/leap-details.js';
import { buildBackup, parseBackupFile, BackupError } from './src/backup.js';
import * as db from './src/storage.js';
import { renderHealth } from './src/health-view.js';

const main = document.getElementById('main');
const nav = document.querySelector('.tabs');
const dialog = document.getElementById('dialog');
const toastEl = document.getElementById('toast');

const state = { profile: null, settings: { ...db.DEFAULT_SETTINGS }, entries: [], measurements: [] };

/* ---------- Hilfsfunktionen ---------- */

const esc = (s) =>
  String(s ?? '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' })[c]);

function fmtDate(iso, { withYear } = {}) {
  const [y, m, d] = iso.split('-').map(Number);
  const date = new Date(y, m - 1, d);
  const showYear = withYear ?? y !== new Date().getFullYear();
  return date.toLocaleDateString('de-DE', { day: 'numeric', month: 'long', ...(showYear ? { year: 'numeric' } : {}) });
}

function fmtRange(r) {
  return `${fmtDate(r.start)} bis ${fmtDate(r.end)}`;
}

function plural(n, one, many) {
  return `${n} ${n === 1 ? one : many}`;
}

function ageText(days) {
  const w = Math.floor(days / 7);
  const d = days % 7;
  if (w === 0) return plural(d, 'Tag', 'Tage');
  return d ? `${plural(w, 'Woche', 'Wochen')} und ${plural(d, 'Tag', 'Tage')}` : plural(w, 'Woche', 'Wochen');
}

function childName() {
  return state.profile?.babyName?.trim() || 'Euer Baby';
}

function toast(msg) {
  toastEl.textContent = msg;
  toastEl.classList.add('show');
  clearTimeout(toast.t);
  toast.t = setTimeout(() => toastEl.classList.remove('show'), 3200);
}

function today() {
  return todayIso();
}

/* ---------- Zeitstrahl (SVG) ---------- */

function timelineSvg(o, todayIsoDate) {
  const W = 800;
  const H = 165;
  const base = 100;
  const x = (week) => 20 + (week / TIMELINE_WEEKS) * (W - 40);
  const nowWeek = daysBetween(o.reference, todayIsoDate) / 7;

  const defs = [];
  const bands = o.items
    .map(({ leap, window }, i) => {
      const s = daysBetween(o.reference, window.broad.start) / 7;
      const e = daysBetween(o.reference, window.broad.end) / 7;
      const st = phaseState(window, todayIsoDate);
      const id = `g${i}`;
      defs.push(
        `<linearGradient id="${id}" class="${st}" x1="0" x2="1"><stop offset="0" stop-opacity="0"/><stop offset=".3" stop-opacity="1"/><stop offset=".7" stop-opacity="1"/><stop offset="1" stop-opacity="0"/></linearGradient>`,
      );
      const x1 = x(s);
      const x2 = x(e);
      const mid = (x1 + x2) / 2;
      return `<g class="band ${st}">
        <rect x="${x1.toFixed(1)}" y="${base - 34}" width="${(x2 - x1).toFixed(1)}" height="68" rx="34" fill="url(#${id})"/>
        <text x="${mid.toFixed(1)}" y="${base - 44}" text-anchor="middle">${leap.number}</text>
      </g>`;
    })
    .join('');

  // Sanfte Welle als Grundlinie: Entwicklung ist ein Fluss, keine Treppe.
  let wave = `M ${x(0)} ${base}`;
  for (let wk = 0; wk <= TIMELINE_WEEKS; wk += 1) {
    wave += ` L ${x(wk).toFixed(1)} ${(base + Math.sin(wk / 2.2) * 4).toFixed(1)}`;
  }

  const months = [0, 3, 6, 9, 12, 15, 18]
    .map((m) => {
      const xx = x((m * 30.44) / 7);
      return `<g class="tick"><line x1="${xx}" x2="${xx}" y1="${base + 40}" y2="${base + 46}"/><text x="${xx}" y="${base + 62}" text-anchor="middle">${m === 0 ? 'Start' : `${m} Mon.`}</text></g>`;
    })
    .join('');

  let marker = '';
  if (nowWeek >= 0 && nowWeek <= TIMELINE_WEEKS) {
    const xx = x(nowWeek);
    marker = `<g class="now"><line x1="${xx}" x2="${xx}" y1="${base - 30}" y2="${base + 30}"/><circle cx="${xx}" cy="${base + Math.sin(nowWeek / 2.2) * 4}" r="9"/></g>`;
  }

  return `<svg class="timeline" viewBox="0 0 ${W} ${H}" role="img" aria-label="Zeitstrahl der ${LEAPS.length} Phasen bis etwa 18 Monate, mit Markierung für heute">
    <defs>${defs.join('')}</defs>
    ${bands}
    <path class="wave" d="${wave}"/>
    ${months}
    ${marker}
  </svg>`;
}

/* ---------- Ausführliche Infos („mehr…“) ---------- */

/**
 * Aufklappbarer Block mit Beschreibung, Beispielen, Tipps und Spielideen.
 * Standardmäßig zu, damit die Übersicht kurz bleibt.
 */
function moreBlock(leap) {
  const d = LEAP_DETAILS[leap.id];
  if (!d) return '';
  const id = `more-${leap.id}-${(moreBlock.n = (moreBlock.n ?? 0) + 1)}`;
  const list = (items) => `<ul class="soft-list">${items.map((x) => `<li>${esc(x)}</li>`).join('')}</ul>`;
  return `
    <button type="button" class="more-toggle" aria-expanded="false" aria-controls="${id}">mehr…</button>
    <div class="more" id="${id}" hidden>
      ${d.description.map((p) => `<p>${esc(p)}</p>`).join('')}
      <h3>So erleben es manche Eltern</h3>
      <ul class="examples">${d.experiences.map((x) => `<li>${esc(x)}</li>`).join('')}</ul>
      <h3>Was helfen kann</h3>
      ${list(d.support)}
      <h3>Ideen zum Spielen</h3>
      ${list(d.play)}
      <p class="muted">Alles nur Angebote. Wenn dein Kind keine Lust hat, ist das auch eine Antwort. Spielsachen ohne Kleinteile wählen und kleine Kinder beim Spielen nicht allein lassen.</p>
    </div>`;
}

main.addEventListener('click', (ev) => {
  const btn = ev.target.closest('.more-toggle');
  if (!btn) return;
  const panel = document.getElementById(btn.getAttribute('aria-controls'));
  const open = btn.getAttribute('aria-expanded') !== 'true';
  btn.setAttribute('aria-expanded', String(open));
  btn.textContent = open ? 'weniger' : 'mehr…';
  panel.hidden = !open;
});

/* ---------- Ansichten ---------- */

function viewOnboarding() {
  nav.hidden = true;
  main.innerHTML = `
  <section class="page onboarding">
    <img class="logo logo-l" src="icons/logo.svg" alt="" width="72" height="72">
    <h1>Ein ruhiger Blick auf die ersten Monate</h1>
    <p class="lead">Viele Eltern erleben Zeiten, in denen ihr Baby plötzlich mehr Nähe braucht, unruhiger schläft oder schneller weint. Diese App zeigt dir, wann solche Phasen nach einem bekannten Modell <em>ungefähr</em> liegen können.</p>
    <p>Sie misst nichts, vergibt keine Punkte und vergleicht dein Kind mit niemandem. Jedes Kind hat sein eigenes Tempo.</p>
    <form id="onboarding" class="stack">
      <label>Name <span class="hint">optional</span>
        <input name="babyName" maxlength="60" autocomplete="off" placeholder="z. B. Merle">
      </label>
      <label>Errechneter Geburtstermin <span class="hint">optional, empfohlen</span>
        <input name="dueDate" type="date">
      </label>
      <p class="hint">Damit liegen die Phasen genauer, falls dein Kind früher oder später kam.</p>
      <label>Geburtstag
        <input name="birthDate" type="date" required max="${today()}">
      </label>
      <button class="primary" type="submit">Weiter</button>
    </form>
  </section>`;
  const form = main.querySelector('#onboarding');
  alignBirthPickerToDueDate(form);
  form.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const profile = readProfileForm(ev.target);
    if (!profile) return;
    await db.saveProfile(profile);
    state.profile = profile;
    location.hash = '#heute';
    render();
  });
}

/**
 * Ein Datumsfeld kann seinen Kalender nur auf einem Datum öffnen, das schon
 * drinsteht. Damit der Geburtstag nicht vorbelegt ist, der Kalender aber beim
 * errechneten Termin aufschlägt, wird der Termin erst beim Antippen bzw.
 * Fokussieren eingesetzt. Ein Termin in der Zukunft wird auf heute begrenzt,
 * weil der Geburtstag nicht nach heute liegen darf.
 */
function alignBirthPickerToDueDate(form) {
  const prefill = () => {
    if (!form.birthDate.value && form.dueDate.value) {
      form.birthDate.value = form.dueDate.value > today() ? today() : form.dueDate.value;
    }
  };
  form.birthDate.addEventListener('pointerdown', prefill);
  form.birthDate.addEventListener('focus', prefill);
}

function readProfileForm(form) {
  const f = new FormData(form);
  const birthDate = String(f.get('birthDate') || '');
  const dueDate = String(f.get('dueDate') || '') || null;
  const err = (msg) => {
    toast(msg);
    return null;
  };
  if (!isIsoDate(birthDate)) return err('Bitte den Geburtstag eintragen.');
  if (daysBetween(birthDate, today()) < 0) return err('Der Geburtstag liegt in der Zukunft.');
  if (dueDate && !isIsoDate(dueDate)) return err('Der errechnete Termin ist ungültig.');
  if (dueDate && Math.abs(daysBetween(birthDate, dueDate)) > 120) {
    return err('Termin und Geburtstag liegen mehr als vier Monate auseinander. Bitte prüfen.');
  }
  const sex = f.has('sex') ? String(f.get('sex') || '') || null : state.profile?.sex ?? null;
  return { babyName: String(f.get('babyName') || '').trim() || null, birthDate, dueDate, sex };
}

function viewToday() {
  const t = today();
  const age = ageInfo(state.profile, t);
  const o = orientation(state.profile, t);

  let now;
  if (o.around.length) {
    // Liegen zwei weite Fenster übereinander, die Phase zeigen, deren Kern
    // näher an heute liegt; die andere nur kurz erwähnen.
    const dist = ({ window: w }) =>
      Math.max(0, daysBetween(t, w.core.start), daysBetween(w.core.end, t));
    const [primary, ...others] = [...o.around].sort((a, b) => dist(a) - dist(b));
    const { leap, window } = primary;
    now = `
      <article class="phase-now">
        <h2>Vielleicht gerade: Phase ${leap.number}, ${esc(leap.theme)}</h2>
        <p>${esc(leap.summary)}</p>
        <p class="muted">Ungefähr ${fmtRange(window.broad)}.</p>
        <h3>Manche Eltern bemerken</h3>
        <ul class="soft-list">${leap.noticed.map((n) => `<li>${esc(n)}</li>`).join('')}</ul>
        <p class="reassure">Wenn ihr davon nichts merkt, ist das genauso in Ordnung. Viele Babys gehen durch diese Zeit, ohne dass es auffällt.</p>
        ${moreBlock(leap)}
        ${others
          .map(
            (x) =>
              `<p class="muted">Die Zeiträume überlappen sich hier: Auch Phase ${x.leap.number} (${esc(x.leap.theme)}) ${
                daysBetween(t, x.window.core.start) > 0 ? 'könnte bald beginnen' : 'klingt vielleicht gerade aus'
              }.</p>`,
          )
          .join('')}
      </article>`;
  } else if (o.next) {
    now = `
      <article class="phase-now calm">
        <h2>Gerade liegt keine der beschriebenen Phasen an</h2>
        <p>Die nächste, Phase ${o.next.leap.number} (${esc(o.next.leap.theme)}), könnte ungefähr ab ${fmtDate(o.next.window.broad.start)} spürbar werden. Oder auch etwas früher, später oder kaum.</p>
      </article>`;
  } else {
    now = `
      <article class="phase-now calm">
        <h2>Alle beschriebenen Phasen liegen hinter euch</h2>
        <p>Das Modell endet hier. Entwicklung geht natürlich weiter, in eurem eigenen Rhythmus.</p>
      </article>`;
  }

  main.innerHTML = `
  <section class="page">
    <header class="hello">
      <img class="logo" src="icons/logo.svg" alt="" width="56" height="56">
      <h1>${esc(childName())} ist ${ageText(age.days)} alt</h1>
      <a class="sos" href="#notfall" aria-label="Notfall: Notrufnummern und Erste Hilfe">
        <svg viewBox="0 0 24 24" width="26" height="26" aria-hidden="true"><path d="M9 3h6v6h6v6h-6v6H9v-6H3V9h6z" fill="currentColor"/></svg>
        <span>Notfall</span>
      </a>
    </header>
    <figure class="timeline-wrap">
      ${timelineSvg(o, t)}
      <figcaption>Die Ränder sind bewusst unscharf: Jedes Kind hat sein eigenes Tempo.</figcaption>
    </figure>
    ${now}
    <aside class="good-to-know">
      <h2>Was in solchen Zeiten oft hilft</h2>
      <ul class="soft-list">
        <li>Nähe geben, tragen, viel Körperkontakt.</li>
        <li>Weniger Programm, mehr Ruhe und vertraute Abläufe.</li>
        <li>Auch an dich denken: Pausen annehmen, Hilfe einfordern.</li>
      </ul>
      <p>Diese App ist keine Diagnose und kein Maßstab. Wenn dich etwas beunruhigt, etwa bei Fieber, wenig Trinken oder anhaltendem Schreien, sprich mit deiner Kinderärztin, deinem Kinderarzt oder deiner Hebamme. Die U-Untersuchungen sind der richtige Ort für Fragen zur Entwicklung.</p>
    </aside>
  </section>`;
}

function viewPhases() {
  const t = today();
  const o = orientation(state.profile, t);
  const stateText = { past: 'liegt hinter euch', around: 'vielleicht gerade', later: 'später' };
  main.innerHTML = `
  <section class="page">
    <h1>Die Phasen im Überblick</h1>
    <p class="lead">Zehn Phasen bis etwa anderthalb Jahre, nach dem Modell aus „Oje, ich wachse!“. Die Zeiträume sind bewusst großzügig. Manche Kinder zeigen deutliche Veränderungen, andere kaum.</p>
    <ol class="phase-list">
      ${o.items
        .map(({ leap, window }) => {
          const st = phaseState(window, t);
          return `<li class="${st}">
          <details ${st === 'around' ? 'open' : ''}>
            <summary>
              <span class="num" aria-hidden="true">${leap.number}</span>
              <span class="title">${esc(leap.theme)}</span>
              <span class="when">ungefähr ${fmtRange(window.broad)}</span>
              <span class="state">${stateText[st]}</span>
            </summary>
            <div class="body">
              <p>${esc(leap.summary)}</p>
              <p class="muted">Manche Eltern bemerken: ${leap.noticed.map(esc).join(', ')}.</p>
              ${moreBlock(leap)}
            </div>
          </details>
        </li>`;
        })
        .join('')}
    </ol>
    <p class="muted"><a href="#quellen">Woher die Zeitpunkte kommen und wie belastbar sie sind</a></p>
  </section>`;
}

function viewDiary() {
  if (!state.settings.diaryEnabled) {
    main.innerHTML = `
    <section class="page">
      <h1>Tagebuch</h1>
      <p class="lead">Ein Ort für kleine Erinnerungen: ein Satz, ein Foto, ein paar Stichworte. Ohne Auswertung, ohne Punkte, ohne Lücken, die man füllen müsste.</p>
      <p>Das Tagebuch ist ausgeschaltet. Du kannst es jederzeit ein- und wieder ausschalten; Einträge bleiben dabei erhalten.</p>
      <button class="primary" id="enable">Tagebuch einschalten</button>
    </section>`;
    main.querySelector('#enable').addEventListener('click', async () => {
      state.settings = { ...state.settings, diaryEnabled: true };
      await db.saveSettings(state.settings);
      render();
    });
    return;
  }

  const entries = [...state.entries].sort((a, b) => b.date.localeCompare(a.date));
  const t = today();
  const hasToday = entries.some((e) => e.date === t);
  main.innerHTML = `
  <section class="page">
    <h1>Tagebuch</h1>
    <p class="lead">Schreib auf, was dir wichtig ist, wann immer du magst.</p>
    <button class="primary" id="new">${hasToday ? 'Heutigen Eintrag bearbeiten' : 'Eintrag für heute'}</button>
    ${
      entries.length
        ? `<ul class="entries">${entries
            .map(
              (e) => `<li><button class="entry" data-date="${e.date}">
            ${e.photo ? `<img src="${esc(e.photo)}" alt="" loading="lazy">` : ''}
            <span class="d">${fmtDate(e.date)}</span>
            ${e.note ? `<span class="n">${esc(e.note)}</span>` : ''}
            ${e.tags?.length ? `<span class="t">${e.tags.map((x) => esc(tagLabel(x))).join(' · ')}</span>` : ''}
          </button></li>`,
            )
            .join('')}</ul>`
        : '<p class="muted">Noch keine Einträge.</p>'
    }
  </section>`;
  main.querySelector('#new').addEventListener('click', () => openEntry(t));
  main.querySelectorAll('.entry').forEach((b) => b.addEventListener('click', () => openEntry(b.dataset.date)));
}

function openEntry(date) {
  const existing = state.entries.find((e) => e.date === date);
  let photo = existing?.photo ?? null;
  dialog.innerHTML = `
  <form method="dialog" class="stack entry-form">
    <h2>Eintrag</h2>
    <label>Datum <input type="date" name="date" value="${date}" min="${state.profile.birthDate}" max="${today()}" required></label>
    <fieldset>
      <legend>Stichworte <span class="hint">optional</span></legend>
      <div class="chips">${TAGS.map(
        (t) => `<label class="chip"><input type="checkbox" name="tags" value="${t.id}" ${existing?.tags?.includes(t.id) ? 'checked' : ''}><span>${esc(t.label)}</span></label>`,
      ).join('')}</div>
    </fieldset>
    <label>Notiz <textarea name="note" rows="4" maxlength="2000">${esc(existing?.note ?? '')}</textarea></label>
    <div class="photo">
      <div class="preview">${photo ? `<img src="${esc(photo)}" alt="Foto des Tages">` : ''}</div>
      <label class="button">Foto wählen<input type="file" accept="image/*" name="photo" hidden></label>
      <button type="button" class="link" id="rmphoto" ${photo ? '' : 'hidden'}>Foto entfernen</button>
    </div>
    <div class="row">
      ${existing ? '<button type="button" class="danger" id="del">Löschen</button>' : '<span></span>'}
      <span class="spacer"></span>
      <button type="button" id="cancel">Abbrechen</button>
      <button class="primary" type="submit">Speichern</button>
    </div>
  </form>`;
  const form = dialog.querySelector('form');
  const preview = form.querySelector('.preview');
  const rm = form.querySelector('#rmphoto');

  form.photo.addEventListener('change', async () => {
    const file = form.photo.files[0];
    if (!file) return;
    try {
      photo = await shrinkImage(file);
      preview.innerHTML = `<img src="${esc(photo)}" alt="Foto des Tages">`;
      rm.hidden = false;
    } catch {
      toast('Das Foto konnte nicht gelesen werden.');
    }
  });
  rm.addEventListener('click', () => {
    photo = null;
    preview.innerHTML = '';
    rm.hidden = true;
  });
  form.querySelector('#cancel').addEventListener('click', () => dialog.close());
  form.querySelector('#del')?.addEventListener('click', async () => {
    await db.deleteEntry(date);
    state.entries = state.entries.filter((e) => e.date !== date);
    dialog.close();
    toast('Eintrag gelöscht.');
    render();
  });
  form.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const f = new FormData(form);
    const newDate = String(f.get('date'));
    if (!isIsoDate(newDate) || daysBetween(state.profile.birthDate, newDate) < 0 || daysBetween(newDate, today()) < 0) {
      toast('Das Datum muss zwischen Geburt und heute liegen.');
      return;
    }
    const entry = { date: newDate, tags: f.getAll('tags').map(String), note: String(f.get('note') || '').trim(), photo };
    if (newDate !== date && existing) await db.deleteEntry(date);
    await db.saveEntry(entry);
    state.entries = state.entries.filter((e) => e.date !== date && e.date !== newDate).concat(entry);
    dialog.close();
    toast('Eintrag gespeichert.');
    render();
  });
  dialog.showModal();
}

/** Verkleinert ein Foto auf höchstens 1280 px und speichert es als JPEG-Data-URL. */
async function shrinkImage(file) {
  const bitmap = await createImageBitmap(file);
  const scale = Math.min(1, 1280 / Math.max(bitmap.width, bitmap.height));
  const canvas = document.createElement('canvas');
  canvas.width = Math.round(bitmap.width * scale);
  canvas.height = Math.round(bitmap.height * scale);
  canvas.getContext('2d').drawImage(bitmap, 0, 0, canvas.width, canvas.height);
  bitmap.close?.();
  return canvas.toDataURL('image/jpeg', 0.82);
}

function viewMore() {
  const p = state.profile;
  main.innerHTML = `
  <section class="page">
    <h1>Mehr</h1>

    <h2>Profil</h2>
    <form id="profile" class="stack">
      <label>Name <span class="hint">optional</span><input name="babyName" maxlength="60" placeholder="z. B. Merle" value="${esc(p.babyName ?? '')}"></label>
      <label>Errechneter Geburtstermin <span class="hint">optional</span><input name="dueDate" type="date" value="${p.dueDate ?? ''}"></label>
      <label>Geburtstag<input name="birthDate" type="date" required max="${today()}" value="${p.birthDate}"></label>
      <label>Geschlecht <span class="hint">optional, nur für die Wachstumskurve</span>
        <select name="sex">
          <option value="" ${!p.sex ? 'selected' : ''}>keine Angabe</option>
          <option value="female" ${p.sex === 'female' ? 'selected' : ''}>Mädchen</option>
          <option value="male" ${p.sex === 'male' ? 'selected' : ''}>Junge</option>
        </select>
      </label>
      <button type="submit">Profil speichern</button>
    </form>

    <h2>Tagebuch</h2>
    <label class="switch"><input type="checkbox" id="diary" ${state.settings.diaryEnabled ? 'checked' : ''}> Tagebuch anzeigen</label>
    <p class="hint">Beim Ausschalten bleiben vorhandene Einträge gespeichert.</p>

    <h2>Sicherung</h2>
    <p>Alles liegt nur in diesem Browser auf diesem Gerät. Wer den Browserspeicher leert, verliert die Daten. Eine Sicherung als Datei schützt davor.</p>
    <div class="row wrap">
      <button id="export-photos">Sichern mit Fotos</button>
      <button id="export-plain">Sichern ohne Fotos</button>
      <label class="button">Sicherung laden<input type="file" id="import" accept=".json,.zip,application/json,application/zip" hidden></label>
    </div>
    <p class="hint">Sicherungen der früheren Android-App (JSON oder ZIP) lassen sich ebenfalls laden.</p>

    <h2 id="quellen">Woher die Inhalte kommen</h2>
    <p>Die Phasen stammen aus dem Elternratgeber „Oje, ich wachse!“ von Hetty van de Rijt und Frans Plooij (englisch „The Wonder Weeks“). Die Autoren rechnen ab dem errechneten Geburtstermin, nicht ab dem Geburtstag.</p>
    <p>Die Grundlage ist dünn: Die ursprüngliche Beobachtung umfasste 15 Familien. Spätere Studien konnten feste, für alle Kinder gleiche Zeitpunkte nicht oder nur teilweise bestätigen. Die Entwicklungspsychologie beschreibt Entwicklung heute eher als fließend und sehr individuell. Deshalb zeigt diese App nur grobe Zeiträume, nie Ziele oder Prozentwerte.</p>
    <p>Die Gesundheitsinhalte stützen sich auf offizielle Quellen: WHO-Wachstumsstandards, den STIKO-Impfkalender 2026, die U-Untersuchungs-Zeiträume des Bundesgesundheitsministeriums, die Giftinformationszentren laut Bundesinstitut für Risikobewertung, die Elternleitlinie Fieber (DGKJ u. a.), gesund.bund.de und Kinderärzte im Netz (BVKJ). Sie ersetzen keine ärztliche Beratung.</p>
    <p class="hint">Ausführliche Quellenliste im Projekt unter docs/QUELLEN.md.</p>

    <h2>Datenschutz</h2>
    <p>Kein Konto, keine Cloud, kein Tracking. Die App lädt nach dem ersten Aufruf nichts mehr nach und sendet keine Daten. Fotos werden verkleinert und nur lokal gespeichert.</p>

    <h2>Alles löschen</h2>
    <button class="danger" id="wipe">Alle Daten in diesem Browser löschen</button>
  </section>`;

  main.querySelector('#profile').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const profile = readProfileForm(ev.target);
    if (!profile) return;
    const dropped = [...state.entries, ...state.measurements].filter((e) => daysBetween(profile.birthDate, e.date) < 0).length;
    if (dropped && !confirm(`${plural(dropped, 'Eintrag liegt', 'Einträge liegen')} vor dem neuen Geburtstag und ${dropped === 1 ? 'wird' : 'werden'} gelöscht. Fortfahren?`)) return;
    await db.saveProfile(profile);
    state.profile = profile;
    state.entries = state.entries.filter((e) => daysBetween(profile.birthDate, e.date) >= 0);
    state.measurements = state.measurements.filter((m) => daysBetween(profile.birthDate, m.date) >= 0);
    toast('Profil gespeichert.');
  });
  main.querySelector('#diary').addEventListener('change', async (ev) => {
    state.settings = { ...state.settings, diaryEnabled: ev.target.checked };
    await db.saveSettings(state.settings);
    toast(ev.target.checked ? 'Tagebuch eingeschaltet.' : 'Tagebuch ausgeblendet.');
  });
  main.querySelector('#export-photos').addEventListener('click', () => exportBackup(true));
  main.querySelector('#export-plain').addEventListener('click', () => exportBackup(false));
  main.querySelector('#import').addEventListener('change', importBackup);
  main.querySelector('#wipe').addEventListener('click', async () => {
    if (!confirm('Wirklich alle Daten in diesem Browser löschen? Das lässt sich nicht rückgängig machen.')) return;
    await db.clearAll();
    state.profile = null;
    state.entries = [];
    state.measurements = [];
    state.settings = { ...db.DEFAULT_SETTINGS };
    location.hash = '';
    render();
  });
}

function exportBackup(includePhotos) {
  const doc = buildBackup(state, { includePhotos });
  const blob = new Blob([JSON.stringify(doc, null, 2)], { type: 'application/json' });
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = `baby-leap-tracker-${today()}${includePhotos ? '-mit-fotos' : ''}.json`;
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 1000);
  toast('Sicherung erstellt.');
}

async function importBackup(ev) {
  const file = ev.target.files[0];
  ev.target.value = '';
  if (!file) return;
  try {
    const parsed = await parseBackupFile(new Uint8Array(await file.arrayBuffer()), today());
    const msg = `Sicherung mit ${plural(parsed.entries.length, 'Eintrag', 'Einträgen')} laden? Die Daten in diesem Browser werden dabei ersetzt.`;
    if (!confirm(msg)) return;
    await db.replaceAll(parsed);
    Object.assign(state, { profile: parsed.profile, settings: parsed.settings, entries: parsed.entries, measurements: parsed.measurements });
    toast(
      parsed.missingPhotos
        ? `Geladen. ${plural(parsed.missingPhotos, 'Foto fehlte', 'Fotos fehlten')} in der Datei.`
        : 'Sicherung geladen.',
    );
    render();
  } catch (e) {
    toast(e instanceof BackupError ? e.message : 'Die Datei konnte nicht gelesen werden.');
  }
}

/* ---------- Steuerung ---------- */

function viewHealth() {
  renderHealth({ main, state, esc, fmtDate, today: today(), dialog, db, toast, render });
}

const ANCHORS = { quellen: 'mehr', notfall: 'gesundheit' };

const VIEWS = { heute: viewToday, phasen: viewPhases, tagebuch: viewDiary, gesundheit: viewHealth, mehr: viewMore };

function render() {
  if (!state.profile) return viewOnboarding();
  nav.hidden = false;
  // Sprungziele innerhalb einer Ansicht: Anker → Ansicht.
  const anchor = location.hash.slice(1);
  let tab = ANCHORS[anchor] || anchor;
  if (!VIEWS[tab]) tab = 'heute';
  nav.querySelectorAll('a').forEach((a) => {
    if (a.dataset.tab === tab) a.setAttribute('aria-current', 'page');
    else a.removeAttribute('aria-current');
  });
  VIEWS[tab]();
  if (ANCHORS[anchor]) main.querySelector(`#${anchor}`)?.scrollIntoView();
  else window.scrollTo(0, 0);
}

window.addEventListener('hashchange', render);

// Wechselt der Tag, während die App offen ist, neu zeichnen.
let lastDay = today();
document.addEventListener('visibilitychange', () => {
  if (document.visibilityState === 'visible' && today() !== lastDay) {
    lastDay = today();
    render();
  }
});

(async () => {
  try {
    Object.assign(state, await db.loadAll());
  } catch {
    main.innerHTML = '<p class="page">Der lokale Speicher ist in diesem Browser nicht verfügbar (z. B. im privaten Modus).</p>';
    return;
  }
  render();
  if ('serviceWorker' in navigator && location.protocol !== 'file:') {
    // Übernimmt eine neue Fassung die Kontrolle, einmal neu laden, damit sie
    // sofort sichtbar ist. Ist gerade ein Eingabedialog offen, erst danach.
    // Der allererste Service Worker übernimmt ohne Neuladen; jeder spätere
    // Wechsel bedeutet eine neue Fassung.
    let hadController = !!navigator.serviceWorker.controller;
    let reloaded = false;
    const reloadSoon = () => {
      if (reloaded) return;
      if (dialog.open) {
        dialog.addEventListener('close', reloadSoon, { once: true });
        return;
      }
      reloaded = true;
      location.reload();
    };
    navigator.serviceWorker.addEventListener('controllerchange', () => {
      if (hadController) reloadSoon();
      hadController = true;
    });
    navigator.serviceWorker
      .register('sw.js', { updateViaCache: 'none' })
      .then((reg) => {
        // Eine installierte App wird auf dem Handy oft nur aus dem Hintergrund
        // geholt, ohne neu zu laden. Darum beim Zurückkehren und regelmäßig
        // nach einer neuen Fassung fragen.
        const check = () => reg.update().catch(() => {});
        document.addEventListener('visibilitychange', () => {
          if (document.visibilityState === 'visible') check();
        });
        setInterval(check, 30 * 60 * 1000);
      })
      .catch(() => {});
  }
})();

