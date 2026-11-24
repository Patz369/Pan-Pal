import SaveRecipe from './SaveRecipe';
import RecipeDetails from './RecipeDetails';

// Tar bort eventuella ```json-block runt svaret och tolkar JSON:en
function parseRecipe(text) {
  try {
    const cleaned = text.trim().replace(/^```(?:json)?\s*/i, '').replace(/```$/, '').trim();
    return JSON.parse(cleaned);
  } catch {
    return null;
  }
}

function AiReply({ text, inspirationVisit }) {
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
      <SaveRecipe key={text} recipe={recipe} inspirationVisit={inspirationVisit}>
        <div>
          <h2>{recipe.name}</h2>
          <p>{recipe.portions} portioner</p>
        </div>
      </SaveRecipe>
      <RecipeDetails ingredients={recipe.ingredients} instructions={recipe.instructions} />
    </section>
  );
}

export default AiReply;
