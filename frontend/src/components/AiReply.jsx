import SaveRecipe from './SaveRecipe';

// Tar bort eventuella ```json-block runt svaret och tolkar JSON:en
function parseRecipe(text) {
  try {
    const cleaned = text.trim().replace(/^```(?:json)?\s*/i, '').replace(/```$/, '').trim();
    return JSON.parse(cleaned);
  } catch {
    return null;
  }
}

// "1. Gör X. 2. Gör Y." -> ["Gör X.", "Gör Y."]
function splitSteps(instructions) {
  return instructions.split(/(?:^|\s)\d+\.\s/).map((step) => step.trim()).filter(Boolean);
}

function AiReply({ text }) {
  if (!text) return null;

  const recipe = parseRecipe(text);

  // Inte JSON: visa texten som den är
  if (!recipe) {
    return (
      <section className="ai-reply">
        <h2>Receptförslag</h2>
        <p className="ai-reply-text">{text}</p>
      </section>
    );
  }

  if (recipe.error) {
    return (
      <section className="ai-reply">
        <h2>Receptförslag</h2>
        <p className="error-message">{recipe.error}</p>
      </section>
    );
  }

  return (
    <section className="ai-reply">
      <div className="recipe-card-header">
        <div>
          <h2>{recipe.name}</h2>
          <p>{recipe.portions} portioner</p>
        </div>
        {recipe.name && <SaveRecipe key={text} recipe={recipe} />}
      </div>

      <h3>Ingredienser</h3>
      <ul>
        {recipe.ingredients?.map((ingredient) => (
          <li key={ingredient.articleNumber}>
            {Number(ingredient.amount).toLocaleString('sv-SE')} {ingredient.unit}{' '}
            {ingredient.articleName ?? ingredient.articleNumber}
          </li>
        ))}
      </ul>

      {recipe.instructions && (
        <>
          <h3>Gör så här</h3>
          <ol>
            {splitSteps(recipe.instructions).map((step) => (
              <li key={step}>{step}</li>
            ))}
          </ol>
        </>
      )}
    </section>
  );
}

export default AiReply;
