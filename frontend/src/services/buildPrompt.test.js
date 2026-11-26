import { describe, it, expect } from 'vitest';
import { buildPrompt } from './buildPrompt';

describe('buildPrompt', () => {

  it('lägger önskemål, kostpreferenser och portioner på var sin rad', () => {
    const prompt = buildPrompt({ wish: 'Lasagne', preferences: ['vegetarisk', 'glutenfri'], portions: 100 });

    expect(prompt).toBe('Lasagne\nKostpreferenser: vegetarisk, glutenfri\nAntal portioner: 100\nSvarsspråk: svenska');
  });

  it('utelämnar raden med kostpreferenser när inga är valda', () => {
    const prompt = buildPrompt({ wish: 'Köttfärssås', preferences: [], portions: 4 });

    expect(prompt).toBe('Köttfärssås\nAntal portioner: 4\nSvarsspråk: svenska');
  });

  it('tar bort mellanslag runt önskemålet', () => {
    const prompt = buildPrompt({ wish: '  Pannkakor \n', preferences: [], portions: 20 });

    expect(prompt).toBe('Pannkakor\nAntal portioner: 20\nSvarsspråk: svenska');
  });

  it('anger engelska som svarsspråk när engelska är valt', () => {
    const prompt = buildPrompt({ wish: 'Pancakes', preferences: [], portions: 4, language: 'en' });

    expect(prompt).toBe('Pancakes\nAntal portioner: 4\nSvarsspråk: engelska');
  });
});
