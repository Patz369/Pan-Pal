export function splitRecipeSteps(instructions) {
  return instructions
    .split(/(?:^|\s)\d+\.\s/)
    .map((step) => step.trim())
    .filter(Boolean);
}
