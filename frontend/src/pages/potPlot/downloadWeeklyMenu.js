const A4_WIDTH = 210;
const A4_HEIGHT = 297;
const MARGIN = 14;
const SHEET_ART = '.pot-paper-art, .pot-export-badge svg';

async function drawPaperArt(canvas, sheet) {
  const bounds = sheet.getBoundingClientRect();
  const scale = canvas.width / bounds.width;
  const context = canvas.getContext('2d');
  // html2canvas lämnar sin transform på kontexten. Figurernas koordinater är redan i pixelmått.
  context.resetTransform();
  const serializer = new XMLSerializer();
  for (const artwork of sheet.querySelectorAll(SHEET_ART)) {
    const rect = artwork.getBoundingClientRect();
    const style = getComputedStyle(artwork);
    let image = artwork;
    if (!(artwork instanceof HTMLImageElement)) {
      const svg = artwork.cloneNode(true);
      svg.style.color = style.color;
      svg.setAttribute('width', rect.width);
      svg.setAttribute('height', rect.height);
      image = new Image();
      image.src = `data:image/svg+xml;charset=utf-8,${encodeURIComponent(serializer.serializeToString(svg))}`;
    }
    await image.decode();
    context.globalAlpha = Number(style.opacity);
    context.drawImage(image, (rect.left - bounds.left) * scale, (rect.top - bounds.top) * scale,
      rect.width * scale, rect.height * scale);
  }
  context.globalAlpha = 1;
}

export async function downloadWeeklyMenu(sheet, name) {
  const [{ default: html2canvas }, { jsPDF }] = await Promise.all([
    import('html2canvas'),
    import('jspdf'),
  ]);
  await document.fonts.ready;

  // Använd samma blad som på skärmen, med samma bredd som utskriften.
  const copy = sheet.cloneNode(true);
  copy.classList.add('pot-pdf-sheet');
  copy.setAttribute('aria-hidden', 'true');
  document.body.append(copy);

  try {
    await Promise.all([...copy.querySelectorAll('img')].map((image) => image.decode()));
    const top = copy.getBoundingClientRect().top;
    const width = copy.getBoundingClientRect().width;
    const heading = copy.querySelector('thead, .pot-themed-week-heading')?.getBoundingClientRect();
    const tableEnd = copy.querySelector('.pot-note').getBoundingClientRect().top - top;
    const breaks = [...copy.querySelectorAll('tbody tr, .pot-themed-day, .pot-note, .pot-allergen-legend')]
      .map((element) => element.getBoundingClientRect().top - top);
    const canvas = await html2canvas(copy, {
      scale: 2, logging: false, backgroundColor: null,
      onclone: (document) => {
        document.querySelector('.pot-pdf-sheet').querySelectorAll(SHEET_ART).forEach((artwork) => {
          artwork.style.visibility = 'hidden';
        });
      },
    });
    await drawPaperArt(canvas, copy);
    const pdf = new jsPDF({ orientation: 'portrait', unit: 'mm', format: 'a4', compress: true });
    const imageWidth = A4_WIDTH - 2 * MARGIN;
    const pixelsPerMm = canvas.width / imageWidth;
    const pageHeight = Math.floor((A4_HEIGHT - 2 * MARGIN) * pixelsPerMm);
    const toPixels = (y) => Math.round(y * canvas.width / width);
    const pageBreaks = breaks.map(toPixels);
    const headingTop = heading ? toPixels(heading.top - top) : 0;
    const headingHeight = heading ? toPixels(heading.height) : 0;

    let start = 0;
    while (start < canvas.height) {
      const continuationHeight = start > 0 && start < toPixels(tableEnd) ? headingHeight : 0;
      const limit = Math.min(start + pageHeight - continuationHeight, canvas.height);
      const end = limit === canvas.height ? limit
        : pageBreaks.findLast((y) => y > start && y <= limit) ?? limit;
      const page = document.createElement('canvas');
      page.width = canvas.width;
      const height = end - start;
      page.height = height + continuationHeight;
      const context = page.getContext('2d');
      if (continuationHeight) {
        context.drawImage(canvas, 0, headingTop, canvas.width, headingHeight, 0, 0, canvas.width, headingHeight);
      }
      context.drawImage(canvas, 0, start, canvas.width, height, 0, continuationHeight, canvas.width, height);
      if (start > 0) pdf.addPage();
      pdf.addImage(page, 'PNG', MARGIN, MARGIN, imageWidth, page.height / pixelsPerMm, undefined, 'FAST');
      start = end;
    }

    const filename = name.replace(/[<>:"/\\|?*]/g, '-').replace(/[. ]+$/, '');
    pdf.save(`${filename || 'Pot Plot'}.pdf`);
  } finally {
    copy.remove();
  }
}
