/**
 * Ansicht „Gesundheit“: Notfall, Wachstum, Vorsorge und Impfungen,
 * häufige Kinderkrankheiten. Ausführliches jeweils hinter „mehr…“.
 */
import { INDICATORS, bandAt, series, MAX_MONTHS, growthAgeMonths, validateMeasurement } from './growth.js';
import {
  HEALTH_DISCLAIMER,
  uSchedule,
  vaccinationSchedule,
  rsvAdvice,
  isPreterm,
  POISON_CENTERS,
  telHref,
  FEVER,
  ILLNESSES,
} from './health.js';
import { daysBetween, isIsoDate } from './dates.js';
import { CPR, EMERGENCIES } from './emergency.js';

let uid = 0;

/** Aufklappbarer Bereich, gesteuert über den gemeinsamen „mehr…“-Handler in app.js. */
function more(inner) {
  const id = `hmore-${++uid}`;
  return `<button type="button" class="more-toggle" aria-expanded="false" aria-controls="${id}">mehr…</button>
    <div class="more" id="${id}" hidden>${inner}</div>`;
}

const list = (items, esc, cls = 'soft-list') =>
  items.length ? `<ul class="${cls}">${items.map((x) => `<li>${esc(x)}</li>`).join('')}</ul>` : '';

/* ---------- Notfall ---------- */

function emergencySection(ctx) {
  const { state, esc } = ctx;
  const s = state.settings;
  const poison = POISON_CENTERS.find((c) => c.id === s.poisonCenterId);
  const call = (label, phone, note) =>
    `<a class="call" href="${telHref(phone)}"><span class="l">${esc(label)}</span><span class="p">${esc(phone)}</span>${note ? `<span class="n">${esc(note)}</span>` : ''}</a>`;
  const poisonOptions = (selected) =>
    POISON_CENTERS.map((c) => `<option value="${c.id}" ${c.id === selected ? 'selected' : ''}>${esc(c.region)} (${esc(c.city)})</option>`).join('');

  // Ohne gewähltes Bundesland steht der Giftnotruf trotzdem da: als Auswahl,
  // die sofort gespeichert wird und dann zur Anrufkarte wird.
  const poisonCall = poison
    ? call(`Giftnotruf ${poison.city}`, poison.phone, 'Bei Verdacht auf Vergiftung, auch bei Pflanzen oder Medikamenten')
    : `<label class="call call-pick"><span class="l">Giftnotruf</span>
        <span class="n">Bundesland wählen, dann erscheint die Nummer:</span>
        <select id="poison-pick"><option value="">Bundesland…</option>${poisonOptions('')}</select>
      </label>`;

  return `
  <section id="notfall" class="health-section">
    <h2>Notfall</h2>
    <div class="calls">
      ${call('Notruf', '112', 'Lebensgefahr, Atemnot, Bewusstlosigkeit, Krampfanfall')}
      ${poisonCall}
      ${call('Ärztlicher Bereitschaftsdienst', '116117', 'Wenn die Praxis zu hat und es nicht bis morgen warten kann')}
      ${s.doctorPhone ? call(s.doctorName || 'Kinderarztpraxis', s.doctorPhone) : ''}
    </div>
    ${more(`
      <form id="contacts" class="stack">
        <label>Kinderarztpraxis <input name="doctorName" maxlength="80" placeholder="z. B. Praxis Dr. Sommer" value="${esc(s.doctorName)}"></label>
        <label>Telefon der Praxis <input name="doctorPhone" type="tel" maxlength="40" value="${esc(s.doctorPhone)}"></label>
        <label>Giftnotruf für dein Bundesland
          <select name="poisonCenterId">
            <option value="">Bitte wählen</option>
            ${poisonOptions(s.poisonCenterId)}
          </select>
        </label>
        <button type="submit">Kontakte speichern</button>
      </form>
      <h3>Alle Giftinformationszentren</h3>
      <ul class="soft-list">${POISON_CENTERS.map((c) => `<li>${esc(c.city)}: <a href="${telHref(c.phone)}">${esc(c.phone)}</a> <span class="muted">(${esc(c.region)})</span></li>`).join('')}</ul>
    `)}

    <article class="cpr" id="wiederbeleben">
      <h3>${esc(CPR.title)}</h3>
      <ol class="cpr-steps">${CPR.steps.map((x) => `<li>${esc(x)}</li>`).join('')}</ol>
      <ul class="cpr-key">${CPR.key.map((x) => `<li>${esc(x)}</li>`).join('')}</ul>
      ${more(`
        ${list(CPR.details, esc)}
        <p class="muted">Quelle: ${esc(CPR.source)}</p>
      `)}
    </article>

    <h3>Erste Hilfe bei Kindernotfällen</h3>
    <div class="aid">
      ${EMERGENCIES.map(
        (e) => `
        <article class="aid-card" id="hilfe-${e.id}">
          <h4>${esc(e.name)}</h4>
          <p class="aid-label urgent">Sofort 112</p>
          ${list(e.call, esc, 'soft-list urgent-list')}
          <p class="aid-label">So hilfst du</p>
          <ol class="aid-steps">${e.steps.map((x) => `<li>${esc(x)}</li>`).join('')}</ol>
          ${e.doctor ? `<p><strong>${esc(e.doctorTitle)}:</strong></p>${list(e.doctor, esc)}` : ''}
          ${more(`
            ${list(e.notes, esc)}
            <p class="muted">Quelle: ${esc(e.source)}</p>
          `)}
        </article>`,
      ).join('')}
    </div>

    <h3>Fieber</h3>
    <p>${esc(FEVER.definition)}</p>
    <p><strong>Zur Ärztin oder zum Arzt:</strong></p>
    ${list(FEVER.doctor, esc)}
    ${more(`
      <h3>Warnzeichen: sofort ärztliche Hilfe, im Zweifel 112</h3>
      ${list(FEVER.warning, esc)}
      <h3>Was hilft</h3>
      ${list(FEVER.care, esc)}
      <p class="muted">Quelle: Elternleitlinie Fieber bei Kindern und Jugendlichen (DGKJ u. a., 2024).</p>
    `)}
  </section>`;
}

