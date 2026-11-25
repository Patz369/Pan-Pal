import AllergenIcon from './AllergenIcon';
import RecipeTooltip from './RecipeTooltip';

export default function AllergenSymbols({ symbols, label }) {
  if (!symbols.length) return null;
  return (
    <span className="allergen-symbols" role="group" aria-label={label}>
      {symbols.map(({ name, icon, kind, explanation }) => (
        <RecipeTooltip key={name} className={`allergen-dot allergen-dot--${kind} allergen-dot--${icon}`}
          label={`${name}. ${explanation}.`}
          content={<><strong>{name}</strong> – {explanation}</>}>
          <AllergenIcon icon={icon} />
        </RecipeTooltip>
      ))}
    </span>
  );
}
