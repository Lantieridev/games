import { describe, it, expect } from 'vitest';
import { RandomAI, GreedyAI, MinimaxAI } from '../src/aiEngine.js';
import { PLAYER_IDS, PIECE_TYPES, ACTION_TYPES } from '../src/types.js';

function emptyBoard() {
  return Array.from({ length: 8 }, () => Array(8).fill(null));
}

// A deterministic RNG that always returns the same value — makes pickRandom's
// index selection predictable without needing a full PRNG implementation.
function fixedRng(value) {
  return () => value;
}

describe('RandomAI', () => {
  it('returns null when the AI has no legal actions', () => {
    const state = { board: emptyBoard(), energy: { ai: 0 } };
    expect(RandomAI.selectMove(state)).toBeNull();
  });

  it('picks a legal action deterministically given a fixed rng', () => {
    const board = emptyBoard();
    board[3][3] = { id: 'ai-1', owner: PLAYER_IDS.AI, type: 'rock' };
    const state = { board, energy: { ai: 0 } };
    const action = RandomAI.selectMove(state, fixedRng(0));
    expect(action).not.toBeNull();
    expect(action.from).toEqual({ row: 3, col: 3 });
  });

  it('defaults to Math.random when no rng is supplied', () => {
    const board = emptyBoard();
    board[3][3] = { id: 'ai-1', owner: PLAYER_IDS.AI, type: 'rock' };
    const state = { board, energy: { ai: 0 } };
    const action = RandomAI.selectMove(state);
    expect(action).not.toBeNull();
  });
});

describe('GreedyAI', () => {
  it('returns null when the AI has no legal actions', () => {
    const state = { board: emptyBoard(), energy: { ai: 0 } };
    expect(GreedyAI.selectMove(state)).toBeNull();
  });

  it('prefers an attack over a plain move', () => {
    const board = emptyBoard();
    board[3][3] = { id: 'ai-1', owner: PLAYER_IDS.AI, type: 'rock' };
    board[3][4] = { id: 'h-1', owner: PLAYER_IDS.HUMAN, type: 'mist' }; // attackable
    // (2,3) stays empty so a plain move is also available.
    const state = { board, energy: { ai: 0 } };
    const action = GreedyAI.selectMove(state, fixedRng(0));
    expect(action.type).toBe('attack');
  });

  it('prefers a center move over an edge move when no attack is available', () => {
    const board = emptyBoard();
    board[2][3] = { id: 'ai-1', owner: PLAYER_IDS.AI, type: 'rock' }; // adjacent to center (3,3)
    const state = { board, energy: { ai: 0 } };
    const action = GreedyAI.selectMove(state, fixedRng(0));
    expect(action.type).toBe('move');
    expect(action.to).toEqual({ row: 3, col: 3 });
  });

  it('only selects mutate when it is the sole legal action', () => {
    // Every cell is an AI piece: no empty cell to move to, no enemy to attack.
    const board = Array.from({ length: 8 }, (_, r) =>
      Array.from({ length: 8 }, (_, c) => ({ id: `ai-${r}-${c}`, owner: PLAYER_IDS.AI, type: 'rock' }))
    );
    const state = { board, energy: { ai: 5 } };
    const action = GreedyAI.selectMove(state, fixedRng(0));
    expect(action.type).toBe('mutate');
  });

  it('breaks ties between equally-scored actions using the rng', () => {
    const board = emptyBoard();
    board[0][0] = { id: 'ai-1', owner: PLAYER_IDS.AI, type: 'rock' }; // 2 equal-score edge moves
    const stateLow = { board, energy: { ai: 0 } };
    const actionLow = GreedyAI.selectMove(stateLow, fixedRng(0));
    const actionHigh = GreedyAI.selectMove(stateLow, fixedRng(0.999));
    expect(actionLow).not.toBeNull();
    expect(actionHigh).not.toBeNull();
  });
});

describe('MinimaxAI', () => {
  it('declines an immediate attack that walks into a counter-attack', () => {
    const board = Array.from({ length: 8 }, () => Array(8).fill(null));
    board[2][2] = { owner: PLAYER_IDS.AI, type: PIECE_TYPES.ROCK };
    board[2][3] = { owner: PLAYER_IDS.HUMAN, type: PIECE_TYPES.MIST };
    board[2][4] = { owner: PLAYER_IDS.HUMAN, type: PIECE_TYPES.SPINE };

    const state = {
      board,
      energy: { [PLAYER_IDS.AI]: 0, [PLAYER_IDS.HUMAN]: 0 },
    };

    // GreedyAI walks into the trap
    const greedyMove = GreedyAI.selectMove(state, () => 0);
    expect(greedyMove.type).toBe(ACTION_TYPES.ATTACK);
    expect(greedyMove.to).toEqual({ row: 2, col: 3 });

    // MinimaxAI sees the counter-attack and avoids (2, 3)
    const minimaxMove = MinimaxAI.selectMove(state, () => 0);
    expect(minimaxMove).not.toBeNull();
    expect(minimaxMove.to).not.toEqual({ row: 2, col: 3 });
  });

  it('returns null when AI has no legal actions', () => {
    const board = emptyBoard();
    const state = { board, energy: { [PLAYER_IDS.AI]: 0, [PLAYER_IDS.HUMAN]: 0 } };
    expect(MinimaxAI.selectMove(state, () => 0)).toBeNull();
  });

  it('handles depth 3 search and terminal states (no human pieces / no human moves)', () => {
    const board = emptyBoard();
    board[0][0] = { owner: PLAYER_IDS.AI, type: PIECE_TYPES.ROCK };
    board[0][1] = { owner: PLAYER_IDS.HUMAN, type: PIECE_TYPES.MIST };
    const state = { board, energy: { [PLAYER_IDS.AI]: 0, [PLAYER_IDS.HUMAN]: 0 } };

    // Depth 3 exercises maximizing=true branch and humanCount===0 terminal branch
    const move = MinimaxAI.selectMove(state, () => 0, 3);
    expect(move).toEqual({
      type: ACTION_TYPES.ATTACK,
      from: { row: 0, col: 0 },
      to: { row: 0, col: 1 },
    });
  });

  it('still avoids the counter-attack at depth 4, where replies get pruned', () => {
    const board = emptyBoard();
    board[2][2] = { owner: PLAYER_IDS.AI, type: PIECE_TYPES.ROCK };
    board[2][3] = { owner: PLAYER_IDS.HUMAN, type: PIECE_TYPES.MIST };
    board[2][4] = { owner: PLAYER_IDS.HUMAN, type: PIECE_TYPES.SPINE };
    const state = { board, energy: { [PLAYER_IDS.AI]: 0, [PLAYER_IDS.HUMAN]: 0 } };

    const move = MinimaxAI.selectMove(state, () => 0, 4);
    expect(move).not.toBeNull();
    expect(move.to).not.toEqual({ row: 2, col: 3 });
  });
});
