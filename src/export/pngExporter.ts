import { summarizePattern } from '../engine/patternSummary';
import { drawStitchOnCanvas2D } from '../engine/stitchVectors';
import { CrochetProject, STITCH_BY_TYPE, formatYarnLabel, getColor, gridToWorld } from '../model/types';
import { DEFAULT_EXPORT_OPTIONS, ExportOptions, calculateWorldBounds } from './bounds';

export function renderProjectToOffscreenCanvas(
  project: CrochetProject,
  options: ExportOptions = DEFAULT_EXPORT_OPTIONS,
  targetWidthPx = 1800
): HTMLCanvasElement {
  const bounds = calculateWorldBounds(project);
  const summary = summarizePattern(project);

  const margin = 72;
  const headerH = 110;
  const usableW = Math.max(600, targetWidthPx - margin * 2);
  const unitPx = Math.max(22, Math.min(96, usableW / bounds.width));
  const chartW = bounds.width * unitPx;
  const chartH = bounds.height * unitPx;

  const legendItems = summary.byStitchType.length + summary.byColor.length;
  const legendCols = 3;
  const legendRows = options.includeLegend && legendItems > 0 ? Math.ceil(legendItems / legendCols) : 0;
  const legendH = legendRows > 0 ? 92 + legendRows * 50 : 0;

  const totalW = targetWidthPx;
  const totalH = Math.max(640, Math.round(margin * 2 + headerH + chartH + legendH));

  const canvas = document.createElement('canvas');
  canvas.width = totalW;
  canvas.height = totalH;
  const ctx = canvas.getContext('2d');
  if (!ctx) throw new Error('No se pudo crear el lienzo para exportar PNG');

  ctx.fillStyle = options.backgroundHex ?? '#FBF7F0';
  ctx.fillRect(0, 0, totalW, totalH);

  // Header
  ctx.fillStyle = '#2B2623';
  ctx.font = '700 42px "DM Sans", sans-serif';
  ctx.fillText(project.name, margin, margin + 40);

  ctx.fillStyle = '#6D625A';
  ctx.font = '400 22px "DM Sans", sans-serif';
  ctx.fillText(
    `Ganchillo: ${project.hookSizeMm} · Hilo: ${project.yarnWeight} · ${summary.totalStitches} puntos · CrochetDroid`,
    margin,
    margin + 76
  );

  ctx.strokeStyle = '#E4D9CB';
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.moveTo(margin, margin + 96);
  ctx.lineTo(totalW - margin, margin + 96);
  ctx.stroke();

  const ox = (totalW - chartW) / 2;
  const oy = margin + headerH;
  const wx = (x: number) => ox + (x - bounds.minX) * unitPx;
  const wy = (y: number) => oy + (y - bounds.minY) * unitPx;

  if (options.includeGuides) {
    ctx.save();
    ctx.strokeStyle = '#DDD1C2';
    ctx.lineWidth = 1.6;
    if (project.canvasMode === 'GRID_ROWS') {
      const yTop = wy(((project.gridRows - 1) / 2 - (project.gridRows - 1) - 0.5) * project.stitchAspectRatio);
      const yBot = wy(((project.gridRows - 1) / 2 + 0.5) * project.stitchAspectRatio);
      const xLeft = wx(-project.gridCols / 2);
      const xRight = wx(project.gridCols / 2);
      for (let c = 0; c <= project.gridCols; c++) {
        const x = wx(c - project.gridCols / 2);
        ctx.beginPath();
        ctx.moveTo(x, yTop);
        ctx.lineTo(x, yBot);
        ctx.stroke();
      }
      for (let r = 0; r <= project.gridRows; r++) {
        const y = wy(((project.gridRows - 1) / 2 - r + 0.5) * project.stitchAspectRatio);
        ctx.beginPath();
        ctx.moveTo(xLeft, y);
        ctx.lineTo(xRight, y);
        ctx.stroke();
      }
      ctx.fillStyle = '#9C8D80';
      ctx.font = `500 ${Math.max(12, Math.min(22, unitPx * 0.34))}px sans-serif`;
      for (let r = 1; r <= project.gridRows; r++) {
        const [, rowY] = gridToWorld(project, 0, r);
        const lx = r % 2 === 1 ? xRight + 10 : xLeft - 28;
        ctx.fillText(String(r), lx, wy(rowY) + 6);
      }
    } else if (project.canvasMode === 'RADIAL_ROUNDS') {
      ctx.setLineDash([8, 6]);
      const cx = wx(0);
      const cy = wy(0);
      for (let r = 1; r <= project.radialRounds; r++) {
        const rad = r * project.ringSpacing * unitPx;
        ctx.beginPath();
        ctx.arc(cx, cy, rad, 0, Math.PI * 2);
        ctx.stroke();
        ctx.fillStyle = '#9C8D80';
        ctx.font = '500 18px sans-serif';
        ctx.fillText(`V${r}`, cx + 6, cy - rad - 5);
      }
    }
    ctx.restore();
  }

  for (const layer of project.layers) {
    if (!layer.visible) continue;
    for (const st of layer.stitches) {
      const yarn = getColor(project, st.colorId);
      drawStitchOnCanvas2D(ctx, st.type, wx(st.x), wy(st.y), unitPx * st.scale, st.rotationDeg, yarn.hex, layer.opacity);
    }
  }

  if (legendRows > 0) {
    const lyStart = oy + chartH + 28;
    ctx.strokeStyle = '#E4D9CB';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(margin, lyStart);
    ctx.lineTo(totalW - margin, lyStart);
    ctx.stroke();

    ctx.fillStyle = '#2B2623';
    ctx.font = '700 26px "DM Sans", sans-serif';
    ctx.fillText('Leyenda de puntos y colores', margin, lyStart + 40);

    const colW = usableW / legendCols;
    let idx = 0;
    for (const { type, count } of summary.byStitchType) {
      const meta = STITCH_BY_TYPE[type];
      const lx = margin + (idx % legendCols) * colW;
      const ly = lyStart + 88 + Math.floor(idx / legendCols) * 50;
      const symSize = Math.min(24, 30 / Math.max(1, meta.heightUnits));
      drawStitchOnCanvas2D(ctx, type, lx + 16, ly - 7, symSize, 0, '#2B2623', 1);
      ctx.fillStyle = '#3B342F';
      ctx.font = '400 21px "DM Sans", sans-serif';
      ctx.fillText(`${meta.abbrEs} · ${meta.labelEs} (${count})`, lx + 42, ly);
      idx++;
    }
    for (const { yarn, count } of summary.byColor) {
      const lx = margin + (idx % legendCols) * colW;
      const ly = lyStart + 88 + Math.floor(idx / legendCols) * 50;
      ctx.beginPath();
      ctx.arc(lx + 16, ly - 7, 11, 0, Math.PI * 2);
      ctx.fillStyle = yarn.hex;
      ctx.fill();
      ctx.strokeStyle = '#2B2623';
      ctx.lineWidth = 1.6;
      ctx.stroke();
      ctx.fillStyle = '#3B342F';
      ctx.font = '400 21px "DM Sans", sans-serif';
      ctx.fillText(`${formatYarnLabel(yarn)} (${count} pts)`, lx + 42, ly);
      idx++;
    }
  }

  return canvas;
}

export function exportProjectToPngDataUrl(
  project: CrochetProject,
  options: ExportOptions = DEFAULT_EXPORT_OPTIONS
): string {
  const canvas = renderProjectToOffscreenCanvas(project, options, 1800);
  return canvas.toDataURL('image/png');
}
