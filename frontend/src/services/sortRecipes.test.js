import { describe, it, expect } from 'vitest';
import { sortRecipes } from './sortRecipes';

const recipes = [
  { id: 2, name: 'Ärtsoppa', costPerPortion: 12.5 },
  { id: 3, name: 'Zucchinigratäng', costPerPortion: null },
  { id: 1, name: 'Bönsallad', costPerPortion: 30 },
  { id: 4, name: 'Gryta', costPerPortion: 8 },
];

const names = (list) => list.map((recipe) => recipe.name);

describe('sortRecipes', () => {

  it('visar det senast sparade receptet först', () => {
    expect(names(sortRecipes(recipes, 'newest')))
      .toEqual(['Gryta', 'Zucchinigratäng', 'Ärtsoppa', 'Bönsallad']);
  });

  it('visar det först sparade receptet först', () => {
    expect(names(sortRecipes(recipes, 'oldest')))
      .toEqual(['Bönsallad', 'Ärtsoppa', 'Zucchinigratäng', 'Gryta']);
  });

  it('sorterar namn i svensk ordning med å, ä och ö efter z', () => {
    expect(names(sortRecipes(recipes, 'name')))
      .toEqual(['Bönsallad', 'Gryta', 'Zucchinigratäng', 'Ärtsoppa']);
  });

  it('sorterar på lägst kostnad per portion och lägger recept utan kostnad sist', () => {
    expect(names(sortRecipes(recipes, 'costPerPortion')))
      .toEqual(['Gryta', 'Ärtsoppa', 'Bönsallad', 'Zucchinigratäng']);
  });

  it('ändrar inte originallistan', () => {
    const original = [...recipes];
    sortRecipes(recipes, 'name');
    expect(recipes).toEqual(original);
  });

  it('lämnar listan oförändrad vid okänt sorteringsval', () => {
    expect(sortRecipes(recipes, 'okänt')).toBe(recipes);
  });
});