/* ---------- Wachstum ---------- */

function chartSvg(profile, measurements, indicator, sex) {
  const def = INDICATORS[indicator];
  const pts = series(profile, measurements, indicator);
  const lastAge = pts.length ? pts[pts.length - 1].months : 0;
  const xMax = Math.min(MAX_MONTHS, Math.max(6, Math.ceil(lastAge + 2)));
  const samples = [];
  for (let m = 0; m <= xMax + 1e-9; m += 0.25) samples.push({ m, ...bandAt(indicator, sex, m) });
  let yMin = Math.min(...samples.map((s) => s.low), ...pts.map((p) => p.value));
  let yMax = Math.max(...samples.map((s) => s.high), ...pts.map((p) => p.value));
  const pad = (yMax - yMin) * 0.06;
  yMin -= pad;
  yMax += pad;

  const W = 600, H = 300, L = 48, R = 12, T = 12, B = 36;
  const x = (m) => L + (m / xMax) * (W - L - R);
  const y = (v) => T + (1 - (v - yMin) / (yMax - yMin)) * (H - T - B);

  const band =
    samples.map((s, i) => `${i ? 'L' : 'M'}${x(s.m).toFixed(1)} ${y(s.high).toFixed(1)}`).join(' ') +
    ' ' +
    [...samples].reverse().map((s) => `L${x(s.m).toFixed(1)} ${y(s.low).toFixed(1)}`).join(' ') +
    ' Z';

  const step = xMax <= 6 ? 1 : xMax <= 12 ? 2 : 3;
  const xt = [];
  for (let m = 0; m <= xMax; m += step) xt.push(m);
  const yStep = niceStep((yMax - yMin) / 5);
  const yt = [];
  for (let v = Math.ceil(yMin / yStep) * yStep; v <= yMax; v += yStep) yt.push(+v.toFixed(2));

  const line = pts.map((p, i) => `${i ? 'L' : 'M'}${x(p.months).toFixed(1)} ${y(p.value).toFixed(1)}`).join(' ');
  const fmt = (v) => v.toLocaleString('de-DE', { maximumFractionDigits: 2 });

  return `<svg class="growth" viewBox="0 0 ${W} ${H}" role="img" aria-label="${def.label}: eigener Verlauf im Bereich der WHO-Wachstumsstandards">
    <path class="band" d="${band}"/>
    ${yt.map((v) => `<g class="tick"><line x1="${L}" x2="${W - R}" y1="${y(v)}" y2="${y(v)}"/><text x="${L - 6}" y="${y(v) + 6}" text-anchor="end">${fmt(v)}</text></g>`).join('')}
    ${xt.map((m) => `<text class="xt" x="${x(m)}" y="${H - 10}" text-anchor="middle">${m}</text>`).join('')}
    ${pts.length > 1 ? `<path class="line" d="${line}"/>` : ''}
    ${pts.map((p) => `<circle cx="${x(p.months).toFixed(1)}" cy="${y(p.value).toFixed(1)}" r="6"><title>${fmt(p.value)} ${def.unit}</title></circle>`).join('')}
  </svg>`;
}

