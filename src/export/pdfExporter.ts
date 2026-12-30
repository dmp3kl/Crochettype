import { jsPDF } from 'jspdf';
import { summarizePattern } from '../engine/patternSummary';
import { CrochetProject } from '../model/types';
import { DEFAULT_EXPORT_OPTIONS, ExportOptions } from './bounds';
import { renderProjectToOffscreenCanvas } from './pngExporter';

export function exportProjectToPdfBase64(
  project: CrochetProject,
  options: ExportOptions = DEFAULT_EXPORT_OPTIONS
): string {
  const pdf = new jsPDF({ orientation: 'portrait', unit: 'mm', format: 'a4' });
  const pageW = pdf.internal.pageSize.getWidth();
  const pageH = pdf.internal.pageSize.getHeight();
  const margin = 12;

  // Render crisp high-res chart image (includes header + legend)
  const canvas = renderProjectToOffscreenCanvas(project, options, 1800);
  const imgData = canvas.toDataURL('image/png');

  const maxW = pageW - margin * 2;
  const maxH = pageH - margin * 2;
  const imgAspect = canvas.width / canvas.height;

  let drawW = maxW;
  let drawH = drawW / imgAspect;
  if (drawH > maxH) {
    drawH = maxH;
    drawW = drawH * imgAspect;
  }

  const offsetX = (pageW - drawW) / 2;
  pdf.addImage(imgData, 'PNG', offsetX, margin, drawW, drawH);

  // Page 2+: Row-by-row written instructions
  const summary = summarizePattern(project);
  if (options.includeRowSummary && summary.rows.length > 0) {
    pdf.addPage();
    pdf.setFillColor(251, 247, 240);
    pdf.rect(0, 0, pageW, pageH, 'F');

    pdf.setTextColor(43, 38, 35);
    pdf.setFont('helvetica', 'bold');
    pdf.setFontSize(15);
    pdf.text(`${project.name} — Resumen por fila / vuelta`, margin, margin + 8);

    pdf.setDrawColor(228, 217, 203);
    pdf.line(margin, margin + 12, pageW - margin, margin + 12);

    pdf.setFont('helvetica', 'normal');
    pdf.setFontSize(10.5);
    pdf.setTextColor(59, 52, 47);

    let y = margin + 20;
    for (const row of summary.rows) {
      const wrapped = pdf.splitTextToSize(row.readableInstructionEs, maxW) as string[];
      for (const line of wrapped) {
        if (y > pageH - margin - 6) {
          pdf.addPage();
          pdf.setFillColor(251, 247, 240);
          pdf.rect(0, 0, pageW, pageH, 'F');
          y = margin + 10;
        }
        pdf.text(line, margin, y);
        y += 6;
      }
      y += 2;
    }
  }

  const dataUri = pdf.output('datauristring');
  return dataUri.split(',')[1] ?? '';
}
