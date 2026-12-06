import { describe, it, expect } from 'vitest';
import { PIECE_INFO, beats, losesTo, glyphSvg, pieceTitle, renderPieceLegend } from '../src/pieces.js';

describe('pieces', () => {
  it('gives each piece a name, an epithet and a description', () => {
    for (const type of ['rock', 'spine', 'mist']) {
      const { name, epithet, description } = PIECE_INFO[type];
      expect(name).toBeTruthy();
      expect(epithet).toBeTruthy();
      expect(description).toBeTruthy();
    }
  });

  it('derives who beats whom from the dominance map', () => {
    expect(beats('rock')).toBe('mist');
    expect(losesTo('rock')).toBe('spine');
    expect(beats('spine')).toBe('rock');
    expect(losesTo('mist')).toBe('rock');
  });

  it('draws an emblem instead of a letter', () => {
    expect(glyphSvg('mist')).toContain('<svg');
    expect(glyphSvg('rock')).not.toBe(glyphSvg('spine'));
  });

  it('describes a piece with its matchups', () => {
    expect(pieceTitle('rock')).toBe('Roca, el muro. Vence a Bruma, cae ante Espina.');
  });

  it('returns nothing for an unknown type', () => {
    expect(glyphSvg('ghost')).toBe('');
    expect(pieceTitle('ghost')).toBe('');
  });

  it('renders one card per piece', () => {
    const el = document.createElement('div');
    renderPieceLegend(el);
    expect(el.querySelectorAll('article')).toHaveLength(3);
    expect(el.textContent).toContain('La aguja');
  });

  it('renders the dominance chain in compact mode', () => {
    const el = document.createElement('div');
    renderPieceLegend(el, { compact: true });
    expect(el.textContent.replace(/\s+/g, '')).toContain('Roca›Bruma›Espina›Roca');
  });

  it('renders the side guide as one row per piece with its matchups', () => {
    const el = document.createElement('div');
    renderPieceLegend(el, { list: true });
    expect(el.children).toHaveLength(3);
    expect(el.textContent).toContain('Vence a Bruma, cae ante Espina.');
  });

  it('does nothing when the container is missing', () => {
    expect(() => renderPieceLegend(null)).not.toThrow();
  });
});