function niceStep(raw) {
  const p = 10 ** Math.floor(Math.log10(raw));
  const n = raw / p;
  return (n <= 1 ? 1 : n <= 2 ? 2 : n <= 5 ? 5 : 10) * p;
}

function growthSection(ctx) {
  const { state, esc, fmtDate } = ctx;
  const p = state.profile;
  const ms = [...state.measurements].sort((a, b) => b.date.localeCompare(a.date));
  const tooOld = growthAgeMonths(p, ctx.today) > MAX_MONTHS;

  let charts = '';
  if (!p.sex) {
    charts = `<div class="ask-sex">
      <p>Für die passende WHO-Kurve brauche ich das Geschlecht deines Kindes. Es wird nur dafür genutzt.</p>
      <div class="row wrap"><button type="button" data-sex="female">Mädchen</button><button type="button" data-sex="male">Junge</button></div>
    </div>`;
  } else if (ms.length) {
    charts = Object.keys(INDICATORS)
      .filter((k) => series(p, ms, k).length)
      .map((k) => `<figure class="chart"><figcaption>${INDICATORS[k].label} in ${INDICATORS[k].unit} <span class="hint">nach Alter in Monaten</span></figcaption>${chartSvg(p, ms, k, p.sex)}</figure>`)
      .join('');
  }

  return `
  <section id="wachstum" class="health-section">
    <h2>Wachstum</h2>
    <p>Trag Gewicht, Länge und Kopfumfang ein, etwa nach einer U-Untersuchung. Das helle Band zeigt den Bereich, in dem die allermeisten gesunden Kinder liegen. Wichtig ist nicht, wo im Band dein Kind liegt, sondern dass es seinem eigenen Verlauf ungefähr folgt.</p>
    <button class="primary" type="button" id="add-measure">Messung eintragen</button>
    ${charts}
    ${tooOld ? '<p class="muted">Die Kurve reicht bis 24 Monate. Spätere Werte werden gespeichert, aber nicht eingezeichnet.</p>' : ''}
    ${
      ms.length
        ? `<ul class="measures">${ms
            .map(
              (m) => `<li><button type="button" class="measure" data-date="${m.date}"><span class="d">${fmtDate(m.date)}</span><span>${[
                m.weightKg != null ? `${m.weightKg.toLocaleString('de-DE')} kg` : '',
                m.lengthCm != null ? `${m.lengthCm.toLocaleString('de-DE')} cm lang` : '',
                m.headCm != null ? `Kopf ${m.headCm.toLocaleString('de-DE')} cm` : '',
              ]
                .filter(Boolean)
                .join(', ')}</span></button></li>`,
            )
            .join('')}</ul>`
        : ''
    }
    ${more(`
      <p>Babys wachsen in Schüben, und einzelne Messungen schwanken, je nach Waage, Tageszeit oder voller Windel. Ein Wert am Rand oder knapp außerhalb des Bandes ist für sich allein kein Grund zur Sorge.</p>
      <p>Sprich die Praxis an, wenn der Verlauf deutlich von seiner bisherigen Richtung abweicht, dein Kind über längere Zeit nicht zunimmt oder dir etwas komisch vorkommt.</p>
      <p>Das Band reicht von zwei Standardabweichungen unter bis zwei über dem Mittel der WHO-Wachstumsstandards. Bei Frühgeborenen rechnet die App ab dem errechneten Termin (korrigiertes Alter). Die Kurven im gelben U-Heft können auf anderen Referenzdaten beruhen und etwas anders aussehen.</p>
    `)}
  </section>`;
}

