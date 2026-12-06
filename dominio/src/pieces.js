import { PIECE_TYPES, DOMINANCE_MAP } from './types.js';

/**
 * Personality of each piece. Movement is identical for all of them: what
 * sets them apart is who they defeat and who defeats them (DOMINANCE_MAP).
 */
export const PIECE_INFO = Object.freeze({
  [PIECE_TYPES.ROCK]: Object.freeze({
    name: 'Roca',
    epithet: 'El muro',
    description: 'Pesada y terca. Aplasta a la Bruma, pero la Espina se le clava en las grietas.',
  }),
  [PIECE_TYPES.SPINE]: Object.freeze({
    name: 'Espina',
    epithet: 'La aguja',
    description: 'Chica y filosa. Agrieta a la Roca, pero la Bruma la envuelve y la apaga.',
  }),
  [PIECE_TYPES.MIST]: Object.freeze({
    name: 'Bruma',
    epithet: 'El velo',
    description: 'Liviana y escurridiza. Apaga a la Espina, pero la Roca la barre de un golpe.',
  }),
});

// Emblem paths on a 24x24 grid, drawn with a currentColor stroke.
const EMBLEMS = Object.freeze({
  [PIECE_TYPES.ROCK]:  '<path d="M5 9l7-5 7 5v7l-7 4-7-4z"/><path d="M12 4v7l-5 3M12 11l6 3"/>',
  [PIECE_TYPES.SPINE]: '<path d="M12 3c1 5 3 8 3 12a3 3 0 0 1-6 0c0-4 2-7 3-12z"/><path d="M8.5 13L5 12M15.5 13L19 12"/>',
  [PIECE_TYPES.MIST]:  '<path d="M3 9c3-3 6 3 9 0s6 3 9 0"/><path d="M3 14c3-3 6 3 9 0s6 3 9 0"/><path d="M7 19c2-2 4 2 6 0"/>',
});

/** The type this one defeats, and the type that defeats it. */
export function beats(type)   { return DOMINANCE_MAP[type]; }
export function losesTo(type) { return Object.keys(DOMINANCE_MAP).find(k => DOMINANCE_MAP[k] === type); }

export function glyphSvg(type) {
  if (!EMBLEMS[type]) return '';
  return `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${EMBLEMS[type]}</svg>`;
}

/** Tooltip / accessible description of a piece. */
export function pieceTitle(type) {
  const info = PIECE_INFO[type];
  if (!info) return '';
  const { name, epithet } = info;
  return `${name}, ${epithet.toLowerCase()}. Vence a ${PIECE_INFO[beats(type)].name}, cae ante ${PIECE_INFO[losesTo(type)].name}.`;
}

function badge(type, sizeCls) {
  return `<span class="piece piece-${type} piece-mine ${sizeCls} inline-flex items-center justify-center" aria-hidden="true">${glyphSvg(type)}</span>`;
}

/**
 * Fills `container` with the pieces' personalities.
 * - full:    one card per piece (setup screen)
 * - compact: the dominance chain Roca > Bruma > Espina > Roca (in game)
 */
export function renderPieceLegend(container, { compact = false, list = false } = {}) {
  if (!container) return;
  const order = Object.keys(PIECE_INFO);
  if (list) {
    container.innerHTML = order.map(t => {
      const { name, epithet } = PIECE_INFO[t];
      return `<div class="flex items-center gap-3">${badge(t, 'w-10 h-10 shrink-0')}` +
        `<p class="text-sm leading-snug"><span class="font-bold text-white">${name}</span> <span class="text-[#9aa5b8]">${epithet.toLowerCase()}</span>` +
        `<span class="block text-[#c4ccda]">Vence a ${PIECE_INFO[beats(t)].name}, cae ante ${PIECE_INFO[losesTo(t)].name}.</span></p></div>`;
    }).join('');
    return;
  }
  if (compact) {
    const chain = [order[0], beats(order[0]), beats(beats(order[0])), order[0]];
    container.innerHTML = chain.map((t, i) =>
      `${i ? '<span class="text-[#8a95a8]" aria-label="vence a">›</span>' : ''}` +
      `<span class="inline-flex items-center gap-1.5" title="${pieceTitle(t)}">${badge(t, 'w-6 h-6')}<span class="text-sm text-[#c4ccda]">${PIECE_INFO[t].name}</span></span>`
    ).join('');
    return;
  }
  container.innerHTML = order.map(t => {
    const { name, epithet, description } = PIECE_INFO[t];
    return `<article class="rounded-xl bg-[#1f2633] p-4 flex flex-col items-center text-center gap-2 lg:flex-row lg:text-left lg:gap-4">` +
      `${badge(t, 'w-16 h-16 shrink-0')}` +
      `<div><h3 class="text-xl font-extrabold text-white">${name}</h3>` +
      `<p class="text-sm font-medium text-[#f1f3f6]">${epithet}</p>` +
      `<p class="text-sm text-[#9aa5b8]">${description}</p></div></article>`;
  }).join('');
}
