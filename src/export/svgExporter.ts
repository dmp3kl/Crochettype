import { summarizePattern } from '../engine/patternSummary';
import { stitchToSvgGroup } from '../engine/stitchVectors';
import { CrochetProject, STITCH_BY_TYPE, formatYarnLabel, getColor } from '../model/types';
import { DEFAULT_EXPORT_OPTIONS, ExportOptions, calculateWorldBounds } from './bounds';

function esc(str: string): string {
  return str
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

export function exportProjectToSvg(
  project: CrochetProject,
  options: ExportOptions = DEFAULT_EXPORT_OPTIONS
): string {
  const bounds = calculateWorldBounds(project);
  const summary = summarizePattern(project);

  const unitPx = 44;
  const margin = 48;
  const headerH = 76;
  const chartW = Math.max(420, Math.min(3600, bounds.width * unitPx));
  const chartH = Math.max(360, Math.min(3600, bounds.height * unitPx));
  const legendItems = summary.byStitchType.length + summary.byColor.length;
  const legendH = options.includeLegend && legendItems > 0 ? 88 + Math.ceil(legendItems / 3) * 34 : 0;

  const totalW = chartW + margin * 2;
  const totalH = headerH + chartH + legendH + margin * 2;
  const bg = options.backgroundHex ?? '#FBF7F0';

  const wx = (x: number) => margin + (x - bounds.minX) * unitPx;
  const wy = (y: number) => margin + headerH + (y - bounds.minY) * unitPx;
  const f = (n: number) => n.toFixed(2);

  const lines: string[] = [
    '<?xml version="1.0" encoding="UTF-8"?>',
    `<svg xmlns="http://www.w3.org/2000/svg" width="${f(totalW)}" height="${f(totalH)}" viewBox="0 0 ${f(totalW)} ${f(totalH)}">`,
    `  <rect width="100%" height="100%" fill="${bg}"/>`,
    `  <text x="${f(margin)}" y="${f(margin + 24)}" font-family="sans-serif" font-size="24" font-weight="700" fill="#2B2623">${esc(project.name)}</text>`,
    `  <text x="${f(margin)}" y="${f(margin + 48)}" font-family="sans-serif" font-size="13" fill="#6D625A">${esc(`Ganchillo: ${project.hookSizeMm} · Hilo: ${project.yarnWeight} · ${summary.totalStitches} puntos · CrochetDroid`)}</text>`,
    `  <line x1="${f(margin)}" y1="${f(margin + 62)}" x2="${f(totalW - margin)}" y2="${f(margin + 62)}" stroke="#E4D9CB" stroke-width="1.5"/>`
  ];

  if (options.includeGuides) {
    lines.push('  <g id="guides" stroke="#DDD1C2" stroke-width="1" fill="none">');
    if (project.canvasMode === 'GRID_ROWS') {
      const yTop = wy(((project.gridRows - 1) / 2 - (project.gridRows - 1) - 0.5) * project.stitchAspectRatio);
      const yBot = wy(((project.gridRows - 1) / 2 + 0.5) * project.stitchAspectRatio);
      const xLeft = wx(-project.gridCols / 2);
      const xRight = wx(project.gridCols / 2);
      for (let c = 0; c <= project.gridCols; c++) {
        const x = wx(c - project.gridCols / 2);
        lines.push(`    <line x1="${f(x)}" y1="${f(yTop)}" x2="${f(x)}" y2="${f(yBot)}"/>`);
      }
      for (let r = 0; r <= project.gridRows; r++) {
        const y = wy(((project.gridRows - 1) / 2 - r + 0.5) * project.stitchAspectRatio);
        lines.push(`    <line x1="${f(xLeft)}" y1="${f(y)}" x2="${f(xRight)}" y2="${f(y)}"/>`);
      }
    } else if (project.canvasMode === 'RADIAL_ROUNDS') {
      const cx = wx(0);
      const cy = wy(0);
      for (let r = 1; r <= project.radialRounds; r++) {
        lines.push(`    <circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r * project.ringSpacing * unitPx)}" stroke-dasharray="4 4"/>`);
      }
    }
    lines.push('  </g>');
  }

  for (const layer of project.layers) {
    if (!layer.visible) continue;
    lines.push(`  <g id="${esc(layer.id)}" data-name="${esc(layer.name)}">`);
    for (const st of layer.stitches) {
      const yarn = getColor(project, st.colorId);
      lines.push(
        '    ' +
          stitchToSvgGroup(st.type, wx(st.x), wy(st.y), unitPx * st.scale, st.rotationDeg, yarn.hex, layer.opacity)
      );
    }
    lines.push('  </g>');
  }

  if (options.includeLegend && legendItems > 0) {
    const lyStart = margin + headerH + chartH + 24;
    lines.push(
      `  <line x1="${f(margin)}" y1="${f(lyStart - 12)}" x2="${f(totalW - margin)}" y2="${f(lyStart - 12)}" stroke="#E4D9CB" stroke-width="1.5"/>`
    );
    lines.push(
      `  <text x="${f(margin)}" y="${f(lyStart + 10)}" font-family="sans-serif" font-size="14" font-weight="700" fill="#2B2623">Leyenda de puntos y colores</text>`
    );

    const colW = Math.max(180, chartW / 3);
    let idx = 0;
    for (const { type, count } of summary.byStitchType) {
      const meta = STITCH_BY_TYPE[type];
      const lx = margin + (idx % 3) * colW;
      const ly = lyStart + 36 + Math.floor(idx / 3) * 34;
      lines.push('  ' + stitchToSvgGroup(type, lx + 12, ly - 4, 16, 0, '#2B2623'));
      lines.push(
        `  <text x="${f(lx + 30)}" y="${f(ly)}" font-family="sans-serif" font-size="12" fill="#3B342F">${esc(`${meta.abbrEs} · ${meta.labelEs} (${count})`)}</text>`
      );
      idx++;
    }
    for (const { yarn, count } of summary.byColor) {
      const lx = margin + (idx % 3) * colW;
      const ly = lyStart + 36 + Math.floor(idx / 3) * 34;
      lines.push(
        `  <circle cx="${f(lx + 12)}" cy="${f(ly - 4)}" r="8" fill="${yarn.hex}" stroke="#2B2623" stroke-width="1"/>`
      );
      lines.push(
        `  <text x="${f(lx + 30)}" y="${f(ly)}" font-family="sans-serif" font-size="12" fill="#3B342F">${esc(`${formatYarnLabel(yarn)} (${count} pts)`)}</text>`
      );
      idx++;
    }
  }

  lines.push('</svg>');
  return lines.join('\n');
}