function openMeasurement(ctx, date) {
  const { state, esc, dialog, db, render, toast, today } = ctx;
  const existing = state.measurements.find((m) => m.date === date);
  const num = (k) => (existing?.[k] != null ? String(existing[k]) : '');
  dialog.innerHTML = `
  <form class="stack" id="measure-form">
    <h2>Messung</h2>
    <label>Datum <input type="date" name="date" value="${date}" min="${state.profile.birthDate}" max="${today}" required></label>
    <label>Gewicht in kg <input name="weightKg" inputmode="decimal" placeholder="z. B. 5,2" value="${esc(num('weightKg'))}"></label>
    <label>Länge in cm <input name="lengthCm" inputmode="decimal" placeholder="z. B. 58" value="${esc(num('lengthCm'))}"></label>
    <label>Kopfumfang in cm <input name="headCm" inputmode="decimal" placeholder="z. B. 39,5" value="${esc(num('headCm'))}"></label>
    <div class="row">
      ${existing ? '<button type="button" class="danger" id="mdel">Löschen</button>' : '<span></span>'}
      <span class="spacer"></span>
      <button type="button" id="mcancel">Abbrechen</button>
      <button class="primary" type="submit">Speichern</button>
    </div>
  </form>`;
  const form = dialog.querySelector('form');
  const parse = (v) => {
    const s = String(v ?? '').trim().replace(',', '.');
    return s === '' ? null : Number(s);
  };
  form.querySelector('#mcancel').addEventListener('click', () => dialog.close());
  form.querySelector('#mdel')?.addEventListener('click', async () => {
    await db.deleteMeasurement(date);
    state.measurements = state.measurements.filter((m) => m.date !== date);
    dialog.close();
    toast('Messung gelöscht.');
    render();
  });
  form.addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const f = new FormData(form);
    const m = { date: String(f.get('date')), weightKg: parse(f.get('weightKg')), lengthCm: parse(f.get('lengthCm')), headCm: parse(f.get('headCm')) };
    if (!isIsoDate(m.date) || daysBetween(state.profile.birthDate, m.date) < 0 || daysBetween(m.date, today) < 0) {
      toast('Das Datum muss zwischen Geburt und heute liegen.');
      return;
    }
    const err = validateMeasurement(m);
    if (err) {
      toast(err);
      return;
    }
    if (existing && m.date !== date) await db.deleteMeasurement(date);
    await db.saveMeasurement(m);
    state.measurements = state.measurements.filter((x) => x.date !== date && x.date !== m.date).concat(m);
    dialog.close();
    toast('Messung gespeichert.');
    render();
  });
  dialog.showModal();
}

/* ---------- Vorsorge und Impfungen ---------- */

function checkupSection(ctx) {
  const { state, esc, fmtDate, today } = ctx;
  const p = state.profile;
  const us = uSchedule(p.birthDate, today);
  const next = us.find((u) => u.state !== 'past');
  const vacc = vaccinationSchedule(p, today);
  const range = (u) => (u.start === u.end ? fmtDate(u.start) : `${fmtDate(u.start)} bis ${fmtDate(u.end)}`);
  const stateText = { past: 'vorbei', now: 'jetzt', later: '' };

  return `
  <section id="vorsorge" class="health-section">
    <h2>Vorsorge und Impfungen</h2>
    ${
      next
        ? `<p class="next-u">Als Nächstes: <strong>${next.id}</strong>, ${range(next)}. Am besten rechtzeitig einen Termin ausmachen.</p>`
        : '<p>Alle U-Untersuchungen bis zur U9 liegen hinter euch.</p>'
    }
    <ol class="u-list">
      ${us
        .map(
          (u) => `<li class="${u.state}"><span class="id">${u.id}</span><span class="when">${range(u)}<span class="muted"> · ${esc(u.when)}</span></span><span class="state">${stateText[u.state]}</span></li>`,
        )
        .join('')}
    </ol>
    <p class="muted">Die U-Termine zählen ab dem Geburtstag. Kleine Abweichungen sind möglich; eure Praxis sagt euch, was gilt.</p>

    <h3>Impfungen nach STIKO</h3>
    <p>${esc(rsvAdvice(p.birthDate))}</p>
    <ul class="vacc">
      ${vacc
        .map(
          (v) => `<li class="${v.past ? 'past' : ''}"><span class="when">${esc(v.label)}<span class="muted"> · ab etwa ${fmtDate(v.date)}</span></span>${list(v.items, esc)}</li>`,
        )
        .join('')}
    </ul>
    ${more(`
      <p>Das ist der Standard-Impfkalender der Ständigen Impfkommission (STIKO), Stand 2026. Viele Impfungen lassen sich mit U-Terminen verbinden. Welche Impfstoffe genau verwendet werden und ob etwas nachgeholt werden muss, bespricht eure Kinderarztpraxis mit euch.</p>
      ${isPreterm(p) ? '<p>Dein Kind kam vor der 37. Schwangerschaftswoche zur Welt. Für Frühgeborene empfiehlt die STIKO zusätzliche Impfdosen. Sie sind oben schon eingetragen.</p>' : ''}
      <p>Seit 2026 entfällt die Meningokokken-C-Impfung mit 12 Monaten. Gegen Meningokokken A, C, W und Y wird stattdessen mit 12 bis 14 Jahren geimpft.</p>
    `)}
  </section>`;
}

