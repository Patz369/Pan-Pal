import { splitRecipeSteps } from './splitRecipeSteps';
import { formatNutrient, NUTRIENTS } from './recipeNutritionDisplay';
import i18n, { numberLocale } from '../i18n';

export async function downloadRecipe(recipe, {
  portions = recipe.portions, allergenText, estimate, costText, language = i18n.language, studentMode = false,
} = {}) {
  const t = i18n.getFixedT(language);
  const locale = numberLocale(language);
  const { jsPDF } = await import('jspdf');
  const pdf = new jsPDF({ format: 'a4', unit: 'mm' });
  const margin = 14;
  const textWidth = pdf.getPageWidth() - 2 * margin;
  const bottom = pdf.getPageHeight() - margin;
  let y = margin;

  function nextLine(height) {
    if (y + height > bottom) {
      pdf.addPage();
      y = margin;
    }
    y += height;
  }

  function write(text, { size = 11, bold = false, prefix, indent = 0, greenPrefix = false, keepTogether = false } = {}) {
    pdf.setFont('helvetica', bold ? 'bold' : 'normal');
    pdf.setFontSize(size);
    const lines = pdf.splitTextToSize(text, textWidth - indent);
    const lineHeight = size * 0.45;
    const blockHeight = lines.length * lineHeight;
    if (keepTogether && blockHeight <= bottom - margin && y + blockHeight > bottom) {
      pdf.addPage();
      y = margin;
    }
    lines.forEach((line, index) => {
      nextLine(lineHeight);
      if (prefix && index === 0) {
        pdf.setFont('helvetica', 'bold');
        if (greenPrefix) pdf.setTextColor('#24512b');
        pdf.text(prefix, margin, y);
        pdf.setTextColor('#202020');
        pdf.setFont('helvetica', bold ? 'bold' : 'normal');
      }
      pdf.text(line, margin + indent, y);
    });
  }

  function divider() {
    y += 2;
    if (y < bottom) pdf.line(margin, y, margin + textWidth, y);
  }

  function writeNutrition() {
    write(t('nutrition.heading'), { size: 11, bold: true });
    if (estimate.status !== 'COMPLETE') {
      write(t(estimate.status === 'UNAVAILABLE' ? 'nutrition.unavailable' : 'nutrition.partial'), { size: 9 });
    }
    const rowHeight = 13;
    nextLine(rowHeight);
    NUTRIENTS.forEach(([key, unit, decimals], index) => {
      const nutrient = estimate.perPortion[key];
      const x = margin + index * (textWidth / NUTRIENTS.length);
      pdf.setFontSize(10);
      pdf.setFont('helvetica', 'normal');
      pdf.text(t(`nutrition.nutrients.${key}`), x, y - 8);
      pdf.setFont('helvetica', 'bold');
      pdf.text(formatNutrient(nutrient, unit, decimals, locale, t('nutrition.missing')), x, y - 3);
      if (typeof nutrient?.value === 'number' && !nutrient.complete) {
        pdf.setFontSize(8);
        pdf.setFont('helvetica', 'normal');
        pdf.text(t('nutrition.subtotal'), x, y + 1);
      }
    });
  }

  pdf.setTextColor('#202020');
  pdf.setDrawColor('#b5b5b5');
  pdf.setLineWidth(0.2);
  const scale = portions / recipe.portions;
  const amountFormat = scale === 1 ? undefined : { maximumSignificantDigits: 6 };
  write(recipe.name, { size: 20, bold: true });
  write(t('recipe.portions', { count: portions }));
  if (allergenText) write(allergenText, { size: 10 });
  if (estimate) {
    y += 2;
    writeNutrition();
  }
  if (costText) write(costText, { size: 10 });
  divider();
  y += 4;
  write(t('recipe.ingredients'), { size: 13, bold: true });
  const ingredients = recipe.ingredients ?? [];
  ingredients.forEach((ingredient, index) => {
    const amount = (Number(ingredient.amount) * scale).toLocaleString(locale, amountFormat);
    const quantity = `${amount} ${ingredient.unit}`;
    if (studentMode) {
      const sourceLabel = ['REQUIRED_EXTRA', 'OPTIONAL_EXTRA'].includes(ingredient.source)
        ? ` (${t(`recipe.source.${ingredient.source}`)})`
        : '';
      write(`${quantity}  ${ingredient.name}${sourceLabel}`);
    } else {
      write(ingredient.articleName ?? ingredient.articleNumber, { prefix: quantity, indent: 26 });
    }
    if (index < ingredients.length - 1) divider();
  });
  const steps = splitRecipeSteps(recipe.instructions ?? '');
  if (steps.length) {
    y += 4;
    write(t('recipe.steps'), { size: 13, bold: true });
    steps.forEach((step, index) => {
      write(step, { prefix: `${index + 1}.`, indent: 9, greenPrefix: true, keepTogether: studentMode });
      y += 2;
    });
  }

  const url = URL.createObjectURL(pdf.output('blob'));
  const link = document.createElement('a');
  const filename = recipe.name.replace(/[<>:"/\\|?*]/g, '-').trim().slice(0, studentMode ? 251 : 80);
  const defaultName = t('card.downloadFilename');
  link.href = url;
  link.download = filename && !studentMode ? `${filename}-${defaultName}.pdf` : `${filename || defaultName}.pdf`;
  document.body.append(link);
  link.click();
  link.remove();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
