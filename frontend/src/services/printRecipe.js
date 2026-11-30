export function printRecipe(card) {
  if (!card) return;

  // Städa bort en markering som blev kvar om webbläsaren inte skickade afterprint.
  card.parentElement
    ?.querySelectorAll('.is-printing')
    .forEach((element) => element.classList.remove('is-printing'));
  card.classList.add('is-printing');
  document.body.classList.add('printing-recipe');

  const cleanup = () => {
    card.classList.remove('is-printing');
    document.body.classList.remove('printing-recipe');
    window.removeEventListener('afterprint', cleanup);
  };
  window.addEventListener('afterprint', cleanup);
  window.print();
}