/* ---------- Kinderkrankheiten ---------- */

function illnessSection(ctx) {
  const { esc } = ctx;
  return `
  <section id="krankheiten" class="health-section">
    <h2>Wenn dein Kind krank ist</h2>
    <p>Die meisten Infekte bei Babys und Kleinkindern sind harmlos und gehen von selbst vorbei. Hier steht, was helfen kann und wann ärztlicher Rat wichtig ist.</p>
    <div class="illnesses">
      ${ILLNESSES.map(
        (i) => `<article class="illness">
          <h3>${esc(i.name)}</h3>
          <p>${esc(i.summary)}</p>
          ${more(`
            <h4>Typische Anzeichen</h4>${list(i.signs, esc)}
            <h4>Was hilft</h4>${list(i.help, esc)}
            <h4>Ärztlich abklären</h4>${list(i.doctor, esc)}
            ${i.emergency.length ? `<h4 class="urgent">Sofort 112</h4>${list(i.emergency, esc, 'soft-list urgent-list')}` : ''}
            <p class="muted">Quelle: ${esc(i.source)}</p>
          `)}
        </article>`,
      ).join('')}
    </div>
  </section>`;
}

/* ---------- Gesamtansicht ---------- */

export function renderHealth(ctx) {
  const { main, state, db, toast, render } = ctx;
  uid = 0;
  main.innerHTML = `
  <section class="page">
    <h1>Gesundheit</h1>
    <p class="disclaimer">${ctx.esc(HEALTH_DISCLAIMER)}</p>
    <nav class="jump" aria-label="Abschnitte">
      <button type="button" data-jump="notfall">Notfall</button>
      <button type="button" data-jump="wachstum">Wachstum</button>
      <button type="button" data-jump="vorsorge">Vorsorge</button>
      <button type="button" data-jump="krankheiten">Krankheiten</button>
    </nav>
    ${emergencySection(ctx)}
    ${growthSection(ctx)}
    ${checkupSection(ctx)}
    ${illnessSection(ctx)}
    <p class="disclaimer">${ctx.esc(HEALTH_DISCLAIMER)} Quellen: <a href="#quellen">Mehr → Woher die Inhalte kommen</a>.</p>
  </section>`;

  main.querySelectorAll('[data-jump]').forEach((b) =>
    b.addEventListener('click', () => main.querySelector(`#${b.dataset.jump}`)?.scrollIntoView({ behavior: 'smooth' })),
  );
  main.querySelector('#add-measure').addEventListener('click', () => openMeasurement(ctx, ctx.today));
  main.querySelectorAll('.measure').forEach((b) => b.addEventListener('click', () => openMeasurement(ctx, b.dataset.date)));
  main.querySelectorAll('[data-sex]').forEach((b) =>
    b.addEventListener('click', async () => {
      state.profile = { ...state.profile, sex: b.dataset.sex };
      await db.saveProfile(state.profile);
      render();
    }),
  );
  main.querySelector('#poison-pick')?.addEventListener('change', async (ev) => {
    if (!ev.target.value) return;
    state.settings = { ...state.settings, poisonCenterId: ev.target.value };
    await db.saveSettings(state.settings);
    render();
    main.querySelector('#notfall')?.scrollIntoView();
  });
  main.querySelector('#contacts').addEventListener('submit', async (ev) => {
    ev.preventDefault();
    const f = new FormData(ev.target);
    state.settings = {
      ...state.settings,
      doctorName: String(f.get('doctorName') || '').trim(),
      doctorPhone: String(f.get('doctorPhone') || '').replace(/[^\d+ ()/-]/g, '').trim(),
      poisonCenterId: String(f.get('poisonCenterId') || ''),
    };
    await db.saveSettings(state.settings);
    toast('Kontakte gespeichert.');
    render();
    main.querySelector('#notfall')?.scrollIntoView();
  });
}
